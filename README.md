# RecipeBook (Android + Kotlin + Jetpack Compose + Supabase)

Исправленная сборка:
- JVM target выровнен: Java/Kotlin = 17 (compileOptions + jvmTarget + toolchain)

## Запуск
1) Открой проект в Android Studio
2) Settings → Gradle → Gradle JDK = Embedded JDK 17
3) Вставь SUPABASE_URL и SUPABASE_KEY (anon) в:
   app/src/main/java/com/example/recipebook/data/SupabaseProvider.kt
4) Supabase Dashboard → Authentication → URL Configuration:
   Redirect URL: recipebook://reset
