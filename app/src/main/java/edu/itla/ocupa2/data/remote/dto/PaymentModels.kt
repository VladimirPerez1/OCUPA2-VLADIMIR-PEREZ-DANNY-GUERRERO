package edu.itla.ocupa2.data.remote.dto

data class PaymentRequest(
    val cardNumber: String,
    val cvv: String,
    val expMonth: Int,
    val expYear: Int,
    val cardholder: String? = null
)

data class Payment(
    val id: String?,
    val amount: Double?,
    val currency: String?,
    val status: String?,
    val createdAt: String?,
    val offerId: String?
)