package com.example.tunevie.ui.components.states

import androidx.compose.runtime.Immutable
import com.example.tunevie.data.remote.LocalSong

@Immutable
data class PlaylistUiState(
    val playlistId: Long,
    val playlistName: String, )
{

}