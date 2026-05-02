package com.campus2career.data.repository

import android.util.Log
import com.campus2career.data.model.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class CreateApplicationPayload(
    @SerialName("internship_id") val internshipId: String,
    @SerialName("student_id") val studentId: String,
    @SerialName("cover_letter") val coverLetter: String? = null,
    @SerialName("resume_url") val resumeUrl: String? = null,
    val status: String = "pending",
)

@Singleton
class ApplicationRepository @Inject constructor(
    private val supabase: SupabaseClient,
) {
    suspend fun createApplication(application: Application): ApiResponse<Application> {
        return try {
            val payload = CreateApplicationPayload(
                internshipId = application.internshipId,
                studentId = application.studentId,
                coverLetter = application.coverLetter,
                resumeUrl = application.resumeUrl,
                status = "pending",
            )
            Log.d("ApplicationRepo", "Creating application: internship=${payload.internshipId}, student=${payload.studentId}")
            supabase.postgrest["applications"].insert(payload)
            Log.d("ApplicationRepo", "Application created successfully")
            ApiResponse(data = application, success = true)
        } catch (e: Exception) {
            Log.e("ApplicationRepo", "Failed to create application: ${e.message}", e)
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getApplicationsByStudent(
        studentId: String,
        status: ApplicationStatus? = null,
    ): ApiResponse<List<Application>> {
        return try {
            val result = supabase.postgrest["applications"]
                .select(columns = Columns.raw("*, internship:internships(*, company:users!company_id(*))")) {
                    filter {
                        eq("student_id", studentId)
                        status?.let { eq("status", it.name.lowercase()) }
                    }
                    order("applied_at", Order.DESCENDING)
                }
                .decodeList<Application>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getApplicationsByInternship(internshipId: String): ApiResponse<List<Application>> {
        return try {
            val result = supabase.postgrest["applications"]
                .select(columns = Columns.raw("*, student:users!student_id(*)")) {
                    filter { eq("internship_id", internshipId) }
                    order("applied_at", Order.DESCENDING)
                }
                .decodeList<Application>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getApplicationsByCompany(companyId: String): ApiResponse<List<Application>> {
        return try {
            // Get all internships for this company first
            val internships = supabase.postgrest["internships"]
                .select(columns = Columns.raw("id")) {
                    filter { eq("company_id", companyId) }
                }
                .decodeList<Map<String, String>>()

            val internshipIds = internships.mapNotNull { it["id"] }
            if (internshipIds.isEmpty()) {
                return ApiResponse(data = emptyList(), success = true)
            }

            val allApplications = mutableListOf<Application>()
            for (iid in internshipIds) {
                try {
                    val apps = supabase.postgrest["applications"]
                        .select(columns = Columns.raw("*, student:users!student_id(*), internship:internships!internship_id(*)")) {
                            filter { eq("internship_id", iid) }
                            order("applied_at", Order.DESCENDING)
                        }
                        .decodeList<Application>()
                    allApplications.addAll(apps)
                } catch (e: Exception) {
                    Log.w("ApplicationRepo", "Failed to fetch apps for internship $iid: ${e.message}")
                }
            }
            ApiResponse(data = allApplications, success = true)
        } catch (e: Exception) {
            Log.e("ApplicationRepo", "Failed to fetch company applications: ${e.message}", e)
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun updateApplicationStatus(id: String, status: ApplicationStatus): ApiResponse<Application> {
        return try {
            val result = supabase.postgrest["applications"]
                .update(mapOf("status" to status.name.lowercase())) {
                    filter { eq("id", id) }
                }
                .decodeSingle<Application>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun checkExistingApplication(studentId: String, internshipId: String): Boolean {
        return try {
            val result = supabase.postgrest["applications"]
                .select {
                    filter {
                        eq("student_id", studentId)
                        eq("internship_id", internshipId)
                    }
                }
                .decodeList<Application>()
            result.isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getApplicationStats(studentId: String): ApplicationStats {
        return try {
            val result = supabase.postgrest["applications"]
                .select(columns = Columns.raw("status")) {
                    filter { eq("student_id", studentId) }
                }
                .decodeList<Application>()
            ApplicationStats(
                total = result.size,
                pending = result.count { it.status == ApplicationStatus.PENDING },
                reviewed = result.count { it.status == ApplicationStatus.REVIEWED },
                shortlisted = result.count { it.status == ApplicationStatus.SHORTLISTED },
                accepted = result.count { it.status == ApplicationStatus.ACCEPTED },
                rejected = result.count { it.status == ApplicationStatus.REJECTED },
            )
        } catch (e: Exception) {
            ApplicationStats()
        }
    }
}
