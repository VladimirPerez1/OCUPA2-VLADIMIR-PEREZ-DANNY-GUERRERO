package edu.itla.ocupa2.data.remote

import edu.itla.ocupa2.data.remote.dto.ApiResponse
import edu.itla.ocupa2.data.remote.dto.UploadData
import edu.itla.ocupa2.data.remote.dto.UploadRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface UploadService {
    @POST("uploads")
    suspend fun uploadImage(@Body request: UploadRequest): Response<ApiResponse<UploadData>>
}