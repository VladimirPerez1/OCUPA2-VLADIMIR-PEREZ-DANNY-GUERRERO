package edu.itla.ocupa2.data.remote

import edu.itla.ocupa2.data.remote.dto.ApiResponse
import edu.itla.ocupa2.data.remote.dto.ApplyToOfferRequest
import edu.itla.ocupa2.data.remote.dto.Offer
import edu.itla.ocupa2.data.remote.dto.OfferCreateRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface OfferService {

    @GET("offers")
    suspend fun getOffers(
        @Query("jobTypeKey") jobTypeKey: String? = null,
        @Query("contractType") contractType: String? = null
    ): Response<ApiResponse<List<Offer>>>

    @GET("offers/{id}")
    suspend fun getOfferDetail(@Path("id") id: String): Response<ApiResponse<Offer>>

    @POST("offers/{id}/apply")
    suspend fun applyToOffer(
        @Path("id") id: String,
        @Body request: ApplyToOfferRequest
    ): Response<ApiResponse<Unit>>

    @POST("offers")
    suspend fun createOffer(@Body request: OfferCreateRequest): Response<ApiResponse<Offer>>

    @GET("me/offers")
    suspend fun getMyOffers(): Response<ApiResponse<List<Offer>>>
}