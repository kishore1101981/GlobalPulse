package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AppThemeOption
import com.example.ui.theme.ThemePackCategory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Resolves the full-bleed background wallpaper drawable resource for any theme pack.
 */
fun themeBackdropDrawableRes(
    themeOption: AppThemeOption,
    isLightOverride: Boolean = themeOption.isLight
): Int {
    if (isLightOverride && themeOption.category == ThemePackCategory.CORE) {
        return R.drawable.img_aurora_frost_1798103779410
    }
    return when (themeOption) {
        // Hypercar photographic wallpapers
        AppThemeOption.CARBON_APEX -> R.drawable.img_bg_gt3r_carbon_1798107047531
        AppThemeOption.MONZA_ROSSO,
        AppThemeOption.PAPAYA_AERO -> R.drawable.img_bg_monza_rosso_1798107049381
        AppThemeOption.MIDNIGHT_GT,
        AppThemeOption.SILVER_ARROW -> R.drawable.img_bg_midnight_gt_1798107048712
        // Hero pack atmospheric metropolis skyline wallpaper
        AppThemeOption.ARC_ARMOR,
        AppThemeOption.NIGHT_VIGILANTE,
        AppThemeOption.AZURE_VALOR,
        AppThemeOption.EMERALD_WILL,
        AppThemeOption.CRIMSON_STRIDE -> R.drawable.img_bg_hero_skyline_1798107047938
        // Anime pack twilight sky & ocean wallpaper
        AppThemeOption.GRAND_LINE,
        AppThemeOption.SUN_CLOUD,
        AppThemeOption.HIDDEN_LEAF,
        AppThemeOption.AZURE_STORM -> R.drawable.img_bg_anime_sky_1798107050196
        // Core glass themes
        AppThemeOption.DAYLIGHT -> R.drawable.img_aurora_frost_1798103779410
        else -> R.drawable.img_globe_dark_1798103776431
    }
}

private data class StarSpec(
    val x: Float,
    val y: Float,
    val radiusDp: Float,
    val phase: Float,
    val speed: Float
)

/**
 * Hardware-accelerated, low-power ambient background tailored to each WorldPulse theme.
 * Shows each pack's full-bleed photographic wallpaper behind translucent liquid glass cards.
 */
@Composable
fun ThemeAnimatedBackdrop(
    themeOption: AppThemeOption,
    isLightOverride: Boolean = themeOption.isLight,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.background
    val glowA = if (themeOption == AppThemeOption.DYNAMIC) MaterialTheme.colorScheme.primary else themeOption.nebulaGlowA
    val glowB = if (themeOption == AppThemeOption.DYNAMIC) MaterialTheme.colorScheme.secondary else themeOption.nebulaGlowB
    val glowC = if (themeOption == AppThemeOption.DYNAMIC) MaterialTheme.colorScheme.tertiary else themeOption.nebulaGlowC
    val starColor = if (isLightOverride) themeOption.swatchPrimary else Color.White
    val isPackWallpaper = themeOption.category != ThemePackCategory.CORE
    val wallpaperRes = remember(themeOption, isLightOverride) {
        themeBackdropDrawableRes(themeOption, isLightOverride)
    }

    val transition = rememberInfiniteTransition(label = "theme_backdrop_${themeOption.id}")
    val orbitProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_progress"
    )
    val driftProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_progress"
    )
    val pulseProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_progress"
    )

    val stars = remember {
        listOf(
            StarSpec(0.08f, 0.06f, 1.4f, 0.2f, 1.0f),
            StarSpec(0.24f, 0.14f, 1.1f, 1.1f, 1.4f),
            StarSpec(0.41f, 0.09f, 1.6f, 2.3f, 0.9f),
            StarSpec(0.67f, 0.05f, 1.2f, 0.7f, 1.2f),
            StarSpec(0.83f, 0.11f, 1.8f, 3.0f, 0.8f),
            StarSpec(0.93f, 0.18f, 1.0f, 4.1f, 1.5f),
            StarSpec(0.12f, 0.28f, 1.5f, 1.7f, 1.1f),
            StarSpec(0.35f, 0.25f, 0.9f, 2.9f, 1.3f),
            StarSpec(0.58f, 0.22f, 1.3f, 0.4f, 1.0f),
            StarSpec(0.76f, 0.31f, 1.7f, 3.8f, 0.9f),
            StarSpec(0.19f, 0.44f, 1.2f, 5.0f, 1.2f),
            StarSpec(0.48f, 0.40f, 1.0f, 1.5f, 1.6f),
            StarSpec(0.89f, 0.48f, 1.5f, 2.6f, 1.0f),
            StarSpec(0.06f, 0.58f, 1.3f, 4.4f, 1.1f),
            StarSpec(0.31f, 0.62f, 1.8f, 0.9f, 0.8f),
            StarSpec(0.62f, 0.57f, 1.1f, 3.3f, 1.4f),
            StarSpec(0.81f, 0.66f, 1.4f, 5.5f, 1.0f),
            StarSpec(0.14f, 0.77f, 1.6f, 2.0f, 0.9f),
            StarSpec(0.44f, 0.79f, 1.0f, 4.8f, 1.5f),
            StarSpec(0.71f, 0.82f, 1.5f, 1.3f, 1.1f),
            StarSpec(0.91f, 0.75f, 1.2f, 3.6f, 1.3f),
            StarSpec(0.26f, 0.91f, 1.3f, 0.6f, 1.0f),
            StarSpec(0.54f, 0.94f, 1.7f, 2.7f, 0.8f),
            StarSpec(0.84f, 0.92f, 1.1f, 4.9f, 1.2f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Image(
            painter = painterResource(id = wallpaperRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = when {
                isPackWallpaper && isLightOverride -> 0.56f
                isPackWallpaper -> 0.92f
                isLightOverride -> 1.0f
                else -> 0.42f
            },
            modifier = Modifier.fillMaxSize()
        )

        // Tailored atmospheric scrim so the wallpaper stays bold while glass text remains crisp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isLightOverride) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isPackWallpaper) 0.36f else 0.08f),
                                glowA.copy(alpha = 0.10f),
                                Color(0xFFEDF1FA).copy(alpha = if (isPackWallpaper) 0.54f else 0.12f)
                            )
                        )
                    } else if (isPackWallpaper) {
                        Brush.verticalGradient(
                            colors = listOf(
                                themeOption.swatchBg.copy(alpha = 0.36f),
                                glowA.copy(alpha = 0.14f),
                                themeOption.swatchBg.copy(alpha = 0.44f)
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF04060A).copy(alpha = 0.62f),
                                glowA.copy(alpha = 0.18f),
                                Color(0xFF04060A).copy(alpha = 0.84f)
                            )
                        )
                    }
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (themeOption) {
                AppThemeOption.SAPPHIRE,
                AppThemeOption.SMC,
                AppThemeOption.SOMBRERO,
                AppThemeOption.NIGHT_VIGILANTE,
                AppThemeOption.MIDNIGHT_GT,
                AppThemeOption.SILVER_ARROW -> drawAndromedaOrbit(
                    glowA, glowB, glowC, starColor, orbitProgress, pulseProgress, stars
                )
                AppThemeOption.AQUA,
                AppThemeOption.DRACO,
                AppThemeOption.SCULPTOR,
                AppThemeOption.EMERALD_WILL,
                AppThemeOption.AZURE_STORM,
                AppThemeOption.CARBON_APEX -> drawAuroraRibbons(
                    glowA, glowB, glowC, starColor, orbitProgress, driftProgress, pulseProgress, stars
                )
                AppThemeOption.VIOLET,
                AppThemeOption.CARINA,
                AppThemeOption.URSA_MINOR,
                AppThemeOption.SUN_CLOUD,
                AppThemeOption.AZURE_VALOR,
                AppThemeOption.GRAND_LINE -> drawOrionConstellation(
                    glowA, glowB, glowC, starColor, orbitProgress, pulseProgress, stars
                )
                AppThemeOption.SUNSET,
                AppThemeOption.CANIS_MAJOR,
                AppThemeOption.FORNAX,
                AppThemeOption.ARC_ARMOR,
                AppThemeOption.CRIMSON_STRIDE,
                AppThemeOption.HIDDEN_LEAF,
                AppThemeOption.MONZA_ROSSO,
                AppThemeOption.PAPAYA_AERO -> drawSolarFlareEmbers(
                    glowA, glowB, glowC, orbitProgress, driftProgress, pulseProgress
                )
                AppThemeOption.DAYLIGHT -> drawMilkyWayMist(
                    glowA, glowB, glowC, orbitProgress, pulseProgress
                )
                AppThemeOption.DYNAMIC,
                AppThemeOption.BARNARDS -> drawDynamicWaves(
                    glowA, glowB, glowC, starColor, orbitProgress, pulseProgress, stars
                )
                AppThemeOption.MACHA_GOLD -> drawSupernovaGold(
                    glowA, glowB, glowC, orbitProgress, driftProgress, pulseProgress, stars
                )
            }
        }
    }
}

private fun DrawScope.drawAndromedaOrbit(
    glowA: Color,
    glowB: Color,
    glowC: Color,
    starColor: Color,
    orbit: Float,
    pulse: Float,
    stars: List<StarSpec>
) {
    val w = size.width
    val h = size.height

    // Slowly orbiting sapphire & cyan nebula clouds
    drawNebulaGlow(
        glowA, 0.27f,
        Offset(w * (0.20f + 0.08f * cos(orbit)), h * (0.14f + 0.04f * sin(orbit))),
        w * 0.92f
    )
    drawNebulaGlow(
        glowB, 0.22f,
        Offset(w * (0.84f - 0.09f * sin(orbit)), h * (0.40f + 0.06f * cos(orbit))),
        w * 0.80f
    )
    drawNebulaGlow(
        glowC, 0.16f,
        Offset(w * (0.50f + 0.10f * cos(orbit + 1.8f)), h * (0.86f + 0.04f * sin(orbit))),
        w * 0.78f
    )

    // Subtle concentric orbital ring sweeping behind the content
    drawCircle(
        color = glowC.copy(alpha = 0.07f + 0.03f * sin(pulse)),
        radius = w * 0.56f,
        center = Offset(w * 0.5f, h * 0.36f),
        style = Stroke(width = 1.2.dp.toPx())
    )
    val satAngle = orbit
    drawCircle(
        color = starColor.copy(alpha = 0.42f),
        radius = 2.4.dp.toPx(),
        center = Offset(
            w * 0.5f + w * 0.56f * cos(satAngle),
            h * 0.36f + w * 0.56f * sin(satAngle)
        )
    )

    drawTwinklingStars(stars, starColor, pulse, baseAlpha = 0.16f, twinkleAmp = 0.42f)
}

private fun DrawScope.drawAuroraRibbons(
    glowA: Color,
    glowB: Color,
    glowC: Color,
    starColor: Color,
    orbit: Float,
    drift: Float,
    pulse: Float,
    stars: List<StarSpec>
) {
    val w = size.width
    val h = size.height

    drawNebulaGlow(glowA, 0.22f, Offset(w * 0.25f, h * 0.16f), w * 0.86f)
    drawNebulaGlow(glowB, 0.19f, Offset(w * 0.78f, h * 0.32f), w * 0.82f)
    drawNebulaGlow(glowC, 0.10f, Offset(w * 0.50f, h * 0.90f), w * 0.72f)

    // Two gentle sinusoidal polar aurora ribbons gliding slowly across the backdrop
    drawAuroraWave(yFraction = 0.20f, amplitude = h * 0.045f, phase = orbit, color = glowA, alpha = 0.11f)
    drawAuroraWave(yFraction = 0.34f, amplitude = h * 0.038f, phase = -orbit * 0.9f + 1.4f, color = glowB, alpha = 0.09f)

    // Softly rising polar motes
    for (i in 0 until 12) {
        val x = w * ((i * 0.087f + 0.06f) % 1f) + sin(orbit + i) * w * 0.015f
        val yNorm = (1f - ((drift + i * 0.11f) % 1f))
        val edgeFade = sin(yNorm * PI).toFloat().coerceIn(0f, 1f)
        drawCircle(
            color = (if (i % 2 == 0) glowA else glowB).copy(alpha = 0.30f * edgeFade),
            radius = (1.6f + (i % 3) * 0.6f).dp.toPx(),
            center = Offset(x, h * yNorm)
        )
    }

    drawTwinklingStars(stars.take(14), starColor, pulse, baseAlpha = 0.12f, twinkleAmp = 0.32f)
}

private fun DrawScope.drawAuroraWave(
    yFraction: Float,
    amplitude: Float,
    phase: Float,
    color: Color,
    alpha: Float
) {
    val w = size.width
    val h = size.height
    val baseY = h * yFraction
    val path = Path()
    val steps = 20
    path.moveTo(0f, baseY)
    for (i in 0..steps) {
        val t = i.toFloat() / steps
        val x = t * w
        val y = baseY + sin(t * 2.0 * PI + phase).toFloat() * amplitude
        path.lineTo(x, y)
    }
    path.lineTo(w, baseY + amplitude * 2.8f)
    path.lineTo(0f, baseY + amplitude * 2.8f)
    path.close()
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
            startY = baseY - amplitude,
            endY = baseY + amplitude * 2.8f
        )
    )
}

private fun DrawScope.drawOrionConstellation(
    glowA: Color,
    glowB: Color,
    glowC: Color,
    starColor: Color,
    orbit: Float,
    pulse: Float,
    stars: List<StarSpec>
) {
    val w = size.width
    val h = size.height
    val breath = 0.5f + 0.5f * sin(pulse)

    drawNebulaGlow(
        glowA, 0.24f + 0.05f * breath,
        Offset(w * (0.22f + 0.05f * sin(orbit)), h * 0.18f),
        w * 0.90f
    )
    drawNebulaGlow(
        glowB, 0.19f + 0.04f * (1f - breath),
        Offset(w * (0.82f + 0.05f * cos(orbit)), h * 0.44f),
        w * 0.80f
    )
    drawNebulaGlow(glowC, 0.13f, Offset(w * 0.45f, h * 0.86f), w * 0.74f)

    // Subtle constellation web linking nearby stars
    val linkIndices = listOf(0 to 1, 1 to 2, 2 to 3, 2 to 8, 8 to 9, 6 to 7, 13 to 14, 14 to 15)
    val lineAlpha = 0.08f + 0.05f * breath
    linkIndices.forEach { (a, b) ->
        if (a < stars.size && b < stars.size) {
            val s1 = stars[a]
            val s2 = stars[b]
            drawLine(
                color = starColor.copy(alpha = lineAlpha),
                start = Offset(w * s1.x, h * s1.y),
                end = Offset(w * s2.x, h * s2.y),
                strokeWidth = 0.9.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    drawTwinklingStars(stars, starColor, pulse, baseAlpha = 0.20f, twinkleAmp = 0.46f)
}

private fun DrawScope.drawSolarFlareEmbers(
    glowA: Color,
    glowB: Color,
    glowC: Color,
    orbit: Float,
    drift: Float,
    pulse: Float
) {
    val w = size.width
    val h = size.height
    val flareBreath = 0.5f + 0.5f * sin(pulse)

    // Warm breathing solar corona along top edge and crimson lower glow
    drawNebulaGlow(
        glowA, 0.24f + 0.07f * flareBreath,
        Offset(w * (0.28f + 0.10f * sin(orbit)), h * 0.08f),
        w * 0.95f
    )
    drawNebulaGlow(
        glowB, 0.20f + 0.05f * (1f - flareBreath),
        Offset(w * (0.85f - 0.07f * cos(orbit)), h * 0.42f),
        w * 0.80f
    )
    drawNebulaGlow(
        glowC, 0.11f + 0.04f * flareBreath,
        Offset(w * 0.50f, h * 0.90f),
        w * 0.76f
    )

    // Soft golden embers floating gently upward
    for (i in 0 until 16) {
        val xBase = ((i * 0.068f + 0.05f) % 1f)
        val x = w * xBase + sin(orbit * 1.2f + i * 0.9f) * w * 0.025f
        val yNorm = 1f - ((drift * (0.8f + (i % 3) * 0.18f) + i * 0.09f) % 1f)
        val fade = sin(yNorm * PI).toFloat().coerceIn(0f, 1f)
        val color = if (i % 3 == 0) glowC else if (i % 2 == 0) glowA else glowB
        drawCircle(
            color = color.copy(alpha = 0.34f * fade),
            radius = (1.5f + (i % 3) * 0.85f).dp.toPx(),
            center = Offset(x, h * yNorm)
        )
    }
}

private fun DrawScope.drawMilkyWayMist(
    glowA: Color,
    glowB: Color,
    glowC: Color,
    orbit: Float,
    pulse: Float
) {
    val w = size.width
    val h = size.height

    // Airy frosted pastel bokeh clouds drifting softly across the light canvas
    drawNebulaGlow(
        glowA, 0.17f,
        Offset(w * (0.20f + 0.10f * cos(orbit)), h * (0.14f + 0.05f * sin(orbit))),
        w * 0.88f
    )
    drawNebulaGlow(
        glowB, 0.14f,
        Offset(w * (0.82f + 0.08f * sin(orbit)), h * (0.40f + 0.06f * cos(orbit))),
        w * 0.80f
    )
    drawNebulaGlow(
        glowC, 0.12f,
        Offset(w * (0.48f - 0.10f * cos(orbit)), h * (0.86f + 0.04f * sin(orbit))),
        w * 0.78f
    )

    // Delicate floating translucent mist bubbles
    for (i in 0 until 8) {
        val fx = (0.12f + i * 0.11f + 0.04f * sin(orbit + i * 1.1f))
        val fy = (0.15f + ((i * 0.23f) % 0.72f) + 0.03f * cos(pulse + i))
        val r = (18f + (i % 4) * 12f).dp.toPx()
        val bubbleColor = when (i % 3) {
            0 -> glowA
            1 -> glowB
            else -> glowC
        }
        drawCircle(
            color = bubbleColor.copy(alpha = 0.06f),
            radius = r,
            center = Offset(w * fx, h * fy)
        )
    }
}

private fun DrawScope.drawDynamicWaves(
    glowA: Color,
    glowB: Color,
    glowC: Color,
    starColor: Color,
    orbit: Float,
    pulse: Float,
    stars: List<StarSpec>
) {
    val w = size.width
    val h = size.height

    // Smooth figure-eight wallpaper-tinted light orbs
    drawNebulaGlow(
        glowA, 0.26f,
        Offset(w * (0.5f + 0.30f * sin(orbit)), h * (0.22f + 0.09f * sin(orbit * 2f))),
        w * 0.88f
    )
    drawNebulaGlow(
        glowB, 0.21f,
        Offset(w * (0.5f - 0.28f * cos(orbit)), h * (0.58f + 0.10f * sin(orbit))),
        w * 0.82f
    )
    drawNebulaGlow(
        glowC, 0.15f,
        Offset(w * (0.5f + 0.22f * sin(orbit + 1.5f)), h * 0.88f),
        w * 0.75f
    )

    drawTwinklingStars(stars, starColor, pulse, baseAlpha = 0.16f, twinkleAmp = 0.38f)
}

private fun DrawScope.drawSupernovaGold(
    glowA: Color,
    glowB: Color,
    glowC: Color,
    orbit: Float,
    drift: Float,
    pulse: Float,
    stars: List<StarSpec>
) {
    val w = size.width
    val h = size.height
    val center = Offset(w * 0.5f, h * 0.30f)
    val haloBreath = 0.5f + 0.5f * sin(pulse)

    drawNebulaGlow(
        glowA, 0.24f + 0.07f * haloBreath,
        Offset(w * (0.24f + 0.08f * cos(orbit)), h * 0.14f),
        w * 0.90f
    )
    drawNebulaGlow(
        glowB, 0.20f + 0.05f * (1f - haloBreath),
        Offset(w * (0.82f + 0.06f * sin(orbit)), h * 0.42f),
        w * 0.82f
    )
    drawNebulaGlow(glowC, 0.13f, Offset(w * 0.52f, h * 0.88f), w * 0.76f)

    // Mild expanding golden supernova halo rings
    val ring1Progress = drift
    val ring2Progress = (drift + 0.5f) % 1f
    listOf(ring1Progress, ring2Progress).forEach { p ->
        val radius = w * (0.14f + 0.62f * p)
        val alpha = (1f - p) * 0.12f
        drawCircle(
            color = glowA.copy(alpha = alpha),
            radius = radius,
            center = center,
            style = Stroke(width = 1.4.dp.toPx())
        )
    }

    // Crisp warm gold starlight sparkles
    drawTwinklingStars(stars, Color(0xFFFFE999), pulse, baseAlpha = 0.22f, twinkleAmp = 0.52f)
}

private fun DrawScope.drawNebulaGlow(
    color: Color,
    alpha: Float,
    center: Offset,
    radius: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawTwinklingStars(
    stars: List<StarSpec>,
    starColor: Color,
    pulse: Float,
    baseAlpha: Float,
    twinkleAmp: Float
) {
    val w = size.width
    val h = size.height
    stars.forEach { star ->
        val wave = 0.5f + 0.5f * sin(pulse * star.speed + star.phase)
        val alpha = (baseAlpha + twinkleAmp * wave).coerceIn(0f, 0.85f)
        drawCircle(
            color = starColor.copy(alpha = alpha),
            radius = star.radiusDp.dp.toPx(),
            center = Offset(w * star.x, h * star.y)
        )
    }
}
