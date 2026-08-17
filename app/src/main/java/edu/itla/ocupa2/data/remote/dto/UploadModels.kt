package edu.itla.ocupa2.data.remote.dto

data class UploadRequest(
    val image: String,
    val filename: String? = null
)

data class UploadData(
    val key: String?,
    val url: String?,
    val mime: String?,
    val size: Long?
)