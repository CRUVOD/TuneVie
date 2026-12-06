package com.example.tunevie.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.data.remote.GenreSummary
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.ui.components.states.SearchFilter
import com.example.tunevie.ui.components.states.SearchUiState
import com.example.tunevie.ui.screens.SongRow

@Composable
fun SearchResultsContent(
    uiState: SearchUiState,
    collections: List<CollectionWithPlaylists>,
    actions: List<SongAction>,
    onAddSongToPlaylist: (Long, String) -> Unit,
    onSongSelected: (List<LocalSong>, LocalSong) -> Unit,
    onArtistSelected: (ArtistSummary) -> Unit,
    onAlbumSelected: (AlbumSummary) -> Unit,
    onPlaylistSelected: (Playlist) -> Unit,
    onGenreSelected : (GenreSummary) -> Unit,
    modifier: Modifier = Modifier)
{

    if (uiState.query.isBlank()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center)
        {
            Text("Start typing to search")
        }

        return
    }

    when (uiState.selectedFilter) {

        SearchFilter.SONGS -> {

            if (uiState.songs.isEmpty())
            {
                EmptyResults()

            } else {
                SongListContent(
                    songs = uiState.songs,
                    queue = uiState.songs,
                    collections = collections,
                    actions = actions,
                    onPlay = onSongSelected,
                    onAddSongToPlaylist = onAddSongToPlaylist,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        SearchFilter.ARTISTS -> {

            if (uiState.artists.isEmpty())
            {
                EmptyResults()

            }
            else
            {
                LazyColumn(modifier = modifier)
                {
                    items(uiState.artists, key = { it.artist })
                    { artist ->
                        ListItem(
                            headlineContent = { Text(artist.artist) },
                            supportingContent = { Text("${artist.songCount} songs") },
                            modifier = Modifier.clickable { onArtistSelected(artist) }
                        )
                    }
                }
            }
        }

        SearchFilter.ALBUMS -> {

            if (uiState.albums.isEmpty())
            {
                EmptyResults()

            }
            else
            {
                LazyColumn(modifier = modifier)
                {
                    items(uiState.albums, key = { "${it.displayArtist}-${it.album}" }
                    ) { album ->
                        ListItem(
                            headlineContent = { Text(album.album) },
                            supportingContent = { Text(album.displayArtist) },
                            modifier = Modifier.clickable { onAlbumSelected(album) }
                        )
                    }
                }
            }
        }

        SearchFilter.PLAYLISTS -> {
            if (uiState.playlists.isEmpty())
            {
                EmptyResults()
            }
            else
            {
                LazyColumn(modifier = modifier)
                {
                    items(uiState.playlists, key = { it.id })
                    { playlist ->
                        ListItem(
                            headlineContent = { Text(playlist.name) },
                            modifier = Modifier.clickable { onPlaylistSelected(playlist) }
                        )
                    }
                }
            }
        }

        SearchFilter.GENRES -> {
            if (uiState.genres.isEmpty())
            {
                EmptyResults()
            }
            else
            {
                LazyColumn(modifier = modifier)
                {
                    items(uiState.genres, key = { it.genre })
                    { genre ->
                        ListItem(
                            headlineContent = { Text(genre.genre) },
                            modifier = Modifier.clickable { onGenreSelected(genre) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyResults() {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment =
            Alignment.Center
    ) {

        Text(
            "No results found"
        )
    }
}