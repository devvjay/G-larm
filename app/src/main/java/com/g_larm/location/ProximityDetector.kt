package com.g_larm.location

object ProximityDetector {

    private const val MAX_ACCEPTABLE_ACCURACY_METERS = 250.0f

    /**
     * Checks if current distance is within alert radius and location accuracy is reliable.
     */
    fun isProximityTriggered(
        distanceMeters: Float,
        alertRadiusKm: Double,
        accuracyMeters: Float
    ): Boolean {
        if (distanceMeters < 0 || alertRadiusKm <= 0) return false
        val alertRadiusMeters = (alertRadiusKm * 1000.0).toFloat()

        // Reject readings with poor accuracy
        if (accuracyMeters > MAX_ACCEPTABLE_ACCURACY_METERS) {
            return false
        }

        return distanceMeters <= alertRadiusMeters
    }
}
