package edu.itla.ocupa2.data.remote.dto

data class Experience(
    val id: String?,
    val title: String?,
    val description: String?,
    val jobTypeKey: String?,
    val certificateImage: String?,
    val createdAt: String?
)

data class CreateExperienceRequest(
    val title: String,
    val description: String,
    val jobTypeKey: String? = null,
    val certificateImage: String? = null
)