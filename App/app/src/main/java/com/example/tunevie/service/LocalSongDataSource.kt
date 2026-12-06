package com.example.tunevie.service

import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.repository.SongDao

class LocalSongDataSource(private val dao: SongDao)
{
    fun songs() = dao.getSongs()

    suspend fun upsertSongs(songs: List<LocalSong>) = dao.upsertSongs(songs)
}