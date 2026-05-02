package com.campus2career.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class InternshipStatus {
    @SerialName("active") ACTIVE,
    @SerialName("closed") CLOSED,
    @SerialName("draft") DRAFT
}

@Serializable
enum class InternshipType {
    @SerialName("remote") REMOTE,
    @SerialName("onsite") ONSITE,
    @SerialName("hybrid") HYBRID
}

@Serializable
data class Internship(
    val id: String = "",
    @SerialName("company_id") val companyId: String? = null,
    val title: String = "",
    val description: String = "",
    val requirements: List<String>? = null,
    @SerialName("skills_required") val skillsRequired: List<String>? = null,
    val type: InternshipType = InternshipType.REMOTE,
    val location: String? = null,
    @SerialName("stipend_min") val stipendMin: Int? = null,
    @SerialName("stipend_max") val stipendMax: Int? = null,
    @SerialName("duration_months") val durationMonths: Int = 3,
    @SerialName("start_date") val startDate: String? = null,
    @SerialName("application_deadline") val applicationDeadline: String? = null,
    @SerialName("max_applicants") val maxApplicants: Int? = null,
    val status: InternshipStatus = InternshipStatus.ACTIVE,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    val company: UserProfile? = null,
)
