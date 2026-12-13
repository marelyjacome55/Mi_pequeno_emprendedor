-- Guarda el negocio del usuario autenticado y su clasificación (1=Mojarra, 2=Beluga, 3=Tiburón).
-- Se usa al terminar el onboarding. Si el usuario ya tiene negocio, lo actualiza.
-- Ejecutar en el SQL Editor de Supabase.
create or replace function public.completar_onboarding(
  p_nombre_negocio text,
  p_descripcion text,
  p_direccion text,
  p_fecha_creacion date,
  p_punto_venta boolean,
  p_clasificacion smallint
)
returns bigint
language plpgsql
security definer
set search_path = public
as $$
declare
  v_usuario bigint;
  v_negocio bigint;
begin
  if p_nombre_negocio is null or trim(p_nombre_negocio) = '' then
    raise exception 'El nombre del negocio es obligatorio';
  end if;

  if p_clasificacion is null or p_clasificacion not between 1 and 3 then
    raise exception 'Clasificación inválida';
  end if;

  select "Usuario_id" into v_usuario
  from public."Usuario"
  where "auth_user_id" = auth.uid()
  limit 1;

  if v_usuario is null then
    raise exception 'Usuario no encontrado';
  end if;

  select "Negocio_id" into v_negocio
  from public."Negocio"
  where usuario_id = v_usuario
  limit 1;

  if v_negocio is null then
    insert into public."Negocio" (
      "Nombre",
      "Descripcion de tu negocio",
      "Direccion",
      "Creación del negocio",
      "Punto de venta",
      usuario_id
    ) values (
      trim(p_nombre_negocio),
      coalesce(nullif(trim(p_descripcion), ''), 'Mi pequeño emprendimiento!'),
      nullif(trim(p_direccion), ''),
      p_fecha_creacion,
      coalesce(p_punto_venta, false),
      v_usuario
    )
    returning "Negocio_id" into v_negocio;
  else
    update public."Negocio" set
      "Nombre" = trim(p_nombre_negocio),
      "Descripcion de tu negocio" = coalesce(nullif(trim(p_descripcion), ''), 'Mi pequeño emprendimiento!'),
      "Direccion" = nullif(trim(p_direccion), ''),
      "Creación del negocio" = p_fecha_creacion,
      "Punto de venta" = coalesce(p_punto_venta, false)
    where "Negocio_id" = v_negocio;
  end if;

  update public."Usuario"
  set "Clasificacion" = p_clasificacion
  where "Usuario_id" = v_usuario;

  return v_negocio;
end;
$$;

grant execute on function public.completar_onboarding(text, text, text, date, boolean, smallint) to authenticated;

notify pgrst, 'reload schema';
