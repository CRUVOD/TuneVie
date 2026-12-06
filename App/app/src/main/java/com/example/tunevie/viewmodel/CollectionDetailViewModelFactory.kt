package com.example.tunevie.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tunevie.data.repository.PlaylistRepository

class CollectionDetailViewModelFactory(private val repository: PlaylistRepository) : ViewModelProvider.Factory
{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(CollectionDetailViewModel::class.java))
        {
            return CollectionDetailViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}