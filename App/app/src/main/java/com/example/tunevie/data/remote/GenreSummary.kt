package com.example.tunevie.data.remote

import androidx.compose.runtime.Immutable

@Immutable
data class GenreSummary(
    val genre: String,
    val songCount: Int,
    val artistCount: Int,
    val totalDuration: Long
)