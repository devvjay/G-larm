package com.g_larm.location

import com.g_larm.data.preferences.DistanceUnit
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object DistanceCalculator {

    private const val EARTH_RADIUS_METERS = 6371000.0

    /**
     * Calculates straight-line geographic distance in meters between two lat/lng coordinates
     * using the Haversine formula.
     */
    fun calculateDistanceMeters(
        startLat: Double,
        startLng: Double,
        endLat: Double,
        endLng: Double
    ): Float {
        if (!validateCoordinates(startLat, startLng) || !validateCoordinates(endLat, endLng)) {
            return Float.MAX_VALUE
        }

        val dLat = Math.toRadians(endLat - startLat)
        val dLng = Math.toRadians(endLng - startLng)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(startLat)) * cos(Math.toRadians(endLat)) *
                sin(dLng / 2) * sin(dLng / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (EARTH_RADIUS_METERS * c).toFloat()
    }

    /**
     * Validates coordinate latitude [-90, 90] and longitude [-180, 180].
     */
    fun validateCoordinates(lat: Double?, lng: Double?): Boolean {
        if (lat == null || lng == null) return false
        if (lat < -90.0 || lat > 90.0) return false
        if (lng < -180.0 || lng > 180.0) return false
        return true
    }

    /**
     * Converts meters to preferred unit (km or mi) and formats string.
     */
    fun formatDistance(distanceMeters: Float, unit: DistanceUnit): String {
        return if (unit == DistanceUnit.MILES) {
            val miles = (distanceMeters / 1000.0f) * 0.621371f
            String.format(Locale.getDefault(), "%.1f mi", miles)
        } else {
            val km = distanceMeters / 1000.0f
            if (km >= 1.0f) {
                String.format(Locale.getDefault(), "%.1f km", km)
            } else {
                String.format(Locale.getDefault(), "%.0f m", distanceMeters)
            }
        }
    }
}
