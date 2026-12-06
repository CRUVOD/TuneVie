package com.example.tunevie.data.remote

data class ArtistSummary(
    val artist: String,
    val songCount: Int,
    val albumCount: Int,
    val totalDuration: Long,
)