package com.example.tunevie.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tunevie.player.PlaybackRepository

class PlaybackViewModelFactory(private val repository: PlaybackRepository) : ViewModelProvider.Factory
{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(PlaybackViewModel::class.java))
        {
            return PlaybackViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}