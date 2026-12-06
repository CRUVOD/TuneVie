package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.repository.PlaylistRepository
import com.example.tunevie.ui.components.states.PlaylistUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class PlaylistViewModel (private val repository: PlaylistRepository) : ViewModel()
{
    var uiState by mutableStateOf(
        PlaylistUiState(
            playlistId = 0L,
            playlistName = "",
        )
    )
    private set

    init{
        viewModelScope.launch {
            repository.initialize()
        }
    }

    fun loadPlaylist(playlist: Playlist)
    {
        uiState =
            uiState.copy(
                playlistName = playlist.name,
                playlistId = playlist.id
            )
    }

    fun renamePlaylist(playlistId: Long, newName: String)
    {
        if (newName.isBlank()) {
            return
        }

        viewModelScope.launch {
            repository.renamePlaylist(playlistId, newName.trim())
        }
    }

    fun deletePlaylist(playlist: Playlist)
    {
        viewModelScope.launch {
            repository.deletePlaylist(playlist)
        }
    }

    fun movePlaylistToCollection(playlistId: Long, collectionId: Long)
    {
        viewModelScope.launch {
            repository.movePlaylistToCollection(playlistId, collectionId)
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: String)
    {
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, songId)
        }
    }

    fun removeSongFromPlaylist(targetPlaylistId: Long, songId: String)
    {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(targetPlaylistId, songId)
        }
    }

    fun removeSongFromPlaylist(songId: String)
    {
        if (uiState.playlistId == -1L)
        {
            // Return early if current playlist is nonexistent
            return
        }

        viewModelScope.launch {
            repository.removeSongFromPlaylist(uiState.playlistId, songId)
        }
    }
}