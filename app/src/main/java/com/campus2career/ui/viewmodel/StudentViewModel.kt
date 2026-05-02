package com.campus2career.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus2career.data.model.*
import com.campus2career.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StudentDashboardState(
    val stats: ApplicationStats = ApplicationStats(),
    val internships: List<Internship> = emptyList(),
    val assignments: List<Assignment> = emptyList(),
    val loading: Boolean = true,
)

data class ApplicationTrackerState(
    val applications: List<Application> = emptyList(),
    val loading: Boolean = true,
    val filter: ApplicationStatus? = null,
)

@HiltViewModel
class StudentViewModel @Inject constructor(
    private val applicationRepository: ApplicationRepository,
    private val internshipRepository: InternshipRepository,
    private val assignmentRepository: AssignmentRepository,
    private val logbookRepository: LogbookRepository,
) : ViewModel() {

    private val _dashboardState = MutableStateFlow(StudentDashboardState())
    val dashboardState: StateFlow<StudentDashboardState> = _dashboardState.asStateFlow()

    private val _trackerState = MutableStateFlow(ApplicationTrackerState())
    val trackerState: StateFlow<ApplicationTrackerState> = _trackerState.asStateFlow()

    private val _logbookEntries = MutableStateFlow<List<LogbookEntry>>(emptyList())
    val logbookEntries: StateFlow<List<LogbookEntry>> = _logbookEntries.asStateFlow()

    private val _logbookStats = MutableStateFlow(LogbookStats())
    val logbookStats: StateFlow<LogbookStats> = _logbookStats.asStateFlow()

    fun loadDashboard(profileId: String) {
        viewModelScope.launch {
            _dashboardState.update { it.copy(loading = true) }
            val stats = applicationRepository.getApplicationStats(profileId)
            val internships = internshipRepository.getInternships(page = 1, perPage = 3, status = InternshipStatus.ACTIVE)
            val assignments = assignmentRepository.getAssignmentsByStudent(profileId, AssignmentStatus.ACTIVE)

            _dashboardState.value = StudentDashboardState(
                stats = stats,
                internships = internships.data,
                assignments = assignments.data?.take(3) ?: emptyList(),
                loading = false,
            )
        }
    }

    fun loadApplications(profileId: String, status: ApplicationStatus? = null) {
        viewModelScope.launch {
            _trackerState.update { it.copy(loading = true, filter = status) }
            val result = applicationRepository.getApplicationsByStudent(profileId, status)
            _trackerState.update { it.copy(applications = result.data ?: emptyList(), loading = false) }
        }
    }

    fun loadLogbook(profileId: String) {
        viewModelScope.launch {
            val entries = logbookRepository.getEntriesByStudent(profileId)
            _logbookEntries.value = entries.data
            _logbookStats.value = logbookRepository.getStats(profileId)
        }
    }

    suspend fun applyToInternship(studentId: String, internshipId: String, coverLetter: String?): Boolean {
        val exists = applicationRepository.checkExistingApplication(studentId, internshipId)
        if (exists) return false
        val app = Application(studentId = studentId, internshipId = internshipId, coverLetter = coverLetter)
        return applicationRepository.createApplication(app).success
    }
}
