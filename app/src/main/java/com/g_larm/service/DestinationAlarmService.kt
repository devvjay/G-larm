package com.g_larm.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.g_larm.MainActivity
import com.g_larm.location.DistanceCalculator
import com.g_larm.location.LocationTracker
import com.g_larm.location.TrackingState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DestinationAlarmService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    private lateinit var locationTracker: LocationTracker

    companion object {
        const val ACTION_START_TRACKING = "com.g_larm.action.START_TRACKING"
        const val ACTION_STOP_TRACKING = "com.g_larm.action.STOP_TRACKING"

        const val EXTRA_DEST_NAME = "extra_dest_name"
        const val EXTRA_DEST_LAT = "extra_dest_lat"
        const val EXTRA_DEST_LNG = "extra_dest_lng"
        const val EXTRA_RADIUS_KM = "extra_radius_km"

        private const val NOTIFICATION_CHANNEL_ID = "geolarm_tracking_channel"
        private const val NOTIFICATION_ID = 1001

        private val _serviceTrackingState = MutableStateFlow<TrackingState>(TrackingState.Idle)
        val serviceTrackingState: StateFlow<TrackingState> = _serviceTrackingState.asStateFlow()

        var isServiceRunning = false
            private set
    }

    override fun onCreate() {
        super.onCreate()
        locationTracker = LocationTracker(applicationContext)
        createNotificationChannel()

        serviceScope.launch {
            locationTracker.trackingState.collect { state ->
                _serviceTrackingState.value = state
                if (isServiceRunning) {
                    updateNotification(state)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TRACKING -> {
                val name = intent.getStringExtra(EXTRA_DEST_NAME) ?: "Destination"
                val lat = intent.getDoubleExtra(EXTRA_DEST_LAT, Double.NaN)
                val lng = intent.getDoubleExtra(EXTRA_DEST_LNG, Double.NaN)
                val radius = intent.getDoubleExtra(EXTRA_RADIUS_KM, 1.0)

                val resolvedLat = if (lat.isNaN()) null else lat
                val resolvedLng = if (lng.isNaN()) null else lng

                startForegroundServiceWithNotification(name, "Acquiring GPS location...")
                isServiceRunning = true
                locationTracker.startTracking(name, resolvedLat, resolvedLng, radius)
            }
            ACTION_STOP_TRACKING -> {
                stopTrackingSession()
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundServiceWithNotification(destinationName: String, distanceText: String) {
        val notification = buildNotification(destinationName, distanceText)
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun updateNotification(state: TrackingState) {
        val destName = when (state) {
            is TrackingState.ActiveTracking -> "Destination Monitoring"
            is TrackingState.ProximityTriggered -> "Destination Reached!"
            else -> "GeoLarm Active"
        }

        val distanceText = when (state) {
            is TrackingState.ActiveTracking -> DistanceCalculator.formatDistance(state.distanceMeters, com.g_larm.data.preferences.DistanceUnit.KILOMETERS)
            is TrackingState.ProximityTriggered -> "Arrived at ${state.destinationName}"
            is TrackingState.WaitingForLocation -> "Acquiring GPS fix..."
            is TrackingState.LocationServicesDisabled -> "GPS is disabled"
            is TrackingState.PermissionRequired -> "Permission required"
            else -> "Monitoring location..."
        }

        val notification = buildNotification(destName, distanceText)
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(title: String, distanceText: String): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, DestinationAlarmService::class.java).apply {
            action = ACTION_STOP_TRACKING
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("GeoLarm: $title")
            .setContentText(distanceText)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop Tracking", stopPendingIntent)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun stopTrackingSession() {
        locationTracker.stopTracking()
        isServiceRunning = false
        _serviceTrackingState.value = TrackingState.Idle
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Destination Tracking Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing notification for active GeoLarm destination monitoring"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        locationTracker.stopTracking()
        isServiceRunning = false
    }
}
