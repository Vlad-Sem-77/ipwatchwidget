package com.ipwatch.widget.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ipwatch.widget.service.IpWatchForegroundService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            WorkScheduler.schedulePeriodic(ctx)
            WorkScheduler.runOnce(ctx)
            IpWatchForegroundService.start(ctx)
        }
    }
}
