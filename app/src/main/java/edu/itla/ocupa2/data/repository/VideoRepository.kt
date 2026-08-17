package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.remote.VideoService
import edu.itla.ocupa2.data.remote.dto.Video

sealed class VideoResult {
    data class Success(val items: List<Video>) : VideoResult()
    data class Error(val message: String) : VideoResult()
}

class VideoRepository(private val videoService: VideoService) {

    suspend fun getVideos(): VideoResult {
        return try {
            val response = videoService.getVideos()
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                VideoResult.Success(items)
            } else {
                VideoResult.Error("No se pudieron cargar los videos (${response.code()})")
            }
        } catch (e: Exception) {
            VideoResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}