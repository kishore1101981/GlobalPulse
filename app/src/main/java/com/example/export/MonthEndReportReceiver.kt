package com.example.export

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.CurrencyPreferences
import com.example.data.local.QuickPocketDatabase
import com.example.data.settlement.SettlementCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Triggered on the last day of the month after 11:59 PM (and on device reboot).
 * Generates fresh PDF & Excel monthly statements for active groups, posts a local notification
 * ready for one-tap Email/WhatsApp dispatch, and schedules next month's alarm.
 */
class MonthEndReportReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != MonthEndReportScheduler.ACTION_MONTH_END_REPORT) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = CurrencyPreferences(appContext)
                val enabled = prefs.monthEndAutoEnabledFlow.first()
                if (!enabled) {
                    return@launch
                }

                if (action == Intent.ACTION_BOOT_COMPLETED) {
                    MonthEndReportScheduler.schedule(appContext)
                    return@launch
                }

                val db = QuickPocketDatabase.getInstance(appContext)
                val groups = db.groupDao().observeAllGroups().first()
                val allExpenses = db.expenseDao().observeAllExpenses().first()
                val homeCurrency = prefs.homeCurrencyFlow.first()

                val targetGroups = groups.filter { !it.isPersonal }.ifEmpty { groups }
                val monthLabel = ReportExporter.currentMonthLabel()
                var generatedCount = 0

                targetGroups.forEach { group ->
                    val groupExpenses = allExpenses.filter { it.groupId == group.id }
                    val transfers = if (group.isPersonal) emptyList() else {
                        SettlementCalculator.computeTransfers(groupExpenses, group.members, homeCurrency)
                    }
                    runCatching {
                        ReportExporter.exportToPdf(appContext, group, groupExpenses, transfers, homeCurrency, monthLabel)
                        ReportExporter.exportToExcel(appContext, group, groupExpenses, transfers, homeCurrency, monthLabel)
                        generatedCount += 1
                    }
                }

                if (generatedCount > 0) {
                    postMonthEndNotification(appContext, generatedCount, monthLabel)
                }

                // Always chain the next month's last day 11:59 PM trigger
                MonthEndReportScheduler.schedule(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun postMonthEndNotification(context: Context, groupCount: Int, monthLabel: String) {
        MonthEndReportScheduler.ensureNotificationChannel(context)
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            return
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("quickpocket://mode/groups")
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            MonthEndReportScheduler.NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, MonthEndReportScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_worldpulse)
            .setContentTitle("$monthLabel PDF & Excel Ready")
            .setContentText("Tap to send monthly WorldPulse statements to members on Email & WhatsApp ($groupCount group${if (groupCount == 1) "" else "s"}). ")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "Your month-end 11:59 PM PDF & Excel reports are generated for $groupCount group${if (groupCount == 1) "" else "s"}. Tap to email or send on WhatsApp to registered members."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(MonthEndReportScheduler.NOTIFICATION_ID, notification)
        }
    }
}
