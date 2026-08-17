package edu.itla.ocupa2.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * Formulario de tarjeta reusable. No hace la llamada al API,
 * solo recolecta los datos y los expone via onSubmit.
 */
@Composable
fun CardPaymentForm(
    isLoading: Boolean,
    errorMessage: String?,
    onSubmit: (cardNumber: String, cvv: String, expMonth: Int, expYear: Int, cardholder: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var cardNumber by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var expMonth by remember { mutableStateOf("") }
    var expYear by remember { mutableStateOf("") }
    var cardholder by remember { mutableStateOf("") }

    Column(modifier = modifier) {
        Text("Pago de publicación: 1.00 USD", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Tarjeta de prueba: 4242 4242 4242 4242 (aprobada)",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = cardholder,
            onValueChange = { cardholder = it },
            label = { Text("Nombre del titular") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = cardNumber,
            onValueChange = { if (it.length <= 16) cardNumber = it },
            label = { Text("Número de tarjeta") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row {
            OutlinedTextField(
                value = expMonth,
                onValueChange = { if (it.length <= 2) expMonth = it },
                label = { Text("Mes (MM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = expYear,
                onValueChange = { if (it.length <= 4) expYear = it },
                label = { Text("Año (AAAA)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = cvv,
                onValueChange = { if (it.length <= 4) cvv = it },
                label = { Text("CVV") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (errorMessage != null) {
            Text(
                errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            onClick = {
                onSubmit(
                    cardNumber,
                    cvv,
                    expMonth.toIntOrNull() ?: 0,
                    expYear.toIntOrNull() ?: 0,
                    cardholder
                )
            },
            enabled = !isLoading &&
                    cardNumber.length >= 15 && cvv.length >= 3 &&
                    expMonth.isNotBlank() && expYear.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
            } else {
                Text("Pagar 1.00 USD")
            }
        }
    }
}