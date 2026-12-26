package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ConverterCategory
import com.example.data.model.CurrencyMeta
import com.example.data.model.RateSnapshot
import com.example.data.model.UnitConverterEngine
import com.example.data.repository.QuickPocketRepository
import com.example.ui.components.AutoSizeSingleLineText
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalTravelThemeTokens
import com.example.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Convert Mode: All-in-one Converter Hub (Currency, Length, Area, Volume, Weight,
 * Temperature, Speed, Pressure, Power, and Number System) with live FX & pull-to-refresh.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConvertModeScreen(
    inputText: String,
    foreignCurrency: String,
    homeCurrency: String,
    convertedHomeAmount: Double,
    unitRate: Double,
    rateSnapshot: RateSnapshot,
    isSyncing: Boolean,
    splitEnabled: Boolean = false,
    onKeypadTap: (String) -> Unit,
    onSwapCurrencies: () -> Unit,
    onSelectForeignCurrency: (String) -> Unit,
    onSelectHomeCurrency: (String) -> Unit,
    onRefreshRates: () -> Unit,
    onToggleSplit: (Boolean) -> Unit = {},
    onLogAsExpense: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val tokens = LocalTravelThemeTokens.current
    var pickingForeign by remember { mutableStateOf(false) }
    var pickingHome by remember { mutableStateOf(false) }

    var selectedCategory by rememberSaveable { mutableStateOf(ConverterCategory.CURRENCY) }
    var showConverterHub by rememberSaveable { mutableStateOf(false) }
    var unitFromId by rememberSaveable { mutableStateOf("km") }
    var unitToId by rememberSaveable { mutableStateOf("mi") }
    var unitInput by rememberSaveable { mutableStateOf("100") }

    fun openCategory(cat: ConverterCategory) {
        selectedCategory = cat
        showConverterHub = false
        if (cat != ConverterCategory.CURRENCY) {
            val pair = UnitConverterEngine.defaultPairFor(cat)
            unitFromId = pair.first
            unitToId = pair.second
            unitInput = if (cat == ConverterCategory.NUMBER_SYSTEM) "255" else "100"
        }
    }

    BackHandler(enabled = showConverterHub || selectedCategory != ConverterCategory.CURRENCY) {
        if (showConverterHub) {
            showConverterHub = false
        } else {
            showConverterHub = true
        }
    }

    if (pickingForeign) {
        CurrencyPickerDialog(
            title = "From Currency",
            selectedCode = foreignCurrency,
            onSelect = onSelectForeignCurrency,
            onDismiss = { pickingForeign = false }
        )
    }
    if (pickingHome) {
        CurrencyPickerDialog(
            title = "To Currency (Home)",
            selectedCode = homeCurrency,
            onSelect = onSelectHomeCurrency,
            onDismiss = { pickingHome = false }
        )
    }

    val foreignMeta = CurrencyMeta.byCode(foreignCurrency)
    val homeMeta = CurrencyMeta.byCode(homeCurrency)
    val updatedLabel = remember(rateSnapshot.updatedAtMillis, rateSnapshot.isLive) {
        if (rateSnapshot.updatedAtMillis > 0L) {
            val time = SimpleDateFormat("hh:mm a", Locale.US).format(Date(rateSnapshot.updatedAtMillis))
            "● Live · $time"
        } else {
            "● Tap refresh for live rate"
        }
    }

    PullToRefreshBox(
        isRefreshing = isSyncing,
        onRefresh = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onRefreshRates()
        },
        modifier = modifier.fillMaxSize()
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscapeCompact = maxWidth > maxHeight && maxHeight < 560.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 10.dp, bottom = if (isLandscapeCompact) 18.dp else 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            // Top Converter Switcher Strip: "All Converters" Hub button + Quick Category Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = tokens.pillShape,
                    color = if (showConverterHub) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(tokens.pillShape)
                        .border(
                            1.dp,
                            if (showConverterHub) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            tokens.pillShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showConverterHub = !showConverterHub
                        }
                        .testTag("converter_hub_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Apps,
                            contentDescription = "All Converters",
                            tint = if (showConverterHub) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "All Converters",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (showConverterHub) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                ConverterCategory.entries.forEach { cat ->
                    val active = !showConverterHub && selectedCategory == cat
                    Surface(
                        shape = tokens.pillShape,
                        color = if (active) tokens.currencyAccent else MaterialTheme.colorScheme.surface.copy(alpha = 0.56f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(tokens.pillShape)
                            .border(
                                0.85.dp,
                                if (active) tokens.currencyAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                tokens.pillShape
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                openCategory(cat)
                            }
                            .testTag("converter_chip_${cat.name.lowercase()}")
                    ) {
                        Text(
                            text = cat.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            val stageKey = if (showConverterHub) "HUB" else selectedCategory.name
            AnimatedContent(
                targetState = stageKey,
                transitionSpec = {
                    val enter = scaleIn(
                        initialScale = 0.94f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn(tween(190))
                    val exit = scaleOut(
                        targetScale = 0.96f,
                        animationSpec = tween(140)
                    ) + fadeOut(tween(140))
                    (enter togetherWith exit) using SizeTransform(
                        clip = false,
                        sizeAnimationSpec = { _, _ ->
                            spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        }
                    )
                },
                label = "converter_stage_morph"
            ) { stage ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            if (stage == "HUB") {
                ConverterCategoryHub(
                    activeCategory = selectedCategory,
                    onSelectCategory = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        openCategory(it)
                    }
                )
            } else if (selectedCategory != ConverterCategory.CURRENCY) {
                UnitAndBaseConverterPanel(
                    category = selectedCategory,
                    fromUnitId = unitFromId,
                    toUnitId = unitToId,
                    rawInput = unitInput,
                    onInputChange = { unitInput = it },
                    onFromUnitChange = { newFrom ->
                        unitFromId = newFrom
                        if (selectedCategory == ConverterCategory.NUMBER_SYSTEM) {
                            unitInput = "0"
                        }
                    },
                    onToUnitChange = { unitToId = it },
                    onSwapUnits = {
                        val tmp = unitFromId
                        unitFromId = unitToId
                        unitToId = tmp
                        if (selectedCategory == ConverterCategory.NUMBER_SYSTEM) {
                            unitInput = "0"
                        }
                    },
                    onBackToHub = { showConverterHub = true }
                )
            } else {
                // Live Currency Converter (existing view)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Live Currency Converter",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (rateSnapshot.isLive) "${rateSnapshot.sourceLabel} · $updatedLabel" else updatedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (rateSnapshot.isLive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRefreshRates()
                        },
                        modifier = Modifier.testTag("convert_refresh_rates_button")
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh real-time rates",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                @Composable
                fun CurrencyAmountCards() {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    tintColor = MaterialTheme.colorScheme.secondary,
                                    alpha = 0.09f,
                                    borderAlpha = 0.4f
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(percent = 50),
                                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    pickingForeign = true
                                                },
                                                modifier = Modifier.testTag("convert_foreign_picker")
                                            ) {
                                                Text(
                                                    text = "${foreignMeta.flag} ${foreignMeta.code} ▾",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                )
                                            }
                                            Text(
                                                text = foreignMeta.name + if (foreignMeta.country.isNotBlank()) " · ${foreignMeta.country}" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(start = 4.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        val formattedInput = remember(inputText) { formatCalculatorInputWithCommas(inputText) }
                                        AutoSizeSingleLineText(
                                            text = "${foreignMeta.symbol} $formattedInput",
                                            style = MaterialTheme.typography.displayMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxFontSize = 36.sp,
                                            minFontSize = 15.sp,
                                            step = 1.sp,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    tintColor = tokens.currencyAccent,
                                    alpha = 0.13f,
                                    borderAlpha = 0.5f
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(percent = 50),
                                                color = tokens.currencyAccent.copy(alpha = 0.22f),
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    pickingHome = true
                                                },
                                                modifier = Modifier.testTag("convert_home_picker")
                                            ) {
                                                Text(
                                                    text = "${homeMeta.flag} ${homeMeta.code} ▾",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = tokens.currencyAccent,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                )
                                            }
                                            Text(
                                                text = homeMeta.name + if (homeMeta.country.isNotBlank()) " · ${homeMeta.country}" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(start = 4.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        AutoSizeSingleLineText(
                                            text = QuickPocketRepository.formatMoney(convertedHomeAmount, homeCurrency),
                                            style = MaterialTheme.typography.displayMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                            color = tokens.currencyAccent,
                                            maxFontSize = 36.sp,
                                            minFontSize = 14.sp,
                                            step = 1.sp,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = tokens.currencyAccent,
                                shadowElevation = 8.dp,
                                modifier = Modifier.align(Alignment.Center)
                            ) {
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSwapCurrencies()
                                    },
                                    modifier = Modifier.testTag("convert_swap_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapVert,
                                        contentDescription = stringResource(R.string.convert_swap_desc),
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }

                        val inverseRate = if (unitRate > 0.0) 1.0 / unitRate else 0.0
                        Text(
                            text = String.format(
                                Locale.US,
                                "1 %s = %.4f %s  ·  1 %s = %.4f %s",
                                foreignCurrency, unitRate, homeCurrency,
                                homeCurrency, inverseRate, foreignCurrency
                            ),
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(vertical = 2.dp)
                        )
                    }
                }

                @Composable
                fun NumericKeypadBlock() {
                    val rows = listOf(
                        listOf("7", "8", "9"),
                        listOf("4", "5", "6"),
                        listOf("1", "2", "3"),
                        listOf(".", "0", "⌫")
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { key ->
                                    GlassCard(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(if (isLandscapeCompact) 48.dp else 54.dp)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onKeypadTap(key)
                                            }
                                            .testTag("calc_key_${if (key == "⌫") "back" else key}"),
                                        shape = RoundedCornerShape(percent = 50),
                                        tintColor = if (key == "⌫") MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.tertiary,
                                        alpha = if (key == "⌫") 0.14f else 0.08f,
                                        borderAlpha = 0.28f
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (key == "⌫") {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                                    contentDescription = "Backspace",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = key,
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onKeypadTap("C")
                                }
                                .testTag("calc_key_clear"),
                            shape = RoundedCornerShape(percent = 50),
                            alpha = 0.06f,
                            borderAlpha = 0.22f
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Clear",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (isLandscapeCompact) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(0.48f)) {
                            CurrencyAmountCards()
                        }
                        Box(modifier = Modifier.weight(0.52f)) {
                            NumericKeypadBlock()
                        }
                    }
                } else {
                    CurrencyAmountCards()
                    NumericKeypadBlock()
                }

                // Detailed FX breakdown, markup estimator, quick table, multi-currency compare & banknote facts
                val parsedInput = remember(inputText) { inputText.toDoubleOrNull() ?: 0.0 }
                com.example.ui.components.CurrencyDetailsPanel(
                    foreignMeta = foreignMeta,
                    homeMeta = homeMeta,
                    inputAmount = parsedInput,
                    convertedHomeAmount = convertedHomeAmount,
                    unitRate = unitRate,
                    rateSnapshot = rateSnapshot,
                    onSelectHomeCurrency = onSelectHomeCurrency
                )
            }
            }
            }
            }
        }
    }
}

private fun formatCalculatorInputWithCommas(raw: String): String {
    if (raw.isEmpty()) return "0"
    val parts = raw.split(".", limit = 2)
    val intPart = parts[0]
    val formattedInt = intPart
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    return if (parts.size == 2) "$formattedInt.${parts[1]}" else formattedInt
}
