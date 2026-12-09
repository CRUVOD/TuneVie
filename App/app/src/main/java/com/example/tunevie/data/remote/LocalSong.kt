package com.example.tunevie.data.remote

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "songs")
data class LocalSong(

    @PrimaryKey
    val id: String,

    val title: String,

    val artist: String,

    val albumArtist: String,

    val album: String,

    val genre: String,

    val durationMs: Long,

    val year: Int,

    val bpm: Long,

    val checksum: String?,

    val dateAdded: LocalDate,

    val localPath: String?,

    val artworkPath: String?,

    val downloaded: Boolean,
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
                    .setAlbumArtist(albumArtist)
                    .setGenre(genre)
                    .setDurationMs(durationMs)
                    .build()
            )
            .build()
    }
}