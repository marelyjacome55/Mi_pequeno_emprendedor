-- Agrega la preferencia de 2FA por correo y sus funciones de lectura/actualización.
-- Ejecutar en el SQL Editor de Supabase.
alter table public."Usuario"
  add column if not exists "2FA" boolean not null default false;

create or replace function public.mi_2fa_activado()
returns boolean
language sql
security definer
set search_path = public
as $$
  select coalesce(
    (
      select "2FA"
      from public."Usuario"
      where "auth_user_id" = auth.uid()
      limit 1
    ),
    true
  );
$$;

grant execute on function public.mi_2fa_activado() to authenticated;

create or replace function public.actualizar_2fa(p_activa boolean)
returns void
language sql
security definer
set search_path = public
as $$
  update public."Usuario"
  set "2FA" = coalesce(p_activa, true)
  where "auth_user_id" = auth.uid();
$$;

grant execute on function public.actualizar_2fa(boolean) to authenticated;

notify pgrst, 'reload schema';
