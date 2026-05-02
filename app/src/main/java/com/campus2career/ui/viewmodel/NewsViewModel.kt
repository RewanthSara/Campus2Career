package com.campus2career.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.intOrNull
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

@Serializable
data class DevToArticle(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val url: String = "",
    @SerialName("cover_image") val coverImage: String? = null,
    @SerialName("social_image") val socialImage: String? = null,
    @SerialName("readable_publish_date") val publishDate: String = "",
    @SerialName("reading_time_minutes") val readingTime: Int = 0,
    @SerialName("tag_list") val tags: List<String> = emptyList(),
    val user: DevToUser = DevToUser(),
    @SerialName("positive_reactions_count") val reactions: Int = 0,
    @SerialName("comments_count") val comments: Int = 0,
)

@Serializable
data class DevToUser(
    val name: String = "",
    val username: String = "",
    @SerialName("profile_image_90") val profileImage: String? = null,
)

data class NewsState(
    val articles: List<DevToArticle> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val selectedCategory: String = "latest",
    val lastRefreshed: Long = 0,
)

@HiltViewModel
class NewsViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(NewsState())
    val state: StateFlow<NewsState> = _state.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    val categories = listOf(
        "latest", "technology", "ai", "webdev", "android",
        "ios", "devops", "cloud", "cybersecurity", "machinelearning",
    )

    init {
        loadNews("latest")
        // Auto-refresh every 2 minutes
        viewModelScope.launch {
            while (true) {
                delay(120_000)
                val current = _state.value.selectedCategory
                Log.d("NewsVM", "Auto-refreshing news for $current")
                silentRefresh(current)
            }
        }
    }

    fun loadNews(category: String) {
        _state.update { it.copy(loading = true, error = null, selectedCategory = category) }
        viewModelScope.launch {
            try {
                val articles = fetchArticles(category)
                _state.update { it.copy(articles = articles, loading = false, lastRefreshed = System.currentTimeMillis()) }
                Log.d("NewsVM", "Loaded ${articles.size} articles for $category")
            } catch (e: Exception) {
                Log.e("NewsVM", "Failed to load news: ${e.message}", e)
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    private fun silentRefresh(category: String) {
        viewModelScope.launch {
            try {
                val articles = fetchArticles(category)
                if (articles.isNotEmpty()) {
                    _state.update { it.copy(articles = articles, lastRefreshed = System.currentTimeMillis()) }
                }
            } catch (_: Exception) { /* Silent fail on auto-refresh */ }
        }
    }

    private suspend fun fetchArticles(category: String): List<DevToArticle> = withContext(Dispatchers.IO) {
        // Fetch from multiple sources for richer content
        val allArticles = mutableListOf<DevToArticle>()

        // Source 1: Dev.to API — latest articles (no "top" filter = truly latest)
        try {
            val devToArticles = fetchDevTo(category)
            allArticles.addAll(devToArticles)
        } catch (e: Exception) {
            Log.e("NewsVM", "Dev.to fetch failed: ${e.message}")
        }

        // Source 2: Hacker News — top tech stories (always fresh)
        if (category == "latest" || category == "technology") {
            try {
                val hnArticles = fetchHackerNews()
                allArticles.addAll(hnArticles)
            } catch (e: Exception) {
                Log.e("NewsVM", "HN fetch failed: ${e.message}")
            }
        }

        // Shuffle to mix sources, then return
        allArticles.distinctBy { it.title }.shuffled().take(30)
    }

    /**
     * Dev.to API — free, no API key needed. Fetches latest published articles.
     */
    private fun fetchDevTo(category: String): List<DevToArticle> {
        val tag = if (category == "latest") "" else "tag=$category&"
        val apiUrl = "https://dev.to/api/articles?${tag}per_page=20&state=fresh"
        val connection = URL(apiUrl).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("User-Agent", "Campus2Career/1.0")
        connection.connectTimeout = 10000
        connection.readTimeout = 10000

        return try {
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().readText()
                json.decodeFromString<List<DevToArticle>>(response)
            } else {
                // Fallback without state=fresh
                connection.disconnect()
                val fallbackUrl = "https://dev.to/api/articles?${tag}per_page=20"
                val fallback = URL(fallbackUrl).openConnection() as HttpURLConnection
                fallback.requestMethod = "GET"
                fallback.setRequestProperty("Accept", "application/json")
                fallback.setRequestProperty("User-Agent", "Campus2Career/1.0")
                fallback.connectTimeout = 10000
                fallback.readTimeout = 10000
                try {
                    if (fallback.responseCode == HttpURLConnection.HTTP_OK) {
                        val resp = fallback.inputStream.bufferedReader().readText()
                        json.decodeFromString<List<DevToArticle>>(resp)
                    } else emptyList()
                } finally { fallback.disconnect() }
            }
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Hacker News API — free, no API key. Fetches newest stories with details.
     */
    private fun fetchHackerNews(): List<DevToArticle> {
        // Get top 10 newest story IDs
        val idsUrl = "https://hacker-news.firebaseio.com/v0/newstories.json?limitToFirst=10&orderBy=%22%24key%22"
        val idsConnection = URL(idsUrl).openConnection() as HttpURLConnection
        idsConnection.connectTimeout = 8000
        idsConnection.readTimeout = 8000

        val storyIds: List<Int> = try {
            if (idsConnection.responseCode == HttpURLConnection.HTTP_OK) {
                val idsResp = idsConnection.inputStream.bufferedReader().readText()
                json.decodeFromString<List<Int>>(idsResp).take(10)
            } else emptyList()
        } finally { idsConnection.disconnect() }

        // Fetch each story
        return storyIds.mapNotNull { storyId ->
            try {
                val storyUrl = "https://hacker-news.firebaseio.com/v0/item/$storyId.json"
                val conn = URL(storyUrl).openConnection() as HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                try {
                    if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                        val storyJson = conn.inputStream.bufferedReader().readText()
                        val obj = json.parseToJsonElement(storyJson).jsonObject
                        val title = obj["title"]?.jsonPrimitive?.content ?: return@mapNotNull null
                        val url = obj["url"]?.jsonPrimitive?.content ?: "https://news.ycombinator.com/item?id=$storyId"
                        val by = obj["by"]?.jsonPrimitive?.content ?: "HN User"
                        val score = obj["score"]?.jsonPrimitive?.intOrNull ?: 0

                        DevToArticle(
                            id = storyId,
                            title = title,
                            description = "via Hacker News • $score points",
                            url = url,
                            coverImage = null,
                            socialImage = null,
                            publishDate = "Today",
                            readingTime = 3,
                            tags = listOf("hackernews", "tech"),
                            user = DevToUser(name = by, username = by),
                            reactions = score,
                        )
                    } else null
                } finally { conn.disconnect() }
            } catch (_: Exception) { null }
        }
    }
}
