package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.AppTheme

/**
 * Clean, zero-noise background surface matching the active WorldPulse theme.
 * All heavy animated wallpapers, stars, aurora waves, and background image overlays
 * have been removed for clarity and battery efficiency. Only the pitch-black AMOLED
 * theme stays pure black; Interactive 3D & Retro Neon apply a subtle static depth tint.
 */
@Composable
fun ThemeAnimatedBackdrop(
    themeOption: AppTheme,
    isLightOverride: Boolean = themeOption.isLight,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.background
    val hasSubtleDepth = themeOption == AppTheme.INTERACTIVE_3D ||
        themeOption == AppTheme.RETRO_NEON_80S ||
        themeOption == AppTheme.NEOMORPHIC_GLASS

    if (hasSubtleDepth) {
        val topTint = themeOption.swatchPrimary.copy(alpha = if (isLightOverride) 0.06f else 0.12f)
        val bottomTint = themeOption.swatchSecondary.copy(alpha = if (isLightOverride) 0.04f else 0.08f)
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(topTint, bgColor, bottomTint)
                    )
                )
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(bgColor)
        )
    }
}
