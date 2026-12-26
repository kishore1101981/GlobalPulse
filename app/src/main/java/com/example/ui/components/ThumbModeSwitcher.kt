package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppMode

private data class ModeTabSpec(
    val mode: AppMode,
    val labelRes: Int,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String
)

private val ModeSpecs = listOf(
    ModeTabSpec(AppMode.FLIGHTS, R.string.mode_flights, Icons.Rounded.Flight, Icons.Outlined.Flight, "mode_flights"),
    ModeTabSpec(AppMode.LIVE_MAP, R.string.mode_live_map, Icons.Rounded.Map, Icons.Outlined.Map, "mode_live_map"),
    ModeTabSpec(AppMode.TIME, R.string.mode_time, Icons.Rounded.Schedule, Icons.Outlined.Schedule, "mode_time"),
    ModeTabSpec(AppMode.CONVERT, R.string.mode_convert, Icons.Rounded.CurrencyExchange, Icons.Outlined.CurrencyExchange, "mode_convert"),
    ModeTabSpec(AppMode.TRANSLATE, R.string.mode_translate, Icons.Rounded.Translate, Icons.Outlined.Translate, "mode_translate")
)

/**
 * Floating iOS Liquid Glass dock inspired by the Obsidian Globe & Aurora Frost references:
 * Active tab sits inside a luminous radial glowing pill with Material ripple and haptics.
 */
@Composable
fun ThumbModeSwitcher(
    activeMode: AppMode,
    onSelectMode: (AppMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val dockShape = RoundedCornerShape(percent = 50)
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val primaryGlowColor = MaterialTheme.colorScheme.primary
    val glowTransition = rememberInfiniteTransition(label = "tab_dock_glow")
    val glowPulse by glowTransition.animateFloat(
        initialValue = 0.38f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tab_dock_glow_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dockShape)
                .background(
                    if (isLight) Color.White.copy(alpha = 0.94f)
                    else Color(0xFF0E0E10).copy(alpha = 0.96f)
                )
                .border(
                    width = 0.9.dp,
                    color = if (isLight) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.16f),
                    shape = dockShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModeSpecs.forEach { spec ->
                    val isSelected = spec.mode == activeMode
                    val itemShape = RoundedCornerShape(percent = 50)
                    val tabScale by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (isSelected) 1.05f else 0.96f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "tab_bounce_scale"
                    )
                    val iconOffsetY by androidx.compose.animation.core.animateDpAsState(
                        targetValue = if (isSelected) (-1.5).dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "tab_icon_bounce_y"
                    )

                    val activeFg = if (isLight) Color.White else Color.Black
                    val inactiveFg = if (isLight) {
                        Color(0xFF52525B)
                    } else {
                        Color(0xFFA1A1AA)
                    }
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) activeFg else inactiveFg,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "mode_pill_fg"
                    )
                    val label = stringResource(spec.labelRes)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .drawBehind {
                                val haloRadius = size.maxDimension * (if (isSelected) 0.68f + 0.16f * glowPulse else 0.56f + 0.14f * glowPulse)
                                val centerAlpha = if (isSelected) {
                                    (if (isLight) 0.42f else 0.60f) * glowPulse
                                } else {
                                    (if (isLight) 0.22f else 0.34f) * glowPulse
                                }
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            primaryGlowColor.copy(alpha = centerAlpha),
                                            primaryGlowColor.copy(alpha = centerAlpha * 0.42f),
                                            Color.Transparent
                                        ),
                                        center = center,
                                        radius = haloRadius
                                    ),
                                    radius = haloRadius,
                                    center = center
                                )
                            }
                            .clip(itemShape)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .background(color = primaryGlowColor)
                                        .border(
                                            width = (1.0f + 0.6f * glowPulse).dp,
                                            color = primaryGlowColor.copy(alpha = 0.65f + 0.35f * glowPulse),
                                            shape = itemShape
                                        )
                                } else {
                                    Modifier.border(
                                        width = (0.65f + 0.35f * glowPulse).dp,
                                        color = primaryGlowColor.copy(alpha = (0.16f + 0.32f * glowPulse)),
                                        shape = itemShape
                                    )
                                }
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(
                                    bounded = true,
                                    color = if (isLight) primaryGlowColor else Color.White
                                ),
                                role = Role.Tab,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectMode(spec.mode)
                                }
                            )
                            .padding(vertical = 8.dp)
                            .testTag(spec.testTag)
                            .semantics { selected = isSelected },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.graphicsLayer {
                                scaleX = tabScale
                                scaleY = tabScale
                                translationY = iconOffsetY.toPx()
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) spec.activeIcon else spec.inactiveIcon,
                                contentDescription = label,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val labelGlowColor = if (isSelected) {
                                activeFg.copy(alpha = (0.45f + 0.45f * glowPulse))
                            } else {
                                primaryGlowColor.copy(alpha = (0.30f + 0.55f * glowPulse))
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    shadow = Shadow(
                                        color = labelGlowColor,
                                        offset = Offset.Zero,
                                        blurRadius = (if (isSelected) 7f else 5f) + 9f * glowPulse
                                    )
                                ),
                                color = contentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact vertical Liquid Glass Navigation Rail used in Landscape mode so tabs stay thumb-accessible
 * on the side without eating vertical screen height.
 */
@Composable
fun ThumbModeRail(
    activeMode: AppMode,
    onSelectMode: (AppMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val railShape = RoundedCornerShape(28.dp)
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val primaryGlowColor = MaterialTheme.colorScheme.primary
    val railGlowTransition = rememberInfiniteTransition(label = "tab_rail_glow")
    val railGlowPulse by railGlowTransition.animateFloat(
        initialValue = 0.38f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tab_rail_glow_pulse"
    )

    Box(
        modifier = modifier
            .padding(start = 8.dp, top = 6.dp, bottom = 6.dp)
            .clip(railShape)
            .background(
                if (isLight) Color.White.copy(alpha = 0.94f)
                else Color(0xFF0E0E10).copy(alpha = 0.96f)
            )
            .border(
                width = 0.9.dp,
                color = if (isLight) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.16f),
                shape = railShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModeSpecs.forEach { spec ->
                val isSelected = spec.mode == activeMode
                val itemShape = RoundedCornerShape(18.dp)
                val activeFg = if (isLight) Color.White else Color.Black
                val inactiveFg = if (isLight) Color(0xFF52525B) else Color(0xFFA1A1AA)
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) activeFg else inactiveFg,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "rail_pill_fg"
                )
                val label = stringResource(spec.labelRes)

                Box(
                    modifier = Modifier
                        .drawBehind {
                            val haloRadius = size.maxDimension * (if (isSelected) 0.68f + 0.16f * railGlowPulse else 0.56f + 0.14f * railGlowPulse)
                            val centerAlpha = if (isSelected) {
                                (if (isLight) 0.42f else 0.60f) * railGlowPulse
                            } else {
                                (if (isLight) 0.22f else 0.34f) * railGlowPulse
                            }
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        primaryGlowColor.copy(alpha = centerAlpha),
                                        primaryGlowColor.copy(alpha = centerAlpha * 0.42f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = haloRadius
                                ),
                                radius = haloRadius,
                                center = center
                            )
                        }
                        .clip(itemShape)
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(color = primaryGlowColor)
                                    .border(
                                        width = (1.0f + 0.6f * railGlowPulse).dp,
                                        color = primaryGlowColor.copy(alpha = 0.65f + 0.35f * railGlowPulse),
                                        shape = itemShape
                                    )
                            } else {
                                Modifier.border(
                                    width = (0.65f + 0.35f * railGlowPulse).dp,
                                    color = primaryGlowColor.copy(alpha = (0.16f + 0.32f * railGlowPulse)),
                                    shape = itemShape
                                )
                            }
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(
                                bounded = true,
                                color = if (isLight) primaryGlowColor else Color.White
                            ),
                            role = Role.Tab,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectMode(spec.mode)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("${spec.testTag}_rail")
                        .semantics { selected = isSelected },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) spec.activeIcon else spec.inactiveIcon,
                            contentDescription = label,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        val railGlowColor = if (isSelected) {
                            activeFg.copy(alpha = (0.45f + 0.45f * railGlowPulse))
                        } else {
                            primaryGlowColor.copy(alpha = (0.30f + 0.55f * railGlowPulse))
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                shadow = Shadow(
                                    color = railGlowColor,
                                    offset = Offset.Zero,
                                    blurRadius = (if (isSelected) 7f else 5f) + 9f * railGlowPulse
                                )
                            ),
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
