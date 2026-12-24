package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.remote.AirportMeta
import com.example.data.remote.LiveAircraftFlight
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

private data class GeoPoint(val lat: Double, val lon: Double)

private data class MapViewport(
    val minLon: Double,
    val maxLon: Double,
    val minMercY: Double,
    val maxMercY: Double
) {
    fun project(lat: Double, lon: Double, width: Float, height: Float, pad: Float): Offset {
        val usableW = (width - pad * 2f).coerceAtLeast(1f)
        val usableH = (height - pad * 2f).coerceAtLeast(1f)
        val dLon = (maxLon - minLon).coerceAtLeast(0.05)
        val dY = (maxMercY - minMercY).coerceAtLeast(0.001)
        val nx = ((lon - minLon) / dLon).toFloat().coerceIn(-0.2f, 1.2f)
        val ny = ((maxMercY - mercatorY(lat)) / dY).toFloat().coerceIn(-0.2f, 1.2f)
        return Offset(pad + nx * usableW, pad + ny * usableH)
    }
}

private fun mercatorY(lat: Double): Double {
    val clamped = lat.coerceIn(-80.0, 80.0)
    val rad = Math.toRadians(clamped)
    return ln(tan(PI / 4.0 + rad / 2.0))
}

private fun buildViewport(
    points: List<GeoPoint>,
    aspectRatio: Float
): MapViewport {
    val rawMinLat = points.minOf { it.lat }
    val rawMaxLat = points.maxOf { it.lat }
    val rawMinLon = points.minOf { it.lon }
    val rawMaxLon = points.maxOf { it.lon }

    val latSpan = max(rawMaxLat - rawMinLat, 2.2)
    val lonSpan = max(rawMaxLon - rawMinLon, 3.0)

    var minLat = (rawMinLat - latSpan * 0.28).coerceAtLeast(-75.0)
    var maxLat = (rawMaxLat + latSpan * 0.28).coerceAtMost(75.0)
    var minLon = rawMinLon - lonSpan * 0.26
    var maxLon = rawMaxLon + lonSpan * 0.26

    var minY = mercatorY(minLat)
    var maxY = mercatorY(maxLat)
    val curLonSpan = maxLon - minLon
    val curYSpan = maxY - minY
    // Maintain uniform scale so coastlines & bearings never distort
    val safeAspect = aspectRatio.coerceIn(0.8f, 3.5f).toDouble()
    val lonPerY = Math.toDegrees(1.0)
    val widthInRad = Math.toRadians(curLonSpan)
    if (widthInRad / curYSpan.coerceAtLeast(0.001) < safeAspect) {
        val targetLon = Math.toDegrees(curYSpan * safeAspect)
        val centerLon = (minLon + maxLon) / 2.0
        minLon = centerLon - targetLon / 2.0
        maxLon = centerLon + targetLon / 2.0
    } else {
        val targetY = (widthInRad / safeAspect).coerceAtLeast(0.02)
        val centerY = (minY + maxY) / 2.0
        minY = centerY - targetY / 2.0
        maxY = centerY + targetY / 2.0
    }
    return MapViewport(minLon, maxLon, minY, maxY)
}

/**
 * Samples true spherical great-circle intermediate points between two lat/lon coordinates.
 */
private fun sampleGreatCircle(
    lat1Deg: Double,
    lon1Deg: Double,
    lat2Deg: Double,
    lon2Deg: Double,
    steps: Int = 40
): List<GeoPoint> {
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
        return listOf(GeoPoint(lat1Deg, lon1Deg), GeoPoint(lat2Deg, lon2Deg))
    }
    val sinOmega = sin(omega)
    return (0..steps).map { i ->
        val f = i.toDouble() / steps
        val a = sin((1.0 - f) * omega) / sinOmega
        val b = sin(f * omega) / sinOmega
        val x = a * x1 + b * x2
        val y = a * y1 + b * y2
        val z = a * z1 + b * z2
        GeoPoint(
            lat = Math.toDegrees(atan2(z, sqrt(x * x + y * y))),
            lon = Math.toDegrees(atan2(y, x))
        )
    }
}

private fun bearingDegrees(lat1Deg: Double, lon1Deg: Double, lat2Deg: Double, lon2Deg: Double): Float {
    val lat1 = Math.toRadians(lat1Deg)
    val lat2 = Math.toRadians(lat2Deg)
    val dLon = Math.toRadians(lon2Deg - lon1Deg)
    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
}

/**
 * Compact offline coastline polygons (India, Sri Lanka, Arabian Peninsula, SE Asia, Europe, North America, Australia)
 * so the real coordinate-projected flight map looks sharp and geographic with zero API keys or external tiles.
 */
private val coastlinePolygons: List<List<GeoPoint>> = listOf(
    // India & South Asia
    listOf(
        GeoPoint(8.08, 77.55), GeoPoint(9.9, 76.2), GeoPoint(12.9, 74.8), GeoPoint(15.5, 73.8),
        GeoPoint(19.1, 72.8), GeoPoint(21.6, 69.6), GeoPoint(23.7, 68.5), GeoPoint(25.2, 66.5),
        GeoPoint(28.5, 70.5), GeoPoint(32.5, 74.5), GeoPoint(34.5, 77.0), GeoPoint(31.0, 81.5),
        GeoPoint(27.5, 88.2), GeoPoint(26.5, 93.0), GeoPoint(22.2, 91.8), GeoPoint(21.5, 88.2),
        GeoPoint(19.8, 85.9), GeoPoint(16.9, 82.3), GeoPoint(13.1, 80.3), GeoPoint(10.3, 79.8),
        GeoPoint(8.08, 77.55)
    ),
    // Sri Lanka
    listOf(
        GeoPoint(9.8, 80.0), GeoPoint(8.5, 81.2), GeoPoint(6.0, 80.6), GeoPoint(6.9, 79.8),
        GeoPoint(9.0, 79.7), GeoPoint(9.8, 80.0)
    ),
    // Arabian Peninsula / Gulf
    listOf(
        GeoPoint(29.0, 48.0), GeoPoint(25.3, 55.4), GeoPoint(22.6, 59.8), GeoPoint(16.8, 53.5),
        GeoPoint(12.7, 45.0), GeoPoint(15.5, 42.5), GeoPoint(21.5, 39.2), GeoPoint(28.5, 34.8),
        GeoPoint(30.5, 37.5), GeoPoint(30.0, 46.0), GeoPoint(29.0, 48.0)
    ),
    // SE Asia / Malay Peninsula
    listOf(
        GeoPoint(21.5, 92.2), GeoPoint(16.5, 97.5), GeoPoint(13.5, 100.6), GeoPoint(10.0, 99.1),
        GeoPoint(5.4, 100.3), GeoPoint(1.3, 103.8), GeoPoint(5.5, 103.4), GeoPoint(10.5, 104.5),
        GeoPoint(10.8, 109.2), GeoPoint(16.0, 108.2), GeoPoint(20.8, 106.8), GeoPoint(21.5, 92.2)
    ),
    // East Asia / China & Japan
    listOf(
        GeoPoint(21.5, 108.0), GeoPoint(22.3, 114.2), GeoPoint(25.5, 119.5), GeoPoint(31.2, 121.8),
        GeoPoint(35.5, 120.5), GeoPoint(39.0, 118.0), GeoPoint(40.5, 124.5), GeoPoint(35.1, 129.0),
        GeoPoint(41.0, 128.0), GeoPoint(46.0, 134.0), GeoPoint(50.0, 120.0), GeoPoint(42.0, 96.0),
        GeoPoint(28.0, 96.0), GeoPoint(21.5, 108.0)
    ),
    // Continental Europe & UK
    listOf(
        GeoPoint(36.0, -9.0), GeoPoint(43.5, -8.8), GeoPoint(48.3, -4.5), GeoPoint(51.0, 2.0),
        GeoPoint(54.0, 8.8), GeoPoint(57.8, 10.6), GeoPoint(59.5, 18.0), GeoPoint(60.5, 25.0),
        GeoPoint(54.0, 20.0), GeoPoint(46.0, 14.0), GeoPoint(41.0, 17.0), GeoPoint(38.0, 23.8),
        GeoPoint(41.0, 29.0), GeoPoint(36.8, 15.0), GeoPoint(43.0, 5.0), GeoPoint(36.0, -5.6),
        GeoPoint(36.0, -9.0)
    ),
    listOf(
        GeoPoint(50.2, -5.2), GeoPoint(52.5, -4.5), GeoPoint(55.5, -5.5), GeoPoint(58.5, -3.5),
        GeoPoint(55.0, -1.5), GeoPoint(52.5, 1.8), GeoPoint(50.8, -0.5), GeoPoint(50.2, -5.2)
    ),
    // North America (West Coast, Mexico, US, Canada)
    listOf(
        GeoPoint(60.0, -140.0), GeoPoint(54.0, -130.0), GeoPoint(48.4, -124.7), GeoPoint(40.5, -124.4),
        GeoPoint(37.6, -122.5), GeoPoint(34.0, -118.5), GeoPoint(32.5, -117.1), GeoPoint(23.0, -110.0),
        GeoPoint(20.6, -105.3), GeoPoint(16.0, -95.0), GeoPoint(21.0, -87.0), GeoPoint(26.0, -97.0),
        GeoPoint(29.5, -89.0), GeoPoint(25.2, -80.2), GeoPoint(35.0, -75.5), GeoPoint(40.7, -74.0),
        GeoPoint(43.5, -70.0), GeoPoint(47.0, -64.0), GeoPoint(55.0, -60.0), GeoPoint(60.0, -140.0)
    ),
    // Australia
    listOf(
        GeoPoint(-12.5, 130.8), GeoPoint(-11.0, 142.5), GeoPoint(-20.0, 149.0), GeoPoint(-27.5, 153.4),
        GeoPoint(-34.0, 151.2), GeoPoint(-38.0, 145.0), GeoPoint(-35.0, 136.0), GeoPoint(-32.0, 115.8),
        GeoPoint(-22.0, 114.0), GeoPoint(-12.5, 130.8)
    ),
    // Africa (North & East edge)
    listOf(
        GeoPoint(35.8, -6.0), GeoPoint(37.0, 10.0), GeoPoint(31.5, 32.3), GeoPoint(22.0, 36.9),
        GeoPoint(11.8, 51.2), GeoPoint(-1.0, 41.0), GeoPoint(-16.0, 40.0), GeoPoint(-34.0, 25.0),
        GeoPoint(-34.0, 18.4), GeoPoint(-17.0, 11.8), GeoPoint(4.0, 9.0), GeoPoint(14.5, -17.5),
        GeoPoint(35.8, -6.0)
    )
)

@Composable
fun FlightRouteMapViewport(
    airport: AirportMeta,
    featured: LiveAircraftFlight?,
    totalLiveCount: Int,
    isRefreshing: Boolean,
    hasCustomWallpaper: Boolean,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "live_plane_pulse")
    val pulseProgress by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring"
    )

    val route = featured?.route
    val hasRouteCoords = route?.hasCoordinates == true
    val progress = remember(featured) { featured?.routeProgress() }

    val originLat = if (hasRouteCoords) route!!.originLat!! else airport.lat
    val originLon = if (hasRouteCoords) route!!.originLon!! else airport.lon
    val originLabel = if (hasRouteCoords) route!!.originIata else airport.iata
    val originCity = if (hasRouteCoords) route!!.originCity else airport.city

    val destLat = if (hasRouteCoords) route!!.destinationLat!! else (featured?.latitude ?: airport.lat + 2.0)
    val destLon = if (hasRouteCoords) route!!.destinationLon!! else (featured?.longitude ?: airport.lon + 2.5)
    val destLabel = if (hasRouteCoords) route!!.destinationIata else (featured?.iataCode ?: "RADAR")

    val planeLat = featured?.latitude
    val planeLon = featured?.longitude

    val boundsPoints = remember(originLat, originLon, destLat, destLon, planeLat, planeLon) {
        buildList {
            add(GeoPoint(originLat, originLon))
            add(GeoPoint(destLat, destLon))
            if (planeLat != null && planeLon != null) {
                add(GeoPoint(planeLat, planeLon))
            }
        }
    }

    val gcSamples = remember(originLat, originLon, destLat, destLon, hasRouteCoords) {
        if (hasRouteCoords) sampleGreatCircle(originLat, originLon, destLat, destLon, steps = 48)
        else emptyList()
    }

    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val wPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val hPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val padPx = with(density) { 38.dp.toPx() }

        val viewport = remember(boundsPoints, wPx, hPx) {
            buildViewport(boundsPoints, aspectRatio = wPx / hPx)
        }

        val originPt = viewport.project(originLat, originLon, wPx, hPx, padPx)
        val destPt = viewport.project(destLat, destLon, wPx, hPx, padPx)
        val planePt = if (planeLat != null && planeLon != null) {
            viewport.project(planeLat, planeLon, wPx, hPx, padPx)
        } else {
            originPt
        }

        val headingDeg = remember(featured, originLat, originLon, destLat, destLon, hasRouteCoords) {
            featured?.headingDeg?.toFloat()
                ?: if (hasRouteCoords) bearingDegrees(originLat, originLon, destLat, destLon)
                else 45f
        }

        if (!hasCustomWallpaper) {
            Image(
                painter = painterResource(id = R.drawable.img_globe_dark_1798103776431),
                contentDescription = "Live radar backdrop",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFF060B16).copy(alpha = 0.62f),
                            0.65f to Color(0xFF060B16).copy(alpha = 0.48f),
                            1.0f to Color(0xFF0A0F18).copy(alpha = 0.80f)
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFF060B16).copy(alpha = 0.46f),
                            0.60f to Color(0xFF060B16).copy(alpha = 0.36f),
                            1.0f to Color(0xFF080C14).copy(alpha = 0.60f)
                        )
                    )
            )
        }

        // Real geo-projected map canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle lat/lon graticule lines
            val gridColor = Color.White.copy(alpha = 0.08f)
            val latStep = when {
                (viewport.maxMercY - viewport.minMercY) > 0.7 -> 10.0
                (viewport.maxMercY - viewport.minMercY) > 0.25 -> 5.0
                else -> 2.0
            }
            val startLon = (kotlin.math.floor(viewport.minLon / latStep) * latStep)
            var lon = startLon
            while (lon <= viewport.maxLon) {
                val x = viewport.project(0.0, lon, size.width, size.height, padPx).x
                if (x in 0f..size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                }
                lon += latStep
            }

            // Simplified real coastlines projected to exact viewport coordinates
            coastlinePolygons.forEach { poly ->
                val p = Path()
                var anyVisible = false
                poly.forEachIndexed { idx, geo ->
                    val pt = viewport.project(geo.lat, geo.lon, size.width, size.height, padPx)
                    if (pt.x in -100f..(size.width + 100f) && pt.y in -100f..(size.height + 100f)) {
                        anyVisible = true
                    }
                    if (idx == 0) p.moveTo(pt.x, pt.y) else p.lineTo(pt.x, pt.y)
                }
                if (anyVisible) {
                    p.close()
                    drawPath(p, color = Color(0xFF1F334F).copy(alpha = 0.38f), style = Fill)
                    drawPath(p, color = Color(0xFF6BA6D8).copy(alpha = 0.30f), style = Stroke(width = 1.dp.toPx()))
                }
            }

            // Exact great-circle route arc (Departure -> Arrival)
            if (gcSamples.size >= 2) {
                val fullPath = Path()
                gcSamples.forEachIndexed { idx, geo ->
                    val pt = viewport.project(geo.lat, geo.lon, size.width, size.height, padPx)
                    if (idx == 0) fullPath.moveTo(pt.x, pt.y) else fullPath.lineTo(pt.x, pt.y)
                }
                drawPath(
                    path = fullPath,
                    color = Color.White.copy(alpha = 0.30f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                )

                // Completed leg from Departure -> Live aircraft exact progress
                val flownFrac = (progress?.fraction ?: 0.5f).coerceIn(0.02f, 1f)
                val splitIdx = max(1, (gcSamples.lastIndex * flownFrac).roundToInt())
                val activePath = Path()
                for (i in 0..splitIdx.coerceAtMost(gcSamples.lastIndex)) {
                    val geo = gcSamples[i]
                    val pt = viewport.project(geo.lat, geo.lon, size.width, size.height, padPx)
                    if (i == 0) activePath.moveTo(pt.x, pt.y) else activePath.lineTo(pt.x, pt.y)
                }
                drawPath(
                    path = activePath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF34C759), Color(0xFF5AC8FA), Color.White),
                        start = originPt,
                        end = planePt
                    ),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            } else if (planeLat != null && planeLon != null) {
                // No route yet: link exact detected airport -> live aircraft position
                drawLine(
                    color = Color(0xFF5AC8FA).copy(alpha = 0.50f),
                    start = originPt,
                    end = planePt,
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )
            }

            // Origin & destination anchor dots
            drawCircle(color = Color(0xFF34C759).copy(alpha = 0.40f), radius = 8.dp.toPx(), center = originPt)
            drawCircle(color = Color(0xFF34C759), radius = 4.dp.toPx(), center = originPt)

            if (hasRouteCoords) {
                drawCircle(color = Color(0xFF5AC8FA).copy(alpha = 0.40f), radius = 8.dp.toPx(), center = destPt)
                drawCircle(color = Color.White, radius = 4.dp.toPx(), center = destPt)
            }

            // Live pulsing aircraft radar ring & directional plane silhouette at EXACT plane coordinates
            if (planeLat != null && planeLon != null) {
                drawCircle(
                    color = Color(0xFF5AC8FA).copy(alpha = (1f - pulseProgress) * 0.55f),
                    radius = (6f + pulseProgress * 18f).dp.toPx(),
                    center = planePt
                )
                drawCircle(
                    color = Color(0xFF0A1424).copy(alpha = 0.85f),
                    radius = 9.dp.toPx(),
                    center = planePt
                )
                rotate(degrees = headingDeg, pivot = planePt) {
                    val s = 6.8.dp.toPx()
                    val jet = Path().apply {
                        moveTo(planePt.x, planePt.y - s * 1.25f) // nose
                        lineTo(planePt.x + s * 0.25f, planePt.y - s * 0.2f)
                        lineTo(planePt.x + s * 1.15f, planePt.y + s * 0.45f) // right wing
                        lineTo(planePt.x + s * 0.22f, planePt.y + s * 0.35f)
                        lineTo(planePt.x + s * 0.20f, planePt.y + s * 0.95f)
                        lineTo(planePt.x + s * 0.52f, planePt.y + s * 1.18f) // right tail
                        lineTo(planePt.x, planePt.y + s * 1.02f)
                        lineTo(planePt.x - s * 0.52f, planePt.y + s * 1.18f) // left tail
                        lineTo(planePt.x - s * 0.20f, planePt.y + s * 0.95f)
                        lineTo(planePt.x - s * 0.22f, planePt.y + s * 0.35f)
                        lineTo(planePt.x - s * 1.15f, planePt.y + s * 0.45f) // left wing
                        lineTo(planePt.x - s * 0.25f, planePt.y - s * 0.2f)
                        close()
                    }
                    drawPath(jet, color = Color.White, style = Fill)
                }
            }
        }

        // Top-left live status badge
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = Color(0xFF0B1220).copy(alpha = 0.80f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .border(
                    0.75.dp,
                    (if (totalLiveCount > 0) Color(0xFF34C759) else Color(0xFFFF9F0A)).copy(alpha = 0.55f),
                    RoundedCornerShape(percent = 50)
                )
        ) {
            Text(
                text = if (totalLiveCount > 0) {
                    if (progress != null && hasRouteCoords) "● LIVE · ${progress.percent}% route"
                    else "● LIVE · $totalLiveCount nearby"
                } else if (isRefreshing) "● SCANNING…" else "● NO SIGNAL",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                color = if (totalLiveCount > 0) Color(0xFF5AF28B) else Color(0xFFFFC166),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        // Origin airport pill clamped to viewport at exact projected departure point
        val oOffsetX = (originPt.x - with(density) { 28.dp.toPx() }).coerceIn(8f, wPx - with(density) { 78.dp.toPx() })
        val oOffsetY = (originPt.y + with(density) { 8.dp.toPx() }).coerceIn(with(density) { 42.dp.toPx() }, hPx - with(density) { 42.dp.toPx() })
        Column(
            modifier = Modifier.offset { IntOffset(oOffsetX.roundToInt(), oOffsetY.roundToInt()) }
        ) {
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFF0E1420).copy(alpha = 0.90f),
                modifier = Modifier.border(0.75.dp, Color(0xFF34C759).copy(alpha = 0.60f), RoundedCornerShape(percent = 50))
            ) {
                Text(
                    text = originLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
            Text(
                text = originCity,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(start = 4.dp, top = 1.dp)
            )
        }

        // Destination pill clamped to viewport at exact projected arrival point (avoid overlapping origin)
        if (abs(destPt.x - originPt.x) > 48f || abs(destPt.y - originPt.y) > 42f) {
            val dOffsetX = (destPt.x - with(density) { 28.dp.toPx() }).coerceIn(8f, wPx - with(density) { 78.dp.toPx() })
            val dOffsetY = (destPt.y - with(density) { 30.dp.toPx() }).coerceIn(with(density) { 38.dp.toPx() }, hPx - with(density) { 36.dp.toPx() })
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFF0E1420).copy(alpha = 0.90f),
                modifier = Modifier
                    .offset { IntOffset(dOffsetX.roundToInt(), dOffsetY.roundToInt()) }
                    .border(0.75.dp, Color(0xFF5AC8FA).copy(alpha = 0.60f), RoundedCornerShape(percent = 50))
            ) {
                Text(
                    text = destLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}
