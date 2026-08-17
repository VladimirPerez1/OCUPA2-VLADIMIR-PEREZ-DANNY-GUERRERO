package edu.itla.ocupa2.ui.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.remote.dto.Experience
import edu.itla.ocupa2.data.remote.dto.User
import edu.itla.ocupa2.data.repository.AuthResult
import edu.itla.ocupa2.data.repository.ExperienceActionResult
import edu.itla.ocupa2.data.repository.ExperienceListResult
import edu.itla.ocupa2.data.repository.ExperienceRepository
import edu.itla.ocupa2.data.repository.ProfileRepository
import edu.itla.ocupa2.data.repository.UploadRepository
import edu.itla.ocupa2.data.repository.UploadResult
import edu.itla.ocupa2.util.uriToBase64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class MyProfileUiState {
    object Loading : MyProfileUiState()
    data class Success(val user: User, val experiences: List<Experience>) : MyProfileUiState()
    data class Error(val message: String) : MyProfileUiState()
}

sealed class AddExperienceState {
    object Idle : AddExperienceState()
    object Loading : AddExperienceState()
    object Success : AddExperienceState()
    data class Error(val message: String) : AddExperienceState()
}

class MyProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val experienceRepository: ExperienceRepository,
    private val uploadRepository: UploadRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MyProfileUiState>(MyProfileUiState.Loading)
    val uiState: StateFlow<MyProfileUiState> = _uiState

    private val _addState = MutableStateFlow<AddExperienceState>(AddExperienceState.Idle)
    val addState: StateFlow<AddExperienceState> = _addState

    init {
        loadAll()
    }

    fun loadAll() {
        _uiState.value = MyProfileUiState.Loading
        viewModelScope.launch {
            val userResult = profileRepository.getMe()
            val expResult = experienceRepository.getMyExperiences()

            if (userResult is AuthResult.Success && expResult is ExperienceListResult.Success) {
                _uiState.value = MyProfileUiState.Success(userResult.user, expResult.items)
            } else {
                val message = (userResult as? AuthResult.Error)?.message
                    ?: (expResult as? ExperienceListResult.Error)?.message
                    ?: "No se pudo cargar tu perfil"
                _uiState.value = MyProfileUiState.Error(message)
            }
        }
    }

    fun addExperience(
        context: Context,
        title: String,
        description: String,
        jobTypeKey: String?,
        certificateUri: Uri?
    ) {
        _addState.value = AddExperienceState.Loading
        viewModelScope.launch {
            var certificateUrl: String? = null

            if (certificateUri != null) {
                val base64 = uriToBase64(context, certificateUri)
                if (base64 == null) {
                    _addState.value = AddExperienceState.Error("No se pudo procesar la imagen del certificado")
                    return@launch
                }
                when (val uploadResult = uploadRepository.uploadImage(base64, "certificate.jpg")) {
                    is UploadResult.Success -> certificateUrl = uploadResult.url
                    is UploadResult.Error -> {
                        _addState.value = AddExperienceState.Error(uploadResult.message)
                        return@launch
                    }
                }
            }

            when (val result = experienceRepository.addExperience(title, description, jobTypeKey, certificateUrl)) {
                is ExperienceActionResult.Success -> {
                    _addState.value = AddExperienceState.Success
                    loadAll()
                }
                is ExperienceActionResult.Error -> {
                    _addState.value = AddExperienceState.Error(result.message)
                }
            }
        }
    }

    fun deleteExperience(id: String) {
        viewModelScope.launch {
            experienceRepository.deleteExperience(id)
            loadAll()
        }
    }

    fun resetAddState() {
        _addState.value = AddExperienceState.Idle
    }
}

class MyProfileViewModelFactory(
    private val profileRepository: ProfileRepository,
    private val experienceRepository: ExperienceRepository,
    private val uploadRepository: UploadRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MyProfileViewModel(profileRepository, experienceRepository, uploadRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}