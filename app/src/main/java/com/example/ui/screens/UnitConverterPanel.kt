package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.rounded.SwapVert
import com.example.ui.components.AnimatedRightAlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConverterCategory
import com.example.data.model.UnitConverterEngine
import com.example.data.model.UnitOption
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalTravelThemeTokens
import com.example.ui.theme.tabular

/**
 * Grouped Converter Directory Hub matching the 4-group layout:
 * 1) Currency
 * 2) Length, Area, Volume, Weight
 * 3) Temperature, Speed, Pressure, Power
 * 4) Number system (Binary, Octal, Decimal, Hexadecimal)
 */
@Composable
fun ConverterCategoryHub(
    activeCategory: ConverterCategory,
    onSelectCategory: (ConverterCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTravelThemeTokens.current
    val haptic = LocalHapticFeedback.current
    val grouped = remember { ConverterCategory.entries.groupBy { it.groupIndex }.toSortedMap() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("converter_category_hub"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        grouped.values.forEach { itemsInGroup ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = tokens.cardShape,
                tintColor = tokens.currencyAccent,
                alpha = 0.09f,
                borderAlpha = 0.34f
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    itemsInGroup.forEachIndexed { idx, category ->
                        val isSelected = category == activeCategory
                        val (icon, tint) = categoryVisuals(category, tokens.currencyAccent)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectCategory(category)
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("converter_hub_item_${category.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = tint.copy(alpha = if (isSelected) 0.28f else 0.16f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = category.title,
                                        tint = tint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (category.subtitle != null) {
                                    Text(
                                        text = category.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open ${category.title}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (idx < itemsInGroup.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                modifier = Modifier.padding(start = 68.dp, end = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Unit & Number System Calculator supporting Length, Area, Volume, Weight,
 * Temperature, Speed, Pressure, Power, and Number System (BIN/OCT/DEC/HEX with A-F keys).
 */
@Composable
fun UnitAndBaseConverterPanel(
    category: ConverterCategory,
    fromUnitId: String,
    toUnitId: String,
    rawInput: String,
    onInputChange: (String) -> Unit,
    onFromUnitChange: (String) -> Unit,
    onToUnitChange: (String) -> Unit,
    onSwapUnits: () -> Unit,
    onBackToHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val tokens = LocalTravelThemeTokens.current
    val units = remember(category) { UnitConverterEngine.unitsFor(category) }
    val fromUnit = units.firstOrNull { it.id == fromUnitId } ?: units.first()
    val toUnit = units.firstOrNull { it.id == toUnitId } ?: units.last()

    var pickingFrom by remember { mutableStateOf(false) }
    var pickingTo by remember { mutableStateOf(false) }

    if (pickingFrom) {
        UnitSelectionDialog(
            title = "From ${category.title} Unit",
            units = units,
            selectedId = fromUnit.id,
            onSelect = {
                onFromUnitChange(it)
                pickingFrom = false
            },
            onDismiss = { pickingFrom = false }
        )
    }
    if (pickingTo) {
        UnitSelectionDialog(
            title = "To ${category.title} Unit",
            units = units,
            selectedId = toUnit.id,
            onSelect = {
                onToUnitChange(it)
                pickingTo = false
            },
            onDismiss = { pickingTo = false }
        )
    }

    val outputText = remember(category, fromUnit.id, toUnit.id, rawInput) {
        UnitConverterEngine.convert(category, fromUnit.id, toUnit.id, rawInput)
    }
    val formulaHint = remember(category, fromUnit.id, toUnit.id) {
        UnitConverterEngine.unitFormulaHint(category, fromUnit.id, toUnit.id)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header with Back to All Converters
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBackToHub()
                    },
                    modifier = Modifier.testTag("unit_back_to_hub_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "All Converters",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Text(
                        text = "${category.title} Converter",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${fromUnit.label} → ${toUnit.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Dual stacked glass cards with centered swap button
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
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pickingFrom = true
                            },
                            modifier = Modifier.testTag("unit_from_picker")
                        ) {
                            Text(
                                text = "${fromUnit.symbol} ▾",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = rawInput,
                            style = MaterialTheme.typography.headlineMedium.tabular().copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = tokens.currencyAccent.copy(alpha = 0.20f),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pickingTo = true
                            },
                            modifier = Modifier.testTag("unit_to_picker")
                        ) {
                            Text(
                                text = "${toUnit.symbol} ▾",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.currencyAccent,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = outputText,
                            style = MaterialTheme.typography.headlineMedium.tabular().copy(fontWeight = FontWeight.Bold),
                            color = tokens.currencyAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                        onSwapUnits()
                    },
                    modifier = Modifier.testTag("unit_swap_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Swap units",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        if (formulaHint.isNotBlank()) {
            Text(
                text = formulaHint,
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        // Hex row for Number System mode
        if (category == ConverterCategory.NUMBER_SYSTEM) {
            val hexKeys = listOf("A", "B", "C", "D", "E", "F")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                hexKeys.forEach { hexKey ->
                    val enabled = UnitConverterEngine.isValidInputCharForBase(hexKey, fromUnit.radix)
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable(enabled = enabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val next = if (rawInput == "0") hexKey else (rawInput + hexKey).take(16)
                                onInputChange(next)
                            },
                        shape = RoundedCornerShape(14.dp),
                        tintColor = MaterialTheme.colorScheme.primary,
                        alpha = if (enabled) 0.16f else 0.04f,
                        borderAlpha = if (enabled) 0.38f else 0.12f
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = hexKey,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (enabled) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                        }
                    }
                }
            }
        }

        val leftBottomKey = when (category) {
            ConverterCategory.TEMPERATURE -> "±"
            ConverterCategory.NUMBER_SYSTEM -> "CLR"
            else -> "."
        }
        val rows = listOf(
            listOf("7", "8", "9"),
            listOf("4", "5", "6"),
            listOf("1", "2", "3"),
            listOf(leftBottomKey, "0", "⌫")
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val enabled = when {
                            key == "⌫" || key == "CLR" || key == "±" || key == "." -> true
                            category == ConverterCategory.NUMBER_SYSTEM ->
                                UnitConverterEngine.isValidInputCharForBase(key, fromUnit.radix)
                            else -> true
                        }
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clickable(enabled = enabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val updated = when (key) {
                                        "CLR" -> "0"
                                        "⌫" -> if (rawInput.length <= 1 || (rawInput.startsWith("-") && rawInput.length == 2)) "0" else rawInput.dropLast(1)
                                        "±" -> if (rawInput == "0") "0" else if (rawInput.startsWith("-")) rawInput.drop(1) else "-$rawInput"
                                        "." -> if (rawInput.contains(".")) rawInput else "$rawInput."
                                        else -> if (rawInput == "0") key else (rawInput + key).take(16)
                                    }
                                    onInputChange(updated)
                                },
                            shape = RoundedCornerShape(percent = 50),
                            tintColor = if (key == "⌫") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                            alpha = if (!enabled) 0.03f else if (key == "⌫") 0.14f else 0.08f,
                            borderAlpha = if (enabled) 0.28f else 0.10f
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
                                        color = if (enabled) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (category != ConverterCategory.NUMBER_SYSTEM) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onInputChange("0")
                        },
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
}

@Composable
private fun UnitSelectionDialog(
    title: String,
    units: List<UnitOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedRightAlertDialog(
        onDismiss = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                units.forEach { unit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(unit.id) }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = unit.id == selectedId,
                            onClick = { onSelect(unit.id) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${unit.label} (${unit.symbol})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = { requestDismiss ->
            TextButton(onClick = requestDismiss) {
                Text("Close")
            }
        }
    )
}

private fun categoryVisuals(
    category: ConverterCategory,
    currencyAccent: Color
): Pair<ImageVector, Color> = when (category) {
    ConverterCategory.CURRENCY -> Icons.Outlined.CurrencyExchange to currencyAccent
    ConverterCategory.LENGTH -> Icons.Outlined.Straighten to Color(0xFF10B981)
    ConverterCategory.AREA -> Icons.Outlined.AspectRatio to Color(0xFF10B981)
    ConverterCategory.VOLUME -> Icons.Outlined.ViewInAr to Color(0xFF10B981)
    ConverterCategory.WEIGHT -> Icons.Outlined.FitnessCenter to Color(0xFF10B981)
    ConverterCategory.TEMPERATURE -> Icons.Outlined.Thermostat to Color(0xFFF59E0B)
    ConverterCategory.SPEED -> Icons.Outlined.Speed to Color(0xFFF59E0B)
    ConverterCategory.PRESSURE -> Icons.Outlined.Timer to Color(0xFFF59E0B)
    ConverterCategory.POWER -> Icons.Outlined.Bolt to Color(0xFFF59E0B)
    ConverterCategory.NUMBER_SYSTEM -> Icons.Outlined.Code to Color(0xFF38BDF8)
}
