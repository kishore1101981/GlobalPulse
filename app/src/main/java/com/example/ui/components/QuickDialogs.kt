package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.CurrencyMeta
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.LanguageOption
import com.example.data.model.RateSnapshot
import com.example.ui.theme.AppThemeOption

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
 * Rich Settings & App Guide dialog opened from the top status pill.
 * Shows currency preferences, live version & update checker, all Local Group galaxy themes,
 * month-end report instructions, key features at a glance, and privacy details.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurrencySettingsDialog(
    homeCurrency: String,
    foreignCurrency: String,
    rateSnapshot: RateSnapshot,
    selectedTheme: AppThemeOption = AppThemeOption.SAPPHIRE,
    appearanceMode: com.example.ui.theme.AppearanceMode = com.example.ui.theme.AppearanceMode.SYSTEM,
    secretUnlocked: Boolean = false,
    groupsCount: Int = 1,
    totalExpensesCount: Int = 0,
    monthEndAutoEnabled: Boolean = true,
    nextMonthEndLabel: String = "",
    isCheckingUpdates: Boolean = false,
    onSelectHome: (String) -> Unit,
    onSelectForeign: (String) -> Unit,
    onSelectTheme: (AppThemeOption) -> Unit = {},
    onSelectAppearanceMode: (com.example.ui.theme.AppearanceMode) -> Unit = {},
    onCheckUpdates: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var pickHome by remember { mutableStateOf(false) }
    var pickForeign by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(selectedTheme.category) }
    val dialogContext = androidx.compose.ui.platform.LocalContext.current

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

    val availableThemes = remember(secretUnlocked) {
        if (secretUnlocked) AppThemeOption.entries
        else AppThemeOption.entries.filterNot { it.isSecret }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Settings & Themes", style = MaterialTheme.typography.titleLarge)
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Theme & Wallpaper section right at the top of Settings
                val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
                val previewLight = when (appearanceMode) {
                    com.example.ui.theme.AppearanceMode.SYSTEM -> !isSystemDark
                    com.example.ui.theme.AppearanceMode.LIGHT -> true
                    com.example.ui.theme.AppearanceMode.DARK -> false
                }
                val previewWallpaperRes = remember(selectedTheme, previewLight) {
                    themeBackdropDrawableRes(selectedTheme, previewLight)
                }

                Text(
                    text = "Theme & Wallpaper",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                // Live wallpaper preview card so users instantly see the backend wallpaper!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = 1.dp,
                            color = selectedTheme.swatchPrimary.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .testTag("settings_wallpaper_preview")
                ) {
                    Image(
                        painter = painterResource(id = previewWallpaperRes),
                        contentDescription = "Active wallpaper for ${selectedTheme.displayName}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(112.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = selectedTheme.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = selectedTheme.subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White.copy(alpha = 0.80f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = selectedTheme.swatchPrimary.copy(alpha = 0.28f),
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
                                    fontSize = 9.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Default Appearance Mode: Follow Phone / Light / Dark
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.example.ui.theme.AppearanceMode.entries.forEach { mode ->
                        val active = appearanceMode == mode
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { onSelectAppearanceMode(mode) }
                                .testTag("appearance_mode_${mode.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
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

                // Theme Pack Categories (Glass / Heroes / Anime / Hypercars)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.example.ui.theme.ThemePackCategory.entries.forEach { cat ->
                        val catActive = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (catActive) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { selectedCategory = cat }
                                .testTag("theme_category_${cat.name.lowercase()}")
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (catActive) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (catActive) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                val categoryThemes = availableThemes.filter { it.category == selectedCategory }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categoryThemes.forEach { option ->
                        val active = option == selectedTheme
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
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
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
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
                                        fontSize = 11.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // App Identity, Live Alerts & Updates
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "WorldPulse v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (com.example.update.FlightLiveAlertNotifier.supportsNativeLiveUpdates()) {
                                "Live Alerts: Supported on this Android version (tap Pin Live on any flight)."
                            } else {
                                "Live Alerts: Ongoing flight notification fallback active on this Android version."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = onCheckUpdates,
                            enabled = !isCheckingUpdates,
                            shape = RoundedCornerShape(percent = 50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_check_updates_button")
                        ) {
                            if (isCheckingUpdates) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Checking…")
                            } else {
                                Text("Check for updates")
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Currencies & FX Cache
                Text(
                    text = "Currencies & Exchange Rates",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                val homeMeta = CurrencyMeta.byCode(homeCurrency)
                val foreignMeta = CurrencyMeta.byCode(foreignCurrency)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pickHome = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pickForeign = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                    text = "Rate source: ${rateSnapshot.sourceLabel} · " +
                        if (rateSnapshot.isLive) "Cached offline." else "Using offline defaults.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Features at a Glance
                Text(
                    text = "WorldPulse Features",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                val features = listOf(
                    "Live Flights radar with GPS airport detection & Pin Live alerts",
                    "World Time converter with automatic local timezone detection",
                    "Live & offline currency converter (13 currencies)",
                    "On-device translator (${LanguageOption.supported.size} languages with voice)",
                    "Camera & Photo Picker text/menu scanner (unbundled OCR)",
                    "Full-bleed theme wallpapers (Glass, Heroes, Anime & Hypercars)"
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    features.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "Original wallpaper art & palettes inspired by cinema heroes, anime skies, and GT3/hyper sports cars. Offline-first local storage with no ads or tracking.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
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
