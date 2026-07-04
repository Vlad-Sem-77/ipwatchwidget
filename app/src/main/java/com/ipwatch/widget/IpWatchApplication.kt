package com.ipwatch.widget

import android.app.Application
import com.ipwatch.widget.notifications.NotificationHelper
import com.ipwatch.widget.worker.WorkScheduler

class IpWatchApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        WorkScheduler.schedulePeriodic(this)
    }
}
