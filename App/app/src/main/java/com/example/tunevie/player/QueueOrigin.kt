package com.example.tunevie.player

sealed interface QueueOrigin {

    data class Album(
        val albumName: String
    ) : QueueOrigin

    data class Artist(
        val artistName: String
    ) : QueueOrigin

    data class Playlist(
        val playlistName: String
    ) : QueueOrigin

    data class Genre(
        val genreName: String
    ) : QueueOrigin

    data object Search : QueueOrigin

    data object Manual : QueueOrigin
}

fun QueueOrigin.toEntityValue(): String =
    when (this) {

        is QueueOrigin.Album ->
            "album"

        is QueueOrigin.Artist ->
            "artist"

        is QueueOrigin.Playlist ->
            "playlist"

        is QueueOrigin.Genre ->
            "genre"

        QueueOrigin.Search ->
            "search"

        QueueOrigin.Manual ->
            "manual"
    }