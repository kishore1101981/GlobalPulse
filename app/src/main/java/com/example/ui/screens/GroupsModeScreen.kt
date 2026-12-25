package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TableChart
import com.example.ui.components.AnimatedRightAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.CurrencyMeta
import com.example.data.model.GroupEntity
import com.example.data.model.GroupInviteCodec
import com.example.data.model.MemberContactCodec
import com.example.data.repository.QuickPocketRepository
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.GlassCard
import kotlin.math.abs

/**
 * Groups Tab inspired by Splitwise, Settle Up, and Wexpense.
 * Manage multiple Personal ("Self") trackers and shared Friends groups,
 * create new trackers, or join a friend's group using an invite code / QR payload.
 */
@Composable
fun GroupsModeScreen(
    groups: List<GroupEntity>,
    activeGroupId: Long,
    activeTrackerName: String,
    homeCurrency: String,
    monthEndAutoEnabled: Boolean,
    nextMonthEndLabel: String,
    balanceForGroup: (GroupEntity) -> Double,
    totalSpendForGroup: (Long) -> Double,
    expenseCountForGroup: (Long) -> Int,
    onSelectGroup: (Long) -> Unit,
    onOpenSplit: () -> Unit,
    onOpenCreateGroup: () -> Unit,
    onOpenJoinGroup: () -> Unit,
    onOpenSettlement: (Long) -> Unit,
    onDeleteGroup: (GroupEntity) -> Unit,
    onLoadSampleGroups: () -> Unit,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    onToggleMonthEnd: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> onToggleMonthEnd(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Action header: Create Tracker / Join Group
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenCreateGroup,
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("create_group_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Tracker")
            }

            OutlinedButton(
                onClick = onOpenJoinGroup,
                shape = RoundedCornerShape(percent = 50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("join_group_button")
            ) {
                Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Join Group")
            }
        }

        // Scrollable Home feed: Groups first, followed by Split shortcut and Month-End report
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(groups, key = { it.id }) { group ->
                val isSelected = group.id == activeGroupId
                val total = totalSpendForGroup(group.id)
                val count = expenseCountForGroup(group.id)
                val myBalance = balanceForGroup(group)

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectGroup(group.id) }
                        .testTag("group_card_${group.id}"),
                    tintColor = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.tertiary,
                    alpha = if (isSelected) 0.14f else 0.07f,
                    borderAlpha = if (isSelected) 0.65f else 0.25f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = if (group.isPersonal) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Box(
                                        modifier = Modifier.size(46.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = group.emoji, fontSize = 22.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = group.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isSelected) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    text = "ACTIVE",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (group.isPersonal) "Self tracker · $count expenses"
                                        else "${group.members.size} friends · Code ${group.joinCode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = QuickPocketRepository.formatMoney(total, homeCurrency),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        group.isPersonal -> "Solo spend"
                                        myBalance > 0.5 -> "Owed ${QuickPocketRepository.formatMoney(myBalance, homeCurrency)}"
                                        myBalance < -0.5 -> "Owe ${QuickPocketRepository.formatMoney(abs(myBalance), homeCurrency)}"
                                        else -> "Settled up"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        group.isPersonal -> MaterialTheme.colorScheme.onSurfaceVariant
                                        myBalance > 0.5 -> MaterialTheme.colorScheme.primary
                                        myBalance < -0.5 -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.tertiary
                                    }
                                )
                            }
                        }

                        // Compact actions row (48dp touch targets)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (group.isPersonal) "Personal" else group.members.joinToString(", "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!group.isPersonal) {
                                    IconButton(
                                        onClick = {
                                            val joinLink = GroupInviteCodec.buildJoinLink(group)
                                            val shareText = "Join my WorldPulse group \"${group.name}\"!\n" +
                                                "Tap this link to join:\n$joinLink\n\n" +
                                                "Or enter code ${group.joinCode} inside WorldPulse → Groups → Join."
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Join Group Link"))
                                        },
                                        modifier = Modifier.testTag("share_join_link_${group.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Share join link for ${group.name}",
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                    IconButton(onClick = { onOpenSettlement(group.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.QrCode2,
                                            contentDescription = "Settle ${group.name}",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                if (groups.size > 1) {
                                    IconButton(onClick = { onDeleteGroup(group) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete ${group.name}",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Helpful reference card for Splitwise/Settle Up/Wexpense examples
            if (groups.size <= 1) {
                item(key = "sample_groups_card") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        alpha = 0.05f,
                        borderAlpha = 0.22f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Need inspiration?",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Load Splitwise-style sample trackers like Goa Weekend & Flatmates in ${homeCurrency}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onLoadSampleGroups,
                                shape = RoundedCornerShape(percent = 50),
                                modifier = Modifier.testTag("load_sample_groups_button")
                            ) {
                                Text("Load Example Groups")
                            }
                        }
                    }
                }
            }

            // Quick Split entry card directly following Groups on the Home page
            item(key = "quick_split_follow_card") {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenSplit)
                        .testTag("home_open_split_card"),
                    tintColor = MaterialTheme.colorScheme.secondary,
                    alpha = 0.10f,
                    borderAlpha = 0.36f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Style,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Split · $activeTrackerName",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Swipe expenses, add quick bills & settle up",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onOpenSplit,
                            shape = RoundedCornerShape(percent = 50),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_open_split_button")
                        ) {
                            Text("Split")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Split",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Month-End 11:59 PM Auto-Report card tucked cleanly at the bottom
            item(key = "month_end_report_card") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    tintColor = MaterialTheme.colorScheme.primary,
                    alpha = 0.08f,
                    borderAlpha = 0.28f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Month-End 11:59 PM Auto-Report",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (monthEndAutoEnabled) "Next: $nextMonthEndLabel · Email & WhatsApp ready"
                                        else "Paused — turn on for month-end alert",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = monthEndAutoEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (!granted) {
                                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            return@Switch
                                        }
                                    }
                                    onToggleMonthEnd(enable)
                                },
                                modifier = Modifier.testTag("groups_month_end_switch")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onExportPdf,
                                shape = RoundedCornerShape(percent = 50),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("groups_export_pdf_button")
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export PDF")
                            }
                            OutlinedButton(
                                onClick = onExportExcel,
                                shape = RoundedCornerShape(percent = 50),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("groups_export_excel_button")
                            ) {
                                Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export Excel")
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dialog to create either a Personal ("Self") tracker or a Friends Group tracker.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateGroupDialog(
    defaultCurrency: String,
    onCreate: (name: String, emoji: String, isPersonal: Boolean, currency: String, membersCsv: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isPersonal by remember { mutableStateOf(false) }
    var emoji by remember { mutableStateOf("🏖️") }
    var currency by remember { mutableStateOf(defaultCurrency) }
    var membersInput by remember { mutableStateOf("Aarav, Priya") }
    var pickingCurrency by remember { mutableStateOf(false) }

    val presets = listOf("🏖️", "🏠", "✈️", "🍔", "🎉", "💼", "🛒", "👤")

    if (pickingCurrency) {
        CurrencyPickerDialog(
            title = "Tracker Currency",
            selectedCode = currency,
            onSelect = { currency = it },
            onDismiss = { pickingCurrency = false }
        )
    }

    AnimatedRightAlertDialog(
        onDismiss = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("New Expense Tracker", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Personal (Self only)")
                    }
                    Switch(
                        checked = isPersonal,
                        onCheckedChange = {
                            isPersonal = it
                            if (it) emoji = "👤" else if (emoji == "👤") emoji = "🏖️"
                        }
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isPersonal) "Tracker name" else "Group name") },
                    placeholder = { Text(if (isPersonal) "e.g., Daily Self Spend" else "e.g., Goa Weekend") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_group_name_input")
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { icon ->
                        FilterChip(
                            selected = emoji == icon,
                            onClick = { emoji = icon },
                            label = { Text(icon, fontSize = 16.sp) }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pickingCurrency = true }
                ) {
                    val meta = CurrencyMeta.byCode(currency)
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Currency", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${meta.flag} ${meta.code} (${meta.symbol})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (!isPersonal) {
                    OutlinedTextField(
                        value = membersInput,
                        onValueChange = { membersInput = it },
                        label = { Text("Friends (comma-separated)") },
                        placeholder = { Text("Aarav, Priya, Rohan") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_group_members_input")
                    )
                }
            }
        },
        dismissButton = { requestDismiss ->
            TextButton(onClick = requestDismiss) { Text("Cancel") }
        },
        confirmButton = { requestDismiss ->
            Button(
                onClick = {
                    onCreate(
                        name.ifBlank { if (isPersonal) "Personal Tracker" else "Friends Trip" },
                        emoji,
                        isPersonal,
                        currency,
                        membersInput
                    )
                    requestDismiss()
                },
                modifier = Modifier.testTag("confirm_create_group_button")
            ) {
                Text("Create")
            }
        }
    )
}

/**
 * Dialog letting users join a shared group by entering an invite code (e.g. QP-GOA4)
 * or pasting a friend's full offline invite payload, with MANDATORY Email & WhatsApp number
 * for month-end PDF/Excel statements.
 */
@Composable
fun JoinGroupDialog(
    initialInput: String = "",
    onJoin: (inviteInput: String, memberName: String, email: String, whatsapp: String) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember(initialInput) { mutableStateOf(initialInput) }
    var memberName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }

    val validCode = input.trim().length >= 4
    val validName = memberName.trim().isNotEmpty()
    val validEmail = MemberContactCodec.isValidEmail(email)
    val validWhatsApp = MemberContactCodec.isValidWhatsApp(whatsapp)
    val canJoin = validCode && validName && validEmail && validWhatsApp

    AnimatedRightAlertDialog(
        onDismiss = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Join a Group", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Paste a join link or invite code. Email and WhatsApp are saved for month-end PDF & Excel reports.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Join link or invite code *") },
                    placeholder = { Text("QP-7K4M or link") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_group_code_input")
                )
                OutlinedTextField(
                    value = memberName,
                    onValueChange = { memberName = it },
                    label = { Text("Your name *") },
                    placeholder = { Text("e.g., Senthil") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_group_name_input")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email address *") },
                    placeholder = { Text("you@example.com") },
                    isError = email.isNotBlank() && !validEmail,
                    supportingText = if (email.isNotBlank() && !validEmail) {
                        { Text("Enter a valid email address") }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_group_email_input")
                )
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp number *") },
                    placeholder = { Text("919876543210") },
                    isError = whatsapp.isNotBlank() && !validWhatsApp,
                    supportingText = if (whatsapp.isNotBlank() && !validWhatsApp) {
                        { Text("Include country code (8–15 digits)") }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_group_whatsapp_input")
                )
            }
        },
        dismissButton = { requestDismiss ->
            TextButton(onClick = requestDismiss) { Text("Cancel") }
        },
        confirmButton = { requestDismiss ->
            Button(
                onClick = {
                    onJoin(input, memberName, email, whatsapp)
                    requestDismiss()
                },
                enabled = canJoin,
                modifier = Modifier.testTag("confirm_join_group_button")
            ) {
                Text("Join")
            }
        }
    )
}
