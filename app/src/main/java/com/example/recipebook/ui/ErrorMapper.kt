package com.example.recipebook.ui

/**
 * Делает сообщения Supabase/HTTP ошибок короткими и понятными пользователю.
 *
 * Важно: мы не показываем "Headers/URL" и прочий технический мусор.
 */
object ErrorMapper {

    fun map(t: Throwable): String {
        val raw = (t.message ?: t.toString()).trim()
        val msg = raw.substringBefore("URL:").trim() // Supabase часто дописывает URL/Headers

        // Частая проблема: забыли заменить YOUR_PROJECT / ключ
        if (msg.contains("Unable to resolve host", ignoreCase = true) ||
            msg.contains("your_project.supabase.co", ignoreCase = true) ||
            msg.contains("YOUR_PROJECT", ignoreCase = true)
        ) {
            return "Не настроен Supabase (URL/Anon key). Открой SupabaseClientProvider.kt и вставь свои данные проекта."
        }

        // Нажали кнопку с пустыми полями → Supabase трактует как анонимную регистрацию
        if (msg.contains("anonymous_provider_disabled", ignoreCase = true)) {
            return "Похоже, отправился запрос с пустыми данными. Введи Email и пароль и попробуй ещё раз."
        }

        // Rate limit на письма/регистрацию
        if (msg.contains("over_email_send_rate_limit", ignoreCase = true)) {
            val seconds = Regex("(\\d+)\\s*second", RegexOption.IGNORE_CASE)
                .find(msg)
                ?.groupValues
                ?.getOrNull(1)
            return if (seconds != null) {
                "Слишком часто отправляешь запросы. Подожди примерно $seconds сек. и попробуй снова."
            } else {
                "Слишком часто отправляешь запросы. Подожди немного и попробуй снова."
            }
        }

        // Неверные логин/пароль
        if (msg.contains("invalid login credentials", ignoreCase = true) ||
            msg.contains("Invalid login", ignoreCase = true)
        ) {
            return "Неверный Email или пароль."
        }

        // Нет таблиц в Supabase
        if (msg.contains("PGRST205", ignoreCase = true) && msg.contains("public.recipes", ignoreCase = true)) {
            return "В Supabase не найдена таблица 'recipes'. Создай таблицы из файла supabase_schema.sql (лежит в корне проекта)."
        }

        // Фолбэк
        return msg.ifBlank { "Произошла ошибка. Попробуй ещё раз." }
    }
}
