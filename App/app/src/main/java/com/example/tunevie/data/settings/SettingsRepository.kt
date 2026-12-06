package com.example.tunevie.data.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository
{
    val apiBaseUrl: Flow<String>

    suspend fun setApiBaseUrl(url: String)

    val playCountThreshold: Flow<Float>

    suspend fun setPlayCountThreshold(threshold: Float)

    suspend fun currentApiBaseUrl(): String
}