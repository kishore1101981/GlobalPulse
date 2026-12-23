package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.AppThemeOption
import kotlinx.coroutines.launch

/**
 * Full-width top brand header featuring the 3D liquid-glass P-₹-P pill monogram
 * and PayPannu wordmark spanning edge-to-edge, with the active galaxy theme name
 * rendered as a translucent watermark in the background.
 * Single tap on the logo cycles Galaxy Glass themes silently; every 3rd tap shows
 * a pure-Tanglish Easter egg inline (no bottom popup).
 */
@Composable
fun BrandHeaderBar(
    themeOption: AppThemeOption,
    tapCountHint: Int,
    tapTarget: Int,
    secretUnlocked: Boolean,
    onLogoTap: () -> Unit,
    easterEggMessage: String? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }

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
        val alphaLeft = if (themeOption.isLight) 0.18f else 0.22f
        val alphaRight = if (themeOption.isLight) 0.42f else 0.48f
        Brush.horizontalGradient(
            colors = listOf(
                animatedSecondary.copy(alpha = alphaLeft),
                animatedAccent.copy(alpha = alphaRight),
                animatedLetter.copy(alpha = alphaRight * 0.85f)
            )
        )
    }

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
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            val availableW = maxWidth
            val logoWidth = (availableW * 0.35f).coerceIn(104.dp, 186.dp)
            val logoHeight = logoWidth * (36f / 66f)
            val gap = (availableW * 0.024f).coerceIn(8.dp, 16.dp)
            val remainingW = (availableW - logoWidth - gap).coerceAtLeast(120.dp)
            val wordmarkSize = (remainingW.value / 4.85f).coerceIn(24f, 54f).sp

            // Translucent galaxy theme name tucked cleanly at the bottom-right side of logo & app name
            if (easterEggMessage.isNullOrBlank() && tapCountHint == 0) {
                Text(
                    text = themeOption.brandBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.2.sp,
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

            // Foreground full-width 3D glass pill logo + PayPannu wordmark
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 12.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch {
                            scale.snapTo(0.93f)
                            rotation.snapTo(if (tapCountHint % 2 == 0) -4f else 4f)
                            launch { scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)) }
                            launch { rotation.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)) }
                        }
                        onLogoTap()
                    }
                    .testTag("brand_logo_easter_egg")
                    .semantics {
                        contentDescription = "${themeOption.launcherLabel} logo. ${themeOption.displayName} theme. Tap to change theme; every 3rd tap gives a Tanglish surprise."
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PayPannuMonogram(
                        letterColor = animatedLetter,
                        accentStart = animatedAccent,
                        accentEnd = animatedSecondary,
                        isLight = themeOption.isLight,
                        glassTintA = themeOption.nebulaGlowA,
                        glassTintB = themeOption.nebulaGlowB,
                        modifier = Modifier
                            .width(logoWidth)
                            .height(logoHeight)
                            .scale(scale.value)
                            .rotate(rotation.value)
                    )
                    Spacer(modifier = Modifier.width(gap))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = wordmark,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = wordmarkSize,
                                lineHeight = wordmarkSize * 1.02f,
                                letterSpacing = (-0.8).sp
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (secretUnlocked && easterEggMessage.isNullOrBlank() && tapCountHint == 0) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Secret galaxy unlocked",
                            tint = animatedAccent.copy(alpha = 0.85f),
                            modifier = Modifier
                                .padding(start = 2.dp)
                                .size(15.dp)
                        )
                    }
                }

                // Inline 3rd-tap Tanglish Easter egg (no bottom popup)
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
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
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
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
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
 * 3D liquid-glass frosted capsule monogram framing P-₹-P with translucent galaxy tint,
 * curved dome sheen, dark refractive edge bevel, bright white specular rim arcs,
 * and crisp high-contrast lettering per theme.
 */
@Composable
fun PayPannuMonogram(
    letterColor: Color,
    accentStart: Color,
    accentEnd: Color,
    modifier: Modifier = Modifier,
    isLight: Boolean = false,
    glassTintA: Color = accentStart,
    glassTintB: Color = accentEnd
) {
    val paths = remember {
        MonogramPaths(
            leftP = PathParser().parsePathString(
                "M32.0,44 L39.2,44 A5.8,5.8 0 0 1 45.0,49.8 A5.8,5.8 0 0 1 39.2,55.6 " +
                    "L36.1,55.6 L36.1,64 L32.0,64 Z " +
                    "M36.1,47.4 L36.1,52.2 L38.9,52.2 A2.4,2.4 0 0 0 41.3,49.8 A2.4,2.4 0 0 0 38.9,47.4 Z"
            ).toPath().apply { fillType = PathFillType.EvenOdd },
            rightP = PathParser().parsePathString(
                "M63.0,44 L70.2,44 A5.8,5.8 0 0 1 76.0,49.8 A5.8,5.8 0 0 1 70.2,55.6 " +
                    "L67.1,55.6 L67.1,64 L63.0,64 Z " +
                    "M67.1,47.4 L67.1,52.2 L69.9,52.2 A2.4,2.4 0 0 0 72.3,49.8 A2.4,2.4 0 0 0 69.9,47.4 Z"
            ).toPath().apply { fillType = PathFillType.EvenOdd },
            inrTop = PathParser().parsePathString("M47.8,44 L60.4,44 L59.1,46.9 L47.8,46.9 Z").toPath(),
            inrMid = PathParser().parsePathString("M47.8,48.9 L59.8,48.9 L58.5,51.7 L47.8,51.7 Z").toPath(),
            inrLeg = PathParser().parsePathString(
                "M51.9,46.2 C53.8,46.6 54.8,48.0 54.8,50.0 C54.8,52.7 52.9,54.4 49.3,54.4 " +
                    "L47.8,54.4 L47.8,56.8 L54.1,64.0 L58.9,64.0 L52.3,56.7 " +
                    "C56.1,56.0 58.2,53.5 58.2,50.0 C58.2,47.0 56.4,44.7 53.3,44.0 L49.6,44.0 Z"
            ).toPath(),
            pillClip = PathParser().parsePathString(
                "M39,36 L69,36 A18,18 0 0 1 87,54 A18,18 0 0 1 69,72 L39,72 A18,18 0 0 1 21,54 A18,18 0 0 1 39,36 Z"
            ).toPath(),
            topSheen = PathParser().parsePathString(
                "M39,38.5 L69,38.5 A15.5,15.5 0 0 1 84.3,51.5 Q54,55.5 23.7,51.5 A15.5,15.5 0 0 1 39,38.5 Z"
            ).toPath(),
            botGlow = PathParser().parsePathString(
                "M23.7,57.0 Q54,61.0 84.3,57.0 A15.5,15.5 0 0 1 69,69.5 L39,69.5 A15.5,15.5 0 0 1 23.7,57.0 Z"
            ).toPath(),
            specTopLeft = PathParser().parsePathString(
                "M22.2,52.5 A18,18 0 0 1 39,36.2 L69,36.2 A18,18 0 0 1 81.2,40.8"
            ).toPath(),
            specBotRight = PathParser().parsePathString(
                "M85.8,55.5 A18,18 0 0 1 69,71.8 L39,71.8 A18,18 0 0 1 26.8,67.2"
            ).toPath(),
            bevelTopRight = PathParser().parsePathString(
                "M76.5,37.8 A18,18 0 0 1 86.8,54 A18,18 0 0 1 82.8,65.2"
            ).toPath(),
            bevelBotLeft = PathParser().parsePathString(
                "M31.5,70.2 A18,18 0 0 1 21.2,54 A18,18 0 0 1 25.2,42.8"
            ).toPath()
        )
    }

    Canvas(modifier = modifier) {
        // Capsule art occupies x:[21..87] (width=66), y:[36..72] (height=36)
        val scaleX = size.width / 66f
        val scaleY = size.height / 36f
        val uniformScale = minOf(scaleX, scaleY)
        val offsetX = (size.width - 66f * uniformScale) / 2f - 21f * uniformScale
        val offsetY = (size.height - 36f * uniformScale) / 2f - 36f * uniformScale

        val accentBrush = Brush.linearGradient(
            colors = listOf(accentStart, accentEnd),
            start = Offset(47f, 44f),
            end = Offset(61f, 64f)
        )
        val glassBodyBrush = Brush.linearGradient(
            colors = listOf(
                if (isLight) Color.White.copy(alpha = 0.50f) else glassTintA.copy(alpha = 0.36f),
                if (isLight) Color(0xFFEEF5FF).copy(alpha = 0.28f) else Color(0xFF0A1020).copy(alpha = 0.26f),
                glassTintB.copy(alpha = if (isLight) 0.36f else 0.32f)
            ),
            start = Offset(21f, 36f),
            end = Offset(87f, 72f)
        )
        val topSheenBrush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLight) 0.58f else 0.34f),
                Color.Transparent
            ),
            startY = 38f,
            endY = 55f
        )
        val botGlowBrush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                (if (isLight) glassTintB else accentStart).copy(alpha = 0.28f)
            ),
            startY = 57f,
            endY = 70f
        )
        val specTopBrush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.96f),
                Color.White.copy(alpha = 0.32f),
                Color.White.copy(alpha = 0.92f)
            ),
            start = Offset(22f, 48f),
            end = Offset(81f, 38f)
        )
        val specBotBrush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.96f),
                Color.White.copy(alpha = 0.30f),
                Color.White.copy(alpha = 0.90f)
            ),
            start = Offset(86f, 56f),
            end = Offset(27f, 69f)
        )
        val rimDark = if (isLight) Color(0xFF1E2F4D).copy(alpha = 0.38f) else Color(0xFF05070E).copy(alpha = 0.58f)
        val textShadowColor = if (isLight) Color.White.copy(alpha = 0.48f) else Color.Black.copy(alpha = 0.56f)

        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = uniformScale, scaleY = uniformScale, pivot = Offset.Zero)
        }) {
            // Soft depth drop shadow beneath the 3D capsule
            drawRoundRect(
                color = Color.Black.copy(alpha = if (isLight) 0.16f else 0.36f),
                topLeft = Offset(21f, 38.0f),
                size = Size(66f, 36f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            // Translucent frosted glass body
            drawPath(path = paths.pillClip, brush = glassBodyBrush)

            // Interior curved glass reflections
            clipPath(path = paths.pillClip) {
                drawPath(path = paths.topSheen, brush = topSheenBrush)
                drawPath(path = paths.botGlow, brush = botGlowBrush)
            }

            // Refractive glass edge bevel
            drawPath(
                path = paths.pillClip,
                color = rimDark,
                style = Stroke(width = 1.25f)
            )
            drawPath(
                path = paths.bevelTopRight,
                color = rimDark,
                style = Stroke(width = 1.0f, cap = StrokeCap.Round)
            )
            drawPath(
                path = paths.bevelBotLeft,
                color = rimDark,
                style = Stroke(width = 1.0f, cap = StrokeCap.Round)
            )

            // Bright white 3D rim highlights matching frosted glass reference
            drawPath(
                path = paths.specTopLeft,
                brush = specTopBrush,
                style = Stroke(width = 1.2f, cap = StrokeCap.Round)
            )
            drawPath(
                path = paths.specBotRight,
                brush = specBotBrush,
                style = Stroke(width = 1.1f, cap = StrokeCap.Round)
            )

            // Subtle refractive text shadow so P-₹-P stays readable on every galaxy theme
            withTransform({ translate(top = 1.0f) }) {
                drawPath(path = paths.leftP, color = textShadowColor)
                drawPath(path = paths.rightP, color = textShadowColor)
                drawPath(path = paths.inrTop, color = textShadowColor)
                drawPath(path = paths.inrMid, color = textShadowColor)
                drawPath(path = paths.inrLeg, color = textShadowColor)
            }

            // Crisp foreground P-₹-P monogram
            drawPath(path = paths.leftP, color = letterColor)
            drawPath(path = paths.rightP, color = letterColor)
            drawPath(path = paths.inrTop, brush = accentBrush)
            drawPath(path = paths.inrMid, brush = accentBrush)
            drawPath(path = paths.inrLeg, brush = accentBrush)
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
    val topSheen: Path,
    val botGlow: Path,
    val specTopLeft: Path,
    val specBotRight: Path,
    val bevelTopRight: Path,
    val bevelBotLeft: Path
)

