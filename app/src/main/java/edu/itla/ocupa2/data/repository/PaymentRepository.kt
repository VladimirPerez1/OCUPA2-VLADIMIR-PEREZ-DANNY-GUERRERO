package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.remote.PaymentService
import edu.itla.ocupa2.data.remote.dto.Payment
import edu.itla.ocupa2.data.remote.dto.PaymentRequest

sealed class PaymentResult {
    data class Success(val payment: Payment) : PaymentResult()
    data class Error(val message: String) : PaymentResult()
}

sealed class PaymentListResult {
    data class Success(val items: List<Payment>) : PaymentListResult()
    data class Error(val message: String) : PaymentListResult()
}

class PaymentRepository(private val paymentService: PaymentService) {

    suspend fun pay(
        cardNumber: String,
        cvv: String,
        expMonth: Int,
        expYear: Int,
        cardholder: String?
    ): PaymentResult {
        return try {
            val response = paymentService.createPayment(
                PaymentRequest(cardNumber, cvv, expMonth, expYear, cardholder)
            )
            if (response.isSuccessful) {
                val payment = response.body()?.data
                if (payment != null) {
                    PaymentResult.Success(payment)
                } else {
                    PaymentResult.Error("Respuesta inesperada del servidor")
                }
            } else {
                val message = when (response.code()) {
                    402 -> "Pago rechazado. Verifica los datos de la tarjeta"
                    else -> "Error al procesar el pago (${response.code()})"
                }
                PaymentResult.Error(message)
            }
        } catch (e: Exception) {
            PaymentResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun getMyPayments(): PaymentListResult {
        return try {
            val response = paymentService.getMyPayments()
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                PaymentListResult.Success(items)
            } else {
                PaymentListResult.Error("No se pudieron cargar tus pagos (${response.code()})")
            }
        } catch (e: Exception) {
            PaymentListResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}