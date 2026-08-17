package edu.itla.ocupa2.ui.jobs

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import edu.itla.ocupa2.data.remote.dto.Offer
import androidx.compose.ui.unit.dp

@Composable
fun OffersMapScreen(
    viewModel: ExploreOffersViewModel,
    onOfferClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    // Centro por defecto: Santo Domingo, República Dominicana
    val defaultCenter = LatLng(18.4861, -69.9312)

    val offersWithLocation = remember(uiState) {
        (uiState as? OffersUiState.Success)?.items?.filter {
            it.location?.lat != null && it.location.lng != null
        } ?: emptyList()
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            offersWithLocation.firstOrNull()?.let { LatLng(it.location!!.lat!!, it.location.lng!!) }
                ?: defaultCenter,
            12f
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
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
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    offersWithLocation.forEach { offer ->
                        val lat = offer.location!!.lat!!
                        val lng = offer.location.lng!!
                        Marker(
                            state = MarkerState(position = LatLng(lat, lng)),
                            title = offer.jobTypeName ?: offer.jobTypeKey ?: "Empleo",
                            snippet = offer.address ?: "Toca para ver detalle",
                            onInfoWindowClick = {
                                offer.id?.let { onOfferClick(it) }
                            }
                        )
                    }
                }

                if (offersWithLocation.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    ) {
                        Text(
                            "No hay ofertas con ubicación disponible",
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}