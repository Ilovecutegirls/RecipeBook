package com.example.recipebook.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseProvider {
    // ВАЖНО: вставь сюда значения из Supabase → Project settings → API
    // URL выглядит примерно так: https://xxxxxx.supabase.co
    private const val SUPABASE_URL = "https://uxmvoapkiolbsjzmpgxy.supabase.co"
    // anon public key (не service_role!)
    private const val SUPABASE_KEY = "sb_publishable_1F90zcyw5P1Z0yG1EQIH-g_VUXP-Lli"

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            install(Auth)
            install(Postgrest)
        }
    }
}
