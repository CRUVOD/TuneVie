package com.example.tunevie.ui.components.states

import androidx.compose.runtime.Immutable
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.ui.components.SongAction
import com.example.tunevie.ui.components.SongActionMode
import com.example.tunevie.ui.components.SongCollectionType
import com.example.tunevie.ui.components.sort.SongSortOption
import com.example.tunevie.ui.components.sort.SongSortState
import com.example.tunevie.ui.components.sort.SortDirection

@Immutable
data class SongCollectionUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val songs: List<LocalSong> = emptyList(),
    val songActions: List<SongAction> = emptyList(),
    val type: SongCollectionType? = null,
    val searchQuery: String = "",
    val canSort: Boolean = true,
    val sortState: SongSortState = SongSortState(option = SongSortOption.Title, direction = SortDirection.Ascending),
    val headerArtworkPath: String? = null,
    val actionMode: SongActionMode = SongActionMode.Generic,
)
{
    val hasContent: Boolean
        get() = songs.isNotEmpty()
}