package edu.itla.ocupa2.data.remote

import edu.itla.ocupa2.data.remote.dto.ApiResponse
import edu.itla.ocupa2.data.remote.dto.CreateExperienceRequest
import edu.itla.ocupa2.data.remote.dto.Experience
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ExperienceService {

    @GET("me/experiences")
    suspend fun getMyExperiences(): Response<ApiResponse<List<Experience>>>

    @POST("me/experiences")
    suspend fun addExperience(@Body request: CreateExperienceRequest): Response<ApiResponse<Experience>>

    @DELETE("me/experiences/{id}")
    suspend fun deleteExperience(@Path("id") id: String): Response<ApiResponse<Unit>>
}