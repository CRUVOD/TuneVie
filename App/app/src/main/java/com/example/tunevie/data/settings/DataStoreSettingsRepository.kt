package com.example.tunevie.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.first

private const val DEFAULT_BASE_URL =
    "http://192.168.1.104:8080/"

class DataStoreSettingsRepository(
    private val dataStore:
    DataStore<Preferences>,
) : SettingsRepository
{
    override val apiBaseUrl =
        dataStore.data.map {
            it[PreferencesKeys.API_BASE_URL] ?: DEFAULT_BASE_URL
        }

    override suspend fun setApiBaseUrl(url: String)
    {
        dataStore.edit {
            it[PreferencesKeys.API_BASE_URL] = url
        }
    }

    override val playCountThreshold =
        dataStore.data.map {
            it[PreferencesKeys.PLAY_COUNT_THRESHOLD] ?: 0.30f
        }

    override suspend fun setPlayCountThreshold(threshold: Float)
    {
        dataStore.edit {
            it[PreferencesKeys.PLAY_COUNT_THRESHOLD] = threshold
        }
    }

    override suspend fun currentApiBaseUrl(): String
    {
        return apiBaseUrl.first()
    }
}