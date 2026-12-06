package com.example.tunevie.ui.components.states

import com.example.tunevie.data.remote.LocalSong

sealed interface SongListUiState {

    data object Loading : SongListUiState

    data class Success(
        val songs: List<LocalSong>
    ) : SongListUiState

    data class Error(
        val message: String
    ) : SongListUiState
}