package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.BuildConfig
import com.example.data.model.CurrencyMeta
import com.example.data.model.LanguageOption
import com.example.data.model.RateSnapshot
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.livingFluidGlass
import com.example.ui.components.rememberLivingShimmerPhase
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.LocalTravelThemeTokens
import com.example.ui.theme.ThemePickerPreviewSection
import com.example.update.AppApkSharer
import com.example.update.FlightLiveAlertNotifier
import kotlinx.coroutines.launch

/**
 * Permanent Settings hub for WorldPulse.
 * Holds the app's sole 7-theme Travel Design System switcher + live miniature preview,
 * update checker, currency preferences, and feature guide.
 */
@Composable
fun SettingsModeScreen(
    homeCurrency: String,
    foreignCurrency: String,
    rateSnapshot: RateSnapshot,
    selectedTheme: AppTheme,
    appearanceMode: AppearanceMode,
    isCheckingUpdates: Boolean,
    autoUpdateEnabled: Boolean,
    lastUpdateCheckMillis: Long,
    isSyncingRates: Boolean,
    onSelectHome: (String) -> Unit,
    onSelectForeign: (String) -> Unit,
    onSelectTheme: (AppTheme) -> Unit,
    onPickRandomTheme: () -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateInfo: () -> Unit,
    onRefreshRates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val flowPhase = rememberLivingShimmerPhase(durationMillis = 6400)
    val tokens = LocalTravelThemeTokens.current

    var isSharingApk by remember { mutableStateOf(false) }
    val installedApkSize = remember(context) { AppApkSharer.installedApkSizeLabel(context) }

    var pickHome by remember { mutableStateOf(false) }
    var pickForeign by remember { mutableStateOf(false) }

    if (pickHome) {
        CurrencyPickerDialog(
            title = "Home Currency",
            selectedCode = homeCurrency,
            onSelect = onSelectHome,
            onDismiss = { pickHome = false }
        )
    }
    if (pickForeign) {
        CurrencyPickerDialog(
            title = "Travel / Foreign Currency",
            selectedCode = foreignCurrency,
            onSelect = onSelectForeign,
            onDismiss = { pickForeign = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
            .testTag("settings_mode_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 104.dp)
    ) {
        // 1. 7-Theme Travel Design System Switcher & Live Preview
        item(key = "settings_themes") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .livingFluidGlass(
                        shape = tokens.cardShape,
                        isLight = isLight,
                        accent = MaterialTheme.colorScheme.primary,
                        interiorAlpha = if (isLight) 0.56f else 0.38f,
                        shimmerPhase = flowPhase
                    )
                    .padding(16.dp)
            ) {
                ThemePickerPreviewSection(
                    selectedTheme = selectedTheme,
                    appearanceMode = appearanceMode,
                    onSelectTheme = onSelectTheme,
                    onPickRandomTheme = onPickRandomTheme,
                    onSelectAppearanceMode = onSelectAppearanceMode
                )
            }
        }

        // 2. Updates & Live Alerts
        item(key = "settings_updates") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .livingFluidGlass(
                        shape = RoundedCornerShape(26.dp),
                        isLight = isLight,
                        accent = MaterialTheme.colorScheme.primary,
                        interiorAlpha = if (isLight) 0.54f else 0.36f,
                        shimmerPhase = flowPhase
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = "Updates",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "App Updates & Live Status",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "WorldPulse v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (FlightLiveAlertNotifier.supportsNativeLiveUpdates()) {
                            "Live Flight Alerts active — tap Pin Live on any flight to track in status bar."
                        } else {
                            "Ongoing Flight Notifications active — tap Pin Live on any flight."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Automatic Updates Toggle
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isLight) 0.78f else 0.56f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 0.75.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onToggleAutoUpdate(!autoUpdateEnabled) }
                        .testTag("settings_auto_update_row")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Automatic Updates",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (autoUpdateEnabled) {
                                    "Auto-checks every 15 min & pre-downloads new APKs (Android asks 1-tap to install)."
                                } else {
                                    "Paused — tap Check for New Update anytime."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoUpdateEnabled,
                            onCheckedChange = onToggleAutoUpdate,
                            modifier = Modifier.testTag("settings_auto_update_switch")
                        )
                    }
                }

                Text(
                    text = "Last update check: ${formatLastCheckedLabel(lastUpdateCheckMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onCheckUpdates,
                    enabled = !isCheckingUpdates,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_check_updates_button")
                ) {
                    if (isCheckingUpdates) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Checking for new update…")
                    } else {
                        Text("Check for New Update")
                    }
                }

                OutlinedButton(
                    onClick = onOpenUpdateInfo,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_view_update_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("View App Update Screen & Notes")
                }

                OutlinedButton(
                    onClick = {
                        if (!isSharingApk) {
                            isSharingApk = true
                            scope.launch {
                                val res = AppApkSharer.shareInstalledApk(context)
                                isSharingApk = false
                                res.onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        err.localizedMessage ?: "Unable to export APK right now",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    },
                    enabled = !isSharingApk,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_share_apk_button")
                ) {
                    if (isSharingApk) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Preparing APK to share…")
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share APK",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (installedApkSize.isNotBlank()) {
                                "Share App APK ($installedApkSize)"
                            } else {
                                "Share App APK"
                            }
                        )
                    }
                }
            }
        }

        // 3. Currencies & Exchange Rates
        item(key = "settings_currencies") {
            val homeMeta = CurrencyMeta.byCode(homeCurrency)
            val foreignMeta = CurrencyMeta.byCode(foreignCurrency)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .livingFluidGlass(
                        shape = RoundedCornerShape(26.dp),
                        isLight = isLight,
                        accent = MaterialTheme.colorScheme.secondary,
                        interiorAlpha = if (isLight) 0.54f else 0.36f,
                        shimmerPhase = flowPhase
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CurrencyExchange,
                            contentDescription = "Currencies",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Currencies & Live FX",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onRefreshRates,
                        enabled = !isSyncingRates,
                        modifier = Modifier.testTag("settings_refresh_rates_button")
                    ) {
                        if (isSyncingRates) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Refresh FX rates",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isLight) 0.78f else 0.56f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 0.75.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { pickHome = true }
                        .testTag("settings_home_currency_row")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Home Currency",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${homeMeta.flag} ${homeMeta.code}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isLight) 0.78f else 0.56f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 0.75.dp,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { pickForeign = true }
                        .testTag("settings_travel_currency_row")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Travel Currency",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${foreignMeta.flag} ${foreignMeta.code}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Text(
                    text = "Source: ${rateSnapshot.sourceLabel} · " +
                        if (rateSnapshot.isLive) "Live rates cached for offline use." else "Using offline fallback rates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 4. App Features Guide
        item(key = "settings_features") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .livingFluidGlass(
                        shape = RoundedCornerShape(26.dp),
                        isLight = isLight,
                        accent = MaterialTheme.colorScheme.primary,
                        interiorAlpha = if (isLight) 0.54f else 0.36f,
                        shimmerPhase = flowPhase
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "App Features",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "WorldPulse Features",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                FeatureGuideRow(
                    icon = Icons.Outlined.Flight,
                    title = "Live Flight Radar & Airport Amenities",
                    description = "Track flights on terrain/street maps with departure & arrival times, telemetry, terminal & Wi-Fi details, food & lounge locations, and Pin Live alerts."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Schedule,
                    title = "Global Time Zones & City Search",
                    description = "Auto-detects your GPS timezone, searches 55+ countries with grouped capitals & cities (including multi-zone nations), and scrubs ±12 hours."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.CurrencyExchange,
                    title = "Currency & All-in-One Converter Hub",
                    description = "Live FX across 13 currencies plus Length, Area, Volume, Weight, Temperature, Speed, Pressure, Power, and Binary/Octal/Decimal/Hex converters."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Translate,
                    title = "Hold-to-Speak & Fullscreen Translator",
                    description = "Press and hold to dictate longer phrases across ${LanguageOption.supported.size} languages with live fullscreen two-way speak & translate."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Palette,
                    title = "${AppTheme.entries.size} Travel & Glass Themes",
                    description = "Switch seamlessly between 7 signature travel themes and 14 readable frosted Liquid Glass themes paired with crisp fonts."
                )

                Text(
                    text = "Standalone build · Offline-first local storage · Zero ads or third-party tracking.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // 5. Version History & What's New (v1.0.0 to v3.1.0)
        item(key = "settings_changelog") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .livingFluidGlass(
                        shape = RoundedCornerShape(26.dp),
                        isLight = isLight,
                        accent = MaterialTheme.colorScheme.primary,
                        interiorAlpha = if (isLight) 0.54f else 0.36f,
                        shimmerPhase = flowPhase
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = "Version History",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "What's New & Version History",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                ChangelogVersionRow(
                    version = "v3.1.0 (Current)",
                    date = "Latest Build",
                    highlights = listOf(
                        "Secret video Easter egg: tap 3 times on the app title to launch the immersive flight loop video dialog.",
                        "Direct Bookings & Transit links: Taxis (Uber, Ola, Rapido), Airport Metro, Express Trains, and Hotels (OYO, Airbnb, Booking.com) integrated directly into flight details.",
                        "Windows 11 style UTC offset categorization in the World Time tab with enhanced search contrast.",
                        "One-tap APK sharing directly from settings."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.0.0",
                    date = "System Upgrade",
                    highlights = listOf(
                        "Windows 11 style chronological UTC offset time zone grouping.",
                        "Live airport terminal, Wi-Fi, food, and lounge amenities.",
                        "Background update checks and seamless 1-step installer."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v2.5.0",
                    date = "Voice & Glass Upgrade",
                    highlights = listOf(
                        "Press-and-hold voice dictation for instant speech translation.",
                        "Fullscreen Speak & Translate across 55+ languages with audio playback.",
                        "14 frosted Liquid Glass themes with adaptive shimmering backgrounds."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v2.0.0",
                    date = "Global Radar & Converter Hub",
                    highlights = listOf(
                        "Live Flight Radar map with telemetry and Pin Live status notifications.",
                        "GPS-detected timezone resolver with device clock fallback.",
                        "10-category converter hub (Currency, Length, Area, Volume, Weight, Temp, Speed, Pressure, Power, BIN/OCT/DEC/HEX)."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v1.0.0",
                    date = "Initial Release",
                    highlights = listOf(
                        "Initial offline-first FX currency converter and Material 3 travel UI.",
                        "Lightweight local database caching and zero-ads architecture."
                    )
                )
            }
        }
    }
}

@Composable
private fun ChangelogVersionRow(
    version: String,
    date: String,
    highlights: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = version,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = date,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        highlights.forEach { bullet ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(
                    text = bullet,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun FeatureGuideRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp
            )
        }
    }
}

private fun formatLastCheckedLabel(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Not checked yet"
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    return when {
        mins < 1L -> "Just now"
        mins < 60L -> "$mins min ago"
        mins < 1_440L -> "${mins / 60L} hr ago"
        else -> "${mins / 1_440L} day(s) ago"
    }
}
