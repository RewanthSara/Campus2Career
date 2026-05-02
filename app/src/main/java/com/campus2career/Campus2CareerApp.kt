package com.campus2career

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class Campus2CareerApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Global exception handler to log crash details before the process dies
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("C2C_CRASH", "=== UNCAUGHT EXCEPTION ===", throwable)
            Log.e("C2C_CRASH", "Thread: ${thread.name}")
            Log.e("C2C_CRASH", "Message: ${throwable.message}")
            throwable.cause?.let {
                Log.e("C2C_CRASH", "Cause: ${it.message}", it)
            }
            // Forward to default handler so the system can show the crash dialog
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}
