package com.example.tunevie.data.settings

import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey


object PreferencesKeys
{
    val API_BASE_URL =
        stringPreferencesKey(
            "api_base_url"
        )

    val PLAY_COUNT_THRESHOLD =
        floatPreferencesKey(
            "play_count_threshold"
        )
}