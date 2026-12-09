package com.example.tunevie.viewmodel

import android.net.Uri
import android.util.Log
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
import java.io.IOException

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

    var artworkError by mutableStateOf<String?>(null)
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

    fun updateCollectionArtwork(collectionId: Long, uri: Uri)
    {
        viewModelScope.launch {
            try {
                repository.updateCollectionArtwork(collectionId, uri)
            } catch (error: IOException) {
                Log.e("CollectionsViewModel", "Failed to update collection artwork", error)
                artworkError = "Could not update collection artwork."
            } catch (error: SecurityException) {
                Log.e("CollectionsViewModel", "Cannot read collection artwork", error)
                artworkError = "Could not access the selected image."
            }
        }
    }

    fun clearArtworkError()
    {
        artworkError = null
    }

}