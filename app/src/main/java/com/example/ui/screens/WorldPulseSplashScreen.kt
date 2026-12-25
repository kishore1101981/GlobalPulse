package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.GlobalSeasonalCalendar
import com.example.ui.components.SeasonalBrandTitle
import com.example.ui.components.SeasonalTitleParticleOverlay
import kotlinx.coroutines.delay

/**
 * Two-stage launch splash:
 * 1. The hero airliner glides smoothly from left to right across the glowing horizon with a contrail.
 * 2. As the pass finishes, it transitions cleanly to the centered WorldPulse app name and tagline,
 *    then moves straight to the main page automatically (tap anywhere to skip).
 */
@Composable
fun WorldPulseSplashScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    var jetTargetProgress by remember { mutableFloatStateOf(0f) }
    val jetProgress by animateFloatAsState(
        targetValue = jetTargetProgress,
        animationSpec = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
        label = "splash_jet_progress"
    )

    var brandTargetAlpha by remember { mutableFloatStateOf(0f) }
    val brandAlpha by animateFloatAsState(
        targetValue = brandTargetAlpha,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_brand_alpha"
    )
    val brandScale by animateFloatAsState(
        targetValue = if (brandTargetAlpha > 0f) 1f else 0.92f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "splash_brand_scale"
    )

    var barTargetProgress by remember { mutableFloatStateOf(0f) }
    val barProgress by animateFloatAsState(
        targetValue = barTargetProgress,
        animationSpec = tween(durationMillis = 3900, easing = FastOutSlowInEasing),
        label = "splash_bar_progress"
    )

    LaunchedEffect(Unit) {
        barTargetProgress = 1f
        jetTargetProgress = 1f
        delay(2200L)
        brandTargetAlpha = 1f
        delay(1750L)
        onFinish()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030508))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinish
            )
            .testTag("worldpulse_splash_screen")
    ) {
        // Obsidian sky + glowing horizon base layer matching the hero photograph
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF000000),
                        0.52f to Color(0xFF010307),
                        0.74f to Color(0xFF071322),
                        0.87f to Color(0xFF19324D).copy(alpha = 0.78f),
                        0.95f to Color(0xFF040911),
                        1.0f to Color(0xFF020408)
                    )
                )
        )

        // Stage 1: Exact same jet image smoothly soaring from left to right across the sky
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = (1f - brandAlpha * 0.92f).coerceIn(0f, 1f)
                }
        ) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val screenWidthPx = with(density) { maxWidth.toPx() }
            val screenHeightPx = with(density) { maxHeight.toPx() }

            val travelT = jetProgress.coerceIn(0f, 1f)
            val tx = (-0.76f + travelT * 1.56f) * screenWidthPx
            val ty = (0.08f - travelT * 0.16f) * screenHeightPx
            val jetScale = 0.88f + travelT * 0.18f

            // Subtle left-to-right glowing contrail sweep behind the travelling jet
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val trailEndX = (size.width * (-0.08f + travelT * 1.18f)).coerceIn(0f, size.width)
                val trailStartY = size.height * 0.50f
                val trailEndY = size.height * (0.48f - travelT * 0.15f)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF5AC8FA).copy(alpha = 0.18f),
                            Color(0xFFDCE7F8).copy(alpha = 0.48f)
                        ),
                        start = androidx.compose.ui.geometry.Offset(0f, trailStartY),
                        end = androidx.compose.ui.geometry.Offset(trailEndX, trailEndY)
                    ),
                    start = androidx.compose.ui.geometry.Offset(0f, trailStartY),
                    end = androidx.compose.ui.geometry.Offset(trailEndX, trailEndY),
                    strokeWidth = 3.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }

            Image(
                painter = painterResource(id = R.drawable.img_hero_jet_dark_1798103775719),
                contentDescription = "WorldPulse travelling aeroplane hero",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = tx
                        translationY = ty
                        scaleX = jetScale
                        scaleY = jetScale
                        alpha = when {
                            travelT < 0.08f -> (travelT / 0.08f).coerceIn(0.30f, 1f)
                            travelT > 0.90f -> ((1f - travelT) / 0.10f).coerceIn(0f, 1f)
                            else -> 1f
                        }
                    }
                    .testTag("splash_travelling_jet")
            )
        }

        // Subtle vignette for crisp contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.25f),
                        0.45f to Color.Transparent,
                        0.72f to Color(0xFF030508).copy(alpha = 0.72f),
                        1.0f to Color(0xFF050A14).copy(alpha = 0.90f)
                    )
                )
        )

        // Stage 2: Centered App Name & Tagline finale before entering main page
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    alpha = brandAlpha
                    scaleX = brandScale
                    scaleY = brandScale
                }
                .testTag("splash_brand_finale"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0E1A2B).copy(alpha = 0.85f))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF5AC8FA).copy(alpha = 0.85f), Color.White.copy(alpha = 0.22f))
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_worldpulse_logo_1798104223036),
                        contentDescription = "WorldPulse app icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color(0xFF0E2236).copy(alpha = 0.82f))
                        .border(
                            width = 1.dp,
                            color = Color(0xFF5AC8FA).copy(alpha = 0.55f),
                            shape = RoundedCornerShape(percent = 50)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("splash_app_version")
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color(0xFF8AD8FF)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            val splashEvent = remember { GlobalSeasonalCalendar.currentEvent() }
            SeasonalBrandTitle(
                text = "WorldPulse",
                event = splashEvent,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                    letterSpacing = (-1.0).sp
                ),
                color = Color.White,
                ornamentSize = 32.dp,
                offsetX = (-10).dp,
                offsetY = (-12).dp,
                textAlign = TextAlign.Center,
                textTestTag = "splash_app_name"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (splashEvent.isFestival) {
                    "${splashEvent.label} · Global Travel Hub"
                } else {
                    "Global Travel Hub & Time Zones"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    letterSpacing = 0.4.sp
                ),
                color = Color(0xFFB4C8E4),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("splash_tagline")
            )
        }

        // Flowing seasonal ambient particles across the launch splash (e.g., snow during Christmas)
        val splashBackdropEvent = remember { GlobalSeasonalCalendar.currentEvent() }
        SeasonalTitleParticleOverlay(
            event = splashBackdropEvent,
            isLight = false,
            particleCount = splashBackdropEvent.particleCount + 12,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = brandAlpha }
        )

        // Thin progress bar along the bottom spanning the full intro -> brand finale
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = barProgress.coerceIn(0.03f, 1f))
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF5AC8FA), Color(0xFFDCE7F8))
                            )
                        )
                )
            }
        }
    }
}

