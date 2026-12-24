package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppearanceMode(val id: String, val label: String) {
    SYSTEM("system", "Follow Phone"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): AppearanceMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SYSTEM
    }
}

enum class ThemePackCategory(val label: String) {
    CORE("Glass"),
    HYPERCARS("Cars"),
    ANIME("Anime")
}

/**
 * Curated Glass, Cars, and Anime theme packs.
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
    val isSecret: Boolean = false,
    val category: ThemePackCategory = ThemePackCategory.CORE
) {
    // Glass Theme Packs
    SAPPHIRE(
        id = "sapphire",
        displayName = "Obsidian Glass",
        subtitle = "Smoked sapphire liquid glass · dark",
        brandBadge = "GLASS",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF5AC8FA),
        swatchSecondary = Color(0xFF7C9EFF),
        swatchBg = Color(0xFF04060A),
        logoLetterColor = Color(0xFFF6F8FC),
        logoAccentColor = Color(0xFF5AC8FA),
        nebulaGlowA = Color(0xFF1E5CA8),
        nebulaGlowB = Color(0xFF3A4C7A),
        nebulaGlowC = Color(0xFF5AC8FA),
        category = ThemePackCategory.CORE
    ),
    DAYLIGHT(
        id = "daylight",
        displayName = "Aurora Frost",
        subtitle = "Iridescent liquid glass · light",
        brandBadge = "FROST",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF2B6CF6),
        swatchSecondary = Color(0xFF7C66F5),
        swatchBg = Color(0xFFECEFF6),
        logoLetterColor = Color(0xFF101624),
        logoAccentColor = Color(0xFF2B6CF6),
        nebulaGlowA = Color(0xFFF8D2B0),
        nebulaGlowB = Color(0xFF9AC5FF),
        nebulaGlowC = Color(0xFFCBB6FF),
        isLight = true,
        category = ThemePackCategory.CORE
    ),
    PRISM_GLASS(
        id = "prism_glass",
        displayName = "Prism Aqua",
        subtitle = "Crystal cyan refraction · dark",
        brandBadge = "PRISM",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF38F2C6),
        swatchSecondary = Color(0xFF60A5FA),
        swatchBg = Color(0xFF041018),
        logoLetterColor = Color(0xFFFFFFFF),
        logoAccentColor = Color(0xFF10B981),
        nebulaGlowA = Color(0xFF10B981),
        nebulaGlowB = Color(0xFF06B6D4),
        nebulaGlowC = Color(0xFF38F2C6),
        category = ThemePackCategory.CORE
    ),

    // Sports & Hypercar Theme Packs
    CARBON_APEX(
        id = "carbon_apex",
        displayName = "911 GT3 R Carbon",
        subtitle = "Matte carbon GT3 R & acid-lime",
        brandBadge = "GT3 R",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFFB4FF39),
        swatchSecondary = Color(0xFF94A3B8),
        swatchBg = Color(0xFF080A0C),
        logoLetterColor = Color(0xFFF7FEE7),
        logoAccentColor = Color(0xFFB4FF39),
        nebulaGlowA = Color(0xFF1E293B),
        nebulaGlowB = Color(0xFF65A30D),
        nebulaGlowC = Color(0xFFA3E635),
        category = ThemePackCategory.HYPERCARS
    ),
    MONZA_ROSSO(
        id = "monza_rosso",
        displayName = "Monza Rosso",
        subtitle = "Italian racing scarlet & champagne",
        brandBadge = "ROSSO",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFFFF2436),
        swatchSecondary = Color(0xFFFFD166),
        swatchBg = Color(0xFF140506),
        logoLetterColor = Color(0xFFFFF5F5),
        logoAccentColor = Color(0xFFFF2436),
        nebulaGlowA = Color(0xFFDC2626),
        nebulaGlowB = Color(0xFF991B1B),
        nebulaGlowC = Color(0xFFFBBF24),
        category = ThemePackCategory.HYPERCARS
    ),
    PAPAYA_AERO(
        id = "papaya_aero",
        displayName = "Papaya Aero",
        subtitle = "Track papaya orange & tungsten",
        brandBadge = "AERO",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFFFF8000),
        swatchSecondary = Color(0xFF47B2FF),
        swatchBg = Color(0xFF0E0C0A),
        logoLetterColor = Color(0xFFFFFAF5),
        logoAccentColor = Color(0xFFFF8000),
        nebulaGlowA = Color(0xFFFF6B00),
        nebulaGlowB = Color(0xFF0EA5E9),
        nebulaGlowC = Color(0xFFFB923C),
        category = ThemePackCategory.HYPERCARS
    ),
    SILVER_ARROW(
        id = "silver_arrow",
        displayName = "Silver Arrow",
        subtitle = "Liquid titanium & teal aero",
        brandBadge = "SILVER",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF00D2BE),
        swatchSecondary = Color(0xFFE2E8F0),
        swatchBg = Color(0xFF090D10),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF00D2BE),
        nebulaGlowA = Color(0xFF00A19B),
        nebulaGlowB = Color(0xFF64748B),
        nebulaGlowC = Color(0xFF2DD4BF),
        category = ThemePackCategory.HYPERCARS
    ),
    MIDNIGHT_GT(
        id = "midnight_gt",
        displayName = "Midnight GT",
        subtitle = "Bayside cobalt & pearl shimmer",
        brandBadge = "GT-R",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF2979FF),
        swatchSecondary = Color(0xFF00E5FF),
        swatchBg = Color(0xFF050A18),
        logoLetterColor = Color(0xFFF0F6FF),
        logoAccentColor = Color(0xFF2979FF),
        nebulaGlowA = Color(0xFF1E40AF),
        nebulaGlowB = Color(0xFF0284C7),
        nebulaGlowC = Color(0xFF60A5FA),
        category = ThemePackCategory.HYPERCARS
    ),

    // Anime Theme Packs
    GRAND_LINE(
        id = "grand_line",
        displayName = "Grand Line",
        subtitle = "Straw-hat gold, ocean & crimson",
        brandBadge = "VOYAGE",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFFFFCA3A),
        swatchSecondary = Color(0xFF2196F3),
        swatchBg = Color(0xFF061326),
        logoLetterColor = Color(0xFFFFFBF0),
        logoAccentColor = Color(0xFFFFCA3A),
        nebulaGlowA = Color(0xFF0284C7),
        nebulaGlowB = Color(0xFFE63946),
        nebulaGlowC = Color(0xFFFFCA3A),
        category = ThemePackCategory.ANIME
    ),
    SUN_CLOUD(
        id = "sun_cloud",
        displayName = "Sun Cloud",
        subtitle = "Awakened violet & pearl glow",
        brandBadge = "DRUMS",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFFE0AAFF),
        swatchSecondary = Color(0xFFFFFFFF),
        swatchBg = Color(0xFF110B1F),
        logoLetterColor = Color(0xFFFAF6FF),
        logoAccentColor = Color(0xFFC77DFF),
        nebulaGlowA = Color(0xFF9D4EDD),
        nebulaGlowB = Color(0xFFE0AAFF),
        nebulaGlowC = Color(0xFF5A189A),
        category = ThemePackCategory.ANIME
    ),
    HIDDEN_LEAF(
        id = "hidden_leaf",
        displayName = "Hidden Leaf",
        subtitle = "Foxfire ember orange & charcoal",
        brandBadge = "LEAF",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFFFF7A00),
        swatchSecondary = Color(0xFFFFB703),
        swatchBg = Color(0xFF150B06),
        logoLetterColor = Color(0xFFFFF8F2),
        logoAccentColor = Color(0xFFFF7A00),
        nebulaGlowA = Color(0xFFEA580C),
        nebulaGlowB = Color(0xFFF59E0B),
        nebulaGlowC = Color(0xFFDC2626),
        category = ThemePackCategory.ANIME
    ),
    AZURE_STORM(
        id = "azure_storm",
        displayName = "Azure Storm",
        subtitle = "Electric chakra cyan & indigo",
        brandBadge = "STORM",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF38BDF8),
        swatchSecondary = Color(0xFF818CF8),
        swatchBg = Color(0xFF060A1D),
        logoLetterColor = Color(0xFFF0F9FF),
        logoAccentColor = Color(0xFF38BDF8),
        nebulaGlowA = Color(0xFF0EA5E9),
        nebulaGlowB = Color(0xFF6366F1),
        nebulaGlowC = Color(0xFFE0F2FE),
        category = ThemePackCategory.ANIME
    );

    companion object {
        fun fromId(id: String?): AppThemeOption =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SAPPHIRE
    }
}

private fun packDarkScheme(option: AppThemeOption): ColorScheme = darkColorScheme(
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

private val ObsidianGlassScheme = darkColorScheme(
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

private val PrismAquaScheme = darkColorScheme(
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

private val AuroraFrostScheme = lightColorScheme(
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

private val QuickPocketShapes = Shapes(
    small = RoundedCornerShape(percent = 50),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

private fun darkenForLightSurface(color: Color): Color {
    // Preserve hue while ensuring dark, legible contrast against light glass surfaces
    val maxChannel = maxOf(color.red, color.green, color.blue).coerceAtLeast(0.01f)
    val lum = 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue
    return if (lum > 0.36f) {
        val scale = (0.42f / maxChannel).coerceIn(0.28f, 0.72f)
        Color(
            red = (color.red * scale).coerceIn(0f, 1f),
            green = (color.green * scale).coerceIn(0f, 1f),
            blue = (color.blue * scale).coerceIn(0f, 1f),
            alpha = 1f
        )
    } else {
        color.copy(
            red = (color.red * 0.82f).coerceIn(0f, 1f),
            green = (color.green * 0.78f).coerceIn(0f, 1f),
            blue = (color.blue * 0.88f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }
}

private fun packLightScheme(option: AppThemeOption): ColorScheme {
    val legiblePrimary = darkenForLightSurface(option.swatchPrimary)
    val legibleSecondary = darkenForLightSurface(option.swatchSecondary)
    return lightColorScheme(
        primary = legiblePrimary,
        onPrimary = Color.White,
        primaryContainer = legiblePrimary.copy(alpha = 0.16f),
        onPrimaryContainer = Color(0xFF0E172A),
        secondary = legibleSecondary,
        onSecondary = Color.White,
        secondaryContainer = legibleSecondary.copy(alpha = 0.16f),
        onSecondaryContainer = Color(0xFF1E1B4B),
        tertiary = Color(0xFF159E6E),
        error = Color(0xFFD93048),
        onError = Color.White,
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
}

@Composable
fun QuickPocketTheme(
    themeOption: AppThemeOption = AppThemeOption.SAPPHIRE,
    useLightMode: Boolean = themeOption.isLight,
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = if (useLightMode) {
        when (themeOption) {
            AppThemeOption.DAYLIGHT,
            AppThemeOption.SAPPHIRE -> AuroraFrostScheme
            else -> packLightScheme(themeOption)
        }
    } else {
        when (themeOption) {
            AppThemeOption.SAPPHIRE,
            AppThemeOption.DAYLIGHT -> ObsidianGlassScheme
            AppThemeOption.PRISM_GLASS -> PrismAquaScheme
            else -> packDarkScheme(themeOption)
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuickPocketTypography,
        shapes = QuickPocketShapes,
        content = content
    )
}
