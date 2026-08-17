package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.remote.ApplicationService
import edu.itla.ocupa2.data.remote.dto.Application
import edu.itla.ocupa2.data.remote.dto.UpdateApplicationRequest

sealed class ApplicationListResult {
    data class Success(val items: List<Application>) : ApplicationListResult()
    data class Error(val message: String) : ApplicationListResult()
}

sealed class UpdateApplicationResult {
    data class Success(val application: Application) : UpdateApplicationResult()
    data class Error(val message: String) : UpdateApplicationResult()
}

class ApplicationRepository(private val applicationService: ApplicationService) {

    suspend fun getApplicantsForOffer(offerId: String): ApplicationListResult {
        return try {
            val response = applicationService.getApplicantsForOffer(offerId)
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                ApplicationListResult.Success(items)
            } else {
                val message = when (response.code()) {
                    403 -> "No eres el dueño de esta oferta"
                    else -> "No se pudieron cargar los aplicantes (${response.code()})"
                }
                ApplicationListResult.Error(message)
            }
        } catch (e: Exception) {
            ApplicationListResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun getMyApplications(): ApplicationListResult {
        return try {
            val response = applicationService.getMyApplications()
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                ApplicationListResult.Success(items)
            } else {
                ApplicationListResult.Error("No se pudieron cargar tus aplicaciones (${response.code()})")
            }
        } catch (e: Exception) {
            ApplicationListResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun updateApplication(
        applicationId: String,
        rating: Int? = null,
        status: String? = null
    ): UpdateApplicationResult {
        return try {
            val response = applicationService.updateApplication(
                applicationId,
                UpdateApplicationRequest(rating = rating, status = status)
            )
            if (response.isSuccessful) {
                val application = response.body()?.data
                if (application != null) {
                    UpdateApplicationResult.Success(application)
                } else {
                    UpdateApplicationResult.Error("Respuesta inesperada del servidor")
                }
            } else {
                UpdateApplicationResult.Error("Error al actualizar (${response.code()})")
            }
        } catch (e: Exception) {
            UpdateApplicationResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}