package com.g_larm.ui.screens.tracking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Speed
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
import com.g_larm.ui.components.GeoLarmCard
import com.g_larm.ui.components.StatusBadge
import com.g_larm.ui.components.TrackingCompassCanvas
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
    val scrollState = rememberScrollState()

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

    val strategyDesc = when (trackingState) {
        is TrackingState.ActiveTracking -> trackingState.strategyDesc
        is TrackingState.WaitingForLocation -> "Searching for satellites..."
        is TrackingState.LocationServicesDisabled -> "Enable location services in system settings"
        is TrackingState.PermissionRequired -> "Grant location permission to monitor"
        else -> "Standard Monitoring"
    }

    val accuracyMeters = when (trackingState) {
        is TrackingState.ActiveTracking -> trackingState.accuracyMeters
        else -> 0.0f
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Live Tracking",
                style = MaterialTheme.typography.headlineMedium,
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

        // Proximity Alert Banner if arrived
        if (trackingState is TrackingState.ProximityTriggered) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "DESTINATION PROXIMITY REACHED!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "You have entered the alert radius for ${trackingState.destinationName}.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Remaining Distance Hero Card with Radar Compass Backdrop
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ESTIMATED REMAINING DISTANCE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                TrackingCompassCanvas()

                Text(
                    text = displayDistance,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = destinationName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Alert Radius: $displayRadius",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        // Adaptive GPS Frequency Gauge
        GeoLarmCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Column {
                    Text(
                        text = "Adaptive Location Strategy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = strategyDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Signal Accuracy Card
        if (accuracyMeters > 0f) {
            GeoLarmCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Column {
                        Text(
                            text = "GPS Signal Accuracy",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = String.format(Locale.getDefault(), "Accurate to ±%.0f meters", accuracyMeters),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Background Monitoring Info Card
        GeoLarmCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Location Monitoring Active",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "GeoLarm tracks location updates in real-time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Stop Tracking CTA
        DangerButton(
            text = "Stop Location Tracking",
            onClick = { showStopConfirmationDialog = true },
            enabled = isTrackingActive,
            icon = { Icon(Icons.Default.Stop, contentDescription = null) }
        )
    }
}
