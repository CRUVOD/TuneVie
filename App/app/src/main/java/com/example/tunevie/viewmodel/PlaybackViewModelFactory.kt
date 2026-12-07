package com.example.tunevie.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tunevie.data.repository.PlaybackStatsRepository
import com.example.tunevie.player.PlaybackRepository

class PlaybackViewModelFactory(
    private val repository: PlaybackRepository,
    private val playbackStatsRepository: PlaybackStatsRepository
) : ViewModelProvider.Factory
{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(PlaybackViewModel::class.java))
        {
            return PlaybackViewModel(repository, playbackStatsRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}