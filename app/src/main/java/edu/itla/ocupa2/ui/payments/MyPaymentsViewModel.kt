package edu.itla.ocupa2.ui.payments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.remote.dto.Payment
import edu.itla.ocupa2.data.repository.PaymentListResult
import edu.itla.ocupa2.data.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class MyPaymentsUiState {
    object Loading : MyPaymentsUiState()
    data class Success(val items: List<Payment>) : MyPaymentsUiState()
    data class Error(val message: String) : MyPaymentsUiState()
}

class MyPaymentsViewModel(private val repository: PaymentRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<MyPaymentsUiState>(MyPaymentsUiState.Loading)
    val uiState: StateFlow<MyPaymentsUiState> = _uiState

    init {
        loadPayments()
    }

    fun loadPayments() {
        _uiState.value = MyPaymentsUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getMyPayments()) {
                is PaymentListResult.Success -> MyPaymentsUiState.Success(result.items)
                is PaymentListResult.Error -> MyPaymentsUiState.Error(result.message)
            }
        }
    }
}

class MyPaymentsViewModelFactory(private val repository: PaymentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyPaymentsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MyPaymentsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}