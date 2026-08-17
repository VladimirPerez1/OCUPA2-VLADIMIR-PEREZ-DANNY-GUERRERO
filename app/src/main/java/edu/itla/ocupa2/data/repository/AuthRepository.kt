package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.local.SessionManager
import edu.itla.ocupa2.data.remote.AuthService
import edu.itla.ocupa2.data.remote.dto.ForgotPasswordRequest
import edu.itla.ocupa2.data.remote.dto.LoginRequest
import edu.itla.ocupa2.data.remote.dto.RegisterRequest
import edu.itla.ocupa2.data.remote.dto.User

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AuthRepository(
    private val authService: AuthService,
    private val sessionManager: SessionManager
) {

    suspend fun register(
        email: String,
        firstName: String,
        lastName: String,
        password: String,
        referralMatricula: String
    ): AuthResult {
        return try {
            val response = authService.register(
                RegisterRequest(email, firstName, lastName, password, referralMatricula)
            )
            if (response.isSuccessful) {
                val body = response.body()
                val authData = body?.data
                if (authData != null) {
                    sessionManager.saveToken(authData.token)
                    AuthResult.Success(authData.user)
                } else {
                    AuthResult.Error("Respuesta inesperada del servidor")
                }
            } else {
                val message = when (response.code()) {
                    409 -> "Ese correo ya está registrado"
                    422 -> "La matrícula de referido no es válida"
                    else -> "Error al registrarse (${response.code()})"
                }
                AuthResult.Error(message)
            }
        } catch (e: Exception) {
            AuthResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        return try {
            val response = authService.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val authData = response.body()?.data
                if (authData != null) {
                    sessionManager.saveToken(authData.token)
                    AuthResult.Success(authData.user)
                } else {
                    AuthResult.Error("Respuesta inesperada del servidor")
                }
            } else {
                val message = when (response.code()) {
                    401 -> "Correo o clave incorrectos"
                    else -> "Error al iniciar sesión (${response.code()})"
                }
                AuthResult.Error(message)
            }
        } catch (e: Exception) {
            AuthResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun forgotPassword(email: String, referralMatricula: String): AuthResult {
        return try {
            val response = authService.forgotPassword(ForgotPasswordRequest(email, referralMatricula))
            if (response.isSuccessful) {
                AuthResult.Success(User("", "", null, null, null, null, null, null, false, null, null, null, null))
            } else {
                AuthResult.Error("No se pudo procesar la solicitud (${response.code()})")
            }
        } catch (e: Exception) {
            AuthResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}