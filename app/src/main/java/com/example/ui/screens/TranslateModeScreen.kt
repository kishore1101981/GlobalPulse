package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.LanguageOption
import com.example.ui.components.AnimatedRightPopupDialog
import com.example.ui.components.LanguagePickerDialog

/**
 * Translate Mode: Split-card live text & press-and-hold voice translator powered by
 * on-demand ML Kit language packs, TextToSpeech playback, and an interactive
 * two-way Fullscreen Speak & Translate mode.
 */
@Composable
fun TranslateModeScreen(
    sourceLang: String,
    targetLang: String,
    inputText: String,
    translatedOutput: String,
    isTranslating: Boolean,
    isSourceModelReady: Boolean,
    isDownloadingModel: Boolean,
    isListeningVoice: Boolean,
    isFullscreenVisible: Boolean,
    onInputChange: (String) -> Unit,
    onSelectLanguages: (source: String, target: String) -> Unit,
    onSwapLanguages: () -> Unit,
    onDownloadPack: () -> Unit,
    onStartVoiceInput: (holdMode: Boolean) -> Unit,
    onFinishVoiceInput: () -> Unit,
    onSpeak: (text: String, langCode: String) -> Unit,
    onSetFullscreenVisible: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var pickingSource by remember { mutableStateOf(false) }
    var pickingTarget by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartVoiceInput(false)
    }

    fun hasMicPermission(): Boolean = ContextCompat.checkSelfPermission(
        context, Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED

    if (pickingSource) {
        LanguagePickerDialog(
            title = "Translate From",
            selectedCode = sourceLang,
            onSelect = { onSelectLanguages(it, targetLang) },
            onDismiss = { pickingSource = false }
        )
    }
    if (pickingTarget) {
        LanguagePickerDialog(
            title = "Translate To",
            selectedCode = targetLang,
            onSelect = { onSelectLanguages(sourceLang, it) },
            onDismiss = { pickingTarget = false }
        )
    }

    val srcMeta = LanguageOption.byCode(sourceLang)
    val dstMeta = LanguageOption.byCode(targetLang)

    if (isFullscreenVisible) {
        FullscreenSpeakAndTranslateDialog(
            sourceLabel = srcMeta.label,
            sourceShort = srcMeta.shortCode,
            targetLabel = dstMeta.label,
            targetShort = dstMeta.shortCode,
            inputText = inputText,
            translatedOutput = translatedOutput,
            isTranslating = isTranslating,
            isListeningVoice = isListeningVoice,
            onInputChange = onInputChange,
            onSwapLanguages = onSwapLanguages,
            onPickSource = { pickingSource = true },
            onPickTarget = { pickingTarget = true },
            onPressSpeak = { holdMode ->
                if (hasMicPermission()) {
                    onStartVoiceInput(holdMode)
                } else {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            onReleaseSpeak = onFinishVoiceInput,
            onSpeakSource = { onSpeak(inputText, sourceLang) },
            onSpeakTarget = { onSpeak(translatedOutput, targetLang) },
            onDismiss = {
                if (isListeningVoice) onFinishVoiceInput()
                onSetFullscreenVisible(false)
            }
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLandscapeCompact = maxWidth > maxHeight && maxHeight < 540.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                .padding(horizontal = 16.dp)
                .padding(bottom = if (isLandscapeCompact) 10.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(if (isLandscapeCompact) 8.dp else 12.dp)
        ) {
        // Quick-swap language pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        pickingSource = true
                    }
                    .testTag("translate_source_lang_pill")
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = srcMeta.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSwapLanguages()
                },
                modifier = Modifier.testTag("translate_swap_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = stringResource(R.string.translate_swap_desc),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        pickingTarget = true
                    }
                    .testTag("translate_target_lang_pill")
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dstMeta.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // On-demand offline ML Kit model indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isSourceModelReady) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                    contentDescription = null,
                    tint = if (isSourceModelReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isSourceModelReady) "${srcMeta.label} · ${stringResource(R.string.translate_offline_ready)}"
                    else "${srcMeta.label} pack not downloaded",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isSourceModelReady) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDownloadPack()
                    },
                    enabled = !isDownloadingModel
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isDownloadingModel) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.translate_download_model),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        @Composable
        fun SourceCard(cardModifier: Modifier) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = cardModifier
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isLandscapeCompact) 10.dp else 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    TextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        placeholder = {
                            Text(
                                stringResource(R.string.translate_placeholder),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        },
                        textStyle = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("translate_input_field")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PressAndSpeakPillButton(
                            isListening = isListeningVoice,
                            idleLabel = if (isLandscapeCompact) "Speak" else "Tap or Hold to Speak",
                            listeningLabel = "Listening…",
                            onPressStart = { holdMode ->
                                if (hasMicPermission()) {
                                    onStartVoiceInput(holdMode)
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            onPressEnd = onFinishVoiceInput,
                            modifier = Modifier.testTag("translate_mic_button")
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (inputText.isNotEmpty()) {
                                IconButton(onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSpeak(inputText, sourceLang)
                                }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = stringResource(R.string.translate_speak_desc),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onInputChange("")
                                }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear text",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        @Composable
        fun TargetCard(cardModifier: Modifier) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                modifier = cardModifier.animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isLandscapeCompact) 12.dp else 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (isTranslating) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Translating on-device…",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Text(
                            text = translatedOutput.ifBlank { "Translation appears here" },
                            style = if (isLandscapeCompact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                            color = if (translatedOutput.isBlank())
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dstMeta.shortCode,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSpeak(translatedOutput, targetLang)
                            },
                            enabled = translatedOutput.isNotBlank()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Speak translated phrase",
                                tint = if (translatedOutput.isNotBlank()) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }

        if (isLandscapeCompact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SourceCard(Modifier.weight(1f).fillMaxHeight())
                TargetCard(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            SourceCard(Modifier.fillMaxWidth().weight(1f))
            TargetCard(Modifier.fillMaxWidth().weight(1f))
        }

        // High-contrast "Fullscreen Speak & Translate" CTA button (always accessible)
        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onSetFullscreenVisible(true)
            },
            shape = RoundedCornerShape(percent = 50),
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isLandscapeCompact) 48.dp else 54.dp)
                .padding(bottom = 2.dp)
                .testTag("translate_fullscreen_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Rounded.Fullscreen, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Fullscreen Speak & Translate")
        }
    }
    }
}

/**
 * Tactile Press-and-Hold Speak button.
 * Supports holding continuously for multi-sentence dictation (releasing finalizes speech),
 * plus quick tap-to-toggle fallback for accessibility.
 */
@Composable
fun PressAndSpeakPillButton(
    isListening: Boolean,
    idleLabel: String,
    listeningLabel: String,
    onPressStart: (holdMode: Boolean) -> Unit,
    onPressEnd: () -> Unit,
    modifier: Modifier = Modifier,
    containerColorOverride: Color? = null,
    contentColorOverride: Color? = null
) {
    val haptic = LocalHapticFeedback.current
    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.06f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isListening) {
            MaterialTheme.colorScheme.error
        } else {
            containerColorOverride ?: MaterialTheme.colorScheme.primary
        },
        label = "mic_bg"
    )
    val fgColor = if (isListening) {
        MaterialTheme.colorScheme.onError
    } else {
        contentColorOverride ?: MaterialTheme.colorScheme.onPrimary
    }

    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = bgColor,
        shadowElevation = if (isListening) 8.dp else 2.dp,
        modifier = modifier
            .scale(pulseScale)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(percent = 50))
            .pointerInput(isListening) {
                detectTapGestures(
                    onPress = {
                        if (isListening) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPressEnd()
                            tryAwaitRelease()
                            return@detectTapGestures
                        }
                        val pressedAt = System.currentTimeMillis()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        // Start with auto-stop end-of-speech enabled so quick tap automatically
                        // translates and speaks out the target language once the user stops talking.
                        onPressStart(false)
                        val released = tryAwaitRelease()
                        val heldMs = System.currentTimeMillis() - pressedAt
                        if (released && heldMs >= 260L) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPressEnd()
                        }
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                contentDescription = idleLabel,
                tint = fgColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (isListening) listeningLabel else idleLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = fgColor
            )
        }
    }
}

/**
 * Interactive Fullscreen Speak & Translate mode allowing live voice dictation,
 * instant language swap, editable input, and loud speech playback on a high-contrast stage.
 */
@Composable
private fun FullscreenSpeakAndTranslateDialog(
    sourceLabel: String,
    sourceShort: String,
    targetLabel: String,
    targetShort: String,
    inputText: String,
    translatedOutput: String,
    isTranslating: Boolean,
    isListeningVoice: Boolean,
    onInputChange: (String) -> Unit,
    onSwapLanguages: () -> Unit,
    onPickSource: () -> Unit,
    onPickTarget: () -> Unit,
    onPressSpeak: (holdMode: Boolean) -> Unit,
    onReleaseSpeak: () -> Unit,
    onSpeakSource: () -> Unit,
    onSpeakTarget: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val bgColor = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val onBg = MaterialTheme.colorScheme.onBackground
    val primary = MaterialTheme.colorScheme.primary

    AnimatedRightPopupDialog(
        onDismiss = onDismiss,
        fullScreen = true
    ) { requestDismiss ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Language Switcher + Close Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = cardColor,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPickSource()
                            }
                    ) {
                        Text(
                            text = sourceLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = onBg,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSwapLanguages()
                        },
                        modifier = Modifier.testTag("fullscreen_swap_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Swap languages",
                            tint = primary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPickTarget()
                            }
                    ) {
                        Text(
                            text = targetLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        requestDismiss()
                    },
                    modifier = Modifier.testTag("fullscreen_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close fullscreen",
                        tint = onBg,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Middle Interactive Source + Large Placard Output Stage
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Editable & Speakable Source Strip
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cardColor,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "YOU ($sourceShort)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row {
                                if (inputText.isNotBlank()) {
                                    IconButton(onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSpeakSource()
                                    }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Speak source phrase",
                                            tint = primary
                                        )
                                    }
                                    IconButton(onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onInputChange("")
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear phrase",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        TextField(
                            value = inputText,
                            onValueChange = onInputChange,
                            placeholder = {
                                Text(
                                    text = "Hold Speak below or type in $sourceLabel…",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            },
                            textStyle = MaterialTheme.typography.titleMedium.copy(color = onBg),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Giant High-Contrast Translated Placard
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.5.dp, primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = targetLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = primary
                        )
                        HorizontalDivider(color = primary.copy(alpha = 0.25f))

                        if (isTranslating) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 24.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Text(
                                    text = "Translating…",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = primary
                                )
                            }
                        } else {
                            Text(
                                text = translatedOutput.ifBlank { "Hold Speak below to translate aloud" },
                                color = if (translatedOutput.isBlank()) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                } else {
                                    onBg
                                },
                                fontSize = if (translatedOutput.length > 60) 28.sp else 38.sp,
                                lineHeight = if (translatedOutput.length > 60) 36.sp else 46.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Action Bar: Press & Hold Speak + Speak Translation + Reply Swap
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PressAndSpeakPillButton(
                        isListening = isListeningVoice,
                        idleLabel = "Speak ($sourceShort)",
                        listeningLabel = "Listening…",
                        onPressStart = onPressSpeak,
                        onPressEnd = onReleaseSpeak,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fullscreen_hold_speak_button")
                    )

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSpeakTarget()
                        },
                        enabled = translatedOutput.isNotBlank(),
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("fullscreen_speak_aloud_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak aloud")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Speak ($targetShort)")
                    }
                }

                // Quick conversation reverse button
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSwapLanguages()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Switch to $targetLabel ($targetShort) to reply",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}
