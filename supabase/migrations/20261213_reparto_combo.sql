-- Reparto de combos calculado al momento (sin tabla).
-- Ejecutar en el SQL Editor de Supabase.

-- Limpieza de la versión anterior con tabla, por si se llegó a ejecutar.
drop function if exists public.repartir_combo_venta(bigint, bigint, numeric, bigint);
drop table if exists public."RepartoVenta";

-- El precio del combo no puede ser menor a la suma de sus componentes.
create or replace function public.validar_precio_propuesta_combo()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_contenido jsonb;
  v_precio integer;
  v_suma integer;
begin
  if new."Contenido" is null then
    return new;
  end if;

  begin
    v_contenido := new."Contenido"::jsonb;
  exception when others then
    return new;
  end;

  if v_contenido->>'tipo' is distinct from 'propuesta_combo' then
    return new;
  end if;

  if jsonb_typeof(v_contenido->'componentes') <> 'array' then
    return new;
  end if;

  v_precio := coalesce((v_contenido->>'precioVenta')::integer, 0);

  select coalesce(
    sum(
      coalesce((c->>'precio')::integer, 0) *
      coalesce((c->>'cantidad')::integer, 0)
    ),
    0
  )
  into v_suma
  from jsonb_array_elements(v_contenido->'componentes') c;

  if v_precio < v_suma then
    raise exception
      'El precio del combo (%) no puede ser menor a la suma de sus componentes (%)',
      v_precio, v_suma;
  end if;

  return new;
end;
$$;

drop trigger if exists validar_precio_propuesta_combo on public."Mensaje";

create trigger validar_precio_propuesta_combo
before insert or update of "Contenido" on public."Mensaje"
for each row execute function public.validar_precio_propuesta_combo();

-- Calcula, sin guardar nada, el reparto de una venta con combos.
-- Devuelve una fila por usuario y tipo (componente / sobrante), en centavos.
create or replace function public.reparto_combo_venta(p_venta_id bigint)
returns table (usuario_id bigint, monto bigint, tipo text)
language plpgsql
security definer
set search_path = public
as $$
declare
  v_item record;
  v_contenido jsonb;
  v_componentes jsonb;
  v_componente jsonb;
  v_miembro jsonb;
  v_monto bigint;
  v_suma bigint;
  v_total bigint;
  v_sobrante bigint;
  v_miembros integer;
  v_parte bigint;
  v_resto bigint;
  v_indice integer;
begin
  if not exists (
    select 1
    from public."Venta" v
    join public."Negocio" n on n."Negocio_id" = v.negocio_id
    join public."Usuario" u on u."Usuario_id" = n.usuario_id
    where v."Venta_id" = p_venta_id
      and u."auth_user_id" = auth.uid()
  ) then
    raise exception 'No puedes consultar el reparto de esta venta';
  end if;

  for v_item in
    select dv.producto_servicio_id,
           dv.cantidad_vendida,
           dv.precio_unitario
    from public.detalle_venta dv
    where dv.venta_id = p_venta_id
  loop
    if not coalesce((
      select p."Combo"
      from public."Producto/Servicio" p
      where p."Producto/Servicio_id" = v_item.producto_servicio_id
    ), false) then
      continue;
    end if;

    select m."Contenido"::jsonb
    into v_contenido
    from public."Mensaje" m
    where m."Contenido"::jsonb->>'tipo' = 'propuesta_combo'
      and m."Contenido"::jsonb->>'estado' = 'creado'
      and exists (
        select 1
        from jsonb_array_elements(m."Contenido"::jsonb->'copias') c
        where (c->>'productoId')::bigint = v_item.producto_servicio_id
      )
    limit 1;

    if v_contenido is null then
      continue;
    end if;

    v_componentes := coalesce(
      v_contenido->'componentesAprobados',
      v_contenido->'componentes'
    );
    v_suma := 0;

    for v_componente in
      select value from jsonb_array_elements(v_componentes)
    loop
      v_monto :=
        coalesce(
          (v_componente->>'precioCompartido')::bigint,
          (v_componente->>'precio')::bigint,
          0
        )
        * coalesce((v_componente->>'cantidad')::bigint, 0)
        * v_item.cantidad_vendida::bigint
        * 100;

      usuario_id := (v_componente->>'propietarioId')::bigint;
      monto := v_monto;
      tipo := 'componente';
      return next;

      v_suma := v_suma + v_monto;
    end loop;

    v_total := v_item.precio_unitario::bigint * v_item.cantidad_vendida::bigint;
    v_sobrante := v_total - v_suma;

    if v_sobrante > 0 then
      v_miembros := jsonb_array_length(v_contenido->'integrantes');

      if v_miembros > 0 then
        v_parte := v_sobrante / v_miembros;
        v_resto := v_sobrante % v_miembros;
        v_indice := 0;

        for v_miembro in
          select value from jsonb_array_elements(v_contenido->'integrantes')
        loop
          v_indice := v_indice + 1;
          v_monto := v_parte + case when v_indice <= v_resto then 1 else 0 end;

          usuario_id := (v_miembro->>'usuarioId')::bigint;
          monto := v_monto;
          tipo := 'sobrante';
          return next;
        end loop;
      end if;
    end if;
  end loop;
end;
$$;

grant execute on function public.reparto_combo_venta(bigint) to authenticated;

-- Restaura registrar_venta sin reparto (la venta solo registra y descuenta stock).
create or replace function public.registrar_venta(
  items jsonb,
  metodo text,
  efectivo bigint,
  cambio bigint
)
returns bigint
language plpgsql
security definer
set search_path = public
as $$
declare
  v_negocio bigint;
  v_venta bigint;
  v_total bigint := 0;
  v_num_dia smallint;
  r record;
begin
  if items is null or jsonb_array_length(items) = 0 then
    raise exception 'La venta no tiene productos';
  end if;

  select n."Negocio_id" into v_negocio
  from public."Negocio" n
  join public."Usuario" u on u."Usuario_id" = n.usuario_id
  where u."auth_user_id" = auth.uid()
  limit 1;

  if v_negocio is null then
    raise exception 'El usuario no tiene negocio';
  end if;

  for r in select value as item from jsonb_array_elements(items) loop
    if not exists (
      select 1
      from public."Producto/Servicio" p
      join public."Carpeta" c on c."Carpeta_id" = p.carpeta_id
      where p."Producto/Servicio_id" = (r.item->>'id')::bigint
        and c.negocio_id = v_negocio
    ) then
      raise exception 'Producto % no pertenece al negocio', r.item->>'id';
    end if;
    v_total := v_total + (r.item->>'subtotal')::bigint;
  end loop;

  select (coalesce(count(*), 0) + 1)::smallint into v_num_dia
  from public."Venta"
  where negocio_id = v_negocio and "Fecha"::date = current_date;

  insert into public."Venta" (
    "Monto Total", "Num_Venta_Dia", "Fecha", "Metodo de pago",
    "Efectivo recibido", "Cambio", negocio_id
  ) values (
    v_total, v_num_dia, now(), metodo, efectivo, cambio, v_negocio
  )
  returning "Venta_id" into v_venta;

  for r in select value as item from jsonb_array_elements(items) loop
    insert into public.detalle_venta (
      venta_id, producto_servicio_id, nombre_producto,
      cantidad_vendida, precio_unitario
    ) values (
      v_venta,
      (r.item->>'id')::bigint,
      r.item->>'nombre',
      (r.item->>'cantidad')::numeric,
      (r.item->>'precio')::numeric
    );

    update public."Producto/Servicio"
    set "Stock" = coalesce("Stock", 0) - (r.item->>'cantidad')::int,
        "Fecha Actualizacion" = now()
    where "Producto/Servicio_id" = (r.item->>'id')::bigint;
  end loop;

  return v_venta;
end;
$$;

grant execute on function public.registrar_venta(jsonb, text, bigint, bigint) to authenticated;

notify pgrst, 'reload schema';
