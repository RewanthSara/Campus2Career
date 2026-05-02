package com.campus2career.data.repository

import android.util.Log
import com.campus2career.data.model.ChatMessage
import com.campus2career.data.model.ChatRole
import com.campus2career.data.remote.GroqClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AIRepository @Inject constructor(
    private val groqClient: GroqClient,
) {
    private val chatHistory = mutableListOf<ChatMessage>()

    private val systemPrompt = """
You are Campus2Career AI Assistant — a professional career counselor and internship advisor.
You help students find internships, improve resumes, identify skill gaps, and prepare for interviews.
Be concise, actionable, and encouraging. Use bullet points when listing items.
    """.trimIndent()

    suspend fun sendChatMessage(userMessage: String): Result<String> {
        return try {
            chatHistory.add(ChatMessage(role = ChatRole.USER, content = userMessage))

            // Build conversation context from recent history
            val contextMessage = buildString {
                chatHistory.takeLast(10).forEach { msg ->
                    val label = if (msg.role == ChatRole.USER) "User" else "Assistant"
                    appendLine("$label: ${msg.content}")
                }
            }

            val reply = groqClient.chatCompletion(
                userMessage = contextMessage,
                systemPrompt = systemPrompt,
            )
            chatHistory.add(ChatMessage(role = ChatRole.ASSISTANT, content = reply))
            Result.success(reply)
        } catch (e: Exception) {
            Log.e("AIRepository", "Chat error: ${e.message}", e)
            chatHistory.add(ChatMessage(role = ChatRole.ASSISTANT, content = "Sorry, I encountered an error. Please try again."))
            Result.failure(e)
        }
    }

    suspend fun analyzeResume(resumeText: String): Result<String> {
        return try {
            val prompt = """
Analyze this resume and provide:
1. Overall Score (0-100)
2. Key Strengths (3-5 points)
3. Areas for Improvement (3-5 points)
4. Actionable Suggestions (3-5 points)
5. Missing Keywords for tech industry

Format your response in clear sections with bullet points.

Resume:
$resumeText
            """.trimIndent()

            val response = groqClient.chatCompletion(
                userMessage = prompt,
                systemPrompt = "You are an expert career counselor and resume reviewer. Provide detailed, actionable feedback.",
            )
            Result.success(response)
        } catch (e: Exception) {
            Log.e("AIRepository", "Resume analysis error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Generate quiz questions for Skill Lab.
     */
    suspend fun generateQuizQuestions(topic: String, count: Int = 20): Result<String> {
        return try {
            val prompt = """
Generate exactly $count multiple-choice questions about "$topic" for a skill assessment.

Format EACH question EXACTLY like this (use this exact format, no variations):
Q: [question text]
A) [option 1]
B) [option 2]
C) [option 3]
D) [option 4]
ANSWER: [correct letter A/B/C/D]

Requirements:
- Questions should range from beginner to advanced difficulty
- Cover practical, real-world knowledge
- Each question must have exactly 4 options
- Only one correct answer per question
- Number questions Q1 through Q$count
            """.trimIndent()

            val response = groqClient.chatCompletion(
                userMessage = prompt,
                systemPrompt = "You are a skill assessment expert. Generate high-quality multiple-choice questions. Follow the exact format specified.",
            )
            Result.success(response)
        } catch (e: Exception) {
            Log.e("AIRepository", "Quiz generation error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Generate a detailed review of quiz performance.
     */
    suspend fun generateQuizReview(topic: String, score: Int, total: Int, wrongQuestions: List<String>): Result<String> {
        return try {
            val prompt = """
The student scored $score out of $total in a "$topic" skill assessment.

Questions they got wrong:
${wrongQuestions.joinToString("\n") { "- $it" }}

Please provide:
1. **Overall Performance Rating** (Beginner/Intermediate/Advanced/Expert)
2. **Strengths** - What they likely know well based on their score
3. **Areas to Improve** - Specific sub-topics to focus on based on wrong answers
4. **Study Recommendations** - 3-5 specific resources or approaches to improve
5. **Next Steps** - What they should do to level up in this topic

Be encouraging but honest. Format with clear sections and bullet points.
            """.trimIndent()

            val response = groqClient.chatCompletion(
                userMessage = prompt,
                systemPrompt = "You are a career coach providing performance reviews for skill assessments. Be encouraging but specific.",
            )
            Result.success(response)
        } catch (e: Exception) {
            Log.e("AIRepository", "Quiz review error: ${e.message}", e)
            Result.failure(e)
        }
    }

    fun clearChatHistory() {
        chatHistory.clear()
    }

    fun getChatHistory(): List<ChatMessage> = chatHistory.toList()
}
