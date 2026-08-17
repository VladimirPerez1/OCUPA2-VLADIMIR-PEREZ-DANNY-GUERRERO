package edu.itla.ocupa2.data.remote

import edu.itla.ocupa2.data.remote.dto.ApiResponse
import edu.itla.ocupa2.data.remote.dto.JobType
import retrofit2.Response
import retrofit2.http.GET

interface CatalogService {
    @GET("job-types")
    suspend fun getJobTypes(): Response<ApiResponse<List<JobType>>>
}