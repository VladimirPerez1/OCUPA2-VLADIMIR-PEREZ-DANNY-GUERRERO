package edu.itla.ocupa2.ui.jobs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.itla.ocupa2.data.remote.dto.Application

@Composable
fun ManageApplicantsScreen(
    viewModel: ManageApplicantsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is ApplicantsUiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is ApplicantsUiState.Error -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.loadApplicants() }) { Text("Reintentar") }
                }
            }
        }
        is ApplicantsUiState.Success -> {
            if (state.items.isEmpty()) {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Todavía nadie ha aplicado a esta oferta")
                }
            } else {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items) { application ->
                        ApplicantCard(
                            application = application,
                            onRate = { rating -> application.id?.let { viewModel.rate(it, rating) } },
                            onSetStatus = { status -> application.id?.let { viewModel.setStatus(it, status) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicantCard(
    application: Application,
    onRate: (Int) -> Unit,
    onSetStatus: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                application.applicant?.nombre ?: "Aplicante",
                style = MaterialTheme.typography.titleMedium
            )
            application.applicant?.email?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(6.dp))

            StatusBadge(status = application.status)

            Spacer(modifier = Modifier.height(6.dp))
            if (!application.comment.isNullOrBlank()) {
                Text(application.comment, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Calificación con estrellas
            Row {
                for (i in 1..5) {
                    IconButton(onClick = { onRate(i) }, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = if ((application.rating ?: 0) >= i) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = "Calificar $i",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Acciones de estado
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onSetStatus("discarded") }) { Text("Descartar") }
                OutlinedButton(onClick = { onSetStatus("finalist") }) { Text("Finalista") }
                Button(onClick = { onSetStatus("winner") }) { Text("Ganador") }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String?) {
    val (text, color) = when (status) {
        "discarded" -> "Descartado" to MaterialTheme.colorScheme.error
        "finalist" -> "Finalista" to MaterialTheme.colorScheme.tertiary
        "winner" -> "Ganador" to MaterialTheme.colorScheme.primary
        else -> "En revisión" to MaterialTheme.colorScheme.outline
    }
    AssistChip(onClick = {}, label = { Text(text) }, colors = AssistChipDefaults.assistChipColors(labelColor = color))
}