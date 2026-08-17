package edu.itla.ocupa2.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.remote.dto.ApplyAnswer
import edu.itla.ocupa2.data.remote.dto.ApplyToOfferRequest
import edu.itla.ocupa2.data.remote.dto.Offer
import edu.itla.ocupa2.data.repository.ApplyResult
import edu.itla.ocupa2.data.repository.OfferDetailResult
import edu.itla.ocupa2.data.repository.OfferRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class OfferDetailUiState {
    object Loading : OfferDetailUiState()
    data class Success(val offer: Offer) : OfferDetailUiState()
    data class Error(val message: String) : OfferDetailUiState()
}

sealed class ApplyUiState {
    object Idle : ApplyUiState()
    object Loading : ApplyUiState()
    object Success : ApplyUiState()
    data class Error(val message: String) : ApplyUiState()
}

class OfferDetailViewModel(
    private val repository: OfferRepository,
    private val offerId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<OfferDetailUiState>(OfferDetailUiState.Loading)
    val uiState: StateFlow<OfferDetailUiState> = _uiState

    private val _applyState = MutableStateFlow<ApplyUiState>(ApplyUiState.Idle)
    val applyState: StateFlow<ApplyUiState> = _applyState

    init {
        loadDetail()
    }

    fun loadDetail() {
        _uiState.value = OfferDetailUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getOfferDetail(offerId)) {
                is OfferDetailResult.Success -> OfferDetailUiState.Success(result.offer)
                is OfferDetailResult.Error -> OfferDetailUiState.Error(result.message)
            }
        }
    }

    fun apply(comment: String, answers: List<ApplyAnswer>) {
        _applyState.value = ApplyUiState.Loading
        viewModelScope.launch {
            val request = ApplyToOfferRequest(comment = comment, answers = answers)
            _applyState.value = when (val result = repository.applyToOffer(offerId, request)) {
                is ApplyResult.Success -> ApplyUiState.Success
                is ApplyResult.Error -> ApplyUiState.Error(result.message)
            }
        }
    }
}

class OfferDetailViewModelFactory(
    private val repository: OfferRepository,
    private val offerId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OfferDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OfferDetailViewModel(repository, offerId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}