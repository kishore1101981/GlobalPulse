package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.UnfoldLess
import androidx.compose.material.icons.outlined.UnfoldMore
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.BuildConfig
import com.example.data.model.CurrencyMeta
import com.example.data.model.LanguageOption
import com.example.data.model.RateSnapshot
import com.example.ui.components.CollapsibleSectionCard
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.livingFluidGlass
import com.example.ui.components.rememberLivingShimmerPhase
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.LocalTravelThemeTokens
import com.example.ui.theme.ThemePickerPreviewSection
import com.example.update.AppApkSharer
import com.example.update.FlightLiveAlertNotifier
import com.example.widget.CurrencyWidgetProvider
import com.example.widget.FlightWidgetProvider
import com.example.widget.WorldPulseWidgetHelper
import com.example.widget.WorldTimeWidgetProvider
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
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val flowPhase = rememberLivingShimmerPhase(durationMillis = 6400)
    val tokens = LocalTravelThemeTokens.current

    var isSharingApk by remember { mutableStateOf(false) }
    val installedApkSize = remember(context) { AppApkSharer.installedApkSizeLabel(context) }

    var pickHome by remember { mutableStateOf(false) }
    var pickForeign by remember { mutableStateOf(false) }

    // Settings accordion states — ALL collapsed by default, single-open accordion behavior
    var expandThemes by remember { mutableStateOf(false) }
    var expandUpdates by remember { mutableStateOf(false) }
    var expandCurrencies by remember { mutableStateOf(false) }
    var expandFeatures by remember { mutableStateOf(false) }
    var expandChangelog by remember { mutableStateOf(false) }
    var expandDeveloper by remember { mutableStateOf(false) }
    var expandUsage by remember { mutableStateOf(false) }
    var expandWidgets by remember { mutableStateOf(false) }
    val allSettingsExpanded = expandThemes && expandUpdates && expandCurrencies && expandFeatures &&
        expandChangelog && expandDeveloper && expandUsage && expandWidgets

    fun toggleSettingsSection(key: String) {
        val nextThemes = if (key == "themes") !expandThemes else false
        val nextUpdates = if (key == "updates") !expandUpdates else false
        val nextCurrencies = if (key == "currencies") !expandCurrencies else false
        val nextFeatures = if (key == "features") !expandFeatures else false
        val nextChangelog = if (key == "changelog") !expandChangelog else false
        val nextDeveloper = if (key == "developer") !expandDeveloper else false
        val nextUsage = if (key == "usage") !expandUsage else false
        val nextWidgets = if (key == "widgets") !expandWidgets else false
        expandThemes = nextThemes
        expandUpdates = nextUpdates
        expandCurrencies = nextCurrencies
        expandFeatures = nextFeatures
        expandChangelog = nextChangelog
        expandDeveloper = nextDeveloper
        expandUsage = nextUsage
        expandWidgets = nextWidgets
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp)
            .testTag("settings_mode_screen")
    ) {
        // 0. Pinned Settings header bar (glowing back button stays visible at all times while scrolling)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp)
                .livingFluidGlass(
                    shape = tokens.cardShape,
                    isLight = isLight,
                    accent = MaterialTheme.colorScheme.primary,
                    interiorAlpha = if (isLight) 0.88f else 0.78f,
                    shimmerPhase = flowPhase
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
                val backGlowTransition = rememberInfiniteTransition(label = "settings_back_glow")
                val backGlowPulse by backGlowTransition.animateFloat(
                    initialValue = 0.45f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "settings_back_glow_pulse"
                )
                val primaryGlowColor = MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .drawBehind {
                            val haloRadius = size.minDimension * (0.68f + 0.16f * backGlowPulse)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        primaryGlowColor.copy(alpha = (if (isLight) 0.42f else 0.58f) * backGlowPulse),
                                        primaryGlowColor.copy(alpha = (if (isLight) 0.18f else 0.26f) * backGlowPulse),
                                        primaryGlowColor.copy(alpha = 0f)
                                    ),
                                    center = center,
                                    radius = haloRadius
                                ),
                                radius = haloRadius,
                                center = center
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = primaryGlowColor.copy(
                            alpha = (if (isLight) 0.14f else 0.24f) + 0.08f * backGlowPulse
                        ),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                width = (1.1f + 0.5f * backGlowPulse).dp,
                                color = primaryGlowColor.copy(alpha = 0.55f + 0.40f * backGlowPulse),
                                shape = CircleShape
                            )
                            .testTag("settings_back_button")
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Home",
                                tint = primaryGlowColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Themes, live updates & currency defaults",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .border(
                            0.8.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            RoundedCornerShape(percent = 50)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val target = !allSettingsExpanded
                            expandThemes = target
                            expandUpdates = target
                            expandCurrencies = target
                            expandFeatures = target
                            expandChangelog = target
                            expandDeveloper = target
                            expandUsage = target
                            expandWidgets = target
                        }
                        .testTag("settings_toggle_all_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (allSettingsExpanded) Icons.Outlined.UnfoldLess else Icons.Outlined.UnfoldMore,
                            contentDescription = if (allSettingsExpanded) "Collapse all settings" else "Expand all settings",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (allSettingsExpanded) "Collapse" else "Expand All",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 2.dp, bottom = 28.dp)
        ) {

        // 1. Theme Switcher & Live Preview
        item(key = "settings_themes") {
            CollapsibleSectionCard(
                title = "Appearance & Themes",
                subtitle = "${selectedTheme.displayName} · Tap to customize",
                icon = Icons.Outlined.Palette,
                expanded = expandThemes,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("themes")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_section_themes"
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
            CollapsibleSectionCard(
                title = "Updates & Live Alerts",
                subtitle = "v${BuildConfig.VERSION_NAME} · Auto-check ${if (autoUpdateEnabled) "ON" else "OFF"}",
                icon = Icons.Outlined.SystemUpdate,
                expanded = expandUpdates,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("updates")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_section_updates"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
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
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAutoUpdate(!autoUpdateEnabled)
                        }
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
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleAutoUpdate(it)
                            },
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
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCheckUpdates()
                    },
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
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenUpdateInfo()
                    },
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
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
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
        }

        // 3. Currencies & Exchange Rates
        item(key = "settings_currencies") {
            val homeMeta = CurrencyMeta.byCode(homeCurrency)
            val foreignMeta = CurrencyMeta.byCode(foreignCurrency)
            CollapsibleSectionCard(
                title = "Currencies & Exchange Rates",
                subtitle = "$foreignCurrency → $homeCurrency · ${if (rateSnapshot.isLive) "Live" else "Cached"}",
                icon = Icons.Outlined.CurrencyExchange,
                expanded = expandCurrencies,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("currencies")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                accent = MaterialTheme.colorScheme.secondary,
                testTag = "settings_section_currencies"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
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
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRefreshRates()
                        },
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
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickHome = true
                        }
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
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickForeign = true
                        }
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
        }

        // 4. App Features Guide
        item(key = "settings_features") {
            CollapsibleSectionCard(
                title = "Features Guide",
                subtitle = "Radar, converter, translator & themes overview",
                icon = Icons.Outlined.Info,
                expanded = expandFeatures,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("features")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_section_features"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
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
                    title = "Live Flight Radar, Open Map & Forecast",
                    description = "Search routes with 14-day fare trends, explore live aircraft on Terrain/Satellite/Street Open Map API layers, view terminal amenities, and Pin Live alerts."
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
                    description = "Live FX across ${com.example.data.model.CurrencyMeta.supported.size} currencies plus Length, Area, Volume, Weight, Temperature, Speed, Pressure, Power, and Binary/Octal/Decimal/Hex converters."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Translate,
                    title = "Voice & Fullscreen Auto-Translator",
                    description = "Tap or hold to speak across ${LanguageOption.supported.size} languages — automatically translates and speaks aloud as soon as you stop talking."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FeatureGuideRow(
                    icon = Icons.Outlined.Palette,
                    title = "Curated Themes",
                    description = "Switch across Minimal Vibrant, AMOLED Neon, Pastel Dove, Glass, Retro 80s, Monochrome, iOS-Inspired, Nature, 3D Depth, and OEM Stock."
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

        // 5. Version History & What's New (major versions from v1.0 to current, no sub-versions)
        item(key = "settings_changelog") {
            CollapsibleSectionCard(
                title = "Version History & What's New",
                subtitle = "Release notes from v1.0 to v${BuildConfig.VERSION_NAME}",
                icon = Icons.Outlined.Schedule,
                expanded = expandChangelog,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("changelog")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_section_changelog"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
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
                    version = "v${BuildConfig.VERSION_NAME} (Current)",
                    date = "Search, Themes, Widgets & Fare Labels",
                    highlights = listOf(
                        "Flight search selections are retained when opening Currency or Translation.",
                        "Selected themes now apply and persist across app restarts.",
                        "The flight widget shows a scrollable history of recent flights. Widget pin confirmation messages have been removed.",
                        "Fare class labels wrap beside their icons, and update highlights appear on separate lines.",
                        "Inbuilt Flight Search window showing price outlook ('Prices are unlikely to drop below...'), Low/Typical/High status, Nonstop & 1-Stop Transit itineraries, emissions comparison, and Country/State airport grouping across 110+ global hubs.",
                        "Reordered Flights menu cleanly with zero duplicates: Flight Search -> Live Flight Details -> Arrivals & Departures -> International Departures -> Quick Bookings.",
                        "Lag-free offline vector flight radar map without text blocking the route path, plus Full-Screen Zoom Mode with pill Back button & compact outside-map layer controls on Live Map.",
                        "Landscape mode fit-to-screen across all tabs, enlarged takeoff splash, Liquid Glass bottom notifications, and non-overlapping icon Back button in Settings."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.6",
                    date = "Spring Morphs, Branch Connectors & Haptics",
                    highlights = listOf(
                        "Animated state changes across pages and cards using smooth bouncy spring transitions and size morphing instead of hard cuts.",
                        "Added subtle curved node-to-node Bézier connector lines branching from flight/radar/time destination queries directly into Convert Currency and Translate Locally cards.",
                        "Added tactile haptic feedback cues on button presses, voice activation, flight radar refreshes, and live currency FX syncs."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.5",
                    date = "UI Revamp & Live Open Map",
                    highlights = listOf(
                        "Revamped Flight Search with world map route arc, Round Trip/One Way switcher, stacked FROM/TO cards with vertical swap, 2x2 Depart/Return/Passengers/Class grid, 14-day dotted forecast chart, and Active Live Activity progress.",
                        "Added dedicated Live Map tab connected to public Open Map APIs (OpenTopoMap Terrain, Esri Satellite, and OpenStreetMap Street) with aircraft radar overlays and search.",
                        "Added smooth fade-in from right and fade-out to right animations across all popups, and cleaned up Settings theme headers."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.4",
                    date = "Streamlined Navigation",
                    highlights = listOf(
                        "Removed the redundant Settings tab from the bottom bar—Settings stays hidden and opens exclusively via the top-right Settings icon.",
                        "Added a top Back button inside Settings (plus top-icon toggle) to return directly to the Flights home page and hide Settings."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.3",
                    date = "Flights Search, 55 Currencies & 10 Themes",
                    highlights = listOf(
                        "Google Flights-style route search in Flights with GPS-detected Source, Destination combo box, and Economy / Premium / Business / First Class fare estimates.",
                        "55 global currencies with searchable picker, FX markup estimator, quick conversion table, multi-currency compare, and central bank/banknote facts.",
                        "10 curated themes (Minimal Vibrant, AMOLED Neon, Pastel Dove, Glass, Retro 80s, Monochrome, iOS-Inspired, Nature, 3D Depth, OEM Stock) plus bouncy tab transitions & zero sound effects.",
                        "Home-screen widgets for Flights, Currency Converter, and World Time, plus year-round global seasonal animations in the app title."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.2",
                    date = "Wavy Update, Flights & Translator",
                    highlights = listOf(
                        "Theme-adaptive wavy sinusoidal update progress screen with automatic update prompts.",
                        "Separate International & Domestic flight tabs, direct app booking launches, and lighter 10–15 MB release APK.",
                        "Smart Translate switching with auto-translate & speak when speech ends, plus Developer details in Settings."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v3.0",
                    date = "Bookings, Radar & Updates",
                    highlights = listOf(
                        "Dynamic location-aware Hotel, Cab & Food booking buttons adapting to your phone location.",
                        "UTC offset time zone grouping, unobstructed World Time search, and airport terminal & lounge details.",
                        "Hero jet left-to-right launch animation, automatic update checks with What's New popup, and one-tap APK sharing."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v2.0",
                    date = "Global Travel Hub",
                    highlights = listOf(
                        "Live Flight Radar map with telemetry, route progress, and Pin Live notifications.",
                        "GPS-detected timezone resolver and 10-category unit & currency converter hub.",
                        "Voice & fullscreen translator across 55+ languages with 14 frosted Liquid Glass themes."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ChangelogVersionRow(
                    version = "v1.0",
                    date = "Initial Release",
                    highlights = listOf(
                        "Offline-first FX currency converter and Material 3 travel interface.",
                        "Lightweight local caching and zero-ads architecture."
                    )
                )
            }
            }
        }

        // Developer Details Card
        item(key = "settings_developer_details") {
            CollapsibleSectionCard(
                title = "Developer Details",
                subtitle = "Repository, contact & build info",
                icon = Icons.Outlined.Code,
                expanded = expandDeveloper,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("developer")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_developer_card"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "App developer",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "App Developer",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Built & maintained for WorldPulse",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                FeatureGuideRow(
                    icon = Icons.Outlined.Person,
                    title = "Kishore Kumar",
                    description = "Creator & Developer · WorldPulse v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            runCatching {
                                val mailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:kishore1101981@gmail.com"))
                                context.startActivity(mailIntent)
                            }
                        }
                        .padding(vertical = 4.dp)
                        .testTag("developer_email_row"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = "Developer email",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Email",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "kishore1101981@gmail.com",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            runCatching {
                                val ghIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/kishore1101981/WorldPulse"))
                                context.startActivity(ghIntent)
                            }
                        }
                        .padding(vertical = 4.dp)
                        .testTag("developer_github_row"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Code,
                        contentDescription = "Developer GitHub repository",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "GitHub Repository",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "github.com/kishore1101981/WorldPulse",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            }
        }

        // 7. Google AI Studio Usage & Rate Limits browser shortcut
        item(key = "settings_ai_studio_usage") {
            CollapsibleSectionCard(
                title = "API Usage & Rate Limits",
                subtitle = "Inspect quota status in browser",
                icon = Icons.Outlined.Analytics,
                expanded = expandUsage,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("usage")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_ai_studio_usage_card"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Analytics,
                        contentDescription = "AI Studio usage and rate limits",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "AI Studio Usage & Limits",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Live daily tokens & model quotas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Text(
                    text = "Check your live daily token usage, % used, and remaining quota for each model in Google AI Studio. Because no public quota API exists for apps, this opens the official dashboard in your browser.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = {
                        runCatching {
                            val usageIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://aistudio.google.com/rate-limit")
                            )
                            context.startActivity(usageIntent)
                        }.onFailure {
                            Toast.makeText(context, "Could not open browser", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_ai_studio_usage_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.OpenInBrowser,
                        contentDescription = "Open Google AI Studio rate limits",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open AI Studio Rate Limits")
                }
            }
            }
        }

        // 8. Home Screen Widgets & OEM Theme Hub
        item(key = "settings_home_widgets") {
            CollapsibleSectionCard(
                title = "Home Screen Widgets",
                subtitle = "Pin Flight, Currency, or World Time directly",
                icon = Icons.Outlined.Widgets,
                expanded = expandWidgets,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleSettingsSection("widgets")
                },
                isLight = isLight,
                flowPhase = flowPhase,
                testTag = "settings_home_widgets_card"
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Widgets,
                        contentDescription = "Home screen widgets",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "Home Screen Widgets",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Pin Flight, Currency, or World Time directly",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            WorldPulseWidgetHelper.requestPinWidget(context, FlightWidgetProvider::class.java)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("pin_widget_flight_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Outlined.Flight, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Flight", fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            WorldPulseWidgetHelper.requestPinWidget(context, CurrencyWidgetProvider::class.java)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("pin_widget_currency_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Outlined.CurrencyExchange, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Currency", fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            WorldPulseWidgetHelper.requestPinWidget(context, WorldTimeWidgetProvider::class.java)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("pin_widget_time_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Time", fontSize = 12.sp, maxLines = 1)
                    }
                }

            }
            }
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
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = version,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = date,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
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
                    modifier = Modifier.weight(1f),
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
