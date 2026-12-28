package com.g_larm

import com.g_larm.location.ProximityDetector
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProximityDetectorTest {

    @Test
    fun isProximityTriggered_whenWithinRadiusAndGoodAccuracy_returnsTrue() {
        // Distance 800m, Alert Radius 1.0 km (1000m), Accuracy 15m
        val isTriggered = ProximityDetector.isProximityTriggered(
            distanceMeters = 800.0f,
            alertRadiusKm = 1.0,
            accuracyMeters = 15.0f
        )
        assertTrue(isTriggered)
    }

    @Test
    fun isProximityTriggered_whenOutsideRadius_returnsFalse() {
        // Distance 1200m, Alert Radius 1.0 km (1000m), Accuracy 10m
        val isTriggered = ProximityDetector.isProximityTriggered(
            distanceMeters = 1200.0f,
            alertRadiusKm = 1.0,
            accuracyMeters = 10.0f
        )
        assertFalse(isTriggered)
    }

    @Test
    fun isProximityTriggered_whenAccuracyIsPoor_returnsFalse() {
        // Distance 500m (inside 1km radius), but Accuracy is 350m (poor GPS signal)
        val isTriggered = ProximityDetector.isProximityTriggered(
            distanceMeters = 500.0f,
            alertRadiusKm = 1.0,
            accuracyMeters = 350.0f
        )
        assertFalse(isTriggered)
    }
}
