package com.ipwatch.widget.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IpifyResponse(val ip: String)

@Serializable
data class IpApiCoResponse(
    val ip: String? = null,
    val city: String? = null,
    @SerialName("country_name") val countryName: String? = null,
    val country: String? = null,
    val error: Boolean? = null
)

@Serializable
data class IpWhoIsResponse(
    val ip: String? = null,
    val success: Boolean? = null,
    val city: String? = null,
    val country: String? = null
)

data class GeoInfo(val city: String, val country: String)
