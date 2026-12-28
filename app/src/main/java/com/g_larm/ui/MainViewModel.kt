package com.g_larm.ui

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.g_larm.data.preferences.AppThemeMode
import com.g_larm.data.preferences.DistanceUnit
import com.g_larm.data.preferences.UserPreferences
import com.g_larm.data.preferences.UserPreferencesRepository
import com.g_larm.location.LocationTracker
import com.g_larm.location.TrackingState
import com.g_larm.service.DestinationAlarmService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferencesRepository = UserPreferencesRepository(application)
    private val locationTracker = LocationTracker(application)

    val userPreferences: StateFlow<UserPreferences> = userPreferencesRepository.userPreferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val trackingState: StateFlow<TrackingState> = DestinationAlarmService.serviceTrackingState

    val isTrackingActive: StateFlow<Boolean> = trackingState
        .map { state ->
            state is TrackingState.ActiveTracking ||
                    state is TrackingState.WaitingForLocation ||
                    state is TrackingState.ProximityTriggered
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DestinationAlarmService.isServiceRunning
        )

    fun saveDestination(name: String, lat: Double?, lng: Double?, radiusKm: Double) {
        viewModelScope.launch {
            userPreferencesRepository.saveDestination(name, lat, lng, radiusKm)
        }
    }

    fun clearDestination() {
        viewModelScope.launch {
            userPreferencesRepository.clearDestination()
            stopTracking()
        }
    }

    fun startTracking() {
        val prefs = userPreferences.value
        val name = prefs.savedDestinationName ?: "My Destination"
        val lat = prefs.savedDestinationLat
        val lng = prefs.savedDestinationLng
        val radius = prefs.savedDestinationRadiusKm ?: prefs.defaultAlertRadiusKm

        val context = getApplication<Application>()
        val intent = Intent(context, DestinationAlarmService::class.java).apply {
            action = DestinationAlarmService.ACTION_START_TRACKING
            putExtra(DestinationAlarmService.EXTRA_DEST_NAME, name)
            if (lat != null) putExtra(DestinationAlarmService.EXTRA_DEST_LAT, lat)
            if (lng != null) putExtra(DestinationAlarmService.EXTRA_DEST_LNG, lng)
            putExtra(DestinationAlarmService.EXTRA_RADIUS_KM, radius)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun stopTracking() {
        val context = getApplication<Application>()
        val intent = Intent(context, DestinationAlarmService::class.java).apply {
            action = DestinationAlarmService.ACTION_STOP_TRACKING
        }
        context.startService(intent)
    }

    fun hasLocationPermission(): Boolean {
        return locationTracker.hasLocationPermission()
    }

    fun isLocationServiceEnabled(): Boolean {
        return locationTracker.isLocationServiceEnabled()
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.updateThemeMode(mode)
        }
    }

    fun updateDistanceUnit(unit: DistanceUnit) {
        viewModelScope.launch {
            userPreferencesRepository.updateDistanceUnit(unit)
        }
    }

    fun updateSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateSoundEnabled(enabled)
        }
    }

    fun updateVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateVibrationEnabled(enabled)
        }
    }

    fun updateDefaultAlertRadius(radiusKm: Double) {
        viewModelScope.launch {
            userPreferencesRepository.updateDefaultAlertRadius(radiusKm)
        }
    }
}
