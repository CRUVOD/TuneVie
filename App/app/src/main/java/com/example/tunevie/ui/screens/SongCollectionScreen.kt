package com.example.tunevie.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.ui.components.SongAction
import com.example.tunevie.ui.components.SongListContent
import com.example.tunevie.ui.components.sort.SongSortOption
import com.example.tunevie.ui.components.sort.SortDirection
import com.example.tunevie.ui.components.states.SongCollectionUiState

@Composable
fun SongCollectionScreen(
    uiState: SongCollectionUiState,
    collections: List<CollectionWithPlaylists>,
    onSortOptionSelected: (SongSortOption) -> Unit,
    onToggleSortDirection: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    actions: List<SongAction>,
    onPlay: (List<LocalSong>, LocalSong) -> Unit,
    onAddSongToPlaylist: (Long, String) -> Unit,
    onQueueAll: (List<LocalSong>) -> Unit,
    onShuffleAll: (List<LocalSong>) -> Unit,
    modifier: Modifier = Modifier,
    headerContent: (@Composable () -> Unit)? = null)
{
    var showSortMenu by remember {
        mutableStateOf(false)
    }

    Column(modifier = modifier.fillMaxSize())
    {
        Text(
            text = uiState.title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp))

        if (uiState.subtitle.isNotBlank())
        {
            Text(
                text = uiState.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        headerContent?.invoke()

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        )
        {
            FilledTonalIconButton(onClick = { onQueueAll(uiState.songs) })
            {
                Icon(
                    Icons.AutoMirrored.Filled.QueueMusic,
                    contentDescription = "Queue All"
                )
            }

            FilledTonalIconButton(onClick = { onShuffleAll(uiState.songs) })
            {
                Icon(
                    Icons.Default.Shuffle,
                    contentDescription = "Shuffle All"
                )
            }

            if (uiState.canSort)
            {
                Box {
                    FilledTonalButton(onClick = { showSortMenu = true })
                    {
                        Text(uiState.sortState.option.label)
                    }

                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false })
                    {
                        SongSortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically)
                                    {
                                        if (option == uiState.sortState.option)
                                        {
                                            Icon(Icons.Default.Check, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                        }
                                        Text(option.label)
                                    }
                                },
                                onClick = {
                                    onSortOptionSelected(option)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }

                FilledTonalIconButton(onClick = onToggleSortDirection)
                {
                    Icon(
                        if (uiState.sortState.direction == SortDirection.Ascending)
                        {
                            Icons.Default.ArrowUpward
                        }
                        else
                        {
                            Icons.Default.ArrowDownward
                        },

                        contentDescription = "Sort Direction"
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth())
        {
            when
            {
                uiState.isLoading ->
                {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                !uiState.hasContent ->
                {
                    Text(
                        text = "No songs found",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else ->
                {
                    SongListContent(
                        songs = uiState.songs,
                        queue = uiState.songs,
                        collections = collections,
                        actions = actions,
                        onPlay = onPlay,
                        onAddSongToPlaylist = onAddSongToPlaylist,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Surface(tonalElevation = 3.dp)
        {
            OutlinedTextField(
                value =  uiState.searchQuery,
                onValueChange = onSearchQueryChanged,
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null
                    )
                },
                placeholder = { Text("Search this collection...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(4.dp)
            )
        }
    }
}