package com.ipwatch.widget.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.ipwatch.widget.worker.WorkScheduler

class IpWatchWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = IpWatchWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WorkScheduler.schedulePeriodic(context)
        WorkScheduler.runOnce(context)
    }
}
