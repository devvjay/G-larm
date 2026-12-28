package com.g_larm.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DISTANCE_UNIT = stringPreferencesKey("distance_unit")
        val DEFAULT_ALERT_RADIUS = doublePreferencesKey("default_alert_radius")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val DESTINATION_NAME = stringPreferencesKey("destination_name")
        val DESTINATION_LAT = doublePreferencesKey("destination_lat")
        val DESTINATION_LNG = doublePreferencesKey("destination_lng")
        val DESTINATION_RADIUS = doublePreferencesKey("destination_radius")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .map { preferences ->
            val themeModeName = preferences[PreferencesKeys.THEME_MODE] ?: AppThemeMode.SYSTEM.name
            val themeMode = try {
                AppThemeMode.valueOf(themeModeName)
            } catch (e: Exception) {
                AppThemeMode.SYSTEM
            }

            val distanceUnitName = preferences[PreferencesKeys.DISTANCE_UNIT] ?: DistanceUnit.KILOMETERS.name
            val distanceUnit = try {
                DistanceUnit.valueOf(distanceUnitName)
            } catch (e: Exception) {
                DistanceUnit.KILOMETERS
            }

            val defaultRadius = preferences[PreferencesKeys.DEFAULT_ALERT_RADIUS] ?: 1.0
            val soundEnabled = preferences[PreferencesKeys.SOUND_ENABLED] ?: true
            val vibrationEnabled = preferences[PreferencesKeys.VIBRATION_ENABLED] ?: true

            val destName = preferences[PreferencesKeys.DESTINATION_NAME]
            val destLat = preferences[PreferencesKeys.DESTINATION_LAT]
            val destLng = preferences[PreferencesKeys.DESTINATION_LNG]
            val destRadius = preferences[PreferencesKeys.DESTINATION_RADIUS]

            UserPreferences(
                themeMode = themeMode,
                distanceUnit = distanceUnit,
                defaultAlertRadiusKm = defaultRadius,
                isSoundEnabled = soundEnabled,
                isVibrationEnabled = vibrationEnabled,
                savedDestinationName = destName,
                savedDestinationLat = destLat,
                savedDestinationLng = destLng,
                savedDestinationRadiusKm = destRadius
            )
        }

    suspend fun updateThemeMode(themeMode: AppThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateDistanceUnit(distanceUnit: DistanceUnit) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DISTANCE_UNIT] = distanceUnit.name
        }
    }

    suspend fun updateDefaultAlertRadius(radiusKm: Double) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DEFAULT_ALERT_RADIUS] = radiusKm
        }
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun updateVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun saveDestination(name: String, lat: Double?, lng: Double?, radiusKm: Double) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DESTINATION_NAME] = name
            if (lat != null) preferences[PreferencesKeys.DESTINATION_LAT] = lat else preferences.remove(PreferencesKeys.DESTINATION_LAT)
            if (lng != null) preferences[PreferencesKeys.DESTINATION_LNG] = lng else preferences.remove(PreferencesKeys.DESTINATION_LNG)
            preferences[PreferencesKeys.DESTINATION_RADIUS] = radiusKm
        }
    }

    suspend fun clearDestination() {
        context.dataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.DESTINATION_NAME)
            preferences.remove(PreferencesKeys.DESTINATION_LAT)
            preferences.remove(PreferencesKeys.DESTINATION_LNG)
            preferences.remove(PreferencesKeys.DESTINATION_RADIUS)
        }
    }
}
