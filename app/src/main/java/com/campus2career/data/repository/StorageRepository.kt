package com.campus2career.data.repository

import com.campus2career.data.model.ApiResponse
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageRepository @Inject constructor(
    private val supabase: SupabaseClient,
) {
    suspend fun uploadFile(
        bucket: String,
        path: String,
        data: ByteArray,
    ): ApiResponse<String> {
        return try {
            supabase.storage[bucket].upload(path, data) {
                upsert = true
            }
            val url = supabase.storage[bucket].publicUrl(path)
            ApiResponse(data = url, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun uploadResume(userId: String, data: ByteArray, extension: String): ApiResponse<String> {
        return uploadFile("resumes", "$userId/resume.$extension", data)
    }

    suspend fun uploadAvatar(userId: String, data: ByteArray, extension: String): ApiResponse<String> {
        return uploadFile("avatars", "$userId/avatar.$extension", data)
    }

    suspend fun uploadCompanyLogo(userId: String, data: ByteArray, extension: String): ApiResponse<String> {
        return uploadFile("logos", "$userId/logo.$extension", data)
    }

    suspend fun uploadAssignmentFile(
        userId: String,
        assignmentId: String,
        data: ByteArray,
        extension: String,
    ): ApiResponse<String> {
        val path = "$assignmentId/$userId/${System.currentTimeMillis()}.$extension"
        return uploadFile("assignments", path, data)
    }

    suspend fun deleteFile(bucket: String, path: String): ApiResponse<Unit> {
        return try {
            supabase.storage[bucket].delete(path)
            ApiResponse(data = Unit, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    fun getPublicUrl(bucket: String, path: String): String {
        return supabase.storage[bucket].publicUrl(path)
    }
}
