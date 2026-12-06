package com.example.tunevie.data.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import com.example.tunevie.data.queues.QueueItemEntity

@Dao
interface QueueItemDao {

    @Query("""
    SELECT *
    FROM QueueItemEntity
    ORDER BY
        sessionId,
        position
    """)
    suspend fun getAll(): List<QueueItemEntity>

    @Insert(onConflict = REPLACE)
    suspend fun upsertAll(items: List<QueueItemEntity>)

    @Query(
    "DELETE FROM QueueItemEntity"
    )
    suspend fun clear()

    @Query("""
    DELETE FROM QueueItemEntity
    WHERE sessionId = :sessionId
    """)
    suspend fun deleteItemsForSession(sessionId: Long)

    @Insert(onConflict = REPLACE)
    suspend fun upsertItems(items: List<QueueItemEntity>)
}