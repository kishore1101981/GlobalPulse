package com.example.update

import android.annotation.SuppressLint
import android.app.job.JobParameters
import android.app.job.JobService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * OS-managed JobService triggered periodically whenever network is available,
 * ensuring update notifications arrive reliably even on battery-saving devices.
 */
@SuppressLint("SpecifyJobSchedulerIdRange")
class UpdateCheckJobService : JobService() {

    private var activeScope: CoroutineScope? = null
    private var activeJob: Job? = null

    override fun onStartJob(params: JobParameters?): Boolean {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        activeScope = scope
        activeJob = scope.launch {
            var reschedule = false
            try {
                AppUpdateNotifier.checkAndNotify(applicationContext)
            } catch (_: Throwable) {
                reschedule = true
            } finally {
                jobFinished(params, reschedule)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        activeJob?.cancel()
        activeScope?.cancel()
        activeJob = null
        activeScope = null
        return true
    }
}
