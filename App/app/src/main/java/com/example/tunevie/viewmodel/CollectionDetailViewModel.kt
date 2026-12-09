package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.repository.PlaylistRepository
import kotlinx.coroutines.Job
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.playlists.PlaylistCollection
import com.example.tunevie.data.playlists.PlaylistConstants
import com.example.tunevie.ui.components.states.CollectionDetailUiState
import kotlinx.coroutines.launch

class CollectionDetailViewModel(private val repository: PlaylistRepository) : ViewModel()
{
    var uiState by mutableStateOf(
        CollectionDetailUiState(
            collectionName = "",
            collectionId = -1,
            playlists = emptyList(),
            isEditable = true,
        )
    )
        private set

    private var currentCollectionId = PlaylistConstants.DEFAULT_COLLECTION_ID

    private var currentJob: Job? = null

    fun loadCollection(collection: PlaylistCollection)
    {
        uiState = uiState.copy(
            collectionName = collection.name,
            collectionId =  collection.id,
            isEditable = collection.isEditable,
            artworkPath = collection.artworkPath
        )

        currentJob?.cancel()

        currentJob =
            viewModelScope.launch {
                repository
                    .playlistsForCollection(
                        collection.id
                    )
                    .collect {
                        uiState = uiState.copy(playlists = it)
                    }
            }
    }

    fun createPlaylist(name: String)
    {
        viewModelScope.launch {
            repository.createPlaylist(
                collectionId = currentCollectionId,
                name = name
            )
        }
    }
}