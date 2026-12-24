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
 * motif flags, and Jetpack Glance widget-compatible tokens.
 */
@Immutable
data class TravelThemeTokens(
    val theme: AppTheme,
    val isDark: Boolean,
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

fun shapesForTheme(theme: AppTheme): Shapes = when (theme) {
    AppTheme.GEMINI_TONAL -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp)
    )
    AppTheme.RED_EYE_COCKPIT -> Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(14.dp),
        extraLarge = RoundedCornerShape(18.dp)
    )
    AppTheme.DEPARTURE_BOARD -> Shapes(
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(10.dp),
        extraLarge = RoundedCornerShape(12.dp)
    )
    AppTheme.AERO_MINIMALIST -> Shapes(
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(24.dp)
    )
    AppTheme.FIRST_CLASS_LOUNGE -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp)
    )
    AppTheme.PASSPORT_POSTCARD -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp)
    )
    AppTheme.MATERIAL_YOU_NATIVE -> Shapes(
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
    val cardRadius = when (theme) {
        AppTheme.GEMINI_TONAL -> 24.dp
        AppTheme.RED_EYE_COCKPIT -> 12.dp
        AppTheme.DEPARTURE_BOARD -> 8.dp
        AppTheme.AERO_MINIMALIST -> 16.dp
        AppTheme.FIRST_CLASS_LOUNGE -> 20.dp
        AppTheme.PASSPORT_POSTCARD -> 24.dp
        AppTheme.MATERIAL_YOU_NATIVE -> 22.dp
    }

    val chipShape = when (theme) {
        AppTheme.RED_EYE_COCKPIT -> RoundedCornerShape(8.dp)
        AppTheme.DEPARTURE_BOARD -> RoundedCornerShape(6.dp)
        AppTheme.AERO_MINIMALIST -> RoundedCornerShape(10.dp)
        else -> RoundedCornerShape(percent = 50)
    }

    val borderWidth = when (theme) {
        AppTheme.GEMINI_TONAL, AppTheme.MATERIAL_YOU_NATIVE -> 0.5.dp
        AppTheme.AERO_MINIMALIST -> 1.dp
        AppTheme.FIRST_CLASS_LOUNGE -> 0.85.dp
        AppTheme.RED_EYE_COCKPIT -> 1.dp
        AppTheme.DEPARTURE_BOARD -> 1.dp
        AppTheme.PASSPORT_POSTCARD -> 1.dp
    }

    val borderColor = when (theme) {
        AppTheme.GEMINI_TONAL -> colorScheme.outlineVariant.copy(alpha = if (isDark) 0.55f else 0.70f)
        AppTheme.RED_EYE_COCKPIT -> colorScheme.primary.copy(alpha = if (isDark) 0.34f else 0.28f)
        AppTheme.DEPARTURE_BOARD -> if (isDark) Color(0xFF3A3A36) else Color(0xFFD6D3C9)
        AppTheme.AERO_MINIMALIST -> if (isDark) Color(0xFF283548) else AeroHairline
        AppTheme.FIRST_CLASS_LOUNGE -> LoungeChampagneGold.copy(alpha = if (isDark) 0.42f else 0.48f)
        AppTheme.PASSPORT_POSTCARD -> colorScheme.secondary.copy(alpha = 0.28f)
        AppTheme.MATERIAL_YOU_NATIVE -> colorScheme.outlineVariant.copy(alpha = 0.65f)
    }

    val dividerColor = when (theme) {
        AppTheme.FIRST_CLASS_LOUNGE -> LoungeChampagneGold.copy(alpha = if (isDark) 0.36f else 0.42f)
        AppTheme.DEPARTURE_BOARD -> if (isDark) Color.Black.copy(alpha = 0.55f) else Color(0xFFCFCBC0)
        else -> colorScheme.outlineVariant.copy(alpha = 0.65f)
    }

    // Subtle Module Color-Coding (Flight = Blue/Cyan, Time = Amber/Indigo, Currency = Green/Teal)
    val flightAccent = when (theme) {
        AppTheme.GEMINI_TONAL -> if (isDark) Color(0xFF8AB4F8) else Color(0xFF0B57D0)
        AppTheme.RED_EYE_COCKPIT -> CockpitRadarCyan
        AppTheme.DEPARTURE_BOARD -> if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
        AppTheme.AERO_MINIMALIST -> if (isDark) Color(0xFF60A5FA) else AeroCobaltSky
        AppTheme.FIRST_CLASS_LOUNGE -> if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
        AppTheme.PASSPORT_POSTCARD -> if (isDark) Color(0xFF93C5FD) else Color(0xFF2563EB)
        AppTheme.MATERIAL_YOU_NATIVE -> colorScheme.primary
    }

    val timeAccent = when (theme) {
        AppTheme.GEMINI_TONAL -> if (isDark) Color(0xFFFBBF24) else Color(0xFF4F46E5)
        AppTheme.RED_EYE_COCKPIT -> CockpitInstrumentAmber
        AppTheme.DEPARTURE_BOARD -> if (isDark) SolariYellow else Color(0xFFB45309)
        AppTheme.AERO_MINIMALIST -> if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA)
        AppTheme.FIRST_CLASS_LOUNGE -> LoungeChampagneGold
        AppTheme.PASSPORT_POSTCARD -> if (isDark) Color(0xFFFCD34D) else Color(0xFFD97706)
        AppTheme.MATERIAL_YOU_NATIVE -> colorScheme.tertiary
    }

    val currencyAccent = when (theme) {
        AppTheme.GEMINI_TONAL -> if (isDark) Color(0xFF6DD58C) else Color(0xFF146C2E)
        AppTheme.RED_EYE_COCKPIT -> CockpitMintSuccess
        AppTheme.DEPARTURE_BOARD -> if (isDark) Color(0xFF06D6A0) else Color(0xFF0F766E)
        AppTheme.AERO_MINIMALIST -> if (isDark) Color(0xFF2DD4BF) else AeroHorizonTeal
        AppTheme.FIRST_CLASS_LOUNGE -> if (isDark) Color(0xFF5EEAD4) else LoungeEmerald
        AppTheme.PASSPORT_POSTCARD -> PassportOceanTeal
        AppTheme.MATERIAL_YOU_NATIVE -> colorScheme.secondary
    }

    // 4 Day/Night Time-Zone Gradients adapted to theme & light/dark contrast
    val sunriseGradient = if (isDark) {
        listOf(
            colorScheme.surface,
            Color(0xFF2B2219).copy(alpha = 0.85f)
        )
    } else {
        listOf(
            Color(0xFFFFF8EC),
            Color(0xFFFCE9CF)
        )
    }

    val daylightGradient = if (isDark) {
        listOf(
            colorScheme.surface,
            Color(0xFF15263A).copy(alpha = 0.88f)
        )
    } else {
        listOf(
            Color(0xFFF2F8FF),
            Color(0xFFE0EEFD)
        )
    }

    val duskGradient = if (isDark) {
        listOf(
            colorScheme.surface,
            Color(0xFF2A1D33).copy(alpha = 0.88f)
        )
    } else {
        listOf(
            Color(0xFFFDF2F4),
            Color(0xFFF2E2EC)
        )
    }

    val nightGradient = if (isDark) {
        listOf(
            colorScheme.surface,
            Color(0xFF0E1525).copy(alpha = 0.94f)
        )
    } else {
        listOf(
            Color(0xFFEEF2F9),
            Color(0xFFDDE5F2)
        )
    }

    val tonalElevation = when (theme) {
        AppTheme.GEMINI_TONAL, AppTheme.MATERIAL_YOU_NATIVE -> 2.dp
        AppTheme.AERO_MINIMALIST -> 1.dp
        else -> 0.dp
    }

    val shadowElevation = when (theme) {
        AppTheme.GEMINI_TONAL, AppTheme.MATERIAL_YOU_NATIVE, AppTheme.RED_EYE_COCKPIT -> 0.dp
        AppTheme.AERO_MINIMALIST -> 1.dp
        AppTheme.DEPARTURE_BOARD -> 2.dp
        AppTheme.FIRST_CLASS_LOUNGE, AppTheme.PASSPORT_POSTCARD -> 2.dp
    }

    return TravelThemeTokens(
        theme = theme,
        isDark = isDark,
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
        hasGoldHairlineDividers = theme == AppTheme.FIRST_CLASS_LOUNGE,
        hasPassportStampBadges = theme == AppTheme.PASSPORT_POSTCARD,
        hasGlowingArcs = theme == AppTheme.RED_EYE_COCKPIT,
        isTonalNoShadow = theme == AppTheme.GEMINI_TONAL || theme == AppTheme.MATERIAL_YOU_NATIVE,
        usesPillNavBar = theme == AppTheme.GEMINI_TONAL || theme == AppTheme.MATERIAL_YOU_NATIVE,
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
