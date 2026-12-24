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
 * 21 switchable themes: 7 signature travel & aviation themes + 14 readable Liquid Glass themes.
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
    GEMINI_TONAL(
        id = "gemini_tonal",
        displayName = "Gemini Tonal",
        shortTag = "M3 DEFAULT",
        subtitle = "Clean tonal layering · Google Blue",
        fontSummary = "Roboto Flex",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF0B57D0),
        swatchSecondary = Color(0xFF1A73E8),
        swatchBg = Color(0xFFF0F4F8),
        logoLetterColor = Color(0xFF1F1F1F),
        logoAccentColor = Color(0xFF0B57D0),
        nebulaGlowA = Color(0xFF0B57D0),
        nebulaGlowB = Color(0xFF8AB4F8),
        nebulaGlowC = Color(0xFF10B981)
    ),
    RED_EYE_COCKPIT(
        id = "red_eye_cockpit",
        displayName = "Red-Eye Cockpit",
        shortTag = "OLED HUD",
        subtitle = "OLED aviation obsidian & radar cyan",
        fontSummary = "Space Grotesk · JetBrains Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF38BDF8),
        swatchSecondary = Color(0xFFF59E0B),
        swatchBg = Color(0xFF0B0F19),
        logoLetterColor = Color(0xFFF1F5F9),
        logoAccentColor = Color(0xFF38BDF8),
        nebulaGlowA = Color(0xFF0284C7),
        nebulaGlowB = Color(0xFFF59E0B),
        nebulaGlowC = Color(0xFF10B981)
    ),
    DEPARTURE_BOARD(
        id = "departure_board",
        displayName = "Departure Board",
        shortTag = "SOLARI",
        subtitle = "Retro-modern airport split-flap board",
        fontSummary = "IBM Plex Mono · Inter",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFFFD166),
        swatchSecondary = Color(0xFFEF476F),
        swatchBg = Color(0xFF1A1A1A),
        logoLetterColor = Color(0xFFF4F4F0),
        logoAccentColor = Color(0xFFFFD166),
        nebulaGlowA = Color(0xFFFFD166),
        nebulaGlowB = Color(0xFFEF476F),
        nebulaGlowC = Color(0xFF06D6A0)
    ),
    AERO_MINIMALIST(
        id = "aero_minimalist",
        displayName = "Aero Minimalist",
        shortTag = "SWISS GRID",
        subtitle = "Crisp Swiss airport signage & hairlines",
        fontSummary = "Plus Jakarta Sans",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF2563EB),
        swatchSecondary = Color(0xFF0D9488),
        swatchBg = Color(0xFFF8FAFC),
        logoLetterColor = Color(0xFF0F172A),
        logoAccentColor = Color(0xFF2563EB),
        nebulaGlowA = Color(0xFF2563EB),
        nebulaGlowB = Color(0xFF0D9488),
        nebulaGlowC = Color(0xFF64748B)
    ),
    FIRST_CLASS_LOUNGE(
        id = "first_class_lounge",
        displayName = "First-Class Lounge",
        shortTag = "EDITORIAL",
        subtitle = "Warm alabaster, deep emerald & gold",
        fontSummary = "Playfair Display · Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF134E4A),
        swatchSecondary = Color(0xFFC8A253),
        swatchBg = Color(0xFFF9F6F0),
        logoLetterColor = Color(0xFF1E293B),
        logoAccentColor = Color(0xFFC8A253),
        nebulaGlowA = Color(0xFF134E4A),
        nebulaGlowB = Color(0xFFC8A253),
        nebulaGlowC = Color(0xFF2DD4BF)
    ),
    PASSPORT_POSTCARD(
        id = "passport_postcard",
        displayName = "Passport & Postcard",
        shortTag = "NOMAD",
        subtitle = "Soft sand, terracotta & ocean teal",
        fontSummary = "Poppins",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFE07A5F),
        swatchSecondary = Color(0xFF2A9D8F),
        swatchBg = Color(0xFFFAF7F2),
        logoLetterColor = Color(0xFF2B2D42),
        logoAccentColor = Color(0xFFE07A5F),
        nebulaGlowA = Color(0xFFE07A5F),
        nebulaGlowB = Color(0xFF2A9D8F),
        nebulaGlowC = Color(0xFF3D405B)
    ),
    MATERIAL_YOU_NATIVE(
        id = "material_you_native",
        displayName = "Material You Native",
        shortTag = "ADAPTIVE OS",
        subtitle = "Wallpaper dynamic color & Sky Blue fallback",
        fontSummary = "Roboto Flex",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF1A73E8),
        swatchSecondary = Color(0xFF0D9488),
        swatchBg = Color(0xFFF4F8FD),
        logoLetterColor = Color(0xFF1A1C1E),
        logoAccentColor = Color(0xFF1A73E8),
        nebulaGlowA = Color(0xFF1A73E8),
        nebulaGlowB = Color(0xFF38BDF8),
        nebulaGlowC = Color(0xFF10B981)
    ),

    // ---- 14 Frosted Liquid Glass Themes ----
    GLASS_CRYSTAL_MIST(
        id = "glass_crystal_mist",
        displayName = "Crystal Frost Glass",
        shortTag = "GLASS · LIGHT",
        subtitle = "Bright frosted prism with cobalt ink contrast",
        fontSummary = "Plus Jakarta Sans",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF0952B8),
        swatchSecondary = Color(0xFF0EA5E9),
        swatchBg = Color(0xFFEDF4FF),
        logoLetterColor = Color(0xFF0F172A),
        logoAccentColor = Color(0xFF0952B8),
        nebulaGlowA = Color(0xFF3B82F6),
        nebulaGlowB = Color(0xFF38BDF8),
        nebulaGlowC = Color(0xFF6366F1)
    ),
    GLASS_OCEAN_ABYSS(
        id = "glass_ocean_abyss",
        displayName = "Deep Ocean Glass",
        shortTag = "GLASS · DARK",
        subtitle = "Translucent marine slate with crisp aqua type",
        fontSummary = "Space Grotesk · JetBrains Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF38BDF8),
        swatchSecondary = Color(0xFF2DD4BF),
        swatchBg = Color(0xFF071726),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF38BDF8),
        nebulaGlowA = Color(0xFF0284C7),
        nebulaGlowB = Color(0xFF14B8A6),
        nebulaGlowC = Color(0xFF38BDF8)
    ),
    GLASS_AURORA_BOREALIS(
        id = "glass_aurora_borealis",
        displayName = "Aurora Prism Glass",
        shortTag = "GLASS · DARK",
        subtitle = "Northern lights frosted glass with mint clarity",
        fontSummary = "Plus Jakarta Sans · JetBrains Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF34D399),
        swatchSecondary = Color(0xFF60A5FA),
        swatchBg = Color(0xFF071A1B),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF34D399),
        nebulaGlowA = Color(0xFF10B981),
        nebulaGlowB = Color(0xFF3B82F6),
        nebulaGlowC = Color(0xFFA78BFA)
    ),
    GLASS_ROSE_QUARTZ(
        id = "glass_rose_quartz",
        displayName = "Rose Quartz Glass",
        shortTag = "GLASS · LIGHT",
        subtitle = "Blush frosted glass with deep berry legibility",
        fontSummary = "Poppins · Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFFBE185D),
        swatchSecondary = Color(0xFF7C3AED),
        swatchBg = Color(0xFFFDF2F6),
        logoLetterColor = Color(0xFF1F1629),
        logoAccentColor = Color(0xFFBE185D),
        nebulaGlowA = Color(0xFFF43F5E),
        nebulaGlowB = Color(0xFFA855F7),
        nebulaGlowC = Color(0xFFEC4899)
    ),
    GLASS_MIDNIGHT_INDIGO(
        id = "glass_midnight_indigo",
        displayName = "Midnight Indigo Glass",
        shortTag = "GLASS · DARK",
        subtitle = "Velvet twilight glass with luminous periwinkle",
        fontSummary = "Space Grotesk · JetBrains Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF818CF8),
        swatchSecondary = Color(0xFF38BDF8),
        swatchBg = Color(0xFF0D0F24),
        logoLetterColor = Color(0xFFF1F5F9),
        logoAccentColor = Color(0xFF818CF8),
        nebulaGlowA = Color(0xFF4F46E5),
        nebulaGlowB = Color(0xFF0EA5E9),
        nebulaGlowC = Color(0xFFC084FC)
    ),
    GLASS_EMERALD_JADE(
        id = "glass_emerald_jade",
        displayName = "Emerald Jade Glass",
        shortTag = "GLASS · DARK",
        subtitle = "Smoked jade glass with sharp white numerals",
        fontSummary = "Plus Jakarta Sans · IBM Plex Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF10B981),
        swatchSecondary = Color(0xFFFBBF24),
        swatchBg = Color(0xFF081B17),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF10B981),
        nebulaGlowA = Color(0xFF059669),
        nebulaGlowB = Color(0xFFF59E0B),
        nebulaGlowC = Color(0xFF2DD4BF)
    ),
    GLASS_AMBER_SUNSET(
        id = "glass_amber_sunset",
        displayName = "Amber Sunset Glass",
        shortTag = "GLASS · DARK",
        subtitle = "Dusk plum glass with warm amber highlights",
        fontSummary = "Poppins · Inter",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFFFB923C),
        swatchSecondary = Color(0xFFF472B6),
        swatchBg = Color(0xFF1A0F14),
        logoLetterColor = Color(0xFFFFF7ED),
        logoAccentColor = Color(0xFFFB923C),
        nebulaGlowA = Color(0xFFEA580C),
        nebulaGlowB = Color(0xFFDB2777),
        nebulaGlowC = Color(0xFFFBBF24)
    ),
    GLASS_ARCTIC_GLACIER(
        id = "glass_arctic_glacier",
        displayName = "Arctic Glacier Glass",
        shortTag = "GLASS · LIGHT",
        subtitle = "High-clarity glacier pane & deep navy text",
        fontSummary = "Roboto Flex",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF0284C7),
        swatchSecondary = Color(0xFF0D9488),
        swatchBg = Color(0xFFEAF7FA),
        logoLetterColor = Color(0xFF0C1E2C),
        logoAccentColor = Color(0xFF0284C7),
        nebulaGlowA = Color(0xFF0EA5E9),
        nebulaGlowB = Color(0xFF14B8A6),
        nebulaGlowC = Color(0xFF38BDF8)
    ),
    GLASS_LAVENDER_HAZE(
        id = "glass_lavender_haze",
        displayName = "Lavender Haze Glass",
        shortTag = "GLASS · LIGHT",
        subtitle = "Soft frosted lilac with deep plum contrast",
        fontSummary = "Poppins · Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF6D28D9),
        swatchSecondary = Color(0xFF0284C7),
        swatchBg = Color(0xFFF3EEFC),
        logoLetterColor = Color(0xFF1E1633),
        logoAccentColor = Color(0xFF6D28D9),
        nebulaGlowA = Color(0xFF8B5CF6),
        nebulaGlowB = Color(0xFF38BDF8),
        nebulaGlowC = Color(0xFFD946EF)
    ),
    GLASS_OBSIDIAN_SMOKE(
        id = "glass_obsidian_smoke",
        displayName = "Obsidian Smoke Glass",
        shortTag = "GLASS · DARK",
        subtitle = "Graphite smoked glass with pure white type",
        fontSummary = "Space Grotesk · JetBrains Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF60A5FA),
        swatchSecondary = Color(0xFFA3E635),
        swatchBg = Color(0xFF0C0E14),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF60A5FA),
        nebulaGlowA = Color(0xFF3B82F6),
        nebulaGlowB = Color(0xFF64748B),
        nebulaGlowC = Color(0xFF38BDF8)
    ),
    GLASS_SKYLINE_CYAN(
        id = "glass_skyline_cyan",
        displayName = "Skyline Cyan Glass",
        shortTag = "GLASS · DARK",
        subtitle = "Electric cyan edge glow over frosted night pane",
        fontSummary = "Plus Jakarta Sans · JetBrains Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF22D3EE),
        swatchSecondary = Color(0xFFA78BFA),
        swatchBg = Color(0xFF061822),
        logoLetterColor = Color(0xFFF0FDFA),
        logoAccentColor = Color(0xFF22D3EE),
        nebulaGlowA = Color(0xFF06B6D4),
        nebulaGlowB = Color(0xFF8B5CF6),
        nebulaGlowC = Color(0xFF2DD4BF)
    ),
    GLASS_CHAMPAGNE_SILK(
        id = "glass_champagne_silk",
        displayName = "Champagne Silk Glass",
        shortTag = "GLASS · LIGHT",
        subtitle = "Warm silk frosted card & editorial serif",
        fontSummary = "Playfair Display · Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF9A6B16),
        swatchSecondary = Color(0xFF0F766E),
        swatchBg = Color(0xFFFAF5EB),
        logoLetterColor = Color(0xFF1E293B),
        logoAccentColor = Color(0xFF9A6B16),
        nebulaGlowA = Color(0xFFD4A853),
        nebulaGlowB = Color(0xFF0F766E),
        nebulaGlowC = Color(0xFFF59E0B)
    ),
    GLASS_CORAL_REEF(
        id = "glass_coral_reef",
        displayName = "Coral Horizon Glass",
        shortTag = "GLASS · DARK",
        subtitle = "Frosted plum-slate with radiant coral accents",
        fontSummary = "Poppins · Inter",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFFFB7185),
        swatchSecondary = Color(0xFF2DD4BF),
        swatchBg = Color(0xFF16111D),
        logoLetterColor = Color(0xFFFFF1F2),
        logoAccentColor = Color(0xFFFB7185),
        nebulaGlowA = Color(0xFFF43F5E),
        nebulaGlowB = Color(0xFF14B8A6),
        nebulaGlowC = Color(0xFFA855F7)
    ),
    GLASS_ALPINE_MOSS(
        id = "glass_alpine_moss",
        displayName = "Alpine Moss Glass",
        shortTag = "GLASS · DARK",
        subtitle = "Deep pine frosted glass with crisp lime-mint",
        fontSummary = "Inter · IBM Plex Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF4ADE80),
        swatchSecondary = Color(0xFF38BDF8),
        swatchBg = Color(0xFF0B1813),
        logoLetterColor = Color(0xFFF0FDF4),
        logoAccentColor = Color(0xFF4ADE80),
        nebulaGlowA = Color(0xFF22C55E),
        nebulaGlowB = Color(0xFF0EA5E9),
        nebulaGlowC = Color(0xFF10B981)
    );

    companion object {
        fun fromId(id: String?): AppTheme {
            val normalized = id?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == normalized } ?: when (normalized) {
                "sapphire", "prism_glass" -> GLASS_OCEAN_ABYSS
                "daylight" -> GLASS_CRYSTAL_MIST
                else -> GEMINI_TONAL
            }
        }
    }
}

typealias AppThemeOption = AppTheme

/**
 * Dedicated DataStore Preferences persistence helper for the 21-theme design system.
 */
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
