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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.AppThemeOption
import kotlinx.coroutines.launch

/**
 * Full-width top brand header featuring the theme-adaptive flat-vector P-₹-P pill monogram
 * and PayPannu wordmark. Single tap on the logo cycles Galaxy Glass themes; every 3rd tap
 * unlocks/triggers a pure-Tanglish Easter egg.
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        animatedAccent.copy(alpha = if (themeOption.isLight) 0.14f else 0.18f),
                        animatedSecondary.copy(alpha = if (themeOption.isLight) 0.10f else 0.14f),
                        animatedAccent.copy(alpha = if (themeOption.isLight) 0.08f else 0.10f)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            // Full-width responsive flat-vector P-₹-P logo & PayPannu wordmark (3-tap Tanglish Easter egg)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch {
                            scale.snapTo(0.92f)
                            rotation.snapTo(if (tapCountHint % 2 == 0) -5f else 5f)
                            launch { scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)) }
                            launch { rotation.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)) }
                        }
                        onLogoTap()
                    }
                    .testTag("brand_logo_easter_egg")
                    .semantics {
                        contentDescription = "${themeOption.launcherLabel} logo. Tap to change theme; every 3rd tap gives a Tanglish surprise."
                    }
            ) {
                val availableW = maxWidth
                val logoWidth = (availableW * 0.31f).coerceIn(82.dp, 128.dp)
                val logoHeight = logoWidth * (40f / 64f)
                val gap = (availableW * 0.032f).coerceIn(8.dp, 14.dp)
                val wordmarkSize = (availableW.value * 0.105f).coerceIn(24f, 38f).sp

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    PayPannuMonogram(
                        letterColor = animatedLetter,
                        accentStart = animatedAccent,
                        accentEnd = animatedSecondary,
                        modifier = Modifier
                            .width(logoWidth)
                            .height(logoHeight)
                            .scale(scale.value)
                            .rotate(rotation.value)
                    )
                    Spacer(modifier = Modifier.width(gap))
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = wordmark,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = wordmarkSize,
                                lineHeight = wordmarkSize * 1.05f,
                                letterSpacing = (-0.5).sp
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        AnimatedVisibility(
                            visible = easterEggMessage.isNullOrBlank() && tapCountHint == 0,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = themeOption.brandBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 2.0.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = animatedAccent.copy(alpha = 0.92f),
                                    maxLines = 1
                                )
                                if (secretUnlocked) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "Secret galaxy unlocked",
                                        tint = animatedAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subtle top-right app version badge
            val versionPillShape = RoundedCornerShape(percent = 50)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(versionPillShape)
                    .background(
                        animatedAccent.copy(alpha = if (themeOption.isLight) 0.12f else 0.16f)
                    )
                    .border(
                        width = 0.75.dp,
                        color = animatedAccent.copy(alpha = if (themeOption.isLight) 0.35f else 0.42f),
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
                    color = animatedLetter.copy(alpha = 0.88f),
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
                            animatedAccent.copy(alpha = 0.45f),
                            animatedSecondary.copy(alpha = 0.45f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * Pure flat-vector P-₹-P monogram framed by a thick pill-shaped oval outline.
 * Transparent center and background so it blends seamlessly onto every theme.
 */
@Composable
fun PayPannuMonogram(
    letterColor: Color,
    accentStart: Color,
    accentEnd: Color,
    modifier: Modifier = Modifier
) {
    val paths = remember {
        MonogramPaths(
            pillRing = PathParser().parsePathString(
                "M42,34 L66,34 A20,20 0 0 1 86,54 A20,20 0 0 1 66,74 " +
                    "L42,74 A20,20 0 0 1 22,54 A20,20 0 0 1 42,34 Z " +
                    "M42,38 L66,38 A16,16 0 0 1 82,54 A16,16 0 0 1 66,70 " +
                    "L42,70 A16,16 0 0 1 26,54 A16,16 0 0 1 42,38 Z"
            ).toPath().apply { fillType = PathFillType.EvenOdd },
            leftP = PathParser().parsePathString(
                "M32.5,44 L39.4,44 A5.8,5.8 0 0 1 45.2,49.8 A5.8,5.8 0 0 1 39.4,55.6 " +
                    "L36.5,55.6 L36.5,64 L32.5,64 Z " +
                    "M36.5,47.4 L36.5,52.2 L39.1,52.2 A2.4,2.4 0 0 0 41.5,49.8 A2.4,2.4 0 0 0 39.1,47.4 Z"
            ).toPath().apply { fillType = PathFillType.EvenOdd },
            rightP = PathParser().parsePathString(
                "M62.8,44 L69.7,44 A5.8,5.8 0 0 1 75.5,49.8 A5.8,5.8 0 0 1 69.7,55.6 " +
                    "L66.8,55.6 L66.8,64 L62.8,64 Z " +
                    "M66.8,47.4 L66.8,52.2 L69.4,52.2 A2.4,2.4 0 0 0 71.8,49.8 A2.4,2.4 0 0 0 69.4,47.4 Z"
            ).toPath().apply { fillType = PathFillType.EvenOdd },
            inrTop = PathParser().parsePathString("M48.0,44 L60.2,44 L59.0,46.9 L48.0,46.9 Z").toPath(),
            inrMid = PathParser().parsePathString("M48.0,48.9 L59.6,48.9 L58.4,51.7 L48.0,51.7 Z").toPath(),
            inrLeg = PathParser().parsePathString(
                "M52.0,46.2 C53.9,46.6 54.9,48.0 54.9,50.0 C54.9,52.7 53.0,54.4 49.4,54.4 " +
                    "L48.0,54.4 L48.0,56.8 L54.2,64.0 L58.8,64.0 L52.4,56.7 " +
                    "C56.1,56.0 58.2,53.5 58.2,50.0 C58.2,47.0 56.4,44.7 53.4,44.0 L49.8,44.0 Z"
            ).toPath()
        )
    }

    Canvas(modifier = modifier) {
        // Source art occupies x:[22..86] (width=64), y:[34..74] (height=40)
        val scaleX = size.width / 64f
        val scaleY = size.height / 40f
        val uniformScale = minOf(scaleX, scaleY)
        val offsetX = (size.width - 64f * uniformScale) / 2f - 22f * uniformScale
        val offsetY = (size.height - 40f * uniformScale) / 2f - 34f * uniformScale

        val accentBrush = Brush.linearGradient(
            colors = listOf(accentStart, accentEnd),
            start = Offset(22f, 34f),
            end = Offset(86f, 74f)
        )

        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = uniformScale, scaleY = uniformScale, pivot = Offset.Zero)
        }) {
            drawPath(path = paths.pillRing, brush = accentBrush)
            drawPath(path = paths.leftP, color = letterColor)
            drawPath(path = paths.rightP, color = letterColor)
            drawPath(path = paths.inrTop, brush = accentBrush)
            drawPath(path = paths.inrMid, brush = accentBrush)
            drawPath(path = paths.inrLeg, brush = accentBrush)
        }
    }
}

private data class MonogramPaths(
    val pillRing: androidx.compose.ui.graphics.Path,
    val leftP: androidx.compose.ui.graphics.Path,
    val rightP: androidx.compose.ui.graphics.Path,
    val inrTop: androidx.compose.ui.graphics.Path,
    val inrMid: androidx.compose.ui.graphics.Path,
    val inrLeg: androidx.compose.ui.graphics.Path
)
