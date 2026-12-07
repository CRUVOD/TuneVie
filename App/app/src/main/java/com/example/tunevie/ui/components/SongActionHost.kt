package com.example.tunevie.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.TabUnselected
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.ui.components.dialogs.AddToPlaylistDialog
import com.example.tunevie.ui.components.dialogs.SongActionsDialog
import com.example.tunevie.ui.components.states.SongActionState

@Composable
fun SongActionHost(
    state: SongActionState,
    orderedTargets: List<SongActionTarget>,
    collections: List<CollectionWithPlaylists>,
    actions: List<SongAction>,
    onAddSongToPlaylist: (
        playlistId: Long,
        songId: String
    ) -> Unit
)
{
    if (state.selectedTargets.isNotEmpty())
    {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${state.selectedTargets.size} selected")
            Row {
                IconButton(onClick = state::clearSelection) {
                    Icon(
                        imageVector = Icons.Default.Deselect,
                        contentDescription = "Deselect",
                    )
                }
                IconButton(
                    onClick = { state.selectRange(orderedTargets) },
                    enabled = state.selectedTargets.size >= 2
                ) {
                    Icon(
                        imageVector = Icons.Default.SelectAll,
                        contentDescription = "Select Range",
                    )
                }
                IconButton(onClick = state::openSelectionActions) {
                    Icon(
                        imageVector = Icons.Default.Task,
                        contentDescription = "Actions",
                    )
                }
            }
        }
    }

    state.actionTargets?.let { targets ->
        val target = targets.first()
        SongActionsDialog(
            song = target.song,
            title = if (targets.size > 1) "${targets.size} songs selected" else target.song.title,
            actions = actions,
            onActionSelected = { action ->
                when (action) {
                    SongAction.AddToPlaylist -> {
                        state.openPlaylistSelection(targets.map { it.song })
                        state.closeSongActions()
                    }

                    is SongAction.Immediate -> {
                        targets.forEach { action.execute(it.song) }
                        state.closeSongActions()
                        state.clearSelection()
                    }

                    is SongAction.QueueAction -> {
                        targets.mapNotNull { it.queueItem }.forEach(action.execute)
                        state.closeSongActions()
                        state.clearSelection()
                    }
                }
            },

            onDismiss = { state.closeSongActions() }
        )
    }

    state.playlistSelectionSongs?.let { songs ->
        AddToPlaylistDialog(
            collections = collections,
            onPlaylistSelected = { playlist ->
                songs.forEach { song -> onAddSongToPlaylist(playlist.id, song.id) }
                state.closePlaylistSelection()
                state.clearSelection()
            },

            onDismiss = { state.closePlaylistSelection() }
        )
    }
}