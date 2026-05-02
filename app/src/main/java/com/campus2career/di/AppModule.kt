package com.campus2career.di

import android.util.Log
import com.campus2career.BuildConfig
import com.campus2career.data.remote.GroqClient
import com.campus2career.data.remote.SupabaseClientProvider
import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.e("AppModule", "Failed to initialize FirebaseAuth", e)
            throw e
        }
    }

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient = SupabaseClientProvider.client

    @Provides
    @Singleton
    fun provideGroqClient(): GroqClient {
        val apiKey = BuildConfig.GROQ_API_KEY
        if (apiKey.isBlank()) {
            Log.w("AppModule", "GROQ_API_KEY is blank. AI features will fail.")
        }
        return GroqClient().apply {
            configure(
                apiKey = apiKey,
                modelName = "llama-3.3-70b-versatile",
            )
        }
    }
}
