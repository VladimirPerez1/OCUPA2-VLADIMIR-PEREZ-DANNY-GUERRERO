package edu.itla.ocupa2.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.remote.dto.User
import edu.itla.ocupa2.data.repository.AuthRepository
import edu.itla.ocupa2.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: User) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState

    fun register(
        email: String,
        firstName: String,
        lastName: String,
        password: String,
        referralMatricula: String
    ) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = repository.register(email, firstName, lastName, password, referralMatricula)
            _uiState.value = when (result) {
                is AuthResult.Success -> AuthUiState.Success(result.user)
                is AuthResult.Error -> AuthUiState.Error(result.message)
            }
        }
    }

    fun login(email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = repository.login(email, password)
            _uiState.value = when (result) {
                is AuthResult.Success -> AuthUiState.Success(result.user)
                is AuthResult.Error -> AuthUiState.Error(result.message)
            }
        }
    }

    fun forgotPassword(email: String, referralMatricula: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = repository.forgotPassword(email, referralMatricula)
            _uiState.value = when (result) {
                is AuthResult.Success -> AuthUiState.Success(result.user)
                is AuthResult.Error -> AuthUiState.Error(result.message)
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}