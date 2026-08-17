package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.remote.CatalogService
import edu.itla.ocupa2.data.remote.dto.JobType

sealed class CatalogResult {
    data class Success(val items: List<JobType>) : CatalogResult()
    data class Error(val message: String) : CatalogResult()
}

class CatalogRepository(private val catalogService: CatalogService) {

    suspend fun getJobTypes(): CatalogResult {
        return try {
            val response = catalogService.getJobTypes()
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                CatalogResult.Success(items)
            } else {
                CatalogResult.Error("No se pudieron cargar los tipos de empleo (${response.code()})")
            }
        } catch (e: Exception) {
            CatalogResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}