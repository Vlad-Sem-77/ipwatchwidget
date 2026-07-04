package com.ipwatch.widget.storage

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.ipwatch.widget.data.model.IpWatchState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore(name = "ip_watch_prefs")

class SettingsRepository(private val ctx: Context) {
    private object K {
        val IP = stringPreferencesKey("last_ip")
        val CITY = stringPreferencesKey("last_city")
        val COUNTRY = stringPreferencesKey("last_country")
        val VPN = booleanPreferencesKey("vpn_enabled")
        val PROXY = booleanPreferencesKey("proxy_enabled")
        val INTERNET = booleanPreferencesKey("has_internet")
        val UPDATE = longPreferencesKey("last_update")
        val GEO_UPDATE = longPreferencesKey("last_geo_update")
        val ERROR = stringPreferencesKey("last_error")
    }

    val stateFlow: Flow<IpWatchState> = ctx.ds.data.map { p ->
        IpWatchState(
            ip = p[K.IP] ?: "—",
            city = p[K.CITY] ?: "—",
            country = p[K.COUNTRY] ?: "—",
            vpnEnabled = p[K.VPN] ?: false,
            proxyEnabled = p[K.PROXY] ?: false,
            hasInternet = p[K.INTERNET] ?: true,
            lastUpdateMillis = p[K.UPDATE] ?: 0L,
            lastGeoUpdateMillis = p[K.GEO_UPDATE] ?: 0L,
            lastError = p[K.ERROR]
        )
    }

    suspend fun getStateOnce(): IpWatchState = stateFlow.first()

    suspend fun saveState(s: IpWatchState) {
        ctx.ds.edit { p ->
            p[K.IP] = s.ip; p[K.CITY] = s.city; p[K.COUNTRY] = s.country
            p[K.VPN] = s.vpnEnabled; p[K.PROXY] = s.proxyEnabled
            p[K.INTERNET] = s.hasInternet; p[K.UPDATE] = s.lastUpdateMillis
            p[K.GEO_UPDATE] = s.lastGeoUpdateMillis
            if (s.lastError != null) p[K.ERROR] = s.lastError else p.remove(K.ERROR)
        }
    }
}
