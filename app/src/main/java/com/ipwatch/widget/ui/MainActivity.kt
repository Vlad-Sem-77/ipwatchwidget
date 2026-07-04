package com.ipwatch.widget.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ipwatch.widget.data.model.IpWatchState
import com.ipwatch.widget.service.IpWatchForegroundService
import com.ipwatch.widget.storage.SettingsRepository
import com.ipwatch.widget.ui.theme.IpWatchWidgetTheme
import com.ipwatch.widget.worker.WorkScheduler

class MainActivity : ComponentActivity() {
    private val permLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        WorkScheduler.schedulePeriodic(this)
        IpWatchForegroundService.start(this)
        val repo = SettingsRepository(this)
        setContent {
            IpWatchWidgetTheme {
                Surface(Modifier.fillMaxSize()) {
                    val state by repo.stateFlow.collectAsState(IpWatchState())
                    Screen(state, { WorkScheduler.runOnce(this) }, { requestBatteryOpt() }, isIgnoringBattery())
                }
            }
        }
    }

    private fun isIgnoringBattery() =
        (getSystemService(POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(packageName)

    private fun requestBatteryOpt() {
        runCatching {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:$packageName")))
        }
    }
}

@Composable
private fun Screen(s: IpWatchState, onRefresh: () -> Unit, onBattery: () -> Unit, ignoringBattery: Boolean) {
    Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Text("IP Watch Widget", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        Text("🌐 ${s.ip}"); Text("📍 ${s.city}, ${s.country}")
        Text(if (s.vpnEnabled) "🔒 VPN ON" else "🔒 VPN OFF")
        Text(if (s.proxyEnabled) "🛡️ Proxy ON" else "🛡️ Proxy OFF")
        Spacer(Modifier.height(20.dp))
        Button(onRefresh) { Text("Обновить сейчас") }
        if (!ignoringBattery) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onBattery) { Text("Отключить ограничения батареи") }
            Spacer(Modifier.height(8.dp))
            Text("Рекомендуется для надёжной работы фонового мониторинга",
                style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(16.dp))
        Text("Мониторинг: раз в минуту (сервис) + раз в 15 мин (резерв)",
            style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}
