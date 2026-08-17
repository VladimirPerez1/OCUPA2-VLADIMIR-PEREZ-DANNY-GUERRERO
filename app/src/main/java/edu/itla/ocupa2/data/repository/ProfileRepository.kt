package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.remote.ProfileService
import edu.itla.ocupa2.data.remote.dto.ChangePasswordRequest
import edu.itla.ocupa2.data.remote.dto.UpdateProfileRequest

sealed class SimpleResult {
    object Success : SimpleResult()
    data class Error(val message: String) : SimpleResult()
}

class ProfileRepository(private val profileService: ProfileService) {

    suspend fun getMe(): AuthResult {
        return try {
            val response = profileService.getMe()
            val user = response.body()?.data
            if (response.isSuccessful && user != null) {
                AuthResult.Success(user)
            } else {
                AuthResult.Error("No se pudo cargar tu cuenta (${response.code()})")
            }
        } catch (e: Exception) {
            AuthResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun updateProfile(
        firstName: String,
        lastName: String,
        cedula: String,
        gender: String,
        birthDate: String
    ): AuthResult {
        return try {
            val response = profileService.updateProfile(
                UpdateProfileRequest(firstName, lastName, cedula, gender, birthDate)
            )
            if (response.isSuccessful) {
                val user = response.body()?.data
                if (user != null) {
                    AuthResult.Success(user)
                } else {
                    AuthResult.Error("Respuesta inesperada del servidor")
                }
            } else {
                val message = when (response.code()) {
                    422 -> "Revisa la cédula, género o fecha de nacimiento"
                    else -> "Error al actualizar el perfil (${response.code()})"
                }
                AuthResult.Error(message)
            }
        } catch (e: Exception) {
            AuthResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun changePassword(newPassword: String): SimpleResult {
        return try {
            val response = profileService.changePassword(ChangePasswordRequest(newPassword))
            if (response.isSuccessful) {
                SimpleResult.Success
            } else {
                val message = when (response.code()) {
                    422 -> "La contraseña debe tener al menos 6 caracteres"
                    else -> "Error al cambiar la contraseña (${response.code()})"
                }
                SimpleResult.Error(message)
            }
        } catch (e: Exception) {
            SimpleResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}