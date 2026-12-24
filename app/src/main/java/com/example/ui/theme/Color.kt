package com.example.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// ============================================================================
// Theme 1: Gemini Tonal (Material 3 Default)
// ============================================================================
val GeminiLightBackground = Color(0xFFF0F4F8)
val GeminiLightSurface = Color(0xFFFFFFFF)
val GeminiLightSecondaryContainer = Color(0xFFE8EEF6)
val GeminiLightPrimary = Color(0xFF0B57D0)
val GeminiLightOnSurface = Color(0xFF1F1F1F)
val GeminiLightOnSurfaceVariant = Color(0xFF5F6368)

val GeminiDarkBackground = Color(0xFF131314)
val GeminiDarkSurface = Color(0xFF1E1F20)
val GeminiDarkSecondaryContainer = Color(0xFF282A2C)
val GeminiDarkPrimary = Color(0xFFA8C7FA)
val GeminiDarkOnSurface = Color(0xFFE3E3E3)
val GeminiDarkOnSurfaceVariant = Color(0xFFC4C7C5)

val GeminiLightColorScheme = lightColorScheme(
    primary = GeminiLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF041E49),
    secondary = Color(0xFF00639B),
    onSecondary = Color.White,
    secondaryContainer = GeminiLightSecondaryContainer,
    onSecondaryContainer = Color(0xFF001D35),
    tertiary = Color(0xFF146C2E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC4EED0),
    onTertiaryContainer = Color(0xFF072711),
    background = GeminiLightBackground,
    onBackground = GeminiLightOnSurface,
    surface = GeminiLightSurface,
    onSurface = GeminiLightOnSurface,
    surfaceVariant = Color(0xFFE1E6EE),
    onSurfaceVariant = GeminiLightOnSurfaceVariant,
    surfaceContainerLow = Color(0xFFF7F9FC),
    surfaceContainer = Color(0xFFEBF0F6),
    surfaceContainerHigh = GeminiLightSecondaryContainer,
    surfaceContainerHighest = Color(0xFFDDE4EE),
    outline = Color(0xFFC4C7C5),
    outlineVariant = Color(0xFFE0E4EA),
    error = Color(0xFFB3261E),
    onError = Color.White
)

val GeminiDarkColorScheme = darkColorScheme(
    primary = GeminiDarkPrimary,
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFF7FCFFF),
    onSecondary = Color(0xFF003355),
    secondaryContainer = GeminiDarkSecondaryContainer,
    onSecondaryContainer = Color(0xFFC2E7FF),
    tertiary = Color(0xFF6DD58C),
    onTertiary = Color(0xFF0A3818),
    tertiaryContainer = Color(0xFF0F5223),
    onTertiaryContainer = Color(0xFFC4EED0),
    background = GeminiDarkBackground,
    onBackground = GeminiDarkOnSurface,
    surface = GeminiDarkSurface,
    onSurface = GeminiDarkOnSurface,
    surfaceVariant = GeminiDarkSecondaryContainer,
    onSurfaceVariant = GeminiDarkOnSurfaceVariant,
    surfaceContainerLow = Color(0xFF1B1B1D),
    surfaceContainer = Color(0xFF1E1F20),
    surfaceContainerHigh = GeminiDarkSecondaryContainer,
    surfaceContainerHighest = Color(0xFF333537),
    outline = Color(0xFF444746),
    outlineVariant = Color(0xFF2D2F31),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

// ============================================================================
// Theme 2: Red-Eye Cockpit (OLED Dark & Aviation HUD)
// ============================================================================
val CockpitObsidian = Color(0xFF0B0F19)
val CockpitSurface = Color(0xFF151C2C)
val CockpitRadarCyan = Color(0xFF38BDF8)
val CockpitInstrumentAmber = Color(0xFFF59E0B)
val CockpitMintSuccess = Color(0xFF10B981)
val CockpitOnSurface = Color(0xFFF1F5F9)

val RedEyeCockpitDarkColorScheme = darkColorScheme(
    primary = CockpitRadarCyan,
    onPrimary = Color(0xFF042234),
    primaryContainer = Color(0xFF0E324D),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = CockpitInstrumentAmber,
    onSecondary = Color(0xFF291800),
    secondaryContainer = Color(0xFF2D210B),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = CockpitMintSuccess,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF093228),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = CockpitObsidian,
    onBackground = CockpitOnSurface,
    surface = CockpitSurface,
    onSurface = CockpitOnSurface,
    surfaceVariant = Color(0xFF1C263B),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLow = Color(0xFF101624),
    surfaceContainer = CockpitSurface,
    surfaceContainerHigh = Color(0xFF1D273C),
    surfaceContainerHighest = Color(0xFF25324D),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E293B),
    error = Color(0xFFF87171),
    onError = Color(0xFF3B0909)
)

val RedEyeCockpitLightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF082F49),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFE2E8F0),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFCBD5E1)
)

// ============================================================================
// Theme 3: Departure Board (Retro-Modern Solari)
// ============================================================================
val SolariCharcoal = Color(0xFF1A1A1A)
val SolariFlapSurface = Color(0xFF262626)
val SolariYellow = Color(0xFFFFD166)
val SolariCoral = Color(0xFFEF476F)
val SolariOnSurface = Color(0xFFF4F4F0)

val DepartureBoardDarkColorScheme = darkColorScheme(
    primary = SolariYellow,
    onPrimary = Color(0xFF241A00),
    primaryContainer = Color(0xFF3A311A),
    onPrimaryContainer = Color(0xFFFFE7A3),
    secondary = SolariCoral,
    onSecondary = Color(0xFF3B0615),
    secondaryContainer = Color(0xFF3E1924),
    onSecondaryContainer = Color(0xFFFFB3C6),
    tertiary = Color(0xFF06D6A0),
    onTertiary = Color(0xFF002B1E),
    background = SolariCharcoal,
    onBackground = SolariOnSurface,
    surface = SolariFlapSurface,
    onSurface = SolariOnSurface,
    surfaceVariant = Color(0xFF303030),
    onSurfaceVariant = Color(0xFFBDBDB7),
    surfaceContainerHigh = Color(0xFF303030),
    outline = Color(0xFF4A4A46),
    outlineVariant = Color(0xFF343430),
    error = Color(0xFFFF6B8A),
    onError = Color(0xFF330511)
)

val DepartureBoardLightColorScheme = lightColorScheme(
    primary = Color(0xFFB45309),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF451A03),
    secondary = Color(0xFFBE123C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4E6),
    onSecondaryContainer = Color(0xFF4C0519),
    tertiary = Color(0xFF0F766E),
    onTertiary = Color.White,
    background = Color(0xFFF5F4EF),
    onBackground = Color(0xFF1C1B18),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1B18),
    surfaceVariant = Color(0xFFE7E5DC),
    onSurfaceVariant = Color(0xFF57534E),
    surfaceContainerHigh = Color(0xFFE7E5DC),
    outline = Color(0xFFD6D3C9),
    outlineVariant = Color(0xFFE4E2DA)
)

// ============================================================================
// Theme 4: Aero Minimalist (Crisp Sky & Swiss Grid)
// ============================================================================
val AeroCloudWhite = Color(0xFFF8FAFC)
val AeroCobaltSky = Color(0xFF2563EB)
val AeroSlateGray = Color(0xFF475569)
val AeroHorizonTeal = Color(0xFF0D9488)
val AeroInk = Color(0xFF0F172A)
val AeroHairline = Color(0xFFE2E8F0)

val AeroMinimalistLightColorScheme = lightColorScheme(
    primary = AeroCobaltSky,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = AeroSlateGray,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF1E293B),
    tertiary = AeroHorizonTeal,
    onTertiary = Color.White,
    background = AeroCloudWhite,
    onBackground = AeroInk,
    surface = Color(0xFFFFFFFF),
    onSurface = AeroInk,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFE2E8F0),
    outline = Color(0xFFCBD5E1),
    outlineVariant = AeroHairline,
    error = Color(0xFFDC2626),
    onError = Color.White
)

val AeroMinimalistDarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF092554),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF2DD4BF),
    onTertiary = Color(0xFF042F2E),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF172033),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerHigh = Color(0xFF233044),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF243045)
)

// ============================================================================
// Theme 5: First-Class Lounge (Editorial Luxury)
// ============================================================================
val LoungeAlabaster = Color(0xFFF9F6F0)
val LoungeEmerald = Color(0xFF134E4A)
val LoungeChampagneGold = Color(0xFFC8A253)
val LoungeInk = Color(0xFF1E293B)
val LoungeDeepForest = Color(0xFF0F241E)
val LoungeForestSurface = Color(0xFF163029)

val FirstClassLoungeLightColorScheme = lightColorScheme(
    primary = LoungeEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EBE7),
    onPrimaryContainer = Color(0xFF0B3532),
    secondary = LoungeChampagneGold,
    onSecondary = Color(0xFF261C06),
    secondaryContainer = Color(0xFFF3EBD8),
    onSecondaryContainer = Color(0xFF42310C),
    tertiary = Color(0xFF0F766E),
    onTertiary = Color.White,
    background = LoungeAlabaster,
    onBackground = LoungeInk,
    surface = Color(0xFFFFFFFF),
    onSurface = LoungeInk,
    surfaceVariant = Color(0xFFEFECE4),
    onSurfaceVariant = Color(0xFF525E6E),
    surfaceContainerHigh = Color(0xFFECE5D8),
    outline = LoungeChampagneGold.copy(alpha = 0.55f),
    outlineVariant = Color(0xFFE3DAC9)
)

val FirstClassLoungeDarkColorScheme = darkColorScheme(
    primary = LoungeChampagneGold,
    onPrimary = Color(0xFF211703),
    primaryContainer = Color(0xFF332D1B),
    onPrimaryContainer = Color(0xFFF5E6C0),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF072B27),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF2DD4BF),
    onTertiary = Color(0xFF062E29),
    background = LoungeDeepForest,
    onBackground = LoungeAlabaster,
    surface = LoungeForestSurface,
    onSurface = LoungeAlabaster,
    surfaceVariant = Color(0xFF1E3E35),
    onSurfaceVariant = Color(0xFFB8CCC5),
    surfaceContainerHigh = Color(0xFF1E3E35),
    outline = LoungeChampagneGold.copy(alpha = 0.45f),
    outlineVariant = Color(0xFF254B40)
)

// ============================================================================
// Theme 6: Passport & Postcard (Playful Nomad)
// ============================================================================
val PassportSoftSand = Color(0xFFFAF7F2)
val PassportTerracotta = Color(0xFFE07A5F)
val PassportOceanTeal = Color(0xFF2A9D8F)
val PassportStampIndigo = Color(0xFF3D405B)
val PassportInk = Color(0xFF2B2D42)

val PassportPostcardLightColorScheme = lightColorScheme(
    primary = PassportTerracotta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE2DA),
    onPrimaryContainer = Color(0xFF5C2111),
    secondary = PassportOceanTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD5EFEA),
    onSecondaryContainer = Color(0xFF0E3D37),
    tertiary = PassportStampIndigo,
    onTertiary = Color.White,
    background = PassportSoftSand,
    onBackground = PassportInk,
    surface = Color(0xFFFFFFFF),
    onSurface = PassportInk,
    surfaceVariant = Color(0xFFF0EAE1),
    onSurfaceVariant = Color(0xFF5A5D72),
    surfaceContainerHigh = Color(0xFFE9E0D3),
    outline = Color(0xFFD7CCC0),
    outlineVariant = Color(0xFFE6DDD2)
)

val PassportPostcardDarkColorScheme = darkColorScheme(
    primary = Color(0xFFF29C84),
    onPrimary = Color(0xFF3B150B),
    primaryContainer = Color(0xFF472721),
    onPrimaryContainer = Color(0xFFFCE2DA),
    secondary = Color(0xFF56C7B8),
    onSecondary = Color(0xFF062E29),
    secondaryContainer = Color(0xFF193C38),
    onSecondaryContainer = Color(0xFFD5EFEA),
    tertiary = Color(0xFFA5AACB),
    onTertiary = Color(0xFF1A1D30),
    background = Color(0xFF1B1A22),
    onBackground = Color(0xFFF7F2EA),
    surface = Color(0xFF252430),
    onSurface = Color(0xFFF7F2EA),
    surfaceVariant = Color(0xFF312F3D),
    onSurfaceVariant = Color(0xFFC2BEC8),
    surfaceContainerHigh = Color(0xFF312F3D),
    outline = Color(0xFF474454),
    outlineVariant = Color(0xFF353342)
)

// ============================================================================
// Theme 7: Material You Native (Adaptive Android + Sky Blue #1A73E8 Fallback)
// ============================================================================
val MaterialYouFallbackBlue = Color(0xFF1A73E8)

val MaterialYouFallbackLightColorScheme = lightColorScheme(
    primary = MaterialYouFallbackBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E6FD),
    onPrimaryContainer = Color(0xFF042552),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF093B36),
    tertiary = Color(0xFF6366F1),
    onTertiary = Color.White,
    background = Color(0xFFF4F8FD),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE1E8F2),
    onSurfaceVariant = Color(0xFF44474E),
    surfaceContainerHigh = Color(0xFFE8EFF8),
    outline = Color(0xFFBDC7D6),
    outlineVariant = Color(0xFFDAE2EE)
)

val MaterialYouFallbackDarkColorScheme = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0C3C82),
    onPrimaryContainer = Color(0xFFD7E6FD),
    secondary = Color(0xFF4DD0C1),
    onSecondary = Color(0xFF042E2A),
    secondaryContainer = Color(0xFF11403B),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFA5B4FC),
    onTertiary = Color(0xFF1E1B4B),
    background = Color(0xFF111418),
    onBackground = Color(0xFFE3E5E8),
    surface = Color(0xFF1A1E24),
    onSurface = Color(0xFFE3E5E8),
    surfaceVariant = Color(0xFF252B33),
    onSurfaceVariant = Color(0xFFB8C0CC),
    surfaceContainerHigh = Color(0xFF282F38),
    outline = Color(0xFF3E4652),
    outlineVariant = Color(0xFF2C333D)
)

// ============================================================================
// High-Contrast Readable Frosted Glass Scheme Builders (Themes 8..21)
// ============================================================================
private fun buildReadableLightGlassScheme(
    primary: Color,
    secondary: Color,
    tertiary: Color,
    bg: Color,
    surfaceTint: Color = Color.White,
    onInk: Color = Color(0xFF0F172A),
    onMutedInk: Color = Color(0xFF334155)
): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = primary.copy(alpha = 0.16f),
    onPrimaryContainer = primary,
    secondary = secondary,
    onSecondary = Color.White,
    secondaryContainer = secondary.copy(alpha = 0.16f),
    onSecondaryContainer = secondary,
    tertiary = tertiary,
    onTertiary = Color.White,
    background = bg,
    onBackground = onInk,
    surface = surfaceTint,
    onSurface = onInk,
    surfaceVariant = bg.copy(alpha = 0.96f),
    onSurfaceVariant = onMutedInk,
    surfaceContainerHigh = Color.White.copy(alpha = 0.92f),
    outline = primary.copy(alpha = 0.34f),
    outlineVariant = primary.copy(alpha = 0.18f),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private fun buildReadableDarkGlassScheme(
    primary: Color,
    secondary: Color,
    tertiary: Color,
    bg: Color,
    surface: Color,
    surfaceVariant: Color,
    onText: Color = Color(0xFFF8FAFC),
    onMutedText: Color = Color(0xFFCBD5E1)
): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = Color(0xFF061522),
    primaryContainer = primary.copy(alpha = 0.22f),
    onPrimaryContainer = Color(0xFFF8FAFC),
    secondary = secondary,
    onSecondary = Color(0xFF061522),
    secondaryContainer = secondary.copy(alpha = 0.22f),
    onSecondaryContainer = Color(0xFFF8FAFC),
    tertiary = tertiary,
    onTertiary = Color(0xFF061522),
    background = bg,
    onBackground = onText,
    surface = surface,
    onSurface = onText,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onMutedText,
    surfaceContainerHigh = surfaceVariant,
    outline = primary.copy(alpha = 0.36f),
    outlineVariant = Color.White.copy(alpha = 0.16f),
    error = Color(0xFFF87171),
    onError = Color(0xFF3B0909)
)

fun resolveColorScheme(
    theme: AppTheme,
    darkTheme: Boolean,
    dynamicColor: Boolean = true,
    context: Context? = null
): ColorScheme = when (theme) {
    AppTheme.GEMINI_TONAL -> if (darkTheme) GeminiDarkColorScheme else GeminiLightColorScheme
    AppTheme.RED_EYE_COCKPIT -> if (darkTheme) RedEyeCockpitDarkColorScheme else RedEyeCockpitLightColorScheme
    AppTheme.DEPARTURE_BOARD -> if (darkTheme) DepartureBoardDarkColorScheme else DepartureBoardLightColorScheme
    AppTheme.AERO_MINIMALIST -> if (darkTheme) AeroMinimalistDarkColorScheme else AeroMinimalistLightColorScheme
    AppTheme.FIRST_CLASS_LOUNGE -> if (darkTheme) FirstClassLoungeDarkColorScheme else FirstClassLoungeLightColorScheme
    AppTheme.PASSPORT_POSTCARD -> if (darkTheme) PassportPostcardDarkColorScheme else PassportPostcardLightColorScheme
    AppTheme.MATERIAL_YOU_NATIVE -> {
        if (dynamicColor && context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) MaterialYouFallbackDarkColorScheme else MaterialYouFallbackLightColorScheme
        }
    }

    // 14 Frosted Glass Themes (each supports crisp light & dark readable variants)
    AppTheme.GLASS_CRYSTAL_MIST -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFF60A5FA), Color(0xFF38BDF8), Color(0xFF34D399), Color(0xFF0A1424), Color(0xFF132238), Color(0xFF1A2D4A))
    } else {
        buildReadableLightGlassScheme(Color(0xFF0952B8), Color(0xFF0284C7), Color(0xFF059669), Color(0xFFEDF4FF))
    }
    AppTheme.GLASS_OCEAN_ABYSS -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFF38BDF8), Color(0xFF2DD4BF), Color(0xFF60A5FA), Color(0xFF071726), Color(0xFF10273D), Color(0xFF173552))
    } else {
        buildReadableLightGlassScheme(Color(0xFF0369A1), Color(0xFF0F766E), Color(0xFF2563EB), Color(0xFFE6F4FA))
    }
    AppTheme.GLASS_AURORA_BOREALIS -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFF34D399), Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFF071A1B), Color(0xFF0F2B2E), Color(0xFF163B40))
    } else {
        buildReadableLightGlassScheme(Color(0xFF047857), Color(0xFF2563EB), Color(0xFF7C3AED), Color(0xFFEBFBF5))
    }
    AppTheme.GLASS_ROSE_QUARTZ -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFFF472B6), Color(0xFFC084FC), Color(0xFF38BDF8), Color(0xFF1C0E18), Color(0xFF2B1826), Color(0xFF382032))
    } else {
        buildReadableLightGlassScheme(Color(0xFFBE185D), Color(0xFF7C3AED), Color(0xFF0D9488), Color(0xFFFDF2F6), onInk = Color(0xFF1F1629))
    }
    AppTheme.GLASS_MIDNIGHT_INDIGO -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFF818CF8), Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFF0D0F24), Color(0xFF171A38), Color(0xFF21264D))
    } else {
        buildReadableLightGlassScheme(Color(0xFF4338CA), Color(0xFF0284C7), Color(0xFF7C3AED), Color(0xFFEEF0FD))
    }
    AppTheme.GLASS_EMERALD_JADE -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFF10B981), Color(0xFFFBBF24), Color(0xFF2DD4BF), Color(0xFF081B17), Color(0xFF112C26), Color(0xFF183D34))
    } else {
        buildReadableLightGlassScheme(Color(0xFF047857), Color(0xFFB45309), Color(0xFF0D9488), Color(0xFFE9FBF3))
    }
    AppTheme.GLASS_AMBER_SUNSET -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFFFB923C), Color(0xFFF472B6), Color(0xFFFBBF24), Color(0xFF1A0F14), Color(0xFF291920), Color(0xFF38222B), onText = Color(0xFFFFF7ED))
    } else {
        buildReadableLightGlassScheme(Color(0xFFC2410C), Color(0xFFBE185D), Color(0xFF0D9488), Color(0xFFFFF4EC))
    }
    AppTheme.GLASS_ARCTIC_GLACIER -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFF38BDF8), Color(0xFF2DD4BF), Color(0xFF818CF8), Color(0xFF07161E), Color(0xFF102836), Color(0xFF173647))
    } else {
        buildReadableLightGlassScheme(Color(0xFF0284C7), Color(0xFF0D9488), Color(0xFF4F46E5), Color(0xFFEAF7FA))
    }
    AppTheme.GLASS_LAVENDER_HAZE -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFFA78BFA), Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFF140F24), Color(0xFF221A3B), Color(0xFF2E244E))
    } else {
        buildReadableLightGlassScheme(Color(0xFF6D28D9), Color(0xFF0284C7), Color(0xFFDB2777), Color(0xFFF3EEFC), onInk = Color(0xFF1E1633))
    }
    AppTheme.GLASS_OBSIDIAN_SMOKE -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFF60A5FA), Color(0xFFA3E635), Color(0xFF38BDF8), Color(0xFF0C0E14), Color(0xFF181C26), Color(0xFF232836))
    } else {
        buildReadableLightGlassScheme(Color(0xFF1E293B), Color(0xFF0284C7), Color(0xFF059669), Color(0xFFF1F5F9))
    }
    AppTheme.GLASS_SKYLINE_CYAN -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFF22D3EE), Color(0xFFA78BFA), Color(0xFF34D399), Color(0xFF061822), Color(0xFF0E2938), Color(0xFF15394D))
    } else {
        buildReadableLightGlassScheme(Color(0xFF0891B2), Color(0xFF6D28D9), Color(0xFF059669), Color(0xFFECFEFF))
    }
    AppTheme.GLASS_CHAMPAGNE_SILK -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFFE5C17B), Color(0xFF5EEAD4), Color(0xFFFBBF24), Color(0xFF16130D), Color(0xFF262016), Color(0xFF342C1F), onText = Color(0xFFFAF5EB))
    } else {
        buildReadableLightGlassScheme(Color(0xFF9A6B16), Color(0xFF0F766E), Color(0xFFB45309), Color(0xFFFAF5EB))
    }
    AppTheme.GLASS_CORAL_REEF -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFFFB7185), Color(0xFF2DD4BF), Color(0xFFFBBF24), Color(0xFF16111D), Color(0xFF251D2F), Color(0xFF332840))
    } else {
        buildReadableLightGlassScheme(Color(0xFFE11D48), Color(0xFF0D9488), Color(0xFFD97706), Color(0xFFFFF1F3))
    }
    AppTheme.GLASS_ALPINE_MOSS -> if (darkTheme) {
        buildReadableDarkGlassScheme(Color(0xFF4ADE80), Color(0xFF38BDF8), Color(0xFFFACC15), Color(0xFF0B1813), Color(0xFF132920), Color(0xFF1B382D))
    } else {
        buildReadableLightGlassScheme(Color(0xFF15803D), Color(0xFF0284C7), Color(0xFFB45309), Color(0xFFECFDF3))
    }
}
