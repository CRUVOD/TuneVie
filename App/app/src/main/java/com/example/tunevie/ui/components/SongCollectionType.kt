package com.example.tunevie.ui.components

import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.data.remote.GenreSummary
import com.example.tunevie.player.QueueMetadata
import com.example.tunevie.player.QueueOrigin

sealed interface SongCollectionType {
    fun toQueueMetadata() : QueueMetadata

    data class Playlist(val id: Long, val name: String) : SongCollectionType
    {
        override fun toQueueMetadata(): QueueMetadata
        {
            return QueueMetadata(name = name, origin = QueueOrigin.Playlist(name))
        }
    }
    data class Artist(val summary: ArtistSummary) : SongCollectionType
    {
        override fun toQueueMetadata(): QueueMetadata
        {
            return QueueMetadata(name = summary.artist, origin = QueueOrigin.Artist(summary.artist))
        }
    }
    data class Album(val summary: AlbumSummary) : SongCollectionType {
        override fun toQueueMetadata(): QueueMetadata
        {
            return QueueMetadata(name = summary.album, origin = QueueOrigin.Artist(summary.album))
        }
    }

    data class Genre(val summary: GenreSummary) : SongCollectionType {
        override fun toQueueMetadata(): QueueMetadata
        {
            return QueueMetadata(name = summary.genre, origin = QueueOrigin.Artist(summary.genre))
        }
    }
}