package com.example.tunevie.viewmodel

import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.palette.graphics.Palette
import com.example.tunevie.data.repository.PlaybackStatsRepository
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.player.PlaybackRepository
import com.example.tunevie.player.QueueItem
import com.example.tunevie.player.QueueMetadata
import com.example.tunevie.player.QueueSession
import com.example.tunevie.ui.components.states.NowPlayingColors
import com.example.tunevie.ui.components.states.NowPlayingState
import com.example.tunevie.ui.components.states.QueueUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class PlaybackViewModel(
    private val playbackRepository: PlaybackRepository,
    private val playbackStatsRepository: PlaybackStatsRepository
) : ViewModel()
{
    var nowPlayingState by mutableStateOf(NowPlayingState())
        private set

    var currentPositionMs by mutableStateOf(0L)
        private set

    var queueUiState by mutableStateOf(
        QueueUiState(
            queue = emptyList(),
            currentSongId = null,
            queueSize = 0
        )
    )
        private set

    private var lastArtworkPath: String? = null
    private var artworkColorsJob: Job? = null
    private var statisticsSongId: String? = null
    private var playCountJob: Job? = null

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

    fun removeQueueItem(queueItemId: Long)
    {
        playbackRepository.removeQueueItem(queueItemId)
        refreshNowPlayingState()
    }

    fun moveQueueItemToNext(queueItemId: Long)
    {
        playbackRepository.moveQueueItemToNext(queueItemId)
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
                refreshCurrentPosition()
                delay(500.milliseconds)
            }
        }
    }

    private fun refreshNowPlayingState()
    {
        val id = playbackRepository.currentId()
        val queue = playbackRepository.currentQueue()
        val artworkPath =
            queue.firstOrNull { it.song.id == id }
                ?.song
                ?.artworkPath
                ?.takeIf { it.isNotBlank() }
        val previousState = nowPlayingState

        nowPlayingState =
            NowPlayingState(
                id = id,
                title = playbackRepository.currentTitle(),
                artist = playbackRepository.currentArtist(),
                album = playbackRepository.currentAlbum(),
                isPlaying = playbackRepository.isPlaying(),
                currentIndex = playbackRepository.currentMediaItemIndex(),
                queueSize = playbackRepository.queueSize(),
                queueName = playbackRepository.currentQueueName(),
                durationMs = playbackRepository.duration(),
                artworkPath = artworkPath,
                artworkColors = if (artworkPath == previousState.artworkPath) {
                    previousState.artworkColors
                } else {
                    null
                },
                playCount = if (id == previousState.id) previousState.playCount else 0,
                queue = queue,
                repeatMode = playbackRepository.repeatMode()
            )

        refreshCurrentPosition()
        refreshArtworkColors(artworkPath)
        refreshPlayCount(id)

        queueUiState =
            QueueUiState(
                queue = queue,
                currentSongId = playbackRepository.currentQueueId(),
                queueSize = playbackRepository.queueSize()
            )

    }

    private fun refreshCurrentPosition()
    {
        val position = playbackRepository.currentPosition()
        if (position != currentPositionMs)
        {
            currentPositionMs = position
        }
    }

    private fun refreshArtworkColors(artworkPath: String?)
    {
        if (artworkPath == lastArtworkPath)
        {
            return
        }

        lastArtworkPath = artworkPath
        artworkColorsJob?.cancel()
        nowPlayingState = nowPlayingState.copy(artworkColors = null)

        if (artworkPath == null)
        {
            return
        }

        artworkColorsJob =
            viewModelScope.launch {
                val colors = withContext(Dispatchers.Default) {
                    extractArtworkColors(artworkPath)
                }

                if (lastArtworkPath == artworkPath && nowPlayingState.artworkPath == artworkPath)
                {
                    nowPlayingState = nowPlayingState.copy(artworkColors = colors)
                }
            }
    }

    private fun refreshPlayCount(songId: String?)
    {
        if (songId == statisticsSongId)
        {
            return
        }

        statisticsSongId = songId
        playCountJob?.cancel()

        if (songId == null)
        {
            return
        }

        playCountJob =
            viewModelScope.launch {
                val playCount = playbackStatsRepository.playCount(songId)

                if (nowPlayingState.id == songId)
                {
                    nowPlayingState = nowPlayingState.copy(playCount = playCount)
                }
            }
    }

    private fun extractArtworkColors(artworkPath: String): NowPlayingColors?
    {
        val bitmap = BitmapFactory.decodeFile(artworkPath) ?: return null
        val palette = Palette.from(bitmap).generate()
        val dominantColor = palette.getDominantColor(android.graphics.Color.DKGRAY)
        val vibrantColor = palette.getVibrantColor(dominantColor)
        val accent =
            if (Color(vibrantColor).luminance() >= 0.20f) {
                Color(vibrantColor)
            } else {
                palette.lightVibrantSwatch?.let { Color(it.rgb) }
            }

        return NowPlayingColors(
            background = Color(dominantColor),
            accent = accent
        )
    }
}