package com.example.tunevie.ui.components

import androidx.compose.runtime.Composable
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.ui.components.dialogs.AddToPlaylistDialog
import com.example.tunevie.ui.components.dialogs.SongActionsDialog
import com.example.tunevie.ui.components.states.SongActionState

@Composable
fun SongActionHost(
    state: SongActionState,
    collections: List<CollectionWithPlaylists>,
    actions: List<SongAction>,
    onAddSongToPlaylist: (
        playlistId: Long,
        songId: String
    ) -> Unit
)
{
    state.selectedTarget?.let { target ->
        SongActionsDialog(
            song = target.song,
            actions = actions,
            onActionSelected = { action ->
                when (action) {
                    SongAction.AddToPlaylist -> { state.openPlaylistSelection(target.song) }

                    is SongAction.Immediate -> { action.execute(target.song)
                        state.closeSongActions()
                    }

                    is SongAction.QueueAction -> {
                        target.queueItem?.let {
                            action.execute(it)
                            state.closeSongActions()
                        }
                    }
                }
            },

            onDismiss = { state.closeSongActions() }
        )
    }

    state.playlistSelectionSong?.let { song ->
        AddToPlaylistDialog(
            collections = collections,
            onPlaylistSelected = { playlist ->
                onAddSongToPlaylist(playlist.id, song.id)
                state.closePlaylistSelection()
            },

            onDismiss = { state.closePlaylistSelection() }
        )
    }
}