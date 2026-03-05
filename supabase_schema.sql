-- Supabase schema for RecipeBook
--
-- 1) Открой Supabase Dashboard → SQL Editor
-- 2) Вставь этот файл целиком и выполни

-- Нужно для gen_random_uuid()
create extension if not exists pgcrypto;

-- Recipes
create table if not exists public.recipes (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  title text not null,
  description text not null default '',
  image_url text,
  created_at timestamptz not null default now()
);

-- Ingredients
create table if not exists public.recipe_ingredients (
  id uuid primary key default gen_random_uuid(),
  recipe_id uuid not null references public.recipes(id) on delete cascade,
  name text not null,
  amount text,
  position int not null default 0
);

-- Steps
create table if not exists public.recipe_steps (
  id uuid primary key default gen_random_uuid(),
  recipe_id uuid not null references public.recipes(id) on delete cascade,
  text text not null,
  position int not null default 0
);

-- Индексы
create index if not exists idx_recipes_user_id on public.recipes(user_id);
create index if not exists idx_ingredients_recipe_id on public.recipe_ingredients(recipe_id);
create index if not exists idx_steps_recipe_id on public.recipe_steps(recipe_id);

-- RLS
alter table public.recipes enable row level security;
alter table public.recipe_ingredients enable row level security;
alter table public.recipe_steps enable row level security;

-- Политики: пользователь видит/меняет только свои рецепты
drop policy if exists "recipes_select_own" on public.recipes;
create policy "recipes_select_own" on public.recipes
  for select using (auth.uid() = user_id);

drop policy if exists "recipes_insert_own" on public.recipes;
create policy "recipes_insert_own" on public.recipes
  for insert with check (auth.uid() = user_id);

drop policy if exists "recipes_update_own" on public.recipes;
create policy "recipes_update_own" on public.recipes
  for update using (auth.uid() = user_id) with check (auth.uid() = user_id);

drop policy if exists "recipes_delete_own" on public.recipes;
create policy "recipes_delete_own" on public.recipes
  for delete using (auth.uid() = user_id);

-- Ingredients/Steps: доступ через рецепт пользователя
drop policy if exists "ingredients_select" on public.recipe_ingredients;
create policy "ingredients_select" on public.recipe_ingredients
  for select using (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  );

drop policy if exists "ingredients_insert" on public.recipe_ingredients;
create policy "ingredients_insert" on public.recipe_ingredients
  for insert with check (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  );

drop policy if exists "ingredients_update" on public.recipe_ingredients;
create policy "ingredients_update" on public.recipe_ingredients
  for update using (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  ) with check (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  );

drop policy if exists "ingredients_delete" on public.recipe_ingredients;
create policy "ingredients_delete" on public.recipe_ingredients
  for delete using (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  );

drop policy if exists "steps_select" on public.recipe_steps;
create policy "steps_select" on public.recipe_steps
  for select using (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  );

drop policy if exists "steps_insert" on public.recipe_steps;
create policy "steps_insert" on public.recipe_steps
  for insert with check (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  );

drop policy if exists "steps_update" on public.recipe_steps;
create policy "steps_update" on public.recipe_steps
  for update using (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  ) with check (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  );

drop policy if exists "steps_delete" on public.recipe_steps;
create policy "steps_delete" on public.recipe_steps
  for delete using (
    exists (select 1 from public.recipes r where r.id = recipe_id and r.user_id = auth.uid())
  );
