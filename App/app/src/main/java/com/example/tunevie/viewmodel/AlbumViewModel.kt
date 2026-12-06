package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.tunevie.data.remote.AlbumSummary
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.repository.MusicRepository
import kotlinx.coroutines.launch

class AlbumViewModel (private val repository: MusicRepository) : ViewModel()
{
    var albums by mutableStateOf(
        emptyList<AlbumSummary>()
    )
        private set

    init {
        viewModelScope.launch {
            repository.observeAlbums()
                .collect {
                    albums = it
                }
        }
    }
}