package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyMeta
import com.example.data.model.RateSnapshot
import com.example.data.repository.QuickPocketRepository
import com.example.ui.theme.LocalTravelThemeTokens
import com.example.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Rich currency conversion details panel: inverse rate, FX markup/card fee estimator,
 * quick reference table, multi-currency comparison, and full currency facts.
 */
@Composable
fun CurrencyDetailsPanel(
    foreignMeta: CurrencyMeta,
    homeMeta: CurrencyMeta,
    inputAmount: Double,
    convertedHomeAmount: Double,
    unitRate: Double,
    rateSnapshot: RateSnapshot,
    onSelectHomeCurrency: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val tokens = LocalTravelThemeTokens.current
    var feePercent by remember { mutableDoubleStateOf(0.0) }
    val feeOptions = remember { listOf(0.0, 1.5, 2.5, 3.5) }

    val safeAmount = if (inputAmount > 0.0) inputAmount else 1.0
    val safeConverted = if (inputAmount > 0.0) convertedHomeAmount else unitRate
    val inverseRate = if (unitRate > 0.0) 1.0 / unitRate else 0.0
    val feeCostHome = safeConverted * (feePercent / 100.0)
    val totalWithFeeHome = safeConverted + feeCostHome

    val timestampLabel = remember(rateSnapshot.updatedAtMillis, rateSnapshot.isLive, rateSnapshot.sourceLabel) {
        if (rateSnapshot.updatedAtMillis > 0L) {
            val formatted = SimpleDateFormat("MMM dd, hh:mm a", Locale.US).format(Date(rateSnapshot.updatedAtMillis))
            "${rateSnapshot.sourceLabel} · $formatted"
        } else {
            "Offline cached rates"
        }
    }

    val compareCodes = remember(foreignMeta.code, homeMeta.code) {
        listOf("USD", "EUR", "GBP", "AED", "SGD", "JPY", "INR", "THB")
            .filterNot { it.equals(foreignMeta.code, true) || it.equals(homeMeta.code, true) }
            .take(5)
    }

    val foreignPerUsd = rateSnapshot.ratesFromUsd[foreignMeta.code.uppercase()] ?: foreignMeta.defaultUsdRate
    val quickAmounts = remember { listOf(1, 5, 10, 50, 100, 500, 1000) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Rate Summary & Card FX Fee Estimator
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            tintColor = MaterialTheme.colorScheme.primary,
            alpha = 0.07f,
            borderAlpha = 0.30f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CompareArrows,
                        contentDescription = null,
                        tint = tokens.currencyAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Rate Breakdown",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                DetailStatRow(
                    label = "Mid-market rate",
                    value = String.format(Locale.US, "1 %s = %.4f %s", foreignMeta.code, unitRate, homeMeta.code)
                )
                DetailStatRow(
                    label = "Inverse rate",
                    value = String.format(Locale.US, "1 %s = %.4f %s", homeMeta.code, inverseRate, foreignMeta.code)
                )
                DetailStatRow(
                    label = "Data source",
                    value = timestampLabel
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CreditCard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Card / Bank FX Markup Estimator",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    feeOptions.forEach { pct ->
                        val active = feePercent == pct
                        val label = if (pct == 0.0) "0% (No fee)" else String.format(Locale.US, "+%.1f%%", pct)
                        Surface(
                            shape = tokens.pillShape,
                            color = if (active) tokens.currencyAccent else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(tokens.pillShape)
                                .border(
                                    1.dp,
                                    if (active) tokens.currencyAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                    tokens.pillShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    feePercent = pct
                                }
                                .testTag("currency_fee_chip_${pct.toString().replace('.', '_')}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                DetailStatRow(
                    label = String.format(Locale.US, "For %.2f %s + %.1f%% markup", safeAmount, foreignMeta.code, feePercent),
                    value = QuickPocketRepository.formatMoney(totalWithFeeHome, homeMeta.code),
                    highlight = feePercent > 0.0
                )
                if (feePercent > 0.0) {
                    Text(
                        text = "Estimated bank fee: ${QuickPocketRepository.formatMoney(feeCostHome, homeMeta.code)}",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Quick Conversion Reference Table
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            tintColor = MaterialTheme.colorScheme.secondary,
            alpha = 0.06f,
            borderAlpha = 0.28f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Payments,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Quick Reference (${foreignMeta.code} → ${homeMeta.code})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                quickAmounts.forEachIndexed { idx, amt ->
                    val converted = amt * unitRate
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${foreignMeta.symbol} $amt ${foreignMeta.code}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = QuickPocketRepository.formatMoney(converted, homeMeta.code),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold).tabular(),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (idx < quickAmounts.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f))
                    }
                }
            }
        }

        // 3. Multi-Currency Live Comparison
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            tintColor = MaterialTheme.colorScheme.tertiary,
            alpha = 0.06f,
            borderAlpha = 0.26f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.2f %s in Other Currencies", safeAmount, foreignMeta.code),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                compareCodes.forEach { code ->
                    val meta = CurrencyMeta.byCode(code)
                    val targetPerUsd = rateSnapshot.ratesFromUsd[code] ?: meta.defaultUsdRate
                    val valueInTarget = if (foreignPerUsd > 0.0) safeAmount * (targetPerUsd / foreignPerUsd) else 0.0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectHomeCurrency(code)
                            }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("currency_compare_${code.lowercase(Locale.ROOT)}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = meta.flag, style = MaterialTheme.typography.bodyMedium)
                            Column {
                                Text(
                                    text = "${meta.code} · ${meta.name}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (meta.country.isNotBlank()) {
                                    Text(
                                        text = meta.country,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = QuickPocketRepository.formatMoney(valueInTarget, code),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold).tabular(),
                            color = tokens.currencyAccent
                        )
                    }
                }
                Text(
                    text = "Tap any currency above to set it as your target currency.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 4. Currency Facts & Banknote Guide (From & To)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            tintColor = MaterialTheme.colorScheme.primary,
            alpha = 0.05f,
            borderAlpha = 0.25f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Currency Facts & Notes Guide",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                CurrencyFactCard(meta = foreignMeta, roleLabel = "FROM")
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                CurrencyFactCard(meta = homeMeta, roleLabel = "TO")
            }
        }
    }
}

@Composable
private fun DetailStatRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold
            ).tabular(),
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun CurrencyFactCard(
    meta: CurrencyMeta,
    roleLabel: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${meta.flag}  ${meta.name} (${meta.code})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        if (meta.country.isNotBlank()) {
            Text(
                text = "Region: ${meta.country}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (meta.centralBank.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountBalance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = meta.centralBank,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = "Subunit: ${meta.subunit}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (meta.commonNotes.isNotBlank()) {
            Text(
                text = "Common notes: ${meta.commonNotes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
