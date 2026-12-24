package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.CurrencyMeta
import com.example.data.model.LanguageOption
import com.example.data.model.RateSnapshot
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.livingFluidGlass
import com.example.ui.components.rememberLivingShimmerPhase
import com.example.ui.components.themeBackdropDrawableRes
import com.example.ui.theme.AppThemeOption
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.ThemePackCategory
import com.example.update.FlightLiveAlertNotifier

/**
 * Permanent Settings hub for WorldPulse.
 * Holds the app's sole Theme & Wallpaper controls (Glass, Cars, Anime + Random Theme icon),
 * update checker, currency preferences, and feature guide.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsModeScreen(
    homeCurrency: String,
    foreignCurrency: String,
    rateSnapshot: RateSnapshot,
    selectedTheme: AppThemeOption,
    appearanceMode: AppearanceMode,
    isCheckingUpdates: Boolean,
    isSyncingRates: Boolean,
    onSelectHome: (String) -> Unit,
    onSelectForeign: (String) -> Unit,
    onSelectTheme: (AppThemeOption) -> Unit,
    onPickRandomTheme: () -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateInfo: () -> Unit,
    onRefreshRates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val flowPhase = rememberLivingShimmerPhase(durationMillis = 6400)

    var pickHome by remember { mutableStateOf(false) }
    var pickForeign by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(selectedTheme.category) }

    LaunchedEffect(selectedTheme) {
        selectedCategory = selectedTheme.category
    }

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

    val isSystemDark = isSystemInDarkTheme()
    val previewLight = when (appearanceMode) {
        AppearanceMode.SYSTEM -> !isSystemDark
        AppearanceMode.LIGHT -> true
        AppearanceMode.DARK -> false
    }
    val previewWallpaperRes = remember(selectedTheme, previewLight) {
        themeBackdropDrawableRes(selectedTheme, previewLight)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
            .testTag("settings_mode_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 104.dp)
    ) {
        // 1. Themes & Wallpaper (Sole theme management location)
        item(key = "settings_themes") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .livingFluidGlass(
                        shape = RoundedCornerShape(28.dp),
                        isLight = isLight,
                        accent = MaterialTheme.colorScheme.primary,
                        interiorAlpha = if (isLight) 0.54f else 0.36f,
                        shimmerPhase = flowPhase
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Palette,
                                    contentDescription = "Themes",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Themes & Wallpaper",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Glass · Cars · Anime · Tap dice for random",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Random Theme Icon Button
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(percent = 50))
                            .border(
                                width = 0.9.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(percent = 50)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPickRandomTheme()
                            }
                            .testTag("settings_random_theme_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Casino,
                                contentDescription = "Pick random theme",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Random",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Live Wallpaper Preview Card (tapping preview also picks a random theme!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            width = 1.dp,
                            color = selectedTheme.swatchPrimary.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPickRandomTheme()
                        }
                        .testTag("settings_wallpaper_preview")
                ) {
                    Image(
                        painter = painterResource(id = previewWallpaperRes),
                        contentDescription = "Active wallpaper for ${selectedTheme.displayName}. Tap for random theme.",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.76f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedTheme.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "${selectedTheme.category.label} · ${selectedTheme.subtitle}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = Color.White.copy(alpha = 0.84f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = selectedTheme.swatchPrimary.copy(alpha = 0.30f),
                            modifier = Modifier.border(
                                0.75.dp,
                                selectedTheme.swatchPrimary,
                                RoundedCornerShape(percent = 50)
                            )
                        ) {
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Appearance Mode (Follow Phone / Light / Dark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppearanceMode.entries.forEach { mode ->
                        val active = appearanceMode == mode
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.68f),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { onSelectAppearanceMode(mode) }
                                .testTag("appearance_mode_${mode.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = if (active) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Theme Categories: Glass / Cars / Anime
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemePackCategory.entries.forEach { cat ->
                        val catActive = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (catActive) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .border(
                                    width = if (catActive) 1.dp else 0.dp,
                                    color = if (catActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else Color.Transparent,
                                    shape = RoundedCornerShape(percent = 50)
                                )
                                .clickable { selectedCategory = cat }
                                .testTag("theme_category_${cat.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (catActive) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (catActive) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Theme Pills within Category
                val categoryThemes = remember(selectedCategory) {
                    AppThemeOption.entries.filter { it.category == selectedCategory }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoryThemes.forEach { option ->
                        val active = option == selectedTheme
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .border(
                                    width = if (active) 1.4.dp else 0.dp,
                                    color = if (active) option.swatchPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(percent = 50)
                                )
                                .clickable { onSelectTheme(option) }
                                .testTag("theme_option_${option.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(option.swatchPrimary, option.swatchSecondary)
                                            )
                                        )
                                )
                                Text(
                                    text = option.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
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
                    title = "Live Flight Radar & Terrain Tracking",
                    description = "Track nearby domestic & international flights on terrain/street maps with origin-to-destination progress, departure & arrival times, aircraft telemetry, and Pin Live alerts."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Schedule,
                    title = "World Time Zone Converter",
                    description = "Auto-detects your GPS timezone, compares 12+ global hubs with live business-hour badges, and lets you scrub ±12 hours."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.CurrencyExchange,
                    title = "Live Currency Calculator",
                    description = "Instant real-time conversion across 13 currencies with pull-to-refresh and offline fallback caching."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Translate,
                    title = "On-Device Voice & Text Translator",
                    description = "Translate ${LanguageOption.supported.size} languages with voice dictation, spoken playback, and downloadable offline packs."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Palette,
                    title = "Glass, Cars & Anime Themes",
                    description = "Choose curated Glass, Cars, or Anime wallpapers with Follow Phone, Light, or Dark appearance or roll a random theme anytime."
                )

                Text(
                    text = "Standalone build · Offline-first local storage · Zero ads or third-party tracking.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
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
