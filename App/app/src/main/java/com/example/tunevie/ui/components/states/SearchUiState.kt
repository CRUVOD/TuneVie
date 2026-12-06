package com.example.tunevie.ui.components.states

import androidx.compose.runtime.Immutable
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.data.remote.GenreSummary
import com.example.tunevie.data.remote.LocalSong

enum class SearchFilter {
    SONGS,
    ARTISTS,
    ALBUMS,
    PLAYLISTS,
    GENRES,
}

@Immutable
data class SearchUiState(
    val query: String = "",
    val selectedFilter: SearchFilter = SearchFilter.SONGS,
    val songs: List<LocalSong> = emptyList(),
    val artists: List<ArtistSummary> = emptyList(),
    val albums: List<AlbumSummary> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val genres: List<GenreSummary> = emptyList(),
    val isSearching: Boolean = false
)
