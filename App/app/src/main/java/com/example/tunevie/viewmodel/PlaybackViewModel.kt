package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.player.PlaybackRepository
import com.example.tunevie.player.QueueItem
import com.example.tunevie.player.QueueMetadata
import com.example.tunevie.player.QueueSession
import com.example.tunevie.ui.components.states.NowPlayingState
import com.example.tunevie.ui.components.states.QueueUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class PlaybackViewModel(private val playbackRepository: PlaybackRepository) : ViewModel()
{
    var nowPlayingState by mutableStateOf(NowPlayingState())
        private set

    var queueUiState by mutableStateOf(
        QueueUiState(
            queue = emptyList(),
            currentSongId = null,
            queueSize = 0
        )
    )
        private set

    init {
        viewModelScope.launch {
            playbackRepository.initialize()

            playbackRepository.addListener(
                object : Player.Listener
                {
                    override fun onIsPlayingChanged(isPlaying: Boolean)
                    {
                        refreshNowPlayingState()
                    }
                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int)
                    {
                        refreshNowPlayingState()
                    }
                    override fun onRepeatModeChanged(repeatMode: Int)
                    {
                        refreshNowPlayingState()
                    }
                }
            )

            startProgressUpdates()
            refreshNowPlayingState()
        }
    }

    val sessions: List<QueueSession>
        get() = playbackRepository.sessions()

    val activeSessionId: Long?
        get() = playbackRepository.activeSessionId()

    fun switchSession(sessionId: Long)
    {
        playbackRepository.switchSession(sessionId)
        refreshNowPlayingState()
    }

    fun renameSession(sessionId: Long, name: String)
    {
        playbackRepository.renameSession(sessionId, name)
    }

    fun deleteSession(session: QueueSession)
    {
        playbackRepository.deleteSession(session.id)
    }

    fun playSong(queue: List<LocalSong>, song: LocalSong, metadata: QueueMetadata)
    {
        val index = queue.indexOfFirst { it.id == song.id }

        if (index == -1)
        {
            return
        }

        playbackRepository.playSong(queue, index, metadata)
        refreshNowPlayingState()
    }

    fun playSongFromQueue(queue: List<QueueItem>, song: QueueItem)
    {
        val index = queue.indexOfFirst { it.id == song.id }

        if (index == -1)
        {
            return
        }

        playbackRepository.playSongFromQueue(queue, index)
        refreshNowPlayingState()
    }

    fun playShuffled(songs: List<LocalSong>, metadata: QueueMetadata)
    {
        playbackRepository.playShuffled(songs, metadata)
        refreshNowPlayingState()
    }

    fun addToQueue(song: LocalSong)
    {
        playbackRepository.addToQueue(song)
        refreshNowPlayingState()
    }

    fun addAllToQueue(songs: List<LocalSong>, metadata: QueueMetadata)
    {
        playbackRepository.addAllToQueue(songs, metadata)
        refreshNowPlayingState()
    }

    fun removeQueueItem(index: Long)
    {
        playbackRepository.removeQueueItem(index)
        refreshNowPlayingState()
    }

    fun clearUpcomingQueue()
    {
        playbackRepository.clearUpcoming()
        refreshNowPlayingState()
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int)
    {
        playbackRepository.moveQueueItem(fromIndex, toIndex)
        refreshNowPlayingState()
    }

    fun shuffleUpcoming()
    {
        playbackRepository.shuffleUpcoming()
        refreshNowPlayingState()
    }

    fun pause()
    {
        playbackRepository.pause()
        refreshNowPlayingState()
    }

    fun resume() {

        playbackRepository.resume()
        refreshNowPlayingState()
    }

    fun next()
    {
        playbackRepository.next()
        refreshNowPlayingState()
    }

    fun previous()
    {
        playbackRepository.previous()
        refreshNowPlayingState()
    }

    fun seekTo(positionMs: Long)
    {
        playbackRepository.seekTo(positionMs)
        refreshNowPlayingState()
    }

    fun playQueueIndex(index: Int)
    {
        playbackRepository.playQueueIndex(index)
        refreshNowPlayingState()
    }

    fun cycleRepeatMode()
    {
        playbackRepository.cycleRepeatMode()
        refreshNowPlayingState()
    }

    private fun startProgressUpdates() {
        viewModelScope.launch {
            while (true) {
                refreshNowPlayingState()
                delay(500.milliseconds)
            }
        }
    }

    private fun refreshNowPlayingState()
    {
        nowPlayingState =
            NowPlayingState(
                id = playbackRepository.currentId(),
                title = playbackRepository.currentTitle(),
                artist = playbackRepository.currentArtist(),
                album = playbackRepository.currentAlbum(),
                isPlaying = playbackRepository.isPlaying(),
                currentIndex = playbackRepository.currentMediaItemIndex(),
                queueSize = playbackRepository.queueSize(),
                currentPositionMs = playbackRepository.currentPosition(),
                durationMs = playbackRepository.duration(),
                artwork = playbackRepository.currentArtwork(),
                queue = playbackRepository.currentQueue(),
                repeatMode = playbackRepository.repeatMode()
            )
        queueUiState =
            QueueUiState(
                queue = playbackRepository.currentQueue(),
                currentSongId = playbackRepository.currentQueueId(),
                queueSize = playbackRepository.queueSize()
            )

    }
}