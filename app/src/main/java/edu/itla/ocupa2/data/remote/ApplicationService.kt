package edu.itla.ocupa2.data.remote

import edu.itla.ocupa2.data.remote.dto.ApiResponse
import edu.itla.ocupa2.data.remote.dto.Application
import edu.itla.ocupa2.data.remote.dto.UpdateApplicationRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface ApplicationService {

    @GET("offers/{id}/applications")
    suspend fun getApplicantsForOffer(@Path("id") offerId: String): Response<ApiResponse<List<Application>>>

    @GET("me/applications")
    suspend fun getMyApplications(): Response<ApiResponse<List<Application>>>

    @PATCH("applications/{id}")
    suspend fun updateApplication(
        @Path("id") applicationId: String,
        @Body request: UpdateApplicationRequest
    ): Response<ApiResponse<Application>>
}