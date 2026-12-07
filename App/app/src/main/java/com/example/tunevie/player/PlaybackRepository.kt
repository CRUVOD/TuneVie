package com.example.tunevie.player

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.tunevie.data.queues.toQueueOrigin
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.repository.PlaybackStatsRepository
import com.example.tunevie.data.repository.QueueItemDao
import com.example.tunevie.data.repository.QueueSessionDao
import com.example.tunevie.data.repository.SongDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class PlaybackRepository(
    private val context: Context,
    private val songDao: SongDao,
    private val queueSessionDao: QueueSessionDao,
    private val queueItemDao: QueueItemDao,
    private val playbackStatsRepository: PlaybackStatsRepository
)
{
    private var controller: MediaController? = null
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var nextQueueItemId = 0L
    private var nextSessionId = 0L
    private val sessions = mutableStateListOf<QueueSession>()
    private var activeSessionId: Long? = null
    private var suppressHistoryRecording = true

    private var statisticsJob: Job? = null

    suspend fun initialize() {

        val sessionToken =
            SessionToken(
                context,
                ComponentName(
                    context,
                    MusicPlaybackService::class.java
                )
            )

        controller =
            MediaController.Builder(context, sessionToken)
                .buildAsync()
                .await()

        controller?.addListener(
            object : Player.Listener
            {
                override fun onIsPlayingChanged(isPlaying: Boolean)
                {
                    if (isPlaying)
                    {
                        startTrackingCurrentSong()
                    }
                    else
                    {
                        stopTrackingCurrentSong()
                    }
                }
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int)
                {
                    if (suppressHistoryRecording)
                    {
                        return
                    }
                    val songId = mediaItem?.mediaId ?: return
                    val songDuration = mediaItem.mediaMetadata.durationMs ?: return
                    repositoryScope.launch { playbackStatsRepository.onObserveNewSong(songId, songDuration) }
                }
            }
        )

        restoreSessions()

        suppressHistoryRecording = false
    }

    private fun createQueueItem(song: LocalSong): QueueItem
    {
        return QueueItem(id = nextQueueItemId++, song = song)
    }

    private fun createSession(metadata: QueueMetadata, queue: List<QueueItem>): QueueSession
    {
        val session =
            QueueSession(
                id = nextSessionId++,
                metadata = metadata,
                queue = queue
            )

        sessions += session

        saveSession(session)
        saveQueue(session)

        return session
    }

    private suspend fun restoreSessions()
    {
        val sessionEntities = queueSessionDao.getAll()

        val itemEntities = queueItemDao.getAll()

        if (sessionEntities.isEmpty())
        {
            return
        }

        val songsById = songDao.getAllSongsNow().associateBy { it.id }

        sessions.clear()

        sessionEntities.forEach { sessionEntity ->
            val queue =
                itemEntities
                    .filter { it.sessionId == sessionEntity.id }
                    .sortedBy { it.position }
                    .mapNotNull { item ->
                        songsById[item.songId]
                            ?.let { song -> QueueItem(id = item.queueItemId, song = song) }
                    }

            sessions += QueueSession(
                id = sessionEntity.id,
                metadata = QueueMetadata(name = sessionEntity.name, origin = sessionEntity.originType.toQueueOrigin()),
                queue = queue,
                currentIndex = sessionEntity.currentIndex,
                currentPositionMs = sessionEntity.currentPositionMs
                )
        }

        activeSessionId = sessions.firstOrNull()?.id
        nextSessionId = (sessions.maxOfOrNull { it.id } ?: -1L) + 1
        nextQueueItemId = (sessions.flatMap { it.queue }.maxOfOrNull { it.id } ?: -1L) + 1

        activeSession()?.let { session ->
            replaceQueue(
                queue = session.queue,
                currentIndex = session.currentIndex,
                currentPosition = session.currentPositionMs,
                resumePlayback = false
            )
        }
    }

    private fun savePlaybackState()
    {
        val player = controller ?: return
        val sessionId = activeSessionId ?: return
        val currentIndex = player.currentMediaItemIndex
        val currentPosition = player.currentPosition

        repositoryScope.launch {
            queueSessionDao.updatePlaybackState(
                sessionId = sessionId,
                index = currentIndex,
                position = currentPosition
            )
        }
    }

    private fun saveSession(session: QueueSession)
    {
        val entity = session.toEntity()

        repositoryScope.launch {
            queueSessionDao.upsertSession(entity)
        }
    }

    private fun saveQueue(session: QueueSession)
    {
        repositoryScope.launch {
            queueItemDao.deleteItemsForSession(session.id)
            queueItemDao.upsertItems(session.itemEntities())
            queueSessionDao.upsertSession(session.toEntity())
        }
    }

    private fun activeSession(): QueueSession?
    {
        return activeSessionId?.let { id ->
            sessions.firstOrNull { it.id == id }
        }
    }

    fun activeSessionId(): Long? = activeSessionId

    fun sessions(): List<QueueSession>
    {
        return sessions.toList()
    }

    private fun replaceSession(sessionId: Long, transform: (QueueSession) -> QueueSession) : QueueSession?
    {
        val index = sessions.indexOfFirst { it.id == sessionId }

        if (index < 0) {
            return null
        }

        sessions[index] = transform(sessions[index])

        return sessions[index]
    }

    private fun replaceCurrentSession(transformer: (QueueSession) -> QueueSession)
    {
        val index = sessions.indexOfFirst { it.id == activeSessionId }

        if (index < 0) { return }

        sessions[index] = transformer(sessions[index])
    }

    fun switchSession(sessionId: Long)
    {
        val session =
            sessions.firstOrNull { it.id == sessionId }
                ?: return

        activeSessionId = sessionId

        val wasPlaying = controller?.isPlaying ?: false

        replaceQueue(
            queue = session.queue,
            currentIndex = session.currentIndex,
            currentPosition = session.currentPositionMs,
            resumePlayback = wasPlaying
        )

        saveSession(session)
    }

    private fun deleteSessionIfEmpty(sessionId: Long)
    {
        val session = sessions.firstOrNull { it.id == sessionId } ?: return

        if (session.queue.isNotEmpty())
        {
            return
        }
        deleteSession(sessionId)
    }

    fun deleteSession(sessionId: Long)
    {
        val session = sessions.firstOrNull { it.id == sessionId } ?: return

        val deletingActive = sessionId == activeSessionId

        sessions.remove(session)
        repositoryScope.launch {
            queueItemDao.deleteItemsForSession(sessionId)
            queueSessionDao.deleteSession(sessionId)
        }

        if (sessions.isEmpty())
        {
            activeSessionId = null
            controller?.stop()
            controller?.clearMediaItems()
            return
        }

        if (deletingActive)
        {
            switchSession(sessions.last().id)
        }
    }

    fun renameSession(sessionId: Long, newName: String)
    {
        val session = replaceSession(sessionId) { it.copy(metadata = it.metadata.copy(name = newName)) }
        if (session != null)
        {
            saveSession(session)
        }
    }

    fun playSong(queue: List<LocalSong>, index: Int, metadata: QueueMetadata)
    {
        val session = createSession(
            metadata = metadata,
            queue = queue.map(::createQueueItem)
        )

        activeSessionId = session.id

        replaceQueue(
            queue = session.queue,
            currentIndex = index,
            currentPosition = 0L,
            resumePlayback = true
        )

        activeSession()?.let { saveQueue(it)}
    }

    fun playSongFromQueue(queue: List<QueueItem>, index: Int)
    {
        val player = controller ?: return

        replaceQueue(
            queue = queue,
            currentIndex = index,
            currentPosition = 0L,
            resumePlayback = player.isPlaying
        )

        activeSession()?.let { saveQueue(it)}
        savePlaybackState()
    }

    fun playShuffled(songs: List<LocalSong>, metadata: QueueMetadata)
    {
        if (songs.isEmpty()) {
            return
        }

        val shuffledQueue = songs.shuffled()

        playSong(queue = shuffledQueue, index = 0, metadata = metadata)
    }

    fun playShuffledFromQueue(songs: List<QueueItem>)
    {
        if (songs.isEmpty()) {
            return
        }

        val shuffledQueue = songs.shuffled()

        playSongFromQueue(queue = shuffledQueue, index = 0)
    }

    fun pause()
    {
        controller?.pause()
    }

    fun resume()
    {
        controller?.play()
    }

    fun stop()
    {
        controller?.stop()
        savePlaybackState()
    }

    fun next()
    {
        controller?.seekToNextMediaItem()
        savePlaybackState()
    }

    fun previous()
    {
        controller?.seekToPreviousMediaItem()
        savePlaybackState()
    }

    fun seekTo(positionMs: Long)
    {
        controller?.seekTo(positionMs)
        savePlaybackState()
    }

    fun playQueueIndex(index: Int)
    {
        controller?.seekToDefaultPosition(index)
        controller?.play()
        savePlaybackState()
    }

    fun addToQueue(song: LocalSong)
    {
        val session = activeSession()

        if (session == null)
        {
            playSong(
                queue = listOf(song),
                index = 0,
                metadata = QueueMetadata(name = song.title, origin = QueueOrigin.Manual)
            )
            return
        }
        else if (session.queue.isEmpty())
        {
            val newQueue = listOf(createQueueItem(song))
            playSongFromQueue(newQueue, 0)
            activeSession()?.let { saveQueue(it)}
            return
        }

        Log.d("Playback repository", "here")

        controller?.let { player ->
            val insertIndex =
                (player.currentMediaItemIndex + 1).coerceAtMost(session.queue.size)
            player.addMediaItem(insertIndex, song.toMediaItem())
            replaceCurrentSession { session ->
                session.copy(
                    queue = session.queue.toMutableList()
                        .apply { add(insertIndex, createQueueItem(song)) }
                )
            }
            activeSession()?.let { saveQueue(it)}
        }
    }

    fun addAllToQueue(songs: List<LocalSong>, metadata: QueueMetadata)
    {
        val session = activeSession()

        if (session == null)
        {
            playSong(queue = songs, index = 0, metadata)
            return
        }
        else if (session.queue.isEmpty())
        {
            val newQueue = songs.map(::createQueueItem)
            playSongFromQueue(newQueue, 0)
            activeSession()?.let { saveQueue(it)}
            return
        }

        controller?.let { player ->
            val insertIndex = (player.currentMediaItemIndex + 1).coerceAtMost(session.queue.size)
            player.addMediaItems(insertIndex, songs.map { it.toMediaItem() })
            replaceCurrentSession { session ->
                session.copy(
                    queue = session.queue.toMutableList()
                        .apply { addAll(insertIndex, songs.map(::createQueueItem)) })
            }
            activeSession()?.let { saveQueue(it)}
        }
    }

    fun removeQueueItem(queueItemId: Long)
    {
        val session = activeSession() ?: return

        val index = session.queue.indexOfFirst { it.id == queueItemId }

        if (index >= 0)
        {
            removeFromQueue(index)
            activeSession()?.let { saveQueue(it)}
        }

        deleteSessionIfEmpty(session.id)
    }

    // Private function as other classes should access through removeQueueItem instead
    private fun removeFromQueue(index: Int)
    {
        val player = controller ?: return

        val currentIndex = player.currentMediaItemIndex

        val queueSize = player.mediaItemCount

        if (index !in 0 until queueSize)
        {
            return
        }

        val wasCurrent = index == currentIndex

        player.removeMediaItem(index)

        if (queueSize == 1)
        {
            player.stop()
            replaceCurrentSession { it.copy(queue = emptyList()) }
            return
        }

        if (wasCurrent) {
            when {
                index < player.mediaItemCount ->
                    {
                        player.seekTo(index, 0)
                    }

                index > 0 ->
                    {
                        player.seekTo(index - 1, 0)
                    }
            }
        }

        replaceCurrentSession { it.copy(queue = it.queue.toMutableList().apply { removeAt(index) })}
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int)
    {
        val session = activeSession() ?: return

        val queue = session.queue

        if (fromIndex !in queue.indices || toIndex !in queue.indices)
        {
            return
        }

        controller?.moveMediaItem(fromIndex, toIndex)

        val updated = queue.toMutableList()

        val item = updated.removeAt(fromIndex)

        updated.add(toIndex, item)

        replaceCurrentSession { it.copy(queue = updated) }

        activeSession()?.let { saveQueue(it)}
    }

    fun moveQueueItemToNext(queueItemId: Long)
    {
        val player = controller ?: return

        val session = activeSession() ?: return

        val queue = session.queue

        val queueSize = player.mediaItemCount

        val fromIndex = session.queue.indexOfFirst { it.id == queueItemId }

        if (fromIndex !in 0 until queueSize)
        {
            return
        }

        val toIndex = (player.currentMediaItemIndex + 1).coerceAtMost(session.queue.size)

        controller?.moveMediaItem(fromIndex, toIndex)

        val updated = queue.toMutableList()

        val item = updated.removeAt(fromIndex)

        updated.add(toIndex, item)

        replaceCurrentSession { it.copy(queue = updated) }

        activeSession()?.let { saveQueue(it)}
    }

    fun shuffleUpcoming()
    {
        val player = controller ?: return

        val session = activeSession() ?: return

        val currentIndex = player.currentMediaItemIndex

        val queue = session.queue

        if (currentIndex < 0 || currentIndex >= queue.lastIndex)
        {
            return
        }

        val played = queue.take(currentIndex + 1)

        val upcoming = queue.drop(currentIndex + 1).shuffled()

        val shuffledQueue = played + upcoming

        replaceQueue(
            queue = shuffledQueue,
            currentIndex = currentIndex,
            currentPosition = player.currentPosition,
            resumePlayback = player.isPlaying
        )

        activeSession()?.let { saveQueue(it)}
    }

    private fun replaceQueue(queue: List<QueueItem>, currentIndex: Int, currentPosition: Long, resumePlayback: Boolean)
    {
        val player = controller ?: return

        replaceCurrentSession { it.copy(
            queue = queue,
            currentIndex = currentIndex,
            currentPositionMs = currentPosition) }

        player.setMediaItems(
            queue.map { it.song.toMediaItem() },
            currentIndex,
            currentPosition
        )
        player.prepare()
        if (resumePlayback) {
            player.play()
        }
    }

    fun clearQueue()
    {
        val player = controller ?: return
        val session = activeSession() ?: return
        controller?.clearMediaItems()
        replaceCurrentSession { it.copy(queue = emptyList()) }
        activeSession()?.let { saveQueue(it)}
    }

    fun clearUpcoming()
    {
        val player = controller ?: return
        val currentIndex = player.currentMediaItemIndex
        if (currentIndex < 0) { return }
        val session = activeSession() ?: return

        val remainingQueue =
            activeSession()
                ?.queue
                ?.take(currentIndex + 1)
                ?: return

        replaceQueue(
            queue = remainingQueue,
            currentIndex = currentIndex,
            currentPosition = player.currentPosition,
            resumePlayback = player.isPlaying
        )

        activeSession()?.let { saveQueue(it)}
    }

    fun currentId(): String?
    {
        return controller?.currentMediaItem?.mediaId
    }

    fun currentQueueId(): Long?
    {
        val index = controller?.currentMediaItemIndex ?: return null

        val session = activeSession() ?: return null

        return session.queue.getOrNull(index)?.id
    }

    fun currentTitle(): String?
    {
        return controller
            ?.currentMediaItem
            ?.mediaMetadata
            ?.title
            ?.toString()
    }

    fun currentArtist(): String
    {
        return controller
            ?.currentMediaItem
            ?.mediaMetadata
            ?.artist
            ?.toString().toString()
    }

    fun currentAlbum(): String
    {
        return controller
            ?.currentMediaItem
            ?.mediaMetadata
            ?.albumTitle
            ?.toString().toString()
    }

    fun currentArtwork(): ByteArray?
    {
        return controller?.mediaMetadata?.artworkData
    }

    fun isPlaying(): Boolean
    {
        return controller?.isPlaying
            ?: false
    }

    fun currentQueue(): List<QueueItem>
    {
        val session = activeSession() ?: return emptyList()

        return session.queue
    }

    fun currentQueueName(): String
    {
        val session = activeSession() ?: return ""

        return session.metadata.name
    }

    fun currentMediaItemIndex(): Int
    {
        return controller?.currentMediaItemIndex ?: -1
    }

    fun queueSize(): Int
    {
        return controller?.mediaItemCount
            ?: 0
    }

    fun currentPosition(): Long
    {
        return controller?.currentPosition
            ?: 0L
    }

    fun duration(): Long
    {
        val duration =
            controller?.duration ?: 0L
        return when {
            duration < 0L -> 0L
            else -> duration
        }
    }

    fun repeatMode(): Int
    {
        return controller?.repeatMode ?: Player.REPEAT_MODE_OFF
    }

    fun cycleRepeatMode()
    {
        controller?.let {
            it.repeatMode = when (it.repeatMode) {

                Player.REPEAT_MODE_OFF ->
                    Player.REPEAT_MODE_ALL

                Player.REPEAT_MODE_ALL ->
                    Player.REPEAT_MODE_ONE

                else ->
                    Player.REPEAT_MODE_OFF
            }
        }
    }

    fun addListener(listener: Player.Listener)
    {
        controller?.addListener(listener)
    }

    private suspend fun currentPlaybackSnapshot(): PlaybackProgressSnapshot?
    {
        return withContext(Dispatchers.Main.immediate)
        {
            val player = controller ?: return@withContext null

            PlaybackProgressSnapshot(
                currentPosition = player.currentPosition,
                duration = player.duration
            )
        }
    }

    private fun startTrackingCurrentSong()
    {
        if (statisticsJob?.isActive == true)
        {
            return
        }

        statisticsJob =
            repositoryScope.launch {
                while (isActive)
                {
                    currentPlaybackSnapshot()
                        ?.let {
                            playbackStatsRepository.observePlaybackProgress(currentPosition = it.currentPosition,)
                        }
                    delay(1000.milliseconds)
                }
            }
    }

    private fun stopTrackingCurrentSong()
    {
        statisticsJob?.cancel()

        statisticsJob = null
    }
}