package edu.itla.ocupa2.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.repository.ProfileRepository
import edu.itla.ocupa2.data.repository.SimpleResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ChangePasswordUiState {
    object Idle : ChangePasswordUiState()
    object Loading : ChangePasswordUiState()
    object Success : ChangePasswordUiState()
    data class Error(val message: String) : ChangePasswordUiState()
}

class ChangePasswordViewModel(private val repository: ProfileRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ChangePasswordUiState>(ChangePasswordUiState.Idle)
    val uiState: StateFlow<ChangePasswordUiState> = _uiState

    fun changePassword(newPassword: String) {
        _uiState.value = ChangePasswordUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.changePassword(newPassword)) {
                is SimpleResult.Success -> ChangePasswordUiState.Success
                is SimpleResult.Error -> ChangePasswordUiState.Error(result.message)
            }
        }
    }

    fun resetState() {
        _uiState.value = ChangePasswordUiState.Idle
    }
}

class ChangePasswordViewModelFactory(private val repository: ProfileRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChangePasswordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChangePasswordViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}