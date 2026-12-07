package com.example.tunevie.data.remote

import androidx.compose.runtime.Immutable

@Immutable
data class AlbumSummary(
    val album: String,
    val primaryArtist: String,
    val songCount: Int,
    val artistCount: Int,
    val totalDuration: Long,
    val artworkPath: String?,
) {
    val displayArtist: String
        get() =
            if (artistCount > 1)
                "$artistCount artists"
            else
                primaryArtist
    val isMultiArtist: Boolean
        get() =
            artistCount > 1
}