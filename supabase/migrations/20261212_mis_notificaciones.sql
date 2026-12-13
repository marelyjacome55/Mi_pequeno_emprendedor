-- Devuelve las notificaciones del usuario autenticado, de la más reciente a la más antigua.
-- Ejecutar en el SQL Editor de Supabase.
create or replace function public.mis_notificaciones()
returns table (
  notificacion_id bigint,
  titulo text,
  contenido text,
  fecha timestamp,
  leida boolean,
  origen_nombre text
)
language sql
security definer
set search_path = public
as $$
  select
    n.notificacion_id,
    n.titulo,
    n.contenido,
    n.fecha,
    n.leida,
    u."Nombre" as origen_nombre
  from public."Notificacion" n
  left join public."Usuario" u on u."Usuario_id" = n.usuario_origen_id
  where n.usuario_destino_id = (
    select "Usuario_id"
    from public."Usuario"
    where "auth_user_id" = auth.uid()
    limit 1
  )
  order by n.fecha desc;
$$;

grant execute on function public.mis_notificaciones() to authenticated;

notify pgrst, 'reload schema';
