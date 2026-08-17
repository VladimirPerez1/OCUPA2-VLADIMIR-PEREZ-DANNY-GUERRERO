package edu.itla.ocupa2.data.remote

import edu.itla.ocupa2.data.remote.dto.ApiResponse
import edu.itla.ocupa2.data.remote.dto.ChangePasswordRequest
import edu.itla.ocupa2.data.remote.dto.UpdateProfileRequest
import edu.itla.ocupa2.data.remote.dto.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface ProfileService {

    @GET("me")
    suspend fun getMe(): Response<ApiResponse<User>>

    @PUT("me/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<User>>

    @PUT("me/password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse<Unit>>
}