package com.example.tunevie.data.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import com.example.tunevie.data.queues.QueueSessionEntity

@Dao
interface QueueSessionDao {

    @Query(
        "SELECT * FROM QueueSessionEntity"
    )
    suspend fun getAll(): List<QueueSessionEntity>

    @Insert(onConflict = REPLACE)
    suspend fun upsertAll(sessions: List<QueueSessionEntity>)

    @Query(
        "DELETE FROM QueueSessionEntity"
    )
    suspend fun clear()

    @Query("""
    DELETE FROM QueueSessionEntity
    WHERE id = :sessionId
    """)
    suspend fun deleteSession(sessionId: Long)

    @Query("""
    UPDATE QueueSessionEntity
    SET currentIndex = :index,
        currentPositionMs = :position
    WHERE id = :sessionId
    """)
    suspend fun updatePlaybackState(sessionId: Long, index: Int, position: Long)

    @Insert(onConflict = REPLACE)
    suspend fun upsertSession(session: QueueSessionEntity)
}
