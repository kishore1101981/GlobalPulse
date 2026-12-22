package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.CurrencyMeta
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.repository.QuickPocketRepository
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconBadge
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private data class QuickPreset(
    val label: String,
    val title: String,
    val amountInr: Double,
    val amountOther: Double,
    val category: ExpenseCategory,
    val icon: ImageVector
)

private val DefaultPresets = listOf(
    QuickPreset("Chai", "Chai & Snacks", 100.0, 5.0, ExpenseCategory.COFFEE, Icons.Rounded.Coffee),
    QuickPreset("Lunch", "Lunch", 350.0, 15.0, ExpenseCategory.FOOD, Icons.Rounded.Restaurant),
    QuickPreset("Auto", "Auto / Metro", 150.0, 8.0, ExpenseCategory.TRANSIT, Icons.Rounded.DirectionsTransit),
    QuickPreset("Dinner", "Dinner", 900.0, 25.0, ExpenseCategory.FOOD, Icons.Rounded.Fastfood)
)

/**
 * Split Mode: ColorOS 17 Liquid Glass swipeable card stack scoped to either a
 * Personal ("Self") tracker or a shared Friends group.
 */
@Composable
fun SplitModeScreen(
    expenses: List<ExpenseEntity>,
    homeCurrency: String,
    activeTrackerName: String,
    isPersonalTracker: Boolean,
    groupMembers: List<String>,
    isListeningVoice: Boolean,
    onSwipeRightSplit: (ExpenseEntity) -> Unit,
    onSwipeLeftArchive: (ExpenseEntity) -> Unit,
    onCustomizeSplit: (ExpenseEntity) -> Unit,
    onPresetTap: (String, Double, ExpenseCategory) -> Unit,
    onOpenAddDialog: () -> Unit,
    onStartVoiceLog: () -> Unit,
    onStopVoiceLog: () -> Unit,
    onLoadSampleTrip: () -> Unit,
    onOpenGroups: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val symbol = CurrencyMeta.byCode(homeCurrency).symbol
    val isInr = homeCurrency.equals("INR", ignoreCase = true)

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartVoiceLog()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Gesture guide + active tracker switcher pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "← Archive",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                onClick = onOpenGroups,
                modifier = Modifier.testTag("split_group_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersonalTracker) "$activeTrackerName · Switch"
                        else "$activeTrackerName (${groupMembers.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = if (isPersonalTracker) "Personal" else "Split →",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
            )
        }

        // Swipeable glass card stack canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (expenses.isEmpty()) {
                EmptyPocketCard(
                    trackerName = activeTrackerName,
                    isPersonal = isPersonalTracker,
                    onLoadSample = onLoadSampleTrip,
                    onAddManual = onOpenAddDialog
                )
            } else {
                val visibleCards = expenses.take(3).reversed()
                visibleCards.forEachIndexed { reversedIndex, expense ->
                    val stackIndex = (visibleCards.size - 1) - reversedIndex
                    val isTop = stackIndex == 0
                    SwipeableExpenseCard(
                        expense = expense,
                        stackIndex = stackIndex,
                        isTopCard = isTop,
                        onSwipeRight = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSwipeRightSplit(expense)
                        },
                        onSwipeLeft = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSwipeLeftArchive(expense)
                        },
                        onTapSplitDetails = { onCustomizeSplit(expense) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (expenses.size > 1) {
            val nextItem = expenses[1]
            Text(
                text = "Next: ${nextItem.title} · ${QuickPocketRepository.formatMoney(nextItem.homeAmount, nextItem.homeCurrency)} (${expenses.size} cards)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 8.dp)
            )
        }

        // One-tap preset glass chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DefaultPresets.forEach { preset ->
                val amount = if (isInr) preset.amountInr else preset.amountOther
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPresetTap(preset.title, amount, preset.category)
                    },
                    modifier = Modifier.testTag("preset_${preset.label.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = preset.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+$symbol${amount.toInt()} ${preset.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Action row: Hold-to-speak Voice Log + Manual Add
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val micBg by animateColorAsState(
                targetValue = if (isListeningVoice) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                label = "mic_bg"
            )
            val micFg by animateColorAsState(
                targetValue = if (isListeningVoice) MaterialTheme.colorScheme.onSecondary
                else MaterialTheme.colorScheme.primary,
                label = "mic_fg"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(micBg)
                    .border(
                        width = 1.dp,
                        color = if (isListeningVoice) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(percent = 50)
                    )
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onStartVoiceLog()
                                    tryAwaitRelease()
                                    onStopVoiceLog()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        )
                    }
                    .testTag("hold_to_speak_button")
                    .semantics {
                        contentDescription = "Hold to speak an expense"
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = micFg,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isListeningVoice) "Listening… release when done"
                        else stringResource(R.string.action_hold_to_speak),
                        style = MaterialTheme.typography.labelLarge,
                        color = micFg
                    )
                }
            }

            Button(
                onClick = onOpenAddDialog,
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("open_add_expense_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_add_expense))
            }
        }
    }
}

@Composable
private fun SwipeableExpenseCard(
    expense: ExpenseEntity,
    stackIndex: Int,
    isTopCard: Boolean,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    onTapSplitDetails: () -> Unit
) {
    val offsetX = remember(expense.id) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val swipeThreshold = 240f

    val cardScale = 1f - (stackIndex * 0.055f)
    val verticalOffset = (stackIndex * 16).dp
    val rotation = if (isTopCard) (offsetX.value / 28f).coerceIn(-12f, 12f) else 0f
    val progress = (offsetX.value / swipeThreshold).coerceIn(-1f, 1f)

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val cardShape = RoundedCornerShape(30.dp)
    val glassBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(
                MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
            )
        } else {
            listOf(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                MaterialTheme.colorScheme.background.copy(alpha = 0.90f)
            )
        }
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .offset {
                IntOffset(
                    x = if (isTopCard) offsetX.value.roundToInt() else 0,
                    y = verticalOffset.roundToPx()
                )
            }
            .scale(cardScale)
            .rotate(rotation)
            .clip(cardShape)
            .background(glassBrush)
            .border(
                width = 1.4.dp,
                color = when {
                    progress > 0.2f -> MaterialTheme.colorScheme.primary
                    progress < -0.2f -> MaterialTheme.colorScheme.error
                    expense.isSplit -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    else -> Color.White.copy(alpha = 0.26f)
                },
                shape = cardShape
            )
            .then(
                if (isTopCard) {
                    Modifier.pointerInput(expense.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    when {
                                        offsetX.value > swipeThreshold -> {
                                            offsetX.animateTo(900f, spring(stiffness = Spring.StiffnessMedium))
                                            onSwipeRight()
                                            offsetX.snapTo(0f)
                                        }
                                        offsetX.value < -swipeThreshold -> {
                                            offsetX.animateTo(-900f, spring(stiffness = Spring.StiffnessMedium))
                                            onSwipeLeft()
                                        }
                                        else -> offsetX.animateTo(0f, spring(dampingRatio = 0.65f))
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch { offsetX.animateTo(0f, spring(dampingRatio = 0.65f)) }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
                            }
                        )
                    }
                } else Modifier
            )
            .padding(22.dp)
            .testTag(if (isTopCard) "top_expense_card" else "stacked_expense_card")
    ) {
        if (isTopCard && abs(progress) > 0.12f) {
            val isSplitStamp = progress > 0
            Surface(
                modifier = Modifier
                    .align(if (isSplitStamp) Alignment.TopStart else Alignment.TopEnd)
                    .alpha(abs(progress).coerceIn(0f, 1f))
                    .rotate(if (isSplitStamp) -10f else 10f),
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    2.dp,
                    if (isSplitStamp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    text = stringResource(if (isSplitStamp) R.string.badge_split else R.string.badge_archive),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSplitStamp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconBadge(
                    icon = categoryIcon(expense.category),
                    contentDescription = expense.category,
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerSize = 48.dp,
                    iconSize = 24.dp
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (expense.isSplit) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f),
                    border = BorderStroke(
                        1.dp,
                        if (expense.isSplit) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = if (expense.isSplit) "SPLIT · ${expense.participants.size}" else "SOLO",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (expense.isSplit) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Column {
                Text(
                    text = QuickPocketRepository.formatMoney(expense.homeAmount, expense.homeCurrency),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!expense.originalCurrency.equals(expense.homeCurrency, ignoreCase = true)) {
                    Text(
                        text = "Original: ${QuickPocketRepository.formatMoney(expense.originalAmount, expense.originalCurrency)} ${expense.originalCurrency}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (expense.isSplit) "Paid by ${expense.paidBy} · ${expense.participants.joinToString(", ")}"
                    else "Paid by ${expense.paidBy} · Personal expense",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onSwipeLeft,
                    modifier = Modifier.testTag("card_archive_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Archive,
                        contentDescription = "Archive expense",
                        tint = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedButton(
                    onClick = onTapSplitDetails,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier.testTag("card_customize_split_button")
                ) {
                    Text("Edit split")
                }

                IconButton(
                    onClick = onSwipeRight,
                    modifier = Modifier.testTag("card_split_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Group,
                        contentDescription = "Split with group",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyPocketCard(
    trackerName: String,
    isPersonal: Boolean,
    onLoadSample: () -> Unit,
    onAddManual: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        alpha = 0.08f,
        borderAlpha = 0.34f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassIconBadge(
                icon = Icons.Rounded.Wallet,
                contentDescription = null,
                accentColor = MaterialTheme.colorScheme.primary,
                containerSize = 62.dp,
                iconSize = 30.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isPersonal) "$trackerName is clear" else "$trackerName has no bills",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap a preset below, hold the mic, or load Splitwise-style sample groups (Goa Weekend & Flatmates).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onLoadSample,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier.testTag("load_sample_trip_button")
                ) {
                    Text(stringResource(R.string.action_load_sample))
                }
                Button(
                    onClick = onAddManual,
                    shape = RoundedCornerShape(percent = 50)
                ) {
                    Text(stringResource(R.string.action_add_expense))
                }
            }
        }
    }
}

private fun categoryIcon(category: String): ImageVector = when (category) {
    ExpenseCategory.COFFEE.name -> Icons.Rounded.Coffee
    ExpenseCategory.FOOD.name -> Icons.Rounded.Restaurant
    ExpenseCategory.TRANSIT.name -> Icons.Rounded.DirectionsTransit
    ExpenseCategory.STAY.name -> Icons.Rounded.Hotel
    ExpenseCategory.SHOPPING.name -> Icons.Rounded.ShoppingBag
    else -> Icons.AutoMirrored.Rounded.ReceiptLong
}
