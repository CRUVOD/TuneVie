package com.example.tunevie.data.remote

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class LocalSong(

    @PrimaryKey
    val id: String,

    val title: String,

    val artist: String,

    val album: String,

    val genre: String,

    val durationMs: Long,

    val checksum: String?,

    val localPath: String?,

    val artworkPath: String?,

    val downloaded: Boolean
)
{
    fun toMediaItem(): MediaItem {
        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(localPath)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setGenre(genre)
                    .setDurationMs(durationMs)
                    .build()
            )
            .build()
    }
}