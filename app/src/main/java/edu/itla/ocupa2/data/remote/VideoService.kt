package edu.itla.ocupa2.data.remote

import edu.itla.ocupa2.data.remote.dto.ApiResponse
import edu.itla.ocupa2.data.remote.dto.Video
import retrofit2.Response
import retrofit2.http.GET

interface VideoService {
    @GET("videos")
    suspend fun getVideos(): Response<ApiResponse<List<Video>>>
}