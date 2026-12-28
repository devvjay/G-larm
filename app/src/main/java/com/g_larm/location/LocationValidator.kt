package com.g_larm.location

import android.location.Location

object LocationValidator {

    private const val DEFAULT_MAX_AGE_MILLIS = 120_000L // 2 minutes
    private const val DEFAULT_MAX_ACCURACY_METERS = 300.0f

    /**
     * Checks whether a location reading is sufficiently fresh and accurate.
     */
    fun isValidLocation(
        location: Location?,
        currentTimeMillis: Long = System.currentTimeMillis(),
        maxAgeMillis: Long = DEFAULT_MAX_AGE_MILLIS,
        maxAccuracyMeters: Float = DEFAULT_MAX_ACCURACY_METERS
    ): Boolean {
        if (location == null) return false

        val age = currentTimeMillis - location.time
        if (age < 0 || age > maxAgeMillis) return false

        if (location.hasAccuracy() && location.accuracy > maxAccuracyMeters) {
            return false
        }

        return true
    }
}
