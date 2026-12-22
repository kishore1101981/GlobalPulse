package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppThemeOption

/**
 * Interactive Galaxy Glass Theme Picker showcasing cosmic nebula palettes with
 * half-rounded glass UI icons, Material You dynamic mode, and the secret Supernova Gold theme.
 */
@Composable
fun ThemePickerDialog(
    selectedTheme: AppThemeOption,
    secretUnlocked: Boolean,
    onSelectTheme: (AppThemeOption) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(30.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlassIconBadge(
                    icon = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerSize = 36.dp,
                    iconSize = 18.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Galaxy Glass Themes", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(AppThemeOption.entries) { option ->
                    val isLocked = option.isSecret && !secretUnlocked
                    val isSelected = option == selectedTheme
                    val rowShape = RoundedCornerShape(percent = 50)

                    Surface(
                        shape = rowShape,
                        color = if (isSelected) option.swatchPrimary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                brush = Brush.linearGradient(
                                    colors = if (isSelected) listOf(
                                        Color.White.copy(alpha = 0.65f),
                                        option.swatchPrimary
                                    ) else listOf(
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                                    )
                                ),
                                shape = rowShape
                            )
                            .clip(rowShape)
                            .clickable(enabled = !isLocked) {
                                onSelectTheme(option)
                            }
                            .testTag("theme_option_${option.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Half-rounded galaxy glass theme logo preview orb
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(percent = 50))
                                        .background(
                                            if (isLocked) {
                                                Brush.linearGradient(
                                                    colors = listOf(option.nebulaGlowA, option.nebulaGlowB)
                                                )
                                            } else {
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        option.swatchBg,
                                                        option.nebulaGlowA.copy(alpha = if (option.isLight) 0.14f else 0.30f)
                                                    )
                                                )
                                            }
                                        )
                                        .border(
                                            width = 1.2.dp,
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.75f),
                                                    option.logoAccentColor.copy(alpha = 0.55f)
                                                )
                                            ),
                                            shape = RoundedCornerShape(percent = 50)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLocked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = option.displayName,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        PayPannuMonogram(
                                            letterColor = option.logoLetterColor,
                                            accentStart = option.logoAccentColor,
                                            accentEnd = option.swatchSecondary,
                                            modifier = Modifier
                                                .padding(horizontal = 6.dp)
                                                .size(width = 32.dp, height = 20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isLocked) "Secret Galaxy" else option.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isLocked) "Tap PayPannu logo 3 times!" else "${option.launcherLabel} • ${option.subtitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            when {
                                isLocked -> Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(18.dp)
                                )
                                isSelected -> Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = option.swatchPrimary,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(percent = 50)
            ) {
                Text("Done")
            }
        }
    )
}
