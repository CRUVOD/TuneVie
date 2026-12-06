package com.example.tunevie.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Delete
import com.example.tunevie.data.repository.PlaylistRepository
import com.example.tunevie.player.PlaybackRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class SongActionFactory(
    private val playbackRepository: PlaybackRepository,
    private val playlistRepository: PlaylistRepository,
    private val scope: CoroutineScope
)
{
    fun addToQueue() =
        SongAction.Immediate(
            label = "Add To Queue",
            icon = Icons.AutoMirrored.Filled.QueueMusic,
            execute = { song -> playbackRepository.addToQueue(song) }
        )

    fun addToPlaylist() =
        SongAction.AddToPlaylist

    fun removeFromPlaylist(playlistId: Long) =
        SongAction.Immediate(
            label = "Remove From Playlist",
            icon = Icons.Default.Delete,
            execute = { song -> scope.launch { playlistRepository.removeSongFromPlaylist(playlistId, song.id) } }
        )

    fun moveItemToNextInQueue() =
        SongAction.QueueAction(
            label = "Play after current song",
            icon = Icons.AutoMirrored.Filled.PlaylistPlay,
            execute = { queueItem -> playbackRepository.moveQueueItemToNext(queueItem.id) }
        )

    fun removeFromQueue() =
        SongAction.QueueAction(
            label = "Remove From Queue",
            icon = Icons.Default.Delete,
            execute = { queueItem -> playbackRepository.removeQueueItem(queueItem.id) }
        )


    fun defaultActions() = listOf(addToQueue(), addToPlaylist())

    fun playlistActions(playlistId: Long, editable: Boolean): List<SongAction>
    {
        return buildList {
            addAll(defaultActions())
            if (editable)
            {
                add(removeFromPlaylist(playlistId))
            }
        }
    }

    fun queueActions() : List<SongAction>
    {
        return buildList {
            add(moveItemToNextInQueue())
            add(removeFromQueue())
            add(addToPlaylist())
        }
    }
}