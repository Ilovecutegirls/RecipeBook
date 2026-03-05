# RecipeBook (Compose + Supabase)

## 1) Настрой Supabase

1. Создай проект в Supabase.
2. Включи Email/Password авторизацию: **Authentication → Providers → Email**.
3. Создай таблицы и политики: открой **SQL Editor** и выполни файл `supabase_schema.sql` (лежит в корне проекта).

## 2) Вставь URL и ключ

Открой файл:

`app/src/main/java/com/example/recipebook/data/supabase/SupabaseClientProvider.kt`

и замени:

- `SUPABASE_URL`
- `SUPABASE_ANON_KEY`

на значения из Supabase **Project settings → API**.

## 3) Запуск

Sync Gradle → Run.

Если при входе/регистрации видишь ошибку с `your_project.supabase.co` — значит URL/ключ ещё не вставлены.
