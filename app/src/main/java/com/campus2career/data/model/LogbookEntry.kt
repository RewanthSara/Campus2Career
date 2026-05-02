package com.campus2career.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LogbookEntry(
    val id: String = "",
    @SerialName("student_id") val studentId: String = "",
    @SerialName("internship_id") val internshipId: String? = null,
    val date: String = "",
    val title: String = "",
    val description: String? = null,
    @SerialName("hours_worked") val hoursWorked: Double = 8.0,
    @SerialName("skills_learned") val skillsLearned: List<String>? = null,
    @SerialName("created_at") val createdAt: String = "",
)

data class LogbookStats(
    val totalEntries: Int = 0,
    val totalHours: Double = 0.0,
    val skillsLearned: List<String> = emptyList(),
    val currentStreak: Int = 0,
)
