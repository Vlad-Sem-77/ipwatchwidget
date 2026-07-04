package com.ipwatch.widget.data

import android.content.Context
import android.util.Log
import com.ipwatch.widget.data.model.GeoInfo
import com.ipwatch.widget.data.model.IpWatchState
import com.ipwatch.widget.network.ApiClients
import com.ipwatch.widget.network.ConnectivityChecker
import com.ipwatch.widget.notifications.NotificationHelper
import com.ipwatch.widget.storage.SettingsRepository
import com.ipwatch.widget.widget.IpWatchWidget

private const val TAG = "IpCheckUseCase"
private const val GEO_INTERVAL = 15 * 60 * 1000L  // гео не чаще раза в 15 мин

class IpCheckUseCase(private val context: Context) {
    private val repo = SettingsRepository(context)

    suspend fun checkOnce() {
        val prev = repo.getStateOnce()
        val now = System.currentTimeMillis()

        // 1. Интернет
        val hasInternet = ConnectivityChecker.hasInternet(context)
        if (!hasInternet) {
            if (prev.hasInternet) NotificationHelper.showAlert(context, "IP Watch Widget", "Internet disconnected")
            repo.saveState(prev.copy(hasInternet = false, lastUpdateMillis = now))
            updateWidget(); return
        }

        // 2. VPN / прокси
        val vpn = ConnectivityChecker.isVpnActive(context)
        val proxy = ConnectivityChecker.isProxyActive(context)
        if (prev.vpnEnabled && !vpn) NotificationHelper.showAlert(context, "IP Watch Widget", "VPN disconnected")
        if (!prev.proxyEnabled && proxy) NotificationHelper.showAlert(context, "IP Watch Widget", "Proxy detected")

        // 3. IP (ipify — лёгкий, без лимитов)
        val newIp = runCatching { ApiClients.ipifyApi.getIp().ip }.getOrNull()
        if (newIp == null) {
            repo.saveState(prev.copy(vpnEnabled = vpn, proxyEnabled = proxy, hasInternet = true,
                lastUpdateMillis = now, lastError = "IP fetch failed"))
            updateWidget(); return
        }

        val ipChanged = prev.ip != "—" && prev.ip != newIp
        if (ipChanged) NotificationHelper.showAlert(context, "IP Watch Widget", "IP changed:\n${prev.ip} → $newIp")

        // 4. Гео — троттлинг 15 мин, либо сразу при смене IP
        val needGeo = ipChanged || now - prev.lastGeoUpdateMillis > GEO_INTERVAL || prev.city == "—"
        var city = prev.city; var country = prev.country; var geoTs = prev.lastGeoUpdateMillis
        if (needGeo) {
            val geo = fetchGeo()
            if (geo != null) { city = geo.city; country = geo.country; geoTs = now }
        }

        repo.saveState(IpWatchState(newIp, city, country, vpn, proxy, true, now, geoTs))
        updateWidget()
    }

    private suspend fun fetchGeo(): GeoInfo? {
        val p = runCatching { ApiClients.ipApiCoApi.getGeo() }.getOrNull()
        if (p != null && p.error != true) {
            val c = p.city; val cn = p.countryName ?: p.country
            if (!c.isNullOrBlank() && !cn.isNullOrBlank()) return GeoInfo(c, cn)
        }
        Log.w(TAG, "ipapi.co failed, trying ipwho.is")
        val f = runCatching { ApiClients.ipWhoIsApi.getGeo() }.getOrNull()
        if (f != null && f.success != false) {
            val c = f.city; val cn = f.country
            if (!c.isNullOrBlank() && !cn.isNullOrBlank()) return GeoInfo(c, cn)
        }
        return null
    }

    private suspend fun updateWidget() {
        runCatching { IpWatchWidget().updateAll(context) }
    }
}
