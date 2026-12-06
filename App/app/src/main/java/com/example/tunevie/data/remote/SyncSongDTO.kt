package com.example.tunevie.data.remote

data class SyncSongDTO(
    val id: String,
    val checksum: String,
    val fileSize: Long
)