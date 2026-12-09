package com.example.tunevie.ui.components.states

import androidx.compose.runtime.Immutable
import com.example.tunevie.data.playlists.Playlist

@Immutable
data class CollectionDetailUiState(
    val collectionName: String,
    val collectionId: Long,
    val playlists: List<Playlist>,
    val isEditable : Boolean,
    val artworkPath: String? = null,
)
{
}