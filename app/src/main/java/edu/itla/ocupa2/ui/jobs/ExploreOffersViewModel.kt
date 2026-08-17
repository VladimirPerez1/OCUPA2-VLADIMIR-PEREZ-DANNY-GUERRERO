package edu.itla.ocupa2.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.remote.dto.JobType
import edu.itla.ocupa2.data.remote.dto.Offer
import edu.itla.ocupa2.data.repository.CatalogRepository
import edu.itla.ocupa2.data.repository.CatalogResult
import edu.itla.ocupa2.data.repository.OfferListResult
import edu.itla.ocupa2.data.repository.OfferRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class OffersUiState {
    object Loading : OffersUiState()
    data class Success(val items: List<Offer>) : OffersUiState()
    data class Error(val message: String) : OffersUiState()
}

class ExploreOffersViewModel(
    private val offerRepository: OfferRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<OffersUiState>(OffersUiState.Loading)
    val uiState: StateFlow<OffersUiState> = _uiState

    private val _jobTypes = MutableStateFlow<List<JobType>>(emptyList())
    val jobTypes: StateFlow<List<JobType>> = _jobTypes

    private val _selectedJobTypeKey = MutableStateFlow<String?>(null)
    val selectedJobTypeKey: StateFlow<String?> = _selectedJobTypeKey

    init {
        loadJobTypes()
        loadOffers()
    }

    private fun loadJobTypes() {
        viewModelScope.launch {
            when (val result = catalogRepository.getJobTypes()) {
                is CatalogResult.Success -> _jobTypes.value = result.items
                is CatalogResult.Error -> { /* no bloqueamos la pantalla si esto falla */ }
            }
        }
    }

    fun loadOffers() {
        _uiState.value = OffersUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = offerRepository.getOffers(_selectedJobTypeKey.value, null)) {
                is OfferListResult.Success -> OffersUiState.Success(result.items)
                is OfferListResult.Error -> OffersUiState.Error(result.message)
            }
        }
    }

    fun onFilterSelected(jobTypeKey: String?) {
        _selectedJobTypeKey.value = jobTypeKey
        loadOffers()
    }
}

class ExploreOffersViewModelFactory(
    private val offerRepository: OfferRepository,
    private val catalogRepository: CatalogRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExploreOffersViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExploreOffersViewModel(offerRepository, catalogRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}