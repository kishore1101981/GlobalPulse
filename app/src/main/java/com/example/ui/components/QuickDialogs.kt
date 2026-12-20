package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyMeta
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.LanguageOption
import com.example.data.model.RateSnapshot

/**
 * Dialog for picking a currency code from the supported offline-cached table.
 */
@Composable
fun CurrencyPickerDialog(
    title: String,
    selectedCode: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(CurrencyMeta.supported) { meta ->
                    val isSelected = meta.code.equals(selectedCode, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(meta.code)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${meta.flag}  ${meta.code} — ${meta.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = meta.symbol,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

/**
 * Dialog for picking a translation language supported by ML Kit On-Device Translation.
 */
@Composable
fun LanguagePickerDialog(
    title: String,
    selectedCode: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(LanguageOption.supported) { lang ->
                    val isSelected = lang.code.equals(selectedCode, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(lang.code)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lang.shortCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

/**
 * Quick currency & rate cache settings dialog opened from the top status pill.
 */
@Composable
fun CurrencySettingsDialog(
    homeCurrency: String,
    foreignCurrency: String,
    rateSnapshot: RateSnapshot,
    onSelectHome: (String) -> Unit,
    onSelectForeign: (String) -> Unit,
    onDismiss: () -> Unit
) {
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Currencies & Cache", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val homeMeta = CurrencyMeta.byCode(homeCurrency)
                val foreignMeta = CurrencyMeta.byCode(foreignCurrency)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pickHome = true }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Home Currency", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${homeMeta.flag} ${homeMeta.code}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pickForeign = true }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Travel Currency", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${foreignMeta.flag} ${foreignMeta.code}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                Text(
                    text = "Rate source: ${rateSnapshot.sourceLabel}\n" +
                        if (rateSnapshot.isLive) "Cached locally for offline fallback."
                        else "Using built-in offline defaults until online.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}

/**
 * Dialog for manually logging an expense with optional foreign currency and group split.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddExpenseDialog(
    homeCurrency: String,
    foreignCurrency: String,
    groupMembers: List<String>,
    onAdd: (title: String, amount: Double, currency: String, category: ExpenseCategory, paidBy: String, split: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var useForeign by remember { mutableStateOf(false) }
    var splitWithGroup by remember { mutableStateOf(true) }
    var category by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var paidBy by remember { mutableStateOf(groupMembers.firstOrNull() ?: "You") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Quick Add Expense", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Description") },
                    placeholder = { Text("e.g., Street tacos") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_expense_title_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (${if (useForeign) foreignCurrency else homeCurrency})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_expense_amount_input")
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !useForeign,
                        onClick = { useForeign = false },
                        label = { Text(homeCurrency) }
                    )
                    FilterChip(
                        selected = useForeign,
                        onClick = { useForeign = true },
                        label = { Text(foreignCurrency) }
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExpenseCategory.entries.take(4).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Split with group (${groupMembers.size})")
                    Switch(checked = splitWithGroup, onCheckedChange = { splitWithGroup = it })
                }
                if (splitWithGroup && groupMembers.size > 1) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        groupMembers.forEach { member ->
                            FilterChip(
                                selected = paidBy == member,
                                onClick = { paidBy = member },
                                label = { Text("Paid: $member") }
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (amount > 0.0) {
                        onAdd(
                            title.ifBlank { category.label },
                            amount,
                            if (useForeign) foreignCurrency else homeCurrency,
                            category,
                            paidBy,
                            splitWithGroup
                        )
                    }
                },
                modifier = Modifier.testTag("confirm_add_expense_button")
            ) {
                Text("Save")
            }
        }
    )
}

/**
 * Dialog letting the user customize exactly who shares a specific expense.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SplitPickerDialog(
    expense: ExpenseEntity,
    allMembers: List<String>,
    onConfirm: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val selected = remember(expense.id) {
        mutableStateListOf<String>().apply {
            val existing = expense.participants
            addAll(if (existing.isNotEmpty()) existing else allMembers)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Split \"${expense.title}\"", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text(
                    text = "Select who shares this expense:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    allMembers.forEach { member ->
                        val checked = selected.contains(member)
                        FilterChip(
                            selected = checked,
                            onClick = {
                                if (checked) selected.remove(member) else selected.add(member)
                            },
                            label = { Text(member) }
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selected.toList()) }) { Text("Apply Split") }
        }
    )
}
