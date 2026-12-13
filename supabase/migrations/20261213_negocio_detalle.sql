-- Lee y actualiza la información del negocio del usuario autenticado.
-- Ejecutar en el SQL Editor de Supabase.
create or replace function public.mi_negocio_detalle()
returns table (
  nombre text,
  descripcion text,
  direccion text,
  fecha_creacion date,
  punto_venta boolean
)
language sql
security definer
set search_path = public
as $$
  select
    n."Nombre" as nombre,
    n."Descripcion de tu negocio" as descripcion,
    n."Direccion" as direccion,
    n."Creación del negocio" as fecha_creacion,
    coalesce(n."Punto de venta", false) as punto_venta
  from public."Negocio" n
  join public."Usuario" u on u."Usuario_id" = n.usuario_id
  where u."auth_user_id" = auth.uid()
  limit 1;
$$;

grant execute on function public.mi_negocio_detalle() to authenticated;

create or replace function public.actualizar_negocio(
  p_nombre text,
  p_descripcion text,
  p_direccion text,
  p_fecha_creacion date,
  p_punto_venta boolean
)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_usuario bigint;
begin
  if p_nombre is null or trim(p_nombre) = '' then
    raise exception 'El nombre del negocio es obligatorio';
  end if;

  select "Usuario_id" into v_usuario
  from public."Usuario"
  where "auth_user_id" = auth.uid()
  limit 1;

  if v_usuario is null then
    raise exception 'Usuario no encontrado';
  end if;

  update public."Negocio" set
    "Nombre" = trim(p_nombre),
    "Descripcion de tu negocio" = coalesce(nullif(trim(p_descripcion), ''), 'Mi pequeño emprendimiento!'),
    "Direccion" = nullif(trim(p_direccion), ''),
    "Creación del negocio" = p_fecha_creacion,
    "Punto de venta" = coalesce(p_punto_venta, false)
  where usuario_id = v_usuario;

  if not found then
    raise exception 'El usuario no tiene negocio';
  end if;
end;
$$;

grant execute on function public.actualizar_negocio(text, text, text, date, boolean) to authenticated;

notify pgrst, 'reload schema';
