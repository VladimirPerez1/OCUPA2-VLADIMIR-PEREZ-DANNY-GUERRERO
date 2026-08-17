package edu.itla.ocupa2.data.remote

import edu.itla.ocupa2.data.remote.dto.ApiResponse
import edu.itla.ocupa2.data.remote.dto.NewsItem
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsService {
    @GET("news")
    suspend fun getNews(@Query("limit") limit: Int = 12): Response<ApiResponse<List<NewsItem>>>
}