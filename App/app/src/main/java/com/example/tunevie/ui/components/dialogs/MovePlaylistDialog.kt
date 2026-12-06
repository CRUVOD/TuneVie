package com.example.tunevie.ui.components.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.playlists.PlaylistCollection

@Composable
fun MovePlaylistDialog(
    playlist: Playlist,
    collections: List<PlaylistCollection>,
    onMove: (Long) -> Unit,
    onDismiss: () -> Unit)
{
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Move Playlist") },
        text = {
            LazyColumn {
                items(collections.filter { it.id != playlist.collectionId })
                { collection ->
                    ListItem(
                        headlineContent = { Text(collection.name) },
                        modifier = Modifier.clickable { onMove(collection.id) }
                    )
                }
            }
        },

        confirmButton = {}
    )
}