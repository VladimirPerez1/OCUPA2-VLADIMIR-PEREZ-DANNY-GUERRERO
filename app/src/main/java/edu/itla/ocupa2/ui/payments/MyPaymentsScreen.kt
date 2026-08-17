package edu.itla.ocupa2.ui.payments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.itla.ocupa2.data.remote.dto.Payment

@Composable
fun MyPaymentsScreen(
    viewModel: MyPaymentsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is MyPaymentsUiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is MyPaymentsUiState.Error -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.loadPayments() }) { Text("Reintentar") }
                }
            }
        }
        is MyPaymentsUiState.Success -> {
            if (state.items.isEmpty()) {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Todavía no has realizado ningún pago")
                }
            } else {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items) { payment ->
                        PaymentCard(payment)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentCard(payment: Payment) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "${payment.amount ?: "-"} ${payment.currency ?: "USD"}",
                    style = MaterialTheme.typography.titleMedium
                )
                payment.createdAt?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
            }
            StatusChip(status = payment.status)
        }
    }
}

@Composable
private fun StatusChip(status: String?) {
    val (text, color) = when (status) {
        "approved", "success" -> "Aprobado" to MaterialTheme.colorScheme.primary
        "rejected", "failed" -> "Rechazado" to MaterialTheme.colorScheme.error
        else -> (status ?: "Pendiente") to MaterialTheme.colorScheme.outline
    }
    AssistChip(onClick = {}, label = { Text(text) }, colors = AssistChipDefaults.assistChipColors(labelColor = color))
}