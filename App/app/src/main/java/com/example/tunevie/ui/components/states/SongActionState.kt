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

    var actionTargets by mutableStateOf<List<SongActionTarget>?>(null)
        private set
    var selectedTargets by mutableStateOf<List<SongActionTarget>>(emptyList())
        private set
    var playlistSelectionSongs by mutableStateOf<List<LocalSong>?>(null)
        private set

    fun openSongActions(song: LocalSong)
    {
        openActions(listOf(SongActionTarget(song = song)))
    }

    fun openQueueActions(queueItem: QueueItem)
    {
        openActions(listOf(SongActionTarget(song = queueItem.song, queueItem = queueItem)))
    }

    fun openSelectionActions()
    {
        if (selectedTargets.isNotEmpty())
        {
            openActions(selectedTargets)
        }
    }

    private fun openActions(targets: List<SongActionTarget>)
    {
        actionTargets = targets
    }

    fun closeSongActions()
    {
        actionTargets = null
    }

    fun openPlaylistSelection(songs: List<LocalSong>)
    {
        playlistSelectionSongs = songs
    }

    fun closePlaylistSelection()
    {
        playlistSelectionSongs = null
    }

    fun toggleSelection(target: SongActionTarget)
    {
        val isSelected = selectedTargets.any { it.selectionKey() == target.selectionKey() }
        selectedTargets =
            if (isSelected)
            {
                selectedTargets.filterNot { it.selectionKey() == target.selectionKey() }
            }
            else
            {
                selectedTargets + target
            }
    }

    fun isSelected(target: SongActionTarget): Boolean
    {
        return selectedTargets.any { it.selectionKey() == target.selectionKey() }
    }

    fun retainSelection(targets: List<SongActionTarget>)
    {
        val availableKeys = targets.mapTo(mutableSetOf()) { it.selectionKey() }
        selectedTargets = selectedTargets.filter { it.selectionKey() in availableKeys }
    }

    fun selectRange(orderedTargets: List<SongActionTarget>)
    {
        val selectedKeys = selectedTargets.mapTo(mutableSetOf()) { it.selectionKey() }
        val selectedIndices = orderedTargets.indices.filter { index ->
            orderedTargets[index].selectionKey() in selectedKeys
        }

        if (selectedIndices.size < 2)
        {
            return
        }

        val firstIndex = selectedIndices.first()
        val lastIndex = selectedIndices.last()
        selectedTargets = orderedTargets.subList(firstIndex, lastIndex + 1)
    }

    fun clearSelection()
    {
        selectedTargets = emptyList()
    }

    private fun SongActionTarget.selectionKey(): String
    {
        return queueItem?.let { "queue:${it.id}" } ?: "song:${song.id}"
    }
}

@Composable
fun rememberSongActionState(): SongActionState
{
    return remember { SongActionState() }
}