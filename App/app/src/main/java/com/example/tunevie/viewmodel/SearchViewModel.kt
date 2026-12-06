package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.data.repository.PlaylistRepository
import com.example.tunevie.ui.components.states.SearchFilter
import com.example.tunevie.ui.components.states.SearchUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SearchViewModel(
    private val musicRepository: MusicRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel()
{
    var uiState by mutableStateOf(
        SearchUiState()
    )
        private set

    fun setFilter(filter: SearchFilter)
    {
        uiState = uiState.copy(selectedFilter = filter)
    }

    private var searchJob: Job? = null

    fun updateQuery(query: String)
    {
        uiState = uiState.copy(query = query)

        searchJob?.cancel()

        searchJob =
            viewModelScope.launch {
                delay(300.milliseconds)
                performSearch(query.trim())
            }
    }

    suspend fun performSearch(query: String)
    {
        val songs =
            musicRepository
                .searchSongs(query)
                .first()

        val artists =
            musicRepository
                .searchArtists(query)
                .first()

        val albums =
            musicRepository
                .searchAlbums(query)
                .first()

        val playlists =
            playlistRepository
                .searchPlaylists(query)
                .first()

        val genres =
            musicRepository
                .searchGenres(query)
                .first()

        uiState =
            uiState.copy(
                songs = songs,
                artists = artists,
                albums = albums,
                playlists = playlists,
                genres = genres,
                isSearching = false
            )
    }
}