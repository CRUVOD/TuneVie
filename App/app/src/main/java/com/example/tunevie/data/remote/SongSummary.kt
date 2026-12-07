package com.example.tunevie.data.remote

import androidx.compose.runtime.Immutable

@Immutable
data class SongSummary(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long
)
{
}