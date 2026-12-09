package com.example.tunevie.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.remote.SyncState
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.data.repository.PlaybackStatsRepository
import com.example.tunevie.data.settings.SettingsRepository
import com.example.tunevie.ui.components.states.SettingsUiState
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class SettingsViewModel(
    private val musicRepository: MusicRepository,
    private val playbackStatsRepository: PlaybackStatsRepository,
    private val settingsRepository: SettingsRepository) : ViewModel()
{
    var uiState by mutableStateOf(
        SettingsUiState()
    )
        private set

    var syncState by mutableStateOf<SyncState>(SyncState.Idle)
        private set


    init
    {
        observeSettings()
        observeStatistics()
    }

    fun updateApiBaseUrl(url: String)
    {
        uiState = uiState.copy(apiBaseUrl = url)
        viewModelScope.launch { settingsRepository.setApiBaseUrl(url) }
    }

    fun setPlayCountThreshold(threshold: Float)
    {
        uiState = uiState.copy(playCountThreshold = threshold)
        viewModelScope.launch { settingsRepository.setPlayCountThreshold(threshold) }
    }

    fun syncLibrary()
    {
        if (uiState.isSyncingLibrary)
        {
            return
        }

        viewModelScope.launch {

            uiState = uiState.copy(isSyncingLibrary = true)

            try
            {
                musicRepository.syncLibrary { current, total, message -> syncState = SyncState.Running(current, total, message) }

                syncState = SyncState.Complete

                uiState = uiState.copy(lastSyncTime = LocalDateTime.now().toString())
            }
            catch (e: Exception)
            {
                Log.e("SettingsViewModel", "Library sync failed", e)
                syncState = SyncState.Failed(e.message ?: "Sync failed")
            }
            finally
            {
                uiState = uiState.copy(isSyncingLibrary = false)
            }
        }
    }

    private fun observeSettings()
    {
        viewModelScope.launch {
            settingsRepository
                .apiBaseUrl
                .collect { uiState = uiState.copy(apiBaseUrl = it) }

            settingsRepository
                .playCountThreshold
                .collect { uiState = uiState.copy(playCountThreshold = it) }
        }
    }

    private fun observeStatistics()
    {
        viewModelScope.launch {
            playbackStatsRepository
                .statisticsSummary()
                .collect { summary ->
                    uiState =
                        uiState.copy(
                            trackedSongs = summary.trackedSongs,
                            totalPlays = summary.totalPlays,
                            totalListeningHours = summary.totalListeningTimeMs / 3_600_000f
                        )
                }
        }
    }
}