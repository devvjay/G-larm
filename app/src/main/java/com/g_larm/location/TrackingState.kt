package com.g_larm.location

sealed class TrackingState {
    object Idle : TrackingState()
    object PermissionRequired : TrackingState()
    object LocationServicesDisabled : TrackingState()
    object WaitingForLocation : TrackingState()

    data class ActiveTracking(
        val currentLat: Double,
        val currentLng: Double,
        val distanceMeters: Float,
        val accuracyMeters: Float,
        val strategyDesc: String,
        val isProximityReached: Boolean
    ) : TrackingState()

    data class ProximityTriggered(
        val destinationName: String,
        val distanceMeters: Float
    ) : TrackingState()

    data class Error(val message: String) : TrackingState()
}
