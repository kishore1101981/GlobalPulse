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
 * Curated Local Group & neighboring Galaxy Glass themes bundled into PayPannu.
 * Preserves all original theme IDs so existing saved user preferences remain compatible.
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
        displayName = "Obsidian Globe",
        subtitle = "Deep space glass · live flights",
        brandBadge = "OBSIDIAN",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF5AC8FA),
        swatchSecondary = Color(0xFF7C9EFF),
        swatchBg = Color(0xFF04060A),
        logoLetterColor = Color(0xFFF6F8FC),
        logoAccentColor = Color(0xFF5AC8FA),
        nebulaGlowA = Color(0xFF1E5CA8),
        nebulaGlowB = Color(0xFF3A4C7A),
        nebulaGlowC = Color(0xFF5AC8FA)
    ),
    AQUA(
        id = "aqua",
        displayName = "Triangulum (M33)",
        subtitle = "Emerald spiral neighbor · 2.7M ly",
        brandBadge = "TRIANGULUM",
        launcherLabel = "PayPannu",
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
        displayName = "Large Magellanic Cloud",
        subtitle = "Milky Way satellite · 163k ly",
        brandBadge = "LMC",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFFC09BFF),
        swatchSecondary = Color(0xFFFF7AC6),
        swatchBg = Color(0xFF0D0720),
        logoLetterColor = Color(0xFFF8F2FF),
        logoAccentColor = Color(0xFFC09BFF),
        nebulaGlowA = Color(0xFF7C3AED),
        nebulaGlowB = Color(0xFFEC4899),
        nebulaGlowC = Color(0xFF38BDF8)
    ),
    SMC(
        id = "smc",
        displayName = "Small Magellanic Cloud",
        subtitle = "Misty lavender dwarf · 200k ly",
        brandBadge = "SMC",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFF93C5FD),
        swatchSecondary = Color(0xFFD8B4FE),
        swatchBg = Color(0xFF090B1E),
        logoLetterColor = Color(0xFFF5F3FF),
        logoAccentColor = Color(0xFF93C5FD),
        nebulaGlowA = Color(0xFF6366F1),
        nebulaGlowB = Color(0xFFC084FC),
        nebulaGlowC = Color(0xFF7DD3FC)
    ),
    CANIS_MAJOR(
        id = "canis_major",
        displayName = "Canis Major Dwarf",
        subtitle = "Nearest dwarf galaxy · 25k ly",
        brandBadge = "CANIS MAJOR",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFFFF8A65),
        swatchSecondary = Color(0xFFE57373),
        swatchBg = Color(0xFF16090B),
        logoLetterColor = Color(0xFFFFF5F2),
        logoAccentColor = Color(0xFFFF8A65),
        nebulaGlowA = Color(0xFFEA580C),
        nebulaGlowB = Color(0xFFBE123C),
        nebulaGlowC = Color(0xFFFDBA74)
    ),
    SUNSET(
        id = "sunset",
        displayName = "Sagittarius Dwarf",
        subtitle = "Orbiting dwarf stream · 65k ly",
        brandBadge = "SAGITTARIUS",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFFFFAE52),
        swatchSecondary = Color(0xFFFF6B81),
        swatchBg = Color(0xFF170B0E),
        logoLetterColor = Color(0xFFFFF6F0),
        logoAccentColor = Color(0xFFFFAE52),
        nebulaGlowA = Color(0xFFF97316),
        nebulaGlowB = Color(0xFFE11D48),
        nebulaGlowC = Color(0xFFFACC15)
    ),
    URSA_MINOR(
        id = "ursa_minor",
        displayName = "Ursa Minor Dwarf",
        subtitle = "Polar ice-blue dwarf · 225k ly",
        brandBadge = "URSA MINOR",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFF7DD3FC),
        swatchSecondary = Color(0xFFE0F2FE),
        swatchBg = Color(0xFF060E18),
        logoLetterColor = Color(0xFFF0F9FF),
        logoAccentColor = Color(0xFF7DD3FC),
        nebulaGlowA = Color(0xFF0284C7),
        nebulaGlowB = Color(0xFF38BDF8),
        nebulaGlowC = Color(0xFFBAE6FD)
    ),
    DRACO(
        id = "draco",
        displayName = "Draco Dwarf",
        subtitle = "Deep jade satellite · 260k ly",
        brandBadge = "DRACO",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFF4ADE80),
        swatchSecondary = Color(0xFF2DD4BF),
        swatchBg = Color(0xFF05130E),
        logoLetterColor = Color(0xFFF0FDF4),
        logoAccentColor = Color(0xFF4ADE80),
        nebulaGlowA = Color(0xFF16A34A),
        nebulaGlowB = Color(0xFF0D9488),
        nebulaGlowC = Color(0xFF86EFAC)
    ),
    SCULPTOR(
        id = "sculptor",
        displayName = "Sculptor Dwarf",
        subtitle = "Teal & copper neighbor · 290k ly",
        brandBadge = "SCULPTOR",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFF2DD4BF),
        swatchSecondary = Color(0xFFFBBF24),
        swatchBg = Color(0xFF061314),
        logoLetterColor = Color(0xFFF0FDFA),
        logoAccentColor = Color(0xFF2DD4BF),
        nebulaGlowA = Color(0xFF0F766E),
        nebulaGlowB = Color(0xFFD97706),
        nebulaGlowC = Color(0xFF5EEAD4)
    ),
    CARINA(
        id = "carina",
        displayName = "Carina Dwarf",
        subtitle = "Rose-violet satellite · 330k ly",
        brandBadge = "CARINA",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFFF472B6),
        swatchSecondary = Color(0xFFA78BFA),
        swatchBg = Color(0xFF160814),
        logoLetterColor = Color(0xFFFDF2F8),
        logoAccentColor = Color(0xFFF472B6),
        nebulaGlowA = Color(0xFFDB2777),
        nebulaGlowB = Color(0xFF7C3AED),
        nebulaGlowC = Color(0xFFF9A8D4)
    ),
    FORNAX(
        id = "fornax",
        displayName = "Fornax Dwarf",
        subtitle = "Desert gold dwarf · 460k ly",
        brandBadge = "FORNAX",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFFFCD34D),
        swatchSecondary = Color(0xFFFB923C),
        swatchBg = Color(0xFF150F06),
        logoLetterColor = Color(0xFFFFFBEB),
        logoAccentColor = Color(0xFFFCD34D),
        nebulaGlowA = Color(0xFFD97706),
        nebulaGlowB = Color(0xFFB45309),
        nebulaGlowC = Color(0xFFFDE68A)
    ),
    BARNARDS(
        id = "barnards",
        displayName = "Barnard's Galaxy",
        subtitle = "Irregular lime dwarf · 1.6M ly",
        brandBadge = "BARNARD",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFFA3E635),
        swatchSecondary = Color(0xFF38BDF8),
        swatchBg = Color(0xFF0A120A),
        logoLetterColor = Color(0xFFF7FEE7),
        logoAccentColor = Color(0xFFA3E635),
        nebulaGlowA = Color(0xFF65A30D),
        nebulaGlowB = Color(0xFF0284C7),
        nebulaGlowC = Color(0xFFBEF264)
    ),
    SOMBRERO(
        id = "sombrero",
        displayName = "Sombrero (M104)",
        subtitle = "Indigo & molten gold · 29M ly",
        brandBadge = "SOMBRERO",
        launcherLabel = "PayPannu",
        swatchPrimary = Color(0xFFEAB308),
        swatchSecondary = Color(0xFF818CF8),
        swatchBg = Color(0xFF08091A),
        logoLetterColor = Color(0xFFFEFCE8),
        logoAccentColor = Color(0xFFEAB308),
        nebulaGlowA = Color(0xFF4F46E5),
        nebulaGlowB = Color(0xFFCA8A04),
        nebulaGlowC = Color(0xFFFDE047)
    ),
    DAYLIGHT(
        id = "daylight",
        displayName = "Aurora Frost",
        subtitle = "Iridescent liquid glass · light",
        brandBadge = "AURORA",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF2B6CF6),
        swatchSecondary = Color(0xFF7C66F5),
        swatchBg = Color(0xFFECEFF6),
        logoLetterColor = Color(0xFF101624),
        logoAccentColor = Color(0xFF2B6CF6),
        nebulaGlowA = Color(0xFFF8D2B0),
        nebulaGlowB = Color(0xFF9AC5FF),
        nebulaGlowC = Color(0xFFCBB6FF),
        isLight = true
    ),
    DYNAMIC(
        id = "dynamic",
        displayName = "Dynamic Galaxy",
        subtitle = "Matches your wallpaper colors",
        brandBadge = "DYNAMIC",
        launcherLabel = "PayPannu",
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
        launcherLabel = "PayPannu",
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

private fun galaxyDarkScheme(option: AppThemeOption): ColorScheme = darkColorScheme(
    primary = option.swatchPrimary,
    onPrimary = Color(0xFF081018),
    primaryContainer = option.swatchPrimary.copy(alpha = 0.22f),
    onPrimaryContainer = option.logoLetterColor,
    secondary = option.swatchSecondary,
    onSecondary = Color(0xFF110A20),
    secondaryContainer = option.swatchSecondary.copy(alpha = 0.22f),
    onSecondaryContainer = option.logoLetterColor,
    tertiary = option.nebulaGlowC,
    error = Color(0xFFFF7285),
    onError = option.swatchBg,
    errorContainer = Color(0x30FF7285),
    onErrorContainer = Color(0xFFFFABB6),
    background = option.swatchBg,
    onBackground = option.logoLetterColor,
    surface = Color(
        red = (option.swatchBg.red + 0.045f).coerceAtMost(1f),
        green = (option.swatchBg.green + 0.045f).coerceAtMost(1f),
        blue = (option.swatchBg.blue + 0.065f).coerceAtMost(1f)
    ),
    onSurface = option.logoLetterColor,
    surfaceVariant = Color(
        red = (option.swatchBg.red + 0.09f).coerceAtMost(1f),
        green = (option.swatchBg.green + 0.09f).coerceAtMost(1f),
        blue = (option.swatchBg.blue + 0.12f).coerceAtMost(1f)
    ),
    onSurfaceVariant = option.logoLetterColor.copy(alpha = 0.72f),
    outline = option.swatchPrimary.copy(alpha = 0.32f),
    outlineVariant = option.logoLetterColor.copy(alpha = 0.14f)
)

private val AndromedaGlassScheme = darkColorScheme(
    primary = Color(0xFF5AC8FA),
    onPrimary = Color(0xFF021F2D),
    primaryContainer = Color(0xFF142236),
    onPrimaryContainer = Color(0xFFC8EEFF),
    secondary = Color(0xFF8EA8FF),
    onSecondary = Color(0xFF101A3B),
    secondaryContainer = Color(0x2D8EA8FF),
    onSecondaryContainer = Color(0xFFDDE5FF),
    tertiary = Color(0xFF34C759),
    error = Color(0xFFFF453A),
    onError = Color(0xFF04060A),
    errorContainer = Color(0x30FF453A),
    onErrorContainer = Color(0xFFFFB4AE),
    background = Color(0xFF04060A),
    onBackground = Color(0xFFF5F8FD),
    surface = Color(0xFF11151E),
    onSurface = Color(0xFFF5F8FD),
    surfaceVariant = Color(0xFF1A202D),
    onSurfaceVariant = Color(0xFFA6B0C2),
    outline = Color(0x3DFFFFFF),
    outlineVariant = Color(0x1FFFFFFF)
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
    primary = Color(0xFF2B6CF6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE7FF),
    onPrimaryContainer = Color(0xFF0A2C7A),
    secondary = Color(0xFF7B61FF),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEAE5FF),
    onSecondaryContainer = Color(0xFF2D198A),
    tertiary = Color(0xFF159E6E),
    error = Color(0xFFD93048),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE2E7),
    onErrorContainer = Color(0xFF8A1025),
    background = Color(0xFFECEFF6),
    onBackground = Color(0xFF101624),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101624),
    surfaceVariant = Color(0xFFE3E7F2),
    onSurfaceVariant = Color(0xFF4F596E),
    outline = Color(0x55FFFFFF),
    outlineVariant = Color(0xFFD3DAE8)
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
        AppThemeOption.SMC,
        AppThemeOption.CANIS_MAJOR,
        AppThemeOption.URSA_MINOR,
        AppThemeOption.DRACO,
        AppThemeOption.SCULPTOR,
        AppThemeOption.CARINA,
        AppThemeOption.FORNAX,
        AppThemeOption.BARNARDS,
        AppThemeOption.SOMBRERO -> galaxyDarkScheme(themeOption)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuickPocketTypography,
        shapes = QuickPocketShapes,
        content = content
    )
}
