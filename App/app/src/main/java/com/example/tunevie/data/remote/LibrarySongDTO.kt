package com.example.tunevie.data.remote

import java.time.LocalDate

data class LibrarySongDTO(

    val id: String,

    val title: String,

    val artist: String,

    val albumArtist: String,

    val album: String,

    val genre: String,

    val durationMs: Long,

    val year: Int,

    val BPM: Long,

    val checksum: String,

    val fileSize: Long,

    val dateAdded: LocalDate
)