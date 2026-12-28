package com.g_larm.ui.screens.tracking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.g_larm.data.preferences.DistanceUnit
import com.g_larm.location.DistanceCalculator
import com.g_larm.location.TrackingState
import com.g_larm.ui.components.DangerButton
import com.g_larm.ui.components.GeoLarmAlertDialog
import com.g_larm.ui.components.GeoLarmMapView
import com.g_larm.ui.components.StatusBadge
import java.util.Locale

@Composable
fun TrackingScreen(
    destinationName: String,
    alertRadiusKm: Double = 1.0,
    distanceUnit: DistanceUnit = DistanceUnit.KILOMETERS,
    trackingState: TrackingState = TrackingState.Idle,
    isTrackingActive: Boolean = true,
    onStopTracking: () -> Unit = {}
) {
    var showStopConfirmationDialog by remember { mutableStateOf(false) }

    val currentLat = when (trackingState) {
        is TrackingState.ActiveTracking -> trackingState.currentLat
        else -> null
    }

    val currentLng = when (trackingState) {
        is TrackingState.ActiveTracking -> trackingState.currentLng
        else -> null
    }

    val displayDistance = when (trackingState) {
        is TrackingState.ActiveTracking -> DistanceCalculator.formatDistance(trackingState.distanceMeters, distanceUnit)
        is TrackingState.ProximityTriggered -> "Destination Reached! (0 m)"
        is TrackingState.WaitingForLocation -> "Acquiring GPS..."
        is TrackingState.LocationServicesDisabled -> "GPS Disabled"
        is TrackingState.PermissionRequired -> "Permission Needed"
        is TrackingState.Idle -> "Not Tracking"
        is TrackingState.Error -> "Error"
    }

    val displayRadius = if (distanceUnit == DistanceUnit.MILES) {
        String.format(Locale.getDefault(), "%.1f mi", alertRadiusKm * 0.621371)
    } else {
        String.format(Locale.getDefault(), "%.1f km", alertRadiusKm)
    }

    if (showStopConfirmationDialog) {
        GeoLarmAlertDialog(
            onDismissRequest = { showStopConfirmationDialog = false },
            onConfirm = {
                showStopConfirmationDialog = false
                onStopTracking()
            },
            title = "Stop Destination Tracking?",
            text = "Stopping location tracking will end active alarm monitoring for $destinationName.",
            confirmText = "Stop Tracking",
            dismissText = "Continue Tracking"
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-screen MapLibre Interactive Map
        GeoLarmMapView(
            currentLat = currentLat,
            currentLng = currentLng,
            destLat = null,
            destLng = null,
            isPickingDestination = false,
            modifier = Modifier.fillMaxSize()
        )

        // Bottom Information Panel
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = destinationName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    StatusBadge(
                        text = when (trackingState) {
                            is TrackingState.ActiveTracking -> "MONITORING"
                            is TrackingState.ProximityTriggered -> "ARRIVED"
                            is TrackingState.WaitingForLocation -> "ACQUIRING"
                            else -> "PAUSED"
                        },
                        isActive = isTrackingActive
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "REMAINING DISTANCE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = displayDistance,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "ALERT RADIUS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = displayRadius,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                DangerButton(
                    text = "Stop Tracking",
                    onClick = { showStopConfirmationDialog = true },
                    enabled = isTrackingActive,
                    icon = { Icon(Icons.Default.Stop, contentDescription = null) }
                )
            }
        }
    }
}
