package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class GlanceThemeTokens(
    val containerColor: Color,
    val accentColor: Color,
    val onContainerColor: Color,
    val cornerRadiusDp: Int
)

/**
 * Theme-specific design tokens exposed via [LocalTravelThemeTokens].
 * Tuned distinctly for each of the 10 WorldPulse themes.
 */
@Immutable
data class TravelThemeTokens(
    val theme: AppTheme,
    val isDark: Boolean,
    val isGlassEffect: Boolean,
    // Geometry & surface feel
    val cardCornerRadius: Dp,
    val cardShape: Shape,
    val pillShape: Shape,
    val chipShape: Shape,
    val tonalElevation: Dp,
    val shadowElevation: Dp,
    val borderWidth: Dp,
    val borderColor: Color,
    val dividerColor: Color,
    // Motif flags
    val motifBadge: String,
    val hasCenterSplitFlaps: Boolean,
    val hasPerforatedTicketEdge: Boolean,
    val hasGoldHairlineDividers: Boolean,
    val hasPassportStampBadges: Boolean,
    val hasGlowingArcs: Boolean,
    val isTonalNoShadow: Boolean,
    val usesPillNavBar: Boolean,
    // Universal subtle module color-coding
    val flightAccent: Color,
    val timeAccent: Color,
    val currencyAccent: Color,
    // 4 Day/Night Time-Zone card gradients tuned to active theme contrast
    val sunriseGradient: List<Color>,
    val daylightGradient: List<Color>,
    val duskGradient: List<Color>,
    val nightGradient: List<Color>,
    // Widget-compatible tokens
    val glanceTokens: GlanceThemeTokens
)

val LocalTravelThemeTokens = staticCompositionLocalOf {
    resolveThemeTokens(
        theme = AppTheme.MINIMAL_VIBRANT,
        isDark = false,
        colorScheme = GeminiLightColorScheme
    )
}

fun shapesForTheme(theme: AppTheme): Shapes = when (theme) {
    AppTheme.PASTEL_DOVE -> Shapes(
        small = RoundedCornerShape(14.dp),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp)
    )
    AppTheme.MINIMALIST_MONO -> Shapes(
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(10.dp),
        extraLarge = RoundedCornerShape(12.dp)
    )
    AppTheme.AMOLED_NEON,
    AppTheme.RETRO_NEON_80S -> Shapes(
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(18.dp),
        extraLarge = RoundedCornerShape(22.dp)
    )
    AppTheme.EDITORIAL_IOS -> Shapes(
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(22.dp),
        extraLarge = RoundedCornerShape(26.dp)
    )
    AppTheme.NEOMORPHIC_GLASS,
    AppTheme.INTERACTIVE_3D -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp)
    )
    else -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp)
    )
}

fun resolveThemeTokens(
    theme: AppTheme,
    isDark: Boolean,
    colorScheme: ColorScheme
): TravelThemeTokens {
    val cardRadius = when (theme) {
        AppTheme.PASTEL_DOVE -> 26.dp
        AppTheme.NEOMORPHIC_GLASS,
        AppTheme.INTERACTIVE_3D -> 24.dp
        AppTheme.MINIMAL_VIBRANT,
        AppTheme.NATURE_SEASONAL,
        AppTheme.OEM_STOCK_HUB -> 20.dp
        AppTheme.EDITORIAL_IOS -> 18.dp
        AppTheme.AMOLED_NEON,
        AppTheme.RETRO_NEON_80S -> 16.dp
        AppTheme.MINIMALIST_MONO -> 8.dp
    }

    val chipShape = when (theme) {
        AppTheme.MINIMALIST_MONO -> RoundedCornerShape(6.dp)
        AppTheme.AMOLED_NEON,
        AppTheme.RETRO_NEON_80S -> RoundedCornerShape(10.dp)
        AppTheme.EDITORIAL_IOS -> RoundedCornerShape(12.dp)
        else -> RoundedCornerShape(percent = 50)
    }

    val borderWidth = when (theme) {
        AppTheme.AMOLED_NEON,
        AppTheme.RETRO_NEON_80S -> 1.2.dp
        AppTheme.NEOMORPHIC_GLASS,
        AppTheme.INTERACTIVE_3D -> 1.dp
        AppTheme.MINIMALIST_MONO -> 1.dp
        AppTheme.OEM_STOCK_HUB -> 0.5.dp
        else -> 0.75.dp
    }

    val borderColor = when (theme) {
        AppTheme.AMOLED_NEON -> colorScheme.primary.copy(alpha = if (isDark) 0.45f else 0.35f)
        AppTheme.RETRO_NEON_80S -> colorScheme.primary.copy(alpha = if (isDark) 0.50f else 0.35f)
        AppTheme.MINIMALIST_MONO -> if (isDark) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.22f)
        AppTheme.NEOMORPHIC_GLASS,
        AppTheme.INTERACTIVE_3D -> if (isDark) Color.White.copy(alpha = 0.24f) else colorScheme.primary.copy(alpha = 0.22f)
        AppTheme.PASTEL_DOVE -> colorScheme.primary.copy(alpha = 0.22f)
        else -> colorScheme.outlineVariant.copy(alpha = if (isDark) 0.55f else 0.75f)
    }

    val dividerColor = when (theme) {
        AppTheme.MINIMALIST_MONO -> if (isDark) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.12f)
        else -> colorScheme.outlineVariant.copy(alpha = 0.65f)
    }

    val sunriseGradient = if (isDark) {
        listOf(colorScheme.surface, Color(0xFF281F18).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFFFF8EC), Color(0xFFFCE9CF))
    }
    val daylightGradient = if (isDark) {
        listOf(colorScheme.surface, Color(0xFF152538).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFF2F8FF), Color(0xFFE0EEFD))
    }
    val duskGradient = if (isDark) {
        listOf(colorScheme.surface, Color(0xFF281B33).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFFDF2F4), Color(0xFFF2E2EC))
    }
    val nightGradient = if (isDark) {
        listOf(colorScheme.surface, Color(0xFF0D1422).copy(alpha = 0.95f))
    } else {
        listOf(Color(0xFFEEF2F9), Color(0xFFDDE5F2))
    }

    val tonalElevation = when (theme) {
        AppTheme.OEM_STOCK_HUB,
        AppTheme.MINIMAL_VIBRANT,
        AppTheme.EDITORIAL_IOS -> 2.dp
        AppTheme.PASTEL_DOVE,
        AppTheme.NATURE_SEASONAL -> 1.dp
        else -> 0.dp
    }

    val shadowElevation = when (theme) {
        AppTheme.NEOMORPHIC_GLASS,
        AppTheme.INTERACTIVE_3D -> 3.dp
        AppTheme.EDITORIAL_IOS,
        AppTheme.PASTEL_DOVE -> 1.dp
        else -> 0.dp
    }

    return TravelThemeTokens(
        theme = theme,
        isDark = isDark,
        isGlassEffect = theme.isGlassEffect,
        cardCornerRadius = cardRadius,
        cardShape = RoundedCornerShape(cardRadius),
        pillShape = RoundedCornerShape(percent = 50),
        chipShape = chipShape,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        borderWidth = borderWidth,
        borderColor = borderColor,
        dividerColor = dividerColor,
        motifBadge = theme.shortTag,
        hasCenterSplitFlaps = theme == AppTheme.RETRO_NEON_80S,
        hasPerforatedTicketEdge = theme == AppTheme.EDITORIAL_IOS || theme == AppTheme.MINIMALIST_MONO,
        hasGoldHairlineDividers = false,
        hasPassportStampBadges = theme == AppTheme.PASTEL_DOVE || theme == AppTheme.NATURE_SEASONAL,
        hasGlowingArcs = theme == AppTheme.AMOLED_NEON || theme == AppTheme.RETRO_NEON_80S || theme == AppTheme.INTERACTIVE_3D,
        isTonalNoShadow = theme == AppTheme.MINIMAL_VIBRANT || theme == AppTheme.OEM_STOCK_HUB || theme == AppTheme.MINIMALIST_MONO,
        usesPillNavBar = true,
        flightAccent = colorScheme.primary,
        timeAccent = colorScheme.tertiary,
        currencyAccent = colorScheme.secondary,
        sunriseGradient = sunriseGradient,
        daylightGradient = daylightGradient,
        duskGradient = duskGradient,
        nightGradient = nightGradient,
        glanceTokens = GlanceThemeTokens(
            containerColor = colorScheme.surfaceContainerHigh,
            accentColor = colorScheme.primary,
            onContainerColor = colorScheme.onSurface,
            cornerRadiusDp = cardRadius.value.toInt()
        )
    )
}
