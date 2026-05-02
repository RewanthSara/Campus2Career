package com.campus2career.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ApplicationStatus {
    @SerialName("pending") PENDING,
    @SerialName("reviewed") REVIEWED,
    @SerialName("shortlisted") SHORTLISTED,
    @SerialName("accepted") ACCEPTED,
    @SerialName("rejected") REJECTED,
    @SerialName("withdrawn") WITHDRAWN
}

@Serializable
data class Application(
    val id: String = "",
    @SerialName("internship_id") val internshipId: String = "",
    @SerialName("student_id") val studentId: String = "",
    @SerialName("cover_letter") val coverLetter: String? = null,
    @SerialName("resume_url") val resumeUrl: String? = null,
    val status: ApplicationStatus = ApplicationStatus.PENDING,
    @SerialName("applied_at") val appliedAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    val internship: Internship? = null,
    val student: UserProfile? = null,
)
