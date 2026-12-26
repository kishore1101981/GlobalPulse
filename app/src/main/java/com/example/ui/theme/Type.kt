package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Bundled local Google Fonts in app/src/main/res/font/
val RobotoFlexFamily = FontFamily(Font(R.font.roboto_flex, FontWeight.Normal))
val SpaceGroteskFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
val JetBrainsMonoFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
val IbmPlexMonoFamily = FontFamily(Font(R.font.ibm_plex_mono, FontWeight.Normal))
val InterFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))
val PlusJakartaSansFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val PlayfairDisplayFamily = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
val PoppinsFamily = FontFamily(Font(R.font.poppins, FontWeight.Normal))

/**
 * Applies tabular numerals (`tnum`) to any TextStyle so live clocks, countdowns,
 * flight gates, and currency figures remain fixed-width without horizontal jitter.
 */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

/**
 * Helper to create a tabular numeric style tuned for the active theme.
 */
fun AppTheme.tabularNumericStyle(
    fontSizeSp: Float = 20f,
    fontWeight: FontWeight = FontWeight.SemiBold,
    letterSpacingSp: Float = 0f
): TextStyle {
    val family = when (this) {
        AppTheme.AMOLED_NEON,
        AppTheme.INTERACTIVE_3D,
        AppTheme.SONY_XPERIA -> JetBrainsMonoFamily

        AppTheme.RETRO_NEON_80S,
        AppTheme.MINIMALIST_MONO,
        AppTheme.NOTHING_OS -> IbmPlexMonoFamily

        AppTheme.MINIMAL_VIBRANT,
        AppTheme.NATURE_SEASONAL,
        AppTheme.SAMSUNG_ONE_UI,
        AppTheme.OPPO_COLOROS -> PlusJakartaSansFamily

        AppTheme.NEOMORPHIC_GLASS,
        AppTheme.EDITORIAL_IOS,
        AppTheme.APPLE_IOS,
        AppTheme.XIAOMI_HYPEROS,
        AppTheme.HUAWEI_HARMONYOS -> InterFamily

        AppTheme.PASTEL_DOVE,
        AppTheme.VIVO_FUNTOUCH -> PoppinsFamily

        AppTheme.ONEPLUS_OXYGENOS -> SpaceGroteskFamily

        AppTheme.OEM_STOCK_HUB,
        AppTheme.GOOGLE_PIXEL -> RobotoFlexFamily
    }
    return TextStyle(
        fontFamily = family,
        fontWeight = fontWeight,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * 1.2f).sp,
        letterSpacing = letterSpacingSp.sp,
        fontFeatureSettings = "tnum"
    )
}

private fun buildThemeTypography(
    displayFamily: FontFamily,
    bodyFamily: FontFamily,
    monoFamily: FontFamily,
    displayWeight: FontWeight = FontWeight.SemiBold,
    headlineWeight: FontWeight = FontWeight.SemiBold,
    bodyWeight: FontWeight = FontWeight.Normal,
    expressiveDisplaySize: Float = 42f
): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = displayFamily,
        fontWeight = displayWeight,
        fontSize = expressiveDisplaySize.sp,
        lineHeight = (expressiveDisplaySize + 6f).sp,
        letterSpacing = (-0.9).sp
    ),
    displayMedium = TextStyle(
        fontFamily = displayFamily,
        fontWeight = displayWeight,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = displayFamily,
        fontWeight = headlineWeight,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontFamily = displayFamily,
        fontWeight = headlineWeight,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = bodyWeight,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = bodyWeight,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = bodyWeight,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

fun typographyForTheme(theme: AppTheme): Typography = when (theme) {
    AppTheme.MINIMAL_VIBRANT,
    AppTheme.NATURE_SEASONAL -> buildThemeTypography(
        displayFamily = PlusJakartaSansFamily,
        bodyFamily = PlusJakartaSansFamily,
        monoFamily = PlusJakartaSansFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.AMOLED_NEON,
    AppTheme.INTERACTIVE_3D -> buildThemeTypography(
        displayFamily = SpaceGroteskFamily,
        bodyFamily = SpaceGroteskFamily,
        monoFamily = JetBrainsMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.RETRO_NEON_80S -> buildThemeTypography(
        displayFamily = SpaceGroteskFamily,
        bodyFamily = InterFamily,
        monoFamily = IbmPlexMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.Bold,
        expressiveDisplaySize = 40f
    )
    AppTheme.MINIMALIST_MONO -> buildThemeTypography(
        displayFamily = SpaceGroteskFamily,
        bodyFamily = InterFamily,
        monoFamily = IbmPlexMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold,
        expressiveDisplaySize = 38f
    )
    AppTheme.PASTEL_DOVE -> buildThemeTypography(
        displayFamily = PoppinsFamily,
        bodyFamily = InterFamily,
        monoFamily = PoppinsFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.NEOMORPHIC_GLASS,
    AppTheme.EDITORIAL_IOS -> buildThemeTypography(
        displayFamily = InterFamily,
        bodyFamily = InterFamily,
        monoFamily = InterFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.OEM_STOCK_HUB,
    AppTheme.GOOGLE_PIXEL -> buildThemeTypography(
        displayFamily = RobotoFlexFamily,
        bodyFamily = RobotoFlexFamily,
        monoFamily = RobotoFlexFamily,
        displayWeight = FontWeight.Medium,
        headlineWeight = FontWeight.Medium,
        expressiveDisplaySize = 42f
    )
    AppTheme.SAMSUNG_ONE_UI,
    AppTheme.OPPO_COLOROS -> buildThemeTypography(
        displayFamily = PlusJakartaSansFamily,
        bodyFamily = PlusJakartaSansFamily,
        monoFamily = PlusJakartaSansFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.VIVO_FUNTOUCH -> buildThemeTypography(
        displayFamily = PoppinsFamily,
        bodyFamily = InterFamily,
        monoFamily = PoppinsFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.APPLE_IOS,
    AppTheme.XIAOMI_HYPEROS,
    AppTheme.HUAWEI_HARMONYOS -> buildThemeTypography(
        displayFamily = InterFamily,
        bodyFamily = InterFamily,
        monoFamily = InterFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.NOTHING_OS -> buildThemeTypography(
        displayFamily = SpaceGroteskFamily,
        bodyFamily = InterFamily,
        monoFamily = IbmPlexMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold,
        expressiveDisplaySize = 38f
    )
    AppTheme.ONEPLUS_OXYGENOS,
    AppTheme.SONY_XPERIA -> buildThemeTypography(
        displayFamily = SpaceGroteskFamily,
        bodyFamily = SpaceGroteskFamily,
        monoFamily = JetBrainsMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
}

val QuickPocketTypography = typographyForTheme(AppTheme.MINIMALIST_MONO)
