package com.campus2career.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus2career.data.model.*
import com.campus2career.data.repository.InternshipRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MarketplaceState(
    val internships: List<Internship> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedType: InternshipType? = null,
)

@HiltViewModel
class InternshipViewModel @Inject constructor(
    private val internshipRepository: InternshipRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MarketplaceState())
    val state: StateFlow<MarketplaceState> = _state.asStateFlow()

    private val _detail = MutableStateFlow<Internship?>(null)
    val detail: StateFlow<Internship?> = _detail.asStateFlow()

    fun loadInternships(search: String? = null, type: InternshipType? = null) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, searchQuery = search ?: "", selectedType = type) }
            try {
                // Load WITHOUT status filter so we see ALL internships
                val result = internshipRepository.getInternships(
                    page = 1,
                    perPage = 20,
                    status = null,  // Don't filter by status — show all available
                    type = type,
                    search = search,
                )
                Log.d("InternshipVM", "Loaded ${result.data.size} internships")
                _state.update { it.copy(internships = result.data, loading = false) }
            } catch (e: Exception) {
                Log.e("InternshipVM", "Failed to load internships", e)
                _state.update { it.copy(loading = false, error = "Failed to load internships: ${e.message}") }
            }
        }
    }

    fun loadDetail(id: String) {
        viewModelScope.launch {
            try {
                val result = internshipRepository.getInternshipById(id)
                _detail.value = result.data
            } catch (e: Exception) {
                Log.e("InternshipVM", "Failed to load detail: $id", e)
            }
        }
    }

    fun updateSearch(query: String) {
        _state.update { it.copy(searchQuery = query) }
        loadInternships(search = query, type = _state.value.selectedType)
    }

    fun filterByType(type: InternshipType?) {
        _state.update { it.copy(selectedType = type) }
        loadInternships(search = _state.value.searchQuery, type = type)
    }
}
