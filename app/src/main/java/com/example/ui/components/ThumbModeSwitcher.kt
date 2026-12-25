package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
                    Brush.verticalGradient(
                        colors = if (isLight) {
                            listOf(
                                Color.White.copy(alpha = 0.78f),
                                Color(0xFFE6EAF5).copy(alpha = 0.68f)
                            )
                        } else {
                            listOf(
                                Color(0xFF151923).copy(alpha = 0.90f),
                                Color(0xFF0A0D14).copy(alpha = 0.94f)
                            )
                        }
                    )
                )
                .border(
                    width = 0.9.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isLight) 0.90f else 0.30f),
                            Color.White.copy(alpha = if (isLight) 0.30f else 0.08f)
                        )
                    ),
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
                        targetValue = if (isSelected) 1.06f else 0.95f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "tab_bounce_scale"
                    )
                    val iconOffsetY by androidx.compose.animation.core.animateDpAsState(
                        targetValue = if (isSelected) (-2).dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "tab_icon_bounce_y"
                    )

                    val activeFg = if (isLight) MaterialTheme.colorScheme.primary else Color.White
                    val inactiveFg = if (isLight) {
                        Color(0xFF4C576D)
                    } else {
                        Color(0xFF8B96AB)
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
                            .clip(itemShape)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .background(
                                            color = MaterialTheme.colorScheme.primary.copy(
                                                alpha = if (isLight) 0.14f else 0.22f
                                            )
                                        )
                                        .border(
                                            width = 0.9.dp,
                                            color = MaterialTheme.colorScheme.primary.copy(
                                                alpha = if (isLight) 0.36f else 0.52f
                                            ),
                                            shape = itemShape
                                        )
                                } else Modifier
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(
                                    bounded = true,
                                    color = if (isLight) MaterialTheme.colorScheme.primary else Color.White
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
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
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

    Box(
        modifier = modifier
            .padding(start = 8.dp, top = 6.dp, bottom = 6.dp)
            .clip(railShape)
            .background(
                Brush.verticalGradient(
                    colors = if (isLight) {
                        listOf(
                            Color.White.copy(alpha = 0.80f),
                            Color(0xFFE6EAF5).copy(alpha = 0.72f)
                        )
                    } else {
                        listOf(
                            Color(0xFF151923).copy(alpha = 0.92f),
                            Color(0xFF0A0D14).copy(alpha = 0.96f)
                        )
                    }
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isLight) 0.90f else 0.30f),
                        Color.White.copy(alpha = if (isLight) 0.30f else 0.08f)
                    )
                ),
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
                val activeFg = if (isLight) MaterialTheme.colorScheme.primary else Color.White
                val inactiveFg = if (isLight) Color(0xFF4C576D) else Color(0xFF8B96AB)
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) activeFg else inactiveFg,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "rail_pill_fg"
                )
                val label = stringResource(spec.labelRes)

                Box(
                    modifier = Modifier
                        .clip(itemShape)
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.primary.copy(
                                            alpha = if (isLight) 0.14f else 0.22f
                                        )
                                    )
                                    .border(
                                        width = 0.9.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(
                                            alpha = if (isLight) 0.36f else 0.52f
                                        ),
                                        shape = itemShape
                                    )
                            } else Modifier
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(
                                bounded = true,
                                color = if (isLight) MaterialTheme.colorScheme.primary else Color.White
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
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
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
