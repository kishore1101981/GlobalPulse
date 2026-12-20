package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Curated ColorOS 17 Liquid Glass themes bundled into PayPannu.
 */
enum class AppThemeOption(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchBg: Color,
    val isSecret: Boolean = false
) {
    SAPPHIRE(
        id = "sapphire",
        displayName = "Sapphire Glass",
        subtitle = "Cool cyan & indigo",
        swatchPrimary = Color(0xFF4CC9FF),
        swatchSecondary = Color(0xFFA78BFA),
        swatchBg = Color(0xFF071220)
    ),
    AQUA(
        id = "aqua",
        displayName = "Aurora Aqua",
        subtitle = "Mint & deep teal",
        swatchPrimary = Color(0xFF38F2C6),
        swatchSecondary = Color(0xFFFFC166),
        swatchBg = Color(0xFF061318)
    ),
    VIOLET(
        id = "violet",
        displayName = "Royal Violet",
        subtitle = "Lavender & rose glass",
        swatchPrimary = Color(0xFFB388FF),
        swatchSecondary = Color(0xFFFF7EB6),
        swatchBg = Color(0xFF110A21)
    ),
    SUNSET(
        id = "sunset",
        displayName = "Sunset Amber",
        subtitle = "Warm gold & coral",
        swatchPrimary = Color(0xFFFFA94D),
        swatchSecondary = Color(0xFFFF6B6B),
        swatchBg = Color(0xFF1B100B)
    ),
    DAYLIGHT(
        id = "daylight",
        displayName = "Daylight Frost",
        subtitle = "Bright frosted white",
        swatchPrimary = Color(0xFF0066CC),
        swatchSecondary = Color(0xFF6B4EFF),
        swatchBg = Color(0xFFF2F6FC)
    ),
    DYNAMIC(
        id = "dynamic",
        displayName = "Material You",
        subtitle = "Matches wallpaper",
        swatchPrimary = Color(0xFF67D4EF),
        swatchSecondary = Color(0xFFE0B3FF),
        swatchBg = Color(0xFF0D141C)
    ),
    MACHA_GOLD(
        id = "macha_gold",
        displayName = "Macha Gold",
        subtitle = "Secret Tanglish theme",
        swatchPrimary = Color(0xFFFFD84D),
        swatchSecondary = Color(0xFFFF4FD8),
        swatchBg = Color(0xFF140D1E),
        isSecret = true
    );

    companion object {
        fun fromId(id: String?): AppThemeOption =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SAPPHIRE
    }
}

private val SapphireGlassScheme = darkColorScheme(
    primary = Color(0xFF4CC9FF),
    onPrimary = Color(0xFF002A3D),
    primaryContainer = Color(0xFF132D49),
    onPrimaryContainer = Color(0xFF7CD9FF),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF1F0D4A),
    secondaryContainer = Color(0x2EA78BFA),
    onSecondaryContainer = Color(0xFFD0C2FF),
    tertiary = Color(0xFF38F2C6),
    error = Color(0xFFFF7272),
    onError = Color(0xFF071220),
    errorContainer = Color(0x2EFF7272),
    onErrorContainer = Color(0xFFFF9A9A),
    background = Color(0xFF071220),
    onBackground = Color(0xFFF2F8FF),
    surface = Color(0xFF0D1E33),
    onSurface = Color(0xFFF2F8FF),
    surfaceVariant = Color(0xFF142B47),
    onSurfaceVariant = Color(0xFF9FB8D6),
    outline = Color(0x45A8DCFF),
    outlineVariant = Color(0xFF142B47)
)

private val AuroraAquaScheme = darkColorScheme(
    primary = LiquidAqua,
    onPrimary = LiquidAquaDark,
    primaryContainer = GlassElevated,
    onPrimaryContainer = LiquidAqua,
    secondary = PrismAmber,
    onSecondary = OnAmber,
    secondaryContainer = AmberGlassContainer,
    onSecondaryContainer = PrismAmber,
    tertiary = CyanGlow,
    error = CoralGlass,
    onError = DeepObsidian,
    errorContainer = CoralGlassContainer,
    onErrorContainer = CoralGlass,
    background = DeepObsidian,
    onBackground = CrispWhite,
    surface = GlassSurface,
    onSurface = CrispWhite,
    surfaceVariant = GlassElevated,
    onSurfaceVariant = FrostedMuted,
    outline = GlassRim,
    outlineVariant = GlassElevated
)

private val RoyalVioletScheme = darkColorScheme(
    primary = Color(0xFFB388FF),
    onPrimary = Color(0xFF280066),
    primaryContainer = Color(0xFF28174B),
    onPrimaryContainer = Color(0xFFD4BAFF),
    secondary = Color(0xFFFF7EB6),
    onSecondary = Color(0xFF420020),
    secondaryContainer = Color(0x2EFF7EB6),
    onSecondaryContainer = Color(0xFFFFB2D3),
    tertiary = Color(0xFF6BE0FF),
    error = Color(0xFFFF7272),
    onError = Color(0xFF110A21),
    errorContainer = Color(0x2EFF7272),
    onErrorContainer = Color(0xFFFFA0A0),
    background = Color(0xFF110A21),
    onBackground = Color(0xFFF7F2FF),
    surface = Color(0xFF1B1133),
    onSurface = Color(0xFFF7F2FF),
    surfaceVariant = Color(0xFF271949),
    onSurfaceVariant = Color(0xFFB8A6DC),
    outline = Color(0x45D5BEFF),
    outlineVariant = Color(0xFF271949)
)

private val SunsetAmberScheme = darkColorScheme(
    primary = Color(0xFFFFA94D),
    onPrimary = Color(0xFF3A1D00),
    primaryContainer = Color(0xFF3A2315),
    onPrimaryContainer = Color(0xFFFFCC94),
    secondary = Color(0xFFFF6B6B),
    onSecondary = Color(0xFF3B0909),
    secondaryContainer = Color(0x2EFF6B6B),
    onSecondaryContainer = Color(0xFFFFAEAE),
    tertiary = Color(0xFFFFD84D),
    error = Color(0xFFFF5C77),
    onError = Color(0xFF1B100B),
    errorContainer = Color(0x2EFF5C77),
    onErrorContainer = Color(0xFFFFA3B2),
    background = Color(0xFF1B100B),
    onBackground = Color(0xFFFFF6F0),
    surface = Color(0xFF2A1912),
    onSurface = Color(0xFFFFF6F0),
    surfaceVariant = Color(0xFF3A2218),
    onSurfaceVariant = Color(0xFFD9B6A2),
    outline = Color(0x45FFD1A8),
    outlineVariant = Color(0xFF3A2218)
)

private val DaylightFrostScheme = lightColorScheme(
    primary = Color(0xFF0066CC),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDEBFF),
    onPrimaryContainer = Color(0xFF004080),
    secondary = Color(0xFF6B4EFF),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE7E2FF),
    onSecondaryContainer = Color(0xFF371BB3),
    tertiary = Color(0xFF008F7A),
    error = Color(0xFFD12D3E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE2E5),
    onErrorContainer = Color(0xFF8C1422),
    background = Color(0xFFF2F6FC),
    onBackground = Color(0xFF0C1829),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0C1829),
    surfaceVariant = Color(0xFFE6EEF9),
    onSurfaceVariant = Color(0xFF4B607A),
    outline = Color(0xFFBACBE2),
    outlineVariant = Color(0xFFE6EEF9)
)

private val MachaGoldScheme = darkColorScheme(
    primary = Color(0xFFFFD84D),
    onPrimary = Color(0xFF332700),
    primaryContainer = Color(0xFF362A14),
    onPrimaryContainer = Color(0xFFFFEA99),
    secondary = Color(0xFFFF4FD8),
    onSecondary = Color(0xFF3D0031),
    secondaryContainer = Color(0x2EFF4FD8),
    onSecondaryContainer = Color(0xFFFF9CE9),
    tertiary = Color(0xFF4CC9FF),
    error = Color(0xFFFF6E6E),
    onError = Color(0xFF140D1E),
    errorContainer = Color(0x2EFF6E6E),
    onErrorContainer = Color(0xFFFFA8A8),
    background = Color(0xFF140D1E),
    onBackground = Color(0xFFFFFBF0),
    surface = Color(0xFF211630),
    onSurface = Color(0xFFFFFBF0),
    surfaceVariant = Color(0xFF2F2043),
    onSurfaceVariant = Color(0xFFCDBCE0),
    outline = Color(0x55FFE27A),
    outlineVariant = Color(0xFF2F2043)
)

private val QuickPocketShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun QuickPocketTheme(
    themeOption: AppThemeOption = AppThemeOption.SAPPHIRE,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme: ColorScheme = when (themeOption) {
        AppThemeOption.SAPPHIRE -> SapphireGlassScheme
        AppThemeOption.AQUA -> AuroraAquaScheme
        AppThemeOption.VIOLET -> RoyalVioletScheme
        AppThemeOption.SUNSET -> SunsetAmberScheme
        AppThemeOption.DAYLIGHT -> DaylightFrostScheme
        AppThemeOption.MACHA_GOLD -> MachaGoldScheme
        AppThemeOption.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(context)
            } else {
                SapphireGlassScheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuickPocketTypography,
        shapes = QuickPocketShapes,
        content = content
    )
}
