package edu.itla.ocupa2.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.remote.dto.Application
import edu.itla.ocupa2.data.repository.ApplicationListResult
import edu.itla.ocupa2.data.repository.ApplicationRepository
import edu.itla.ocupa2.data.repository.UpdateApplicationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ApplicantsUiState {
    object Loading : ApplicantsUiState()
    data class Success(val items: List<Application>) : ApplicantsUiState()
    data class Error(val message: String) : ApplicantsUiState()
}

class ManageApplicantsViewModel(
    private val repository: ApplicationRepository,
    private val offerId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<ApplicantsUiState>(ApplicantsUiState.Loading)
    val uiState: StateFlow<ApplicantsUiState> = _uiState

    init {
        loadApplicants()
    }

    fun loadApplicants() {
        _uiState.value = ApplicantsUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getApplicantsForOffer(offerId)) {
                is ApplicationListResult.Success -> ApplicantsUiState.Success(result.items)
                is ApplicationListResult.Error -> ApplicantsUiState.Error(result.message)
            }
        }
    }

    fun rate(applicationId: String, rating: Int) {
        viewModelScope.launch {
            repository.updateApplication(applicationId, rating = rating)
            loadApplicants()
        }
    }

    fun setStatus(applicationId: String, status: String) {
        viewModelScope.launch {
            repository.updateApplication(applicationId, status = status)
            loadApplicants()
        }
    }
}

class ManageApplicantsViewModelFactory(
    private val repository: ApplicationRepository,
    private val offerId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ManageApplicantsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ManageApplicantsViewModel(repository, offerId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}