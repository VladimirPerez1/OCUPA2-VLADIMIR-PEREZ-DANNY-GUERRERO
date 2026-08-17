package edu.itla.ocupa2.data.remote.dto

// ---------- Requests ----------

data class RegisterRequest(
    val email: String,
    val firstName: String,
    val lastName: String,
    val password: String,
    val referralMatricula: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class ForgotPasswordRequest(
    val email: String,
    val referralMatricula: String
)

// ---------- Responses ----------

data class ApiResponse<T>(
    val ok: Boolean,
    val data: T?
)

data class AuthData(
    val token: String,
    val tokenType: String,
    val user: User
)

data class User(
    val id: String,
    val email: String,
    val firstName: String?,
    val lastName: String?,
    val nombre: String?,
    val cedula: String?,
    val gender: String?,
    val birthDate: String?,
    val profileCompleted: Boolean,
    val referralMatricula: String?,
    val role: String?,
    val createdAt: String?,
    val lastLoginAt: String?
)