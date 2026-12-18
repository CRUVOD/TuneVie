package com.example.tunevie.data.repository

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.data.remote.GenreSummary
import com.example.tunevie.data.remote.LocalSong
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Query("""
    SELECT *
    FROM songs
    ORDER BY artist, album, title
    """)
    fun getSongs(): Flow<List<LocalSong>>

    @Query("""
    SELECT *
    FROM songs
    ORDER BY dateAdded DESC
    LIMIT 400
    """)
    fun recentlyAddedSongs(): Flow<List<LocalSong>>

    @Upsert
    suspend fun upsertSongs(songs: List<LocalSong>)

    @Query("""
    SELECT *
    FROM songs
    WHERE id = :songId
    """)
    suspend fun getSong(songId: String): LocalSong?

    @Query("""
    SELECT *
    FROM songs
    WHERE id IN (:songIds)
    """)
    suspend fun getSongs(songIds: List<String>): List<LocalSong>

    @Query("""
    DELETE FROM songs
    WHERE id = :songId
    """)
    suspend fun deleteSong(songId: String)

    @Query("""
    SELECT *
    FROM songs
    """)
    suspend fun getAllSongsNow(): List<LocalSong>

    @Query("""
    SELECT
        album AS album,
        MIN(artist) AS primaryArtist,
        COUNT(*) AS songCount,
        COUNT(DISTINCT artist) AS artistCount,
        SUM(durationMs) AS totalDuration,
        MAX(artworkPath) AS artworkPath
    FROM songs
    GROUP BY album
    ORDER BY album
    """)
    fun getAlbums(): Flow<List<AlbumSummary>>

    @Query("""
    SELECT
        album AS album,
        MIN(artist) AS primaryArtist,
        COUNT(*) AS songCount,
        COUNT(DISTINCT artist) AS artistCount,
        SUM(durationMs) AS totalDuration,
        MAX(artworkPath) AS artworkPath
    FROM songs
    WHERE album = :album
    GROUP BY album
    LIMIT 1
    """)
    fun albumSummary(album: String): Flow<AlbumSummary?>

    @Query("""
    SELECT *
    FROM songs
    WHERE album = :album
    ORDER BY title
    """)
    fun songsForAlbum(album: String): Flow<List<LocalSong>>

    @Query("""
    SELECT
        artist AS artist,
        COUNT(*) AS songCount,
        COUNT(DISTINCT album) AS albumCount,
        SUM(durationMs) AS totalDuration
    FROM songs
    GROUP BY artist
    ORDER BY artist
    """)
    fun getArtists(): Flow<List<ArtistSummary>>

    @Query("""
    SELECT *
    FROM songs
    WHERE artist = :artist
    ORDER BY album, title
    """)
    fun songsForArtist(artist: String): Flow<List<LocalSong>>

    @Query("""
    SELECT
        artist,
        COUNT(DISTINCT album) AS albumCount,
        COUNT(*) AS songCount,
        SUM(durationMs) AS totalDuration
    FROM songs
    WHERE artist = :artist
    GROUP BY artist
    LIMIT 1
    """)
    fun artistSummary(artist: String): Flow<ArtistSummary?>

    @Query("""
    SELECT
        albumArtist AS artist,
        COUNT(*) AS songCount,
        COUNT(DISTINCT album) AS albumCount,
        SUM(durationMs) AS totalDuration
    FROM songs
    GROUP BY albumArtist
    ORDER BY artist
    """)
    fun getAlbumArtists(): Flow<List<ArtistSummary>>

    @Query("""
    SELECT *
    FROM songs
    WHERE albumArtist = :artist
    ORDER BY album, title
    """)
    fun songsForAlbumArtist(artist: String): Flow<List<LocalSong>>

    @Query("""
    SELECT
        albumArtist as artist,
        COUNT(DISTINCT album) AS albumCount,
        COUNT(*) AS songCount,
        SUM(durationMs) AS totalDuration
    FROM songs
    WHERE albumArtist = :artist
    GROUP BY albumArtist
    LIMIT 1
    """)
    fun albumArtistSummary(artist: String): Flow<ArtistSummary?>

    @Query("""
    SELECT
        genre AS genre,
        COUNT(*) AS songCount,
        COUNT(DISTINCT artist) AS artistCount,
        SUM(durationMs) AS totalDuration
    FROM songs
    WHERE genre IS NOT NULL
    AND genre != ''
    GROUP BY genre
    ORDER BY genre
    """)
    fun getGenres(): Flow<List<GenreSummary>>

    @Query("""
    SELECT *
    FROM songs
    WHERE genre = :genre
    ORDER BY album, title
    """)
    fun songsForGenre(genre: String) : Flow<List<LocalSong>>

    @Query("""
    SELECT *
    FROM songs
    WHERE
        title LIKE '%' || :query || '%'
        OR artist LIKE '%' || :query || '%'
        OR album LIKE '%' || :query || '%'
    ORDER BY artist, album, title
    """)
    fun searchSongs(query: String): Flow<List<LocalSong>>

    @Query("""
    SELECT
        artist AS artist,
        COUNT(*) AS songCount,
        COUNT(DISTINCT album) AS albumCount,
        SUM(durationMs) AS totalDuration
    FROM songs
    WHERE artist LIKE '%' || :query || '%'
    GROUP BY artist
    ORDER BY artist
    """)
    fun searchArtists(query: String): Flow<List<ArtistSummary>>

    @Query("""
    SELECT
        album AS album,
        MIN(artist) AS primaryArtist,
        COUNT(*) AS songCount,
        COUNT(DISTINCT artist) AS artistCount,
        SUM(durationMs) AS totalDuration,
        MAX(artworkPath) AS artworkPath
    FROM songs
    WHERE album LIKE '%' || :query || '%'
    GROUP BY album
    ORDER BY album
    """)
    fun searchAlbums(query: String): Flow<List<AlbumSummary>>

    @Query("""
    SELECT
        genre AS genre,
        COUNT(*) AS songCount,
        COUNT(DISTINCT artist) AS artistCount,
        SUM(durationMs) AS totalDuration
    FROM songs
    WHERE genre LIKE '%' || :query || '%'
    GROUP BY genre
    ORDER BY genre
    """)
    fun searchGenres(query: String): Flow<List<GenreSummary>>
}