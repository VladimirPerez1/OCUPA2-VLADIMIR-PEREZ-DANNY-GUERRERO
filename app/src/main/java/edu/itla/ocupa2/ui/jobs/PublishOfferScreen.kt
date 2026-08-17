package edu.itla.ocupa2.ui.jobs

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import edu.itla.ocupa2.data.remote.dto.OfferQuestion
import edu.itla.ocupa2.ui.common.CardPaymentForm
import edu.itla.ocupa2.ui.common.ImagePickerField
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishOfferScreen(
    viewModel: PublishOfferViewModel,
    onPublished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val step by viewModel.step.collectAsState()
    val jobTypes by viewModel.jobTypes.collectAsState()
    val context = LocalContext.current

    // ---------- Estado del formulario ----------
    var jobTypeKey by remember { mutableStateOf("") }
    var contractType by remember { mutableStateOf("temporal") }
    var description by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var paymentAmount by remember { mutableStateOf("") }
    var paymentCurrency by remember { mutableStateOf("DOP") }
    var deadlineMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var markerPosition by remember { mutableStateOf(LatLng(18.4861, -69.9312)) }
    val questions = remember { mutableStateListOf<OfferQuestion>() }

    val dateFormatter = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val deadlineText = deadlineMillis?.let { dateFormatter.format(it) } ?: ""

    when (val currentStep = step) {

        is PublishStep.Success -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("¡Oferta publicada con éxito! 🎉", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onPublished) { Text("Ver mis ofertas") }
                }
            }
        }

        is PublishStep.ReadyToPay, is PublishStep.Paying -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                CardPaymentForm(
                    isLoading = currentStep is PublishStep.Paying,
                    errorMessage = null,
                    onSubmit = { cardNumber, cvv, expMonth, expYear, cardholder ->
                        viewModel.submitPayment(cardNumber, cvv, expMonth, expYear, cardholder)
                    }
                )
            }
        }

        is PublishStep.UploadingPhoto, is PublishStep.CreatingOffer -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        if (currentStep is PublishStep.UploadingPhoto) "Subiendo foto..."
                        else "Publicando oferta..."
                    )
                }
            }
        }

        is PublishStep.Error -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(currentStep.message, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(16.dp))
                    if (currentStep.canRetryFromPayment) {
                        Button(onClick = { viewModel.resetToForm() }) {
                            Text("Volver a intentar desde el inicio")
                        }
                    } else {
                        Button(onClick = { viewModel.resetToForm() }) { Text("Volver al formulario") }
                    }
                }
            }
        }

        is PublishStep.Form -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Tipo de empleo", style = MaterialTheme.typography.labelLarge)
                    var expanded by remember { mutableStateOf(false) }
                    val selectedName = jobTypes.find { it.key == jobTypeKey }?.name ?: "Selecciona un tipo"
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = selectedName,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            jobTypes.forEach { jobType ->
                                DropdownMenuItem(
                                    text = { Text(jobType.name ?: jobType.key) },
                                    onClick = {
                                        jobTypeKey = jobType.key
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Text("Tipo de contrato", style = MaterialTheme.typography.labelLarge)
                    Row {
                        listOf("temporal" to "Temporal", "fijo" to "Fijo", "horas" to "Por horas").forEach { (value, label) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = contractType == value, onClick = { contractType = value })
                                Text(label)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción del trabajo") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Dirección") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("Ubicación (toca el mapa para marcar el lugar)", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    val cameraPositionState = rememberCameraPositionState {
                        position = CameraPosition.fromLatLngZoom(markerPosition, 12f)
                    }
                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)) {
                        GoogleMap(
                            modifier = Modifier.fillMaxSize(),
                            cameraPositionState = cameraPositionState,
                            onMapClick = { latLng -> markerPosition = latLng }
                        ) {
                            Marker(state = MarkerState(position = markerPosition))
                        }
                    }
                }

                item {
                    Row {
                        OutlinedTextField(
                            value = paymentAmount,
                            onValueChange = { paymentAmount = it },
                            label = { Text("Pago ofrecido") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = paymentCurrency,
                            onValueChange = { paymentCurrency = it },
                            label = { Text("Moneda") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = deadlineText,
                        onValueChange = {},
                        label = { Text("Fecha límite para aplicar") },
                        readOnly = true,
                        trailingIcon = {
                            TextButton(onClick = { showDatePicker = true }) { Text("Elegir") }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    ImagePickerField(
                        label = "Foto del empleo (obligatoria)",
                        imageUri = photoUri,
                        onImageSelected = { photoUri = it }
                    )
                }

                item {
                    Text("Preguntas adicionales (opcional)", style = MaterialTheme.typography.labelLarge)
                }

                items(questions.size) { index ->
                    val q = questions[index]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${q.label} (${q.type})", modifier = Modifier.weight(1f))
                        IconButton(onClick = { questions.removeAt(index) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Quitar pregunta")
                        }
                    }
                }

                item {
                    AddQuestionRow(onAdd = { question -> questions.add(question) })
                }

                item {
                    Button(
                        onClick = {
                            val formData = OfferFormData(
                                jobTypeKey = jobTypeKey,
                                contractType = contractType,
                                description = description,
                                address = address,
                                lat = markerPosition.latitude,
                                lng = markerPosition.longitude,
                                paymentAmount = paymentAmount.toDoubleOrNull(),
                                paymentCurrency = paymentCurrency,
                                deadline = deadlineText.ifBlank { null },
                                customAnswers = emptyMap(),
                                questions = questions.toList()
                            )
                            viewModel.submitForm(context, formData, photoUri)
                        },
                        enabled = jobTypeKey.isNotBlank() && description.isNotBlank() &&
                                address.isNotBlank() && photoUri != null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continuar al pago")
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            if (showDatePicker) {
                val datePickerState = rememberDatePickerState()
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            deadlineMillis = datePickerState.selectedDateMillis
                            showDatePicker = false
                        }) { Text("Aceptar") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }
        }
    }
}

@Composable
private fun AddQuestionRow(onAdd: (OfferQuestion) -> Unit) {
    var label by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("text") }

    Column {
        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Texto de la pregunta") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row {
            listOf("text" to "Texto", "date" to "Fecha", "select" to "Opción", "check" to "Sí/No").forEach { (value, l) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = type == value, onClick = { type = value })
                    Text(l)
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = {
                if (label.isNotBlank()) {
                    onAdd(OfferQuestion(label = label, type = type, required = false, options = null))
                    label = ""
                }
            },
            enabled = label.isNotBlank()
        ) {
            Text("Agregar pregunta")
        }
    }
}