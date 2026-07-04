package com.ipwatch.widget.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.*
import com.ipwatch.widget.data.model.IpWatchState
import com.ipwatch.widget.storage.SettingsRepository
import java.text.SimpleDateFormat
import java.util.*

class IpWatchWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = SettingsRepository(context).getStateOnce()
        provideContent { GlanceTheme { Content(state) } }
    }
}

@Composable
private fun Content(s: IpWatchState) {
    Column(
        modifier = GlanceModifier.fillMaxSize()
            .background(GlanceTheme.colors.background).padding(12.dp)
    ) {
        Text("🌐 ${s.ip}", style = TextStyle(color = GlanceTheme.colors.onBackground,
            fontWeight = FontWeight.Bold, fontSize = 16.sp))
        Spacer(GlanceModifier.height(4.dp))
        Text("📍 ${s.city}, ${s.country}", style = TextStyle(
            color = GlanceTheme.colors.onBackground, fontSize = 13.sp))
        Spacer(GlanceModifier.height(6.dp))
        Row(GlanceModifier.fillMaxWidth()) {
            Text(if (s.vpnEnabled) "🔒 VPN ON" else "🔒 VPN OFF",
                style = TextStyle(
                    color = if (s.vpnEnabled) GlanceTheme.colors.primary else GlanceTheme.colors.onBackground,
                    fontSize = 13.sp),
                modifier = GlanceModifier.padding(end = 12.dp))
            Text(if (s.proxyEnabled) "🛡️ Proxy ON" else "🛡️ Proxy OFF",
                style = TextStyle(
                    color = if (s.proxyEnabled) GlanceTheme.colors.error else GlanceTheme.colors.onBackground,
                    fontSize = 13.sp))
        }
        Spacer(GlanceModifier.height(4.dp))
        val warn = if (!s.hasInternet) " ⚠️ нет сети" else ""
        Text("🕒 ${fmt(s.lastUpdateMillis)}$warn",
            style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp))
        Spacer(GlanceModifier.height(6.dp))
        Button("Обновить сейчас", actionRunCallback<RefreshAction>(),
            modifier = GlanceModifier.fillMaxWidth())
    }
}

private fun fmt(ms: Long): String {
    if (ms == 0L) return "—"
    return "Updated ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ms))}"
}
