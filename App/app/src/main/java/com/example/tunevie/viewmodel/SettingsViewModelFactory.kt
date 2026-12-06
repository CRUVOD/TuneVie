package com.example.tunevie.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.data.repository.PlaybackStatsRepository
import com.example.tunevie.data.repository.PlaylistRepository
import com.example.tunevie.data.settings.SettingsRepository

class SettingsViewModelFactory(private val musicRepository: MusicRepository, private val playbackStatsRepository: PlaybackStatsRepository, private val settingsRepository: SettingsRepository) : ViewModelProvider.Factory
{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java))
        {
            return SettingsViewModel(musicRepository, playbackStatsRepository, settingsRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}