package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.remote.OfferService
import edu.itla.ocupa2.data.remote.dto.ApplyToOfferRequest
import edu.itla.ocupa2.data.remote.dto.Offer
import edu.itla.ocupa2.data.remote.dto.OfferCreateRequest

sealed class OfferListResult {
    data class Success(val items: List<Offer>) : OfferListResult()
    data class Error(val message: String) : OfferListResult()
}

sealed class OfferDetailResult {
    data class Success(val offer: Offer) : OfferDetailResult()
    data class Error(val message: String) : OfferDetailResult()
}

sealed class ApplyResult {
    object Success : ApplyResult()
    data class Error(val message: String) : ApplyResult()
}

sealed class CreateOfferResult {
    data class Success(val offer: Offer) : CreateOfferResult()
    data class Error(val message: String) : CreateOfferResult()
}

class OfferRepository(private val offerService: OfferService) {

    suspend fun getOffers(jobTypeKey: String?, contractType: String?): OfferListResult {
        return try {
            val response = offerService.getOffers(jobTypeKey, contractType)
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                OfferListResult.Success(items)
            } else {
                OfferListResult.Error("No se pudieron cargar las ofertas (${response.code()})")
            }
        } catch (e: Exception) {
            OfferListResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun getOfferDetail(id: String): OfferDetailResult {
        return try {
            val response = offerService.getOfferDetail(id)
            val offer = response.body()?.data
            if (response.isSuccessful && offer != null) {
                OfferDetailResult.Success(offer)
            } else {
                OfferDetailResult.Error("No se pudo cargar la oferta (${response.code()})")
            }
        } catch (e: Exception) {
            OfferDetailResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun applyToOffer(id: String, request: ApplyToOfferRequest): ApplyResult {
        return try {
            val response = offerService.applyToOffer(id, request)
            if (response.isSuccessful) {
                ApplyResult.Success
            } else {
                val message = when (response.code()) {
                    409 -> "Ya aplicaste a esta oferta"
                    else -> "Error al aplicar (${response.code()})"
                }
                ApplyResult.Error(message)
            }
        } catch (e: Exception) {
            ApplyResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun createOffer(request: OfferCreateRequest): CreateOfferResult {
        return try {
            val response = offerService.createOffer(request)
            if (response.isSuccessful) {
                val offer = response.body()?.data
                if (offer != null) {
                    CreateOfferResult.Success(offer)
                } else {
                    CreateOfferResult.Error("Respuesta inesperada del servidor")
                }
            } else {
                val message = when (response.code()) {
                    402 -> "El pago no es válido o ya fue usado"
                    422 -> "Revisa los datos de la oferta (falta algún campo obligatorio)"
                    else -> "Error al publicar la oferta (${response.code()})"
                }
                CreateOfferResult.Error(message)
            }
        } catch (e: Exception) {
            CreateOfferResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun getMyOffers(): OfferListResult {
        return try {
            val response = offerService.getMyOffers()
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                OfferListResult.Success(items)
            } else {
                OfferListResult.Error("No se pudieron cargar tus ofertas (${response.code()})")
            }
        } catch (e: Exception) {
            OfferListResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}