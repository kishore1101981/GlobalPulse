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
 * Provides shape geometry, hairline borders, module accents, day/night time-zone gradients,
 * glass readability tokens, motif flags, and Jetpack Glance widget-compatible tokens.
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
    // Glance widget-compatible tokens
    val glanceTokens: GlanceThemeTokens
)

val LocalTravelThemeTokens = staticCompositionLocalOf {
    resolveThemeTokens(
        theme = AppTheme.GEMINI_TONAL,
        isDark = false,
        colorScheme = GeminiLightColorScheme
    )
}

fun shapesForTheme(theme: AppTheme): Shapes = when {
    theme.isGlassEffect -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp)
    )
    theme == AppTheme.GEMINI_TONAL -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp)
    )
    theme == AppTheme.RED_EYE_COCKPIT -> Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(14.dp),
        extraLarge = RoundedCornerShape(18.dp)
    )
    theme == AppTheme.DEPARTURE_BOARD -> Shapes(
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(10.dp),
        extraLarge = RoundedCornerShape(12.dp)
    )
    theme == AppTheme.AERO_MINIMALIST -> Shapes(
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(24.dp)
    )
    theme == AppTheme.FIRST_CLASS_LOUNGE -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp)
    )
    theme == AppTheme.PASSPORT_POSTCARD -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp)
    )
    else -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(22.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(34.dp)
    )
}

fun resolveThemeTokens(
    theme: AppTheme,
    isDark: Boolean,
    colorScheme: ColorScheme
): TravelThemeTokens {
    val cardRadius = when {
        theme.isGlassEffect -> 24.dp
        theme == AppTheme.GEMINI_TONAL -> 24.dp
        theme == AppTheme.RED_EYE_COCKPIT -> 12.dp
        theme == AppTheme.DEPARTURE_BOARD -> 8.dp
        theme == AppTheme.AERO_MINIMALIST -> 16.dp
        theme == AppTheme.FIRST_CLASS_LOUNGE -> 20.dp
        theme == AppTheme.PASSPORT_POSTCARD -> 24.dp
        else -> 22.dp
    }

    val chipShape = when (theme) {
        AppTheme.RED_EYE_COCKPIT -> RoundedCornerShape(8.dp)
        AppTheme.DEPARTURE_BOARD -> RoundedCornerShape(6.dp)
        AppTheme.AERO_MINIMALIST -> RoundedCornerShape(10.dp)
        else -> RoundedCornerShape(percent = 50)
    }

    val borderWidth = when {
        theme.isGlassEffect -> 1.dp
        theme == AppTheme.GEMINI_TONAL || theme == AppTheme.MATERIAL_YOU_NATIVE -> 0.5.dp
        theme == AppTheme.FIRST_CLASS_LOUNGE -> 0.85.dp
        else -> 1.dp
    }

    val borderColor = when {
        theme.isGlassEffect -> if (isDark) Color.White.copy(alpha = 0.24f) else colorScheme.primary.copy(alpha = 0.22f)
        theme == AppTheme.GEMINI_TONAL -> colorScheme.outlineVariant.copy(alpha = if (isDark) 0.55f else 0.70f)
        theme == AppTheme.RED_EYE_COCKPIT -> colorScheme.primary.copy(alpha = if (isDark) 0.34f else 0.28f)
        theme == AppTheme.DEPARTURE_BOARD -> if (isDark) Color(0xFF3A3A36) else Color(0xFFD6D3C9)
        theme == AppTheme.AERO_MINIMALIST -> if (isDark) Color(0xFF283548) else AeroHairline
        theme == AppTheme.FIRST_CLASS_LOUNGE -> LoungeChampagneGold.copy(alpha = if (isDark) 0.42f else 0.48f)
        theme == AppTheme.PASSPORT_POSTCARD -> colorScheme.secondary.copy(alpha = 0.28f)
        else -> colorScheme.outlineVariant.copy(alpha = 0.65f)
    }

    val dividerColor = when (theme) {
        AppTheme.FIRST_CLASS_LOUNGE, AppTheme.GLASS_CHAMPAGNE_SILK -> LoungeChampagneGold.copy(alpha = if (isDark) 0.36f else 0.42f)
        AppTheme.DEPARTURE_BOARD -> if (isDark) Color.Black.copy(alpha = 0.55f) else Color(0xFFCFCBC0)
        else -> colorScheme.outlineVariant.copy(alpha = 0.65f)
    }

    val flightAccent = when {
        theme.isGlassEffect -> colorScheme.primary
        theme == AppTheme.GEMINI_TONAL -> if (isDark) Color(0xFF8AB4F8) else Color(0xFF0B57D0)
        theme == AppTheme.RED_EYE_COCKPIT -> CockpitRadarCyan
        theme == AppTheme.DEPARTURE_BOARD -> if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
        theme == AppTheme.AERO_MINIMALIST -> if (isDark) Color(0xFF60A5FA) else AeroCobaltSky
        theme == AppTheme.FIRST_CLASS_LOUNGE -> if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
        theme == AppTheme.PASSPORT_POSTCARD -> if (isDark) Color(0xFF93C5FD) else Color(0xFF2563EB)
        else -> colorScheme.primary
    }

    val timeAccent = when {
        theme.isGlassEffect -> colorScheme.tertiary
        theme == AppTheme.GEMINI_TONAL -> if (isDark) Color(0xFFFBBF24) else Color(0xFF4F46E5)
        theme == AppTheme.RED_EYE_COCKPIT -> CockpitInstrumentAmber
        theme == AppTheme.DEPARTURE_BOARD -> if (isDark) SolariYellow else Color(0xFFB45309)
        theme == AppTheme.AERO_MINIMALIST -> if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA)
        theme == AppTheme.FIRST_CLASS_LOUNGE -> LoungeChampagneGold
        theme == AppTheme.PASSPORT_POSTCARD -> if (isDark) Color(0xFFFCD34D) else Color(0xFFD97706)
        else -> colorScheme.tertiary
    }

    val currencyAccent = when {
        theme.isGlassEffect -> colorScheme.secondary
        theme == AppTheme.GEMINI_TONAL -> if (isDark) Color(0xFF6DD58C) else Color(0xFF146C2E)
        theme == AppTheme.RED_EYE_COCKPIT -> CockpitMintSuccess
        theme == AppTheme.DEPARTURE_BOARD -> if (isDark) Color(0xFF06D6A0) else Color(0xFF0F766E)
        theme == AppTheme.AERO_MINIMALIST -> if (isDark) Color(0xFF2DD4BF) else AeroHorizonTeal
        theme == AppTheme.FIRST_CLASS_LOUNGE -> if (isDark) Color(0xFF5EEAD4) else LoungeEmerald
        theme == AppTheme.PASSPORT_POSTCARD -> PassportOceanTeal
        else -> colorScheme.secondary
    }

    // 4 Day/Night Time-Zone Gradients adapted to theme & light/dark contrast
    val sunriseGradient = if (isDark) {
        listOf(colorScheme.surface.copy(alpha = if (theme.isGlassEffect) 0.86f else 1f), Color(0xFF2B2219).copy(alpha = 0.88f))
    } else {
        listOf(Color(0xFFFFF8EC).copy(alpha = 0.94f), Color(0xFFFCE9CF).copy(alpha = 0.90f))
    }

    val daylightGradient = if (isDark) {
        listOf(colorScheme.surface.copy(alpha = if (theme.isGlassEffect) 0.86f else 1f), Color(0xFF15263A).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFF2F8FF).copy(alpha = 0.94f), Color(0xFFE0EEFD).copy(alpha = 0.90f))
    }

    val duskGradient = if (isDark) {
        listOf(colorScheme.surface.copy(alpha = if (theme.isGlassEffect) 0.86f else 1f), Color(0xFF2A1D33).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFFDF2F4).copy(alpha = 0.94f), Color(0xFFF2E2EC).copy(alpha = 0.90f))
    }

    val nightGradient = if (isDark) {
        listOf(colorScheme.surface.copy(alpha = if (theme.isGlassEffect) 0.88f else 1f), Color(0xFF0E1525).copy(alpha = 0.95f))
    } else {
        listOf(Color(0xFFEEF2F9).copy(alpha = 0.94f), Color(0xFFDDE5F2).copy(alpha = 0.90f))
    }

    val tonalElevation = when {
        theme == AppTheme.GEMINI_TONAL || theme == AppTheme.MATERIAL_YOU_NATIVE -> 2.dp
        theme == AppTheme.AERO_MINIMALIST -> 1.dp
        else -> 0.dp
    }

    val shadowElevation = when {
        theme.isGlassEffect -> 1.dp
        theme == AppTheme.GEMINI_TONAL || theme == AppTheme.MATERIAL_YOU_NATIVE || theme == AppTheme.RED_EYE_COCKPIT -> 0.dp
        theme == AppTheme.AERO_MINIMALIST -> 1.dp
        else -> 2.dp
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
        hasCenterSplitFlaps = theme == AppTheme.DEPARTURE_BOARD,
        hasPerforatedTicketEdge = theme == AppTheme.DEPARTURE_BOARD || theme == AppTheme.AERO_MINIMALIST,
        hasGoldHairlineDividers = theme == AppTheme.FIRST_CLASS_LOUNGE || theme == AppTheme.GLASS_CHAMPAGNE_SILK,
        hasPassportStampBadges = theme == AppTheme.PASSPORT_POSTCARD,
        hasGlowingArcs = theme == AppTheme.RED_EYE_COCKPIT || theme.isGlassEffect,
        isTonalNoShadow = theme == AppTheme.GEMINI_TONAL || theme == AppTheme.MATERIAL_YOU_NATIVE,
        usesPillNavBar = theme == AppTheme.GEMINI_TONAL || theme == AppTheme.MATERIAL_YOU_NATIVE || theme.isGlassEffect,
        flightAccent = flightAccent,
        timeAccent = timeAccent,
        currencyAccent = currencyAccent,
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
