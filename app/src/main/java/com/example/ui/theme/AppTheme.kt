package com.example.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.travelThemeDataStore by preferencesDataStore(name = "travel_theme_prefs")

enum class AppearanceMode(val id: String, val label: String) {
    SYSTEM("system", "Follow Phone"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): AppearanceMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SYSTEM
    }
}

/**
 * 10 curated WorldPulse themes replacing the old 21-theme & wallpaper backdrop system.
 */
enum class AppTheme(
    val id: String,
    val displayName: String,
    val shortTag: String,
    val subtitle: String,
    val fontSummary: String,
    val isLight: Boolean,
    val isDarkPreferred: Boolean,
    val isGlassEffect: Boolean,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchBg: Color,
    val logoLetterColor: Color,
    val logoAccentColor: Color,
    val nebulaGlowA: Color,
    val nebulaGlowB: Color,
    val nebulaGlowC: Color
) {
    MINIMAL_VIBRANT(
        id = "minimal_vibrant",
        displayName = "Minimal Vibrant",
        shortTag = "VIBRANT",
        subtitle = "Clean layouts with punchy accent colors",
        fontSummary = "Plus Jakarta Sans",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF2563EB),
        swatchSecondary = Color(0xFF10B981),
        swatchBg = Color(0xFFF7F9FC),
        logoLetterColor = Color(0xFF0F172A),
        logoAccentColor = Color(0xFF2563EB),
        nebulaGlowA = Color(0xFF2563EB),
        nebulaGlowB = Color(0xFF10B981),
        nebulaGlowC = Color(0xFFF59E0B)
    ),
    AMOLED_NEON(
        id = "amoled_neon",
        displayName = "Dark / AMOLED Neon",
        shortTag = "AMOLED",
        subtitle = "Pitch-black OLED battery saver with neon glow",
        fontSummary = "Space Grotesk · JetBrains Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF00F5D4),
        swatchSecondary = Color(0xFFFF2E93),
        swatchBg = Color(0xFF000000),
        logoLetterColor = Color(0xFFFFFFFF),
        logoAccentColor = Color(0xFF00F5D4),
        nebulaGlowA = Color(0xFF00F5D4),
        nebulaGlowB = Color(0xFFFF2E93),
        nebulaGlowC = Color(0xFF38BDF8)
    ),
    PASTEL_DOVE(
        id = "pastel_dove",
        displayName = "Pastel Square-Circle",
        shortTag = "PASTEL",
        subtitle = "Soft Dove-style rounded shapes & calm tones",
        fontSummary = "Poppins",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF8B5CF6),
        swatchSecondary = Color(0xFFF472B6),
        swatchBg = Color(0xFFFAF6FB),
        logoLetterColor = Color(0xFF312E42),
        logoAccentColor = Color(0xFF8B5CF6),
        nebulaGlowA = Color(0xFFC4B5FD),
        nebulaGlowB = Color(0xFFFBCFE8),
        nebulaGlowC = Color(0xFFBAE6FD)
    ),
    NEOMORPHIC_GLASS(
        id = "neomorphic_glass",
        displayName = "Neomorphic / Glass",
        shortTag = "GLASS",
        subtitle = "Translucent frosted cards with soft depth",
        fontSummary = "Inter",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF60A5FA),
        swatchSecondary = Color(0xFF2DD4BF),
        swatchBg = Color(0xFF0F172A),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF60A5FA),
        nebulaGlowA = Color(0xFF3B82F6),
        nebulaGlowB = Color(0xFF14B8A6),
        nebulaGlowC = Color(0xFF94A3B8)
    ),
    RETRO_NEON_80S(
        id = "retro_neon_80s",
        displayName = "Retro Neon (80s)",
        shortTag = "SYNTHWAVE",
        subtitle = "Bold synthwave magenta, cyan & arcade contrast",
        fontSummary = "Space Grotesk · IBM Plex Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFFF00A8),
        swatchSecondary = Color(0xFF00E5FF),
        swatchBg = Color(0xFF140724),
        logoLetterColor = Color(0xFFFFF7FB),
        logoAccentColor = Color(0xFFFF00A8),
        nebulaGlowA = Color(0xFFFF00A8),
        nebulaGlowB = Color(0xFF00E5FF),
        nebulaGlowC = Color(0xFFFFB703)
    ),
    MINIMALIST_MONO(
        id = "minimalist_mono",
        displayName = "Nothing Monochrome",
        shortTag = "MONO",
        subtitle = "Black, white & grayscale dot-matrix precision",
        fontSummary = "Space Grotesk · IBM Plex Mono",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFFFFFFF),
        swatchSecondary = Color(0xFF71717A),
        swatchBg = Color(0xFF000000),
        logoLetterColor = Color(0xFFFFFFFF),
        logoAccentColor = Color(0xFFFFFFFF),
        nebulaGlowA = Color(0xFF262626),
        nebulaGlowB = Color(0xFF737373),
        nebulaGlowC = Color(0xFFD4D4D4)
    ),
    EDITORIAL_IOS(
        id = "editorial_ios",
        displayName = "Editorial / iOS-Inspired",
        shortTag = "EDITORIAL",
        subtitle = "Structured grid cards & crisp slate typography",
        fontSummary = "Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF007AFF),
        swatchSecondary = Color(0xFF5856D6),
        swatchBg = Color(0xFFF2F2F7),
        logoLetterColor = Color(0xFF1C1C1E),
        logoAccentColor = Color(0xFF007AFF),
        nebulaGlowA = Color(0xFF007AFF),
        nebulaGlowB = Color(0xFF5856D6),
        nebulaGlowC = Color(0xFF34C759)
    ),
    NATURE_SEASONAL(
        id = "nature_seasonal",
        displayName = "Nature & Seasonal",
        shortTag = "BOTANICAL",
        subtitle = "Earthy greens & seasonal botanical calm",
        fontSummary = "Plus Jakarta Sans",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF15803D),
        swatchSecondary = Color(0xFF65A30D),
        swatchBg = Color(0xFFF3F8F2),
        logoLetterColor = Color(0xFF14281D),
        logoAccentColor = Color(0xFF15803D),
        nebulaGlowA = Color(0xFF16A34A),
        nebulaGlowB = Color(0xFF84CC16),
        nebulaGlowC = Color(0xFFD97706)
    ),
    INTERACTIVE_3D(
        id = "interactive_3d",
        displayName = "Interactive / 3D Depth",
        shortTag = "DEPTH 3D",
        subtitle = "Subtle layered depth gradient & electric edge",
        fontSummary = "Space Grotesk",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF818CF8),
        swatchSecondary = Color(0xFF38BDF8),
        swatchBg = Color(0xFF0B1026),
        logoLetterColor = Color(0xFFEEF2FF),
        logoAccentColor = Color(0xFF818CF8),
        nebulaGlowA = Color(0xFF6366F1),
        nebulaGlowB = Color(0xFF06B6D4),
        nebulaGlowC = Color(0xFFEC4899)
    ),
    OEM_STOCK_HUB(
        id = "oem_stock_hub",
        displayName = "OEM Stock Theme",
        shortTag = "SYSTEM",
        subtitle = "Matches your phone & Material You palette",
        fontSummary = "Roboto Flex",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF0B57D0),
        swatchSecondary = Color(0xFF006A6A),
        swatchBg = Color(0xFFF6F8FC),
        logoLetterColor = Color(0xFF1F1F1F),
        logoAccentColor = Color(0xFF0B57D0),
        nebulaGlowA = Color(0xFF0B57D0),
        nebulaGlowB = Color(0xFF006A6A),
        nebulaGlowC = Color(0xFF6750A4)
    ),
    APPLE_IOS(
        id = "apple_ios",
        displayName = "Apple iOS",
        shortTag = "IOS 18",
        subtitle = "Frosted SF minimalism & Cupertino clarity",
        fontSummary = "Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF007AFF),
        swatchSecondary = Color(0xFF5AC8FA),
        swatchBg = Color(0xFFF2F2F7),
        logoLetterColor = Color(0xFF1C1C1E),
        logoAccentColor = Color(0xFF007AFF),
        nebulaGlowA = Color(0xFF007AFF),
        nebulaGlowB = Color(0xFF5AC8FA),
        nebulaGlowC = Color(0xFF34C759)
    ),
    SAMSUNG_ONE_UI(
        id = "samsung_one_ui",
        displayName = "Samsung One UI",
        shortTag = "ONE UI",
        subtitle = "Airy squircle comfort & vibrant Galaxy blue",
        fontSummary = "Plus Jakarta Sans",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF0381FE),
        swatchSecondary = Color(0xFF20C997),
        swatchBg = Color(0xFFF2F4F8),
        logoLetterColor = Color(0xFF121826),
        logoAccentColor = Color(0xFF0381FE),
        nebulaGlowA = Color(0xFF0381FE),
        nebulaGlowB = Color(0xFF20C997),
        nebulaGlowC = Color(0xFF6366F1)
    ),
    VIVO_FUNTOUCH(
        id = "vivo_funtouch",
        displayName = "Vivo Funtouch OS",
        shortTag = "FUNTOUCH",
        subtitle = "Electric cobalt & lightweight glass surfaces",
        fontSummary = "Poppins",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF415FFF),
        swatchSecondary = Color(0xFF00C2FF),
        swatchBg = Color(0xFFF4F7FF),
        logoLetterColor = Color(0xFF151C36),
        logoAccentColor = Color(0xFF415FFF),
        nebulaGlowA = Color(0xFF415FFF),
        nebulaGlowB = Color(0xFF00C2FF),
        nebulaGlowC = Color(0xFF818CF8)
    ),
    OPPO_COLOROS(
        id = "oppo_coloros",
        displayName = "OPPO ColorOS",
        shortTag = "COLOROS",
        subtitle = "Aquamorphic jade greens & smooth fluidity",
        fontSummary = "Plus Jakarta Sans",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF00A870),
        swatchSecondary = Color(0xFF0EA5E9),
        swatchBg = Color(0xFFF1FBF7),
        logoLetterColor = Color(0xFF0F2922),
        logoAccentColor = Color(0xFF00A870),
        nebulaGlowA = Color(0xFF00A870),
        nebulaGlowB = Color(0xFF14B8A6),
        nebulaGlowC = Color(0xFF0EA5E9)
    ),
    XIAOMI_HYPEROS(
        id = "xiaomi_hyperos",
        displayName = "Xiaomi HyperOS",
        shortTag = "HYPEROS",
        subtitle = "Crisp Mi orange energy & clean layers",
        fontSummary = "Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFFF6900),
        swatchSecondary = Color(0xFF3B82F6),
        swatchBg = Color(0xFFF6F6F9),
        logoLetterColor = Color(0xFF1E222A),
        logoAccentColor = Color(0xFFFF6900),
        nebulaGlowA = Color(0xFFFF6900),
        nebulaGlowB = Color(0xFF3B82F6),
        nebulaGlowC = Color(0xFFFBBF24)
    ),
    HUAWEI_HARMONYOS(
        id = "huawei_harmonyos",
        displayName = "Huawei HarmonyOS",
        shortTag = "HARMONY",
        subtitle = "Balanced cobalt, sculpted cards & calm clarity",
        fontSummary = "Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF0A59F7),
        swatchSecondary = Color(0xFFFF5500),
        swatchBg = Color(0xFFF1F3F5),
        logoLetterColor = Color(0xFF182431),
        logoAccentColor = Color(0xFF0A59F7),
        nebulaGlowA = Color(0xFF0A59F7),
        nebulaGlowB = Color(0xFF38BDF8),
        nebulaGlowC = Color(0xFFFF5500)
    ),
    NOTHING_OS(
        id = "nothing_os",
        displayName = "Nothing OS",
        shortTag = "NOTHING",
        subtitle = "Matte obsidian, dot-matrix type & iconic red",
        fontSummary = "Space Grotesk · IBM Plex Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFD71921),
        swatchSecondary = Color(0xFFFFFFFF),
        swatchBg = Color(0xFF09090B),
        logoLetterColor = Color(0xFFFFFFFF),
        logoAccentColor = Color(0xFFD71921),
        nebulaGlowA = Color(0xFFD71921),
        nebulaGlowB = Color(0xFF52525B),
        nebulaGlowC = Color(0xFFFFFFFF)
    ),
    ONEPLUS_OXYGENOS(
        id = "oneplus_oxygenos",
        displayName = "OnePlus OxygenOS",
        shortTag = "OXYGEN",
        subtitle = "Fast slate dark with Never Settle crimson",
        fontSummary = "Space Grotesk",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFEB0028),
        swatchSecondary = Color(0xFF22D3EE),
        swatchBg = Color(0xFF0E1117),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFFEB0028),
        nebulaGlowA = Color(0xFFEB0028),
        nebulaGlowB = Color(0xFF22D3EE),
        nebulaGlowC = Color(0xFF64748B)
    ),
    GOOGLE_PIXEL(
        id = "google_pixel",
        displayName = "Google Pixel",
        shortTag = "PIXEL",
        subtitle = "Expressive Material You tonal softness",
        fontSummary = "Roboto Flex",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF1A73E8),
        swatchSecondary = Color(0xFF34A853),
        swatchBg = Color(0xFFF8F9FE),
        logoLetterColor = Color(0xFF1F2430),
        logoAccentColor = Color(0xFF1A73E8),
        nebulaGlowA = Color(0xFF1A73E8),
        nebulaGlowB = Color(0xFF34A853),
        nebulaGlowC = Color(0xFFFBBC04)
    ),
    SONY_XPERIA(
        id = "sony_xperia",
        displayName = "Sony Xperia",
        shortTag = "XPERIA",
        subtitle = "Cinema dark pro optics & tactile blue dial",
        fontSummary = "Space Grotesk · JetBrains Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF38BDF8),
        swatchSecondary = Color(0xFFF59E0B),
        swatchBg = Color(0xFF0B0E14),
        logoLetterColor = Color(0xFFF1F5F9),
        logoAccentColor = Color(0xFF38BDF8),
        nebulaGlowA = Color(0xFF38BDF8),
        nebulaGlowB = Color(0xFFF59E0B),
        nebulaGlowC = Color(0xFF64748B)
    );

    val isOsInspired: Boolean
        get() = this in setOf(
            APPLE_IOS,
            SAMSUNG_ONE_UI,
            VIVO_FUNTOUCH,
            OPPO_COLOROS,
            XIAOMI_HYPEROS,
            HUAWEI_HARMONYOS,
            NOTHING_OS,
            ONEPLUS_OXYGENOS,
            GOOGLE_PIXEL,
            SONY_XPERIA
        )

    companion object {
        fun fromId(id: String?): AppTheme {
            val normalized = id?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == normalized } ?: when (normalized) {
                "gemini_tonal", "aero_minimalist" -> MINIMAL_VIBRANT
                "red_eye_cockpit", "glass_obsidian_smoke" -> AMOLED_NEON
                "glass_rose_quartz", "glass_lavender_haze", "passport_postcard" -> PASTEL_DOVE
                "glass_crystal_mist", "glass_ocean_abyss", "glass_arctic_glacier" -> NEOMORPHIC_GLASS
                "departure_board", "glass_coral_reef" -> RETRO_NEON_80S
                "first_class_lounge", "glass_champagne_silk" -> EDITORIAL_IOS
                "glass_emerald_jade", "glass_alpine_moss" -> NATURE_SEASONAL
                "glass_midnight_indigo", "glass_aurora_borealis", "glass_skyline_cyan" -> INTERACTIVE_3D
                "material_you_native" -> OEM_STOCK_HUB
                else -> MINIMALIST_MONO
            }
        }
    }
}

typealias AppThemeOption = AppTheme

class TravelThemePreferences(private val context: Context) {

    private object Keys {
        val SELECTED_THEME = stringPreferencesKey("selected_travel_theme")
        val APPEARANCE_MODE = stringPreferencesKey("travel_appearance_mode")
    }

    val themeFlow: Flow<AppTheme> = context.travelThemeDataStore.data.map { prefs ->
        AppTheme.fromId(prefs[Keys.SELECTED_THEME])
    }

    val appearanceModeFlow: Flow<AppearanceMode> = context.travelThemeDataStore.data.map { prefs ->
        AppearanceMode.fromId(prefs[Keys.APPEARANCE_MODE])
    }

    suspend fun setTheme(theme: AppTheme) {
        context.travelThemeDataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME] = theme.id
        }
    }

    suspend fun setAppearanceMode(mode: AppearanceMode) {
        context.travelThemeDataStore.edit { prefs ->
            prefs[Keys.APPEARANCE_MODE] = mode.id
        }
    }
}
