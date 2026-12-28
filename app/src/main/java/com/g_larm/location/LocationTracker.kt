package com.g_larm.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocationTracker(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val locationManager: LocationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _trackingState = MutableStateFlow<TrackingState>(TrackingState.Idle)
    val trackingState: StateFlow<TrackingState> = _trackingState.asStateFlow()

    private var currentDestinationName: String? = null
    private var currentDestinationLat: Double? = null
    private var currentDestinationLng: Double? = null
    private var currentAlertRadiusKm: Double = 1.0

    private var activeStrategy: LocationStrategy? = null
    private var locationCallback: LocationCallback? = null
    private var isProximityAlreadyTriggered = false

    fun hasLocationPermission(): Boolean {
        val finePerm = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePerm = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return finePerm || coarsePerm
    }

    fun isLocationServiceEnabled(): Boolean {
        val gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        return gpsEnabled || networkEnabled
    }

    @SuppressLint("MissingPermission")
    fun startTracking(
        destinationName: String,
        destLat: Double?,
        destLng: Double?,
        alertRadiusKm: Double
    ) {
        if (!hasLocationPermission()) {
            _trackingState.value = TrackingState.PermissionRequired
            return
        }

        if (!isLocationServiceEnabled()) {
            _trackingState.value = TrackingState.LocationServicesDisabled
            return
        }

        this.currentDestinationName = destinationName
        this.currentAlertRadiusKm = alertRadiusKm
        this.isProximityAlreadyTriggered = false

        _trackingState.value = TrackingState.WaitingForLocation

        // Get last known location first. If destination lat/lng is null, default destination to current location + small offset for testing
        fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
            if (lastLoc != null) {
                if (destLat == null || destLng == null) {
                    // Default destination to current location plus ~1km north for testing convenience
                    this.currentDestinationLat = lastLoc.latitude + 0.01
                    this.currentDestinationLng = lastLoc.longitude
                } else {
                    this.currentDestinationLat = destLat
                    this.currentDestinationLng = destLng
                }
                processNewLocation(lastLoc)
            } else {
                if (destLat != null && destLng != null) {
                    this.currentDestinationLat = destLat
                    this.currentDestinationLng = destLng
                } else {
                    // Fallback default coordinates (e.g. city center) if GPS fix takes time
                    this.currentDestinationLat = 37.7749
                    this.currentDestinationLng = -122.4194
                }
            }
        }.addOnFailureListener {
            if (destLat != null && destLng != null) {
                this.currentDestinationLat = destLat
                this.currentDestinationLng = destLng
            } else {
                this.currentDestinationLat = 37.7749
                this.currentDestinationLng = -122.4194
            }
        }

        // Start location updates with initial conservative strategy
        val initialStrategy = LocationPolicy.STRATEGY_MEDIUM
        applyLocationStrategy(initialStrategy)
    }

    @SuppressLint("MissingPermission")
    private fun applyLocationStrategy(strategy: LocationStrategy) {
        if (activeStrategy == strategy && locationCallback != null) {
            return
        }

        stopLocationUpdatesInternal()
        activeStrategy = strategy

        val priority = if (strategy.isHighAccuracy) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        // Set minUpdateDistanceMeters to 0f so updates fire immediately on physical devices even when stationary
        val locationRequest = LocationRequest.Builder(priority, strategy.intervalMillis)
            .setMinUpdateDistanceMeters(0f)
            .setMinUpdateIntervalMillis(strategy.intervalMillis / 2)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                if (LocationValidator.isValidLocation(location)) {
                    processNewLocation(location)
                }
            }
        }

        locationCallback = callback

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                callback,
                Looper.getMainLooper()
            )
        } catch (e: Exception) {
            _trackingState.value = TrackingState.Error(e.message ?: "Failed to request location updates.")
        }
    }

    private fun processNewLocation(location: Location) {
        val destLat = currentDestinationLat ?: return
        val destLng = currentDestinationLng ?: return
        val destName = currentDestinationName ?: "Destination"

        val distanceMeters = DistanceCalculator.calculateDistanceMeters(
            location.latitude,
            location.longitude,
            destLat,
            destLng
        )

        val accuracyMeters = if (location.hasAccuracy()) location.accuracy else 50.0f
        val isProximity = ProximityDetector.isProximityTriggered(
            distanceMeters,
            currentAlertRadiusKm,
            accuracyMeters
        )

        val newStrategy = LocationPolicy.determineStrategy(distanceMeters)
        if (newStrategy != activeStrategy) {
            applyLocationStrategy(newStrategy)
        }

        if (isProximity && !isProximityAlreadyTriggered) {
            isProximityAlreadyTriggered = true
            _trackingState.value = TrackingState.ProximityTriggered(
                destinationName = destName,
                distanceMeters = distanceMeters
            )
        } else if (!isProximityAlreadyTriggered) {
            _trackingState.value = TrackingState.ActiveTracking(
                currentLat = location.latitude,
                currentLng = location.longitude,
                distanceMeters = distanceMeters,
                accuracyMeters = accuracyMeters,
                strategyDesc = newStrategy.description,
                isProximityReached = false
            )
        }
    }

    fun stopTracking() {
        stopLocationUpdatesInternal()
        currentDestinationName = null
        currentDestinationLat = null
        currentDestinationLng = null
        isProximityAlreadyTriggered = false
        _trackingState.value = TrackingState.Idle
    }

    private fun stopLocationUpdatesInternal() {
        locationCallback?.let { callback ->
            fusedLocationClient.removeLocationUpdates(callback)
        }
        locationCallback = null
        activeStrategy = null
    }
}
