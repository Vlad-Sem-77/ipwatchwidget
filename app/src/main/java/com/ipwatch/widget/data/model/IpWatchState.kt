package com.ipwatch.widget.data.model

data class IpWatchState(
    val ip: String = "—",
    val city: String = "—",
    val country: String = "—",
    val vpnEnabled: Boolean = false,
    val proxyEnabled: Boolean = false,
    val hasInternet: Boolean = true,
    val lastUpdateMillis: Long = 0L,
    val lastGeoUpdateMillis: Long = 0L,
    val lastError: String? = null
)
