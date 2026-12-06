package com.example.tunevie.data.remote

data class LibrarySongDTO(

    val id: String,

    val title: String,

    val artist: String,

    val album: String,

    val genre: String,

    val durationMs: Long,

    val checksum: String,

    val fileSize: Long
)