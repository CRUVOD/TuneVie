package com.example.tunevie.player

import com.example.tunevie.data.queues.QueueItemEntity
import com.example.tunevie.data.queues.QueueSessionEntity

data class QueueSession(
    val id: Long,
    val metadata: QueueMetadata,
    val queue: List<QueueItem>,
    val currentIndex: Int = 0,
    val currentPositionMs: Long = 0L
)
{
    val songCount: Int get() = queue.size
    val totalDurationMs: Long get() = queue.sumOf { it.song.durationMs ?: 0L }
}

fun QueueSession.toEntity() =
    QueueSessionEntity(
        id = id,
        name = metadata.name,
        originType = metadata.origin.toEntityValue(),
        currentIndex = currentIndex,
        currentPositionMs = currentPositionMs,
        createdAt = System.currentTimeMillis()
    )

fun QueueSession.itemEntities() =

    queue.mapIndexed { position, queueItem ->
        QueueItemEntity(
            sessionId = id,
            position = position,
            queueItemId = queueItem.id,
            songId = queueItem.song.id
        )
    }