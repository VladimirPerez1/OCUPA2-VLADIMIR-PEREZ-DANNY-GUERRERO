package edu.itla.ocupa2.data.remote.dto

data class OfferLocation(
    val lat: Double?,
    val lng: Double?
)

data class OfferPayment(
    val amount: Double?,
    val currency: String?
)

data class OfferQuestion(
    val label: String?,
    val type: String?, // text, date, select, check
    val required: Boolean?,
    val options: List<String>?
)

data class Offer(
    val id: String?,
    val jobTypeKey: String?,
    val jobTypeName: String?,
    val contractType: String?, // temporal, fijo, horas
    val description: String?,
    val address: String?,
    val photo: String?,
    val location: OfferLocation?,
    val payment: OfferPayment?,
    val deadline: String?,
    val questions: List<OfferQuestion>?,
    val likesCount: Int?,
    val liked: Boolean?,
    val active: Boolean?,
    val createdAt: String?
)

data class ApplyAnswer(
    val questionId: String,
    val value: Any?
)

data class ApplyToOfferRequest(
    val comment: String,
    val answers: List<ApplyAnswer>? = null
)

data class OfferCreateRequest(
    val jobTypeKey: String,
    val contractType: String,
    val description: String,
    val address: String,
    val photo: String,
    val paymentId: String,
    val location: OfferLocation? = null,
    val payment: OfferPayment? = null,
    val deadline: String? = null,
    val customAnswers: Map<String, String>? = null,
    val questions: List<OfferQuestion>? = null
)