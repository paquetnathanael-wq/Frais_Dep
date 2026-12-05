-- À exécuter une fois dans Supabase : SQL Editor > New query
create table if not exists public.frais (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  date date not null,
  label text not null,
  advanced numeric(10,2) not null default 0,
  declared numeric(10,2) not null default 0,
  refunded numeric(10,2) not null default 0,
  status text not null default 'Payé' check (status in ('Payé','Déclaré','Remboursé')),
  service text not null default '',
  decl_date date,
  note text not null default '',
  created_at timestamptz not null default now()
);
create index if not exists frais_user_date on public.frais(user_id, date desc);
alter table public.frais enable row level security;
create policy "frais_select_own" on public.frais for select using (user_id = auth.uid());
create policy "frais_insert_own" on public.frais for insert with check (user_id = auth.uid());
create policy "frais_update_own" on public.frais for update using (user_id = auth.uid()) with check (user_id = auth.uid());
create policy "frais_delete_own" on public.frais for delete using (user_id = auth.uid());
