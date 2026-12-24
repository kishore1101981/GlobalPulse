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
 * All 7 curated travel & aviation design-system themes.
 */
enum class AppTheme(
    val id: String,
    val displayName: String,
    val shortTag: String,
    val subtitle: String,
    val fontSummary: String,
    val isLight: Boolean,
    val isDarkPreferred: Boolean,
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
        swatchPrimary = Color(0xFF1A73E8),
        swatchSecondary = Color(0xFF0D9488),
        swatchBg = Color(0xFFF4F8FD),
        logoLetterColor = Color(0xFF1A1C1E),
        logoAccentColor = Color(0xFF1A73E8),
        nebulaGlowA = Color(0xFF1A73E8),
        nebulaGlowB = Color(0xFF38BDF8),
        nebulaGlowC = Color(0xFF10B981)
    );

    companion object {
        fun fromId(id: String?): AppTheme {
            val normalized = id?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == normalized } ?: when (normalized) {
                "sapphire", "prism_glass" -> RED_EYE_COCKPIT
                "daylight" -> AERO_MINIMALIST
                else -> GEMINI_TONAL
            }
        }
    }
}

typealias AppThemeOption = AppTheme

/**
 * Dedicated DataStore Preferences persistence helper for the 7-theme design system.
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
