package com.campus2career.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus2career.data.model.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
data class MentorProfile(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("full_name") val fullName: String = "",
    val email: String = "",
    val role: String = "",
    val expertise: String = "",
    val bio: String = "",
    val availability: String = "Flexible",
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
private data class CreateMentorPayload(
    @SerialName("user_id") val userId: String,
    @SerialName("full_name") val fullName: String,
    val email: String,
    val role: String,
    val expertise: String,
    val bio: String,
    val availability: String,
)

@Serializable
data class MentorBooking(
    val id: String = "",
    @SerialName("mentor_id") val mentorId: String = "",
    @SerialName("student_id") val studentId: String = "",
    @SerialName("student_name") val studentName: String = "",
    val status: String = "pending",
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
private data class CreateBookingPayload(
    @SerialName("mentor_id") val mentorId: String,
    @SerialName("student_id") val studentId: String,
    @SerialName("student_name") val studentName: String,
    val status: String = "pending",
)

@HiltViewModel
class MentorViewModel @Inject constructor(
    private val supabase: SupabaseClient,
) : ViewModel() {

    private val _mentors = MutableStateFlow<List<MentorProfile>>(emptyList())
    val mentors: StateFlow<List<MentorProfile>> = _mentors.asStateFlow()

    private val _myMentorProfile = MutableStateFlow<MentorProfile?>(null)
    val myMentorProfile: StateFlow<MentorProfile?> = _myMentorProfile.asStateFlow()

    private val _bookings = MutableStateFlow<List<MentorBooking>>(emptyList())
    val bookings: StateFlow<List<MentorBooking>> = _bookings.asStateFlow()

    private val _studentBookings = MutableStateFlow<List<MentorBooking>>(emptyList())
    val studentBookings: StateFlow<List<MentorBooking>> = _studentBookings.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun loadMentors() {
        viewModelScope.launch {
            _loading.value = true
            try {
                val result = supabase.postgrest["mentors"]
                    .select {
                        filter { eq("is_active", true) }
                    }
                    .decodeList<MentorProfile>()
                _mentors.value = result
                Log.d("MentorVM", "Loaded ${result.size} mentors")
            } catch (e: Exception) {
                Log.e("MentorVM", "Failed to load mentors: ${e.message}", e)
                // Keep existing list if query fails
            } finally {
                _loading.value = false
            }
        }
    }

    fun checkMyMentorStatus(userId: String) {
        viewModelScope.launch {
            try {
                val result = supabase.postgrest["mentors"]
                    .select {
                        filter { eq("user_id", userId) }
                    }
                    .decodeList<MentorProfile>()
                _myMentorProfile.value = result.firstOrNull()
                Log.d("MentorVM", "My mentor status: ${_myMentorProfile.value != null}")
            } catch (e: Exception) {
                Log.e("MentorVM", "Failed to check mentor status: ${e.message}")
            }
        }
    }

    fun registerAsMentor(
        userId: String,
        fullName: String,
        email: String,
        role: String,
        expertise: String,
        bio: String,
        availability: String,
    ) {
        viewModelScope.launch {
            try {
                val payload = CreateMentorPayload(
                    userId = userId,
                    fullName = fullName,
                    email = email,
                    role = role,
                    expertise = expertise,
                    bio = bio,
                    availability = availability,
                )
                supabase.postgrest["mentors"].insert(payload)
                Log.d("MentorVM", "Mentor registered successfully")
                // Refresh
                checkMyMentorStatus(userId)
                loadMentors()
            } catch (e: Exception) {
                Log.e("MentorVM", "Failed to register mentor: ${e.message}", e)
                // Still mark as registered locally for UI feedback
                _myMentorProfile.value = MentorProfile(
                    userId = userId,
                    fullName = fullName,
                    email = email,
                    role = role,
                    expertise = expertise,
                    bio = bio,
                    availability = availability,
                    isActive = true,
                )
            }
        }
    }

    fun bookSession(mentorUserId: String, studentId: String, studentName: String) {
        viewModelScope.launch {
            try {
                val payload = CreateBookingPayload(
                    mentorId = mentorUserId,
                    studentId = studentId,
                    studentName = studentName,
                )
                supabase.postgrest["mentor_bookings"].insert(payload)
                Log.d("MentorVM", "Session booked successfully")
            } catch (e: Exception) {
                Log.e("MentorVM", "Failed to book session: ${e.message}", e)
            }
        }
    }

    fun loadMyBookings(mentorUserId: String) {
        viewModelScope.launch {
            try {
                val result = supabase.postgrest["mentor_bookings"]
                    .select {
                        filter { eq("mentor_id", mentorUserId) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<MentorBooking>()
                _bookings.value = result
                Log.d("MentorVM", "Loaded ${result.size} bookings")
            } catch (e: Exception) {
                Log.e("MentorVM", "Failed to load bookings: ${e.message}")
            }
        }
    }

    fun loadStudentBookings(studentId: String) {
        viewModelScope.launch {
            try {
                val result = supabase.postgrest["mentor_bookings"]
                    .select {
                        filter { eq("student_id", studentId) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<MentorBooking>()
                _studentBookings.value = result
                Log.d("MentorVM", "Loaded ${result.size} student bookings")
            } catch (e: Exception) {
                Log.e("MentorVM", "Failed to load student bookings: ${e.message}")
            }
        }
    }

    fun updateBookingStatus(bookingId: String, newStatus: String, mentorUserId: String) {
        viewModelScope.launch {
            try {
                supabase.postgrest["mentor_bookings"]
                    .update(mapOf("status" to newStatus)) {
                        filter { eq("id", bookingId) }
                    }
                Log.d("MentorVM", "Booking $bookingId updated to $newStatus")
                // Refresh bookings
                loadMyBookings(mentorUserId)
            } catch (e: Exception) {
                Log.e("MentorVM", "Failed to update booking: ${e.message}", e)
            }
        }
    }
}
