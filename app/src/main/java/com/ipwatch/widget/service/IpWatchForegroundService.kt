package com.ipwatch.widget.service

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.ipwatch.widget.data.IpCheckUseCase
import com.ipwatch.widget.notifications.NotificationHelper
import com.ipwatch.widget.storage.SettingsRepository
import com.ipwatch.widget.ui.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val NOTIF_ID = 42
private const val INTERVAL = 60_000L

class IpWatchForegroundService : LifecycleService() {
    private lateinit var useCase: IpCheckUseCase
    private lateinit var repo: SettingsRepository
    private lateinit var contentIntent: PendingIntent

    override fun onCreate() {
        super.onCreate()
        useCase = IpCheckUseCase(applicationContext)
        repo = SettingsRepository(applicationContext)
        contentIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        startForeground(NOTIF_ID, NotificationHelper.buildServiceNotification(applicationContext, null, contentIntent))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        lifecycleScope.launch(Dispatchers.IO) {
            while (isActive) {
                runCatching { useCase.checkOnce() }
                val state = runCatching { repo.getStateOnce() }.getOrNull()
                withContext(Dispatchers.Main) {
                    NotificationHelper.updateServiceNotification(applicationContext, NOTIF_ID, state, contentIntent)
                }
                delay(INTERVAL)
            }
        }
        return START_STICKY
    }

    companion object {
        fun start(ctx: Context) {
            ContextCompat.startForegroundService(ctx, Intent(ctx, IpWatchForegroundService::class.java))
        }
    }
}
