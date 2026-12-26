package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.components.ThemeAmbientParticleBackdrop
import com.example.ui.components.WavyCircularUpdateRing
import com.example.ui.components.resolveThemeUpdateVisuals
import com.example.ui.theme.AppThemeOption
import com.example.update.AppUpdateNotifier
import kotlinx.coroutines.delay
import java.io.File

sealed interface AppUpdateStage {
    data object ReleasePreview : AppUpdateStage
    data object Ready : AppUpdateStage
    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : AppUpdateStage {
        val progress: Float
            get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    }
    data class PermissionRequired(val apkFile: File) : AppUpdateStage
    data class ReadyToInstall(val apkFile: File) : AppUpdateStage
    data class Error(val message: String) : AppUpdateStage
}

/**
 * Full-screen in-app update screen featuring a theme-adaptive wavy sinusoidal progress ring
 * and ambient falling/floating particles (snowflakes, starlight, petals, ocean orbs, diamonds,
 * or aurora streaks depending on the user's selected theme).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppUpdateScreen(
    release: AppUpdateNotifier.ReleaseInfo,
    stage: AppUpdateStage,
    themeOption: AppThemeOption,
    onPrimaryAction: () -> Unit,
    onDismiss: () -> Unit,
    onDownloadInBrowser: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = stage !is AppUpdateStage.Downloading) {
        onDismiss()
    }

    val visuals = remember(themeOption) { resolveThemeUpdateVisuals(themeOption) }
    val nothingRed = Color(0xFFD71921)
    val primaryText = Color.White
    val secondaryText = Color(0xFFD4D4D8)
    val cardColor = Color(0xFF141418).copy(alpha = 0.94f)
    val borderColor = Color(0xFF3F3F46)
    val accentWave = if (visuals.waveColor.luminance() < 0.25f) Color.White else visuals.waveColor
    val primaryBtnText = if (accentWave.luminance() > 0.55f) Color(0xFF09090B) else Color.White

    val friendlyMessages = remember {
        listOf(
            "Encouraging WorldPulse to accept its new, better self… 🌱",
            "Packing fresh radar routes & time zone magic… ✈️",
            "Polishing your wings for a smoother landing… ✨",
            "Applying fresh optimizations & lighter build… 🚀"
        )
    }
    var quoteIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(stage is AppUpdateStage.Downloading) {
        if (stage is AppUpdateStage.Downloading) {
            while (true) {
                delay(3_200L)
                quoteIndex = (quoteIndex + 1) % friendlyMessages.size
            }
        }
    }

    val topSubHeader = when (stage) {
        is AppUpdateStage.Downloading -> "Updating 1 of 1"
        is AppUpdateStage.ReleasePreview -> "Installed Release"
        is AppUpdateStage.Ready -> "Update Available"
        is AppUpdateStage.PermissionRequired -> "Install Permission"
        is AppUpdateStage.ReadyToInstall -> "Download Complete"
        is AppUpdateStage.Error -> "Update Paused"
    }

    val headline = when (stage) {
        is AppUpdateStage.Downloading -> friendlyMessages[quoteIndex]
        is AppUpdateStage.ReleasePreview -> "WorldPulse is up to date & ready for takeoff."
        is AppUpdateStage.Ready -> "A fresh WorldPulse upgrade is ready to install."
        is AppUpdateStage.PermissionRequired -> "Allow app installs so Android can finish updating."
        is AppUpdateStage.ReadyToInstall -> "All set! Launch the installer to apply the update."
        is AppUpdateStage.Error -> stage.message
    }

    val ringProgress = when (stage) {
        is AppUpdateStage.Downloading -> stage.progress
        is AppUpdateStage.ReadyToInstall, is AppUpdateStage.ReleasePreview -> 1f
        is AppUpdateStage.PermissionRequired -> 0.96f
        is AppUpdateStage.Ready -> 0.28f
        is AppUpdateStage.Error -> 0.12f
    }

    val isIndeterminate = stage is AppUpdateStage.Downloading && stage.totalBytes <= 0L

    val ringPrimaryText = when (stage) {
        is AppUpdateStage.Downloading -> if (stage.totalBytes > 0L) "${(stage.progress * 100).toInt()}%" else "…"
        is AppUpdateStage.ReadyToInstall, is AppUpdateStage.ReleasePreview -> "100%"
        is AppUpdateStage.PermissionRequired -> "96%"
        is AppUpdateStage.Ready -> "v${release.tagName.removePrefix("v").substringBeforeLast('.')}"
        is AppUpdateStage.Error -> "!"
    }

    val ringSubText = when (stage) {
        is AppUpdateStage.Downloading -> {
            val dl = AppUpdateNotifier.formatMegabytes(stage.downloadedBytes).ifBlank { "0.0 MB" }
            val tot = AppUpdateNotifier.formatMegabytes(stage.totalBytes)
            if (tot.isNotEmpty()) "$dl / $tot" else "$dl downloaded"
        }
        is AppUpdateStage.ReleasePreview -> "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
        is AppUpdateStage.Ready -> AppUpdateNotifier.formatMegabytes(release.assetSizeBytes).ifBlank { release.tagName }
        is AppUpdateStage.PermissionRequired -> "Enable unknown sources"
        is AppUpdateStage.ReadyToInstall -> "Ready to install"
        is AppUpdateStage.Error -> "Tap Retry below"
    }

    val stageStatusCaption = when (stage) {
        is AppUpdateStage.Downloading -> "Applying update package"
        is AppUpdateStage.ReleasePreview -> "Up to date"
        is AppUpdateStage.Ready -> "Ready to download"
        is AppUpdateStage.PermissionRequired -> "Waiting for permission"
        is AppUpdateStage.ReadyToInstall -> "Verified & ready"
        is AppUpdateStage.Error -> "Connection interrupted"
    }

    val primaryButtonLabel = when (stage) {
        is AppUpdateStage.ReleasePreview -> "Check for update"
        is AppUpdateStage.Ready -> "Update now"
        is AppUpdateStage.Downloading -> "Downloading…"
        is AppUpdateStage.PermissionRequired -> "Allow & install"
        is AppUpdateStage.ReadyToInstall -> "Install now"
        is AppUpdateStage.Error -> "Retry download"
    }

    val changelogLines = release.changelogItems.ifEmpty {
        listOfNotNull(
            release.notes.takeIf { it.isNotBlank() },
            "Performance improvements, stability fixes, and updated release packaging."
        )
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("app_update_screen"),
        color = Color(0xFF070709),
        contentColor = Color.White
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Nothing OS-inspired matte black dot-matrix grid backdrop
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF141418),
                            Color(0xFF070709),
                            Color(0xFF000000)
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.40f),
                        radius = size.maxDimension * 0.72f
                    )
                )
                val stepPx = 18.dp.toPx()
                val dotRadius = 1.2.dp.toPx()
                val dotColor = Color.White.copy(alpha = 0.08f)
                var y = stepPx * 0.5f
                while (y < size.height) {
                    var x = stepPx * 0.5f
                    while (x < size.width) {
                        drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                        x += stepPx
                    }
                    y += stepPx
                }
            }

            // Theme-matched subtle ambient particles backdrop
            ThemeAmbientParticleBackdrop(visuals = visuals)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Scrollable centered patching-style hero & optional release notes
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (stage is AppUpdateStage.Downloading) {
                        Arrangement.Center
                    } else {
                        Arrangement.Top
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color(0xFF18181B))
                            .border(1.dp, borderColor, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(nothingRed)
                        )
                        Text(
                            text = topSubHeader.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp
                            ),
                            color = primaryText,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "WorldPulse",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        ),
                        color = primaryText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    Text(
                        text = headline,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            lineHeight = 29.sp
                        ),
                        color = primaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(34.dp))

                    // Signature Theme-Adaptive Wavy Circular Progress Ring
                    WavyCircularUpdateRing(
                        progress = ringProgress,
                        isIndeterminate = isIndeterminate,
                        visuals = visuals,
                        centerPrimaryText = ringPrimaryText,
                        centerSubText = ringSubText,
                        primaryTextColor = primaryText,
                        secondaryTextColor = secondaryText,
                        ringSize = 248.dp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = stageStatusCaption,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = accentWave,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${themeOption.displayName} · ${visuals.particleStyle.label}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = secondaryText,
                        textAlign = TextAlign.Center
                    )

                    if (stage !is AppUpdateStage.Downloading) {
                        Spacer(modifier = Modifier.height(20.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            UpdateMetaChip(
                                text = "Current: v${BuildConfig.VERSION_NAME}",
                                containerColor = cardColor,
                                borderColor = borderColor,
                                contentColor = Color.White
                            )
                            if (stage !is AppUpdateStage.ReleasePreview) {
                                UpdateMetaChip(
                                    text = "New: ${release.tagName}",
                                    containerColor = accentWave.copy(alpha = 0.20f),
                                    borderColor = accentWave.copy(alpha = 0.70f),
                                    contentColor = Color.White
                                )
                            }
                            if (release.publishedDate.isNotBlank()) {
                                UpdateMetaChip(
                                    text = release.publishedDate,
                                    containerColor = cardColor,
                                    borderColor = borderColor,
                                    contentColor = secondaryText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Compact What's New card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(cardColor)
                                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "What's new",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = primaryText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = borderColor)
                            Spacer(modifier = Modifier.height(10.dp))
                            changelogLines.take(6).forEachIndexed { idx, line ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = if (idx == changelogLines.lastIndex) 0.dp else 8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = visuals.waveColor,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp
                                        ),
                                        color = primaryText.copy(alpha = 0.90f),
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom action pills styled after the reference screen
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (stage !is AppUpdateStage.Downloading) {
                        Button(
                            onClick = onPrimaryAction,
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentWave,
                                contentColor = primaryBtnText
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("update_primary_button")
                        ) {
                            Icon(
                                imageVector = when (stage) {
                                    is AppUpdateStage.ReadyToInstall -> Icons.Rounded.SystemUpdate
                                    else -> Icons.Rounded.Download
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = primaryButtonLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFF141418),
                                contentColor = Color.White
                            ),
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("update_not_now_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (stage) {
                                    is AppUpdateStage.Downloading -> "Hide"
                                    is AppUpdateStage.ReleasePreview -> "Close"
                                    else -> "Cancel"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onDownloadInBrowser,
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFF141418),
                                contentColor = Color.White
                            ),
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("update_browser_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInBrowser,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (stage is AppUpdateStage.ReleasePreview) "Releases" else "Browser",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateMetaChip(
    text: String,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(containerColor)
            .border(width = 0.75.dp, color = borderColor, shape = RoundedCornerShape(percent = 50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}
