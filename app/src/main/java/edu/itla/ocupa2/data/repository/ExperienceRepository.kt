package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.remote.ExperienceService
import edu.itla.ocupa2.data.remote.dto.CreateExperienceRequest
import edu.itla.ocupa2.data.remote.dto.Experience

sealed class ExperienceListResult {
    data class Success(val items: List<Experience>) : ExperienceListResult()
    data class Error(val message: String) : ExperienceListResult()
}

sealed class ExperienceActionResult {
    object Success : ExperienceActionResult()
    data class Error(val message: String) : ExperienceActionResult()
}

class ExperienceRepository(private val experienceService: ExperienceService) {

    suspend fun getMyExperiences(): ExperienceListResult {
        return try {
            val response = experienceService.getMyExperiences()
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                ExperienceListResult.Success(items)
            } else {
                ExperienceListResult.Error("No se pudieron cargar tus experiencias (${response.code()})")
            }
        } catch (e: Exception) {
            ExperienceListResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun addExperience(
        title: String,
        description: String,
        jobTypeKey: String?,
        certificateImage: String?
    ): ExperienceActionResult {
        return try {
            val response = experienceService.addExperience(
                CreateExperienceRequest(title, description, jobTypeKey, certificateImage)
            )
            if (response.isSuccessful) {
                ExperienceActionResult.Success
            } else {
                ExperienceActionResult.Error("Error al agregar experiencia (${response.code()})")
            }
        } catch (e: Exception) {
            ExperienceActionResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun deleteExperience(id: String): ExperienceActionResult {
        return try {
            val response = experienceService.deleteExperience(id)
            if (response.isSuccessful) {
                ExperienceActionResult.Success
            } else {
                ExperienceActionResult.Error("Error al eliminar (${response.code()})")
            }
        } catch (e: Exception) {
            ExperienceActionResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}