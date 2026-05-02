package com.campus2career.data.repository

import com.campus2career.data.model.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LogbookRepository @Inject constructor(
    private val supabase: SupabaseClient,
) {
    suspend fun createEntry(entry: LogbookEntry): ApiResponse<LogbookEntry> {
        return try {
            val result = supabase.postgrest["logbook_entries"]
                .insert(entry)
                .decodeSingle<LogbookEntry>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getEntriesByStudent(studentId: String, page: Int = 1, perPage: Int = 20): PaginatedResponse<LogbookEntry> {
        return try {
            val from = (page - 1) * perPage
            val to = from + perPage - 1
            val result = supabase.postgrest["logbook_entries"]
                .select {
                    filter { eq("student_id", studentId) }
                    order("date", Order.DESCENDING)
                    range(from.toLong(), to.toLong())
                }
                .decodeList<LogbookEntry>()
            PaginatedResponse(data = result, page = page, perPage = perPage)
        } catch (e: Exception) {
            PaginatedResponse()
        }
    }

    suspend fun updateEntry(id: String, updates: Map<String, String>): ApiResponse<LogbookEntry> {
        return try {
            val result = supabase.postgrest["logbook_entries"]
                .update(updates) { filter { eq("id", id) } }
                .decodeSingle<LogbookEntry>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun deleteEntry(id: String): ApiResponse<Unit> {
        return try {
            supabase.postgrest["logbook_entries"].delete { filter { eq("id", id) } }
            ApiResponse(data = Unit, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getStats(studentId: String): LogbookStats {
        return try {
            val entries = supabase.postgrest["logbook_entries"]
                .select {
                    filter { eq("student_id", studentId) }
                    order("date", Order.DESCENDING)
                }
                .decodeList<LogbookEntry>()

            val skills = entries.flatMap { it.skillsLearned ?: emptyList() }.distinct()
            val totalHours = entries.sumOf { it.hoursWorked }

            LogbookStats(
                totalEntries = entries.size,
                totalHours = totalHours,
                skillsLearned = skills,
                currentStreak = calculateStreak(entries),
            )
        } catch (e: Exception) {
            LogbookStats()
        }
    }

    private fun calculateStreak(entries: List<LogbookEntry>): Int {
        if (entries.isEmpty()) return 0
        var streak = 0
        val today = java.time.LocalDate.now()
        for (i in entries.indices) {
            val expected = today.minusDays(i.toLong())
            try {
                val entryDate = java.time.LocalDate.parse(entries[i].date)
                if (entryDate == expected) streak++ else break
            } catch (e: Exception) {
                break
            }
        }
        return streak
    }
}
