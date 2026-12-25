package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.delay

/**
 * Full-screen launch animation:
 * - Hero airliner immediately takes off from left to right across the screen.
 * - Larger WorldPulse emblem, bold app name, and travel motto follow immediately as the flight takes off.
 * - Zero season description and zero bottom loading bar; adapts cleanly to both Portrait and Landscape.
 */
@Composable
fun WorldPulseSplashScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    var jetTargetProgress by remember { mutableFloatStateOf(0f) }
    val jetProgress by animateFloatAsState(
        targetValue = jetTargetProgress,
        animationSpec = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
        label = "splash_jet_progress"
    )

    var brandTargetAlpha by remember { mutableFloatStateOf(0f) }
    val brandAlpha by animateFloatAsState(
        targetValue = brandTargetAlpha,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "splash_brand_alpha"
    )
    val brandScale by animateFloatAsState(
        targetValue = if (brandTargetAlpha > 0f) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "splash_brand_scale"
    )

    LaunchedEffect(Unit) {
        jetTargetProgress = 1f
        // Tagline & brand follow immediately as the flight takes off
        delay(120L)
        brandTargetAlpha = 1f
        delay(2450L)
        onFinish()
    }

    BoxWithConstraints(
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
        val density = LocalDensity.current
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val isLandscape = maxWidth > maxHeight
        val isCompactHeight = maxHeight < 480.dp

        // Full-screen deep twilight & glowing horizon sky
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF010205),
                        0.42f to Color(0xFF040B16),
                        0.68f to Color(0xFF0A1D36),
                        0.85f to Color(0xFF1A3A5C).copy(alpha = 0.84f),
                        0.96f to Color(0xFF060E1A),
                        1.0f to Color(0xFF020408)
                    )
                )
        )

        // Subtle radial ambient glow behind emblem
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.20f * brandAlpha),
                        Color(0xFF2563EB).copy(alpha = 0.08f * brandAlpha),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                    radius = size.minDimension * 0.55f
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.5f, size.height * 0.45f)
            )
        }

        // Travelling jet sweeping across the full screen with glowing contrail
        val travelT = jetProgress.coerceIn(0f, 1f)
        val tx = (-0.72f + travelT * 1.54f) * screenWidthPx
        val ty = (0.14f - travelT * 0.28f) * screenHeightPx
        val jetScale = 0.92f + travelT * 0.20f

        Canvas(modifier = Modifier.fillMaxSize()) {
            val trailEndX = (size.width * (-0.06f + travelT * 1.18f)).coerceIn(0f, size.width)
            val trailStartY = size.height * 0.58f
            val trailEndY = size.height * (0.56f - travelT * 0.24f)
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF5AC8FA).copy(alpha = 0.22f),
                        Color(0xFFE6F0FF).copy(alpha = 0.55f)
                    ),
                    start = Offset(0f, trailStartY),
                    end = Offset(trailEndX, trailEndY)
                ),
                start = Offset(0f, trailStartY),
                end = Offset(trailEndX, trailEndY),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Image(
            painter = painterResource(id = R.drawable.img_hero_jet_dark_1798103775719),
            contentDescription = "WorldPulse departing aircraft",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = tx
                    translationY = ty
                    scaleX = jetScale
                    scaleY = jetScale
                    alpha = when {
                        travelT < 0.08f -> (travelT / 0.08f).coerceIn(0.35f, 1f)
                        travelT > 0.88f -> ((1f - travelT) / 0.12f).coerceIn(0f, 1f)
                        else -> 1f
                    } * 0.62f
                }
                .testTag("splash_travelling_jet")
        )

        // Contrast scrim so centered emblem, app name, and motto stay razor sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF030711).copy(alpha = 0.42f),
                            Color(0xFF020409).copy(alpha = 0.84f)
                        )
                    )
                )
        )

        // Prominent Full-Screen Brand Finale (Bigger Icon + Bigger WorldPulse Title + Motto)
        val iconOuterSize = if (isCompactHeight) 104.dp else 148.dp
        val iconInnerSize = if (isCompactHeight) 92.dp else 132.dp
        val titleSize = if (isCompactHeight) 40.sp else 54.sp
        val mottoSize = if (isCompactHeight) 15.sp else 18.sp

        if (isLandscape && isCompactHeight) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .safeDrawingPadding()
                    .padding(horizontal = 36.dp)
                    .graphicsLayer {
                        alpha = brandAlpha
                        scaleX = brandScale
                        scaleY = brandScale
                    }
                    .testTag("splash_brand_finale"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                SplashHeroIcon(
                    outerSize = iconOuterSize,
                    innerSize = iconInnerSize
                )
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "WorldPulse",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = titleSize,
                            letterSpacing = (-1.2).sp
                        ),
                        color = Color.White,
                        modifier = Modifier.testTag("splash_app_name")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Track Live. Fly Smarter. Travel Connected.",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = mottoSize,
                            letterSpacing = 0.4.sp
                        ),
                        color = Color(0xFFD0E6FF),
                        modifier = Modifier.testTag("splash_tagline")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SplashVersionPill()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .safeDrawingPadding()
                    .padding(horizontal = 28.dp)
                    .graphicsLayer {
                        alpha = brandAlpha
                        scaleX = brandScale
                        scaleY = brandScale
                    }
                    .testTag("splash_brand_finale"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                SplashHeroIcon(
                    outerSize = iconOuterSize,
                    innerSize = iconInnerSize
                )

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = "WorldPulse",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = titleSize,
                        letterSpacing = (-1.4).sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("splash_app_name")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Track Live. Fly Smarter. Travel Connected.",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = mottoSize,
                        letterSpacing = 0.4.sp
                    ),
                    color = Color(0xFFD0E6FF),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("splash_tagline")
                )

                Spacer(modifier = Modifier.height(18.dp))

                SplashVersionPill()
            }
        }
    }
}

@Composable
private fun SplashHeroIcon(
    outerSize: androidx.compose.ui.unit.Dp,
    innerSize: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .size(outerSize)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A365D).copy(alpha = 0.92f),
                        Color(0xFF0A1424).copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF7DD3FC).copy(alpha = 0.92f),
                        Color(0xFF38BDF8).copy(alpha = 0.28f)
                    )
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
                .size(innerSize)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun SplashVersionPill() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(Color(0xFF0E2236).copy(alpha = 0.72f))
            .border(
                width = 1.dp,
                color = Color(0xFF5AC8FA).copy(alpha = 0.50f),
                shape = RoundedCornerShape(percent = 50)
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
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
