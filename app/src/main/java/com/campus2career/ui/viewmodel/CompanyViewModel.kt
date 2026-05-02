package com.campus2career.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus2career.data.model.*
import com.campus2career.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CompanyDashboardState(
    val internships: List<Internship> = emptyList(),
    val recentApplications: List<Application> = emptyList(),
    val totalApplicants: Int = 0,
    val loading: Boolean = true,
)

@HiltViewModel
class CompanyViewModel @Inject constructor(
    private val internshipRepository: InternshipRepository,
    private val applicationRepository: ApplicationRepository,
) : ViewModel() {

    private val _dashboardState = MutableStateFlow(CompanyDashboardState())
    val dashboardState: StateFlow<CompanyDashboardState> = _dashboardState.asStateFlow()

    private val _applicants = MutableStateFlow<List<Application>>(emptyList())
    val applicants: StateFlow<List<Application>> = _applicants.asStateFlow()

    private val _postSuccess = MutableStateFlow<Boolean?>(null)
    val postSuccess: StateFlow<Boolean?> = _postSuccess.asStateFlow()

    fun loadDashboard(companyId: String) {
        viewModelScope.launch {
            _dashboardState.update { it.copy(loading = true) }
            val internships = internshipRepository.getInternshipsByCompany(companyId)
            _dashboardState.value = CompanyDashboardState(
                internships = internships.data ?: emptyList(),
                loading = false,
            )
        }
    }

    fun loadApplicants(internshipId: String) {
        viewModelScope.launch {
            val result = applicationRepository.getApplicationsByInternship(internshipId)
            _applicants.value = result.data ?: emptyList()
        }
    }

    fun loadAllApplicants(companyId: String) {
        viewModelScope.launch {
            val result = applicationRepository.getApplicationsByCompany(companyId)
            _applicants.value = result.data ?: emptyList()
        }
    }

    fun postInternship(internship: Internship) {
        viewModelScope.launch {
            val result = internshipRepository.createInternship(internship)
            _postSuccess.value = result.success
        }
    }

    fun resetPostSuccess() {
        _postSuccess.value = null
    }

    fun updateApplicationStatus(applicationId: String, status: ApplicationStatus) {
        viewModelScope.launch {
            applicationRepository.updateApplicationStatus(applicationId, status)
        }
    }

    fun deleteInternship(id: String) {
        viewModelScope.launch {
            internshipRepository.deleteInternship(id)
        }
    }
}
