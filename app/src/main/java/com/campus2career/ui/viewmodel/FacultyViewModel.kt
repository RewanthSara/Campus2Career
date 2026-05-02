package com.campus2career.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus2career.data.model.*
import com.campus2career.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FacultyDashboardState(
    val assignments: List<Assignment> = emptyList(),
    val students: List<UserProfile> = emptyList(),
    val loading: Boolean = true,
)

@HiltViewModel
class FacultyViewModel @Inject constructor(
    private val assignmentRepository: AssignmentRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _dashboardState = MutableStateFlow(FacultyDashboardState())
    val dashboardState: StateFlow<FacultyDashboardState> = _dashboardState.asStateFlow()

    private val _submissions = MutableStateFlow<List<Submission>>(emptyList())
    val submissions: StateFlow<List<Submission>> = _submissions.asStateFlow()

    fun loadDashboard(facultyId: String) {
        viewModelScope.launch {
            _dashboardState.update { it.copy(loading = true) }
            val assignments = assignmentRepository.getAssignmentsByFaculty(facultyId)
            val students = userRepository.getUsersByRole(UserRole.STUDENT)
            _dashboardState.value = FacultyDashboardState(
                assignments = assignments.data ?: emptyList(),
                students = students.data ?: emptyList(),
                loading = false,
            )
        }
    }

    fun createAssignment(assignment: Assignment) {
        viewModelScope.launch {
            assignmentRepository.createAssignment(assignment)
        }
    }

    fun loadSubmissions(assignmentId: String) {
        viewModelScope.launch {
            val result = assignmentRepository.getSubmissionsByAssignment(assignmentId)
            _submissions.value = result.data ?: emptyList()
        }
    }

    fun gradeSubmission(submissionId: String, grade: String, feedback: String) {
        viewModelScope.launch {
            assignmentRepository.gradeSubmission(submissionId, grade, feedback)
        }
    }

    fun deleteAssignment(id: String) {
        viewModelScope.launch {
            assignmentRepository.deleteAssignment(id)
        }
    }
}
