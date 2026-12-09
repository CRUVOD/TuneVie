package com.example.tunevie.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.playlists.PlaylistCollection
import com.example.tunevie.ui.components.dialogs.DeleteDialog
import com.example.tunevie.ui.components.ArtworkImage
import com.example.tunevie.ui.components.dialogs.MovePlaylistDialog
import com.example.tunevie.ui.components.dialogs.RenameDialog
import com.example.tunevie.ui.components.states.CollectionDetailUiState

@Composable
fun CollectionDetailScreen(
    uiState : CollectionDetailUiState,
    collections: List<PlaylistCollection>,
    onPlaylistSelected: (Playlist) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onRenamePlaylist: (Long, String) -> Unit,
    onDeletePlaylist: (Playlist) -> Unit,
    onMovePlaylist: (Long, Long) -> Unit,
    modifier: Modifier = Modifier) {

    var showCreatePlaylistDialog by remember {
        mutableStateOf(false)
    }

    var playlistName by remember {
        mutableStateOf("")
    }

    var playlistToRename by remember {
        mutableStateOf<Playlist?>(null)
    }

    var playlistToDelete by remember {
        mutableStateOf<Playlist?>(
            null)
    }

    var playlistToMove by remember {
        mutableStateOf<Playlist?>(
            null)
    }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text("Create Playlist") },
            text = {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = {
                        playlistName = it
                    },
                    label = {
                        Text("Playlist Name")
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreatePlaylist(playlistName)
                        playlistName = ""
                        showCreatePlaylistDialog = false
                    }
                ) {
                    Text("Create")
                }
            }
        )
    }

    playlistToRename?.let { playlist ->
        RenameDialog(
            title = "Rename Playlist",
            label = "Playlist Name",
            initialValue = playlist.name,
            onConfirm = { newName ->
                if (
                    newName.isNotBlank() &&
                    newName != playlist.name
                ) {
                    onRenamePlaylist(
                        playlist.id,
                        newName
                    )
                }
                playlistToRename = null
            },
            onDismiss = { playlistToRename = null }
        )
    }

    playlistToMove?.let { playlist ->
        MovePlaylistDialog(
            playlist = playlist,
            collections = collections,
            onMove = { collectionId ->
                onMovePlaylist(playlist.id, collectionId)
                playlistToMove = null
            },
            onDismiss = { playlistToMove = null }
        )
    }

    playlistToDelete?.let { playlist ->
        DeleteDialog(
            title = "Delete Playlist",
            targetName = playlist.name,
            onConfirm = {
                onDeletePlaylist(
                    playlist
                )
                playlistToDelete = null
            },
            onDismiss = { playlistToDelete = null }
        )
    }

    Scaffold(
        floatingActionButton = {
            if (uiState.isEditable)
            {
                FloatingActionButton(
                    onClick = {
                        showCreatePlaylistDialog = true
                    }
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            ArtworkImage(
                artworkPath = uiState.artworkPath,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp).size(120.dp)
            )
            Text(
                text = uiState.collectionName,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp)
            )

            LazyColumn {
                items(uiState.playlists, key = { it.id } ,)
                { playlist ->
                    var expanded by remember {
                        mutableStateOf(false)
                    }
                    ListItem(
                        headlineContent = { Text(playlist.name) },
                        trailingContent = {
                            if (playlist.isEditable)
                            {
                                Box {
                                    IconButton(onClick = { expanded = true })
                                    {
                                        Icon(Icons.Default.MoreVert, contentDescription = null)
                                    }
                                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false })
                                    {
                                        DropdownMenuItem(
                                            text = { Text("Rename") },
                                            onClick = {
                                                expanded = false
                                                playlistToRename = playlist
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Move") },
                                            onClick = {
                                                expanded = false
                                                playlistToMove = playlist
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Delete") },
                                            onClick = {
                                                expanded = false
                                                playlistToDelete = playlist
                                            }
                                        )
                                    }
                                }
                            }


                        },
                        modifier =
                            Modifier.clickable {
                                onPlaylistSelected(playlist)
                            }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}