package com.g_larm.ui.screens.settings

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.g_larm.data.preferences.AppThemeMode
import com.g_larm.data.preferences.DistanceUnit
import com.g_larm.data.preferences.UserPreferences
import com.g_larm.ui.components.GeoLarmAlertDialog
import com.g_larm.ui.components.GeoLarmCard
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    userPreferences: UserPreferences,
    onUpdateThemeMode: (AppThemeMode) -> Unit,
    onUpdateDistanceUnit: (DistanceUnit) -> Unit,
    onUpdateSoundEnabled: (Boolean) -> Unit,
    onUpdateVibrationEnabled: (Boolean) -> Unit,
    onUpdateDefaultAlertRadius: (Double) -> Unit
) {
    var showAboutDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }

    val presetRadii = listOf(0.5, 1.0, 2.0, 5.0, 10.0)
    val scrollState = rememberScrollState()

    if (showAboutDialog) {
        GeoLarmAlertDialog(
            onDismissRequest = { showAboutDialog = false },
            onConfirm = { showAboutDialog = false },
            title = "About GeoLarm",
            text = "GeoLarm v1.0.0\n\nGeoLarm is a lightweight, open-source Android destination alarm designed to save battery during travel by dynamically tuning GPS update intervals based on distance to arrival.",
            confirmText = "Close"
        )
    }

    if (showLicensesDialog) {
        GeoLarmAlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            onConfirm = { showLicensesDialog = false },
            title = "Open Source Software",
            text = "Built using standard Android Jetpack open-source components:\n\n" +
                    "• Jetpack Compose (Apache 2.0)\n" +
                    "• Material 3 Components (Apache 2.0)\n" +
                    "• AndroidX DataStore (Apache 2.0)\n" +
                    "• Kotlin Coroutines & Flow (Apache 2.0)",
            confirmText = "OK"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // Appearance Theme Mode Section
        GeoLarmCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Appearance Theme Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = userPreferences.themeMode == AppThemeMode.SYSTEM,
                        onClick = { onUpdateThemeMode(AppThemeMode.SYSTEM) },
                        label = { Text("System Default") },
                        leadingIcon = {
                            Icon(Icons.Default.SettingsSuggest, contentDescription = null)
                        }
                    )

                    FilterChip(
                        selected = userPreferences.themeMode == AppThemeMode.LIGHT,
                        onClick = { onUpdateThemeMode(AppThemeMode.LIGHT) },
                        label = { Text("Light Mode") },
                        leadingIcon = {
                            Icon(Icons.Default.LightMode, contentDescription = null)
                        }
                    )

                    FilterChip(
                        selected = userPreferences.themeMode == AppThemeMode.DARK,
                        onClick = { onUpdateThemeMode(AppThemeMode.DARK) },
                        label = { Text("Dark Mode") },
                        leadingIcon = {
                            Icon(Icons.Default.DarkMode, contentDescription = null)
                        }
                    )
                }
            }
        }

        // Alarm Audio & Vibration
        GeoLarmCard {
            Column {
                Text(
                    text = "ALARM & ALERT SOUND",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Column {
                            Text("Alarm Audio", style = MaterialTheme.typography.titleMedium)
                            Text("Play sound when arriving at alert radius", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Switch(
                        checked = userPreferences.isSoundEnabled,
                        onCheckedChange = onUpdateSoundEnabled
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = DividerDefaults.color)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Vibration, contentDescription = null)
                        Column {
                            Text("Vibration", style = MaterialTheme.typography.titleMedium)
                            Text("Vibrate device on destination alert", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Switch(
                        checked = userPreferences.isVibrationEnabled,
                        onCheckedChange = onUpdateVibrationEnabled
                    )
                }
            }
        }

        // Distance Preferences
        GeoLarmCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "UNITS & RADIUS DEFAULTS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null)
                        Column {
                            Text("Distance Units", style = MaterialTheme.typography.titleMedium)
                            Text(userPreferences.distanceUnit.label, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Switch(
                        checked = userPreferences.distanceUnit == DistanceUnit.MILES,
                        onCheckedChange = { isMiles ->
                            onUpdateDistanceUnit(if (isMiles) DistanceUnit.MILES else DistanceUnit.KILOMETERS)
                        }
                    )
                }

                HorizontalDivider(color = DividerDefaults.color)

                Text(
                    text = "Default Alert Radius",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetRadii.forEach { radius ->
                        val isSelected = userPreferences.defaultAlertRadiusKm == radius
                        val labelText = if (userPreferences.distanceUnit == DistanceUnit.MILES) {
                            String.format(Locale.getDefault(), "%.1f mi", radius * 0.621371)
                        } else {
                            String.format(Locale.getDefault(), "%.1f km", radius)
                        }

                        FilterChip(
                            selected = isSelected,
                            onClick = { onUpdateDefaultAlertRadius(radius) },
                            label = { Text(labelText) },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Default.Check, contentDescription = null) }
                            } else null
                        )
                    }
                }
            }
        }

        // Battery Info Card
        GeoLarmCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BatteryChargingFull,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Battery Optimization Policy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Adaptive location updates automatically scale GPS request intervals from low frequency (>10km) to high frequency (<1km), preserving battery life.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // About & Open Source Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { showAboutDialog = true }) {
                Icon(Icons.Default.Info, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text("About GeoLarm")
            }

            TextButton(onClick = { showLicensesDialog = true }) {
                Text("Open Source Licenses")
            }
        }
    }
}
