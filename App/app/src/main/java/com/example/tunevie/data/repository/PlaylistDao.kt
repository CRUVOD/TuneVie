package com.example.tunevie.data.repository

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.tunevie.data.playlists.CollectionType
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.playlists.PlaylistCollection
import com.example.tunevie.data.playlists.PlaylistSongCrossRef
import com.example.tunevie.data.playlists.PlaylistWithSongs
import com.example.tunevie.data.remote.LocalSong
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Insert
    suspend fun insertCollection(collection: PlaylistCollection): Long

    @Query("""
    SELECT *
    FROM PlaylistCollection
    ORDER BY
    CASE
        WHEN id = 1 THEN 0
        ELSE 1
    END,
    name
    """)
    fun observeCollections(): Flow<List<PlaylistCollection>>

    @Transaction
    @Query("""
    SELECT *
    FROM PlaylistCollection
    ORDER BY
    CASE
        WHEN id = 1 THEN 0
        ELSE 1
    END,
    name
    """)
    fun observeCollectionsWithPlaylists(): Flow<List<CollectionWithPlaylists>>

    @Query("""
    SELECT *
    FROM PlaylistCollection
    WHERE id = :id
    LIMIT 1
    """)
    suspend fun collectionById(id: Long): PlaylistCollection?

    @Query("""
    UPDATE PlaylistCollection
    SET name = :newName
    WHERE id = :collectionId
    """)
    suspend fun renameCollection(collectionId: Long, newName: String)

    @Query("""
    UPDATE PlaylistCollection
    SET artworkPath = :artworkPath
    WHERE id = :collectionId
    """)
    suspend fun updateCollectionArtwork(collectionId: Long, artworkPath: String): Int

    @Delete
    suspend fun deleteCollection(collection: PlaylistCollection)

    @Query("""
    SELECT *
    FROM PlaylistCollection
    WHERE type = :type
    LIMIT 1
    """)
    suspend fun collectionByType(type: CollectionType): PlaylistCollection?

    @Query("""
    SELECT *
    FROM Playlist
    ORDER BY name
    """)
    fun getPlaylists(): Flow<List<Playlist>>

    @Query("""
    SELECT *
    FROM Playlist
    WHERE collectionId = :collectionId
    ORDER BY name
    """)
    fun playlistsForCollection(collectionId: Long): Flow<List<Playlist>>

    @Query("""
    SELECT *
    FROM Playlist
    WHERE id = :playlistId
    LIMIT 1
    """)
    suspend fun playlistById(playlistId: Long): Playlist?

    @Insert
    suspend fun insertPlaylist(playlist: Playlist): Long

    @Delete
    suspend fun deletePlaylist(playlist: Playlist)

    @Query("""
    UPDATE Playlist
    SET name = :newName
    WHERE id = :playlistId
    """)
    suspend fun renamePlaylist(playlistId: Long, newName: String)

    @Query("""
    UPDATE Playlist
    SET collectionId = :collectionId
    WHERE id = :playlistId
    """)
    suspend fun movePlaylistToCollection(playlistId: Long, collectionId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(crossRef: PlaylistSongCrossRef)

    @Query("""
    DELETE
    FROM PlaylistSongCrossRef
    WHERE playlistId = :playlistId
    AND songId = :songId
    """)
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: String)

    @Transaction
    @Query("""
    SELECT *
    FROM Playlist
    WHERE id = :playlistId
    """)
    fun playlistWithSongs(playlistId: Long): Flow<PlaylistWithSongs>

    @Query("""
    SELECT *
    FROM Playlist
    WHERE name LIKE '%' || :query || '%'
    ORDER BY name
    """)
    fun searchPlaylists(query: String): Flow<List<Playlist>>
}