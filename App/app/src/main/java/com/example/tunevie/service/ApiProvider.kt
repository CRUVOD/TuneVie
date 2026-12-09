package com.example.tunevie.service

import com.example.tunevie.data.settings.SettingsRepository
import com.squareup.moshi.FromJson
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.time.LocalDate

private object LocalDateJsonAdapter
{
    @FromJson
    fun fromJson(value: String): LocalDate = LocalDate.parse(value)

    @ToJson
    fun toJson(value: LocalDate): String = value.toString()
}

class ApiProvider(private val settingsRepository: SettingsRepository)
{
    private var activeBaseUrl = ""

    private var activeApi: MusicApi? = null

    private val logging =
        HttpLoggingInterceptor().apply {

            level =
                HttpLoggingInterceptor
                    .Level
                    .BODY
        }

    private val moshi =
        Moshi.Builder()
            .add(LocalDateJsonAdapter)
            .add(
                KotlinJsonAdapterFactory()
            )
            .build()

    suspend fun api(): MusicApi
    {
        val baseUrl = settingsRepository.currentApiBaseUrl()

        if (activeApi != null && activeBaseUrl == baseUrl)
        {
            return activeApi!!
        }

        activeBaseUrl = baseUrl

        activeApi = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build()
            )
            .addConverterFactory(
                MoshiConverterFactory
                    .create(moshi)
            )
            .build()
            .create(
                MusicApi::class.java
            )

        return activeApi!!
    }
}