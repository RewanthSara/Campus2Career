package com.campus2career.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus2career.data.model.ChatMessage
import com.campus2career.data.model.ChatRole
import com.campus2career.data.repository.AIRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AIViewModel @Inject constructor(
    private val aiRepository: AIRepository,
) : ViewModel() {

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    private val _resumeAnalysis = MutableStateFlow<String?>(null)
    val resumeAnalysis: StateFlow<String?> = _resumeAnalysis.asStateFlow()

    private val _analysisLoading = MutableStateFlow(false)
    val analysisLoading: StateFlow<Boolean> = _analysisLoading.asStateFlow()

    // Quiz generation
    private val _quizRawText = MutableStateFlow<String?>(null)
    val quizRawText: StateFlow<String?> = _quizRawText.asStateFlow()

    private val _quizLoading = MutableStateFlow(false)
    val quizLoading: StateFlow<Boolean> = _quizLoading.asStateFlow()

    private val _quizReview = MutableStateFlow<String?>(null)
    val quizReview: StateFlow<String?> = _quizReview.asStateFlow()

    private val _reviewLoading = MutableStateFlow(false)
    val reviewLoading: StateFlow<Boolean> = _reviewLoading.asStateFlow()

    fun sendMessage(content: String) {
        viewModelScope.launch {
            val userMsg = ChatMessage(
                id = System.currentTimeMillis().toString(),
                role = ChatRole.USER,
                content = content,
                timestamp = System.currentTimeMillis().toString(),
            )
            _chatMessages.update { it + userMsg }
            _isTyping.value = true

            val result = aiRepository.sendChatMessage(content)
            _isTyping.value = false

            result.onSuccess { reply ->
                val assistantMsg = ChatMessage(
                    id = (System.currentTimeMillis() + 1).toString(),
                    role = ChatRole.ASSISTANT,
                    content = reply,
                    timestamp = System.currentTimeMillis().toString(),
                )
                _chatMessages.update { it + assistantMsg }
            }
            result.onFailure {
                val errorMsg = ChatMessage(
                    id = (System.currentTimeMillis() + 1).toString(),
                    role = ChatRole.ASSISTANT,
                    content = "Sorry, I encountered an error. Please try again.",
                    timestamp = System.currentTimeMillis().toString(),
                )
                _chatMessages.update { it + errorMsg }
            }
        }
    }

    fun analyzeResume(resumeText: String) {
        viewModelScope.launch {
            _analysisLoading.value = true
            _resumeAnalysis.value = null
            val result = aiRepository.analyzeResume(resumeText)
            result.onSuccess { _resumeAnalysis.value = it }
            result.onFailure { _resumeAnalysis.value = "Error: ${it.message}" }
            _analysisLoading.value = false
        }
    }

    fun generateQuiz(topic: String, count: Int = 20) {
        viewModelScope.launch {
            _quizLoading.value = true
            _quizRawText.value = null
            _quizReview.value = null
            val result = aiRepository.generateQuizQuestions(topic, count)
            result.onSuccess { _quizRawText.value = it }
            result.onFailure {
                Log.e("AIViewModel", "Quiz generation failed", it)
                _quizRawText.value = null
            }
            _quizLoading.value = false
        }
    }

    fun generateReview(topic: String, score: Int, total: Int, wrongQuestions: List<String>) {
        viewModelScope.launch {
            _reviewLoading.value = true
            _quizReview.value = null
            val result = aiRepository.generateQuizReview(topic, score, total, wrongQuestions)
            result.onSuccess { _quizReview.value = it }
            result.onFailure { _quizReview.value = "Could not generate review: ${it.message}" }
            _reviewLoading.value = false
        }
    }

    fun clearQuiz() {
        _quizRawText.value = null
        _quizReview.value = null
    }

    fun clearChat() {
        aiRepository.clearChatHistory()
        _chatMessages.value = emptyList()
    }
}
