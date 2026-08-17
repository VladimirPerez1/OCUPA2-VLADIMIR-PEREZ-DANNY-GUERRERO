package edu.itla.ocupa2.ui.jobs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import edu.itla.ocupa2.data.remote.dto.ApplyAnswer
import edu.itla.ocupa2.data.remote.dto.Offer
import edu.itla.ocupa2.data.remote.dto.OfferQuestion

@Composable
fun OfferDetailScreen(
    viewModel: OfferDetailViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val applyState by viewModel.applyState.collectAsState()

    when (val state = uiState) {
        is OfferDetailUiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is OfferDetailUiState.Error -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.loadDetail() }) { Text("Reintentar") }
                }
            }
        }
        is OfferDetailUiState.Success -> {
            OfferDetailContent(
                offer = state.offer,
                applyState = applyState,
                onApply = { comment, answers -> viewModel.apply(comment, answers) },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun OfferDetailContent(
    offer: Offer,
    applyState: ApplyUiState,
    onApply: (String, List<ApplyAnswer>) -> Unit,
    modifier: Modifier
) {
    var comment by remember { mutableStateOf("") }
    val answers = remember { mutableStateMapOf<Int, String>() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (!offer.photo.isNullOrBlank()) {
            AsyncImage(
                model = offer.photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(
            offer.jobTypeName ?: offer.jobTypeKey ?: "Empleo",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row {
            offer.contractType?.let {
                AssistChip(onClick = {}, label = { Text(it) })
                Spacer(modifier = Modifier.width(8.dp))
            }
            offer.payment?.let { p ->
                if (p.amount != null) {
                    Text(
                        "${p.amount} ${p.currency ?: ""}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!offer.description.isNullOrBlank()) {
            Text("Descripción", style = MaterialTheme.typography.labelLarge)
            Text(offer.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (!offer.address.isNullOrBlank()) {
            Text("Ubicación", style = MaterialTheme.typography.labelLarge)
            Text(offer.address, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (!offer.deadline.isNullOrBlank()) {
            Text("Fecha límite para aplicar", style = MaterialTheme.typography.labelLarge)
            Text(offer.deadline, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(12.dp))
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // ---------- Formulario para aplicar ----------

        if (applyState is ApplyUiState.Success) {
            Text(
                "¡Aplicaste con éxito! Puedes ver el estado en 'Mis aplicaciones'.",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium
            )
        } else {
            Text("Aplicar a esta oferta", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("¿Por qué te consideras apto?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Preguntas adicionales dinámicas, definidas por quien publicó
            offer.questions?.forEachIndexed { index, question ->
                DynamicQuestionField(
                    question = question,
                    value = answers[index] ?: "",
                    onValueChange = { answers[index] = it }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (applyState is ApplyUiState.Error) {
                Text(
                    applyState.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Button(
                onClick = {
                    val answerList = offer.questions?.mapIndexedNotNull { index, q ->
                        answers[index]?.let { value ->
                            ApplyAnswer(questionId = q.label ?: index.toString(), value = value)
                        }
                    } ?: emptyList()
                    onApply(comment, answerList)
                },
                enabled = applyState !is ApplyUiState.Loading && comment.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (applyState is ApplyUiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Aplicar")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun DynamicQuestionField(
    question: OfferQuestion,
    value: String,
    onValueChange: (String) -> Unit
) {
    when (question.type) {
        "check" -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = value == "true",
                    onCheckedChange = { onValueChange(it.toString()) }
                )
                Text(question.label ?: "")
            }
        }
        "select" -> {
            Text(question.label ?: "", style = MaterialTheme.typography.labelLarge)
            Row {
                question.options?.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = value == option,
                            onClick = { onValueChange(option) }
                        )
                        Text(option)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }
        }
        else -> {
            // "text", "date", o cualquier otro tipo: campo de texto simple
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(question.label ?: "") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}