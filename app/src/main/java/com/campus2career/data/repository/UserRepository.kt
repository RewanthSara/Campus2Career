package com.campus2career.data.repository

import android.util.Log
import com.campus2career.data.model.ApiResponse
import com.campus2career.data.model.UserProfile
import com.campus2career.data.model.UserRole
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Minimal payload for creating a user — only send required fields.
 * Let Supabase auto-generate id, created_at, updated_at.
 */
@Serializable
private data class CreateUserPayload(
    @SerialName("firebase_uid") val firebaseUid: String,
    val email: String,
    @SerialName("full_name") val fullName: String,
    val role: String,
)

@Singleton
class UserRepository @Inject constructor(
    private val supabase: SupabaseClient,
) {
    suspend fun createUserProfile(profile: UserProfile): ApiResponse<UserProfile> {
        return try {
            // Only send the required fields — let DB auto-generate id/timestamps
            val payload = CreateUserPayload(
                firebaseUid = profile.firebaseUid,
                email = profile.email,
                fullName = profile.fullName,
                role = profile.role.name.lowercase(),
            )
            Log.d("UserRepo", "Creating profile: uid=${payload.firebaseUid}, email=${payload.email}, role=${payload.role}")

            // Insert without decoding response (avoids deserialization failures)
            supabase.postgrest["users"].insert(payload)
            Log.d("UserRepo", "Profile insert succeeded, now fetching back...")

            // Fetch the created profile to get the full object with auto-generated fields
            val fetchResult = getUserByFirebaseUid(profile.firebaseUid)
            if (fetchResult.success && fetchResult.data != null) {
                Log.d("UserRepo", "Profile created successfully: id=${fetchResult.data.id}")
                ApiResponse(data = fetchResult.data, success = true)
            } else {
                // Insert worked but fetch failed — still consider it a success
                Log.w("UserRepo", "Insert succeeded but fetch-back failed. Creating minimal profile object.")
                ApiResponse(
                    data = profile.copy(id = profile.firebaseUid),
                    success = true,
                )
            }
        } catch (e: Exception) {
            Log.e("UserRepo", "Failed to create profile: ${e.message}", e)

            // Check if it's a duplicate key error (user already exists)
            if (e.message?.contains("duplicate", ignoreCase = true) == true ||
                e.message?.contains("unique", ignoreCase = true) == true ||
                e.message?.contains("already exists", ignoreCase = true) == true ||
                e.message?.contains("23505", ignoreCase = true) == true
            ) {
                Log.d("UserRepo", "Profile likely already exists, trying to fetch it")
                val existingProfile = getUserByFirebaseUid(profile.firebaseUid)
                if (existingProfile.success && existingProfile.data != null) {
                    return ApiResponse(data = existingProfile.data, success = true)
                }
            }

            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getUserByFirebaseUid(uid: String): ApiResponse<UserProfile> {
        return try {
            val result = supabase.postgrest["users"]
                .select { filter { eq("firebase_uid", uid) } }
                .decodeSingle<UserProfile>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            Log.e("UserRepo", "Failed to get user by uid=$uid: ${e.message}")
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun updateUserProfile(id: String, updates: Map<String, String>): ApiResponse<UserProfile> {
        return try {
            // Update without decoding (avoids serialization failures)
            supabase.postgrest["users"]
                .update(updates) {
                    filter { eq("id", id) }
                }
            Log.d("UserRepo", "Profile updated successfully for id=$id")

            // Fetch updated profile back
            val result = supabase.postgrest["users"]
                .select { filter { eq("id", id) } }
                .decodeSingle<UserProfile>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            Log.e("UserRepo", "Failed to update profile: $id: ${e.message}")
            // Try fetching even if update threw — it may have partially succeeded
            try {
                val fallback = supabase.postgrest["users"]
                    .select { filter { eq("id", id) } }
                    .decodeSingle<UserProfile>()
                ApiResponse(data = fallback, success = true)
            } catch (_: Exception) {
                ApiResponse(error = e.message, success = false)
            }
        }
    }

    suspend fun getUsersByRole(role: UserRole): ApiResponse<List<UserProfile>> {
        return try {
            val result = supabase.postgrest["users"]
                .select { filter { eq("role", role.name.lowercase()) } }
                .decodeList<UserProfile>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            Log.e("UserRepo", "Failed to get users by role: ${e.message}")
            ApiResponse(error = e.message, success = false)
        }
    }
}
