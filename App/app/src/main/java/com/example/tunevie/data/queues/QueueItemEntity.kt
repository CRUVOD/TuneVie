package com.example.tunevie.data.queues

import androidx.room.Entity
import com.example.tunevie.player.QueueOrigin

@Entity(
    primaryKeys = [
        "sessionId",
        "position"
    ]
)
data class QueueItemEntity(
    val sessionId: Long,
    val position: Int,
    val queueItemId: Long,
    val songId: String
)

fun String.toQueueOrigin(): QueueOrigin =
    when (this) {
        "album" ->
            QueueOrigin.Album("")
        "artist" ->
            QueueOrigin.Artist("")
        "playlist" ->
            QueueOrigin.Playlist("")
        "genre" ->
            QueueOrigin.Genre("")
        "search" ->
            QueueOrigin.Search
        else ->
            QueueOrigin.Manual
    }