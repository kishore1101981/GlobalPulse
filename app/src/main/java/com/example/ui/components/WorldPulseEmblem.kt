package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Circular WorldPulse emblem used in the app update screen and launch visuals.
 * Renders a crisp glass globe with latitude/longitude arcs, a glowing sweeping
 * flight path, and an optional subtle radar pulse beacon.
 */
@Composable
fun WorldPulseEmblem(
    modifier: Modifier = Modifier,
    accentStart: Color = MaterialTheme.colorScheme.primary,
    accentEnd: Color = MaterialTheme.colorScheme.secondary,
    animatePulse: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "worldpulse_emblem")
    val pulseProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (animatePulse) 1f else 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring"
    )
    val beaconPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (animatePulse) 1f else 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flight_beacon"
    )

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accentStart.copy(alpha = 0.24f),
                        Color(0xFF0A1224),
                        Color(0xFF050811)
                    )
                )
            )
            .border(
                width = 1.25.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f),
                        accentStart.copy(alpha = 0.35f),
                        accentEnd.copy(alpha = 0.22f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val globeR = size.minDimension * 0.33f
            val strokeThin = (size.minDimension * 0.018f).coerceAtLeast(1.dp.toPx())
            val strokeArc = (size.minDimension * 0.032f).coerceAtLeast(1.8.dp.toPx())

            // Subtle radar pulse wave expanding outside globe core
            if (animatePulse) {
                val pR = globeR + (size.minDimension * 0.14f) * pulseProgress
                val pAlpha = (1f - pulseProgress) * 0.42f
                drawCircle(
                    color = accentStart.copy(alpha = pAlpha),
                    radius = pR,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeThin)
                )
            }

            // Globe translucent fill glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentStart.copy(alpha = 0.34f),
                        accentEnd.copy(alpha = 0.16f),
                        Color(0xFF081226).copy(alpha = 0.72f)
                    ),
                    center = Offset(cx - globeR * 0.28f, cy - globeR * 0.28f),
                    radius = globeR * 1.55f
                ),
                radius = globeR,
                center = Offset(cx, cy)
            )

            // Globe outer horizon rim
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        accentStart.copy(alpha = 0.9f),
                        accentEnd.copy(alpha = 0.7f)
                    )
                ),
                radius = globeR,
                center = Offset(cx, cy),
                style = Stroke(width = strokeThin * 1.15f)
            )

            // Longitude meridian ellipses
            drawOval(
                color = Color.White.copy(alpha = 0.32f),
                topLeft = Offset(cx - globeR * 0.46f, cy - globeR),
                size = Size(globeR * 0.92f, globeR * 2f),
                style = Stroke(width = strokeThin * 0.85f)
            )
            // Equator & latitude curves
            drawOval(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(cx - globeR, cy - globeR * 0.34f),
                size = Size(globeR * 2f, globeR * 0.68f),
                style = Stroke(width = strokeThin * 0.85f)
            )

            // Diagonal tilted orbital flight path
            rotate(degrees = -26f, pivot = Offset(cx, cy)) {
                val orbitRx = globeR * 1.32f
                val orbitRy = globeR * 0.50f
                val orbitPath = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            left = cx - orbitRx,
                            top = cy - orbitRy,
                            right = cx + orbitRx,
                            bottom = cy + orbitRy
                        )
                    )
                }
                drawPath(
                    path = orbitPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentStart.copy(alpha = 0.15f),
                            accentStart,
                            Color.White.copy(alpha = 0.95f),
                            accentEnd.copy(alpha = 0.4f)
                        ),
                        start = Offset(cx - orbitRx, cy),
                        end = Offset(cx + orbitRx, cy)
                    ),
                    style = Stroke(width = strokeArc, cap = StrokeCap.Round)
                )

                // Moving flight beacon dot on the orbit arc
                val angle = (beaconPhase * 2.0 * PI).toFloat()
                val bx = cx + orbitRx * cos(angle)
                val by = cy + orbitRy * sin(angle)
                drawCircle(
                    color = accentStart.copy(alpha = 0.45f),
                    radius = strokeArc * 2.2f,
                    center = Offset(bx, by)
                )
                drawCircle(
                    color = Color.White,
                    radius = strokeArc * 1.05f,
                    center = Offset(bx, by)
                )
            }
        }
    }
}
