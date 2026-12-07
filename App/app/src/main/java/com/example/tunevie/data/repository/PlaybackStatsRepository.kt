package com.example.tunevie.data.repository

import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.remote.PlaybackStatisticsSummary
import com.example.tunevie.data.settings.SettingsRepository
import com.example.tunevie.player.PlaybackStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private const val SKIP_PROGRESS_THRESHOLD = 0.3f
private const val COMPLETION_PROGRESS_THRESHOLD = 0.9f

class PlaybackStatsRepository(
    private val dao: PlaybackStatsDao,
    private val musicRepository: MusicRepository,
    private val settingsRepository: SettingsRepository)
{
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var trackedSongId: String? = null
    private var trackedSongDuration: Long? = null

    private var playAlreadyRecorded =
        false

    private var previousPositionMs: Long? = null
    private var accumulatedListenTimeMs = 0L

    private var playThreshold = 0.3f

    init
    {
        repositoryScope.launch {
            settingsRepository
                .playCountThreshold
                .collect {
                    playThreshold = it
                }
        }
    }

    suspend fun playCount(songId: String): Int
    {
        return dao.stats(songId)?.playCount ?: 0
    }

    private suspend fun getOrCreate(songId: String): PlaybackStats
    {
        return dao.stats(songId) ?: PlaybackStats(songId = songId)
    }

    suspend fun onObserveNewSong(songId: String, songDuration: Long)
    {
        // Record previous song stats
        checkAndRecordProgress()

        // Move to new song stats tracking
        val stats = getOrCreate(songId)

        dao.upsert(stats.copy(lastPlayedAt = System.currentTimeMillis()))

        trackedSongId = songId
        trackedSongDuration = songDuration
        playAlreadyRecorded = false
        accumulatedListenTimeMs = 0
    }

    suspend fun observePlaybackProgress(currentPosition: Long)
    {
        val songDuration = trackedSongDuration ?: return

        val previous = previousPositionMs

        if (previous != null)
        {
            val delta = currentPosition - previous

            if (delta > 0)
            {
                accumulatedListenTimeMs += delta
            }
        }

        previousPositionMs = currentPosition

        if (playAlreadyRecorded)
        {
            return
        }

        val progress = currentPosition.toFloat() / songDuration

        if (progress >= playThreshold)
        {
            trackedSongId?.let {
                recordPlay(it)
                playAlreadyRecorded = true
            }
        }
    }

    private suspend fun checkAndRecordProgress()
    {
        val songId = trackedSongId ?: return
        val songDuration = trackedSongDuration ?: return

        if (accumulatedListenTimeMs <= 500)
        {
            // We do not count 'almost' immediate skips
            return
        }

        val progress = accumulatedListenTimeMs.toFloat() / songDuration

        if (progress < SKIP_PROGRESS_THRESHOLD)
        {
            recordSongSkip(songId)
        }
        else if (progress > COMPLETION_PROGRESS_THRESHOLD)
        {
            recordSongCompletion(songId)
        }

        recordListenTime(songId, accumulatedListenTimeMs)
    }

    suspend fun recordPlay(songId: String)
    {
        val stats = getOrCreate(songId)
        dao.upsert(stats.copy(playCount = stats.playCount + 1))
    }

    suspend fun recordListenTime(songId: String, accumulatedListenTimeMs: Long)
    {
        val stats = getOrCreate(songId)
        dao.upsert(stats.copy(totalListenTimeMs = stats.totalListenTimeMs + accumulatedListenTimeMs))
    }

    suspend fun recordSongSkip(songId: String)
    {
        val stats = getOrCreate(songId)
        dao.upsert(stats.copy(skipCount = stats.skipCount + 1))
    }

    suspend fun recordSongCompletion(songId: String)
    {
        val stats = getOrCreate(songId)
        dao.upsert(stats.copy(completedCount = stats.completedCount + 1))
    }

    fun mostPlayedSongs(): Flow<List<LocalSong>>
    {
        return dao
            .mostPlayed()
            .map { stats ->
                val songIds = stats.map { it.songId }
                val songs = musicRepository.songsByIds(songIds)
                val songMap =
                    songs.associateBy { it.id }
                songIds.mapNotNull { songMap[it] }
            }
    }

    fun recentlyPlayedSongs(): Flow<List<LocalSong>>
    {
        return dao
            .recentHistory()
            .map { stats ->
                val songIds = stats.map { it.songId }
                val songs = musicRepository.songsByIds(songIds)
                val songMap =
                    songs.associateBy { it.id }
                songIds.mapNotNull { songMap[it] }
            }
    }

    fun statisticsSummary(): Flow<PlaybackStatisticsSummary>
    {
        return combine(
                trackedSongsCount(),
                totalPlayCount(),
                totalListeningTimeMs()
        ) { trackedSongs, totalPlays, totalListeningTimeMs ->
            PlaybackStatisticsSummary(
                trackedSongs = trackedSongs,
                totalPlays = totalPlays,
                totalListeningTimeMs = totalListeningTimeMs
            )
        }
    }

    fun trackedSongsCount(): Flow<Int>
    {
        return dao.trackedSongsCount()
    }

    fun totalPlayCount(): Flow<Int>
    {
        return dao.totalPlays().map { it ?: 0 }
    }

    fun totalListeningTimeMs(): Flow<Long>
    {
        return dao.totalListeningTime().map { it ?: 0 }
    }
}