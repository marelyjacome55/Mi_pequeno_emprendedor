-- Devuelve el Usuario_id (bigint) del usuario autenticado.
-- Ejecutar en el SQL Editor de Supabase.
create or replace function public.mi_usuario_id()
returns bigint
language sql
security definer
set search_path = public
as $$
  select "Usuario_id"
  from public."Usuario"
  where "auth_user_id" = auth.uid()
  limit 1;
$$;

grant execute on function public.mi_usuario_id() to authenticated;

notify pgrst, 'reload schema';
