package com.example.tunevie.ui.components.states

import androidx.media3.common.Player
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.player.QueueItem

data class NowPlayingState(
    val id : String? = "",
    val title: String? = "",
    val artist: String = "",
    val album: String = "",
    val isPlaying: Boolean = false,
    val queueSize: Int = 0,
    val queue: List<QueueItem> = emptyList(),
    val currentIndex: Int = -1,
    val currentPositionMs: Long = 0,
    val durationMs: Long = 0,
    val artwork: ByteArray? = null,
    val repeatMode: Int = Player.REPEAT_MODE_OFF
)
{
    val songs: List<LocalSong>
        get() = queue.map {
            it.song
        }
}