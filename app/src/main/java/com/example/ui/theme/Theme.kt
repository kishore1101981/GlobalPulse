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
 * Curated Galaxy Glass themes bundled into PayPannu.
 * Each theme defines its cosmic nebula glows, starlight tint, and glass UI identity.
 */
enum class AppThemeOption(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val brandBadge: String,
    val launcherLabel: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchBg: Color,
    val logoLetterColor: Color,
    val logoAccentColor: Color,
    val nebulaGlowA: Color,
    val nebulaGlowB: Color,
    val nebulaGlowC: Color,
    val isLight: Boolean = false,
    val isSecret: Boolean = false
) {
    SAPPHIRE(
        id = "sapphire",
        displayName = "Andromeda Glass",
        subtitle = "Cosmic sapphire & cyan nebula",
        brandBadge = "ANDROMEDA",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFF57D7FF),
        swatchSecondary = Color(0xFFA78BFA),
        swatchBg = Color(0xFF06091A),
        logoLetterColor = Color(0xFFF4F8FF),
        logoAccentColor = Color(0xFF57D7FF),
        nebulaGlowA = Color(0xFF2B6CFF),
        nebulaGlowB = Color(0xFF8B5CF6),
        nebulaGlowC = Color(0xFF22D3EE)
    ),
    AQUA(
        id = "aqua",
        displayName = "Aurora Borealis",
        subtitle = "Emerald & mint polar starlight",
        brandBadge = "AURORA",
        launcherLabel = "PayPannu Aurora",
        swatchPrimary = Color(0xFF38F2C6),
        swatchSecondary = Color(0xFF60A5FA),
        swatchBg = Color(0xFF041018),
        logoLetterColor = Color(0xFFFFFFFF),
        logoAccentColor = Color(0xFF10B981),
        nebulaGlowA = Color(0xFF10B981),
        nebulaGlowB = Color(0xFF06B6D4),
        nebulaGlowC = Color(0xFFFFC166)
    ),
    VIOLET(
        id = "violet",
        displayName = "Orion Nebula",
        subtitle = "Deep indigo, violet & rose",
        brandBadge = "ORION",
        launcherLabel = "PayPannu Orion",
        swatchPrimary = Color(0xFFC09BFF),
        swatchSecondary = Color(0xFFFF7AC6),
        swatchBg = Color(0xFF0D0720),
        logoLetterColor = Color(0xFFF8F2FF),
        logoAccentColor = Color(0xFFC09BFF),
        nebulaGlowA = Color(0xFF7C3AED),
        nebulaGlowB = Color(0xFFEC4899),
        nebulaGlowC = Color(0xFF38BDF8)
    ),
    SUNSET(
        id = "sunset",
        displayName = "Solar Flare",
        subtitle = "Warm amber & crimson cosmos",
        brandBadge = "SOLAR FLARE",
        launcherLabel = "PayPannu Solar",
        swatchPrimary = Color(0xFFFFAE52),
        swatchSecondary = Color(0xFFFF6B81),
        swatchBg = Color(0xFF170B0E),
        logoLetterColor = Color(0xFFFFF6F0),
        logoAccentColor = Color(0xFFFFAE52),
        nebulaGlowA = Color(0xFFF97316),
        nebulaGlowB = Color(0xFFE11D48),
        nebulaGlowC = Color(0xFFFACC15)
    ),
    DAYLIGHT(
        id = "daylight",
        displayName = "Milky Way Mist",
        subtitle = "Bright frosted starlight glass",
        brandBadge = "MILKY WAY",
        launcherLabel = "PayPannu Mist",
        swatchPrimary = Color(0xFF0B5FFF),
        swatchSecondary = Color(0xFF6E4DFF),
        swatchBg = Color(0xFFF1F5FE),
        logoLetterColor = Color(0xFF0B1426),
        logoAccentColor = Color(0xFF0B5FFF),
        nebulaGlowA = Color(0xFF60A5FA),
        nebulaGlowB = Color(0xFFA78BFA),
        nebulaGlowC = Color(0xFF2DD4BF),
        isLight = true
    ),
    DYNAMIC(
        id = "dynamic",
        displayName = "Dynamic Galaxy",
        subtitle = "Matches your wallpaper colors",
        brandBadge = "DYNAMIC",
        launcherLabel = "PayPannu Flex",
        swatchPrimary = Color(0xFF67D4EF),
        swatchSecondary = Color(0xFFE0B3FF),
        swatchBg = Color(0xFF0B111C),
        logoLetterColor = Color(0xFFF4F8FF),
        logoAccentColor = Color(0xFF67D4EF),
        nebulaGlowA = Color(0xFF38BDF8),
        nebulaGlowB = Color(0xFFC084FC),
        nebulaGlowC = Color(0xFF2DD4BF)
    ),
    MACHA_GOLD(
        id = "macha_gold",
        displayName = "Supernova Gold",
        subtitle = "Secret Macha Tanglish galaxy",
        brandBadge = "SUPERNOVA",
        launcherLabel = "PayPannu Gold",
        swatchPrimary = Color(0xFFFFD84D),
        swatchSecondary = Color(0xFFFF4FD8),
        swatchBg = Color(0xFF11091C),
        logoLetterColor = Color(0xFFFFFBF0),
        logoAccentColor = Color(0xFFFFD84D),
        nebulaGlowA = Color(0xFFF59E0B),
        nebulaGlowB = Color(0xFFD946EF),
        nebulaGlowC = Color(0xFF38BDF8),
        isSecret = true
    );

    companion object {
        fun fromId(id: String?): AppThemeOption =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SAPPHIRE
    }
}

private val AndromedaGlassScheme = darkColorScheme(
    primary = Color(0xFF57D7FF),
    onPrimary = Color(0xFF00273B),
    primaryContainer = Color(0xFF13264A),
    onPrimaryContainer = Color(0xFFB5ECFF),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF1F0D4A),
    secondaryContainer = Color(0x38A78BFA),
    onSecondaryContainer = Color(0xFFDED4FF),
    tertiary = Color(0xFF3BF2CE),
    error = Color(0xFFFF7285),
    onError = Color(0xFF06091A),
    errorContainer = Color(0x30FF7285),
    onErrorContainer = Color(0xFFFFABB6),
    background = Color(0xFF06091A),
    onBackground = Color(0xFFF4F8FF),
    surface = Color(0xFF0E1630),
    onSurface = Color(0xFFF4F8FF),
    surfaceVariant = Color(0xFF18254A),
    onSurfaceVariant = Color(0xFFA7BCE0),
    outline = Color(0x4D8FD6FF),
    outlineVariant = Color(0xFF1E2D55)
)

private val AuroraBorealisScheme = darkColorScheme(
    primary = Color(0xFF38F2C6),
    onPrimary = Color(0xFF002E24),
    primaryContainer = Color(0xFF0D2B33),
    onPrimaryContainer = Color(0xFFA8FBE7),
    secondary = Color(0xFF60A5FA),
    onSecondary = Color(0xFF04224A),
    secondaryContainer = Color(0x3060A5FA),
    onSecondaryContainer = Color(0xFFBFDBFE),
    tertiary = Color(0xFFFFD072),
    error = Color(0xFFFF7676),
    onError = Color(0xFF041018),
    errorContainer = Color(0x2EFF7676),
    onErrorContainer = Color(0xFFFFB3B3),
    background = Color(0xFF041018),
    onBackground = Color(0xFFF0FDFB),
    surface = Color(0xFF0B1F2B),
    onSurface = Color(0xFFF0FDFB),
    surfaceVariant = Color(0xFF123040),
    onSurfaceVariant = Color(0xFF9AC5CE),
    outline = Color(0x4D6FE8D8),
    outlineVariant = Color(0xFF153847)
)

private val OrionNebulaScheme = darkColorScheme(
    primary = Color(0xFFC09BFF),
    onPrimary = Color(0xFF2B006E),
    primaryContainer = Color(0xFF2A164F),
    onPrimaryContainer = Color(0xFFE3D2FF),
    secondary = Color(0xFFFF7AC6),
    onSecondary = Color(0xFF47002A),
    secondaryContainer = Color(0x33FF7AC6),
    onSecondaryContainer = Color(0xFFFFCBE8),
    tertiary = Color(0xFF66E2FF),
    error = Color(0xFFFF7285),
    onError = Color(0xFF0D0720),
    errorContainer = Color(0x2EFF7285),
    onErrorContainer = Color(0xFFFFA8B5),
    background = Color(0xFF0D0720),
    onBackground = Color(0xFFF8F2FF),
    surface = Color(0xFF190F36),
    onSurface = Color(0xFFF8F2FF),
    surfaceVariant = Color(0xFF27194E),
    onSurfaceVariant = Color(0xFFC2AFE6),
    outline = Color(0x4DD7C2FF),
    outlineVariant = Color(0xFF2E1E59)
)

private val SolarFlareScheme = darkColorScheme(
    primary = Color(0xFFFFAE52),
    onPrimary = Color(0xFF3C1C00),
    primaryContainer = Color(0xFF3D1F1A),
    onPrimaryContainer = Color(0xFFFFD8A8),
    secondary = Color(0xFFFF6B81),
    onSecondary = Color(0xFF400011),
    secondaryContainer = Color(0x33FF6B81),
    onSecondaryContainer = Color(0xFFFFC1CC),
    tertiary = Color(0xFFFFE066),
    error = Color(0xFFFF6670),
    onError = Color(0xFF170B0E),
    errorContainer = Color(0x2EFF6670),
    onErrorContainer = Color(0xFFFFB2B8),
    background = Color(0xFF170B0E),
    onBackground = Color(0xFFFFF6F0),
    surface = Color(0xFF28131A),
    onSurface = Color(0xFFFFF6F0),
    surfaceVariant = Color(0xFF3A1C25),
    onSurfaceVariant = Color(0xFFDCB4AE),
    outline = Color(0x4DFFD1B0),
    outlineVariant = Color(0xFF42212B)
)

private val MilkyWayMistScheme = lightColorScheme(
    primary = Color(0xFF0B5FFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE9FF),
    onPrimaryContainer = Color(0xFF00328F),
    secondary = Color(0xFF6E4DFF),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE9E2FF),
    onSecondaryContainer = Color(0xFF3217B5),
    tertiary = Color(0xFF008B80),
    error = Color(0xFFD12B44),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE2E7),
    onErrorContainer = Color(0xFF8A1025),
    background = Color(0xFFF1F5FE),
    onBackground = Color(0xFF0B1426),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B1426),
    surfaceVariant = Color(0xFFE4ECFA),
    onSurfaceVariant = Color(0xFF45597A),
    outline = Color(0xFFB5C7E6),
    outlineVariant = Color(0xFFDCE6F7)
)

private val SupernovaGoldScheme = darkColorScheme(
    primary = Color(0xFFFFD84D),
    onPrimary = Color(0xFF332600),
    primaryContainer = Color(0xFF382914),
    onPrimaryContainer = Color(0xFFFFEDA6),
    secondary = Color(0xFFFF4FD8),
    onSecondary = Color(0xFF3D0031),
    secondaryContainer = Color(0x33FF4FD8),
    onSecondaryContainer = Color(0xFFFFB3EE),
    tertiary = Color(0xFF57D7FF),
    error = Color(0xFFFF7070),
    onError = Color(0xFF11091C),
    errorContainer = Color(0x2EFF7070),
    onErrorContainer = Color(0xFFFFB0B0),
    background = Color(0xFF11091C),
    onBackground = Color(0xFFFFFBF0),
    surface = Color(0xFF1F1330),
    onSurface = Color(0xFFFFFBF0),
    surfaceVariant = Color(0xFF2F1E46),
    onSurfaceVariant = Color(0xFFD2C0E8),
    outline = Color(0x55FFE27A),
    outlineVariant = Color(0xFF382452)
)

// Half-rounded liquid glass icon/pill geometry across PayPannu
private val QuickPocketShapes = Shapes(
    small = RoundedCornerShape(percent = 50),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun QuickPocketTheme(
    themeOption: AppThemeOption = AppThemeOption.SAPPHIRE,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme: ColorScheme = when (themeOption) {
        AppThemeOption.SAPPHIRE -> AndromedaGlassScheme
        AppThemeOption.AQUA -> AuroraBorealisScheme
        AppThemeOption.VIOLET -> OrionNebulaScheme
        AppThemeOption.SUNSET -> SolarFlareScheme
        AppThemeOption.DAYLIGHT -> MilkyWayMistScheme
        AppThemeOption.MACHA_GOLD -> SupernovaGoldScheme
        AppThemeOption.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(context)
            } else {
                AndromedaGlassScheme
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
