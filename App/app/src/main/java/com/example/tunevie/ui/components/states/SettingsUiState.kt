package com.example.tunevie.ui.components.states

data class SettingsUiState(

    val isSyncingLibrary: Boolean = false,

    val apiBaseUrl: String = "",

    val lastSyncTime: String? = null,

    val statisticsEnabled: Boolean = true,

    val playCountThreshold: Float = 0.30f,

    val trackedSongs: Int = 0,

    val totalPlays: Int = 0,

    val totalListeningHours: Float = 0f,
)