package com.example.tunevie.data.remote

data class GenreSummary(
    val genre: String,
    val songCount: Int,
    val artistCount: Int,
    val totalDuration: Long
)