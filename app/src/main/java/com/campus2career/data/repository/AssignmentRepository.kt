package com.campus2career.data.repository

import com.campus2career.data.model.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssignmentRepository @Inject constructor(
    private val supabase: SupabaseClient,
) {
    suspend fun createAssignment(assignment: Assignment): ApiResponse<Assignment> {
        return try {
            val result = supabase.postgrest["assignments"]
                .insert(assignment)
                .decodeSingle<Assignment>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getAssignmentsByFaculty(
        facultyId: String,
        status: AssignmentStatus? = null,
    ): ApiResponse<List<Assignment>> {
        return try {
            val result = supabase.postgrest["assignments"]
                .select {
                    filter {
                        eq("faculty_id", facultyId)
                        status?.let { eq("status", it.name.lowercase()) }
                    }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<Assignment>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getAssignmentsByStudent(
        studentId: String,
        status: AssignmentStatus? = null,
    ): ApiResponse<List<Assignment>> {
        return try {
            val result = supabase.postgrest["assignments"]
                .select(columns = Columns.raw("*, faculty:users!faculty_id(*)")) {
                    filter {
                        eq("student_id", studentId)
                        status?.let { eq("status", it.name.lowercase()) }
                    }
                    order("due_date", Order.ASCENDING)
                }
                .decodeList<Assignment>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun updateAssignmentStatus(id: String, status: AssignmentStatus): ApiResponse<Assignment> {
        return try {
            val result = supabase.postgrest["assignments"]
                .update(mapOf("status" to status.name.lowercase())) {
                    filter { eq("id", id) }
                }
                .decodeSingle<Assignment>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun deleteAssignment(id: String): ApiResponse<Unit> {
        return try {
            supabase.postgrest["assignments"].delete { filter { eq("id", id) } }
            ApiResponse(data = Unit, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun createSubmission(submission: Submission): ApiResponse<Submission> {
        return try {
            val result = supabase.postgrest["submissions"]
                .insert(submission)
                .decodeSingle<Submission>()
            // Mark assignment as completed
            updateAssignmentStatus(submission.assignmentId, AssignmentStatus.COMPLETED)
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun getSubmissionsByAssignment(assignmentId: String): ApiResponse<List<Submission>> {
        return try {
            val result = supabase.postgrest["submissions"]
                .select(columns = Columns.raw("*, student:users!student_id(*)")) {
                    filter { eq("assignment_id", assignmentId) }
                    order("submitted_at", Order.DESCENDING)
                }
                .decodeList<Submission>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }

    suspend fun gradeSubmission(id: String, grade: String, feedback: String): ApiResponse<Submission> {
        return try {
            val result = supabase.postgrest["submissions"]
                .update(mapOf("grade" to grade, "feedback" to feedback)) {
                    filter { eq("id", id) }
                }
                .decodeSingle<Submission>()
            ApiResponse(data = result, success = true)
        } catch (e: Exception) {
            ApiResponse(error = e.message, success = false)
        }
    }
}
