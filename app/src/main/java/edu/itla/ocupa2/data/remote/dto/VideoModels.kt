package edu.itla.ocupa2.data.remote.dto

data class Video(
    val id: String?,
    val youtubeId: String?,
    val url: String?,
    val title: String?,
    val description: String?,
    val thumbnail: String?,
    val order: Int?
)