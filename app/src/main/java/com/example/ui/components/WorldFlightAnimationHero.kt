package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Animated around-the-world flight showcase for the App Update screen.
 *
 * Uses a smooth 60fps in-app 3D orthographic globe with real continental landmasses,
 * great-circle routes, glowing contrails, and a banking jet circling international hubs.
 * If a bundled video named `world_flight_update` is placed in `res/raw/`, it automatically
 * plays that video inside the same aerospace cinema frame.
 */
@Composable
fun WorldFlightAnimationHero(
    accentStart: Color,
    accentEnd: Color,
    isDownloading: Boolean,
    downloadProgress: Float,
    statusBadgeLabel: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rawVideoResId = remember(context) {
        val primary = context.resources.getIdentifier("world_flight_update", "raw", context.packageName)
        if (primary != 0) primary
        else context.resources.getIdentifier("app_update_flight", "raw", context.packageName)
    }

    val transition = rememberInfiniteTransition(label = "world_flight_orbit")
    val flightLoop by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isDownloading) 14_000 else 28_000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "global_flight_loop"
    )
    val beaconPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hub_beacon_pulse"
    )

    val totalLegs = GLOBAL_HUBS.size
    val scaled = (flightLoop * totalLegs).coerceIn(0f, totalLegs - 0.0001f)
    val legIndex = scaled.toInt().coerceIn(0, totalLegs - 1)
    val legProgress = scaled - legIndex
    val originHub = GLOBAL_HUBS[legIndex]
    val destHub = GLOBAL_HUBS[(legIndex + 1) % totalLegs]
    val altitudeFeet = (35_000 + (4_000 * sin(legProgress * PI)).toInt())

    val cardShape = RoundedCornerShape(26.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(238.dp)
            .clip(cardShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF10223D),
                        Color(0xFF071020),
                        Color(0xFF03060E)
                    )
                )
            )
            .border(
                width = 1.1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentStart.copy(alpha = 0.58f),
                        Color.White.copy(alpha = 0.18f),
                        accentEnd.copy(alpha = 0.45f)
                    )
                ),
                shape = cardShape
            )
            .semantics {
                contentDescription =
                    "Animated around-the-world flight from ${originHub.code} to ${destHub.code}"
            }
    ) {
        if (rawVideoResId != 0) {
            RawFlightVideoBackdrop(
                rawResId = rawVideoResId,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            WorldFlightGlobeCanvas(
                legIndex = legIndex,
                legProgress = legProgress,
                beaconPulse = beaconPulse,
                accentStart = accentStart,
                accentEnd = accentEnd,
                isDownloading = isDownloading,
                downloadProgress = downloadProgress,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top subtle vignette & aviation HUD header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF030712).copy(alpha = 0.72f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color(0xFF0B1426).copy(alpha = 0.78f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(percent = 50))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF34D399))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.FlightTakeoff,
                        contentDescription = null,
                        tint = accentStart,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${originHub.code} → ${destHub.code}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            fontSize = 11.sp
                        ),
                        color = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(accentStart.copy(alpha = 0.22f))
                        .border(0.75.dp, accentStart.copy(alpha = 0.65f), RoundedCornerShape(percent = 50))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = statusBadgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }

        // Bottom aviation telemetry bar + small WorldPulse badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF030712).copy(alpha = 0.86f)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_worldpulse_logo_1798104223036),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    )
                    Column {
                        Text(
                            text = "${originHub.city} to ${destHub.city}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "Global route · ${altitudeFeet / 1000},000 ft · Mach 0.84",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFFA9BCD8)
                        )
                    }
                }

                Text(
                    text = if (isDownloading && downloadProgress > 0f) {
                        "${(downloadProgress * 100).toInt()}%"
                    } else {
                        "ROUND THE WORLD"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.9.sp
                    ),
                    color = accentStart
                )
            }
        }
    }
}

@Composable
private fun RawFlightVideoBackdrop(
    rawResId: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uri = remember(rawResId, context) {
        Uri.parse("android.resource://${context.packageName}/$rawResId")
    }
    val videoViewHolder = remember { arrayOfNulls<VideoView>(1) }

    DisposableEffect(uri) {
        onDispose {
            runCatching { videoViewHolder[0]?.stopPlayback() }
        }
    }

    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                setVideoURI(uri)
                setOnPreparedListener { mp: MediaPlayer ->
                    mp.isLooping = true
                    mp.setVolume(0f, 0f)
                    mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                    start()
                }
                setOnErrorListener { _, _, _ -> true }
                videoViewHolder[0] = this
            }
        },
        modifier = modifier
    )
}

@Composable
private fun WorldFlightGlobeCanvas(
    legIndex: Int,
    legProgress: Float,
    beaconPulse: Float,
    accentStart: Color,
    accentEnd: Color,
    isDownloading: Boolean,
    downloadProgress: Float,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.53f
        val globeR = (minOf(w, h) * 0.43f).coerceAtLeast(62.dp.toPx())

        // 1. Starfield backdrop
        drawStars(w = w, h = h, twinklePhase = beaconPulse)

        // 2. Compute current aircraft 3D position via spherical linear interpolation (SLERP)
        val originHub = GLOBAL_HUBS[legIndex]
        val destHub = GLOBAL_HUBS[(legIndex + 1) % GLOBAL_HUBS.size]
        val originVec = latLonToVec3(originHub.latDeg, originHub.lonDeg)
        val destVec = latLonToVec3(destHub.latDeg, destHub.lonDeg)
        val planeVec = slerpVec3(originVec, destVec, legProgress)
        val (planeLatRad, planeLonRad) = vec3ToLatLonRad(planeVec)

        // Keep globe camera smoothly locked slightly ahead of the aircraft
        val camLonRad = planeLonRad + 0.16f
        val camLatRad = (planeLatRad * 0.48f + 0.22f).coerceIn(-0.85f, 0.85f)

        // 3. Outer atmospheric halo around the rotating Earth
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentStart.copy(alpha = 0.26f),
                    accentEnd.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = globeR * 1.38f
            ),
            radius = globeR * 1.38f,
            center = Offset(cx, cy)
        )

        // 4. Ocean sphere body
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF194B7A),
                    Color(0xFF0E2C52),
                    Color(0xFF06152B)
                ),
                center = Offset(cx - globeR * 0.30f, cy - globeR * 0.32f),
                radius = globeR * 1.48f
            ),
            radius = globeR,
            center = Offset(cx, cy)
        )

        // 5. Clipped interior: lat/lon grid, 3D continents, hub beacons, and spherical tracks
        val globeClip = Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    left = cx - globeR,
                    top = cy - globeR,
                    right = cx + globeR,
                    bottom = cy + globeR
                )
            )
        }

        clipPath(globeClip) {
            // Subtle latitude & longitude graticules
            drawGraticules(
                cx = cx,
                cy = cy,
                globeR = globeR,
                camLatRad = camLatRad,
                camLonRad = camLonRad
            )

            // 3D orthographic continents rotating with camera
            CONTINENT_POLYGONS.forEach { polygon ->
                drawProjectedContinent(
                    points = polygon,
                    cx = cx,
                    cy = cy,
                    globeR = globeR,
                    camLatRad = camLatRad,
                    camLonRad = camLonRad,
                    fillColor = Color(0xFF1E7B6D).copy(alpha = 0.48f),
                    strokeColor = Color(0xFF5EEAD4).copy(alpha = 0.65f)
                )
            }

            // Day/night terminator shadow rim on lower-right edge of sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        Color(0xFF020612).copy(alpha = 0.56f)
                    ),
                    center = Offset(cx - globeR * 0.28f, cy - globeR * 0.26f),
                    radius = globeR * 1.18f
                ),
                radius = globeR,
                center = Offset(cx, cy)
            )

            // Completed/upcoming global great-circle legs visible on front hemisphere
            GLOBAL_HUBS.indices.forEach { idx ->
                val a = GLOBAL_HUBS[idx]
                val b = GLOBAL_HUBS[(idx + 1) % GLOBAL_HUBS.size]
                val aVec = latLonToVec3(a.latDeg, a.lonDeg)
                val bVec = latLonToVec3(b.latDeg, b.lonDeg)
                val isActiveLeg = idx == legIndex
                if (isActiveLeg) {
                    drawGreatCircleArc(
                        startVec = aVec,
                        endVec = bVec,
                        fromT = 0f,
                        toT = 1f,
                        cx = cx,
                        cy = cy,
                        globeR = globeR,
                        camLatRad = camLatRad,
                        camLonRad = camLonRad,
                        color = Color.White.copy(alpha = 0.28f),
                        strokeWidth = 1.6.dp.toPx(),
                        dashed = true,
                        elevate = true
                    )
                    val trailStart = (legProgress - 0.52f).coerceAtLeast(0f)
                    drawGreatCircleArc(
                        startVec = aVec,
                        endVec = bVec,
                        fromT = trailStart,
                        toT = legProgress,
                        cx = cx,
                        cy = cy,
                        globeR = globeR,
                        camLatRad = camLatRad,
                        camLonRad = camLonRad,
                        color = Color(0xFF34D399),
                        strokeWidth = 3.0.dp.toPx(),
                        dashed = false,
                        elevate = true
                    )
                } else {
                    drawGreatCircleArc(
                        startVec = aVec,
                        endVec = bVec,
                        fromT = 0f,
                        toT = 1f,
                        cx = cx,
                        cy = cy,
                        globeR = globeR,
                        camLatRad = camLatRad,
                        camLonRad = camLonRad,
                        color = accentStart.copy(alpha = 0.22f),
                        strokeWidth = 1.1.dp.toPx(),
                        dashed = false,
                        elevate = false
                    )
                }
            }

            // Airport hub beacons & IATA labels on front hemisphere
            GLOBAL_HUBS.forEachIndexed { idx, hub ->
                val vec = latLonToVec3(hub.latDeg, hub.lonDeg)
                val proj = projectVec3(vec, cx, cy, globeR, camLatRad, camLonRad)
                if (proj.z > 0.08f) {
                    val isEndpoint = idx == legIndex || idx == (legIndex + 1) % GLOBAL_HUBS.size
                    val dotAlpha = ((proj.z - 0.08f) * 2.2f).coerceIn(0.25f, 1f)
                    if (isEndpoint) {
                        val pulseR = (4.dp.toPx() + 8.dp.toPx() * beaconPulse)
                        drawCircle(
                            color = accentStart.copy(alpha = (1f - beaconPulse) * 0.65f * dotAlpha),
                            radius = pulseR,
                            center = proj.offset
                        )
                    }
                    drawCircle(
                        color = if (isEndpoint) Color(0xFFFBBF24).copy(alpha = dotAlpha)
                        else Color.White.copy(alpha = 0.72f * dotAlpha),
                        radius = if (isEndpoint) 3.4.dp.toPx() else 2.2.dp.toPx(),
                        center = proj.offset
                    )
                    if (isEndpoint || proj.z > 0.45f) {
                        drawHubLabel(
                            textMeasurer = textMeasurer,
                            code = hub.code,
                            anchor = proj.offset,
                            alpha = dotAlpha,
                            highlighted = isEndpoint
                        )
                    }
                }
            }
        }

        // 6. Crisp atmospheric Earth rim + optional download progress arc on horizon
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF7DD3FC).copy(alpha = 0.85f),
                    accentStart.copy(alpha = 0.65f),
                    Color(0xFF1E3A8A).copy(alpha = 0.40f)
                )
            ),
            radius = globeR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.6.dp.toPx())
        )

        if (isDownloading && downloadProgress > 0f) {
            drawArc(
                color = Color(0xFF34D399),
                startAngle = -90f,
                sweepAngle = 360f * downloadProgress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(cx - globeR - 5.dp.toPx(), cy - globeR - 5.dp.toPx()),
                size = androidx.compose.ui.geometry.Size((globeR + 5.dp.toPx()) * 2f, (globeR + 5.dp.toPx()) * 2f),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // 7. Animated jet airliner flying along the elevated high-altitude arc
        val altFactor = 1f + 0.085f * sin(legProgress * PI).toFloat()
        val planeProj = projectVec3(
            vec = planeVec,
            cx = cx,
            cy = cy,
            globeR = globeR * altFactor,
            camLatRad = camLatRad,
            camLonRad = camLonRad
        )
        val aheadT = (legProgress + 0.015f).coerceAtMost(1f)
        val behindT = (legProgress - 0.015f).coerceAtLeast(0f)
        val aheadVec = slerpVec3(originVec, destVec, aheadT)
        val behindVec = slerpVec3(originVec, destVec, behindT)
        val aheadProj = projectVec3(aheadVec, cx, cy, globeR * altFactor, camLatRad, camLonRad)
        val behindProj = projectVec3(behindVec, cx, cy, globeR * altFactor, camLatRad, camLonRad)

        val headingDeg = Math.toDegrees(
            atan2(
                (aheadProj.offset.y - behindProj.offset.y).toDouble(),
                (aheadProj.offset.x - behindProj.offset.x).toDouble()
            )
        ).toFloat() + 90f

        drawJetAirliner(
            center = planeProj.offset,
            headingDeg = headingDeg,
            accentGlow = accentStart,
            scalePx = 12.5.dp.toPx()
        )
    }
}

private data class WorldHub(
    val code: String,
    val city: String,
    val latDeg: Float,
    val lonDeg: Float
)

private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class ProjectedPoint(val offset: Offset, val z: Float)

private val GLOBAL_HUBS = listOf(
    WorldHub("SFO", "San Francisco", 37.62f, -122.38f),
    WorldHub("JFK", "New York", 40.64f, -73.78f),
    WorldHub("LHR", "London", 51.47f, -0.45f),
    WorldHub("DXB", "Dubai", 25.25f, 55.36f),
    WorldHub("BLR", "Bengaluru", 13.19f, 77.70f),
    WorldHub("SIN", "Singapore", 1.36f, 103.99f),
    WorldHub("HND", "Tokyo", 35.55f, 139.78f)
)

// Simplified regional continent outlines (latDeg, lonDeg) keeping each block compact so
// orthographic horizon clipping remains crisp with zero cross-globe chords.
private val CONTINENT_POLYGONS: List<List<Pair<Float, Float>>> = listOf(
    // North America
    listOf(
        64f to -162f, 70f to -142f, 66f to -110f, 58f to -78f, 47f to -54f,
        36f to -75f, 25f to -80f, 29f to -95f, 19f to -96f, 14f to -87f,
        21f to -105f, 32f to -117f, 48f to -125f, 59f to -140f
    ),
    // Greenland
    listOf(
        78f to -68f, 82f to -30f, 74f to -20f, 61f to -44f, 67f to -54f
    ),
    // South America
    listOf(
        11f to -74f, 10f to -61f, -5f to -35f, -22f to -41f, -38f to -58f,
        -53f to -69f, -45f to -74f, -18f to -71f, -4f to -81f
    ),
    // Europe
    listOf(
        37f to -9f, 43f to -8f, 50f to -5f, 58f to -6f, 62f to 5f,
        70f to 22f, 68f to 40f, 55f to 40f, 45f to 36f, 41f to 29f,
        38f to 23f, 41f to 14f, 43f to 5f, 36f to -5f
    ),
    // Africa
    listOf(
        35f to -6f, 37f to 10f, 31f to 32f, 12f to 44f, 11f to 51f,
        -5f to 40f, -24f to 35f, -34f to 20f, -22f to 14f, -5f to 11f,
        5f to 3f, 14f to -17f, 27f to -13f
    ),
    // Middle East & South Asia (including India)
    listOf(
        38f to 27f, 42f to 48f, 44f to 68f, 35f to 78f, 28f to 88f,
        22f to 91f, 15f to 80f, 8f to 77f, 21f to 69f, 25f to 58f,
        14f to 48f, 13f to 43f, 29f to 34f
    ),
    // East & Southeast Asia
    listOf(
        52f to 88f, 64f to 112f, 66f to 142f, 54f to 140f, 40f to 129f,
        31f to 122f, 22f to 114f, 10f to 106f, 2f to 103f, 16f to 96f,
        25f to 92f, 36f to 95f
    ),
    // Japan
    listOf(
        44f to 142f, 41f to 141f, 35f to 140f, 32f to 131f, 36f to 136f
    ),
    // Australia
    listOf(
        -12f to 131f, -12f to 142f, -25f to 153f, -38f to 148f, -35f to 135f,
        -32f to 116f, -21f to 114f
    )
)

private fun latLonToVec3(latDeg: Float, lonDeg: Float): Vec3 {
    val lat = Math.toRadians(latDeg.toDouble())
    val lon = Math.toRadians(lonDeg.toDouble())
    val cosLat = cos(lat)
    return Vec3(
        x = (cosLat * sin(lon)).toFloat(),
        y = sin(lat).toFloat(),
        z = (cosLat * cos(lon)).toFloat()
    )
}

private fun vec3ToLatLonRad(v: Vec3): Pair<Float, Float> {
    val len = sqrt(v.x * v.x + v.y * v.y + v.z * v.z).coerceAtLeast(1e-5f)
    val lat = asin((v.y / len).coerceIn(-1f, 1f))
    val lon = atan2(v.x, v.z)
    return lat to lon
}

private fun slerpVec3(a: Vec3, b: Vec3, t: Float): Vec3 {
    val dot = (a.x * b.x + a.y * b.y + a.z * b.z).coerceIn(-1f, 1f)
    val omega = acos(dot)
    if (omega < 0.001f) {
        return Vec3(
            x = a.x + (b.x - a.x) * t,
            y = a.y + (b.y - a.y) * t,
            z = a.z + (b.z - a.z) * t
        )
    }
    val sinOmega = sin(omega)
    val s0 = sin((1f - t) * omega) / sinOmega
    val s1 = sin(t * omega) / sinOmega
    return Vec3(
        x = a.x * s0 + b.x * s1,
        y = a.y * s0 + b.y * s1,
        z = a.z * s0 + b.z * s1
    )
}

private fun projectVec3(
    vec: Vec3,
    cx: Float,
    cy: Float,
    globeR: Float,
    camLatRad: Float,
    camLonRad: Float
): ProjectedPoint {
    // Rotate around Y axis by -camLonRad
    val cosLon = cos(-camLonRad)
    val sinLon = sin(-camLonRad)
    val x1 = vec.x * cosLon + vec.z * sinLon
    val y1 = vec.y
    val z1 = -vec.x * sinLon + vec.z * cosLon

    // Rotate around X axis by camLatRad (pitch)
    val cosLat = cos(camLatRad)
    val sinLat = sin(camLatRad)
    val y2 = y1 * cosLat - z1 * sinLat
    val z2 = y1 * sinLat + z1 * cosLat

    return ProjectedPoint(
        offset = Offset(cx + globeR * x1, cy - globeR * y2),
        z = z2
    )
}

private fun DrawScope.drawStars(w: Float, h: Float, twinklePhase: Float) {
    val starSeeds = listOf(
        0.07f to 0.14f, 0.15f to 0.31f, 0.11f to 0.72f, 0.22f to 0.19f,
        0.29f to 0.84f, 0.37f to 0.12f, 0.44f to 0.89f, 0.59f to 0.11f,
        0.68f to 0.22f, 0.76f to 0.81f, 0.83f to 0.16f, 0.89f to 0.45f,
        0.92f to 0.69f, 0.05f to 0.51f, 0.19f to 0.58f, 0.81f to 0.62f
    )
    starSeeds.forEachIndexed { idx, (sx, sy) ->
        val twinkle = 0.4f + 0.6f * ((sin((twinklePhase * 2f * PI + idx * 0.9f)).toFloat() + 1f) * 0.5f)
        drawCircle(
            color = Color.White.copy(alpha = 0.45f * twinkle),
            radius = if (idx % 3 == 0) 1.5.dp.toPx() else 0.9.dp.toPx(),
            center = Offset(w * sx, h * sy)
        )
    }
}

private fun DrawScope.drawGraticules(
    cx: Float,
    cy: Float,
    globeR: Float,
    camLatRad: Float,
    camLonRad: Float
) {
    val gridColor = Color(0xFF7DD3FC).copy(alpha = 0.13f)
    val stroke = 0.75.dp.toPx()

    // Parallels of latitude
    for (lat in listOf(-60, -30, 0, 30, 60)) {
        val path = Path()
        var started = false
        for (lon in -180..180 step 10) {
            val pt = projectVec3(latLonToVec3(lat.toFloat(), lon.toFloat()), cx, cy, globeR, camLatRad, camLonRad)
            if (pt.z > 0f) {
                if (!started) {
                    path.moveTo(pt.offset.x, pt.offset.y)
                    started = true
                } else {
                    path.lineTo(pt.offset.x, pt.offset.y)
                }
            } else {
                started = false
            }
        }
        drawPath(path, color = gridColor, style = Stroke(width = stroke))
    }

    // Meridians of longitude
    for (lon in -150..180 step 30) {
        val path = Path()
        var started = false
        for (lat in -85..85 step 8) {
            val pt = projectVec3(latLonToVec3(lat.toFloat(), lon.toFloat()), cx, cy, globeR, camLatRad, camLonRad)
            if (pt.z > 0f) {
                if (!started) {
                    path.moveTo(pt.offset.x, pt.offset.y)
                    started = true
                } else {
                    path.lineTo(pt.offset.x, pt.offset.y)
                }
            } else {
                started = false
            }
        }
        drawPath(path, color = gridColor, style = Stroke(width = stroke))
    }
}

private fun DrawScope.drawProjectedContinent(
    points: List<Pair<Float, Float>>,
    cx: Float,
    cy: Float,
    globeR: Float,
    camLatRad: Float,
    camLonRad: Float,
    fillColor: Color,
    strokeColor: Color
) {
    val projected = points.map { (lat, lon) ->
        projectVec3(latLonToVec3(lat, lon), cx, cy, globeR, camLatRad, camLonRad)
    }
    if (projected.none { it.z > 0.03f }) return

    val clamped = projected.map { pt ->
        if (pt.z >= 0f) {
            pt.offset
        } else {
            val dx = pt.offset.x - cx
            val dy = pt.offset.y - cy
            val dist = hypot(dx, dy).coerceAtLeast(1e-3f)
            Offset(cx + (dx / dist) * globeR * 1.01f, cy + (dy / dist) * globeR * 1.01f)
        }
    }

    val path = Path().apply {
        clamped.forEachIndexed { index, offset ->
            if (index == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
        }
        close()
    }
    drawPath(path = path, color = fillColor)
    drawPath(
        path = path,
        color = strokeColor,
        style = Stroke(width = 1.0.dp.toPx(), join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawGreatCircleArc(
    startVec: Vec3,
    endVec: Vec3,
    fromT: Float,
    toT: Float,
    cx: Float,
    cy: Float,
    globeR: Float,
    camLatRad: Float,
    camLonRad: Float,
    color: Color,
    strokeWidth: Float,
    dashed: Boolean,
    elevate: Boolean
) {
    val steps = 28
    val path = Path()
    var started = false
    for (i in 0..steps) {
        val t = fromT + (toT - fromT) * (i / steps.toFloat())
        val v = slerpVec3(startVec, endVec, t)
        val alt = if (elevate) 1f + 0.085f * sin(t * PI).toFloat() else 1.005f
        val pt = projectVec3(v, cx, cy, globeR * alt, camLatRad, camLonRad)
        if (pt.z > -0.04f) {
            if (!started) {
                path.moveTo(pt.offset.x, pt.offset.y)
                started = true
            } else {
                path.lineTo(pt.offset.x, pt.offset.y)
            }
        } else {
            started = false
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(10f, 9f), 0f) else null
        )
    )
}

private fun DrawScope.drawHubLabel(
    textMeasurer: TextMeasurer,
    code: String,
    anchor: Offset,
    alpha: Float,
    highlighted: Boolean
) {
    val layout = textMeasurer.measure(
        text = code,
        style = TextStyle(
            color = if (highlighted) Color(0xFFFEF08A).copy(alpha = alpha) else Color.White.copy(alpha = 0.78f * alpha),
            fontSize = if (highlighted) 10.5.sp else 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    )
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(anchor.x + 5.dp.toPx(), anchor.y - layout.size.height / 2f)
    )
}

private fun DrawScope.drawJetAirliner(
    center: Offset,
    headingDeg: Float,
    accentGlow: Color,
    scalePx: Float
) {
    // Jet glow aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.52f),
                accentGlow.copy(alpha = 0.34f),
                Color.Transparent
            ),
            center = center,
            radius = scalePx * 1.9f
        ),
        radius = scalePx * 1.9f,
        center = center
    )

    rotate(degrees = headingDeg, pivot = center) {
        val jetPath = Path().apply {
            // Nose tip (top)
            moveTo(center.x, center.y - scalePx * 1.05f)
            // Right fuselage -> swept main wing
            lineTo(center.x + scalePx * 0.16f, center.y - scalePx * 0.25f)
            lineTo(center.x + scalePx * 0.98f, center.y + scalePx * 0.22f)
            lineTo(center.x + scalePx * 0.98f, center.y + scalePx * 0.42f)
            lineTo(center.x + scalePx * 0.18f, center.y + scalePx * 0.18f)
            // Right aft fuselage -> tailplane
            lineTo(center.x + scalePx * 0.13f, center.y + scalePx * 0.68f)
            lineTo(center.x + scalePx * 0.44f, center.y + scalePx * 0.95f)
            lineTo(center.x + scalePx * 0.44f, center.y + scalePx * 1.06f)
            lineTo(center.x, center.y + scalePx * 0.90f)
            // Left tailplane -> aft fuselage
            lineTo(center.x - scalePx * 0.44f, center.y + scalePx * 1.06f)
            lineTo(center.x - scalePx * 0.44f, center.y + scalePx * 0.95f)
            lineTo(center.x - scalePx * 0.13f, center.y + scalePx * 0.68f)
            // Left main wing -> nose
            lineTo(center.x - scalePx * 0.18f, center.y + scalePx * 0.18f)
            lineTo(center.x - scalePx * 0.98f, center.y + scalePx * 0.42f)
            lineTo(center.x - scalePx * 0.98f, center.y + scalePx * 0.22f)
            lineTo(center.x - scalePx * 0.16f, center.y - scalePx * 0.25f)
            close()
        }
        // Subtle drop shadow
        drawPath(
            path = jetPath,
            color = Color.Black.copy(alpha = 0.45f),
            style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round)
        )
        drawPath(path = jetPath, color = Color.White)
    }
}
