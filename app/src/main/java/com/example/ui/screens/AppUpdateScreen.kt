package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.components.PayPannuMonogram
import com.example.ui.theme.AppThemeOption
import com.example.update.AppUpdateNotifier
import java.io.File

sealed interface AppUpdateStage {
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
 * Full-screen in-app update experience with animated concentric orbital rings,
 * live 3-step Ready -> Download -> Install progress, metadata pills, and release notes.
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

    val isDark = !themeOption.isLight
    val bgColor = if (isDark) Color(0xFF0A0C12) else MaterialTheme.colorScheme.background
    val cardColor = if (isDark) Color(0xFF141822) else MaterialTheme.colorScheme.surfaceContainerHigh
    val subtleSurface = if (isDark) Color(0xFF1D2230) else MaterialTheme.colorScheme.surfaceContainerHighest
    val borderColor = if (isDark) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.outlineVariant
    val primaryText = if (isDark) Color(0xFFF6F8FC) else MaterialTheme.colorScheme.onBackground
    val secondaryText = if (isDark) Color(0xFFA7B0C0) else MaterialTheme.colorScheme.onSurfaceVariant
    val accent = themeOption.logoAccentColor
    val accentSecondary = themeOption.swatchSecondary
    val statusDotColor = when (stage) {
        is AppUpdateStage.Ready -> Color(0xFF4F8CFF)
        is AppUpdateStage.Downloading -> Color(0xFF38F2C6)
        is AppUpdateStage.PermissionRequired -> Color(0xFFFFB020)
        is AppUpdateStage.ReadyToInstall -> Color(0xFF10B981)
        is AppUpdateStage.Error -> Color(0xFFFF5C75)
    }

    val statusLabel = when (stage) {
        is AppUpdateStage.Ready -> "APP UPDATE"
        is AppUpdateStage.Downloading -> "DOWNLOADING UPDATE"
        is AppUpdateStage.PermissionRequired -> "PERMISSION NEEDED"
        is AppUpdateStage.ReadyToInstall -> "READY TO INSTALL"
        is AppUpdateStage.Error -> "UPDATE PAUSED"
    }

    val headline = when (stage) {
        is AppUpdateStage.Ready -> "Update ready"
        is AppUpdateStage.Downloading -> "Downloading update…"
        is AppUpdateStage.PermissionRequired -> "Allow app installs"
        is AppUpdateStage.ReadyToInstall -> "Install update"
        is AppUpdateStage.Error -> "Download failed"
    }

    val subtitle = when (stage) {
        is AppUpdateStage.Ready ->
            "A newer version is ready to install over your current app with your saved groups & settings intact."
        is AppUpdateStage.Downloading -> {
            val pct = (stage.progress * 100).toInt()
            val downloadedText = AppUpdateNotifier.formatMegabytes(stage.downloadedBytes).ifBlank { "0.0 MB" }
            val totalText = AppUpdateNotifier.formatMegabytes(stage.totalBytes)
            if (totalText.isNotEmpty()) "$downloadedText of $totalText downloaded ($pct%)"
            else "$downloadedText downloaded…"
        }
        is AppUpdateStage.PermissionRequired ->
            "Turn on \"Allow from this source\" for PayPannu so Android can install the downloaded update cleanly."
        is AppUpdateStage.ReadyToInstall ->
            "Download complete. Tap below to launch the Android installer and keep all your data intact."
        is AppUpdateStage.Error -> stage.message
    }

    val activeStep = when (stage) {
        is AppUpdateStage.Ready, is AppUpdateStage.Error -> 1
        is AppUpdateStage.Downloading -> 2
        is AppUpdateStage.PermissionRequired, is AppUpdateStage.ReadyToInstall -> 3
    }

    val primaryButtonLabel = when (stage) {
        is AppUpdateStage.Ready -> "Update now"
        is AppUpdateStage.Downloading -> {
            if (stage.totalBytes > 0L) "Downloading… ${(stage.progress * 100).toInt()}%"
            else "Downloading…"
        }
        is AppUpdateStage.PermissionRequired -> "Allow installs & continue"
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
        color = bgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Brand Identity Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) Color(0xFF10131C) else MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color(0xFF111521))
                        .border(1.dp, borderColor, RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PayPannuMonogram(
                        letterColor = Color.White,
                        accentStart = accent,
                        accentEnd = accentSecondary,
                        isLight = false,
                        modifier = Modifier.size(width = 34.dp, height = 20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "PayPannu",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = primaryText
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(subtleSurface)
                                .border(0.75.dp, borderColor, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = primaryText
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SYSTEM UPGRADE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            ),
                            color = secondaryText
                        )
                    }
                }
            }

            // Main scrollable upgrade hero & release notes
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Status pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(subtleSurface)
                        .border(0.75.dp, borderColor, RoundedCornerShape(percent = 50))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusDotColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        ),
                        color = primaryText.copy(alpha = 0.9f)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Animated concentric multicolor orbital rings around PayPannu logo
                OrbitalLogoHero(
                    accentStart = accent,
                    accentEnd = accentSecondary,
                    isDownloading = stage is AppUpdateStage.Downloading,
                    modifier = Modifier.size(210.dp)
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = primaryText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 22.sp,
                        fontSize = 15.sp
                    ),
                    color = secondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Metadata pills row: Current, New, Size, Released date
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    UpdateMetaChip(
                        text = "Current: v${BuildConfig.VERSION_NAME}",
                        highlighted = false,
                        containerColor = subtleSurface,
                        borderColor = borderColor,
                        contentColor = secondaryText
                    )
                    UpdateMetaChip(
                        text = "New: ${release.tagName}",
                        highlighted = true,
                        containerColor = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                        borderColor = Color.Transparent,
                        contentColor = if (isDark) Color(0xFF0A0C12) else MaterialTheme.colorScheme.onPrimary
                    )
                    val sizeLabel = AppUpdateNotifier.formatMegabytes(release.assetSizeBytes)
                    if (sizeLabel.isNotEmpty()) {
                        UpdateMetaChip(
                            text = sizeLabel,
                            highlighted = false,
                            containerColor = subtleSurface,
                            borderColor = borderColor,
                            contentColor = secondaryText
                        )
                    }
                    if (release.publishedDate.isNotBlank()) {
                        UpdateMetaChip(
                            text = "Released ${release.publishedDate}",
                            highlighted = false,
                            containerColor = subtleSurface,
                            borderColor = borderColor,
                            contentColor = secondaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // 3-step live progress stepper: Ready -> Download -> Install
                UpdateProgressStepper(
                    activeStep = activeStep,
                    downloadFraction = (stage as? AppUpdateStage.Downloading)?.progress ?: if (activeStep > 2) 1f else 0f,
                    activeColor = Color(0xFF3B82F6),
                    completeColor = Color(0xFF10B981),
                    inactiveColor = subtleSurface,
                    primaryText = primaryText,
                    secondaryText = secondaryText
                )

                Spacer(modifier = Modifier.height(24.dp))

                // What's new release notes card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(cardColor)
                        .border(1.dp, borderColor, RoundedCornerShape(18.dp))
                        .padding(18.dp)
                ) {
                    Text(
                        text = "What's new",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = primaryText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = borderColor)
                    Spacer(modifier = Modifier.height(12.dp))
                    changelogLines.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (idx == changelogLines.lastIndex) 0.dp else 10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(end = 10.dp, top = 1.dp)
                            )
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                color = primaryText.copy(alpha = 0.9f),
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Bottom pinned action area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) Color(0xFF0A0C12) else MaterialTheme.colorScheme.background)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (stage is AppUpdateStage.Downloading) {
                    if (stage.totalBytes > 0L) {
                        LinearProgressIndicator(
                            progress = { stage.progress },
                            color = accent,
                            trackColor = subtleSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 520.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(percent = 50))
                        )
                    } else {
                        LinearProgressIndicator(
                            color = accent,
                            trackColor = subtleSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 520.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(percent = 50))
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Button(
                    onClick = onPrimaryAction,
                    enabled = stage !is AppUpdateStage.Downloading,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                        contentColor = if (isDark) Color(0xFF0A0C12) else MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = subtleSurface,
                        disabledContentColor = secondaryText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .heightIn(min = 52.dp)
                        .testTag("update_primary_button")
                ) {
                    Text(
                        text = primaryButtonLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("update_not_now_button")
                    ) {
                        Text(
                            text = if (stage is AppUpdateStage.Downloading) "Hide" else "Not now",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = primaryText.copy(alpha = 0.85f)
                        )
                    }
                    TextButton(
                        onClick = onDownloadInBrowser,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("update_browser_button")
                    ) {
                        Text(
                            text = "Download in browser",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = primaryText.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrbitalLogoHero(
    accentStart: Color,
    accentEnd: Color,
    isDownloading: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "update_orbit")
    val outerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isDownloading) 3800 else 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_orbit"
    )
    val midAngle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isDownloading) 2900 else 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mid_orbit"
    )
    val innerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isDownloading) 2200 else 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_orbit"
    )

    val ringColors = listOf(
        Color(0xFF22D3EE),
        Color(0xFF10B981),
        Color(0xFFA78BFA),
        Color(0xFFFF6B81),
        Color(0xFFF59E0B)
    )

    Box(
        modifier = modifier.semantics {
            contentDescription = "PayPannu update animation"
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 4.5.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)

            fun drawRing(radiusFactor: Float, angle: Float, c1: Color, c2: Color, c3: Color) {
                val r = (size.minDimension / 2f) * radiusFactor
                val topLeft = Offset(center.x - r, center.y - r)
                val arcSize = Size(r * 2f, r * 2f)
                // Track
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = r,
                    center = center,
                    style = Stroke(width = strokeW)
                )
                rotate(degrees = angle, pivot = center) {
                    drawArc(
                        color = c1,
                        startAngle = -70f,
                        sweepAngle = 115f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = c2,
                        startAngle = 70f,
                        sweepAngle = 95f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = c3,
                        startAngle = 195f,
                        sweepAngle = 75f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
            }

            drawRing(0.95f, outerAngle, ringColors[1], ringColors[0], ringColors[4])
            drawRing(0.82f, midAngle, ringColors[4], ringColors[3], ringColors[2])
            drawRing(0.69f, innerAngle, ringColors[0], ringColors[2], ringColors[1])
        }

        // Center PayPannu app icon card
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF141824), Color(0xFF0C0F17))
                    )
                )
                .border(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.25f), accentStart.copy(alpha = 0.4f))
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            PayPannuMonogram(
                letterColor = Color.White,
                accentStart = accentStart,
                accentEnd = accentEnd,
                isLight = false,
                modifier = Modifier.size(width = 68.dp, height = 39.dp)
            )
        }
    }
}

@Composable
private fun UpdateMetaChip(
    text: String,
    highlighted: Boolean,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(
                width = if (highlighted) 0.dp else 0.75.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun UpdateProgressStepper(
    activeStep: Int,
    downloadFraction: Float,
    activeColor: Color,
    completeColor: Color,
    inactiveColor: Color,
    primaryText: Color,
    secondaryText: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        StepNode(
            number = 1,
            label = "Ready",
            isActive = activeStep == 1,
            isComplete = activeStep > 1,
            activeColor = activeColor,
            completeColor = completeColor,
            inactiveColor = inactiveColor,
            primaryText = primaryText,
            secondaryText = secondaryText
        )
        StepConnector(
            progress = if (activeStep >= 2) 1f else 0f,
            activeColor = if (activeStep > 2) completeColor else activeColor,
            trackColor = inactiveColor,
            modifier = Modifier
                .weight(1f)
                .padding(top = 15.dp, start = 6.dp, end = 6.dp)
        )
        StepNode(
            number = 2,
            label = "Download",
            isActive = activeStep == 2,
            isComplete = activeStep > 2,
            activeColor = activeColor,
            completeColor = completeColor,
            inactiveColor = inactiveColor,
            primaryText = primaryText,
            secondaryText = secondaryText
        )
        StepConnector(
            progress = if (activeStep >= 3) 1f else downloadFraction,
            activeColor = if (activeStep >= 3) completeColor else activeColor,
            trackColor = inactiveColor,
            modifier = Modifier
                .weight(1f)
                .padding(top = 15.dp, start = 6.dp, end = 6.dp)
        )
        StepNode(
            number = 3,
            label = "Install",
            isActive = activeStep == 3,
            isComplete = false,
            activeColor = activeColor,
            completeColor = completeColor,
            inactiveColor = inactiveColor,
            primaryText = primaryText,
            secondaryText = secondaryText
        )
    }
}

@Composable
private fun StepNode(
    number: Int,
    label: String,
    isActive: Boolean,
    isComplete: Boolean,
    activeColor: Color,
    completeColor: Color,
    inactiveColor: Color,
    primaryText: Color,
    secondaryText: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isComplete -> completeColor
                        isActive -> activeColor
                        else -> inactiveColor
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isComplete) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "$label complete",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = "$number",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isActive) Color.White else secondaryText
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isActive || isComplete) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 12.sp
            ),
            color = if (isActive || isComplete) primaryText else secondaryText
        )
    }
}

@Composable
private fun StepConnector(
    progress: Float,
    activeColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(2.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(trackColor)
    ) {
        if (progress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(2.dp)
                    .background(activeColor)
            )
        }
    }
}
