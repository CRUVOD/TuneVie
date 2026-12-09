package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.data.repository.MusicRepository
import kotlinx.coroutines.launch

class ArtistViewModel(private val repository: MusicRepository) : ViewModel()
{
    var artists by mutableStateOf(
    emptyList<ArtistSummary>()
    )
    private set

    var albumArtists by mutableStateOf(
        emptyList<ArtistSummary>()
    )
    private set

    init
    {
        viewModelScope.launch {
            repository.observeArtists().collect { artists = it }
        }
        viewModelScope.launch {
            repository.observeAlbumArtists().collect { albumArtists = it }
        }
    }
}