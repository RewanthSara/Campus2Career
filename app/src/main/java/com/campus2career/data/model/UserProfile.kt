package com.campus2career.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ==============================================
// Campus2Career — Core Data Models
// 1:1 mapping from types/index.ts
// ==============================================

@Serializable
enum class UserRole {
    @SerialName("student") STUDENT,
    @SerialName("company") COMPANY,
    @SerialName("faculty") FACULTY
}

@Serializable
data class UserProfile(
    val id: String = "",
    @SerialName("firebase_uid") val firebaseUid: String = "",
    val email: String = "",
    @SerialName("full_name") val fullName: String = "",
    val role: UserRole = UserRole.STUDENT,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val phone: String? = null,
    val bio: String? = null,
    // Student fields
    val university: String? = null,
    val degree: String? = null,
    @SerialName("graduation_year") val graduationYear: Int? = null,
    val skills: List<String>? = null,
    @SerialName("resume_url") val resumeUrl: String? = null,
    val cgpa: Double? = null,
    // Company fields
    @SerialName("company_name") val companyName: String? = null,
    val industry: String? = null,
    val website: String? = null,
    @SerialName("company_size") val companySize: String? = null,
    val location: String? = null,
    @SerialName("logo_url") val logoUrl: String? = null,
    // Faculty fields
    val department: String? = null,
    val designation: String? = null,
    val specialization: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)
