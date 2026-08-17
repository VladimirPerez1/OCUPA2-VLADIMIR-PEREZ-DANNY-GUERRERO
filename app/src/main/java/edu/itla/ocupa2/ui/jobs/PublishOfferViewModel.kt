package edu.itla.ocupa2.ui.jobs

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.itla.ocupa2.data.remote.dto.Offer
import edu.itla.ocupa2.data.remote.dto.OfferCreateRequest
import edu.itla.ocupa2.data.remote.dto.OfferLocation
import edu.itla.ocupa2.data.remote.dto.OfferPayment
import edu.itla.ocupa2.data.remote.dto.OfferQuestion
import edu.itla.ocupa2.data.repository.CatalogResult
import edu.itla.ocupa2.data.repository.CatalogRepository
import edu.itla.ocupa2.data.repository.CreateOfferResult
import edu.itla.ocupa2.data.repository.OfferRepository
import edu.itla.ocupa2.data.repository.PaymentRepository
import edu.itla.ocupa2.data.repository.PaymentResult
import edu.itla.ocupa2.data.repository.UploadRepository
import edu.itla.ocupa2.data.repository.UploadResult
import edu.itla.ocupa2.util.uriToBase64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Datos recolectados en el formulario, antes de subir foto/pagar
data class OfferFormData(
    val jobTypeKey: String,
    val contractType: String,
    val description: String,
    val address: String,
    val lat: Double?,
    val lng: Double?,
    val paymentAmount: Double?,
    val paymentCurrency: String,
    val deadline: String?,
    val customAnswers: Map<String, String>,
    val questions: List<OfferQuestion>
)

sealed class PublishStep {
    object Form : PublishStep()
    object UploadingPhoto : PublishStep()
    object ReadyToPay : PublishStep()
    object Paying : PublishStep()
    object CreatingOffer : PublishStep()
    data class Success(val offer: Offer) : PublishStep()
    data class Error(val message: String, val canRetryFromPayment: Boolean) : PublishStep()
}

class PublishOfferViewModel(
    private val offerRepository: OfferRepository,
    private val uploadRepository: UploadRepository,
    private val paymentRepository: PaymentRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _step = MutableStateFlow<PublishStep>(PublishStep.Form)
    val step: StateFlow<PublishStep> = _step

    private val _jobTypes = MutableStateFlow<List<edu.itla.ocupa2.data.remote.dto.JobType>>(emptyList())
    val jobTypes: StateFlow<List<edu.itla.ocupa2.data.remote.dto.JobType>> = _jobTypes

    private var pendingFormData: OfferFormData? = null
    private var pendingPhotoUrl: String? = null

    init {
        viewModelScope.launch {
            when (val result = catalogRepository.getJobTypes()) {
                is CatalogResult.Success -> _jobTypes.value = result.items
                is CatalogResult.Error -> { /* silencioso, el filtro de tipos no es crítico aquí */ }
            }
        }
    }

    /** Paso 1: sube la foto y, si sale bien, pasa a la pantalla de pago. */
    fun submitForm(context: Context, formData: OfferFormData, photoUri: Uri?) {
        if (photoUri == null) {
            _step.value = PublishStep.Error("Debes agregar una foto para la oferta", canRetryFromPayment = false)
            return
        }
        pendingFormData = formData
        _step.value = PublishStep.UploadingPhoto

        viewModelScope.launch {
            val base64 = uriToBase64(context, photoUri)
            if (base64 == null) {
                _step.value = PublishStep.Error("No se pudo procesar la imagen", canRetryFromPayment = false)
                return@launch
            }
            when (val result = uploadRepository.uploadImage(base64, "offer.jpg")) {
                is UploadResult.Success -> {
                    pendingPhotoUrl = result.url
                    _step.value = PublishStep.ReadyToPay
                }
                is UploadResult.Error -> {
                    _step.value = PublishStep.Error(result.message, canRetryFromPayment = false)
                }
            }
        }
    }

    /** Paso 2: cobra 1 USD y, si aprueba, crea la oferta. */
    fun submitPayment(cardNumber: String, cvv: String, expMonth: Int, expYear: Int, cardholder: String) {
        val formData = pendingFormData
        val photoUrl = pendingPhotoUrl
        if (formData == null || photoUrl == null) {
            _step.value = PublishStep.Error("Ocurrió un error inesperado, intenta de nuevo desde el inicio", canRetryFromPayment = false)
            return
        }

        _step.value = PublishStep.Paying
        viewModelScope.launch {
            when (val payResult = paymentRepository.pay(cardNumber, cvv, expMonth, expYear, cardholder)) {
                is PaymentResult.Success -> {
                    val paymentId = payResult.payment.id
                    if (paymentId == null) {
                        _step.value = PublishStep.Error("El pago no devolvió un identificador válido", canRetryFromPayment = true)
                        return@launch
                    }
                    createOffer(formData, photoUrl, paymentId)
                }
                is PaymentResult.Error -> {
                    _step.value = PublishStep.Error(payResult.message, canRetryFromPayment = true)
                }
            }
        }
    }

    private suspend fun createOffer(formData: OfferFormData, photoUrl: String, paymentId: String) {
        _step.value = PublishStep.CreatingOffer

        val request = OfferCreateRequest(
            jobTypeKey = formData.jobTypeKey,
            contractType = formData.contractType,
            description = formData.description,
            address = formData.address,
            photo = photoUrl,
            paymentId = paymentId,
            location = if (formData.lat != null && formData.lng != null) {
                OfferLocation(formData.lat, formData.lng)
            } else null,
            payment = formData.paymentAmount?.let { OfferPayment(it, formData.paymentCurrency) },
            deadline = formData.deadline,
            customAnswers = formData.customAnswers.ifEmpty { null },
            questions = formData.questions.ifEmpty { null }
        )

        when (val result = offerRepository.createOffer(request)) {
            is CreateOfferResult.Success -> _step.value = PublishStep.Success(result.offer)
            is CreateOfferResult.Error -> _step.value = PublishStep.Error(result.message, canRetryFromPayment = true)
        }
    }

    fun resetToForm() {
        pendingFormData = null
        pendingPhotoUrl = null
        _step.value = PublishStep.Form
    }
}

class PublishOfferViewModelFactory(
    private val offerRepository: OfferRepository,
    private val uploadRepository: UploadRepository,
    private val paymentRepository: PaymentRepository,
    private val catalogRepository: CatalogRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PublishOfferViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PublishOfferViewModel(
                offerRepository, uploadRepository, paymentRepository, catalogRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}