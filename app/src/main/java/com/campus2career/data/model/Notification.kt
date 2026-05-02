package com.campus2career.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class NotificationType {
    @SerialName("application_update") APPLICATION_UPDATE,
    @SerialName("new_internship") NEW_INTERNSHIP,
    @SerialName("assignment_alert") ASSIGNMENT_ALERT,
    @SerialName("system") SYSTEM,
    @SerialName("message") MESSAGE
}

@Serializable
data class Notification(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val type: NotificationType = NotificationType.SYSTEM,
    val title: String = "",
    val message: String = "",
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("action_url") val actionUrl: String? = null,
    @SerialName("created_at") val createdAt: String = "",
)
