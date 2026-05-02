package com.campus2career.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Groq AI client using the OpenAI-compatible REST API.
 * Base URL: https://api.groq.com/openai/v1
 * Uses fast inference with Llama 3.3 70B model.
 */
@Singleton
class GroqClient @Inject constructor() {

    private var apiKey: String = ""
    private var modelName: String = "llama-3.3-70b-versatile"

    fun configure(apiKey: String, modelName: String = "llama-3.3-70b-versatile") {
        this.apiKey = apiKey
        this.modelName = modelName
    }

    /**
     * Send a chat completion request.
     * @param systemPrompt Optional system message to set context.
     * @param userMessage The user's message/prompt.
     * @return The assistant's response text.
     */
    suspend fun chatCompletion(
        userMessage: String,
        systemPrompt: String? = null,
    ): String = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            throw IllegalStateException("Groq API key is not configured. Check local.properties.")
        }

        val url = "https://api.groq.com/openai/v1/chat/completions"

        val messages = mutableListOf<GroqMessage>()
        systemPrompt?.let {
            messages.add(GroqMessage(role = "system", content = it))
        }
        messages.add(GroqMessage(role = "user", content = userMessage))

        val requestBody = GroqRequest(
            model = modelName,
            messages = messages,
            temperature = 0.7,
            maxTokens = 4096,
        )

        val jsonBody = groqJson.encodeToString(requestBody)

        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $apiKey")
            doOutput = true
            connectTimeout = 30_000
            readTimeout = 60_000
        }

        try {
            // Write request body
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(jsonBody)
                writer.flush()
            }

            val responseCode = connection.responseCode

            if (responseCode != HttpURLConnection.HTTP_OK) {
                val errorBody = try {
                    connection.errorStream?.let { stream ->
                        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
                    } ?: "No error body"
                } catch (e: Exception) {
                    "Could not read error body: ${e.message}"
                }
                Log.e("GroqClient", "API error ($responseCode): $errorBody")
                throw RuntimeException("Groq API error ($responseCode): $errorBody")
            }

            // Read response
            val responseBody = BufferedReader(
                InputStreamReader(connection.inputStream, Charsets.UTF_8)
            ).use { it.readText() }

            // Parse response
            val response = groqJson.decodeFromString<GroqResponse>(responseBody)
            val text = response.choices
                ?.firstOrNull()
                ?.message
                ?.content

            text ?: throw RuntimeException("Empty response from Groq API")
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private val groqJson = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
}

// ── Request / Response DTOs (OpenAI-compatible format) ───────────

@Serializable
data class GroqRequest(
    val model: String,
    val messages: List<GroqMessage>,
    val temperature: Double = 0.7,
    @SerialName("max_tokens") val maxTokens: Int = 4096,
)

@Serializable
data class GroqMessage(
    val role: String,
    val content: String,
)

@Serializable
data class GroqResponse(
    val choices: List<GroqChoice>? = null,
)

@Serializable
data class GroqChoice(
    val message: GroqMessage? = null,
    val index: Int = 0,
)
