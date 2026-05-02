package com.campus2career.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class AssignmentStatus {
    @SerialName("active") ACTIVE,
    @SerialName("completed") COMPLETED,
    @SerialName("overdue") OVERDUE
}

@Serializable
data class Assignment(
    val id: String = "",
    @SerialName("faculty_id") val facultyId: String = "",
    @SerialName("student_id") val studentId: String? = null,
    val title: String = "",
    val description: String? = null,
    @SerialName("due_date") val dueDate: String? = null,
    @SerialName("max_score") val maxScore: Int? = null,
    val status: AssignmentStatus = AssignmentStatus.ACTIVE,
    @SerialName("created_at") val createdAt: String = "",
    val faculty: UserProfile? = null,
    val student: UserProfile? = null,
)

@Serializable
data class Submission(
    val id: String = "",
    @SerialName("assignment_id") val assignmentId: String = "",
    @SerialName("student_id") val studentId: String = "",
    @SerialName("file_url") val fileUrl: String? = null,
    val content: String? = null,
    val grade: String? = null,
    val feedback: String? = null,
    @SerialName("submitted_at") val submittedAt: String = "",
    val assignment: Assignment? = null,
    val student: UserProfile? = null,
)
