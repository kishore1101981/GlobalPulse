package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
 * Floating iOS Liquid Glass Top Bar matching the Aurora Frost video & Obsidian Globe images:
 * - Pure, static app name "WorldPulse" (no logo, no animation)
 * - Quick frosted pill toggle to roll themes between Obsidian Globe (dark) & Aurora Frost (light)
 * - Crisp frosted version badge
 */
@Composable
fun BrandHeaderBar(
    themeOption: AppThemeOption,
    tapCountHint: Int = 0,
    tapTarget: Int = 3,
    secretUnlocked: Boolean = false,
    onLogoTap: () -> Unit = {},
    easterEggMessage: String? = null,
    logoModel: BrandLogoModel = BrandLogoModel.MODEL_4_KINETIC_HALO,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val glassShape = RoundedCornerShape(percent = 50)
    val isLight = themeOption.isLight

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(glassShape)
            .background(
                Brush.verticalGradient(
                    colors = if (isLight) {
                        listOf(
                            Color.White.copy(alpha = 0.72f),
                            Color.White.copy(alpha = 0.44f)
                        )
                    } else {
                        listOf(
                            Color(0xFF1A2232).copy(alpha = 0.68f),
                            Color(0xFF0D1119).copy(alpha = 0.56f)
                        )
                    }
                )
            )
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isLight) 0.85f else 0.34f),
                        Color.White.copy(alpha = if (isLight) 0.25f else 0.08f)
                    )
                ),
                shape = glassShape
            )
            .testTag("brand_header_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pure, non-animated app name (no logo)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "WorldPulse",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.6).sp,
                        fontSize = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("brand_title_worldpulse")
                )

                if (secretUnlocked) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Secret theme active",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Frosted theme capsule + version badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = if (isLight) {
                        Color.White.copy(alpha = 0.62f)
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .border(
                            width = 0.75.dp,
                            color = Color.White.copy(alpha = if (isLight) 0.85f else 0.22f),
                            shape = RoundedCornerShape(percent = 50)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary)
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onLogoTap()
                        }
                        .testTag("theme_switch_pill")
                        .semantics {
                            contentDescription = "Active theme ${themeOption.displayName}. Tap to switch theme."
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isLight) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = themeOption.brandBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.7.sp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = if (isLight) {
                        Color.Black.copy(alpha = 0.06f)
                    } else {
                        Color.White.copy(alpha = 0.10f)
                    }
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
