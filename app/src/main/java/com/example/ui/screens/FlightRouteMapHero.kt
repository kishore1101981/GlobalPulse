package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.example.data.remote.AirportMeta
import com.example.data.remote.LiveAircraftFlight
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

private fun sampleGreatCircleLatLngs(
    lat1Deg: Double,
    lon1Deg: Double,
    lat2Deg: Double,
    lon2Deg: Double,
    steps: Int = 40
): List<LatLng> {
    val lat1 = Math.toRadians(lat1Deg)
    val lon1 = Math.toRadians(lon1Deg)
    val lat2 = Math.toRadians(lat2Deg)
    val lon2 = Math.toRadians(lon2Deg)

    val x1 = cos(lat1) * cos(lon1)
    val y1 = cos(lat1) * sin(lon1)
    val z1 = sin(lat1)
    val x2 = cos(lat2) * cos(lon2)
    val y2 = cos(lat2) * sin(lon2)
    val z2 = sin(lat2)

    val dot = (x1 * x2 + y1 * y2 + z1 * z2).coerceIn(-1.0, 1.0)
    val omega = atan2(sqrt((1.0 - dot * dot).coerceAtLeast(0.0)), dot)
    if (omega < 1e-4) {
        return listOf(LatLng(lat1Deg, lon1Deg), LatLng(lat2Deg, lon2Deg))
    }
    val sinOmega = sin(omega)
    return (0..steps).map { i ->
        val f = i.toDouble() / steps
        val a = sin((1.0 - f) * omega) / sinOmega
        val b = sin(f * omega) / sinOmega
        val x = a * x1 + b * x2
        val y = a * y1 + b * y2
        val z = a * z1 + b * z2
        LatLng(
            Math.toDegrees(atan2(z, sqrt(x * x + y * y))),
            Math.toDegrees(atan2(y, x))
        )
    }
}

@Composable
fun FlightRouteMapViewport(
    airport: AirportMeta,
    featured: LiveAircraftFlight?,
    totalLiveCount: Int,
    isRefreshing: Boolean,
    hasCustomWallpaper: Boolean,
    modifier: Modifier = Modifier
) {
    var mapType by remember { mutableStateOf(MapType.HYBRID) }
    val route = featured?.route
    val hasRouteCoords = route?.hasCoordinates == true
    val progress = remember(featured) { featured?.routeProgress() }

    val originLat = if (hasRouteCoords) route!!.originLat!! else airport.lat
    val originLon = if (hasRouteCoords) route!!.originLon!! else airport.lon
    val originLabel = if (hasRouteCoords) route!!.originIata else airport.iata

    val destLat = if (hasRouteCoords) route!!.destinationLat!! else (featured?.latitude ?: airport.lat + 2.0)
    val destLon = if (hasRouteCoords) route!!.destinationLon!! else (featured?.longitude ?: airport.lon + 2.5)
    val destLabel = if (hasRouteCoords) route!!.destinationIata else (featured?.iataCode ?: "RADAR")

    val planeLat = featured?.latitude ?: ((originLat + destLat) / 2.0)
    val planeLon = featured?.longitude ?: ((originLon + destLon) / 2.0)

    val centerLat = (originLat + destLat + planeLat) / 3.0
    val centerLon = (originLon + destLon + planeLon) / 3.0

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(centerLat, centerLon), 4.2f)
    }

    val gcPoints = remember(originLat, originLon, destLat, destLon) {
        sampleGreatCircleLatLngs(originLat, originLon, destLat, destLon, steps = 50)
    }

    val flownFrac = (progress?.fraction ?: 0.5f).coerceIn(0f, 1f)
    val flownCount = max(2, (gcPoints.size * flownFrac).toInt())
    val flownPoints = remember(gcPoints, flownCount) { gcPoints.take(flownCount) }

    val heading = featured?.headingDeg?.toFloat() ?: 0f

    Box(modifier = modifier) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                mapType = mapType,
                isMyLocationEnabled = false,
                isTrafficEnabled = false
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                compassEnabled = false,
                scrollGesturesEnabled = true,
                zoomGesturesEnabled = true,
                rotationGesturesEnabled = true,
                tiltGesturesEnabled = false
            )
        ) {
            // Unflown route arc (dashed / white)
            Polyline(
                points = gcPoints,
                color = Color.White.copy(alpha = 0.55f),
                width = 5f,
                geodesic = true
            )
            // Flown route arc (emerald active path)
            Polyline(
                points = flownPoints,
                color = Color(0xFF34C759),
                width = 7f,
                geodesic = true
            )

            // Departure Marker
            Marker(
                state = MarkerState(position = LatLng(originLat, originLon)),
                title = "$originLabel (Departure)",
                snippet = route?.originCity ?: airport.city
            )

            // Arrival Marker
            if (hasRouteCoords) {
                Marker(
                    state = MarkerState(position = LatLng(destLat, destLon)),
                    title = "$destLabel (Arrival)",
                    snippet = route?.destinationCity
                )
            }

            // Innovative 3D aircraft position marker with live heading rotation
            Marker(
                state = MarkerState(position = LatLng(planeLat, planeLon)),
                title = featured?.iataCode ?: "Live Flight",
                snippet = "${featured?.airline ?: "Aircraft"} · ${featured?.status?.label ?: "In Air"}",
                rotation = heading,
                flat = true,
                anchor = Offset(0.5f, 0.5f)
            )
        }

        // Top-left live status pill & Map Type toggle (Hybrid vs Terrain)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFF0B1220).copy(alpha = 0.88f),
                modifier = Modifier.border(
                    0.75.dp,
                    (if (totalLiveCount > 0) Color(0xFF34C759) else Color(0xFFFF9F0A)).copy(alpha = 0.65f),
                    RoundedCornerShape(percent = 50)
                )
            ) {
                Text(
                    text = if (totalLiveCount > 0) {
                        if (progress != null && hasRouteCoords) "● LIVE · ${progress.percent}% complete"
                        else "● LIVE · $totalLiveCount flights"
                    } else if (isRefreshing) "● SCANNING…" else "● NO SIGNAL",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                    color = if (totalLiveCount > 0) Color(0xFF5AF28B) else Color(0xFFFFC166),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Map Style Toggle Pill
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFF0B1220).copy(alpha = 0.82f),
                modifier = Modifier
                    .border(0.75.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(percent = 50))
                    .clickable {
                        mapType = when (mapType) {
                            MapType.HYBRID -> MapType.TERRAIN
                            MapType.TERRAIN -> MapType.NORMAL
                            else -> MapType.HYBRID
                        }
                    }
                    .testTag("toggle_map_style_button")
            ) {
                Text(
                    text = "🗺 ${mapType.name}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}
