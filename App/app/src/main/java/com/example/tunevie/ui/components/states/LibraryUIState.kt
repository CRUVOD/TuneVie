package com.example.tunevie.ui.components.states

import com.example.tunevie.data.remote.LocalSong

data class LibraryUiState(
    val songs: List<LocalSong> = emptyList(),
    val searchQuery: String = ""
)
{}