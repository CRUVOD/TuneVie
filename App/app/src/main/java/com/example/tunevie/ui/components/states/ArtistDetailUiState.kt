package com.example.tunevie.ui.components.states

import androidx.compose.runtime.Immutable
import com.example.tunevie.data.remote.LocalSong

@Immutable
data class ArtistDetailUiState(
    val artistName: String,
    val songs: List<LocalSong>
)
{
    fun toSongCollectionUiState(): SongCollectionUiState {
        return SongCollectionUiState(
            title = artistName,
            subtitle = "${songs.size} songs",
            songs = songs
        )
    }
}