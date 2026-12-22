package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CurrencyMeta
import com.example.data.model.RateSnapshot
import com.example.data.repository.QuickPocketRepository
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.GlassCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Convert Mode: Distraction-free ColorOS 17 Liquid Glass real-time currency calculator
 * (header hidden intentionally per user request) with live sync timestamp and one-tap refresh.
 */
@Composable
fun ConvertModeScreen(
    inputText: String,
    foreignCurrency: String,
    homeCurrency: String,
    convertedHomeAmount: Double,
    unitRate: Double,
    rateSnapshot: RateSnapshot,
    isSyncing: Boolean,
    splitEnabled: Boolean,
    onKeypadTap: (String) -> Unit,
    onSwapCurrencies: () -> Unit,
    onSelectForeignCurrency: (String) -> Unit,
    onSelectHomeCurrency: (String) -> Unit,
    onRefreshRates: () -> Unit,
    onToggleSplit: (Boolean) -> Unit,
    onLogAsExpense: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var pickingForeign by remember { mutableStateOf(false) }
    var pickingHome by remember { mutableStateOf(false) }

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Minimal real-time title + refresh row (no dollar spend header)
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
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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

        Spacer(modifier = Modifier.height(8.dp))

        // Stacked glass currency cards with overlapping swap button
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
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
                            onClick = { pickingForeign = true },
                            modifier = Modifier.testTag("convert_foreign_picker")
                        ) {
                            Text(
                                text = "${foreignMeta.flag} ${foreignMeta.code} ▾",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${foreignMeta.symbol} $inputText",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    tintColor = MaterialTheme.colorScheme.primary,
                    alpha = 0.13f,
                    borderAlpha = 0.5f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            onClick = { pickingHome = true },
                            modifier = Modifier.testTag("convert_home_picker")
                        ) {
                            Text(
                                text = "${homeMeta.flag} ${homeMeta.code} ▾",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = QuickPocketRepository.formatMoney(convertedHomeAmount, homeCurrency),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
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

        Text(
            text = String.format(Locale.US, "1 %s = %.4f %s", foreignCurrency, unitRate, homeCurrency),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCard(
                shape = RoundedCornerShape(percent = 50),
                alpha = 0.08f,
                borderAlpha = 0.3f
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Split",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(checked = splitEnabled, onCheckedChange = onToggleSplit)
                }
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLogAsExpense()
                },
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("convert_log_expense_button")
            ) {
                Icon(Icons.Rounded.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.convert_log_expense))
            }
        }

        val rows = listOf(
            listOf("7", "8", "9"),
            listOf("4", "5", "6"),
            listOf("1", "2", "3"),
            listOf(".", "0", "⌫")
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 6.dp),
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
                                .height(56.dp)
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
                    .clickable { onKeypadTap("C") }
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
}
