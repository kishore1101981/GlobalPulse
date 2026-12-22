package com.example.update

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Zero-dependency GitHub Releases update checker that posts a status-bar notification
 * whenever a newer PayPannu version is published, so users see updates without opening the app.
 */
object AppUpdateNotifier {

    const val ACTION_CHECK_UPDATE = "com.example.action.CHECK_APP_UPDATE"
    private const val CHANNEL_ID = "paypannu_app_updates"
    private const val NOTIFICATION_ID = 9901
    private const val REQUEST_CODE_ALARM = 9902
    private const val PREFS_NAME = "paypannu_update_prefs"
    private const val KEY_LAST_NOTIFIED_TAG = "last_notified_tag"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/kishore1101981/PayPannu/releases/latest"
    private const val TAG = "AppUpdateNotifier"

    data class ReleaseInfo(
        val tagName: String,
        val htmlUrl: String,
        val downloadUrl: String,
        val notes: String
    )

    fun schedulePeriodicChecks(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AppUpdateReceiver::class.java).apply {
            action = ACTION_CHECK_UPDATE
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val firstTrigger = System.currentTimeMillis() + AlarmManager.INTERVAL_HALF_DAY
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            firstTrigger,
            AlarmManager.INTERVAL_HALF_DAY,
            pendingIntent
        )
    }

    suspend fun checkAndNotify(context: Context, forceCheck: Boolean = false): ReleaseInfo? =
        withContext(Dispatchers.IO) {
            val release = fetchLatestRelease() ?: return@withContext null
            if (!isNewerVersion(release.tagName, BuildConfig.VERSION_NAME)) {
                return@withContext null
            }

            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val alreadyNotified = prefs.getString(KEY_LAST_NOTIFIED_TAG, null)
            if (!forceCheck && alreadyNotified.equals(release.tagName, ignoreCase = true)) {
                return@withContext release
            }

            if (postUpdateNotification(context, release)) {
                prefs.edit().putString(KEY_LAST_NOTIFIED_TAG, release.tagName).apply()
            }
            release
        }

    fun fetchLatestRelease(): ReleaseInfo? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(LATEST_RELEASE_API)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6_000
                readTimeout = 6_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "PayPannu-Android/${BuildConfig.VERSION_NAME}")
            }
            if (connection.responseCode !in 200..299) {
                return null
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parseReleaseJson(body)
        } catch (t: Throwable) {
            Log.w(TAG, "Update check skipped: ${t.localizedMessage}")
            null
        } finally {
            connection?.disconnect()
        }
    }

    fun parseReleaseJson(jsonString: String): ReleaseInfo? {
        return runCatching {
            val json = JSONObject(jsonString)
            val tag = json.optString("tag_name").trim()
            val htmlUrl = json.optString("html_url").trim()
            if (tag.isEmpty() || htmlUrl.isEmpty()) return null
            val notes = json.optString("body")
                .lineSequence()
                .map { it.trim() }
                .firstOrNull { it.isNotEmpty() && !it.startsWith("#") }
                .orEmpty()
                .take(120)

            var apkUrl = ""
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url").trim()
                        break
                    }
                }
            }

            ReleaseInfo(
                tagName = tag,
                htmlUrl = htmlUrl,
                downloadUrl = apkUrl.ifEmpty { htmlUrl },
                notes = notes
            )
        }.getOrNull()
    }

    /**
     * Compares semantic versions like "v1.2.0" vs "1.1.9".
     */
    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = extractNumericParts(remoteTag)
        val currentParts = extractNumericParts(currentVersion)
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return false
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun extractNumericParts(version: String): List<Int> {
        val cleaned = version.trim().removePrefix("v").removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        return cleaned.split(".")
            .mapNotNull { it.trim().toIntOrNull() }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "App Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts in the notification bar when a new PayPannu update is ready."
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun postUpdateNotification(context: Context, release: ReleaseInfo): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        ensureChannel(context)
        val openIntent = Intent(Intent.ACTION_VIEW, Uri.parse(release.downloadUrl)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = release.notes.ifBlank {
            "Tap to download the latest PayPannu APK update."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_paypannu)
            .setContentTitle("PayPannu ${release.tagName} update ready")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }
}
