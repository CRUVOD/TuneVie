package com.example.tunevie.ui.components.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.data.playlists.Playlist
import kotlin.collections.forEach


@Composable
fun AddToPlaylistDialog(
    collections: List<CollectionWithPlaylists>,
    onPlaylistSelected: (Playlist) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Add To Playlist")
        },
        text = {
            LazyColumn {
                collections.forEach { collectionWithPlaylists ->
                    item {
                        Text(
                            text = collectionWithPlaylists.collection.name,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(
                                top = 8.dp,
                                bottom = 4.dp
                            )
                        )
                    }
                    items(
                        collectionWithPlaylists.playlists,
                        key = { it.id }
                    ) { playlist ->
                        if (playlist.isEditable)
                        {
                            ListItem(
                                headlineContent = {
                                    Text(
                                        text = playlist.name
                                    )
                                },
                                modifier = Modifier
                                    .clickable {
                                        onPlaylistSelected(
                                            playlist
                                        )
                                    }
                                    .padding(start = 16.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
