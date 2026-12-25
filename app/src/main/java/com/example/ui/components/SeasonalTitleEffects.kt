package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class HeaderParticleSeed(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val driftAmplitude: Float,
    val phase: Float,
    val alpha: Float,
    val colorIndex: Int,
    val isAccentShape: Boolean
)

/**
 * Lightweight, zero-asset animated particle overlay clipped inside the app title header pill
 * (or floating across the splash screen) matching the active global seasonal event:
 * falling snowflakes for Christmas, drifting pink petals for Sakura, rising golden lantern
 * embers for Chinese New Year / Diwali, color powder for Holi, leaves for Momiji/Autumn, etc.
 */
@Composable
fun SeasonalTitleParticleOverlay(
    event: SeasonalEventInfo,
    isLight: Boolean,
    particleCount: Int = event.particleCount,
    modifier: Modifier = Modifier
) {
    val seeds = remember(event.id, particleCount) {
        val rng = Random(event.id.hashCode() + particleCount)
        List(particleCount) { idx ->
            HeaderParticleSeed(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.85f,
                sizeDp = 1.8f + rng.nextFloat() * 3.6f,
                driftAmplitude = 4f + rng.nextFloat() * 10f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.35f + rng.nextFloat() * 0.50f,
                colorIndex = idx,
                isAccentShape = idx % 3 == 0
            )
        }
    }

    val palette = if (isLight) event.particleColorsLight else event.particleColorsDark
    val transition = rememberInfiniteTransition(label = "seasonal_title_particles_${event.id}")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "seasonal_title_progress"
    )

    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val t = progress
        val twoPi = (2.0 * PI).toFloat()

        seeds.forEach { seed ->
            val color = palette[seed.colorIndex % palette.size].copy(alpha = seed.alpha)
            val radiusPx = seed.sizeDp * density
            val travel = (t * seed.speed + seed.yOffset) % 1f
            val sway = sin(t * twoPi * 1.5f + seed.phase) * seed.driftAmplitude * density
            val baseX = seed.xFraction * size.width

            when (event.particleStyle) {
                SeasonalParticleStyle.SNOWFLAKES -> {
                    val x = (baseX + sway + size.width) % size.width
                    val y = travel * (size.height + radiusPx * 4f) - radiusPx * 2f
                    if (seed.isAccentShape) {
                        drawMiniSnowflake(Offset(x, y), radiusPx * 1.25f, color, rotationDeg = t * 180f + seed.phase * 30f)
                    } else {
                        drawCircle(color = color, radius = radiusPx * 0.68f, center = Offset(x, y))
                    }
                }

                SeasonalParticleStyle.SAKURA_PETALS,
                SeasonalParticleStyle.TRICOLOR_PETALS -> {
                    val x = (baseX + sway * 1.4f + t * size.width * 0.14f) % size.width
                    val y = travel * (size.height + radiusPx * 4f) - radiusPx * 2f
                    drawPetal(
                        center = Offset(x, y),
                        sizePx = radiusPx * 1.35f,
                        color = color,
                        rotationDeg = (t * 240f * seed.speed + seed.phase * 50f) % 360f
                    )
                }

                SeasonalParticleStyle.AUTUMN_LEAVES,
                SeasonalParticleStyle.EMERALD_LEAVES -> {
                    val x = (baseX + sway * 1.6f + t * size.width * 0.10f) % size.width
                    val y = travel * (size.height + radiusPx * 4f) - radiusPx * 2f
                    drawMiniLeaf(
                        center = Offset(x, y),
                        sizePx = radiusPx * 1.45f,
                        color = color,
                        rotationDeg = sin(t * twoPi + seed.phase) * 42f + seed.phase * 15f
                    )
                }

                SeasonalParticleStyle.LANTERN_EMBERS,
                SeasonalParticleStyle.CONFETTI_SPARKLES,
                SeasonalParticleStyle.KITE_DIAMONDS -> {
                    // Gently rise upward like glowing embers / floating sparkles / soaring kites
                    val x = (baseX + sway * 0.8f + size.width) % size.width
                    val y = (1f - travel) * (size.height + radiusPx * 4f) - radiusPx * 2f
                    val twinkle = 0.55f + 0.45f * sin(t * twoPi * 2.5f + seed.phase)
                    val c = color.copy(alpha = (seed.alpha * twinkle).coerceIn(0.15f, 0.95f))
                    when (event.particleStyle) {
                        SeasonalParticleStyle.LANTERN_EMBERS -> {
                            drawCircle(c.copy(alpha = c.alpha * 0.28f), radius = radiusPx * 1.8f, center = Offset(x, y))
                            drawCircle(c, radius = radiusPx * 0.72f, center = Offset(x, y))
                        }
                        SeasonalParticleStyle.KITE_DIAMONDS -> {
                            drawDiamond(Offset(x, y), radiusPx * 1.1f, c, rotationDeg = t * 90f + seed.phase * 25f)
                        }
                        else -> {
                            if (seed.isAccentShape) {
                                drawFourPointSparkle(Offset(x, y), radiusPx * 1.25f, c)
                            } else {
                                drawDiamond(Offset(x, y), radiusPx * 0.9f, c, rotationDeg = t * 220f + seed.phase * 40f)
                            }
                        }
                    }
                }

                SeasonalParticleStyle.HEARTS -> {
                    val x = (baseX + sway * 0.9f + size.width) % size.width
                    val y = (1f - travel) * (size.height + radiusPx * 4f) - radiusPx * 2f
                    drawMiniHeart(Offset(x, y), radiusPx * 1.35f, color)
                }

                SeasonalParticleStyle.COLOR_POWDER -> {
                    val x = (baseX + sway * 1.2f + size.width) % size.width
                    val y = ((seed.yOffset + sin(t * twoPi + seed.phase) * 0.25f) * size.height)
                    val pulse = 0.7f + 0.45f * sin(t * twoPi * 1.5f + seed.phase)
                    drawCircle(
                        color = color.copy(alpha = seed.alpha * 0.55f),
                        radius = radiusPx * 1.9f * pulse,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = color,
                        radius = radiusPx * 0.65f,
                        center = Offset(x, y)
                    )
                }

                SeasonalParticleStyle.WATER_DROPLETS -> {
                    val slant = travel * radiusPx * 7f
                    val x = (baseX + slant) % size.width
                    val y = travel * (size.height + radiusPx * 4f) - radiusPx * 2f
                    drawLine(
                        color = color,
                        start = Offset(x, y),
                        end = Offset(x + radiusPx * 1.1f, y + radiusPx * 2.4f),
                        strokeWidth = (radiusPx * 0.48f).coerceAtLeast(1.2f),
                        cap = StrokeCap.Round
                    )
                }

                SeasonalParticleStyle.STARS_CRESCENT -> {
                    val x = baseX
                    val y = seed.yOffset * size.height
                    val twinkle = 0.3f + 0.7f * ((sin(t * twoPi * 2.0f + seed.phase) + 1f) * 0.5f)
                    val starColor = color.copy(alpha = (seed.alpha * twinkle).coerceIn(0.15f, 0.95f))
                    drawFourPointSparkle(Offset(x, y), radiusPx * (0.9f + twinkle * 0.5f), starColor)
                }

                SeasonalParticleStyle.SUN_SHIMMER -> {
                    val x = (baseX + sway * 0.7f + size.width) % size.width
                    val y = seed.yOffset * size.height + cos(t * twoPi + seed.phase) * radiusPx * 2f
                    val pulse = 0.6f + 0.4f * sin(t * twoPi * 1.5f + seed.phase)
                    drawCircle(color.copy(alpha = color.alpha * 0.35f * pulse), radius = radiusPx * 2.0f, center = Offset(x, y))
                    drawCircle(color.copy(alpha = color.alpha * pulse), radius = radiusPx * 0.6f, center = Offset(x, y))
                }

                SeasonalParticleStyle.SPOOKY_SPARKS -> {
                    val x = (baseX + sway * 1.3f + size.width) % size.width
                    val y = (1f - travel) * (size.height + radiusPx * 4f) - radiusPx * 2f
                    val twinkle = 0.5f + 0.5f * sin(t * twoPi * 2f + seed.phase)
                    val c = color.copy(alpha = (seed.alpha * twinkle).coerceIn(0.2f, 0.9f))
                    if (seed.isAccentShape) {
                        drawFourPointSparkle(Offset(x, y), radiusPx * 1.15f, c)
                    } else {
                        drawCircle(c, radius = radiusPx * 0.78f, center = Offset(x, y))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawMiniSnowflake(center: Offset, radius: Float, color: Color, rotationDeg: Float) {
    val stroke = (radius * 0.22f).coerceAtLeast(1f)
    rotate(degrees = rotationDeg, pivot = center) {
        for (i in 0 until 3) {
            val angle = i * (PI / 3.0)
            val dx = (cos(angle) * radius).toFloat()
            val dy = (sin(angle) * radius).toFloat()
            drawLine(
                color = color,
                start = Offset(center.x - dx, center.y - dy),
                end = Offset(center.x + dx, center.y + dy),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawPetal(center: Offset, sizePx: Float, color: Color, rotationDeg: Float) {
    rotate(degrees = rotationDeg, pivot = center) {
        drawOval(
            color = color,
            topLeft = Offset(center.x - sizePx * 0.45f, center.y - sizePx * 0.72f),
            size = Size(sizePx * 0.90f, sizePx * 1.44f)
        )
    }
}

private fun DrawScope.drawMiniLeaf(center: Offset, sizePx: Float, color: Color, rotationDeg: Float) {
    rotate(degrees = rotationDeg, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y - sizePx * 0.85f)
            quadraticTo(center.x + sizePx * 0.72f, center.y, center.x, center.y + sizePx * 0.85f)
            quadraticTo(center.x - sizePx * 0.72f, center.y, center.x, center.y - sizePx * 0.85f)
            close()
        }
        drawPath(path, color)
    }
}

private fun DrawScope.drawDiamond(center: Offset, radius: Float, color: Color, rotationDeg: Float) {
    rotate(degrees = rotationDeg, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y - radius)
            lineTo(center.x + radius * 0.65f, center.y)
            lineTo(center.x, center.y + radius)
            lineTo(center.x - radius * 0.65f, center.y)
            close()
        }
        drawPath(path, color)
    }
}

private fun DrawScope.drawFourPointSparkle(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawMiniHeart(center: Offset, sizePx: Float, color: Color) {
    val r = sizePx * 0.5f
    val path = Path().apply {
        moveTo(center.x, center.y + r * 0.9f)
        cubicTo(center.x - r * 1.2f, center.y + r * 0.1f, center.x - r * 1.1f, center.y - r * 0.9f, center.x, center.y - r * 0.25f)
        cubicTo(center.x + r * 1.1f, center.y - r * 0.9f, center.x + r * 1.2f, center.y + r * 0.1f, center.x, center.y + r * 0.9f)
        close()
    }
    drawPath(path, color)
}
