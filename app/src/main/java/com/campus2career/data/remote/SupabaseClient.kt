package com.campus2career.data.remote

import android.util.Log
import com.campus2career.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClientProvider {

    val client: SupabaseClient by lazy {
        try {
            val url = BuildConfig.SUPABASE_URL
            val key = BuildConfig.SUPABASE_ANON_KEY

            if (url.isBlank() || key.isBlank()) {
                Log.e("SupabaseClient", "SUPABASE_URL or SUPABASE_ANON_KEY is empty! Check local.properties.")
            }

            createSupabaseClient(
                supabaseUrl = url,
                supabaseKey = key,
            ) {
                install(Postgrest)
                install(Storage)
            }
        } catch (e: Exception) {
            Log.e("SupabaseClient", "Failed to create Supabase client", e)
            throw e
        }
    }
}
