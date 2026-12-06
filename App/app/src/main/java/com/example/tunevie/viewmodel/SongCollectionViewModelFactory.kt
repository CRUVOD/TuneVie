package com.example.tunevie.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.data.repository.PlaylistRepository

class SongCollectionViewModelFactory(private val musicRepository: MusicRepository, private val playlistRepository: PlaylistRepository) : ViewModelProvider.Factory
{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(SongCollectionViewModel::class.java))
        {
            return SongCollectionViewModel(musicRepository, playlistRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}