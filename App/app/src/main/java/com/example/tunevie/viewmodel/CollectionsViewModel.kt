package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.data.playlists.PlaylistCollection
import com.example.tunevie.data.playlists.PlaylistConstants
import com.example.tunevie.data.repository.PlaylistRepository
import kotlinx.coroutines.launch

class CollectionsViewModel(private val repository: PlaylistRepository) : ViewModel()
{
    var collections by mutableStateOf(
        emptyList<PlaylistCollection>()
    )
        private set

    var collectionsWithPlaylists by mutableStateOf(
        emptyList<CollectionWithPlaylists>()
    )
        private set

    init {
        viewModelScope.launch {
            repository
                .observeCollectionsWithPlaylists()
                .collect {
                    collectionsWithPlaylists = it
                    collections =
                        it.map {
                                collectionWithPlaylists ->
                            collectionWithPlaylists.collection
                        }
                }
        }
    }

    fun createCollection(name: String)
    {
        if (name.isBlank())
            return

        viewModelScope.launch {
            repository.createCollection(
                name.trim()
            )
        }
    }

    fun renameCollection(collectionId: Long, newName: String)
    {
        viewModelScope.launch {
            repository.renameCollection(
                collectionId,
                newName.trim()
            )
        }
    }

    fun deleteCollection(collection: PlaylistCollection)
    {
        if (collection.id == PlaylistConstants.DEFAULT_COLLECTION_ID)
        {
            return
        }

        viewModelScope.launch {
            repository.deleteCollection(
                collection
            )
        }
    }

}