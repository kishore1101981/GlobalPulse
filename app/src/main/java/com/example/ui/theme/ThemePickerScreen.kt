package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Standalone full-screen wrapper for [ThemePickerPreviewSection].
 */
@Composable
fun ThemePickerScreen(
    selectedTheme: AppTheme,
    appearanceMode: AppearanceMode,
    onSelectTheme: (AppTheme) -> Unit,
    onPickRandomTheme: () -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier
            .fillMaxSize()
            .testTag("theme_picker_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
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
}

/**
 * Interactive 7-theme showcase & switcher rendering live miniature Flight,
 * Time Zone, and Currency cards inside the currently active theme tokens.
 */
@Composable
fun ThemePickerPreviewSection(
    selectedTheme: AppTheme,
    appearanceMode: AppearanceMode,
    onSelectTheme: (AppTheme) -> Unit,
    onPickRandomTheme: () -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val tokens = LocalTravelThemeTokens.current
    val systemDark = isSystemInDarkTheme()
    val previewDark = when (appearanceMode) {
        AppearanceMode.SYSTEM -> systemDark || selectedTheme.isDarkPreferred
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Randomizer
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
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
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
                        text = "App Themes",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = tokens.pillShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(tokens.pillShape)
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), tokens.pillShape)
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

        // Live Miniature Flight, Time Zone & Currency Cards rendered in active theme
        TravelAppTheme(
            theme = selectedTheme,
            darkTheme = previewDark,
            dynamicColor = selectedTheme == AppTheme.OEM_STOCK_HUB
        ) {
            LiveThemeMiniatureStage(theme = selectedTheme)
        }

        // Appearance Mode Selector (Follow Phone / Light / Dark)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppearanceMode.entries.forEach { mode ->
                val active = appearanceMode == mode
                Surface(
                    shape = tokens.pillShape,
                    color = if (active) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(tokens.pillShape)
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

        // Category Filter Row: All / OS / Depth / Classic
        var filterCategory by remember { mutableStateOf("all") }
        val visibleThemes = remember(filterCategory) {
            when (filterCategory) {
                "os" -> AppTheme.entries.filter { it.isOsInspired }
                "glass" -> AppTheme.entries.filter { it.isGlassEffect }
                "classic" -> AppTheme.entries.filter { !it.isGlassEffect && !it.isOsInspired }
                else -> AppTheme.entries
            }
        }
        val filterOptions = listOf(
            "all" to "All (${AppTheme.entries.size})",
            "os" to "OS",
            "glass" to "Depth",
            "classic" to "Classic"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            filterOptions.forEach { (key, label) ->
                val active = filterCategory == key
                Surface(
                    shape = tokens.pillShape,
                    color = if (active) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.68f),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(tokens.pillShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            filterCategory = key
                        }
                        .testTag("theme_filter_$key")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = if (active) MaterialTheme.colorScheme.onSecondary
                            else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Compact 2-Column Grid — shows all themes on a single screen with zero horizontal scrolling
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("theme_compact_grid"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleThemes.chunked(2).forEach { rowThemes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowThemes.forEach { theme ->
                        val isSelected = theme == selectedTheme
                        ThemeSelectorTile(
                            theme = theme,
                            isSelected = isSelected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTheme(theme)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowThemes.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveThemeMiniatureStage(theme: AppTheme) {
    val t = LocalTravelThemeTokens.current
    val cs = MaterialTheme.colorScheme

    Surface(
        shape = t.cardShape,
        color = if (t.isGlassEffect) cs.surface.copy(alpha = 0.86f) else cs.background,
        tonalElevation = t.tonalElevation,
        shadowElevation = t.shadowElevation,
        modifier = Modifier
            .fillMaxWidth()
            .border(t.borderWidth, t.borderColor, t.cardShape)
            .testTag("theme_live_preview_stage")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Theme Title & Motif Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = theme.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = cs.onBackground
                    )
                    Text(
                        text = theme.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = t.chipShape,
                    color = cs.primaryContainer,
                    modifier = Modifier.border(0.75.dp, cs.primary.copy(alpha = 0.45f), t.chipShape)
                ) {
                    Text(
                        text = t.motifBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = cs.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (t.hasGoldHairlineDividers) {
                HorizontalDivider(thickness = 0.75.dp, color = t.dividerColor)
            }

            // Miniature Flight Card
            Surface(
                shape = t.cardShape,
                color = cs.surface,
                tonalElevation = t.tonalElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(t.borderWidth, t.borderColor, t.cardShape)
            ) {
                Box {
                    Column(
                        modifier = Modifier.padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Flight,
                                    contentDescription = null,
                                    tint = t.flightAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "SQ529 · EN ROUTE",
                                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = t.flightAccent
                                )
                            }
                            Text(
                                text = "GATE B14",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                color = cs.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "BLR",
                                    style = MaterialTheme.typography.titleLarge.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = cs.onSurface
                                )
                                Text(
                                    text = "10:15 PM",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = cs.onSurfaceVariant
                                )
                            }

                            // Arc/timeline motif between airports
                            Canvas(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(16.dp)
                                    .padding(horizontal = 10.dp)
                            ) {
                                drawLine(
                                    color = t.flightAccent.copy(alpha = 0.45f),
                                    start = Offset(0f, size.height / 2f),
                                    end = Offset(size.width, size.height / 2f),
                                    strokeWidth = 2.dp.toPx(),
                                    pathEffect = if (t.hasPerforatedTicketEdge) {
                                        PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                    } else null
                                )
                                drawCircle(
                                    color = t.flightAccent,
                                    radius = if (t.hasGlowingArcs) 4.dp.toPx() else 3.dp.toPx(),
                                    center = Offset(size.width * 0.62f, size.height / 2f)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "SIN",
                                    style = MaterialTheme.typography.titleLarge.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = cs.onSurface
                                )
                                Text(
                                    text = "05:10 AM",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Solari center split line motif
                    if (t.hasCenterSplitFlaps) {
                        HorizontalDivider(
                            color = Color.Black.copy(alpha = 0.55f),
                            thickness = 1.dp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }

            // Miniature Time Zone + Currency Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Time Zone Mini Card (with Night gradient & Tabular numerals)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(t.cardShape)
                        .background(Brush.linearGradient(t.daylightGradient))
                        .border(t.borderWidth, t.borderColor, t.cardShape)
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WbSunny,
                                contentDescription = null,
                                tint = t.timeAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "TOKYO +3:30",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                color = t.timeAccent,
                                maxLines = 1
                            )
                        }
                        AnimatedContent(
                            targetState = theme,
                            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                            label = "preview_time"
                        ) {
                            Text(
                                text = "05:40:18",
                                style = MaterialTheme.typography.titleMedium.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = cs.onSurface
                            )
                        }
                    }
                }

                // Currency Mini Card (with Currency Accent & Passport Stamp / Tabular FX)
                Surface(
                    shape = t.cardShape,
                    color = cs.surface,
                    modifier = Modifier
                        .weight(1f)
                        .border(t.borderWidth, t.borderColor, t.cardShape)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CurrencyExchange,
                                contentDescription = null,
                                tint = t.currencyAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (t.hasPassportStampBadges) "STAMP · USD→INR" else "USD → INR",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                color = t.currencyAccent,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "₹85.42",
                            style = MaterialTheme.typography.titleMedium.tabular().copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = cs.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSelectorTile(
    theme: AppTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(15.dp)
    val bg = if (isSelected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)
    val borderCol = if (isSelected) theme.swatchPrimary else MaterialTheme.colorScheme.outlineVariant

    Surface(
        shape = tileShape,
        color = bg,
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(tileShape)
            .border(
                width = if (isSelected) 1.6.dp else 0.75.dp,
                color = borderCol,
                shape = tileShape
            )
            .clickable(onClick = onClick)
            .testTag("theme_option_${theme.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-3).dp)) {
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(theme.swatchBg)
                            .border(0.8.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(theme.swatchPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(theme.swatchSecondary)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = theme.shortTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        ),
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "${theme.displayName} active",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (theme.isDarkPreferred) Icons.Outlined.DarkMode else Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Text(
                text = theme.displayName,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${if (theme.isDarkPreferred) "Dark" else "Light"} · ${theme.fontSummary.substringBefore(" ·")}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    lineHeight = 11.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
