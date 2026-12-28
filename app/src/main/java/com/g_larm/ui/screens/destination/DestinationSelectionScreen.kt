package com.g_larm.ui.screens.destination

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.g_larm.data.preferences.DistanceUnit
import com.g_larm.ui.components.GeoLarmMapView
import com.g_larm.ui.components.PrimaryButton
import com.g_larm.ui.components.SecondaryButton
import com.google.android.gms.location.LocationServices
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DestinationSelectionScreen(
    onDestinationConfirmed: (name: String, lat: Double?, lng: Double?, radiusKm: Double) -> Unit,
    onCancel: () -> Unit,
    initialName: String? = null,
    initialRadiusKm: Double = 1.0,
    distanceUnit: DistanceUnit = DistanceUnit.KILOMETERS
) {
    var destinationName by remember { mutableStateOf(initialName ?: "") }
    var selectedRadiusKm by remember { mutableDoubleStateOf(initialRadiusKm) }
    var latitudeInput by remember { mutableStateOf("") }
    var longitudeInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val presetRadii = listOf(0.5, 1.0, 2.0, 5.0, 10.0)
    val scrollState = rememberScrollState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val parsedLat = latitudeInput.toDoubleOrNull()
    val parsedLng = longitudeInput.toDoubleOrNull()

    val isInputValid = destinationName.isNotBlank() || (parsedLat != null && parsedLng != null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Choose Destination",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // Destination Name Input Field
        OutlinedTextField(
            value = destinationName,
            onValueChange = {
                destinationName = it
                errorMessage = null
            },
            label = { Text("Destination Name / Stop") },
            placeholder = { Text("e.g. Central Station, Airport Terminal") },
            leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
            trailingIcon = if (destinationName.isNotEmpty()) {
                {
                    IconButton(onClick = { destinationName = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )

        // Real Interactive Map Picker Card
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Interactive Map (Tap to drop destination pin)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                GeoLarmMapView(
                    currentLat = null,
                    currentLng = null,
                    destLat = parsedLat,
                    destLng = parsedLng,
                    isPickingDestination = true,
                    onMapTapped = { lat, lng ->
                        latitudeInput = String.format(Locale.getDefault(), "%.6f", lat)
                        longitudeInput = String.format(Locale.getDefault(), "%.6f", lng)
                        if (destinationName.isBlank()) {
                            destinationName = "Map Destination"
                        }
                    }
                )
            }
        }

        // Use Current Location Button
        @SuppressLint("MissingPermission")
        fun fetchCurrentLocationAsDestination() {
            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    latitudeInput = String.format(Locale.getDefault(), "%.6f", loc.latitude)
                    longitudeInput = String.format(Locale.getDefault(), "%.6f", loc.longitude)
                    if (destinationName.isBlank()) {
                        destinationName = "Current Location"
                    }
                }
            }
        }

        SecondaryButton(
            text = "Use Current GPS Location",
            onClick = { fetchCurrentLocationAsDestination() },
            icon = { Icon(Icons.Default.MyLocation, contentDescription = null) }
        )

        // Manual GPS Coordinates
        Text(
            text = "GPS Coordinates",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = latitudeInput,
                onValueChange = {
                    latitudeInput = it
                    errorMessage = null
                },
                label = { Text("Latitude") },
                placeholder = { Text("37.7749") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = longitudeInput,
                onValueChange = {
                    longitudeInput = it
                    errorMessage = null
                },
                label = { Text("Longitude") },
                placeholder = { Text("-122.4194") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { keyboardController?.hide() }
                ),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        // Alert Radius Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Alert Radius (Trigger Distance)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetRadii.forEach { radius ->
                    val isSelected = selectedRadiusKm == radius
                    val labelText = if (distanceUnit == DistanceUnit.MILES) {
                        String.format(Locale.getDefault(), "%.1f mi", radius * 0.621371)
                    } else {
                        String.format(Locale.getDefault(), "%.1f km", radius)
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedRadiusKm = radius },
                        label = { Text(labelText) },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Default.Check, contentDescription = null) }
                        } else null
                    )
                }
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Actions
        PrimaryButton(
            text = "Confirm Destination",
            onClick = {
                val name = destinationName.ifBlank { "Destination Point" }
                val lat = latitudeInput.toDoubleOrNull()
                val lng = longitudeInput.toDoubleOrNull()

                if (isInputValid) {
                    keyboardController?.hide()
                    onDestinationConfirmed(name, lat, lng, selectedRadiusKm)
                } else {
                    errorMessage = "Please enter a destination name or select location on map."
                }
            },
            enabled = isInputValid
        )

        SecondaryButton(
            text = "Cancel",
            onClick = onCancel
        )
    }
}
