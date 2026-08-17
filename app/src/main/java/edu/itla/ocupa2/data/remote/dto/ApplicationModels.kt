package edu.itla.ocupa2.data.remote.dto

data class Applicant(
    val id: String?,
    val nombre: String?,
    val email: String?
)

data class Application(
    val id: String?,
    val offerId: String?,
    val jobTypeName: String?,
    val comment: String?,
    val status: String?, // applied, discarded, finalist, winner
    val rating: Int?,
    val applicant: Applicant?,
    val createdAt: String?
)

data class UpdateApplicationRequest(
    val rating: Int? = null,
    val status: String? = null,
    val salary: Double? = null,
    val currency: String? = null,
    val startDate: String? = null,
    val duration: String? = null
)