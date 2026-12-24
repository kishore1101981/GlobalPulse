package com.example.update

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.Icon
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Posts and updates a Live Alert / Live Update flight tracker notification.
 *
 * - On Android 16+ (API 36+) uses Notification.ProgressStyle + promoted ongoing
 *   metadata + short critical status chip so supported phones surface the flight
 *   in the status-bar chip, lock screen, and Live Alerts / Now Bar slots.
 * - On Android 15 and below gracefully posts a clean ongoing progress alert.
 */
object FlightLiveAlertNotifier {

    const val CHANNEL_ID = "worldpulse_live_flights"
    const val NOTIFICATION_ID = 7701
    const val ACTION_DISMISS_LIVE_ALERT = "com.example.action.DISMISS_FLIGHT_LIVE_ALERT"

    fun supportsNativeLiveUpdates(): Boolean = Build.VERSION.SDK_INT >= 36

    fun canPostPromoted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= 36) {
            runCatching {
                val nm = NotificationManagerCompat.from(context)
                nm.canPostPromotedNotifications()
            }.getOrDefault(false)
        } else {
            false
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Live Flight Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Ongoing live flight progress alerts and status bar chips."
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun postFlightLiveAlert(
        context: Context,
        originCode: String,
        destinationCode: String,
        destinationCity: String,
        flightNumber: String,
        airline: String,
        statusLabel: String,
        gateLabel: String,
        remainingLabel: String,
        progressPercent: Int
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val clamped = progressPercent.coerceIn(0, 100)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val unpinIntent = Intent(context, FlightLiveAlertReceiver::class.java).apply {
            action = ACTION_DISMISS_LIVE_ALERT
        }
        val unpinPending = PendingIntent.getBroadcast(
            context,
            1,
            unpinIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification: Notification = if (Build.VERSION.SDK_INT >= 36) {
            val progressStyle = Notification.ProgressStyle()
                .setStyledByProgress(false)
                .setProgress(clamped)
                .setProgressSegments(
                    listOf(
                        Notification.ProgressStyle.Segment(clamped.coerceAtLeast(1))
                            .setColor(Color.parseColor("#5AC8FA")),
                        Notification.ProgressStyle.Segment((100 - clamped).coerceAtLeast(1))
                            .setColor(Color.parseColor("#334155"))
                    )
                )
                .setProgressPoints(
                    listOf(
                        Notification.ProgressStyle.Point(0).setColor(Color.parseColor("#34C759")),
                        Notification.ProgressStyle.Point(100).setColor(Color.parseColor("#FACC15"))
                    )
                )
                .setProgressTrackerIcon(
                    Icon.createWithResource(context, R.drawable.ic_notification_worldpulse)
                )

            val builder = Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_worldpulse)
                .setSubText("$flightNumber · $airline")
                .setContentTitle("$originCode → $destinationCode · $statusLabel")
                .setContentText("$destinationCity · $gateLabel · $remainingLabel")
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(true)
                .setWhen(System.currentTimeMillis())
                .setColor(Color.parseColor("#5AC8FA"))
                .setContentIntent(openPending)
                .setStyle(progressStyle)
                .setShortCriticalText("$destinationCode $clamped%")
                .addAction(
                    Notification.Action.Builder(
                        Icon.createWithResource(context, R.drawable.ic_notification_worldpulse),
                        "Unpin",
                        unpinPending
                    ).build()
                )

            // Flag as promoted ongoing Live Update when supported by Android 16+
            runCatching {
                val extras = android.os.Bundle().apply {
                    putBoolean("android.requestPromotedOngoing", true)
                }
                builder.addExtras(extras)
            }

            builder.build()
        } else {
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_worldpulse)
                .setSubText("$flightNumber · $airline")
                .setContentTitle("$originCode → $destinationCode · $statusLabel")
                .setContentText("$destinationCity · $gateLabel · $remainingLabel")
                .setProgress(100, clamped, false)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setColor(Color.parseColor("#5AC8FA"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setContentIntent(openPending)
                .addAction(0, "Unpin", unpinPending)
                .build()
        }

        nm.notify(NOTIFICATION_ID, notification)
        return true
    }

    fun dismissFlightLiveAlert(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(NOTIFICATION_ID)
    }
}

class FlightLiveAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == FlightLiveAlertNotifier.ACTION_DISMISS_LIVE_ALERT) {
            FlightLiveAlertNotifier.dismissFlightLiveAlert(context)
        }
    }
}
