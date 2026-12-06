package com.example.tunevie.data.repository

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.tunevie.player.PlaybackStats
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaybackStatsDao
{
    @Upsert
    suspend fun upsert(playbackStats: PlaybackStats)

    @Query("""
        SELECT *
        FROM PlaybackStats
        WHERE songId = :songId
        LIMIT 1
    """)
    suspend fun stats(songId: String): PlaybackStats?

    @Query(
        """
    SELECT *
    FROM PlaybackStats
    ORDER BY lastPlayedAt DESC
    LIMIT 400
    """
    )
    fun recentHistory(): Flow<List<PlaybackStats>>

    @Query("""
    SELECT *
    FROM PlaybackStats
    WHERE playCount > 0
    ORDER BY playCount DESC,
             lastPlayedAt DESC
    LIMIT 400
    """)
    fun mostPlayed(): Flow<List<PlaybackStats>>

//    @Query("""
//    SELECT *
//    FROM PlaybackStats
//    ORDER BY totalListenTimeMs DESC
//    LIMIT 50
//    """)
//    fun mostListened()
//
//    @Query("""
//    SELECT *
//    FROM PlaybackStats
//    ORDER BY completedCount DESC
//    LIMIT 50
//    """)
//    fun mostCompleted()

//    @Query("""
//    SELECT *
//    FROM PlaybackStats
//    ORDER BY skipCount DESC
//    LIMIT 50
//    """)
//    fun mostSkipped()

    @Query("""
    SELECT COUNT(*)
    FROM PlaybackStats
    """)
    fun trackedSongsCount(): Flow<Int>

    @Query("""
    SELECT SUM(totalListenTimeMs)
    FROM PlaybackStats
    """)
    fun totalListeningTime(): Flow<Long?>

    @Query("""
    SELECT SUM(playCount)
    FROM PlaybackStats
    """)
    fun totalPlays(): Flow<Int?>
}
