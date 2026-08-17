package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.remote.UploadService
import edu.itla.ocupa2.data.remote.dto.UploadRequest

sealed class UploadResult {
    data class Success(val url: String) : UploadResult()
    data class Error(val message: String) : UploadResult()
}

class UploadRepository(private val uploadService: UploadService) {

    suspend fun uploadImage(base64Image: String, filename: String? = null): UploadResult {
        return try {
            val response = uploadService.uploadImage(UploadRequest(base64Image, filename))
            if (response.isSuccessful) {
                val url = response.body()?.data?.url
                if (url != null) {
                    UploadResult.Success(url)
                } else {
                    UploadResult.Error("Respuesta inesperada del servidor")
                }
            } else {
                val message = when (response.code()) {
                    422 -> "Formato de imagen no válido"
                    502 -> "No se pudo guardar la imagen, intenta de nuevo"
                    else -> "Error al subir imagen (${response.code()})"
                }
                UploadResult.Error(message)
            }
        } catch (e: Exception) {
            UploadResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}