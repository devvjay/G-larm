package com.g_larm.data.preferences

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class DistanceUnit(val symbol: String, val label: String) {
    KILOMETERS("km", "Kilometers"),
    MILES("mi", "Miles")
}

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val distanceUnit: DistanceUnit = DistanceUnit.KILOMETERS,
    val defaultAlertRadiusKm: Double = 1.0,
    val isSoundEnabled: Boolean = true,
    val isVibrationEnabled: Boolean = true,
    val savedDestinationName: String? = null,
    val savedDestinationLat: Double? = null,
    val savedDestinationLng: Double? = null,
    val savedDestinationRadiusKm: Double? = null
)
