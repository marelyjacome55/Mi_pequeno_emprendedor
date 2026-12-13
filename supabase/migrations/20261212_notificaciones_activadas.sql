-- Lee y actualiza la preferencia de notificaciones del celular del usuario.
-- Ejecutar en el SQL Editor de Supabase.
create or replace function public.mi_notificaciones_activadas()
returns boolean
language sql
security definer
set search_path = public
as $$
  select coalesce(
    (
      select "Notificaciones_activadas"
      from public."Usuario"
      where "auth_user_id" = auth.uid()
      limit 1
    ),
    true
  );
$$;

grant execute on function public.mi_notificaciones_activadas() to authenticated;

create or replace function public.actualizar_notificaciones_activadas(p_activa boolean)
returns void
language sql
security definer
set search_path = public
as $$
  update public."Usuario"
  set "Notificaciones_activadas" = coalesce(p_activa, true)
  where "auth_user_id" = auth.uid();
$$;

grant execute on function public.actualizar_notificaciones_activadas(boolean) to authenticated;

notify pgrst, 'reload schema';
