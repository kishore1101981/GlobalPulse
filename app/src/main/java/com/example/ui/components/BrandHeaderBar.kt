package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.AppThemeOption

enum class BrandLogoModel {
    MODEL_1_CLASSIC_PILL,
    MODEL_2_NEON_RINGS,
    MODEL_3_PRISM_SHIELD,
    MODEL_4_KINETIC_HALO
}

/**
 * Floating iOS Liquid Glass Top Bar:
 * - Static app name "WorldPulse"
 * - Version pill & direct Settings icon (themes are managed strictly inside Settings)
 */
@Composable
fun BrandHeaderBar(
    themeOption: AppThemeOption,
    isLight: Boolean = themeOption.isLight,
    isSettingsOpen: Boolean = false,
    compactLandscape: Boolean = false,
    onOpenSettings: () -> Unit = {},
    logoModel: BrandLogoModel = BrandLogoModel.MODEL_4_KINETIC_HALO,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val glassShape = RoundedCornerShape(percent = 50)
    val seasonalEvent = androidx.compose.runtime.remember { GlobalSeasonalCalendar.currentEvent() }
    val isMono = themeOption == AppThemeOption.MINIMALIST_MONO

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (compactLandscape) 12.dp else 16.dp,
                vertical = if (compactLandscape) 3.dp else 6.dp
            )
            .clip(glassShape)
            .background(
                if (isMono) {
                    if (isLight) Color.White.copy(alpha = 0.94f) else Color(0xFF101012).copy(alpha = 0.94f)
                } else {
                    if (isLight) Color.White.copy(alpha = 0.72f) else Color(0xFF141A26).copy(alpha = 0.72f)
                }
            )
            .border(
                width = 0.9.dp,
                color = if (isMono) {
                    if (isLight) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.14f)
                } else {
                    Color.White.copy(alpha = if (isLight) 0.65f else 0.24f)
                },
                shape = glassShape
            )
            .testTag("brand_header_bar")
    ) {
        if (!isMono) {
            SeasonalTitleParticleOverlay(
                event = seasonalEvent,
                isLight = isLight,
                modifier = Modifier.matchParentSize()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 18.dp,
                    end = 8.dp,
                    top = if (compactLandscape) 4.dp else 8.dp,
                    bottom = if (compactLandscape) 4.dp else 6.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (isMono) {
                    Text(
                        text = "WorldPulse",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.8).sp,
                            fontSize = if (compactLandscape) 19.sp else 23.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.testTag("brand_title_worldpulse")
                    )
                } else {
                    SeasonalBrandTitle(
                        text = "WorldPulse",
                        event = seasonalEvent,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.8).sp,
                            fontSize = if (compactLandscape) 19.sp else 24.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        ornamentSize = if (compactLandscape) 14.dp else 18.dp,
                        offsetX = (-5).dp,
                        offsetY = if (compactLandscape) (-5).dp else (-7).dp,
                        textTestTag = "brand_title_worldpulse"
                    )
                }
                if (!compactLandscape) {
                    Text(
                        text = if (isMono) {
                            "LIVE FLIGHT RADAR · GLOBAL HUB"
                        } else if (seasonalEvent.isFestival) {
                            "${seasonalEvent.label} · Global Travel Hub"
                        } else {
                            "Global Travel Hub & Time Zones"
                        },
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (isMono) 10.sp else 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = if (isMono) 1.0.sp else 0.sp
                        ),
                        color = if (!isMono && seasonalEvent.isFestival) {
                            seasonalEvent.accentColor.copy(alpha = if (isLight) 0.90f else 0.95f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.testTag("brand_tagline")
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (isLight) 0.08f else 0.12f),
                    modifier = Modifier.border(
                        width = 0.75.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (isMono) 0.24f else 0.35f),
                        shape = RoundedCornerShape(percent = 50)
                    )
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSettings()
                    },
                    modifier = Modifier.testTag("header_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = if (isSettingsOpen) "Close Settings" else "Open Settings",
                        tint = if (isSettingsOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
