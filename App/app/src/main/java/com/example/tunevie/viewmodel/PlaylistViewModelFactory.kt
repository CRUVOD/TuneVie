package com.example.tunevie.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tunevie.data.repository.PlaylistRepository

class PlaylistViewModelFactory(private val repository: PlaylistRepository) : ViewModelProvider.Factory
{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(PlaylistViewModel::class.java))
        {
            return PlaylistViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}