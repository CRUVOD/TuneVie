package com.example.tunevie.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.tunevie.ui.components.states.SongListUiState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.remote.SyncState
import com.example.tunevie.ui.components.ArtworkImage
import com.example.tunevie.ui.components.SongAction
import com.example.tunevie.ui.components.SongListContent
import com.example.tunevie.ui.components.dialogs.SyncProgressDialog
import com.example.tunevie.ui.components.formatDuration

@Composable
fun SongListScreen(
    uiState: SongListUiState,
    syncState: SyncState,
    collections: List<CollectionWithPlaylists>,
    onPlay: (
        queue: List<LocalSong>,
        song: LocalSong
    ) -> Unit,
    onAddSongToPlaylist: (Long, String) -> Unit,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    songActions: List<SongAction>,
    modifier: Modifier = Modifier)
{
    SyncProgressDialog(syncState)

    Column(
        modifier = modifier
    ) {
        when (uiState) {
            SongListUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is SongListUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = uiState.message)
                }
            }
            is SongListUiState.Success -> {
                SongListContent(
                    songs = uiState.songs,
                    queue = uiState.songs,
                    collections = collections,
                    actions = songActions,
                    onPlay = onPlay,
                    onAddSongToPlaylist = onAddSongToPlaylist,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun SongRow(
    song: LocalSong,
    onPlay: () -> Unit,
    onActions: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    dragHandle: (@Composable () -> Unit)? = null,
    isDragging: Boolean = false,
    compact: Boolean = false
) {
    val artworkSize =
        if (compact) 42.dp else 48.dp
    val artworkSpacing =
        if (compact) 8.dp else 12.dp
    val shape = RoundedCornerShape(8.dp)
    val borderModifier = if (isHighlighted) {
        Modifier.border(
            width = 2.dp,
            color = MaterialTheme.colorScheme.primary,
            shape = shape
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDragging) 8.dp else 0.dp,
                shape = shape
            )
            .clip(shape)
            .background(
                if (isDragging) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    Color.Transparent
                }
            )
            .then(borderModifier)
            .clickable(onClick = onPlay)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        dragHandle?.invoke()

        Spacer(Modifier.width(8.dp))

        ArtworkImage(
            artworkPath = song.artworkPath,
            modifier = Modifier.size(artworkSize).clip(RoundedCornerShape(6.dp))
        )

        Spacer(Modifier.width(artworkSpacing))

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        )
        {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp))
            {
                Text(text = song.title,
                    style =
                        if (compact) { MaterialTheme.typography.bodyLarge}
                        else { MaterialTheme.typography.bodyLarge },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color =
                        if (isHighlighted) { MaterialTheme.colorScheme.primary }
                        else { MaterialTheme.colorScheme.onSurface }
                )

                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (song.album.isNotBlank()) {
                    Text(
                        text = song.album,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant
                            .copy(alpha = 0.75f)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End)
            {
                Text(
                    text = formatDuration( song.durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(onClick = onActions) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More actions for ${song.title}"
            )
        }
    }
}