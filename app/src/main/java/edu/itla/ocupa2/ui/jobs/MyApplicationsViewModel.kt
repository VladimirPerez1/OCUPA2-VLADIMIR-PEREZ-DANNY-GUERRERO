package edu.itla.ocupa2.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.repository.ApplicationListResult
import edu.itla.ocupa2.data.repository.ApplicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MyApplicationsViewModel(private val repository: ApplicationRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ApplicantsUiState>(ApplicantsUiState.Loading)
    val uiState: StateFlow<ApplicantsUiState> = _uiState

    init {
        loadMyApplications()
    }

    fun loadMyApplications() {
        _uiState.value = ApplicantsUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getMyApplications()) {
                is ApplicationListResult.Success -> ApplicantsUiState.Success(result.items)
                is ApplicationListResult.Error -> ApplicantsUiState.Error(result.message)
            }
        }
    }
}

class MyApplicationsViewModelFactory(private val repository: ApplicationRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyApplicationsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MyApplicationsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}