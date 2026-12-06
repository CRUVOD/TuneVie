package com.example.tunevie.data.repository

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.playlists.PlaylistCollection
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.playlists.PlaylistSongCrossRef
import com.example.tunevie.data.queues.QueueItemEntity
import com.example.tunevie.data.queues.QueueSessionEntity
import com.example.tunevie.player.PlaybackStats

@Database(
    entities = [
        LocalSong::class,
        PlaybackStats :: class,
        PlaylistCollection::class,
        Playlist::class,
        PlaylistSongCrossRef::class,
        QueueSessionEntity::class,
        QueueItemEntity::class,
    ],
    version = 11
)
abstract class TunevieDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun playbackHistoryDao(): PlaybackStatsDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun queueSessionDao(): QueueSessionDao
    abstract fun queueItemDao() : QueueItemDao
}