package com.example.tunevie.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tunevie.data.repository.MusicRepository

class AlbumViewModelFactory(private val repository: MusicRepository) : ViewModelProvider.Factory
{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(AlbumViewModel::class.java))
        {
            return AlbumViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}