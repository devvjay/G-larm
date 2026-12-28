package com.g_larm.location

data class LocationStrategy(
    val intervalMillis: Long,
    val minUpdateDistanceMeters: Float,
    val description: String,
    val isHighAccuracy: Boolean
)

object LocationPolicy {

    val STRATEGY_FAR = LocationStrategy(
        intervalMillis = 60_000L,
        minUpdateDistanceMeters = 200.0f,
        description = "Low Frequency (>10km)",
        isHighAccuracy = false
    )

    val STRATEGY_MEDIUM = LocationStrategy(
        intervalMillis = 30_000L,
        minUpdateDistanceMeters = 100.0f,
        description = "Moderate Frequency (5-10km)",
        isHighAccuracy = false
    )

    val STRATEGY_NEAR = LocationStrategy(
        intervalMillis = 15_000L,
        minUpdateDistanceMeters = 50.0f,
        description = "Increased Frequency (1-5km)",
        isHighAccuracy = true
    )

    val STRATEGY_ARRIVING = LocationStrategy(
        intervalMillis = 5_000L,
        minUpdateDistanceMeters = 10.0f,
        description = "High Frequency (<1km)",
        isHighAccuracy = true
    )

    /**
     * Determines adaptive location strategy based on remaining distance to destination.
     */
    fun determineStrategy(distanceMeters: Float): LocationStrategy {
        val distanceKm = distanceMeters / 1000.0f
        return when {
            distanceKm > 10.0f -> STRATEGY_FAR
            distanceKm > 5.0f -> STRATEGY_MEDIUM
            distanceKm > 1.0f -> STRATEGY_NEAR
            else -> STRATEGY_ARRIVING
        }
    }
}
