package com.g_larm.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.g_larm.data.preferences.DistanceUnit
import com.g_larm.ui.components.DangerButton
import com.g_larm.ui.components.GeoLarmCard
import com.g_larm.ui.components.PrimaryButton
import com.g_larm.ui.components.SecondaryButton
import com.g_larm.ui.components.StatusBadge
import java.util.Locale

@Composable
fun HomeScreen(
    onNavigateToDestination: () -> Unit,
    onNavigateToTracking: () -> Unit,
    onStartTracking: () -> Unit,
    onStopTracking: () -> Unit,
    isTrackingActive: Boolean,
    selectedDestinationName: String?,
    alertRadiusKm: Double,
    distanceUnit: DistanceUnit
) {
    val scrollState = rememberScrollState()

    val displayRadius = if (distanceUnit == DistanceUnit.MILES) {
        String.format(Locale.getDefault(), "%.1f mi", alertRadiusKm * 0.621371)
    } else {
        String.format(Locale.getDefault(), "%.1f km", alertRadiusKm)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Branding Header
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "GeoLarm",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    StatusBadge(
                        text = if (isTrackingActive) "TRACKING ACTIVE" else if (selectedDestinationName != null) "READY" else "IDLE",
                        isActive = isTrackingActive,
                        activeColor = if (isTrackingActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                    )
                }

                Text(
                    text = "Smart, battery-conscious destination alarms for bus, train, and road travel.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
        }

        // Active / Selected Destination Card or Empty State
        GeoLarmCard(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "DESTINATION",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                if (selectedDestinationName == null) {
                    // Refined Empty State
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddLocation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = "Where are you heading today?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Select a destination and alert radius to start monitoring.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PrimaryButton(
                        text = "Choose Destination",
                        onClick = onNavigateToDestination,
                        icon = { Icon(Icons.Default.AddLocation, contentDescription = null) }
                    )
                } else {
                    Text(
                        text = selectedDestinationName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Alert Radius: $displayRadius",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    SecondaryButton(
                        text = "Change Destination",
                        onClick = onNavigateToDestination,
                        icon = { Icon(Icons.Default.Edit, contentDescription = null) }
                    )
                }
            }
        }

        // Primary Tracking CTAs
        AnimatedVisibility(
            visible = selectedDestinationName != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isTrackingActive) {
                    DangerButton(
                        text = "Stop Tracking",
                        onClick = onStopTracking,
                        icon = { Icon(Icons.Default.Stop, contentDescription = null) }
                    )

                    SecondaryButton(
                        text = "View Live Tracking Screen",
                        onClick = onNavigateToTracking,
                        icon = { Icon(Icons.Default.Navigation, contentDescription = null) }
                    )
                } else {
                    PrimaryButton(
                        text = "Start Destination Alarm",
                        onClick = {
                            onStartTracking()
                            onNavigateToTracking()
                        },
                        icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) }
                    )
                }
            }
        }

        // Battery Efficiency Feature Card
        GeoLarmCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BatterySaver,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Column {
                    Text(
                        text = "Adaptive Polling Strategy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "GPS frequency scales dynamically based on remaining distance to maximize battery longevity.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Refined How It Works Guide
        GeoLarmCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "HOW GEOLARM WORKS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Set destination, start monitoring, and receive loud audio & haptic alarms when arriving at your stop.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
