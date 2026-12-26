package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.util.LruCache
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.remote.AirportMeta
import com.example.data.remote.DistanceUnit
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.ui.theme.tabular
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan

enum class FlightMapLayer(val label: String) {
    TERRAIN("Terrain"),
    SATELLITE("Satellite"),
    STREET("Street");

    fun next(): FlightMapLayer = when (this) {
        TERRAIN -> SATELLITE
        SATELLITE -> STREET
        STREET -> TERRAIN
    }
}

internal object SlippyTileCache {
    private val cache = object : LruCache<String, ImageBitmap>(180) {}

    fun get(key: String): ImageBitmap? = cache.get(key)

    suspend fun loadTile(layer: FlightMapLayer, z: Int, x: Int, y: Int): ImageBitmap? {
        val key = "${layer.name}_$z/$x/$y"
        cache.get(key)?.let { return it }

        val urls = when (layer) {
            FlightMapLayer.TERRAIN -> listOf(
                "https://tile.opentopomap.org/$z/$x/$y.png",
                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Topo_Map/MapServer/tile/$z/$y/$x",
                "https://tile.openstreetmap.org/$z/$x/$y.png"
            )
            FlightMapLayer.SATELLITE -> listOf(
                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x",
                "https://tile.openstreetmap.org/$z/$x/$y.png"
            )
            FlightMapLayer.STREET -> listOf(
                "https://tile.openstreetmap.org/$z/$x/$y.png",
                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/$z/$y/$x"
            )
        }

        return withContext(Dispatchers.IO) {
            for (url in urls) {
                val bmp = downloadBitmap(url)
                if (bmp != null) {
                    val img = bmp.asImageBitmap()
                    cache.put(key, img)
                    return@withContext img
                }
            }
            null
        }
    }

    private fun downloadBitmap(urlString: String): Bitmap? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5_000
                readTimeout = 5_000
                setRequestProperty("User-Agent", "WorldPulse/3.5 (OpenStreetMap Radar)")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.use { BitmapFactory.decodeStream(it) }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}

internal fun sampleGreatCircleLatLngs(
    lat1Deg: Double,
    lon1Deg: Double,
    lat2Deg: Double,
    lon2Deg: Double,
    steps: Int = 48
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

internal fun lonToWorldX(lon: Double, zoom: Double): Double =
    ((lon + 180.0) / 360.0) * 256.0 * 2.0.pow(zoom)

internal fun latToWorldY(lat: Double, zoom: Double): Double {
    val clamped = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clamped)
    val mercN = ln(tan(rad) + 1.0 / cos(rad))
    return ((1.0 - mercN / PI) / 2.0) * 256.0 * 2.0.pow(zoom)
}

internal fun worldXToLon(worldX: Double, zoom: Double): Double =
    (worldX / (256.0 * 2.0.pow(zoom))) * 360.0 - 180.0

internal fun worldYToLat(worldY: Double, zoom: Double): Double {
    val n = PI - 2.0 * PI * (worldY / (256.0 * 2.0.pow(zoom)))
    return Math.toDegrees(atan2(sinh(n), 1.0)).coerceIn(-85.0511, 85.0511)
}

internal fun computeAutoFitZoom(
    minLat: Double,
    maxLat: Double,
    minLon: Double,
    maxLon: Double,
    widthPx: Float,
    heightPx: Float
): Float {
    if (widthPx <= 0f || heightPx <= 0f) return 4.2f
    val lonSpan = max(abs(maxLon - minLon), 1.2)
    val yMin = latToWorldY(maxLat, 0.0)
    val yMax = latToWorldY(minLat, 0.0)
    val yFracSpan = max(abs(yMax - yMin) / 256.0, 0.005)
    val xFracSpan = max(lonSpan / 360.0, 0.005)

    val zoomX = log2((widthPx * 0.72) / (256.0 * xFracSpan))
    val zoomY = log2((heightPx * 0.64) / (256.0 * yFracSpan))
    return min(zoomX, zoomY).toFloat().coerceIn(2.0f, 9.0f)
}

@Composable
fun FlightRouteMapViewport(
    airport: AirportMeta,
    featured: LiveAircraftFlight?,
    totalLiveCount: Int,
    isRefreshing: Boolean,
    hasCustomWallpaper: Boolean,
    distanceUnit: DistanceUnit = DistanceUnit.KM,
    nowMillis: Long = System.currentTimeMillis(),
    lastFetchedAtMillis: Long = 0L,
    isFullscreen: Boolean = false,
    onMaximize: (() -> Unit)? = null,
    onMinimize: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val route = featured?.route
    val originMetaFallback = remember(route?.originIata) {
        route?.originIata?.let { code ->
            LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(code, ignoreCase = true) }
        }
    }
    val destMetaFallback = remember(route?.destinationIata) {
        route?.destinationIata?.let { code ->
            LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(code, ignoreCase = true) }
        }
    }
    val resolvedOriginLat = route?.originLat ?: originMetaFallback?.lat
    val resolvedOriginLon = route?.originLon ?: originMetaFallback?.lon
    val resolvedDestLat = route?.destinationLat ?: destMetaFallback?.lat
    val resolvedDestLon = route?.destinationLon ?: destMetaFallback?.lon

    val hasRouteCoords = route != null && resolvedOriginLat != null && resolvedOriginLon != null &&
        resolvedDestLat != null && resolvedDestLon != null
    val progress = remember(featured, nowMillis) { featured?.routeProgress() }

    val originLat = if (hasRouteCoords) resolvedOriginLat!! else airport.lat
    val originLon = if (hasRouteCoords) resolvedOriginLon!! else airport.lon
    val originLabel = if (hasRouteCoords) route!!.originIata else airport.iata

    val destLat = if (hasRouteCoords) resolvedDestLat!! else (featured?.latitude ?: airport.lat)
    val destLon = if (hasRouteCoords) resolvedDestLon!! else (featured?.longitude ?: airport.lon)
    val destLabel = if (hasRouteCoords) route!!.destinationIata else (featured?.iataCode ?: airport.iata)

    val livePos = remember(featured?.hex, featured?.latitude, featured?.longitude, nowMillis, lastFetchedAtMillis) {
        featured?.interpolatedLatLon(nowMillis, lastFetchedAtMillis)
    }
    val planeLat = livePos?.first ?: featured?.latitude ?: ((originLat + destLat) / 2.0)
    val planeLon = livePos?.second ?: featured?.longitude ?: ((originLon + destLon) / 2.0)

    val gcPoints = remember(originLat, originLon, destLat, destLon) {
        sampleGreatCircleLatLngs(originLat, originLon, destLat, destLon, steps = 54)
    }

    val flownFrac = (progress?.fraction ?: 0.5f).coerceIn(0f, 1f)
    val flownCount = max(2, (gcPoints.size * flownFrac).toInt())
    val flownPoints = remember(gcPoints, flownCount) { gcPoints.take(flownCount) }
    val remainingPoints = remember(gcPoints, flownCount) {
        if (flownCount >= gcPoints.size) listOf(gcPoints.last()) else gcPoints.drop(flownCount - 1)
    }
    val heading = featured?.headingDeg?.toFloat() ?: 0f

    Box(
        modifier = modifier
            .clipToBounds()
    ) {
        OfflineVectorFlightMap(
            airport = airport,
            featured = featured,
            isLight = isLight,
            distanceUnit = distanceUnit,
            totalLiveCount = totalLiveCount,
            isRefreshing = isRefreshing,
            originLat = originLat,
            originLon = originLon,
            originLabel = originLabel,
            destLat = destLat,
            destLon = destLon,
            destLabel = destLabel,
            planeLat = planeLat,
            planeLon = planeLon,
            hasRouteCoords = hasRouteCoords,
            gcPoints = gcPoints,
            flownPoints = flownPoints,
            remainingPoints = remainingPoints,
            heading = heading,
            isFullscreen = isFullscreen,
            onMaximize = onMaximize,
            onMinimize = onMinimize
        )
    }
}

private val OfflineWorldPolygons: List<List<Pair<Double, Double>>> = listOf(
    // North & Central America
    listOf(
        68.0 to -165.0, 71.0 to -140.0, 70.0 to -95.0, 62.0 to -75.0, 52.0 to -56.0,
        45.0 to -66.0, 38.0 to -75.0, 26.0 to -80.0, 29.0 to -88.0, 25.0 to -97.0,
        20.0 to -96.0, 21.0 to -87.0, 15.0 to -84.0, 9.0 to -79.0, 8.0 to -83.0,
        16.0 to -98.0, 24.0 to -107.0, 32.0 to -117.0, 48.0 to -125.0, 60.0 to -148.0
    ),
    // South America
    listOf(
        11.0 to -75.0, 10.0 to -62.0, 5.0 to -52.0, -5.0 to -35.0, -23.0 to -42.0,
        -35.0 to -54.0, -54.0 to -67.0, -52.0 to -75.0, -35.0 to -72.0, -18.0 to -71.0,
        -5.0 to -81.0, 4.0 to -77.0
    ),
    // Europe
    listOf(
        36.0 to -9.0, 43.0 to -9.0, 44.0 to -2.0, 49.0 to -5.0, 54.0 to 8.0,
        58.0 to 5.0, 70.0 to 20.0, 70.0 to 40.0, 60.0 to 42.0, 50.0 to 40.0,
        44.0 to 29.0, 38.0 to 24.0, 37.0 to 15.0, 43.0 to 10.0, 40.0 to 0.0
    ),
    // UK & Ireland
    listOf(50.2 to -5.5, 58.6 to -3.0, 55.0 to -1.4, 51.0 to 1.4, 50.5 to -2.0),
    // Africa
    listOf(
        35.8 to -5.8, 37.0 to 10.5, 31.5 to 32.5, 22.0 to 36.8, 12.0 to 51.2,
        1.0 to 44.0, -11.0 to 40.5, -26.0 to 33.0, -34.8 to 20.0, -22.0 to 14.0,
        -5.0 to 12.0, 4.5 to 9.0, 5.0 to -8.0, 15.0 to -17.5, 28.0 to -13.0
    ),
    // Madagascar
    listOf(-12.0 to 49.2, -16.0 to 50.0, -25.0 to 47.0, -24.0 to 43.8, -16.0 to 44.5),
    // Middle East & Asia Mainland
    listOf(
        41.0 to 29.0, 42.0 to 42.0, 52.0 to 45.0, 68.0 to 60.0, 72.0 to 105.0,
        66.0 to 170.0, 53.0 to 141.0, 42.0 to 132.0, 35.0 to 129.0, 39.0 to 121.0,
        31.0 to 122.0, 22.0 to 114.0, 16.0 to 108.5, 10.0 to 106.0, 13.0 to 100.5,
        2.0 to 103.5, 8.0 to 98.0, 16.5 to 96.0, 22.0 to 91.5, 16.0 to 81.0,
        8.1 to 77.5, 19.0 to 72.8, 24.5 to 67.0, 26.0 to 56.5, 13.0 to 44.0,
        29.5 to 35.0, 36.8 to 35.8
    ),
    // Sri Lanka
    listOf(9.7 to 80.0, 8.0 to 81.8, 6.0 to 80.5, 7.2 to 79.8),
    // Japan
    listOf(44.5 to 145.0, 40.5 to 142.0, 35.2 to 140.5, 33.5 to 135.5, 31.5 to 130.5, 34.5 to 131.0, 40.0 to 139.8),
    // Indonesia Archipelago (Sumatra, Java, Kalimantan, Sulawesi)
    listOf(5.5 to 95.3, 1.0 to 102.5, -5.8 to 105.9, -3.5 to 101.8, 2.0 to 98.0),
    listOf(-6.1 to 105.5, -7.8 to 114.4, -8.5 to 112.0, -7.2 to 106.2),
    listOf(6.0 to 117.5, 0.5 to 117.8, -3.8 to 115.5, -2.5 to 110.2, 2.0 to 109.5),
    listOf(1.5 to 125.0, -4.5 to 123.0, -5.2 to 119.5, 0.5 to 120.2),
    // Philippines
    listOf(18.4 to 121.8, 13.5 to 124.2, 6.2 to 126.2, 6.8 to 122.0, 14.5 to 120.3),
    // Australia
    listOf(
        -11.0 to 132.0, -12.5 to 142.5, -25.0 to 153.5, -37.5 to 150.0, -38.5 to 141.0,
        -32.0 to 132.0, -34.5 to 115.0, -21.5 to 114.0, -14.0 to 126.0
    ),
    // New Zealand
    listOf(-35.0 to 173.5, -39.0 to 178.0, -46.5 to 168.0, -41.5 to 172.0)
)

private fun pointInPolygon(lat: Double, lon: Double, poly: List<Pair<Double, Double>>): Boolean {
    var inside = false
    var j = poly.lastIndex
    for (i in poly.indices) {
        val yi = poly[i].first
        val xi = poly[i].second
        val yj = poly[j].first
        val xj = poly[j].second
        val intersect = ((yi > lat) != (yj > lat)) &&
            (lon < (xj - xi) * (lat - yi) / ((yj - yi).let { if (abs(it) < 1e-9) 1e-9 else it }) + xi)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}

private val OfflineDottedMatrixPoints: List<Pair<Double, Double>> by lazy {
    val pts = ArrayList<Pair<Double, Double>>(2400)
    var lat = -54.0
    while (lat <= 72.0) {
        var lon = -168.0
        while (lon <= 178.0) {
            if (OfflineWorldPolygons.any { poly -> pointInPolygon(lat, lon, poly) }) {
                pts.add(lat to lon)
            }
            lon += 2.2
        }
        lat += 2.2
    }
    pts
}

private val RegionWatermarkLabels: List<Triple<String, Double, Double>> = listOf(
    Triple("ARABIA", 23.5, 45.5),
    Triple("INDIA", 21.5, 78.8),
    Triple("ARABIAN SEA", 14.5, 64.5),
    Triple("EUROPE", 50.0, 12.0),
    Triple("AFRICA", 8.0, 21.0),
    Triple("E. ASIA", 35.0, 110.0),
    Triple("S.E. ASIA", 10.0, 102.0),
    Triple("N. AMERICA", 42.0, -99.0),
    Triple("S. AMERICA", -14.0, -59.0),
    Triple("AUSTRALIA", -25.0, 134.0)
)

@Composable
private fun OfflineVectorFlightMap(
    airport: AirportMeta,
    featured: LiveAircraftFlight?,
    isLight: Boolean,
    distanceUnit: DistanceUnit,
    totalLiveCount: Int,
    isRefreshing: Boolean,
    originLat: Double,
    originLon: Double,
    originLabel: String,
    destLat: Double,
    destLon: Double,
    destLabel: String,
    planeLat: Double,
    planeLon: Double,
    hasRouteCoords: Boolean,
    gcPoints: List<LatLng>,
    flownPoints: List<LatLng>,
    remainingPoints: List<LatLng>,
    heading: Float,
    isFullscreen: Boolean,
    onMaximize: (() -> Unit)?,
    onMinimize: (() -> Unit)?
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    // Realistic live aviation radar palette (deep tactical navy/cyan dark mode, crisp aeronautical chart light mode)
    val seaColorTop = if (isLight) Color(0xFFD5E8F7) else Color(0xFF050B16)
    val seaColorBottom = if (isLight) Color(0xFFBAD8EE) else Color(0xFF0A192F)
    val landFillColor = if (isLight) Color(0xFFE7EDE3) else Color(0xFF13293D)
    val landBorderColor = if (isLight) Color(0xFF4F758A) else Color(0xFF22D3EE).copy(alpha = 0.55f)
    val dotMatrixColor = if (isLight) Color(0xFF6B8E7A).copy(alpha = 0.45f) else Color(0xFF38BDF8).copy(alpha = 0.24f)
    val gridColor = if (isLight) Color(0xFF1E3A5F).copy(alpha = 0.08f) else Color(0xFF38BDF8).copy(alpha = 0.085f)
    val radarRingColor = if (isLight) Color(0xFF0284C7).copy(alpha = 0.14f) else Color(0xFF00F5D4).copy(alpha = 0.14f)
    val watermarkColor = if (isLight) Color(0xFF2C5368).copy(alpha = 0.72f) else Color(0xFF7DD3FC).copy(alpha = 0.52f)
    val arcPastColor = if (isLight) Color(0xFF0284C7) else Color(0xFF00F5D4)
    val arcRemainColor = if (isLight) Color(0xFF0369A1).copy(alpha = 0.62f) else Color(0xFF38BDF8).copy(alpha = 0.68f)
    val badgeBg = if (isLight) Color(0xFF0F172A) else Color(0xFF00F5D4)
    val badgeFg = if (isLight) Color(0xFFFFFFFF) else Color(0xFF04131E)
    val originAccent = if (isLight) Color(0xFFD97706) else Color(0xFFFBBF24)
    val destAccent = if (isLight) Color(0xFF0284C7) else Color(0xFF38BDF8)

    // Continuous flowing dash animation from departure airport toward destination
    val infiniteTransition = rememberInfiniteTransition(label = "radar_flight_path_flow")
    val flowPhasePx by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 36f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dotted_path_phase"
    )
    val radarPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_beacon_pulse"
    )

    val totalRouteKm = remember(originLat, originLon, destLat, destLon, hasRouteCoords) {
        if (hasRouteCoords) {
            LiveFlightRadarService.haversineKm(originLat, originLon, destLat, destLon).roundToInt()
        } else 0
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(
                Brush.verticalGradient(listOf(seaColorTop, seaColorBottom))
            )
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val minLat = min(min(originLat, destLat), planeLat)
        val maxLat = max(max(originLat, destLat), planeLat)
        val minLon = min(min(originLon, destLon), planeLon)
        val maxLon = max(max(originLon, destLon), planeLon)

        val autoZoom = remember(minLat, maxLat, minLon, maxLon, widthPx, heightPx) {
            computeAutoFitZoom(minLat, maxLat, minLon, maxLon, widthPx, heightPx)
        }
        val autoCenterLat = remember(minLat, maxLat) { (minLat + maxLat) / 2.0 }
        val autoCenterLon = remember(minLon, maxLon) { (minLon + maxLon) / 2.0 }

        var centerLat by remember(airport.iata) { mutableStateOf(autoCenterLat) }
        var centerLon by remember(airport.iata) { mutableStateOf(autoCenterLon) }
        var zoomFloat by remember(airport.iata) { mutableFloatStateOf(autoZoom) }

        // Only auto-frame when the selected aircraft changes (never snap back during user pan/zoom!)
        LaunchedEffect(featured?.hex, hasRouteCoords, originLat, originLon, destLat, destLon) {
            centerLat = autoCenterLat
            centerLon = autoCenterLon
            zoomFloat = autoZoom
        }

        val centerWorldX = lonToWorldX(centerLon, zoomFloat.toDouble())
        val centerWorldY = latToWorldY(centerLat, zoomFloat.toDouble())

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        val nextZoom = (zoomFloat + ln(zoomChange.toDouble()).toFloat() / ln(2f)).coerceIn(1.6f, 10.5f)
                        val curCenterX = lonToWorldX(centerLon, nextZoom.toDouble()) - pan.x
                        val curCenterY = latToWorldY(centerLat, nextZoom.toDouble()) - pan.y
                        val totalWorldPx = 256.0 * 2.0.pow(nextZoom.toDouble())
                        centerLon = worldXToLon(curCenterX, nextZoom.toDouble()).let { lon ->
                            when {
                                lon > 180.0 -> lon - 360.0
                                lon < -180.0 -> lon + 360.0
                                else -> lon
                            }
                        }
                        centerLat = worldYToLat(curCenterY.coerceIn(0.0, totalWorldPx), nextZoom.toDouble())
                        zoomFloat = nextZoom
                    }
                }
        ) {
            val zDouble = zoomFloat.toDouble()
            val worldSpanPx = (256.0 * 2.0.pow(zDouble)).toFloat()

            fun project(lat: Double, lon: Double): Offset {
                val wx = lonToWorldX(lon, zDouble)
                val wy = latToWorldY(lat, zDouble)
                var dx = (wx - centerWorldX).toFloat()
                if (dx > worldSpanPx / 2f) dx -= worldSpanPx
                if (dx < -worldSpanPx / 2f) dx += worldSpanPx
                return Offset(
                    x = size.width / 2f + dx,
                    y = size.height / 2f + (wy - centerWorldY).toFloat()
                )
            }

            // 1. Tactical radar latitude/longitude graticule
            for (latDeg in -60..60 step 15) {
                val py = project(latDeg.toDouble(), centerLon).y
                if (py in -10f..(size.height + 10f)) {
                    drawLine(gridColor, Offset(0f, py), Offset(size.width, py), strokeWidth = 1f)
                }
            }
            for (lonDeg in -165..165 step 15) {
                val px = project(centerLat, lonDeg.toDouble()).x
                if (px in -10f..(size.width + 10f)) {
                    drawLine(gridColor, Offset(px, 0f), Offset(px, size.height), strokeWidth = 1f)
                }
            }

            // 2. Realistic radar landmass silhouettes with glowing cyan coastline edge
            OfflineWorldPolygons.forEach { poly ->
                val pts = poly.map { (lat, lon) -> project(lat, lon) }
                val path = Path().apply {
                    moveTo(pts.first().x, pts.first().y)
                    for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                    close()
                }
                drawPath(path, color = landFillColor)
                if (!isLight) {
                    drawPath(
                        path,
                        color = landBorderColor.copy(alpha = 0.20f),
                        style = Stroke(width = 3.2.dp.toPx(), join = StrokeJoin.Round)
                    )
                }
                drawPath(path, color = landBorderColor, style = Stroke(width = 1.05.dp.toPx(), join = StrokeJoin.Round))
            }

            // 3. Subtle terrain elevation radar dots
            val visibleDots = ArrayList<Offset>(600)
            OfflineDottedMatrixPoints.forEach { (dLat, dLon) ->
                val pt = project(dLat, dLon)
                if (pt.x in -6f..(size.width + 6f) && pt.y in -6f..(size.height + 6f)) {
                    visibleDots.add(pt)
                }
            }
            if (visibleDots.isNotEmpty()) {
                drawPoints(
                    points = visibleDots,
                    pointMode = PointMode.Points,
                    color = dotMatrixColor,
                    strokeWidth = 1.7.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 4. Radar range rings centered around the origin airport
            val originPt = project(originLat, originLon)
            val destPt = project(destLat, destLon)
            val planePt = project(planeLat, planeLon)
            val ringRadiusBase = 48.dp.toPx()
            for (i in 1..3) {
                drawCircle(
                    color = radarRingColor,
                    radius = ringRadiusBase * i,
                    center = originPt,
                    style = Stroke(
                        width = 0.9.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
                    )
                )
            }

            // 5. Clear Region Watermark Labels (avoiding buttons, top bar, and airport/plane nodes)
            val avoidTopPx = if (isFullscreen) 78.dp.toPx() else 18.dp.toPx()
            val avoidRightPx = 76.dp.toPx()
            val avoidBottomPx = 60.dp.toPx()
            val nodeClearancePx = 38.dp.toPx()
            RegionWatermarkLabels.forEach { (label, wLat, wLon) ->
                val pt = project(wLat, wLon)
                val inSafeBounds = pt.x in 34f..(size.width - avoidRightPx) &&
                    pt.y in avoidTopPx..(size.height - avoidBottomPx)
                val nearNode = (pt - originPt).getDistance() < nodeClearancePx ||
                    (hasRouteCoords && (pt - destPt).getDistance() < nodeClearancePx) ||
                    (pt - planePt).getDistance() < nodeClearancePx
                if (inSafeBounds && !nearNode) {
                    val measured = textMeasurer.measure(
                        label,
                        style = TextStyle(
                            color = watermarkColor,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.5.sp
                        )
                    )
                    drawText(
                        measured,
                        topLeft = Offset(pt.x - measured.size.width / 2f, pt.y - measured.size.height / 2f)
                    )
                }
            }

            // 6. Animated dotted great-circle flight path flowing from departure to destination
            // Negative phase moves dashes forward along the path direction (origin -> destination)
            val animatedDashRemain = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), -flowPhasePx)
            val animatedDashFlown = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), -flowPhasePx)

            val remainOffsets = (remainingPoints.ifEmpty { gcPoints }).map { project(it.latitude, it.longitude) }
            if (remainOffsets.size >= 2) {
                val remainPath = Path().apply {
                    moveTo(remainOffsets.first().x, remainOffsets.first().y)
                    for (i in 1 until remainOffsets.size) lineTo(remainOffsets[i].x, remainOffsets[i].y)
                }
                drawPath(
                    path = remainPath,
                    color = arcRemainColor.copy(alpha = 0.22f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = remainPath,
                    color = arcRemainColor,
                    style = Stroke(
                        width = 2.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = animatedDashRemain
                    )
                )
            }

            val flownOffsets = flownPoints.map { project(it.latitude, it.longitude) }
            if (flownOffsets.size >= 2) {
                val flownPath = Path().apply {
                    moveTo(flownOffsets.first().x, flownOffsets.first().y)
                    for (i in 1 until flownOffsets.size) lineTo(flownOffsets[i].x, flownOffsets[i].y)
                }
                drawPath(
                    path = flownPath,
                    color = arcPastColor.copy(alpha = 0.26f),
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = flownPath,
                    color = arcPastColor,
                    style = Stroke(
                        width = 2.7.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = animatedDashFlown
                    )
                )
            }

            // 7. Geographically locked Origin & Destination markers (no clamping so pins stay exact on zoom!)
            drawRadarAirportNode(textMeasurer, originPt, originLabel, originAccent, isLight)
            if (hasRouteCoords) {
                drawRadarAirportNode(textMeasurer, destPt, destLabel, destAccent, isLight)
            }

            // 8. Live pulsing aircraft beacon + rotating jet silhouette
            val pulseRadius = (16f + radarPulse * 18f).dp.toPx()
            drawCircle(
                color = arcPastColor.copy(alpha = (1f - radarPulse) * 0.42f),
                radius = pulseRadius,
                center = planePt,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = arcPastColor.copy(alpha = 0.18f),
                radius = 21.dp.toPx(),
                center = planePt
            )
            drawCircle(
                color = badgeBg,
                radius = 14.dp.toPx(),
                center = planePt
            )
            drawCircle(
                color = if (isLight) Color.White else Color(0xFF050B16),
                radius = 14.dp.toPx(),
                center = planePt,
                style = Stroke(width = 1.2.dp.toPx())
            )
            rotate(degrees = heading, pivot = planePt) {
                val s = 8.5.dp.toPx()
                val jet = Path().apply {
                    moveTo(planePt.x, planePt.y - s * 1.08f)
                    lineTo(planePt.x + s * 0.20f, planePt.y - s * 0.30f)
                    lineTo(planePt.x + s * 1.02f, planePt.y + s * 0.22f)
                    lineTo(planePt.x + s * 1.02f, planePt.y + s * 0.44f)
                    lineTo(planePt.x + s * 0.20f, planePt.y + s * 0.22f)
                    lineTo(planePt.x + s * 0.15f, planePt.y + s * 0.68f)
                    lineTo(planePt.x + s * 0.44f, planePt.y + s * 0.92f)
                    lineTo(planePt.x + s * 0.44f, planePt.y + s * 1.06f)
                    lineTo(planePt.x, planePt.y + s * 0.90f)
                    lineTo(planePt.x - s * 0.44f, planePt.y + s * 1.06f)
                    lineTo(planePt.x - s * 0.44f, planePt.y + s * 0.92f)
                    lineTo(planePt.x - s * 0.15f, planePt.y + s * 0.68f)
                    lineTo(planePt.x - s * 0.20f, planePt.y + s * 0.22f)
                    lineTo(planePt.x - s * 1.02f, planePt.y + s * 0.44f)
                    lineTo(planePt.x - s * 1.02f, planePt.y + s * 0.22f)
                    lineTo(planePt.x - s * 0.20f, planePt.y - s * 0.30f)
                    close()
                }
                drawPath(jet, color = badgeFg)
            }
        }

        // Zoom Controls (+ / -) — pushed cleanly below top bar when maximized so ZERO overlap!
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(
                    top = if (isFullscreen) 72.dp else 10.dp,
                    end = 10.dp
                ),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MapOverlayControlButton(
                icon = Icons.Outlined.Add,
                contentDescription = "Zoom in",
                isLight = isLight,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    zoomFloat = (zoomFloat + 0.8f).coerceAtMost(10.5f)
                }
            )
            MapOverlayControlButton(
                icon = Icons.Outlined.Remove,
                contentDescription = "Zoom out",
                isLight = isLight,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    zoomFloat = (zoomFloat - 0.8f).coerceAtLeast(1.6f)
                }
            )
        }

        // Bottom-right separate Maximize or Minimize button
        if (!isFullscreen && onMaximize != null) {
            MapOverlayControlButton(
                icon = Icons.Rounded.Fullscreen,
                contentDescription = "Maximize radar map",
                isLight = isLight,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMaximize()
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .testTag("hero_map_maximize_button")
            )
        } else if (isFullscreen && onMinimize != null) {
            MapOverlayControlButton(
                icon = Icons.Rounded.FullscreenExit,
                contentDescription = "Minimize radar map",
                isLight = isLight,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMinimize()
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .testTag("hero_map_minimize_button")
            )
        }

        // Bottom-left: • TRACKING pill + Zoom Scale ruler + explicit Route Distance pill
        val metersPerPixel = (156543.03392 * cos(Math.toRadians(centerLat))) / 2.0.pow(zoomFloat.toDouble())
        val rawKm = (metersPerPixel * 120.0) / 1000.0
        val scaleKm = when {
            rawKm >= 1200 -> 1000
            rawKm >= 600 -> 500
            rawKm >= 300 -> 250
            rawKm >= 150 -> 100
            rawKm >= 70 -> 50
            rawKm >= 30 -> 25
            else -> 10
        }
        val rulerWidthDp = with(density) {
            ((scaleKm * 1000.0) / metersPerPixel).toFloat().coerceIn(24f, 64f).toDp()
        }
        val pillBg = if (isLight) Color.White.copy(alpha = 0.90f) else Color(0xFF071324).copy(alpha = 0.88f)
        val pillBorder = if (isLight) Color(0xFF0284C7).copy(alpha = 0.25f) else Color(0xFF38BDF8).copy(alpha = 0.32f)
        val pillFg = if (isLight) Color(0xFF0B192C) else Color(0xFFE0F2FE)
        val liveDotColor = if (totalLiveCount > 0) (if (isLight) Color(0xFF059669) else Color(0xFF00F5D4)) else pillFg.copy(alpha = 0.6f)

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 10.dp, end = 64.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (hasRouteCoords && totalRouteKm > 0) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = pillBg,
                    modifier = Modifier.border(0.8.dp, pillBorder, RoundedCornerShape(percent = 50))
                ) {
                    Text(
                        text = "$originLabel → $destLabel · ${distanceUnit.formatDistance(totalRouteKm)} route",
                        style = MaterialTheme.typography.labelSmall.tabular().copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = if (isLight) Color(0xFF0369A1) else Color(0xFF38BDF8),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = pillBg,
                    modifier = Modifier.border(0.8.dp, pillBorder, RoundedCornerShape(percent = 50))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(liveDotColor)
                        )
                        Text(
                            text = when {
                                totalLiveCount > 0 -> "LIVE RADAR"
                                isRefreshing -> "SCANNING"
                                else -> "OFFLINE"
                            },
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.5.sp,
                                letterSpacing = 0.8.sp
                            ),
                            color = pillFg
                        )
                    }
                }
                // Explicit graphical zoom scale ruler so "100 km" is unmistakably map scale, not flight distance
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = pillBg,
                    modifier = Modifier.border(0.8.dp, pillBorder, RoundedCornerShape(percent = 50))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(rulerWidthDp)
                                .height(6.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val yMid = size.height / 2f
                                drawLine(pillFg.copy(alpha = 0.85f), Offset(0f, yMid), Offset(size.width, yMid), strokeWidth = 1.4.dp.toPx())
                                drawLine(pillFg.copy(alpha = 0.85f), Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 1.4.dp.toPx())
                                drawLine(pillFg.copy(alpha = 0.85f), Offset(size.width, 0f), Offset(size.width, size.height), strokeWidth = 1.4.dp.toPx())
                            }
                        }
                        Text(
                            text = "${distanceUnit.formatDistance(scaleKm)} scale",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 9.sp
                            ),
                            color = pillFg.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRadarAirportNode(
    textMeasurer: TextMeasurer,
    center: Offset,
    code: String,
    accent: Color,
    isLight: Boolean
) {
    // Only draw if inside/near viewport — never clamp label to edges so marker stays locked to true geo position
    if (center.x < -40f || center.x > size.width + 40f || center.y < -40f || center.y > size.height + 40f) return

    val coreBg = if (isLight) Color.White else Color(0xFF061322)
    drawCircle(color = accent.copy(alpha = 0.24f), radius = 14.dp.toPx(), center = center)
    drawCircle(color = coreBg.copy(alpha = 0.94f), radius = 8.5.dp.toPx(), center = center)
    drawCircle(color = accent, radius = 8.5.dp.toPx(), center = center, style = Stroke(width = 1.5.dp.toPx()))
    drawCircle(color = accent, radius = 3.6.dp.toPx(), center = center)

    val measured = textMeasurer.measure(
        code,
        style = TextStyle(
            color = if (isLight) Color(0xFF0F172A) else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    )
    val lx = center.x - measured.size.width / 2f
    val ly = center.y + 11.dp.toPx()
    // Subtle pill backdrop behind label for guaranteed readability over coastlines/radar grid
    drawRoundRect(
        color = coreBg.copy(alpha = 0.82f),
        topLeft = Offset(lx - 4.dp.toPx(), ly - 1.dp.toPx()),
        size = Size(measured.size.width + 8.dp.toPx(), measured.size.height + 2.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.55f),
        topLeft = Offset(lx - 4.dp.toPx(), ly - 1.dp.toPx()),
        size = Size(measured.size.width + 8.dp.toPx(), measured.size.height + 2.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        style = Stroke(width = 0.7.dp.toPx())
    )
    drawText(measured, topLeft = Offset(lx, ly))
}

@Composable
private fun GoogleMapsFlightView(
    airport: AirportMeta,
    featured: LiveAircraftFlight?,
    mapLayer: FlightMapLayer,
    originLat: Double,
    originLon: Double,
    originLabel: String,
    destLat: Double,
    destLon: Double,
    destLabel: String,
    planeLat: Double,
    planeLon: Double,
    hasRouteCoords: Boolean,
    gcPoints: List<LatLng>,
    flownPoints: List<LatLng>,
    remainingPoints: List<LatLng>,
    heading: Float
) {
    val centerLat = (originLat + destLat + planeLat) / 3.0
    val centerLon = (originLon + destLon + planeLon) / 3.0
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(centerLat, centerLon), 4.2f)
    }

    LaunchedEffect(featured?.hex, originLat, originLon, destLat, destLon, planeLat, planeLon) {
        val builder = LatLngBounds.Builder()
            .include(LatLng(originLat, originLon))
            .include(LatLng(planeLat, planeLon))
        if (hasRouteCoords) builder.include(LatLng(destLat, destLon))
        runCatching {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngBounds(builder.build(), 80),
                durationMs = 550
            )
        }
    }

    val planeMarkerIcon = remember(featured?.hex) { createAircraftBitmapDescriptor() }
    val originIcon = remember(originLabel) { createAirportPillDescriptor(originLabel, Color(0xFFFACC15), Color(0xFF0B1220)) }
    val destIcon = remember(destLabel) { createAirportPillDescriptor(destLabel, Color(0xFF0B1220), Color(0xFFFACC15)) }

    val mapType = when (mapLayer) {
        FlightMapLayer.TERRAIN -> MapType.TERRAIN
        FlightMapLayer.STREET -> MapType.NORMAL
        FlightMapLayer.SATELLITE -> MapType.HYBRID
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = MapProperties(
            mapType = mapType,
            isMyLocationEnabled = false,
            isTrafficEnabled = false
        ),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = true,
            compassEnabled = false,
            scrollGesturesEnabled = true,
            zoomGesturesEnabled = true,
            rotationGesturesEnabled = true,
            tiltGesturesEnabled = false
        )
    ) {
        Polyline(
            points = remainingPoints.ifEmpty { gcPoints },
            color = Color.White.copy(alpha = 0.85f),
            width = 5f,
            geodesic = true
        )
        Polyline(
            points = flownPoints,
            color = Color(0xFF22C55E),
            width = 8f,
            geodesic = true
        )
        Marker(
            state = MarkerState(position = LatLng(originLat, originLon)),
            title = "$originLabel (Departure)",
            snippet = featured?.route?.originCity ?: airport.city,
            icon = originIcon,
            anchor = Offset(0.5f, 0.5f)
        )
        if (hasRouteCoords) {
            Marker(
                state = MarkerState(position = LatLng(destLat, destLon)),
                title = "$destLabel (Arrival)",
                snippet = featured?.route?.destinationCity,
                icon = destIcon,
                anchor = Offset(0.5f, 0.5f)
            )
        }
        Marker(
            state = MarkerState(position = LatLng(planeLat, planeLon)),
            title = featured?.iataCode ?: "Live Flight",
            snippet = "${featured?.airline ?: "Aircraft"} · ${featured?.status?.label ?: "In Air"}",
            icon = planeMarkerIcon,
            rotation = heading,
            flat = true,
            anchor = Offset(0.5f, 0.5f)
        )
    }
}

@Composable
private fun SlippyFlightTerrainMap(
    airport: AirportMeta,
    featured: LiveAircraftFlight?,
    mapLayer: FlightMapLayer,
    originLat: Double,
    originLon: Double,
    originLabel: String,
    destLat: Double,
    destLon: Double,
    destLabel: String,
    planeLat: Double,
    planeLon: Double,
    hasRouteCoords: Boolean,
    gcPoints: List<LatLng>,
    flownPoints: List<LatLng>,
    remainingPoints: List<LatLng>,
    heading: Float
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(
                when (mapLayer) {
                    FlightMapLayer.SATELLITE -> Color(0xFF0A192F)
                    else -> Color(0xFF132A4A)
                }
            )
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val minLat = min(min(originLat, destLat), planeLat)
        val maxLat = max(max(originLat, destLat), planeLat)
        val minLon = min(min(originLon, destLon), planeLon)
        val maxLon = max(max(originLon, destLon), planeLon)

        val autoZoom = remember(minLat, maxLat, minLon, maxLon, widthPx, heightPx) {
            computeAutoFitZoom(minLat, maxLat, minLon, maxLon, widthPx, heightPx)
        }
        val autoCenterLat = remember(minLat, maxLat) { (minLat + maxLat) / 2.0 }
        val autoCenterLon = remember(minLon, maxLon) { (minLon + maxLon) / 2.0 }

        var centerLat by remember(featured?.hex, originLat, destLat) { mutableStateOf(autoCenterLat) }
        var centerLon by remember(featured?.hex, originLon, destLon) { mutableStateOf(autoCenterLon) }
        var zoomFloat by remember(featured?.hex, originLat, destLat) { mutableFloatStateOf(autoZoom) }
        var tileTick by remember { mutableIntStateOf(0) }

        LaunchedEffect(featured?.hex, autoCenterLat, autoCenterLon, autoZoom) {
            centerLat = autoCenterLat
            centerLon = autoCenterLon
            zoomFloat = autoZoom
        }

        val tileZoom = zoomFloat.roundToInt().coerceIn(2, 12)
        val tileDisplayPx = (256.0 * 2.0.pow((zoomFloat - tileZoom).toDouble())).toFloat()
        val nTiles = 1 shl tileZoom

        val centerWorldX = lonToWorldX(centerLon, zoomFloat.toDouble())
        val centerWorldY = latToWorldY(centerLat, zoomFloat.toDouble())

        val minTx = floor((centerWorldX - widthPx / 2.0) / tileDisplayPx).toInt() - 1
        val maxTx = floor((centerWorldX + widthPx / 2.0) / tileDisplayPx).toInt() + 1
        val minTy = floor((centerWorldY - heightPx / 2.0) / tileDisplayPx).toInt().coerceAtLeast(0)
        val maxTy = floor((centerWorldY + heightPx / 2.0) / tileDisplayPx).toInt().coerceAtMost(nTiles - 1)

        // Load visible map tiles asynchronously
        LaunchedEffect(mapLayer, tileZoom, minTx, maxTx, minTy, maxTy) {
            coroutineScope {
                val jobs = buildList {
                    for (ty in minTy..maxTy) {
                        for (tx in minTx..maxTx) {
                            val wrappedTx = ((tx % nTiles) + nTiles) % nTiles
                            add(async {
                                val loaded = SlippyTileCache.loadTile(mapLayer, tileZoom, wrappedTx, ty)
                                if (loaded != null) {
                                    tileTick++
                                }
                            })
                        }
                    }
                }
                jobs.awaitAll()
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .pointerInput(zoomFloat, centerLat, centerLon) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        val nextZoom = (zoomFloat + ln(zoomChange.toDouble()).toFloat() / ln(2f)).coerceIn(2.0f, 12.0f)
                        val curCenterX = lonToWorldX(centerLon, nextZoom.toDouble()) - pan.x
                        val curCenterY = latToWorldY(centerLat, nextZoom.toDouble()) - pan.y
                        val totalWorldPx = 256.0 * 2.0.pow(nextZoom.toDouble())
                        centerLon = worldXToLon(curCenterX, nextZoom.toDouble()).let { lon ->
                            when {
                                lon > 180.0 -> lon - 360.0
                                lon < -180.0 -> lon + 360.0
                                else -> lon
                            }
                        }
                        centerLat = worldYToLat(curCenterY.coerceIn(0.0, totalWorldPx), nextZoom.toDouble())
                        zoomFloat = nextZoom
                    }
                }
        ) {
            // Read tileTick so Compose invalidates whenever a fresh tile finishes loading
            @Suppress("UNUSED_VARIABLE")
            val redrawTrigger = tileTick

            fun project(lat: Double, lon: Double): Offset {
                val wx = lonToWorldX(lon, zoomFloat.toDouble())
                val wy = latToWorldY(lat, zoomFloat.toDouble())
                return Offset(
                    x = size.width / 2f + (wx - centerWorldX).toFloat(),
                    y = size.height / 2f + (wy - centerWorldY).toFloat()
                )
            }

            // 1. Draw real Terrain / Street / Satellite tiles
            val drawTilePx = ceil(tileDisplayPx).toInt() + 1
            for (ty in minTy..maxTy) {
                for (tx in minTx..maxTx) {
                    val wrappedTx = ((tx % nTiles) + nTiles) % nTiles
                    val left = (size.width / 2f + tx * tileDisplayPx - centerWorldX).toFloat()
                    val top = (size.height / 2f + ty * tileDisplayPx - centerWorldY).toFloat()
                    val tileBitmap = SlippyTileCache.get("${mapLayer.name}_$tileZoom/$wrappedTx/$ty")
                    if (tileBitmap != null) {
                        drawImage(
                            image = tileBitmap,
                            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                            dstSize = IntSize(drawTilePx, drawTilePx)
                        )
                    } else {
                        drawRect(
                            color = Color(0xFF153052),
                            topLeft = Offset(left, top),
                            size = Size(drawTilePx.toFloat(), drawTilePx.toFloat())
                        )
                    }
                }
            }

            // Subtle contrast scrim for crisp FlightAware-style track visibility
            drawRect(color = Color.Black.copy(alpha = 0.16f))

            // 2. Draw remaining route (white great-circle line)
            val remainOffsets = (remainingPoints.ifEmpty { gcPoints }).map { project(it.latitude, it.longitude) }
            if (remainOffsets.size >= 2) {
                val remainPath = Path().apply {
                    moveTo(remainOffsets.first().x, remainOffsets.first().y)
                    for (i in 1 until remainOffsets.size) {
                        lineTo(remainOffsets[i].x, remainOffsets[i].y)
                    }
                }
                drawPath(
                    path = remainPath,
                    color = Color.Black.copy(alpha = 0.45f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = remainPath,
                    color = Color.White.copy(alpha = 0.94f),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // 3. Draw flown route (bright green FlightAware path)
            val flownOffsets = flownPoints.map { project(it.latitude, it.longitude) }
            if (flownOffsets.size >= 2) {
                val flownPath = Path().apply {
                    moveTo(flownOffsets.first().x, flownOffsets.first().y)
                    for (i in 1 until flownOffsets.size) {
                        lineTo(flownOffsets[i].x, flownOffsets[i].y)
                    }
                }
                drawPath(
                    path = flownPath,
                    color = Color.Black.copy(alpha = 0.50f),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = flownPath,
                    color = Color(0xFF22E645),
                    style = Stroke(width = 3.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // 4. Airport IATA Pill Badges (Origin & Destination)
            val originPt = project(originLat, originLon)
            drawAirportLabel(
                textMeasurer = textMeasurer,
                center = originPt,
                code = originLabel,
                bgColor = Color(0xFFFACC15),
                textColor = Color(0xFF0A0F18)
            )
            if (hasRouteCoords) {
                val destPt = project(destLat, destLon)
                drawAirportLabel(
                    textMeasurer = textMeasurer,
                    center = destPt,
                    code = destLabel,
                    bgColor = Color(0xFFFACC15),
                    textColor = Color(0xFF0A0F18)
                )
            }

            // 5. Innovative Jet Silhouette + Green Telemetry Pill at Plane Coordinates
            val planePt = project(planeLat, planeLon)
            drawCircle(
                color = Color(0xFF22E645).copy(alpha = 0.25f),
                radius = 18.dp.toPx(),
                center = planePt
            )
            rotate(degrees = heading, pivot = planePt) {
                val s = 11.dp.toPx()
                val jet = Path().apply {
                    moveTo(planePt.x, planePt.y - s * 1.1f)
                    lineTo(planePt.x + s * 0.22f, planePt.y - s * 0.32f)
                    lineTo(planePt.x + s * 1.05f, planePt.y + s * 0.24f)
                    lineTo(planePt.x + s * 1.05f, planePt.y + s * 0.48f)
                    lineTo(planePt.x + s * 0.22f, planePt.y + s * 0.24f)
                    lineTo(planePt.x + s * 0.16f, planePt.y + s * 0.72f)
                    lineTo(planePt.x + s * 0.48f, planePt.y + s * 0.96f)
                    lineTo(planePt.x + s * 0.48f, planePt.y + s * 1.12f)
                    lineTo(planePt.x, planePt.y + s * 0.96f)
                    lineTo(planePt.x - s * 0.48f, planePt.y + s * 1.12f)
                    lineTo(planePt.x - s * 0.48f, planePt.y + s * 0.96f)
                    lineTo(planePt.x - s * 0.16f, planePt.y + s * 0.72f)
                    lineTo(planePt.x - s * 0.22f, planePt.y + s * 0.24f)
                    lineTo(planePt.x - s * 1.05f, planePt.y + s * 0.48f)
                    lineTo(planePt.x - s * 1.05f, planePt.y + s * 0.24f)
                    lineTo(planePt.x - s * 0.22f, planePt.y - s * 0.32f)
                    close()
                }
                drawPath(jet, color = Color(0xFF0A0F18), style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round))
                drawPath(jet, color = Color(0xFF22E645))
            }

            if (featured != null) {
                val flLabel = featured.altitudeFeet?.let { if (it <= 0) "GND" else "FL${it / 100}" } ?: ""
                val spdLabel = featured.groundSpeedKmh?.let { "${it}km/h" } ?: ""
                val tag = "${featured.iataCode} $flLabel $spdLabel".trim()
                val measured = textMeasurer.measure(
                    tag,
                    style = TextStyle(color = Color(0xFF4ADE80), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                )
                val boxW = measured.size.width + 10.dp.toPx()
                val boxH = measured.size.height + 4.dp.toPx()
                val bx = (planePt.x + 12.dp.toPx()).coerceIn(6f, (size.width - boxW - 6f).coerceAtLeast(6f))
                val by = (planePt.y - boxH / 2f).coerceIn(6f, (size.height - boxH - 6f).coerceAtLeast(6f))
                drawRoundRect(
                    color = Color(0xFF09111E).copy(alpha = 0.86f),
                    topLeft = Offset(bx, by),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(bx + 5.dp.toPx(), by + 2.dp.toPx())
                )
            }
        }

        // Bottom-left FlightAware-style metric / imperial scale bar
        val metersPerPixel = (156543.03392 * cos(Math.toRadians(centerLat))) / 2.0.pow(zoomFloat.toDouble())
        val rawKm = (metersPerPixel * 120.0) / 1000.0
        val scaleKm = when {
            rawKm >= 1200 -> 1000
            rawKm >= 600 -> 500
            rawKm >= 300 -> 250
            rawKm >= 150 -> 100
            rawKm >= 70 -> 50
            rawKm >= 30 -> 25
            else -> 10
        }
        val scaleMi = (scaleKm * 0.621371).roundToInt().coerceAtLeast(5)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF0B1220).copy(alpha = 0.78f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .border(0.75.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(10.dp))
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text(
                    text = "$scaleKm km  |  $scaleMi mi",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(width = 76.dp, height = 3.dp)
                        .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
                )
            }
        }

        // Bottom-right Zoom & Auto-Fit controls (accessible 48.dp touch targets)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MapOverlayControlButton(
                icon = Icons.Outlined.MyLocation,
                contentDescription = "Fit full route",
                onClick = {
                    centerLat = autoCenterLat
                    centerLon = autoCenterLon
                    zoomFloat = autoZoom
                }
            )
            MapOverlayControlButton(
                icon = Icons.Outlined.Remove,
                contentDescription = "Zoom out",
                onClick = { zoomFloat = (zoomFloat - 0.8f).coerceAtLeast(2.0f) }
            )
            MapOverlayControlButton(
                icon = Icons.Outlined.Add,
                contentDescription = "Zoom in",
                onClick = { zoomFloat = (zoomFloat + 0.8f).coerceAtMost(12.0f) }
            )
        }
    }
}

@Composable
private fun MapOverlayControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isLight: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isLight) Color.White.copy(alpha = 0.92f) else Color(0xFF141418).copy(alpha = 0.92f)
    val borderColor = if (isLight) Color.Black.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.22f)
    val fg = if (isLight) Color(0xFF0B0B0D) else Color.White
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .border(0.8.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAirportLabel(
    textMeasurer: TextMeasurer,
    center: Offset,
    code: String,
    bgColor: Color,
    textColor: Color
) {
    drawCircle(color = Color.Black, radius = 4.5.dp.toPx(), center = center)
    drawCircle(color = bgColor, radius = 3.2.dp.toPx(), center = center)

    val measured = textMeasurer.measure(
        code,
        style = TextStyle(color = textColor, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold)
    )
    val padX = 5.dp.toPx()
    val padY = 2.dp.toPx()
    val w = measured.size.width + padX * 2f
    val h = measured.size.height + padY * 2f
    val lx = (center.x - w / 2f).coerceIn(4f, (size.width - w - 4f).coerceAtLeast(4f))
    val ly = (center.y - h - 7.dp.toPx()).coerceIn(4f, (size.height - h - 4f).coerceAtLeast(4f))

    drawRoundRect(
        color = Color(0xFF0A0F18),
        topLeft = Offset(lx - 1f, ly - 1f),
        size = Size(w + 2f, h + 2f),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    drawRoundRect(
        color = bgColor,
        topLeft = Offset(lx, ly),
        size = Size(w, h),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    drawText(measured, topLeft = Offset(lx + padX, ly + padY))
}

private fun createAircraftBitmapDescriptor(): BitmapDescriptor {
    val size = 84
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(bmp)
    val cx = size / 2f
    val cy = size / 2f
    val s = size * 0.36f

    val path = AndroidPath().apply {
        moveTo(cx, cy - s * 1.15f)
        lineTo(cx + s * 0.22f, cy - s * 0.32f)
        lineTo(cx + s * 1.05f, cy + s * 0.24f)
        lineTo(cx + s * 1.05f, cy + s * 0.48f)
        lineTo(cx + s * 0.22f, cy + s * 0.24f)
        lineTo(cx + s * 0.16f, cy + s * 0.72f)
        lineTo(cx + s * 0.48f, cy + s * 0.96f)
        lineTo(cx + s * 0.48f, cy + s * 1.12f)
        lineTo(cx, cy + s * 0.96f)
        lineTo(cx - s * 0.48f, cy + s * 1.12f)
        lineTo(cx - s * 0.48f, cy + s * 0.96f)
        lineTo(cx - s * 0.16f, cy + s * 0.72f)
        lineTo(cx - s * 0.22f, cy + s * 0.24f)
        lineTo(cx - s * 1.05f, cy + s * 0.48f)
        lineTo(cx - s * 1.05f, cy + s * 0.24f)
        lineTo(cx - s * 0.22f, cy - s * 0.32f)
        close()
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 6f
        strokeJoin = Paint.Join.ROUND
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#22E645")
        style = Paint.Style.FILL
    }
    c.drawPath(path, strokePaint)
    c.drawPath(path, fillPaint)
    return BitmapDescriptorFactory.fromBitmap(bmp)
}

private fun createAirportPillDescriptor(
    code: String,
    bgColor: Color,
    textColor: Color
): BitmapDescriptor {
    val bmp = Bitmap.createBitmap(120, 56, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(bmp)
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(
            245,
            (bgColor.red * 255).toInt(),
            (bgColor.green * 255).toInt(),
            (bgColor.blue * 255).toInt()
        )
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    val rect = RectF(10f, 8f, 110f, 48f)
    c.drawRoundRect(rect, 14f, 14f, bgPaint)
    c.drawRoundRect(rect, 14f, 14f, borderPaint)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(
            255,
            (textColor.red * 255).toInt(),
            (textColor.green * 255).toInt(),
            (textColor.blue * 255).toInt()
        )
        textSize = 24f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }
    c.drawText(code.take(4), 60f, 36f, textPaint)
    return BitmapDescriptorFactory.fromBitmap(bmp)
}
