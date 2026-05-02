package com.campus2career.data.repository

import com.campus2career.data.model.ApiResponse
import com.campus2career.data.model.UserProfile
import com.campus2career.data.model.UserRole
import com.campus2career.data.remote.FirebaseAuthClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val supabase: SupabaseClient,
) {
    val currentUser: FirebaseUser? get() = firebaseAuth.currentUser

    fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<String> {
        return FirebaseAuthClient.signInWithEmail(email, password)
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<String> {
        return FirebaseAuthClient.signUpWithEmail(email, password)
    }

    suspend fun signInWithGoogle(idToken: String): Result<String> {
        return FirebaseAuthClient.signInWithGoogleCredential(idToken)
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return FirebaseAuthClient.sendPasswordResetEmail(email)
    }

    fun signOut() {
        FirebaseAuthClient.signOut()
    }

    suspend fun fetchProfile(uid: String): ApiResponse<UserProfile> {
        return try {
            val result = supabase.postgrest["users"]
                .select { filter { eq("firebase_uid", uid) } }
                .decodeSingle<UserProfile>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getUserRole(uid: String): UserRole? {
        return try {
            val result = supabase.postgrest["users"]
                .select { filter { eq("firebase_uid", uid) } }
                .decodeSingle<UserProfile>()
            result.role
        } catch (e: Exception) {
            null
        }
    }
}
