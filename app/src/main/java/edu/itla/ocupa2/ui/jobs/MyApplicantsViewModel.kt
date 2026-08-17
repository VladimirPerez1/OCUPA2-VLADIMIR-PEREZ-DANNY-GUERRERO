package edu.itla.ocupa2.ui.jobs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.itla.ocupa2.data.remote.dto.Application

@Composable
fun MyApplicationsScreen(
    viewModel: MyApplicationsViewModel,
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
                    Button(onClick = { viewModel.loadMyApplications() }) { Text("Reintentar") }
                }
            }
        }
        is ApplicantsUiState.Success -> {
            if (state.items.isEmpty()) {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Todavía no has aplicado a ninguna oferta")
                }
            } else {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items) { application ->
                        MyApplicationCard(application)
                    }
                }
            }
        }
    }
}

@Composable
private fun MyApplicationCard(application: Application) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                application.jobTypeName ?: "Empleo",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            ApplicationStatusBadge(status = application.status)
            if (application.rating != null && application.rating > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Calificación: ${application.rating} / 5", style = MaterialTheme.typography.bodySmall)
            }
            if (!application.comment.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(application.comment, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ApplicationStatusBadge(status: String?) {
    val (text, color) = when (status) {
        "discarded" -> "Descartado" to MaterialTheme.colorScheme.error
        "finalist" -> "Finalista" to MaterialTheme.colorScheme.tertiary
        "winner" -> "¡Ganador! 🎉" to MaterialTheme.colorScheme.primary
        else -> "En revisión" to MaterialTheme.colorScheme.outline
    }
    AssistChip(onClick = {}, label = { Text(text) }, colors = AssistChipDefaults.assistChipColors(labelColor = color))
}