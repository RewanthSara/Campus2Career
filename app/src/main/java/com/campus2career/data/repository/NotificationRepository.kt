package com.campus2career.data.repository

import com.campus2career.data.model.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val supabase: SupabaseClient,
) {
    suspend fun getNotifications(userId: String, unreadOnly: Boolean = false): ApiResponse<List<Notification>> {
        return try {
            val result = supabase.postgrest["notifications"]
                .select {
                    filter {
                        eq("user_id", userId)
                        if (unreadOnly) eq("is_read", false)
                    }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<Notification>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getUnreadCount(userId: String): Int {
        return try {
            supabase.postgrest["notifications"]
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("is_read", false)
                    }
                }
                .decodeList<Notification>()
                .size
        } catch (e: Exception) {
            0
        }
    }

    suspend fun markAsRead(id: String): ApiResponse<Unit> {
        return try {
            supabase.postgrest["notifications"]
                .update(mapOf("is_read" to "true")) { filter { eq("id", id) } }
            ApiResponse(data = Unit, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun markAllAsRead(userId: String): ApiResponse<Unit> {
        return try {
            supabase.postgrest["notifications"]
                .update(mapOf("is_read" to "true")) {
                    filter {
                        eq("user_id", userId)
                        eq("is_read", false)
                    }
                }
            ApiResponse(data = Unit, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun deleteNotification(id: String): ApiResponse<Unit> {
        return try {
            supabase.postgrest["notifications"].delete { filter { eq("id", id) } }
            ApiResponse(data = Unit, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun createNotification(
        userId: String,
        type: NotificationType,
        title: String,
        message: String,
        actionUrl: String? = null,
    ): ApiResponse<Notification> {
        return try {
            val notif = Notification(
                userId = userId,
                type = type,
                title = title,
                message = message,
                actionUrl = actionUrl,
            )
            val result = supabase.postgrest["notifications"]
                .insert(notif)
                .decodeSingle<Notification>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }
}
