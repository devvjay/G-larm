package com.g_larm.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.g_larm.data.preferences.AppThemeMode
import com.g_larm.data.preferences.DistanceUnit
import com.g_larm.data.preferences.UserPreferences
import com.g_larm.location.TrackingState
import com.g_larm.ui.components.GeoLarmAlertDialog
import com.g_larm.ui.components.GeoLarmBottomBar
import com.g_larm.ui.components.GeoLarmNavRail
import com.g_larm.ui.components.GeoLarmTopBar
import com.g_larm.ui.navigation.Screen
import com.g_larm.ui.screens.destination.DestinationSelectionScreen
import com.g_larm.ui.screens.home.HomeScreen
import com.g_larm.ui.screens.settings.SettingsScreen
import com.g_larm.ui.screens.tracking.TrackingScreen

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

    val userPreferences by viewModel.userPreferences.collectAsState()
    val trackingState by viewModel.trackingState.collectAsState()
    val isTrackingActive by viewModel.isTrackingActive.collectAsState()

    val destinationName = userPreferences.savedDestinationName
    val alertRadiusKm = userPreferences.savedDestinationRadiusKm ?: userPreferences.defaultAlertRadiusKm

    val context = LocalContext.current
    var showPermissionRationaleDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationGranted) {
            viewModel.startTracking()
            currentScreen = Screen.Tracking
        } else {
            showPermissionRationaleDialog = true
        }
    }

    if (showPermissionRationaleDialog) {
        GeoLarmAlertDialog(
            onDismissRequest = { showPermissionRationaleDialog = false },
            onConfirm = {
                showPermissionRationaleDialog = false
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            },
            title = "Permissions Required",
            text = "GeoLarm needs location and notification permissions to monitor your distance to the destination in the background. Please grant permissions in app settings.",
            confirmText = "Open Settings",
            dismissText = "Cancel"
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        val content = @Composable { paddingModifier: Modifier ->
            ScreenContent(
                currentScreen = currentScreen,
                userPreferences = userPreferences,
                destinationName = destinationName,
                alertRadiusKm = alertRadiusKm,
                trackingState = trackingState,
                isTrackingActive = isTrackingActive,
                onNavigate = { currentScreen = it },
                onDestinationConfirmed = { name, lat, lng, radius ->
                    viewModel.saveDestination(name, lat, lng, radius)
                    currentScreen = Screen.Home
                },
                onStartTracking = {
                    if (viewModel.hasLocationPermission()) {
                        viewModel.startTracking()
                        currentScreen = Screen.Tracking
                    } else {
                        val perms = mutableListOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            perms.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        permissionLauncher.launch(perms.toTypedArray())
                    }
                },
                onStopTracking = { viewModel.stopTracking() },
                onUpdateThemeMode = { viewModel.updateThemeMode(it) },
                onUpdateDistanceUnit = { viewModel.updateDistanceUnit(it) },
                onUpdateSoundEnabled = { viewModel.updateSoundEnabled(it) },
                onUpdateVibrationEnabled = { viewModel.updateVibrationEnabled(it) },
                onUpdateDefaultAlertRadius = { viewModel.updateDefaultAlertRadius(it) },
                modifier = paddingModifier
            )
        }

        if (isWideScreen) {
            Row(modifier = Modifier.fillMaxSize()) {
                GeoLarmNavRail(
                    currentScreen = currentScreen,
                    onNavigate = { currentScreen = it }
                )

                Scaffold(
                    topBar = { GeoLarmTopBar(title = currentScreen.title) },
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    content(Modifier.padding(innerPadding))
                }
            }
        } else {
            Scaffold(
                topBar = { GeoLarmTopBar(title = currentScreen.title) },
                bottomBar = {
                    GeoLarmBottomBar(
                        currentScreen = currentScreen,
                        onNavigate = { currentScreen = it }
                    )
                },
                modifier = Modifier.fillMaxSize()
            ) { innerPadding ->
                content(Modifier.padding(innerPadding))
            }
        }
    }
}

@Composable
private fun ScreenContent(
    currentScreen: Screen,
    userPreferences: UserPreferences,
    destinationName: String?,
    alertRadiusKm: Double,
    trackingState: TrackingState,
    isTrackingActive: Boolean,
    onNavigate: (Screen) -> Unit,
    onDestinationConfirmed: (String, Double?, Double?, Double) -> Unit,
    onStartTracking: () -> Unit,
    onStopTracking: () -> Unit,
    onUpdateThemeMode: (AppThemeMode) -> Unit,
    onUpdateDistanceUnit: (DistanceUnit) -> Unit,
    onUpdateSoundEnabled: (Boolean) -> Unit,
    onUpdateVibrationEnabled: (Boolean) -> Unit,
    onUpdateDefaultAlertRadius: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (currentScreen) {
            is Screen.Home -> HomeScreen(
                onNavigateToDestination = { onNavigate(Screen.Destination) },
                onNavigateToTracking = { onNavigate(Screen.Tracking) },
                onStartTracking = onStartTracking,
                onStopTracking = onStopTracking,
                isTrackingActive = isTrackingActive,
                selectedDestinationName = destinationName,
                alertRadiusKm = alertRadiusKm,
                distanceUnit = userPreferences.distanceUnit
            )

            is Screen.Destination -> DestinationSelectionScreen(
                onDestinationConfirmed = onDestinationConfirmed,
                onCancel = { onNavigate(Screen.Home) },
                initialName = destinationName,
                initialRadiusKm = alertRadiusKm,
                distanceUnit = userPreferences.distanceUnit
            )

            is Screen.Tracking -> TrackingScreen(
                destinationName = destinationName ?: "Not Selected",
                alertRadiusKm = alertRadiusKm,
                distanceUnit = userPreferences.distanceUnit,
                trackingState = trackingState,
                isTrackingActive = isTrackingActive,
                onStopTracking = onStopTracking
            )

            is Screen.Settings -> SettingsScreen(
                userPreferences = userPreferences,
                onUpdateThemeMode = onUpdateThemeMode,
                onUpdateDistanceUnit = onUpdateDistanceUnit,
                onUpdateSoundEnabled = onUpdateSoundEnabled,
                onUpdateVibrationEnabled = onUpdateVibrationEnabled,
                onUpdateDefaultAlertRadius = onUpdateDefaultAlertRadius
            )
        }
    }
}
