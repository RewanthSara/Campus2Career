package com.campus2career.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
data class ChatConversation(
    val id: String = "",
    @SerialName("participant_1") val participant1: String = "",
    @SerialName("participant_2") val participant2: String = "",
    @SerialName("participant_1_name") val participant1Name: String = "",
    @SerialName("participant_2_name") val participant2Name: String = "",
    @SerialName("last_message") val lastMessage: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)

@Serializable
data class ChatMessage(
    val id: String = "",
    @SerialName("conversation_id") val conversationId: String = "",
    @SerialName("sender_id") val senderId: String = "",
    @SerialName("sender_name") val senderName: String = "",
    val content: String = "",
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
private data class CreateConversationPayload(
    @SerialName("participant_1") val participant1: String,
    @SerialName("participant_2") val participant2: String,
    @SerialName("participant_1_name") val participant1Name: String,
    @SerialName("participant_2_name") val participant2Name: String,
    @SerialName("last_message") val lastMessage: String = "",
)

@Serializable
private data class CreateMessagePayload(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("sender_name") val senderName: String,
    val content: String,
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val supabase: SupabaseClient,
) : ViewModel() {

    private val _conversations = MutableStateFlow<List<ChatConversation>>(emptyList())
    val conversations: StateFlow<List<ChatConversation>> = _conversations.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _currentConversationId = MutableStateFlow<String?>(null)
    val currentConversationId: StateFlow<String?> = _currentConversationId.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun loadConversations(userId: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val result = supabase.postgrest["conversations"]
                    .select {
                        filter {
                            or {
                                eq("participant_1", userId)
                                eq("participant_2", userId)
                            }
                        }
                        order("updated_at", Order.DESCENDING)
                    }
                    .decodeList<ChatConversation>()
                _conversations.value = result
                Log.d("ChatVM", "Loaded ${result.size} conversations")
            } catch (e: Exception) {
                Log.e("ChatVM", "Failed to load conversations: ${e.message}")
            } finally {
                _loading.value = false
            }
        }
    }

    fun startOrGetConversation(
        myId: String,
        myName: String,
        otherId: String,
        otherName: String,
        onConversationReady: (String) -> Unit,
    ) {
        viewModelScope.launch {
            try {
                // Check if conversation already exists
                val existing = supabase.postgrest["conversations"]
                    .select {
                        filter {
                            or {
                                and {
                                    eq("participant_1", myId)
                                    eq("participant_2", otherId)
                                }
                                and {
                                    eq("participant_1", otherId)
                                    eq("participant_2", myId)
                                }
                            }
                        }
                    }
                    .decodeList<ChatConversation>()

                if (existing.isNotEmpty()) {
                    _currentConversationId.value = existing.first().id
                    onConversationReady(existing.first().id)
                } else {
                    // Create new conversation
                    val payload = CreateConversationPayload(
                        participant1 = myId,
                        participant2 = otherId,
                        participant1Name = myName,
                        participant2Name = otherName,
                    )
                    supabase.postgrest["conversations"].insert(payload)

                    // Fetch back
                    val created = supabase.postgrest["conversations"]
                        .select {
                            filter {
                                eq("participant_1", myId)
                                eq("participant_2", otherId)
                            }
                        }
                        .decodeList<ChatConversation>()

                    if (created.isNotEmpty()) {
                        _currentConversationId.value = created.first().id
                        onConversationReady(created.first().id)
                    }
                }
            } catch (e: Exception) {
                Log.e("ChatVM", "Failed to start conversation: ${e.message}", e)
            }
        }
    }

    fun loadMessages(conversationId: String) {
        _currentConversationId.value = conversationId
        viewModelScope.launch {
            try {
                val result = supabase.postgrest["chat_messages"]
                    .select {
                        filter { eq("conversation_id", conversationId) }
                        order("created_at", Order.ASCENDING)
                    }
                    .decodeList<ChatMessage>()
                _messages.value = result
            } catch (e: Exception) {
                Log.e("ChatVM", "Failed to load messages: ${e.message}")
            }
        }
    }

    fun sendMessage(conversationId: String, senderId: String, senderName: String, content: String) {
        viewModelScope.launch {
            try {
                val payload = CreateMessagePayload(
                    conversationId = conversationId,
                    senderId = senderId,
                    senderName = senderName,
                    content = content,
                )
                supabase.postgrest["chat_messages"].insert(payload)

                // Update conversation's last message
                try {
                    supabase.postgrest["conversations"]
                        .update(mapOf("last_message" to content)) {
                            filter { eq("id", conversationId) }
                        }
                } catch (_: Exception) {}

                // Reload messages
                loadMessages(conversationId)
            } catch (e: Exception) {
                Log.e("ChatVM", "Failed to send message: ${e.message}", e)
            }
        }
    }

    fun startPolling(conversationId: String) {
        viewModelScope.launch {
            while (_currentConversationId.value == conversationId) {
                delay(3000) // Poll every 3 seconds
                loadMessages(conversationId)
            }
        }
    }

    fun stopPolling() {
        _currentConversationId.value = null
    }
}
