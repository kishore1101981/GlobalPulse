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
    HEROES("Heroes"),
    ANIME("Anime"),
    HYPERCARS("Hypercars")
}

/**
 * Curated glass, hero-inspired, anime-inspired, and hypercar-inspired theme packs.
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
    val isSecret: Boolean = false,
    val category: ThemePackCategory = ThemePackCategory.CORE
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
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
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFFFFD84D),
        swatchSecondary = Color(0xFFFF4FD8),
        swatchBg = Color(0xFF11091C),
        logoLetterColor = Color(0xFFFFFBF0),
        logoAccentColor = Color(0xFFFFD84D),
        nebulaGlowA = Color(0xFFF59E0B),
        nebulaGlowB = Color(0xFFD946EF),
        nebulaGlowC = Color(0xFF38BDF8),
        isSecret = true,
        category = ThemePackCategory.CORE
    ),
    // Hero-Inspired Theme Packs (Marvel / DC aesthetic vibes)
    ARC_ARMOR(
        id = "arc_armor",
        displayName = "Arc Armor",
        subtitle = "Crimson suit & cyan reactor glow",
        brandBadge = "ARC",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF38E8FF),
        swatchSecondary = Color(0xFFFF3B4E),
        swatchBg = Color(0xFF14070A),
        logoLetterColor = Color(0xFFFFF5F6),
        logoAccentColor = Color(0xFFFFC857),
        nebulaGlowA = Color(0xFFC81D25),
        nebulaGlowB = Color(0xFF00B4D8),
        nebulaGlowC = Color(0xFFFFBE0B),
        category = ThemePackCategory.HEROES
    ),
    NIGHT_VIGILANTE(
        id = "night_vigilante",
        displayName = "Night Vigilante",
        subtitle = "Noir carbon & signal amber",
        brandBadge = "NOIR",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFFF5B700),
        swatchSecondary = Color(0xFF6C7A89),
        swatchBg = Color(0xFF07080B),
        logoLetterColor = Color(0xFFF4F6FA),
        logoAccentColor = Color(0xFFF5B700),
        nebulaGlowA = Color(0xFF2B3442),
        nebulaGlowB = Color(0xFFB58300),
        nebulaGlowC = Color(0xFF475569),
        category = ThemePackCategory.HEROES
    ),
    AZURE_VALOR(
        id = "azure_valor",
        displayName = "Azure Valor",
        subtitle = "Royal steel blue & crimson cape",
        brandBadge = "VALOR",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF3B82F6),
        swatchSecondary = Color(0xFFEF4444),
        swatchBg = Color(0xFF070E1F),
        logoLetterColor = Color(0xFFF4F8FF),
        logoAccentColor = Color(0xFF60A5FA),
        nebulaGlowA = Color(0xFF1D4ED8),
        nebulaGlowB = Color(0xFFDC2626),
        nebulaGlowC = Color(0xFFFACC15),
        category = ThemePackCategory.HEROES
    ),
    EMERALD_WILL(
        id = "emerald_will",
        displayName = "Emerald Will",
        subtitle = "Cosmic ring green & obsidian",
        brandBadge = "WILL",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFF00E676),
        swatchSecondary = Color(0xFF64FFDA),
        swatchBg = Color(0xFF04120A),
        logoLetterColor = Color(0xFFF0FFF6),
        logoAccentColor = Color(0xFF00E676),
        nebulaGlowA = Color(0xFF00C853),
        nebulaGlowB = Color(0xFF1DE9B6),
        nebulaGlowC = Color(0xFF00E676),
        category = ThemePackCategory.HEROES
    ),
    CRIMSON_STRIDE(
        id = "crimson_stride",
        displayName = "Crimson Stride",
        subtitle = "Supersonic red & lightning gold",
        brandBadge = "BOLT",
        launcherLabel = "WorldPulse",
        swatchPrimary = Color(0xFFFFD60A),
        swatchSecondary = Color(0xFFFF2D55),
        swatchBg = Color(0xFF1A060B),
        logoLetterColor = Color(0xFFFFF8F0),
        logoAccentColor = Color(0xFFFFD60A),
        nebulaGlowA = Color(0xFFD90429),
        nebulaGlowB = Color(0xFFFFBE0B),
        nebulaGlowC = Color(0xFFFF595E),
        category = ThemePackCategory.HEROES
    ),
    // Anime-Inspired Theme Packs (One Piece / Naruto aesthetic vibes)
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
    ),
    // Hyper Sports Car Theme Packs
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

// Half-rounded liquid glass icon/pill geometry across WorldPulse
private val QuickPocketShapes = Shapes(
    small = RoundedCornerShape(percent = 50),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

private fun packLightScheme(option: AppThemeOption): ColorScheme = lightColorScheme(
    primary = option.swatchPrimary.copy(
        red = (option.swatchPrimary.red * 0.78f).coerceIn(0f, 1f),
        green = (option.swatchPrimary.green * 0.72f).coerceIn(0f, 1f),
        blue = (option.swatchPrimary.blue * 0.85f).coerceIn(0f, 1f)
    ),
    onPrimary = Color.White,
    primaryContainer = option.swatchPrimary.copy(alpha = 0.16f),
    onPrimaryContainer = Color(0xFF0E172A),
    secondary = option.swatchSecondary,
    onSecondary = Color.White,
    secondaryContainer = option.swatchSecondary.copy(alpha = 0.16f),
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

@Composable
fun QuickPocketTheme(
    themeOption: AppThemeOption = AppThemeOption.SAPPHIRE,
    useLightMode: Boolean = themeOption.isLight,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme: ColorScheme = if (useLightMode) {
        when (themeOption) {
            AppThemeOption.DAYLIGHT,
            AppThemeOption.SAPPHIRE -> MilkyWayMistScheme
            AppThemeOption.DYNAMIC -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    androidx.compose.material3.dynamicLightColorScheme(context)
                } else {
                    MilkyWayMistScheme
                }
            }
            else -> packLightScheme(themeOption)
        }
    } else {
        when (themeOption) {
            AppThemeOption.SAPPHIRE,
            AppThemeOption.DAYLIGHT -> AndromedaGlassScheme
            AppThemeOption.AQUA -> AuroraBorealisScheme
            AppThemeOption.VIOLET -> OrionNebulaScheme
            AppThemeOption.SUNSET -> SolarFlareScheme
            AppThemeOption.MACHA_GOLD -> SupernovaGoldScheme
            AppThemeOption.DYNAMIC -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    dynamicDarkColorScheme(context)
                } else {
                    AndromedaGlassScheme
                }
            }
            else -> galaxyDarkScheme(themeOption)
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuickPocketTypography,
        shapes = QuickPocketShapes,
        content = content
    )
}
