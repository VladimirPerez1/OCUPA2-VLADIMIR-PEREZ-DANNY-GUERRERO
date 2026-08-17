package edu.itla.ocupa2.data.remote.dto

data class UpdateProfileRequest(
    val firstName: String,
    val lastName: String,
    val cedula: String,
    val gender: String,
    val birthDate: String
)

data class ChangePasswordRequest(
    val password: String
)