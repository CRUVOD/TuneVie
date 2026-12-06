package com.example.tunevie.data.queues

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class QueueSessionEntity(
    @PrimaryKey
    val id: Long,

    val name: String,

    val originType: String,

    val currentIndex: Int,

    val currentPositionMs: Long,

    val createdAt: Long
)