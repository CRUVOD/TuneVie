package com.example.tunevie.player

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class PlaybackStats(
    @PrimaryKey
    val songId: String,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L,
    val totalListenTimeMs: Long = 0L,
    val skipCount: Int = 0,
    val completedCount: Int = 0
)