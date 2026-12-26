package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextOverflow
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
@OptIn(ExperimentalFoundationApi::class)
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
    val eventWish = androidx.compose.runtime.remember(seasonalEvent.id) { GlobalSeasonalCalendar.wishFor(seasonalEvent) }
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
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
                                fontSize = if (compactLandscape) 19.sp else 23.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            ornamentSize = if (compactLandscape) 14.dp else 18.dp,
                            offsetX = (-5).dp,
                            offsetY = if (compactLandscape) (-5).dp else (-7).dp,
                            textTestTag = "brand_title_worldpulse"
                        )
                    }

                    // Motto travelling like a compact bullet ticker next to the app title
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = if (isLight) 0.08f else 0.14f)
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Track Live • Fly Smarter • Travel Connected • ",
                            maxLines = 1,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compactLandscape) 8.5.sp else 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.25.sp
                            ),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isLight) 0.92f else 0.95f),
                            modifier = Modifier
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    velocity = 28.dp
                                )
                                .testTag("brand_motto_ticker")
                        )
                    }
                }

                if (!compactLandscape) {
                    Text(
                        text = "${seasonalEvent.label} · $eventWish",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (isMono) 10.sp else 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = if (isMono) 0.4.sp else 0.1.sp
                        ),
                        color = if (!isMono && seasonalEvent.isFestival) {
                            MaterialTheme.colorScheme.primary.copy(alpha = if (isLight) 0.90f else 0.96f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.92f)
                        },
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                velocity = 24.dp
                            )
                            .testTag("brand_tagline")
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(end = 2.dp)
            ) {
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
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (isLight) 0.10f else 0.14f),
                    modifier = Modifier
                        .offset(y = (-7).dp)
                        .border(
                            width = 0.65.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isMono) 0.24f else 0.35f),
                            shape = RoundedCornerShape(percent = 50)
                        )
                        .testTag("brand_version_badge")
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp,
                            letterSpacing = 0.35.sp,
                            lineHeight = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                    )
                }
            }
        }
    }
}
