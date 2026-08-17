package edu.itla.ocupa2.ui.jobs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import edu.itla.ocupa2.data.remote.dto.JobType
import edu.itla.ocupa2.data.remote.dto.Offer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreOffersScreen(
    viewModel: ExploreOffersViewModel,
    onOfferClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val jobTypes by viewModel.jobTypes.collectAsState()
    val selectedKey by viewModel.selectedJobTypeKey.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {

        // Filtro horizontal por tipo de empleo
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedKey == null,
                    onClick = { viewModel.onFilterSelected(null) },
                    label = { Text("Todos") }
                )
            }
            items(jobTypes) { jobType ->
                FilterChip(
                    selected = selectedKey == jobType.key,
                    onClick = { viewModel.onFilterSelected(jobType.key) },
                    label = { Text(jobType.name ?: jobType.key) }
                )
            }
        }

        when (val state = uiState) {
            is OffersUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is OffersUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadOffers() }) { Text("Reintentar") }
                    }
                }
            }
            is OffersUiState.Success -> {
                if (state.items.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay ofertas disponibles con este filtro")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.items) { offer ->
                            OfferCard(offer = offer) {
                                offer.id?.let { onOfferClick(it) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferCard(offer: Offer, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(Modifier),
        onClick = onClick
    ) {
        Column {
            if (!offer.photo.isNullOrBlank()) {
                AsyncImage(
                    model = offer.photo,
                    contentDescription = offer.jobTypeName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    offer.jobTypeName ?: offer.jobTypeKey ?: "Empleo",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (!offer.description.isNullOrBlank()) {
                    Text(
                        offer.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    offer.contractType?.let {
                        AssistChip(onClick = {}, label = { Text(it) })
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    offer.payment?.let { p ->
                        if (p.amount != null) {
                            Text(
                                "${p.amount} ${p.currency ?: ""}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}