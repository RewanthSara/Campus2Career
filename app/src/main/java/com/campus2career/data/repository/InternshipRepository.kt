package com.campus2career.data.repository

import android.util.Log
import com.campus2career.data.model.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Minimal payload for creating an internship — only send required fields.
 * Let Supabase auto-generate id, created_at, updated_at.
 */
@Serializable
private data class CreateInternshipPayload(
    @SerialName("company_id") val companyId: String,
    val title: String,
    val description: String,
    val location: String? = null,
    val type: String = "remote",
    @SerialName("stipend_min") val stipendMin: Int? = null,
    @SerialName("stipend_max") val stipendMax: Int? = null,
    @SerialName("duration_months") val durationMonths: Int = 3,
    @SerialName("skills_required") val skillsRequired: List<String>? = null,
    val status: String = "active",
)

@Singleton
class InternshipRepository @Inject constructor(
    private val supabase: SupabaseClient,
) {
    suspend fun createInternship(internship: Internship): ApiResponse<Internship> {
        return try {
            val payload = CreateInternshipPayload(
                companyId = internship.companyId ?: "",
                title = internship.title,
                description = internship.description,
                location = internship.location,
                type = internship.type.name.lowercase(),
                stipendMin = internship.stipendMin,
                stipendMax = internship.stipendMax,
                durationMonths = internship.durationMonths,
                skillsRequired = internship.skillsRequired,
                status = "active",
            )

            Log.d("InternshipRepo", "Creating internship: title=${internship.title}, companyId=${internship.companyId}")
            supabase.postgrest["internships"].insert(payload)
            Log.d("InternshipRepo", "Internship created successfully")
            ApiResponse(data = internship, success = true)
        } catch (e: Exception) {
            Log.e("InternshipRepo", "Failed to create internship: ${e.message}", e)
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getInternships(
        page: Int = 1,
        perPage: Int = 20,
        status: InternshipStatus? = null,
        type: InternshipType? = null,
        search: String? = null,
    ): PaginatedResponse<Internship> {
        return try {
            val from = (page - 1) * perPage
            val to = from + perPage - 1
            Log.d("InternshipRepo", "Loading internships: status=$status, type=$type, search=$search, range=$from-$to")

            val result = supabase.postgrest["internships"]
                .select(columns = io.github.jan.supabase.postgrest.query.Columns.raw("*, company:users!company_id(*)")) {
                    filter {
                        status?.let { eq("status", it.name.lowercase()) }
                        type?.let { eq("type", it.name.lowercase()) }
                        search?.takeIf { it.isNotBlank() }?.let { ilike("title", "%$it%") }
                    }
                    order("created_at", Order.DESCENDING)
                    range(from.toLong(), to.toLong())
                }
                .decodeList<Internship>()

            Log.d("InternshipRepo", "Loaded ${result.size} internships")

            // If no results with status filter, try without it as fallback
            if (result.isEmpty() && status != null) {
                Log.d("InternshipRepo", "No results with status=$status, trying without filter...")
                return getInternships(page = page, perPage = perPage, status = null, type = type, search = search)
            }

            PaginatedResponse(
                data = result,
                total = result.size,
                page = page,
                perPage = perPage,
                totalPages = 1,
            )
        } catch (e: Exception) {
            Log.e("InternshipRepo", "Failed to load internships", e)
            PaginatedResponse()
        }
    }

    suspend fun getInternshipById(id: String): ApiResponse<Internship> {
        return try {
            val result = supabase.postgrest["internships"]
                .select(columns = io.github.jan.supabase.postgrest.query.Columns.raw("*, company:users!company_id(*)")) {
                    filter { eq("id", id) }
                }
                .decodeSingle<Internship>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            Log.e("InternshipRepo", "Failed to load internship detail: $id", e)
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun updateInternship(id: String, updates: Map<String, String>): ApiResponse<Internship> {
        return try {
            val result = supabase.postgrest["internships"]
                .update(updates) { filter { eq("id", id) } }
                .decodeSingle<Internship>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            Log.e("InternshipRepo", "Failed to update internship: $id", e)
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun deleteInternship(id: String): ApiResponse<Unit> {
        return try {
            supabase.postgrest["internships"]
                .delete { filter { eq("id", id) } }
            ApiResponse(data = Unit, success = true)
        } catch (e: Exception) {
            Log.e("InternshipRepo", "Failed to delete internship: $id", e)
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getInternshipsByCompany(companyId: String): ApiResponse<List<Internship>> {
        return try {
            val result = supabase.postgrest["internships"]
                .select(columns = io.github.jan.supabase.postgrest.query.Columns.raw("*, company:users!company_id(*)")) {
                    filter { eq("company_id", companyId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<Internship>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            Log.e("InternshipRepo", "Failed to load company internships: $companyId", e)
            ApiResponse(error = e.message, success = false)
        }
    }
}
