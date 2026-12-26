package com.example.ui.components

import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig

data class AppUpgradeSummary(
    val previousVersionName: String?,
    val newVersionName: String,
    val newVersionCode: Int,
    val highlights: List<String>
)

object AppUpgradeTracker {
    private const val PREFS_NAME = "worldpulse_update_prefs"
    private const val KEY_LAST_SEEN_VERSION_CODE = "last_seen_version_code"
    private const val KEY_LAST_SEEN_VERSION_NAME = "last_seen_version_name"

    private val currentHighlights = listOf(
        "Flight searches now retain their selections when switching to Currency or Translation.",
        "Selected themes now apply correctly and persist across restarts.",
        "The flight widget includes a scrollable recent-flight history.",
        "Dedicated full-width text spacing for Economy, Premium Economy, Business, and First Class cabin fare labels without icon collision.",
        "Inbuilt Flight Results & Transit Itineraries: View price status, outlook, nonstop & 1-stop transit flights, and CO2e savings directly inside WorldPulse.",
        "110+ Global Airports Grouped by Country & State: Instant airport lookup across Indonesia (Jakarta), Philippines, Egypt, Mexico, and 60+ countries.",
        "Lag-Free Offline Vector Radar & Reordered Flights Tab: Flight Search first, unobstructed flight path, International Departures, and zero duplicate cards.",
        "Live Map Fullscreen Zoom & Landscape Fit: Compact out-of-map layer bar, pill Back fullscreen mode, Liquid Glass notifications, and full landscape support."
    )

    /**
     * Returns an [AppUpgradeSummary] if the app was automatically updated to a newer
     * version since the user last saw this dialog; otherwise returns null.
     */
    fun checkForRecentUpgrade(context: Context): AppUpgradeSummary? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastCode = prefs.getInt(KEY_LAST_SEEN_VERSION_CODE, -1)
        val lastName = prefs.getString(KEY_LAST_SEEN_VERSION_NAME, null)
        val currentCode = BuildConfig.VERSION_CODE
        val currentName = BuildConfig.VERSION_NAME

        val isUpgradeFromSaved = lastCode in 1 until currentCode
        val isUpgradeFromPackageTimes = if (lastCode == -1) {
            runCatching {
                val pm = context.packageManager
                val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(
                        context.packageName,
                        android.content.pm.PackageManager.PackageInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(context.packageName, 0)
                }
                pkgInfo.lastUpdateTime > pkgInfo.firstInstallTime + 60_000L
            }.getOrDefault(false)
        } else {
            false
        }

        return if (isUpgradeFromSaved || isUpgradeFromPackageTimes) {
            AppUpgradeSummary(
                previousVersionName = lastName?.takeIf { it.isNotBlank() },
                newVersionName = currentName,
                newVersionCode = currentCode,
                highlights = currentHighlights
            )
        } else {
            if (lastCode == -1) {
                markCurrentVersionSeen(context)
            }
            null
        }
    }

    fun markCurrentVersionSeen(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_LAST_SEEN_VERSION_CODE, BuildConfig.VERSION_CODE)
            .putString(KEY_LAST_SEEN_VERSION_NAME, BuildConfig.VERSION_NAME)
            .apply()
    }
}

@Composable
fun WhatsNewUpdatedDialog(
    summary: AppUpgradeSummary,
    onClose: () -> Unit
) {
    AnimatedRightPopupDialog(
        onDismiss = onClose
    ) { requestDismiss ->
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(28.dp)
                )
                .testTag("whats_new_updated_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Updated version",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "WorldPulse Updated!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val versionText = if (summary.previousVersionName != null) {
                                "v${summary.previousVersionName} → v${summary.newVersionName} (Build ${summary.newVersionCode})"
                            } else {
                                "Now on v${summary.newVersionName} (Build ${summary.newVersionCode})"
                            }
                            Text(
                                text = versionText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                    IconButton(
                        onClick = requestDismiss,
                        modifier = Modifier.testTag("updated_popup_close_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close update details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Text(
                    text = "What's new in this version",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    summary.highlights.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF22C55E),
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = item,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = requestDismiss,
                    shape = RoundedCornerShape(percent = 50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("updated_popup_close_button")
                ) {
                    Text(
                        text = "Close",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
