package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.ui.components.states.SongListUiState
import kotlinx.coroutines.launch
import com.example.tunevie.data.remote.SyncState

class SongListViewModel(private val repository: MusicRepository) : ViewModel()
{
    var uiState by mutableStateOf<SongListUiState>(SongListUiState.Loading)
        private set

    var syncState by mutableStateOf<SyncState>(SyncState.Idle)
        private set

    var searchQuery by mutableStateOf("")

    init {
        observeSongs()
    }

    private fun observeSongs() {
        viewModelScope.launch {
            repository.observeSongs()
                .collect { songs -> uiState = SongListUiState.Success(songs) }
        }
    }

    fun currentSongs(): List<LocalSong> {
        return when (val state = uiState) {
            is SongListUiState.Success ->
                state.songs

            else ->
                emptyList()
        }
    }

    fun synchronize()
    {
        viewModelScope.launch {
            try
            {
                repository.syncLibrary { current, total, message -> syncState = SyncState.Running(current, total, message) }
                syncState = SyncState.Complete
            }
            catch (e: Exception)
            {
                syncState = SyncState.Failed(e.message ?: "Sync failed")
            }
        }
    }


    fun refresh() {
        viewModelScope.launch {

            try {
                repository.refreshLibrary()

            } catch (e: Exception) {
                syncState =
                    SyncState.Failed(
                        e.message ?: "Sync failed"
                    )
            }
        }
    }

    fun updateSearchQuery(query: String)
    {
        searchQuery = query

        observeSearchResults(query)
    }

    private fun observeSearchResults(query: String)
    {
        viewModelScope.launch {
            if (query.isBlank())
            {
                repository.observeSongs().collect { songs -> uiState = SongListUiState.Success(songs) }
            }
            repository.searchSongs(query)
                .collect { songs ->
                    uiState =
                        SongListUiState.Success(
                            songs
                        )
                }
        }
    }
}
