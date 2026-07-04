package com.ipwatch.widget.network

import com.ipwatch.widget.data.model.IpApiCoResponse
import com.ipwatch.widget.data.model.IpWhoIsResponse
import com.ipwatch.widget.data.model.IpifyResponse
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface IpifyApi {
    @GET("/")
    suspend fun getIp(@Query("format") format: String = "json"): IpifyResponse
}

interface IpApiCoApi {
    @GET("json/")
    suspend fun getGeo(): IpApiCoResponse
}

interface IpWhoIsApi {
    @GET("/")
    suspend fun getGeo(): IpWhoIsResponse
}

object ApiClients {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val contentType = "application/json".toMediaType()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private fun retrofit(baseUrl: String) = Retrofit.Builder()
        .baseUrl(baseUrl).client(okHttpClient)
        .addConverterFactory(json.asConverterFactory(contentType))
        .build()

    val ipifyApi: IpifyApi by lazy { retrofit("https://api.ipify.org/").create(IpifyApi::class.java) }
    val ipApiCoApi: IpApiCoApi by lazy { retrofit("https://ipapi.co/").create(IpApiCoApi::class.java) }
    val ipWhoIsApi: IpWhoIsApi by lazy { retrofit("https://ipwho.is/").create(IpWhoIsApi::class.java) }
}
