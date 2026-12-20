package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyMeta
import com.example.data.model.GroupEntity
import com.example.data.model.GroupInviteCodec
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
    homeCurrency: String,
    balanceForGroup: (GroupEntity) -> Double,
    totalSpendForGroup: (Long) -> Double,
    expenseCountForGroup: (Long) -> Int,
    onSelectGroup: (Long) -> Unit,
    onOpenCreateGroup: () -> Unit,
    onOpenJoinGroup: () -> Unit,
    onOpenSettlement: (Long) -> Unit,
    onDeleteGroup: (GroupEntity) -> Unit,
    onLoadSampleGroups: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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
                shape = RoundedCornerShape(18.dp),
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
                shape = RoundedCornerShape(18.dp),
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

        // Scrollable list of Personal & Friend trackers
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
                                    shape = RoundedCornerShape(14.dp),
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
                                            val invite = GroupInviteCodec.encodeInvite(group)
                                            val shareText = "Join my PayPannu group \"${group.name}\"!\n" +
                                                "Code: ${group.joinCode}\n\n" +
                                                "Or paste this invite inside PayPannu → Groups → Join:\n$invite"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Group Invite"))
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Share invite code for ${group.name}",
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
                item {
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
                                modifier = Modifier.testTag("load_sample_groups_button")
                            ) {
                                Text("Load Example Groups")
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

    AlertDialog(
        onDismissRequest = onDismiss,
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
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        name.ifBlank { if (isPersonal) "Personal Tracker" else "Friends Trip" },
                        emoji,
                        isPersonal,
                        currency,
                        membersInput
                    )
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
 * or pasting a friend's full offline invite payload.
 */
@Composable
fun JoinGroupDialog(
    onJoin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Join a Group", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter a friend's invite code (like QP-GOA4) or paste a QuickPocket invite message:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Invite code or payload") },
                    placeholder = { Text("QP-7K4M") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_group_code_input")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = { onJoin(input) },
                enabled = input.trim().length >= 4,
                modifier = Modifier.testTag("confirm_join_group_button")
            ) {
                Text("Join")
            }
        }
    )
}
