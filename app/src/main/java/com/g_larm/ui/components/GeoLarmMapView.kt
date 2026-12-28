package com.g_larm.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

@Composable
fun GeoLarmMapView(
    currentLat: Double?,
    currentLng: Double?,
    destLat: Double?,
    destLng: Double?,
    isPickingDestination: Boolean,
    onMapTapped: ((lat: Double, lng: Double) -> Unit)? = null,
    onRecenterClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    remember {
        val prefs = context.getSharedPreferences("osmdroid", android.content.Context.MODE_PRIVATE)
        Configuration.getInstance().load(context, prefs)
        // CRITICAL: osmdroid requires setting user agent to avoid being blocked by OSM tile servers
        Configuration.getInstance().userAgentValue = context.packageName
        true
    }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(15.0)
        }
    }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { _ ->
                mapView.apply {
                    val initLat = currentLat ?: destLat ?: 37.7749
                    val initLng = currentLng ?: destLng ?: -122.4194
                    controller.setCenter(GeoPoint(initLat, initLng))

                    if (isPickingDestination && onMapTapped != null) {
                        val receiver = object : MapEventsReceiver {
                            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                                if (p != null) {
                                    onMapTapped(p.latitude, p.longitude)
                                }
                                return true
                            }
                            override fun longPressHelper(p: GeoPoint?): Boolean = false
                        }
                        overlays.add(MapEventsOverlay(receiver))
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                view.overlays.removeAll { it is Marker }

                // Add Current Location Marker
                if (currentLat != null && currentLng != null) {
                    val currentMarker = Marker(view).apply {
                        position = GeoPoint(currentLat, currentLng)
                        title = "Current Location"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    view.overlays.add(currentMarker)
                }

                // Add Destination Marker
                if (destLat != null && destLng != null) {
                    val destMarker = Marker(view).apply {
                        position = GeoPoint(destLat, destLng)
                        title = "Destination"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    view.overlays.add(destMarker)
                }

                view.invalidate()
            }
        )

        // Recenter Button
        if (onRecenterClick != null || (currentLat != null && currentLng != null)) {
            FloatingActionButton(
                onClick = {
                    if (onRecenterClick != null) {
                        onRecenterClick()
                    } else if (currentLat != null && currentLng != null) {
                        mapView.controller.animateTo(GeoPoint(currentLat, currentLng))
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Recenter")
            }
        }
    }
}
