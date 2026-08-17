package edu.itla.ocupa2.data.remote

import edu.itla.ocupa2.data.remote.dto.ApiResponse
import edu.itla.ocupa2.data.remote.dto.Payment
import edu.itla.ocupa2.data.remote.dto.PaymentRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface PaymentService {

    @POST("payments")
    suspend fun createPayment(@Body request: PaymentRequest): Response<ApiResponse<Payment>>

    @GET("me/payments")
    suspend fun getMyPayments(): Response<ApiResponse<List<Payment>>>
}