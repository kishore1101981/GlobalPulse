package com.example.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Receives periodic AlarmManager update checks and BOOT_COMPLETED events to keep
 * status-bar update notifications active without opening the app.
 */
class AppUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AppUpdateNotifier.schedulePeriodicChecks(context)
            return
        }
        if (intent.action == AppUpdateNotifier.ACTION_CHECK_UPDATE) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    AppUpdateNotifier.checkAndNotify(context.applicationContext)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
