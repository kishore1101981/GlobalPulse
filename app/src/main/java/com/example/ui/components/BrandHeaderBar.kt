package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.AppThemeOption
import kotlinx.coroutines.launch
import androidx.compose.animation.Crossfade
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The four selectable PayPannu 3D glass emblem styles.
 * Single-tapping the brand logo randomly switches among all 4 models while keeping
 * left/right P letters upright and steady and animating only the central INR ₹ core.
 */
enum class BrandLogoModel {
    MODEL_1_CLASSIC_PILL,
    MODEL_2_NEON_RINGS,
    MODEL_3_PRISM_SHIELD,
    MODEL_4_KINETIC_HALO
}

/**
 * Top brand header arranged cleanly on two centered lines:
 * - Line 1: Animated PayPannu logo (rotates randomly across all 4 logo models on single tap;
 *   left & right `P` letters remain upright and steady while only the `₹` core animates)
 * - Line 2: Auto-fitted full "PayPannu" wordmark (measured dynamically via TextMeasurer
 *   against the device width & OS fontScale so it never clips or truncates to "PayPa...")
 * - Top-right: subtle version pill (vX.Y.Z)
 * - Bottom-right: subtle translucent active galaxy theme badge
 */
@Composable
fun BrandHeaderBar(
    themeOption: AppThemeOption,
    tapCountHint: Int,
    tapTarget: Int,
    secretUnlocked: Boolean,
    onLogoTap: () -> Unit,
    easterEggMessage: String? = null,
    logoModel: BrandLogoModel = BrandLogoModel.MODEL_4_KINETIC_HALO,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val scaleAnim = remember { Animatable(1f) }
    val rotationAnim = remember { Animatable(0f) }

    val targetAccent = if (themeOption == AppThemeOption.DYNAMIC) {
        MaterialTheme.colorScheme.primary
    } else {
        themeOption.logoAccentColor
    }
    val targetSecondary = if (themeOption == AppThemeOption.DYNAMIC) {
        MaterialTheme.colorScheme.secondary
    } else {
        themeOption.swatchSecondary
    }
    val targetLetter = if (themeOption == AppThemeOption.DYNAMIC) {
        MaterialTheme.colorScheme.onBackground
    } else {
        themeOption.logoLetterColor
    }

    val animatedAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(320),
        label = "logo_accent"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = targetSecondary,
        animationSpec = tween(320),
        label = "logo_secondary"
    )
    val animatedLetter by animateColorAsState(
        targetValue = targetLetter,
        animationSpec = tween(320),
        label = "logo_letter"
    )

    val wordmark = remember(animatedLetter, animatedAccent, animatedSecondary) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = animatedLetter, fontWeight = FontWeight.ExtraBold)) {
                append("Pay")
            }
            withStyle(
                SpanStyle(
                    brush = Brush.horizontalGradient(listOf(animatedAccent, animatedSecondary)),
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append("Pannu")
            }
        }
    }

    val watermarkBrush = remember(animatedAccent, animatedSecondary, animatedLetter, themeOption.isLight) {
        val alphaLeft = if (themeOption.isLight) 0.20f else 0.24f
        val alphaRight = if (themeOption.isLight) 0.44f else 0.50f
        Brush.horizontalGradient(
            colors = listOf(
                animatedSecondary.copy(alpha = alphaLeft),
                animatedAccent.copy(alpha = alphaRight),
                animatedLetter.copy(alpha = alphaRight * 0.85f)
            )
        )
    }

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val baseDisplayStyle = MaterialTheme.typography.displaySmall

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        animatedAccent.copy(alpha = if (themeOption.isLight) 0.15f else 0.20f),
                        animatedSecondary.copy(alpha = if (themeOption.isLight) 0.11f else 0.15f),
                        animatedAccent.copy(alpha = if (themeOption.isLight) 0.08f else 0.12f)
                    )
                )
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val availableW = maxWidth
            val logoWidth = (availableW * 0.36f).coerceIn(118.dp, 166.dp)
            val logoHeight = logoWidth * (38f / 66f)

            val showSecretBadge = secretUnlocked && easterEggMessage.isNullOrBlank() && tapCountHint == 0
            val reservedForBadgeDp = if (showSecretBadge) 24.dp else 0.dp
            val maxWordmarkPx = with(density) {
                (availableW - 24.dp - reservedForBadgeDp).coerceAtLeast(110.dp).roundToPx()
            }

            // Guaranteed no-clipping auto-fit across every phone width & OS fontScale
            val fittedWordmarkSizeSp = remember(
                maxWordmarkPx,
                density.fontScale,
                baseDisplayStyle.fontFamily,
                baseDisplayStyle.letterSpacing
            ) {
                var candidate = 34f
                while (candidate > 14f) {
                    val measured = textMeasurer.measure(
                        text = "PayPannu",
                        style = baseDisplayStyle.copy(
                            fontSize = candidate.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.6).sp
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                    if (!measured.hasVisualOverflow && measured.size.width <= maxWordmarkPx) {
                        break
                    }
                    candidate -= 1f
                }
                candidate.coerceAtLeast(14f).sp
            }

            // Translucent galaxy theme name tucked cleanly at the bottom-right side of logo & app name
            if (easterEggMessage.isNullOrBlank() && tapCountHint == 0) {
                Text(
                    text = themeOption.brandBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.0.sp,
                        brush = watermarkBrush
                    ),
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp)
                        .testTag("theme_watermark_label")
                )
            }

            // Foreground side-by-side identity: Animated Logo + Auto-fitted PayPannu wordmark
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch {
                            scaleAnim.snapTo(0.93f)
                            rotationAnim.snapTo(if (tapCountHint % 2 == 0) -4f else 4f)
                            launch { scaleAnim.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)) }
                            launch { rotationAnim.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)) }
                        }
                        onLogoTap()
                    }
                    .testTag("brand_logo_easter_egg")
                    .semantics {
                        contentDescription = "PayPannu logo. ${themeOption.displayName} theme. Tap to switch theme and randomize logo style."
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                PayPannuMonogram(
                    letterColor = animatedLetter,
                    accentStart = animatedAccent,
                    accentEnd = animatedSecondary,
                    isLight = themeOption.isLight,
                    glassTintA = themeOption.nebulaGlowA,
                    glassTintB = themeOption.nebulaGlowB,
                    logoModel = logoModel,
                    modifier = Modifier
                        .width(logoWidth)
                        .height(logoHeight)
                        .scale(scaleAnim.value)
                        .rotate(rotationAnim.value)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = wordmark,
                        style = baseDisplayStyle.copy(
                            fontSize = fittedWordmarkSizeSp,
                            lineHeight = fittedWordmarkSizeSp * 1.05f,
                            letterSpacing = (-0.6).sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.testTag("brand_title_paypannu")
                    )
                    if (showSecretBadge) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Secret galaxy unlocked",
                            tint = animatedAccent.copy(alpha = 0.90f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Inline 3rd-tap Tanglish Easter egg / counter
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = !easterEggMessage.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = "✨ ${easterEggMessage.orEmpty()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp
                        ),
                        color = animatedAccent,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AnimatedVisibility(
                    visible = easterEggMessage.isNullOrBlank() && tapCountHint in 1 until tapTarget,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val remaining = (tapTarget - tapCountHint).coerceAtLeast(1)
                    Text(
                        text = if (remaining == 1) "Innum oru thadava thodu macha…" else "Innum $remaining thadava thodu da…",
                        style = MaterialTheme.typography.labelSmall,
                        color = animatedAccent,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Subtle top-right app version badge
            val versionPillShape = RoundedCornerShape(percent = 50)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(versionPillShape)
                    .background(
                        animatedAccent.copy(alpha = if (themeOption.isLight) 0.14f else 0.18f)
                    )
                    .border(
                        width = 0.75.dp,
                        color = animatedAccent.copy(alpha = if (themeOption.isLight) 0.36f else 0.44f),
                        shape = versionPillShape
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp)
                    .testTag("app_version_badge")
                    .semantics {
                        contentDescription = "App version ${BuildConfig.VERSION_NAME}"
                    }
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = animatedLetter.copy(alpha = 0.90f),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Crisp subtle full-width shimmer line separating the filled header from page content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            animatedAccent.copy(alpha = 0.48f),
                            animatedSecondary.copy(alpha = 0.48f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * Animated PayPannu monogram rendering all 4 selectable logo models with steady upright
 * left & right `P` letters and continuous INR `₹` animation.
 */
@Composable
fun PayPannuMonogram(
    letterColor: Color,
    accentStart: Color,
    accentEnd: Color,
    modifier: Modifier = Modifier,
    isLight: Boolean = false,
    glassTintA: Color = accentStart,
    glassTintB: Color = accentEnd,
    logoModel: BrandLogoModel = BrandLogoModel.MODEL_4_KINETIC_HALO
) {
    val infiniteTransition = rememberInfiniteTransition(label = "paypannu_inr_animation")
    val inrHaloOrbit by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inr_halo_orbit"
    )
    val inrPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "inr_pulse"
    )
    val inrGlowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "inr_glow_phase"
    )

    val paths = remember {
        MonogramPaths(
            leftP = PathParser().parsePathString(
                "M29.6,46.6 L35.0,46.6 A4.4,4.4 0 0 1 39.4,51.0 A4.4,4.4 0 0 1 35.0,55.4 " +
                    "L32.8,55.4 L32.8,61.4 L29.6,61.4 Z " +
                    "M32.8,49.3 L32.8,52.7 L34.8,52.7 A1.7,1.7 0 0 0 36.5,51.0 A1.7,1.7 0 0 0 34.8,49.3 Z"
            ).toPath().apply { fillType = PathFillType.EvenOdd },
            rightP = PathParser().parsePathString(
                "M69.0,46.6 L74.4,46.6 A4.4,4.4 0 0 1 78.8,51.0 A4.4,4.4 0 0 1 74.4,55.4 " +
                    "L72.2,55.4 L72.2,61.4 L69.0,61.4 Z " +
                    "M72.2,49.3 L72.2,52.7 L74.2,52.7 A1.7,1.7 0 0 0 75.9,51.0 A1.7,1.7 0 0 0 74.2,49.3 Z"
            ).toPath().apply { fillType = PathFillType.EvenOdd },
            inrTop = PathParser().parsePathString("M48.4,45.0 L59.8,45.0 L58.6,47.6 L48.4,47.6 Z").toPath(),
            inrMid = PathParser().parsePathString("M48.4,49.5 L59.3,49.5 L58.1,52.0 L48.4,52.0 Z").toPath(),
            inrLeg = PathParser().parsePathString(
                "M52.1,47.0 C53.8,47.3 54.8,48.6 54.8,50.5 C54.8,52.9 53.0,54.5 49.8,54.5 " +
                    "L48.4,54.5 L48.4,56.6 L54.1,63.0 L58.5,63.0 L52.5,56.5 " +
                    "C56.0,55.9 57.9,53.6 57.9,50.5 C57.9,47.7 56.2,45.6 53.4,45.0 L50.0,45.0 Z"
            ).toPath(),
            pillClip = PathParser().parsePathString(
                "M40,35 L68,35 A19,19 0 0 1 87,54 A19,19 0 0 1 68,73 L40,73 A19,19 0 0 1 21,54 A19,19 0 0 1 40,35 Z"
            ).toPath(),
            prismShield = PathParser().parsePathString(
                "M29,35 L79,35 L87,43 L87,65 L79,73 L29,73 L21,65 L21,43 Z"
            ).toPath(),
            prismFacetLeft = PathParser().parsePathString(
                "M29,35 L46,35 L38,73 L29,73 L21,65 L21,43 Z"
            ).toPath(),
            prismFacetRight = PathParser().parsePathString(
                "M64,35 L79,35 L87,43 L87,65 L79,73 L56,73 Z"
            ).toPath(),
            topSheen = PathParser().parsePathString(
                "M40,37.5 L68,37.5 A16.5,16.5 0 0 1 84.3,51.2 Q54,55.5 23.7,51.2 A16.5,16.5 0 0 1 40,37.5 Z"
            ).toPath(),
            botGlow = PathParser().parsePathString(
                "M23.7,57.0 Q54,61.2 84.3,57.0 A16.5,16.5 0 0 1 68,70.5 L40,70.5 A16.5,16.5 0 0 1 23.7,57.0 Z"
            ).toPath(),
            specTopLeft = PathParser().parsePathString(
                "M22.2,52.2 A19,19 0 0 1 40,35.2 L68,35.2 A19,19 0 0 1 81.2,40.0"
            ).toPath(),
            specBotRight = PathParser().parsePathString(
                "M85.8,55.8 A19,19 0 0 1 68,72.8 L40,72.8 A19,19 0 0 1 26.8,68.0"
            ).toPath(),
            bevelTopRight = PathParser().parsePathString(
                "M76.5,36.8 A19,19 0 0 1 86.8,54 A19,19 0 0 1 82.8,65.2"
            ).toPath(),
            bevelBotLeft = PathParser().parsePathString(
                "M31.5,71.2 A19,19 0 0 1 21.2,54 A19,19 0 0 1 25.2,42.8"
            ).toPath()
        )
    }

    Crossfade(
        targetState = logoModel,
        animationSpec = tween(260),
        modifier = modifier,
        label = "logo_model_crossfade"
    ) { activeModel ->
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Artwork occupies x:[21..87] (width=66), y:[35..73] (height=38)
            val scaleX = size.width / 66f
            val scaleY = size.height / 38f
            val uniformScale = minOf(scaleX, scaleY)
            val offsetX = (size.width - 66f * uniformScale) / 2f - 21f * uniformScale
            val offsetY = (size.height - 38f * uniformScale) / 2f - 35f * uniformScale

            val shimmerHighlight = lerp(accentStart, Color.White, 0.35f + 0.45f * inrGlowPhase)
            val accentBrush = Brush.linearGradient(
                colors = listOf(accentStart, shimmerHighlight, accentEnd),
                start = Offset(48f, 44f + 6f * inrGlowPhase),
                end = Offset(60f, 64f - 4f * inrGlowPhase)
            )
            val glassBodyBrush = Brush.linearGradient(
                colors = listOf(
                    if (isLight) Color.White.copy(alpha = 0.56f) else glassTintA.copy(alpha = 0.38f),
                    if (isLight) Color(0xFFEEF5FF).copy(alpha = 0.30f) else Color(0xFF090D18).copy(alpha = 0.28f),
                    glassTintB.copy(alpha = if (isLight) 0.38f else 0.34f)
                ),
                start = Offset(21f, 35f),
                end = Offset(87f, 73f)
            )
            val topSheenBrush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isLight) 0.60f else 0.36f),
                    Color.Transparent
                ),
                startY = 37f,
                endY = 55f
            )
            val botGlowBrush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    (if (isLight) glassTintB else accentStart).copy(alpha = 0.30f)
                ),
                startY = 57f,
                endY = 71f
            )
            val inrCenter = Offset(54f, 54f)
            val inrHaloBrush = Brush.radialGradient(
                colors = listOf(
                    accentStart.copy(alpha = 0.36f + 0.30f * inrGlowPhase),
                    accentEnd.copy(alpha = 0.16f * inrGlowPhase),
                    Color.Transparent
                ),
                center = inrCenter,
                radius = 13.5f + 2.5f * inrGlowPhase
            )
            val specTopBrush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.96f),
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.92f)
                ),
                start = Offset(22f, 46f),
                end = Offset(80f, 39f)
            )
            val specBotBrush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.96f),
                    Color.White.copy(alpha = 0.32f),
                    Color.White.copy(alpha = 0.90f)
                ),
                start = Offset(86f, 56f),
                end = Offset(28f, 69f)
            )
            val rimDark = if (isLight) Color(0xFF1E2F4D).copy(alpha = 0.38f) else Color(0xFF05070E).copy(alpha = 0.58f)
            val textShadowColor = if (isLight) Color.White.copy(alpha = 0.50f) else Color.Black.copy(alpha = 0.60f)

            withTransform({
                translate(left = offsetX, top = offsetY)
                scale(scaleX = uniformScale, scaleY = uniformScale, pivot = Offset.Zero)
            }) {
                when (activeModel) {
                    BrandLogoModel.MODEL_1_CLASSIC_PILL -> {
                        // Model 1: Classic 3D frosted pill capsule + diagonal specular gleam + glowing ₹
                        drawRoundRect(
                            color = Color.Black.copy(alpha = if (isLight) 0.16f else 0.36f),
                            topLeft = Offset(21f, 37.4f),
                            size = Size(66f, 38f),
                            cornerRadius = CornerRadius(19f, 19f)
                        )
                        drawPath(path = paths.pillClip, brush = glassBodyBrush)
                        clipPath(path = paths.pillClip) {
                            drawPath(path = paths.topSheen, brush = topSheenBrush)
                            drawPath(path = paths.botGlow, brush = botGlowBrush)
                            drawCircle(brush = inrHaloBrush, radius = 15.5f, center = inrCenter)
                        }
                        drawPath(path = paths.pillClip, color = rimDark, style = Stroke(width = 1.3f))
                        drawPath(path = paths.specTopLeft, brush = specTopBrush, style = Stroke(width = 1.3f, cap = StrokeCap.Round))
                        drawPath(path = paths.specBotRight, brush = specBotBrush, style = Stroke(width = 1.2f, cap = StrokeCap.Round))
                        // Subtle static divider ticks flanking ₹
                        drawLine(
                            color = accentStart.copy(alpha = 0.45f),
                            start = Offset(44.5f, 46.5f),
                            end = Offset(44.5f, 61.5f),
                            strokeWidth = 0.9f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = accentEnd.copy(alpha = 0.45f),
                            start = Offset(63.5f, 46.5f),
                            end = Offset(63.5f, 61.5f),
                            strokeWidth = 0.9f,
                            cap = StrokeCap.Round
                        )
                    }

                    BrandLogoModel.MODEL_2_NEON_RINGS -> {
                        // Model 2: Glowing dual neon border emblem with counter-rotating inner neon arcs around ₹
                        drawRoundRect(
                            color = accentStart.copy(alpha = if (isLight) 0.20f else 0.26f),
                            topLeft = Offset(20.2f, 34.2f),
                            size = Size(67.6f, 39.6f),
                            cornerRadius = CornerRadius(19.8f, 19.8f),
                            style = Stroke(width = 2.6f)
                        )
                        drawPath(path = paths.pillClip, brush = glassBodyBrush)
                        clipPath(path = paths.pillClip) {
                            drawPath(path = paths.topSheen, brush = topSheenBrush)
                            drawCircle(brush = inrHaloBrush, radius = 16.5f, center = inrCenter)
                        }
                        drawRoundRect(
                            brush = Brush.horizontalGradient(listOf(accentStart, accentEnd, accentStart)),
                            topLeft = Offset(21f, 35f),
                            size = Size(66f, 38f),
                            cornerRadius = CornerRadius(19f, 19f),
                            style = Stroke(width = 1.55f)
                        )
                        // Subtle static ring brackets around upright P & P
                        drawCircle(color = accentStart.copy(alpha = 0.35f), radius = 9.2f, center = Offset(34.2f, 54f), style = Stroke(width = 0.95f))
                        drawCircle(color = accentEnd.copy(alpha = 0.35f), radius = 9.2f, center = Offset(73.8f, 54f), style = Stroke(width = 0.95f))
                        // Dual counter-rotating neon arcs around central ₹
                        val rOuter = 13.0f
                        val rInner = 10.6f
                        rotate(degrees = inrHaloOrbit, pivot = inrCenter) {
                            drawArc(
                                color = accentStart,
                                startAngle = -55f,
                                sweepAngle = 110f,
                                useCenter = false,
                                topLeft = Offset(inrCenter.x - rOuter, inrCenter.y - rOuter),
                                size = Size(rOuter * 2f, rOuter * 2f),
                                style = Stroke(width = 1.6f, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = accentEnd,
                                startAngle = 125f,
                                sweepAngle = 110f,
                                useCenter = false,
                                topLeft = Offset(inrCenter.x - rOuter, inrCenter.y - rOuter),
                                size = Size(rOuter * 2f, rOuter * 2f),
                                style = Stroke(width = 1.6f, cap = StrokeCap.Round)
                            )
                        }
                        rotate(degrees = -inrHaloOrbit * 0.75f, pivot = inrCenter) {
                            drawArc(
                                color = Color.White.copy(alpha = 0.85f),
                                startAngle = 25f,
                                sweepAngle = 80f,
                                useCenter = false,
                                topLeft = Offset(inrCenter.x - rInner, inrCenter.y - rInner),
                                size = Size(rInner * 2f, rInner * 2f),
                                style = Stroke(width = 1.15f, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = accentStart.copy(alpha = 0.85f),
                                startAngle = 205f,
                                sweepAngle = 80f,
                                useCenter = false,
                                topLeft = Offset(inrCenter.x - rInner, inrCenter.y - rInner),
                                size = Size(rInner * 2f, rInner * 2f),
                                style = Stroke(width = 1.15f, cap = StrokeCap.Round)
                            )
                        }
                    }

                    BrandLogoModel.MODEL_3_PRISM_SHIELD -> {
                        // Model 3: Sculpted faceted crystal-prism badge + rotating diamond sparkle halo around ₹
                        withTransform({ translate(top = 2.2f) }) {
                            drawPath(path = paths.prismShield, color = Color.Black.copy(alpha = if (isLight) 0.16f else 0.36f))
                        }
                        drawPath(path = paths.prismShield, brush = glassBodyBrush)
                        clipPath(path = paths.prismShield) {
                            drawPath(path = paths.prismFacetLeft, color = Color.White.copy(alpha = if (isLight) 0.32f else 0.14f))
                            drawPath(path = paths.prismFacetRight, color = accentEnd.copy(alpha = 0.18f))
                            drawPath(path = paths.topSheen, brush = topSheenBrush)
                            drawCircle(brush = inrHaloBrush, radius = 16.0f, center = inrCenter)
                        }
                        drawPath(
                            path = paths.prismShield,
                            brush = Brush.linearGradient(
                                colors = listOf(Color.White.copy(alpha = 0.90f), accentStart.copy(alpha = 0.75f), accentEnd.copy(alpha = 0.85f)),
                                start = Offset(21f, 35f),
                                end = Offset(87f, 73f)
                            ),
                            style = Stroke(width = 1.45f)
                        )
                        // Rotating 4-node starlight diamond orbit centered around ₹
                        val prismOrbitR = 12.4f
                        rotate(degrees = inrHaloOrbit, pivot = inrCenter) {
                            drawCircle(
                                color = accentStart.copy(alpha = 0.32f),
                                radius = prismOrbitR,
                                center = inrCenter,
                                style = Stroke(width = 0.9f)
                            )
                            for (i in 0 until 4) {
                                val rad = (i * 90.0) * PI / 180.0
                                drawCircle(
                                    color = if (i % 2 == 0) letterColor else accentStart,
                                    radius = if (i % 2 == 0) 1.45f else 1.2f,
                                    center = Offset(
                                        x = inrCenter.x + prismOrbitR * cos(rad).toFloat(),
                                        y = inrCenter.y + prismOrbitR * sin(rad).toFloat()
                                    )
                                )
                            }
                        }
                    }

                    BrandLogoModel.MODEL_4_KINETIC_HALO -> {
                        // Model 4: Frosted 3D glass pill + spinning glowing orbital halo strictly around ₹
                        drawRoundRect(
                            color = Color.Black.copy(alpha = if (isLight) 0.18f else 0.38f),
                            topLeft = Offset(21f, 37.4f),
                            size = Size(66f, 38f),
                            cornerRadius = CornerRadius(19f, 19f)
                        )
                        drawPath(path = paths.pillClip, brush = glassBodyBrush)
                        clipPath(path = paths.pillClip) {
                            drawPath(path = paths.topSheen, brush = topSheenBrush)
                            drawPath(path = paths.botGlow, brush = botGlowBrush)
                            drawCircle(brush = inrHaloBrush, radius = 15.5f, center = inrCenter)
                        }
                        drawPath(path = paths.pillClip, color = rimDark, style = Stroke(width = 1.3f))
                        drawPath(path = paths.bevelTopRight, color = rimDark, style = Stroke(width = 1.0f, cap = StrokeCap.Round))
                        drawPath(path = paths.bevelBotLeft, color = rimDark, style = Stroke(width = 1.0f, cap = StrokeCap.Round))
                        drawPath(path = paths.specTopLeft, brush = specTopBrush, style = Stroke(width = 1.25f, cap = StrokeCap.Round))
                        drawPath(path = paths.specBotRight, brush = specBotBrush, style = Stroke(width = 1.15f, cap = StrokeCap.Round))

                        val inrHaloR = 12.6f
                        drawCircle(
                            color = accentStart.copy(alpha = if (isLight) 0.22f else 0.28f),
                            radius = inrHaloR,
                            center = inrCenter,
                            style = Stroke(width = 0.9f)
                        )
                        rotate(degrees = inrHaloOrbit, pivot = inrCenter) {
                            drawArc(
                                color = accentStart,
                                startAngle = -65f,
                                sweepAngle = 115f,
                                useCenter = false,
                                topLeft = Offset(inrCenter.x - inrHaloR, inrCenter.y - inrHaloR),
                                size = Size(inrHaloR * 2f, inrHaloR * 2f),
                                style = Stroke(width = 1.75f, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = accentEnd.copy(alpha = 0.90f),
                                startAngle = 115f,
                                sweepAngle = 115f,
                                useCenter = false,
                                topLeft = Offset(inrCenter.x - inrHaloR, inrCenter.y - inrHaloR),
                                size = Size(inrHaloR * 2f, inrHaloR * 2f),
                                style = Stroke(width = 1.45f, cap = StrokeCap.Round)
                            )
                            val dotAngle1 = Math.toRadians(50.0)
                            val dotAngle2 = Math.toRadians(230.0)
                            drawCircle(
                                color = letterColor,
                                radius = 1.3f,
                                center = Offset(
                                    x = inrCenter.x + inrHaloR * cos(dotAngle1).toFloat(),
                                    y = inrCenter.y + inrHaloR * sin(dotAngle1).toFloat()
                                )
                            )
                            drawCircle(
                                color = shimmerHighlight,
                                radius = 1.2f,
                                center = Offset(
                                    x = inrCenter.x + inrHaloR * cos(dotAngle2).toFloat(),
                                    y = inrCenter.y + inrHaloR * sin(dotAngle2).toFloat()
                                )
                            )
                        }
                    }
                }

                // Stationary upright Left & Right P letters in all 4 models
                withTransform({ translate(top = 0.9f) }) {
                    drawPath(path = paths.leftP, color = textShadowColor)
                    drawPath(path = paths.rightP, color = textShadowColor)
                }
                drawPath(path = paths.leftP, color = letterColor)
                drawPath(path = paths.rightP, color = letterColor)

                // Animated pulsing & shimmering central INR ₹ logo in all 4 models
                scale(scaleX = inrPulse, scaleY = inrPulse, pivot = inrCenter) {
                    withTransform({ translate(top = 1.0f) }) {
                        drawPath(path = paths.inrTop, color = textShadowColor)
                        drawPath(path = paths.inrMid, color = textShadowColor)
                        drawPath(path = paths.inrLeg, color = textShadowColor)
                    }
                    drawPath(path = paths.inrTop, brush = accentBrush)
                    drawPath(path = paths.inrMid, brush = accentBrush)
                    drawPath(path = paths.inrLeg, brush = accentBrush)
                }
            }
        }
    }
}

private data class MonogramPaths(
    val leftP: Path,
    val rightP: Path,
    val inrTop: Path,
    val inrMid: Path,
    val inrLeg: Path,
    val pillClip: Path,
    val prismShield: Path,
    val prismFacetLeft: Path,
    val prismFacetRight: Path,
    val topSheen: Path,
    val botGlow: Path,
    val specTopLeft: Path,
    val specBotRight: Path,
    val bevelTopRight: Path,
    val bevelBotLeft: Path
)
