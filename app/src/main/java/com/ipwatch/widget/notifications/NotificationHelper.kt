package com.ipwatch.widget.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ipwatch.widget.R
import com.ipwatch.widget.data.model.IpWatchState

object NotificationHelper {
    private const val ALERT_CH = "ip_watch_alerts"
    private const val SVC_CH = "ip_watch_service"
    private var nextId = 1000

    fun createChannels(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(ALERT_CH, "IP Watch Alerts", NotificationManager.IMPORTANCE_DEFAULT)
        )
        nm.createNotificationChannel(
            NotificationChannel(SVC_CH, "IP Watch Service", NotificationManager.IMPORTANCE_LOW)
        )
    }

    fun showAlert(ctx: Context, title: String, text: String) {
        val nm = NotificationManagerCompat.from(ctx)
        if (!nm.areNotificationsEnabled()) return
        runCatching {
            nm.notify(nextId++, NotificationCompat.Builder(ctx, ALERT_CH)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title).setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT).setAutoCancel(true)
                .build())
        }
    }

    fun buildServiceNotification(ctx: Context, state: IpWatchState?, intent: PendingIntent): Notification {
        val text = if (state == null) "Запуск…"
        else "🌐 ${state.ip}  ·  ${if (state.vpnEnabled) "VPN ON" else "VPN OFF"}  ·  ${if (state.proxyEnabled) "Proxy ON" else "Proxy OFF"}"
        return NotificationCompat.Builder(ctx, SVC_CH)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("IP Watch — мониторинг активен")
            .setContentText(text).setOngoing(true).setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW).setContentIntent(intent).build()
    }

    fun updateServiceNotification(ctx: Context, id: Int, state: IpWatchState?, intent: PendingIntent) {
        runCatching { NotificationManagerCompat.from(ctx).notify(id, buildServiceNotification(ctx, state, intent)) }
    }
}
