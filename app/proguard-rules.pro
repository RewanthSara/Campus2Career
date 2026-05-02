# Add project specific ProGuard rules here.
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes RuntimeVisibleAnnotations

# Supabase / Ktor
-keep class io.github.jan.supabase.** { *; }
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**

# Firebase
-keep class com.google.firebase.** { *; }

# Kotlin Serialization
-keepclassmembers class com.campus2career.data.model.** {
    *;
}

# Generative AI
-keep class com.google.ai.** { *; }
