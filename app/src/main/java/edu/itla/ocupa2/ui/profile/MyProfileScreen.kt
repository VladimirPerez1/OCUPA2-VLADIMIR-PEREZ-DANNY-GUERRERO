package edu.itla.ocupa2.ui.profile

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import edu.itla.ocupa2.data.remote.dto.Experience
import edu.itla.ocupa2.ui.common.ImagePickerField

@Composable
fun MyProfileScreen(
    viewModel: MyProfileViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val addState by viewModel.addState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(addState) {
        if (addState is AddExperienceState.Success) {
            showAddDialog = false
            viewModel.resetAddState()
        }
    }

    when (val state = uiState) {
        is MyProfileUiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is MyProfileUiState.Error -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.loadAll() }) { Text("Reintentar") }
                }
            }
        }
        is MyProfileUiState.Success -> {
            Box(modifier = modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "${state.user.firstName ?: ""} ${state.user.lastName ?: ""}".trim(),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(state.user.email ?: "", style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                state.user.cedula?.let { Text("Cédula: $it") }
                                state.user.gender?.let { Text("Género: $it") }
                                state.user.birthDate?.let { Text("Nacimiento: $it") }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mis experiencias", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { showAddDialog = true }) { Text("+ Agregar") }
                        }
                    }

                    if (state.experiences.isEmpty()) {
                        item { Text("Todavía no has agregado experiencias") }
                    } else {
                        items(state.experiences) { experience ->
                            ExperienceCard(
                                experience = experience,
                                onDelete = { experience.id?.let { viewModel.deleteExperience(it) } }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }

            if (showAddDialog) {
                AddExperienceDialog(
                    isLoading = addState is AddExperienceState.Loading,
                    errorMessage = (addState as? AddExperienceState.Error)?.message,
                    onDismiss = {
                        showAddDialog = false
                        viewModel.resetAddState()
                    },
                    onSubmit = { title, description, certificateUri ->
                        viewModel.addExperience(
                            context = context,
                            title = title,
                            description = description,
                            jobTypeKey = null,
                            certificateUri = certificateUri
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun ExperienceCard(experience: Experience, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(experience.title ?: "Experiencia", style = MaterialTheme.typography.titleSmall)
                experience.description?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
            }
        }
    }
}

@Composable
private fun AddExperienceDialog(
    isLoading: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (title: String, description: String, certificateUri: Uri?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var certificateUri by remember { mutableStateOf<Uri?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar experiencia") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                ImagePickerField(
                    label = "Certificado (opcional)",
                    imageUri = certificateUri,
                    onImageSelected = { certificateUri = it }
                )
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMessage, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, description, certificateUri) },
                enabled = !isLoading && title.isNotBlank() && description.isNotBlank()
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(18.dp))
                else Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}