package com.ipwatch.widget.worker

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object WorkScheduler {
    private const val PERIODIC = "ip_watch_periodic"
    private const val ONE_TIME = "ip_watch_once"

    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED).build()

    fun schedulePeriodic(ctx: Context) {
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
            PERIODIC, ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<IpCheckWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints).build()
        )
    }

    fun runOnce(ctx: Context) {
        WorkManager.getInstance(ctx).enqueueUniqueWork(
            ONE_TIME, ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<IpCheckWorker>().setConstraints(constraints).build()
        )
    }
}
