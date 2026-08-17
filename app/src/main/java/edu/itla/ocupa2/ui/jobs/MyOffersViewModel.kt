package edu.itla.ocupa2.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.remote.dto.Offer
import edu.itla.ocupa2.data.repository.OfferListResult
import edu.itla.ocupa2.data.repository.OfferRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MyOffersViewModel(private val repository: OfferRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<OffersUiState>(OffersUiState.Loading)
    val uiState: StateFlow<OffersUiState> = _uiState

    init {
        loadMyOffers()
    }

    fun loadMyOffers() {
        _uiState.value = OffersUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getMyOffers()) {
                is OfferListResult.Success -> OffersUiState.Success(result.items)
                is OfferListResult.Error -> OffersUiState.Error(result.message)
            }
        }
    }
}

class MyOffersViewModelFactory(private val repository: OfferRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyOffersViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MyOffersViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}