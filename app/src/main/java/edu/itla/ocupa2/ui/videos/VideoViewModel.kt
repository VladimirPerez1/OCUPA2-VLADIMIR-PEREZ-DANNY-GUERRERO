package edu.itla.ocupa2.ui.videos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.remote.dto.Video
import edu.itla.ocupa2.data.repository.VideoRepository
import edu.itla.ocupa2.data.repository.VideoResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class VideoUiState {
    object Loading : VideoUiState()
    data class Success(val items: List<Video>) : VideoUiState()
    data class Error(val message: String) : VideoUiState()
}

class VideoViewModel(private val repository: VideoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<VideoUiState>(VideoUiState.Loading)
    val uiState: StateFlow<VideoUiState> = _uiState

    init {
        loadVideos()
    }

    fun loadVideos() {
        _uiState.value = VideoUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getVideos()) {
                is VideoResult.Success -> VideoUiState.Success(result.items)
                is VideoResult.Error -> VideoUiState.Error(result.message)
            }
        }
    }
}

class VideoViewModelFactory(private val repository: VideoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VideoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VideoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}