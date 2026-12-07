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
    val queueName: String = "",
    val currentIndex: Int = -1,
    val durationMs: Long = 0,
    val artworkPath: String? = null,
    val artworkColors: NowPlayingColors? = null,
    val playCount: Int = 0,
    val repeatMode: Int = Player.REPEAT_MODE_OFF
)
{
    val songs: List<LocalSong>
        get() = queue.map {
            it.song
        }
}