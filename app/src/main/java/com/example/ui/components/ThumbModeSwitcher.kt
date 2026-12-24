package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppMode

private data class ModeTabSpec(
    val mode: AppMode,
    val labelRes: Int,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String
)

private val ModeSpecs = listOf(
    ModeTabSpec(AppMode.FLIGHTS, R.string.mode_flights, Icons.Rounded.Flight, Icons.Outlined.Flight, "mode_flights"),
    ModeTabSpec(AppMode.GROUPS, R.string.mode_groups, Icons.Rounded.Groups, Icons.Outlined.Groups, "mode_groups"),
    ModeTabSpec(AppMode.SPLIT, R.string.mode_split, Icons.Rounded.Style, Icons.Outlined.Style, "mode_split"),
    ModeTabSpec(AppMode.CONVERT, R.string.mode_convert, Icons.Rounded.CurrencyExchange, Icons.Outlined.CurrencyExchange, "mode_convert"),
    ModeTabSpec(AppMode.TRANSLATE, R.string.mode_translate, Icons.Rounded.Translate, Icons.Outlined.Translate, "mode_translate"),
    ModeTabSpec(AppMode.SCAN, R.string.mode_scan, Icons.Rounded.CameraAlt, Icons.Outlined.CameraAlt, "mode_scan")
)

/**
 * Floating Liquid Glass bottom dock: Groups | Split | Convert | Translate | Scan.
 * Respects navigation bar insets and maintains accessible >= 48dp touch targets.
 */
@Composable
fun ThumbModeSwitcher(
    activeMode: AppMode,
    onSelectMode: (AppMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(percent = 50)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dockShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.48f),
                            Color(0xFF6BE0FF).copy(alpha = 0.28f),
                            Color.White.copy(alpha = 0.14f)
                        )
                    ),
                    shape = dockShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModeSpecs.forEach { spec ->
                    val isSelected = spec.mode == activeMode
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.26f)
                        else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "mode_pill_bg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "mode_pill_fg"
                    )
                    val label = stringResource(spec.labelRes)
                    val itemShape = RoundedCornerShape(percent = 50)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(itemShape)
                            .background(pillColor)
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = 1.dp,
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.55f),
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                            )
                                        ),
                                        shape = itemShape
                                    )
                                } else Modifier
                            )
                            .clickable(
                                role = Role.Tab,
                                onClick = { onSelectMode(spec.mode) }
                            )
                            .padding(vertical = 8.dp)
                            .testTag(spec.testTag)
                            .semantics { selected = isSelected },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) spec.activeIcon else spec.inactiveIcon,
                                contentDescription = label,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = contentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
