package com.example.tunevie.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.data.remote.GenreSummary
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.ui.components.states.SearchFilter
import com.example.tunevie.ui.components.states.SearchUiState
import com.example.tunevie.ui.components.SearchFilterChips
import com.example.tunevie.ui.components.SearchResultsContent
import com.example.tunevie.ui.components.SongAction

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    collections: List<CollectionWithPlaylists>,
    actions: List<SongAction>,
    onAddSongToPlaylist: (Long, String) -> Unit,
    onQueryChanged: (String) -> Unit,
    onFilterChanged: (SearchFilter) -> Unit,
    onSongSelected: (List<LocalSong>, LocalSong) -> Unit,
    onArtistSelected: (ArtistSummary) -> Unit,
    onAlbumSelected: (AlbumSummary) -> Unit,
    onPlaylistSelected: (Playlist) -> Unit,
    onGenreSelected : (GenreSummary) -> Unit,
    modifier: Modifier = Modifier)
{

    Column(modifier = modifier.fillMaxSize())
    {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChanged,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text("Search") },
            singleLine = true
        )

        SearchFilterChips(selectedFilter = uiState.selectedFilter, onFilterChanged = onFilterChanged)

        HorizontalDivider()

        SearchResultsContent(
            uiState = uiState,
            collections = collections,
            actions = actions,
            onAddSongToPlaylist = onAddSongToPlaylist,
            onSongSelected = onSongSelected,
            onArtistSelected = onArtistSelected,
            onAlbumSelected = onAlbumSelected,
            onPlaylistSelected = onPlaylistSelected,
            onGenreSelected = onGenreSelected,
            modifier = Modifier.weight(1f)
        )
    }
}