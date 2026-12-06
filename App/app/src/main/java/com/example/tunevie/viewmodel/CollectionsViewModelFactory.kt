package com.example.tunevie.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tunevie.data.repository.PlaylistRepository

class CollectionsViewModelFactory(private val repository: PlaylistRepository) : ViewModelProvider.Factory
{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(CollectionsViewModel::class.java))
        {
            return CollectionsViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}