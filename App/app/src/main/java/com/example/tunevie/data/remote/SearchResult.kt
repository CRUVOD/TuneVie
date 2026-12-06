package com.example.tunevie.data.remote

import com.example.tunevie.data.playlists.Playlist

sealed interface SearchResult

data class SongResult(val song: LocalSong) : SearchResult

data class ArtistResult(val artist: String) : SearchResult

data class AlbumResult(val album: String) : SearchResult

data class PlaylistResult(val playlist: Playlist) : SearchResult

data class GenreResult(val genre: String) : SearchResult