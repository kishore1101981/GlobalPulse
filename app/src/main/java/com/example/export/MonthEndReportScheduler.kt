package com.example.export

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Schedules a repeating on-device month-end alarm set for the last day of the month
 * at exactly 11:59 PM (23:59:00) using Play-Policy-compliant setAndAllowWhileIdle().
 */
object MonthEndReportScheduler {

    const val ACTION_MONTH_END_REPORT = "com.example.action.MONTH_END_REPORT"
    const val CHANNEL_ID = "worldpulse_month_end"
    const val NOTIFICATION_ID = 2359
    private const val REQUEST_CODE = 23590

    /**
     * Pure helper returning the epoch millis for the next last-day-of-month at 23:59:00.000.
     * If [nowMillis] is already at or past this month's 23:59:00, returns next month's 23:59:00.
     */
    fun nextMonthEndTriggerMillis(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val candidate = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (candidate.timeInMillis <= nowMillis) {
            candidate.set(Calendar.DAY_OF_MONTH, 1)
            candidate.add(Calendar.MONTH, 1)
            candidate.set(Calendar.DAY_OF_MONTH, candidate.getActualMaximum(Calendar.DAY_OF_MONTH))
            candidate.set(Calendar.HOUR_OF_DAY, 23)
            candidate.set(Calendar.MINUTE, 59)
            candidate.set(Calendar.SECOND, 0)
            candidate.set(Calendar.MILLISECOND, 0)
        }
        return candidate.timeInMillis
    }

    fun formatNextTriggerLabel(nowMillis: Long = System.currentTimeMillis()): String {
        val trigger = nextMonthEndTriggerMillis(nowMillis)
        return SimpleDateFormat("dd MMM · hh:mm a", Locale.US).format(Date(trigger))
    }

    fun schedule(context: Context): Long {
        ensureNotificationChannel(context)
        val triggerAt = nextMonthEndTriggerMillis()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        return triggerAt
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildPendingIntent(context))
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Month-End Reports",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Prepares WorldPulse PDF & Excel statements on the last day of the month after 11:59 PM."
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MonthEndReportReceiver::class.java).apply {
            action = ACTION_MONTH_END_REPORT
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
