package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Reusable dialog container that fades & slides in from the right on open,
 * and fades & slides out to the right on dismiss (scrim tap, Back key, or action).
 */
@Composable
fun AnimatedRightPopupDialog(
    onDismiss: () -> Unit,
    dismissOnClickOutside: Boolean = true,
    fullScreen: Boolean = false,
    content: @Composable (requestDismiss: () -> Unit) -> Unit
) {
    val visibleState = remember { MutableTransitionState(false) }
    var dismissRequested by remember { mutableStateOf(false) }

    val requestDismiss: () -> Unit = {
        if (!dismissRequested) {
            dismissRequested = true
            visibleState.targetState = false
        }
    }

    LaunchedEffect(Unit) {
        visibleState.targetState = true
    }

    LaunchedEffect(visibleState.currentState, visibleState.isIdle, dismissRequested) {
        if (dismissRequested && !visibleState.currentState && visibleState.isIdle) {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = requestDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = false
        )
    ) {
        BackHandler(enabled = !dismissRequested) {
            requestDismiss()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (fullScreen) Modifier
                    else Modifier
                        .background(Color.Black.copy(alpha = if (visibleState.targetState) 0.45f else 0f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = dismissOnClickOutside
                        ) { requestDismiss() }
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visibleState = visibleState,
                enter = slideInHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    initialOffsetX = { fullWidth -> fullWidth }
                ) + fadeIn(animationSpec = tween(durationMillis = 240)),
                exit = slideOutHorizontally(
                    animationSpec = tween(durationMillis = 220),
                    targetOffsetX = { fullWidth -> fullWidth }
                ) + fadeOut(animationSpec = tween(durationMillis = 190))
            ) {
                if (fullScreen) {
                    content(requestDismiss)
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { /* consume clicks on popup surface */ },
                        contentAlignment = Alignment.Center
                    ) {
                        content(requestDismiss)
                    }
                }
            }
        }
    }
}

/**
 * Material 3 styled alert popup backed by [AnimatedRightPopupDialog] so every modal alert
 * smoothly fades in from the right and fades out to the right.
 */
@Composable
fun AnimatedRightAlertDialog(
    onDismiss: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable (requestDismiss: () -> Unit) -> Unit,
    dismissButton: (@Composable (requestDismiss: () -> Unit) -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface
) {
    AnimatedRightPopupDialog(onDismiss = onDismiss) { requestDismiss ->
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = containerColor,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                    ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
                        title()
                    }
                }
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                        text()
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dismissButton?.invoke(requestDismiss)
                    confirmButton(requestDismiss)
                }
            }
        }
    }
}
