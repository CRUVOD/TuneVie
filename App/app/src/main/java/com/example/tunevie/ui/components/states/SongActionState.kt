package com.example.tunevie.ui.components.states

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.player.QueueItem
import com.example.tunevie.ui.components.SongActionTarget

class SongActionState {

    var selectedTarget by mutableStateOf<SongActionTarget?>(null)
        private set
    var playlistSelectionSong by mutableStateOf<LocalSong?>(null)
        private set

    fun openSongActions(song: LocalSong)
    {
        selectedTarget = SongActionTarget(song = song)
    }
    fun closeSongActions()
    {
        selectedTarget = null
    }

    fun openPlaylistSelection(song: LocalSong)
    {
        playlistSelectionSong = song
    }

    fun closePlaylistSelection()
    {
        playlistSelectionSong = null
    }

    fun openQueueActions(queueItem: QueueItem)
    {
        selectedTarget = SongActionTarget(song = queueItem.song, queueItem = queueItem)
    }
}

@Composable
fun rememberSongActionState(): SongActionState
{
    return remember { SongActionState() }
}