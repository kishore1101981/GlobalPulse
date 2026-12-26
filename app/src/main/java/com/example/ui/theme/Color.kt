package com.example.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Shared semantic helper tokens referenced by ThemeTokens / components
val GeminiLightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF10B981),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = Color(0xFFF59E0B),
    onTertiary = Color.White,
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEEF2F7),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFE6ECF4),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFDDE4EE)
)

private val MinimalVibrantDark = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0A245C),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF023020),
    secondaryContainer = Color(0xFF065F46),
    onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF3A2500),
    background = Color(0xFF0E1320),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF161D2E),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E273D),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerHigh = Color(0xFF222D45),
    outline = Color(0xFF475569),
    outlineVariant = Color(0xFF29354F)
)

private val AmoledNeonDark = darkColorScheme(
    primary = Color(0xFF00F5D4),
    onPrimary = Color(0xFF00211B),
    primaryContainer = Color(0xFF003D34),
    onPrimaryContainer = Color(0xFF99FCEB),
    secondary = Color(0xFFFF2E93),
    onSecondary = Color(0xFF3A001D),
    secondaryContainer = Color(0xFF5C002E),
    onSecondaryContainer = Color(0xFFFFC2DF),
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF00253A),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0A0A0D),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF13131A),
    onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceContainerHigh = Color(0xFF181822),
    outline = Color(0xFF00F5D4).copy(alpha = 0.55f),
    outlineVariant = Color(0xFF232332)
)

private val AmoledNeonLight = lightColorScheme(
    primary = Color(0xFF008F7A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF00382F),
    secondary = Color(0xFFD6006B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF5B002B),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    background = Color(0xFFF5F8FA),
    onBackground = Color(0xFF09090B),
    surface = Color.White,
    onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFEAF0F5),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFE2EBF2),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFFCBD5E1)
)

private val PastelDoveLight = lightColorScheme(
    primary = Color(0xFF8B5CF6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF4C1D95),
    secondary = Color(0xFFEC4899),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color.White,
    background = Color(0xFFFAF6FB),
    onBackground = Color(0xFF2E2940),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2E2940),
    surfaceVariant = Color(0xFFF3ECF8),
    onSurfaceVariant = Color(0xFF6B6280),
    surfaceContainerHigh = Color(0xFFECE4F5),
    outline = Color(0xFFB3A6C8),
    outlineVariant = Color(0xFFE4DCEE)
)

private val PastelDoveDark = darkColorScheme(
    primary = Color(0xFFC4B5FD),
    onPrimary = Color(0xFF2E1065),
    primaryContainer = Color(0xFF4C1D95),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = Color(0xFFF9A8D4),
    onSecondary = Color(0xFF500724),
    secondaryContainer = Color(0xFF831843),
    onSecondaryContainer = Color(0xFFFCE7F3),
    tertiary = Color(0xFFBAE6FD),
    onTertiary = Color(0xFF0C4A6E),
    background = Color(0xFF1A1624),
    onBackground = Color(0xFFF5F1FA),
    surface = Color(0xFF241F32),
    onSurface = Color(0xFFF5F1FA),
    surfaceVariant = Color(0xFF2E2840),
    onSurfaceVariant = Color(0xFFB7AECB),
    surfaceContainerHigh = Color(0xFF352E4A),
    outline = Color(0xFF6D6188),
    outlineVariant = Color(0xFF3D3554)
)

private val NeomorphicGlassDark = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0B2545),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFF93C5FD),
    onTertiary = Color(0xFF0F2942),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF17223B),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E2D4D),
    onSurfaceVariant = Color(0xFFA8B5CE),
    surfaceContainerHigh = Color(0xFF243559),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFF334569)
)

private val NeomorphicGlassLight = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF115E59),
    tertiary = Color(0xFF3B82F6),
    onTertiary = Color.White,
    background = Color(0xFFE8EEF5),
    onBackground = Color(0xFF1E293B),
    surface = Color(0xFFF4F7FB),
    onSurface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFFE1E8F2),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFD8E2EE),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFCBD5E1)
)

private val RetroNeonDark = darkColorScheme(
    primary = Color(0xFFFF00A8),
    onPrimary = Color(0xFF2E001F),
    primaryContainer = Color(0xFF59003B),
    onPrimaryContainer = Color(0xFFFFCCE9),
    secondary = Color(0xFF00E5FF),
    onSecondary = Color(0xFF002730),
    secondaryContainer = Color(0xFF004C5C),
    onSecondaryContainer = Color(0xFFCCF9FF),
    tertiary = Color(0xFFFFB703),
    onTertiary = Color(0xFF332200),
    background = Color(0xFF140724),
    onBackground = Color(0xFFFFF5FC),
    surface = Color(0xFF1F0C36),
    onSurface = Color(0xFFFFF5FC),
    surfaceVariant = Color(0xFF2A1247),
    onSurfaceVariant = Color(0xFFD0B2E8),
    surfaceContainerHigh = Color(0xFF351759),
    outline = Color(0xFFFF00A8).copy(alpha = 0.6f),
    outlineVariant = Color(0xFF4A2073)
)

private val RetroNeonLight = lightColorScheme(
    primary = Color(0xFFC80082),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE7F6),
    onPrimaryContainer = Color(0xFF6B0047),
    secondary = Color(0xFF0088A3),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F7FA),
    onSecondaryContainer = Color(0xFF003B47),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    background = Color(0xFFFDF2FA),
    onBackground = Color(0xFF230A3B),
    surface = Color.White,
    onSurface = Color(0xFF230A3B),
    surfaceVariant = Color(0xFFF5E6F7),
    onSurfaceVariant = Color(0xFF5C3D7A),
    surfaceContainerHigh = Color(0xFFEDD9F2),
    outline = Color(0xFF9F77B8),
    outlineVariant = Color(0xFFE1C8ED)
)

private val MinimalistMonoLight = lightColorScheme(
    primary = Color(0xFF0A0A0A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E4E7),
    onPrimaryContainer = Color(0xFF0A0A0A),
    secondary = Color(0xFF3F3F46),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4F4F5),
    onSecondaryContainer = Color(0xFF18181B),
    tertiary = Color(0xFF71717A),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF3F3F5),
    onBackground = Color(0xFF0A0A0A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0A0A0A),
    surfaceVariant = Color(0xFFEAEAEF),
    onSurfaceVariant = Color(0xFF52525B),
    surfaceContainerHigh = Color(0xFFE0E0E6),
    outline = Color(0xFF71717A),
    outlineVariant = Color(0xFFD4D4D8)
)

private val MinimalistMonoDark = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF242426),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF09090B),
    secondaryContainer = Color(0xFF1C1C1E),
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = Color(0xFFA1A1AA),
    onTertiary = Color(0xFF111113),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF111113),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF1A1A1D),
    onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceContainerHigh = Color(0xFF242428),
    outline = Color(0xFF52525B),
    outlineVariant = Color(0xFF27272A)
)

private val EditorialIosLight = lightColorScheme(
    primary = Color(0xFF007AFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEEFF),
    onPrimaryContainer = Color(0xFF003875),
    secondary = Color(0xFF5856D6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8E8FF),
    onSecondaryContainer = Color(0xFF24227A),
    tertiary = Color(0xFF34C759),
    onTertiary = Color.White,
    background = Color(0xFFF2F2F7),
    onBackground = Color(0xFF1C1C1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1C1E),
    surfaceVariant = Color(0xFFE5E5EA),
    onSurfaceVariant = Color(0xFF636366),
    surfaceContainerHigh = Color(0xFFECECF1),
    outline = Color(0xFF8E8E93),
    outlineVariant = Color(0xFFD1D1D6)
)

private val EditorialIosDark = darkColorScheme(
    primary = Color(0xFF0A84FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF003670),
    onPrimaryContainer = Color(0xFFDCEEFF),
    secondary = Color(0xFF5E5CE6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF24236B),
    onSecondaryContainer = Color(0xFFE8E8FF),
    tertiary = Color(0xFF30D158),
    onTertiary = Color(0xFF002E0E),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF2F2F7),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFF2F2F7),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFF98989D),
    surfaceContainerHigh = Color(0xFF2C2C2E),
    outline = Color(0xFF636366),
    outlineVariant = Color(0xFF38383A)
)

private val NatureSeasonalLight = lightColorScheme(
    primary = Color(0xFF15803D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCFCE7),
    onPrimaryContainer = Color(0xFF14532D),
    secondary = Color(0xFF65A30D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFECFCCB),
    onSecondaryContainer = Color(0xFF365314),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    background = Color(0xFFF3F8F2),
    onBackground = Color(0xFF14281D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF14281D),
    surfaceVariant = Color(0xFFE6F0E4),
    onSurfaceVariant = Color(0xFF425B4A),
    surfaceContainerHigh = Color(0xFFDCE9DA),
    outline = Color(0xFF77947F),
    outlineVariant = Color(0xFFC8DCC6)
)

private val NatureSeasonalDark = darkColorScheme(
    primary = Color(0xFF4ADE80),
    onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF14532D),
    onPrimaryContainer = Color(0xFFDCFCE7),
    secondary = Color(0xFFA3E635),
    onSecondary = Color(0xFF1A2E05),
    secondaryContainer = Color(0xFF365314),
    onSecondaryContainer = Color(0xFFECFCCB),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF3A2500),
    background = Color(0xFF0C1710),
    onBackground = Color(0xFFECFDF5),
    surface = Color(0xFF14241B),
    onSurface = Color(0xFFECFDF5),
    surfaceVariant = Color(0xFF1D3326),
    onSurfaceVariant = Color(0xFF9FBDA8),
    surfaceContainerHigh = Color(0xFF233D2E),
    outline = Color(0xFF4E735A),
    outlineVariant = Color(0xFF284232)
)

private val Interactive3dDark = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF075985),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = Color(0xFFF472B6),
    onTertiary = Color(0xFF500724),
    background = Color(0xFF0B1026),
    onBackground = Color(0xFFEEF2FF),
    surface = Color(0xFF131B3D),
    onSurface = Color(0xFFEEF2FF),
    surfaceVariant = Color(0xFF1B2652),
    onSurfaceVariant = Color(0xFFA5B4FC),
    surfaceContainerHigh = Color(0xFF233066),
    outline = Color(0xFF6366F1),
    outlineVariant = Color(0xFF2E3D7A)
)

private val Interactive3dLight = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFFDB2777),
    onTertiary = Color.White,
    background = Color(0xFFEEF2FF),
    onBackground = Color(0xFF1E1B4B),
    surface = Color.White,
    onSurface = Color(0xFF1E1B4B),
    surfaceVariant = Color(0xFFE0E7FF),
    onSurfaceVariant = Color(0xFF4338CA),
    surfaceContainerHigh = Color(0xFFD5DCFA),
    outline = Color(0xFF818CF8),
    outlineVariant = Color(0xFFC7D2FE)
)

private val OemStockFallbackLight = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF041E49),
    secondary = Color(0xFF006A6A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE8E7),
    onSecondaryContainer = Color(0xFF002020),
    tertiary = Color(0xFF6750A4),
    onTertiary = Color.White,
    background = Color(0xFFF6F8FC),
    onBackground = Color(0xFF1F1F1F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F1F1F),
    surfaceVariant = Color(0xFFE9EEF6),
    onSurfaceVariant = Color(0xFF444746),
    surfaceContainerHigh = Color(0xFFE2E7F0),
    outline = Color(0xFF747775),
    outlineVariant = Color(0xFFC4C7C5)
)

private val OemStockFallbackDark = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFF80D4D3),
    onSecondary = Color(0xFF003737),
    secondaryContainer = Color(0xFF004F4F),
    onSecondaryContainer = Color(0xFFCCE8E7),
    tertiary = Color(0xFFD0BCFF),
    onTertiary = Color(0xFF381E72),
    background = Color(0xFF131314),
    onBackground = Color(0xFFE3E3E3),
    surface = Color(0xFF1E1F20),
    onSurface = Color(0xFFE3E3E3),
    surfaceVariant = Color(0xFF282A2C),
    onSurfaceVariant = Color(0xFFC4C7C5),
    surfaceContainerHigh = Color(0xFF2D2F31),
    outline = Color(0xFF8E918F),
    outlineVariant = Color(0xFF444746)
)

private val AppleIosLight = lightColorScheme(
    primary = Color(0xFF007AFF), onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E9FF), onPrimaryContainer = Color(0xFF002B5C),
    secondary = Color(0xFF5AC8FA), onSecondary = Color(0xFF00283A),
    secondaryContainer = Color(0xFFE0F4FE), onSecondaryContainer = Color(0xFF003B54),
    tertiary = Color(0xFF34C759), onTertiary = Color.White,
    background = Color(0xFFF2F2F7), onBackground = Color(0xFF1C1C1E),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1C1C1E),
    surfaceVariant = Color(0xFFE5E5EA), onSurfaceVariant = Color(0xFF636366),
    surfaceContainerHigh = Color(0xFFEDEDF2), outline = Color(0xFFC7C7CC), outlineVariant = Color(0xFFD8D8DD)
)
private val AppleIosDark = darkColorScheme(
    primary = Color(0xFF0A84FF), onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2E5C), onPrimaryContainer = Color(0xFFCBE4FF),
    secondary = Color(0xFF64D2FF), onSecondary = Color(0xFF002433),
    secondaryContainer = Color(0xFF0F3547), onSecondaryContainer = Color(0xFFC2EDFF),
    tertiary = Color(0xFF30D158), onTertiary = Color(0xFF00210A),
    background = Color(0xFF000000), onBackground = Color(0xFFF2F2F7),
    surface = Color(0xFF1C1C1E), onSurface = Color(0xFFF2F2F7),
    surfaceVariant = Color(0xFF2C2C2E), onSurfaceVariant = Color(0xFFAEAEB2),
    surfaceContainerHigh = Color(0xFF242426), outline = Color(0xFF48484A), outlineVariant = Color(0xFF38383A)
)

private val OneUiLight = lightColorScheme(
    primary = Color(0xFF0381FE), onPrimary = Color.White,
    primaryContainer = Color(0xFFD7EBFF), onPrimaryContainer = Color(0xFF002A5C),
    secondary = Color(0xFF20C997), onSecondary = Color(0xFF00261C),
    secondaryContainer = Color(0xFFD2F5EA), onSecondaryContainer = Color(0xFF003B2B),
    tertiary = Color(0xFF6366F1), onTertiary = Color.White,
    background = Color(0xFFF2F4F8), onBackground = Color(0xFF121826),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF121826),
    surfaceVariant = Color(0xFFE7ECF3), onSurfaceVariant = Color(0xFF536073),
    surfaceContainerHigh = Color(0xFFECEFF6), outline = Color(0xFFCBD5E1), outlineVariant = Color(0xFFDCE2EC)
)
private val OneUiDark = darkColorScheme(
    primary = Color(0xFF3E9BFF), onPrimary = Color(0xFF001C3A),
    primaryContainer = Color(0xFF0C3463), onPrimaryContainer = Color(0xFFD1E8FF),
    secondary = Color(0xFF38D9A9), onSecondary = Color(0xFF002419),
    secondaryContainer = Color(0xFF103B30), onSecondaryContainer = Color(0xFFBAF5E3),
    tertiary = Color(0xFF818CF8), onTertiary = Color(0xFF14184A),
    background = Color(0xFF010102), onBackground = Color(0xFFFAFAFC),
    surface = Color(0xFF17181D), onSurface = Color(0xFFFAFAFC),
    surfaceVariant = Color(0xFF23252C), onSurfaceVariant = Color(0xFF9EA6B5),
    surfaceContainerHigh = Color(0xFF1F2128), outline = Color(0xFF3C414E), outlineVariant = Color(0xFF2B2E38)
)

private val FuntouchLight = lightColorScheme(
    primary = Color(0xFF415FFF), onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE3FF), onPrimaryContainer = Color(0xFF0E1D6B),
    secondary = Color(0xFF00A8E8), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD4F0FC), onSecondaryContainer = Color(0xFF003249),
    tertiary = Color(0xFF7C3AED), onTertiary = Color.White,
    background = Color(0xFFF4F7FF), onBackground = Color(0xFF151C36),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF151C36),
    surfaceVariant = Color(0xFFE7ECFB), onSurfaceVariant = Color(0xFF4B5677),
    surfaceContainerHigh = Color(0xFFECF0FC), outline = Color(0xFFC5CEE8), outlineVariant = Color(0xFFD9E0F2)
)
private val FuntouchDark = darkColorScheme(
    primary = Color(0xFF6B85FF), onPrimary = Color(0xFF0A144D),
    primaryContainer = Color(0xFF1F2F7A), onPrimaryContainer = Color(0xFFDCE3FF),
    secondary = Color(0xFF38BDF8), onSecondary = Color(0xFF002438),
    secondaryContainer = Color(0xFF0E3952), onSecondaryContainer = Color(0xFFC7ECFF),
    tertiary = Color(0xFFA78BFA), onTertiary = Color(0xFF221054),
    background = Color(0xFF0B1020), onBackground = Color(0xFFEEF2FF),
    surface = Color(0xFF141B30), onSurface = Color(0xFFEEF2FF),
    surfaceVariant = Color(0xFF202944), onSurfaceVariant = Color(0xFFA6B2D1),
    surfaceContainerHigh = Color(0xFF1B243C), outline = Color(0xFF3F4C70), outlineVariant = Color(0xFF2B3654)
)

private val ColorOsLight = lightColorScheme(
    primary = Color(0xFF00A870), onPrimary = Color.White,
    primaryContainer = Color(0xFFCCF5E6), onPrimaryContainer = Color(0xFF003824),
    secondary = Color(0xFF0EA5E9), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD2EFFE), onSecondaryContainer = Color(0xFF00324B),
    tertiary = Color(0xFFF59E0B), onTertiary = Color(0xFF2B1900),
    background = Color(0xFFF1FBF7), onBackground = Color(0xFF0F2922),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0F2922),
    surfaceVariant = Color(0xFFE0F2EB), onSurfaceVariant = Color(0xFF3E6357),
    surfaceContainerHigh = Color(0xFFE8F7F1), outline = Color(0xFFB3D9CB), outlineVariant = Color(0xFFCDE9DF)
)
private val ColorOsDark = darkColorScheme(
    primary = Color(0xFF2BD999), onPrimary = Color(0xFF00291B),
    primaryContainer = Color(0xFF094230), onPrimaryContainer = Color(0xFFBDF7DF),
    secondary = Color(0xFF38BDF8), onSecondary = Color(0xFF00253A),
    secondaryContainer = Color(0xFF0D3A52), onSecondaryContainer = Color(0xFFC4EBFF),
    tertiary = Color(0xFFFBBF24), onTertiary = Color(0xFF2D1B00),
    background = Color(0xFF071310), onBackground = Color(0xFFE8FAF3),
    surface = Color(0xFF10201B), onSurface = Color(0xFFE8FAF3),
    surfaceVariant = Color(0xFF1B3029), onSurfaceVariant = Color(0xFF9EC4B6),
    surfaceContainerHigh = Color(0xFF162822), outline = Color(0xFF345449), outlineVariant = Color(0xFF233B33)
)

private val HyperOsLight = lightColorScheme(
    primary = Color(0xFFFF6900), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE2CC), onPrimaryContainer = Color(0xFF522000),
    secondary = Color(0xFF2563EB), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8E6FF), onSecondaryContainer = Color(0xFF0B276B),
    tertiary = Color(0xFF10B981), onTertiary = Color.White,
    background = Color(0xFFF6F6F9), onBackground = Color(0xFF1E222A),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1E222A),
    surfaceVariant = Color(0xFFECEEF3), onSurfaceVariant = Color(0xFF5B6270),
    surfaceContainerHigh = Color(0xFFF0F1F5), outline = Color(0xFFD1D5DF), outlineVariant = Color(0xFFE2E5EC)
)
private val HyperOsDark = darkColorScheme(
    primary = Color(0xFFFF8533), onPrimary = Color(0xFF2E1100),
    primaryContainer = Color(0xFF5C2600), onPrimaryContainer = Color(0xFFFFDFC7),
    secondary = Color(0xFF60A5FA), onSecondary = Color(0xFF00214D),
    secondaryContainer = Color(0xFF123466), onSecondaryContainer = Color(0xFFD2E6FF),
    tertiary = Color(0xFF34D399), onTertiary = Color(0xFF00291B),
    background = Color(0xFF0F1013), onBackground = Color(0xFFF3F4F6),
    surface = Color(0xFF1A1C21), onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF272A32), onSurfaceVariant = Color(0xFFA7AEB9),
    surfaceContainerHigh = Color(0xFF21242B), outline = Color(0xFF424754), outlineVariant = Color(0xFF30343E)
)

private val HarmonyOsLight = lightColorScheme(
    primary = Color(0xFF0A59F7), onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4FF), onPrimaryContainer = Color(0xFF002166),
    secondary = Color(0xFFFF5500), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0CF), onSecondaryContainer = Color(0xFF4D1A00),
    tertiary = Color(0xFF009688), onTertiary = Color.White,
    background = Color(0xFFF1F3F5), onBackground = Color(0xFF182431),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF182431),
    surfaceVariant = Color(0xFFE5E9EE), onSurfaceVariant = Color(0xFF566270),
    surfaceContainerHigh = Color(0xFFEBEEF2), outline = Color(0xFFC5CCD4), outlineVariant = Color(0xFFD8DEE5)
)
private val HarmonyOsDark = darkColorScheme(
    primary = Color(0xFF4A89FF), onPrimary = Color(0xFF00194D),
    primaryContainer = Color(0xFF103170), onPrimaryContainer = Color(0xFFD4E3FF),
    secondary = Color(0xFFFF7A33), onSecondary = Color(0xFF331100),
    secondaryContainer = Color(0xFF592300), onSecondaryContainer = Color(0xFFFFDEC9),
    tertiary = Color(0xFF26A69A), onTertiary = Color(0xFF002420),
    background = Color(0xFF0D0F12), onBackground = Color(0xFFEDF1F5),
    surface = Color(0xFF191C22), onSurface = Color(0xFFEDF1F5),
    surfaceVariant = Color(0xFF252A32), onSurfaceVariant = Color(0xFF9EA8B5),
    surfaceContainerHigh = Color(0xFF20242C), outline = Color(0xFF3F4754), outlineVariant = Color(0xFF2D333D)
)

private val NothingOsDark = darkColorScheme(
    primary = Color(0xFFD71921), onPrimary = Color.White,
    primaryContainer = Color(0xFF3B0D10), onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFFFFFFFF), onSecondary = Color(0xFF09090B),
    secondaryContainer = Color(0xFF27272A), onSecondaryContainer = Color(0xFFF4F4F5),
    tertiary = Color(0xFFA1A1AA), onTertiary = Color(0xFF09090B),
    background = Color(0xFF09090B), onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF141417), onSurface = Color(0xFFF4F4F5),
    surfaceVariant = Color(0xFF202024), onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceContainerHigh = Color(0xFF1B1B1F), outline = Color(0xFF3F3F46), outlineVariant = Color(0xFF27272A)
)
private val NothingOsLight = lightColorScheme(
    primary = Color(0xFFD71921), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6), onPrimaryContainer = Color(0xFF410004),
    secondary = Color(0xFF18181B), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4E4E7), onSecondaryContainer = Color(0xFF18181B),
    tertiary = Color(0xFF52525B), onTertiary = Color.White,
    background = Color(0xFFF4F4F5), onBackground = Color(0xFF09090B),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFE4E4E7), onSurfaceVariant = Color(0xFF52525B),
    surfaceContainerHigh = Color(0xFFECECEF), outline = Color(0xFFD4D4D8), outlineVariant = Color(0xFFE4E4E7)
)

private val OxygenOsDark = darkColorScheme(
    primary = Color(0xFFEB0028), onPrimary = Color.White,
    primaryContainer = Color(0xFF4A0A15), onPrimaryContainer = Color(0xFFFFD9DE),
    secondary = Color(0xFF22D3EE), onSecondary = Color(0xFF00252C),
    secondaryContainer = Color(0xFF0C3C47), onSecondaryContainer = Color(0xFFC2F5FF),
    tertiary = Color(0xFF94A3B8), onTertiary = Color(0xFF0F172A),
    background = Color(0xFF0E1117), onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF171C24), onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF242B37), onSurfaceVariant = Color(0xFFA0AEC0),
    surfaceContainerHigh = Color(0xFF1D232E), outline = Color(0xFF3E4859), outlineVariant = Color(0xFF2C3442)
)
private val OxygenOsLight = lightColorScheme(
    primary = Color(0xFFEB0028), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDADF), onPrimaryContainer = Color(0xFF4D000D),
    secondary = Color(0xFF0891B2), onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFF3FC), onSecondaryContainer = Color(0xFF00323D),
    tertiary = Color(0xFF475569), onTertiary = Color.White,
    background = Color(0xFFF5F7FA), onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE8ECF2), onSurfaceVariant = Color(0xFF525D70),
    surfaceContainerHigh = Color(0xFFEEF1F6), outline = Color(0xFFCBD5E1), outlineVariant = Color(0xFFDDE3EC)
)

private val PixelLight = lightColorScheme(
    primary = Color(0xFF1A73E8), onPrimary = Color.White,
    primaryContainer = Color(0xFFD2E3FC), onPrimaryContainer = Color(0xFF042D6C),
    secondary = Color(0xFF34A853), onSecondary = Color.White,
    secondaryContainer = Color(0xFFCEEAD6), onSecondaryContainer = Color(0xFF0A3818),
    tertiary = Color(0xFFEA8600), onTertiary = Color.White,
    background = Color(0xFFF8F9FE), onBackground = Color(0xFF1F2430),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1F2430),
    surfaceVariant = Color(0xFFE9EDF7), onSurfaceVariant = Color(0xFF525B6D),
    surfaceContainerHigh = Color(0xFFEEF2FA), outline = Color(0xFFC4CCE0), outlineVariant = Color(0xFFDCE2EF)
)
private val PixelDark = darkColorScheme(
    primary = Color(0xFF8AB4F8), onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF1B3A6B), onPrimaryContainer = Color(0xFFD2E3FC),
    secondary = Color(0xFF81C995), onSecondary = Color(0xFF0D3D1C),
    secondaryContainer = Color(0xFF1B4529), onSecondaryContainer = Color(0xFFCEEAD6),
    tertiary = Color(0xFFFDD663), onTertiary = Color(0xFF3D2800),
    background = Color(0xFF111318), onBackground = Color(0xFFE3E5EC),
    surface = Color(0xFF1B1E25), onSurface = Color(0xFFE3E5EC),
    surfaceVariant = Color(0xFF282D37), onSurfaceVariant = Color(0xFFA7B0C0),
    surfaceContainerHigh = Color(0xFF222630), outline = Color(0xFF424A59), outlineVariant = Color(0xFF303642)
)

private val XperiaDark = darkColorScheme(
    primary = Color(0xFF38BDF8), onPrimary = Color(0xFF002438),
    primaryContainer = Color(0xFF0D3A52), onPrimaryContainer = Color(0xFFC7ECFF),
    secondary = Color(0xFFF59E0B), onSecondary = Color(0xFF2B1900),
    secondaryContainer = Color(0xFF4D2E00), onSecondaryContainer = Color(0xFFFFE1A8),
    tertiary = Color(0xFF94A3B8), onTertiary = Color(0xFF0F172A),
    background = Color(0xFF0B0E14), onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF141922), onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF202735), onSurfaceVariant = Color(0xFF9AA7BA),
    surfaceContainerHigh = Color(0xFF1A202C), outline = Color(0xFF394458), outlineVariant = Color(0xFF283141)
)
private val XperiaLight = lightColorScheme(
    primary = Color(0xFF0284C7), onPrimary = Color.White,
    primaryContainer = Color(0xFFD0EEFF), onPrimaryContainer = Color(0xFF00304D),
    secondary = Color(0xFFD97706), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFECC2), onSecondaryContainer = Color(0xFF472500),
    tertiary = Color(0xFF475569), onTertiary = Color.White,
    background = Color(0xFFF4F6FA), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE5EAF2), onSurfaceVariant = Color(0xFF526075),
    surfaceContainerHigh = Color(0xFFECEFF6), outline = Color(0xFFC4CEE0), outlineVariant = Color(0xFFD8E0EC)
)

fun resolveColorScheme(
    theme: AppTheme,
    darkTheme: Boolean,
    dynamicColor: Boolean,
    context: Context
): ColorScheme = when (theme) {
    AppTheme.MINIMAL_VIBRANT -> if (darkTheme) MinimalVibrantDark else GeminiLightColorScheme
    AppTheme.AMOLED_NEON -> if (darkTheme) AmoledNeonDark else AmoledNeonLight
    AppTheme.PASTEL_DOVE -> if (darkTheme) PastelDoveDark else PastelDoveLight
    AppTheme.NEOMORPHIC_GLASS -> if (darkTheme) NeomorphicGlassDark else NeomorphicGlassLight
    AppTheme.RETRO_NEON_80S -> if (darkTheme) RetroNeonDark else RetroNeonLight
    AppTheme.MINIMALIST_MONO -> if (darkTheme) MinimalistMonoDark else MinimalistMonoLight
    AppTheme.EDITORIAL_IOS -> if (darkTheme) EditorialIosDark else EditorialIosLight
    AppTheme.NATURE_SEASONAL -> if (darkTheme) NatureSeasonalDark else NatureSeasonalLight
    AppTheme.INTERACTIVE_3D -> if (darkTheme) Interactive3dDark else Interactive3dLight
    AppTheme.OEM_STOCK_HUB -> {
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) OemStockFallbackDark else OemStockFallbackLight
        }
    }
    AppTheme.APPLE_IOS -> if (darkTheme) AppleIosDark else AppleIosLight
    AppTheme.SAMSUNG_ONE_UI -> if (darkTheme) OneUiDark else OneUiLight
    AppTheme.VIVO_FUNTOUCH -> if (darkTheme) FuntouchDark else FuntouchLight
    AppTheme.OPPO_COLOROS -> if (darkTheme) ColorOsDark else ColorOsLight
    AppTheme.XIAOMI_HYPEROS -> if (darkTheme) HyperOsDark else HyperOsLight
    AppTheme.HUAWEI_HARMONYOS -> if (darkTheme) HarmonyOsDark else HarmonyOsLight
    AppTheme.NOTHING_OS -> if (darkTheme) NothingOsDark else NothingOsLight
    AppTheme.ONEPLUS_OXYGENOS -> if (darkTheme) OxygenOsDark else OxygenOsLight
    AppTheme.GOOGLE_PIXEL -> if (darkTheme) PixelDark else PixelLight
    AppTheme.SONY_XPERIA -> if (darkTheme) XperiaDark else XperiaLight
}
