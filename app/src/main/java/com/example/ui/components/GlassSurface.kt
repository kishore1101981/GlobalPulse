package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Reusable Galaxy Liquid Glass container featuring a translucent frosted body,
 * diagonal specular rim highlight, and automatic onSurface LocalContentColor so
 * text is always crisply visible across both dark galaxy and bright mist themes.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    tintColor: Color = MaterialTheme.colorScheme.primary,
    alpha: Float = 0.11f,
    borderAlpha: Float = 0.34f,
    content: @Composable BoxScope.() -> Unit
) {
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val baseGlass = if (isLightTheme) {
        MaterialTheme.colorScheme.surface.copy(alpha = (0.72f + alpha).coerceAtMost(0.95f))
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = (0.48f + alpha).coerceAtMost(0.86f))
    }
    val highlight = if (isLightTheme) Color.White.copy(alpha = 0.90f) else Color.White.copy(alpha = borderAlpha + 0.18f)

    val fillBrush = Brush.linearGradient(
        colors = listOf(
            tintColor.copy(alpha = if (isLightTheme) alpha * 0.65f else alpha + 0.08f),
            baseGlass,
            tintColor.copy(alpha = if (isLightTheme) alpha * 0.35f else alpha * 0.5f)
        )
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            highlight,
            tintColor.copy(alpha = borderAlpha * 0.8f),
            if (isLightTheme) MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            else Color.White.copy(alpha = borderAlpha * 0.22f)
        )
    )

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(fillBrush)
                .border(width = 1.dp, brush = rimBrush, shape = shape),
            content = content
        )
    }
}

/**
 * Luminous half-rounded (50% corner radius) galaxy glass icon badge used across modes, cards, and headers.
 */
@Composable
fun GlassIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    containerSize: Dp = 46.dp,
    iconSize: Dp = 22.dp
) {
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier = modifier
            .size(containerSize)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.38f),
                        accentColor.copy(alpha = 0.12f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.62f),
                        accentColor.copy(alpha = 0.38f)
                    )
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = accentColor,
            modifier = Modifier.size(iconSize)
        )
    }
}
