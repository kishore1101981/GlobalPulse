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
        theme = AppTheme.MINIMALIST_MONO,
        isDark = true,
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
        small = RoundedCornerShape(14.dp),
        medium = RoundedCornerShape(22.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp)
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
        AppTheme.PASTEL_DOVE,
        AppTheme.SAMSUNG_ONE_UI -> 26.dp
        AppTheme.NEOMORPHIC_GLASS,
        AppTheme.INTERACTIVE_3D,
        AppTheme.MINIMALIST_MONO,
        AppTheme.OPPO_COLOROS,
        AppTheme.VIVO_FUNTOUCH -> 24.dp
        AppTheme.MINIMAL_VIBRANT,
        AppTheme.NATURE_SEASONAL,
        AppTheme.OEM_STOCK_HUB,
        AppTheme.HUAWEI_HARMONYOS,
        AppTheme.GOOGLE_PIXEL,
        AppTheme.XIAOMI_HYPEROS -> 20.dp
        AppTheme.EDITORIAL_IOS,
        AppTheme.APPLE_IOS -> 18.dp
        AppTheme.AMOLED_NEON,
        AppTheme.RETRO_NEON_80S,
        AppTheme.NOTHING_OS,
        AppTheme.ONEPLUS_OXYGENOS,
        AppTheme.SONY_XPERIA -> 16.dp
    }

    val chipShape = when (theme) {
        AppTheme.AMOLED_NEON,
        AppTheme.RETRO_NEON_80S,
        AppTheme.SONY_XPERIA -> RoundedCornerShape(10.dp)
        AppTheme.EDITORIAL_IOS,
        AppTheme.APPLE_IOS,
        AppTheme.ONEPLUS_OXYGENOS -> RoundedCornerShape(12.dp)
        else -> RoundedCornerShape(percent = 50)
    }

    val borderWidth = when (theme) {
        AppTheme.AMOLED_NEON,
        AppTheme.RETRO_NEON_80S,
        AppTheme.NOTHING_OS -> 1.15.dp
        AppTheme.NEOMORPHIC_GLASS,
        AppTheme.INTERACTIVE_3D,
        AppTheme.MINIMALIST_MONO,
        AppTheme.APPLE_IOS,
        AppTheme.OPPO_COLOROS,
        AppTheme.VIVO_FUNTOUCH,
        AppTheme.HUAWEI_HARMONYOS -> 1.dp
        AppTheme.OEM_STOCK_HUB,
        AppTheme.GOOGLE_PIXEL -> 0.5.dp
        else -> 0.75.dp
    }

    val borderColor = when (theme) {
        AppTheme.AMOLED_NEON -> colorScheme.primary.copy(alpha = if (isDark) 0.45f else 0.35f)
        AppTheme.RETRO_NEON_80S -> colorScheme.primary.copy(alpha = if (isDark) 0.50f else 0.35f)
        AppTheme.NOTHING_OS -> if (isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.14f)
        AppTheme.MINIMALIST_MONO -> if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.11f)
        AppTheme.NEOMORPHIC_GLASS,
        AppTheme.INTERACTIVE_3D,
        AppTheme.APPLE_IOS,
        AppTheme.VIVO_FUNTOUCH,
        AppTheme.OPPO_COLOROS,
        AppTheme.HUAWEI_HARMONYOS -> if (isDark) Color.White.copy(alpha = 0.24f) else colorScheme.primary.copy(alpha = 0.22f)
        AppTheme.PASTEL_DOVE,
        AppTheme.ONEPLUS_OXYGENOS -> colorScheme.primary.copy(alpha = 0.28f)
        else -> colorScheme.outlineVariant.copy(alpha = if (isDark) 0.55f else 0.75f)
    }

    val dividerColor = when (theme) {
        AppTheme.MINIMALIST_MONO -> if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)
        else -> colorScheme.outlineVariant.copy(alpha = 0.65f)
    }

    val isMono = theme == AppTheme.MINIMALIST_MONO
    val sunriseGradient = if (isMono) {
        if (isDark) listOf(Color(0xFF151517), Color(0xFF1F1F23)) else listOf(Color(0xFFFFFFFF), Color(0xFFECECF0))
    } else if (isDark) {
        listOf(colorScheme.surface, Color(0xFF281F18).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFFFF8EC), Color(0xFFFCE9CF))
    }
    val daylightGradient = if (isMono) {
        if (isDark) listOf(Color(0xFF141416), Color(0xFF242428)) else listOf(Color(0xFFFFFFFF), Color(0xFFE6E6EC))
    } else if (isDark) {
        listOf(colorScheme.surface, Color(0xFF152538).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFF2F8FF), Color(0xFFE0EEFD))
    }
    val duskGradient = if (isMono) {
        if (isDark) listOf(Color(0xFF121214), Color(0xFF1D1D21)) else listOf(Color(0xFFFAFAFC), Color(0xFFE4E4EA))
    } else if (isDark) {
        listOf(colorScheme.surface, Color(0xFF281B33).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFFDF2F4), Color(0xFFF2E2EC))
    }
    val nightGradient = if (isMono) {
        if (isDark) listOf(Color(0xFF0C0C0E), Color(0xFF18181B)) else listOf(Color(0xFFF4F4F7), Color(0xFFDCDCE4))
    } else if (isDark) {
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
