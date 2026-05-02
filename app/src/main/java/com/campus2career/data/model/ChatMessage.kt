package com.campus2career.data.model

data class ChatMessage(
    val id: String = "",
    val role: ChatRole = ChatRole.USER,
    val content: String = "",
    val timestamp: String = "",
)

enum class ChatRole { USER, ASSISTANT }

data class ResumeAnalysis(
    val score: Int = 0,
    val strengths: List<String> = emptyList(),
    val weaknesses: List<String> = emptyList(),
    val suggestions: List<String> = emptyList(),
    val keywordsMissing: List<String> = emptyList(),
)

data class SkillGap(
    val skill: String = "",
    val currentLevel: Int = 0,
    val requiredLevel: Int = 0,
    val resources: List<String> = emptyList(),
)
