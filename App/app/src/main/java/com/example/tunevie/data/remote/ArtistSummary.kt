package com.example.tunevie.data.remote

import androidx.compose.runtime.Immutable

@Immutable
data class ArtistSummary(
    val artist: String,
    val songCount: Int,
    val albumCount: Int,
    val totalDuration: Long,
)