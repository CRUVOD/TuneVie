package com.example.tunevie.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tunevie.data.repository.MusicRepository

class GenreDetailViewModelFactory(private val repository: MusicRepository) : ViewModelProvider.Factory
{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(GenreDetailViewModel::class.java))
        {
            return GenreDetailViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}