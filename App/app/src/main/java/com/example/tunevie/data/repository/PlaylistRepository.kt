package com.example.tunevie.data.repository

import com.example.tunevie.data.playlists.BuiltInPlaylistType
import com.example.tunevie.data.playlists.CollectionType
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.playlists.PlaylistCollection
import com.example.tunevie.data.playlists.PlaylistConstants
import com.example.tunevie.data.playlists.PlaylistSongCrossRef
import com.example.tunevie.data.playlists.PlaylistType
import com.example.tunevie.data.playlists.PlaylistWithSongs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaylistRepository(
    private val playlistDao: PlaylistDao,
    private val musicRepository: MusicRepository,
    private val playbackStatsRepository: PlaybackStatsRepository)
{
    suspend fun initialize()
    {
        ensureDefaultCollection()
    }

    suspend fun ensureDefaultCollection() {

        val existing = playlistDao.collectionById(PlaylistConstants.DEFAULT_COLLECTION_ID)

        if (existing != null)
        {
            return
        }

        val defaultCollectionId = playlistDao.insertCollection(
            PlaylistCollection(
                id = PlaylistConstants.DEFAULT_COLLECTION_ID,
                name = PlaylistConstants.DEFAULT_COLLECTION_NAME,
                type = CollectionType.Default
            )
        )

        playlistDao.insertPlaylist(
            Playlist(
                collectionId = defaultCollectionId,
                name = "All Songs",
                type = PlaylistType.BuiltIn,
                builtInType = BuiltInPlaylistType.AllSongs
            )
        )

        playlistDao.insertPlaylist(
            Playlist(
                collectionId = defaultCollectionId,
                name = "Most Played",
                type = PlaylistType.BuiltIn,
                builtInType = BuiltInPlaylistType.MostPlayed
            )
        )

        playlistDao.insertPlaylist(
            Playlist(
                collectionId = defaultCollectionId,
                name = "Recently Played",
                type = PlaylistType.BuiltIn,
                builtInType = BuiltInPlaylistType.RecentlyPlayed
            )
        )

        playlistDao.insertPlaylist(
            Playlist(
                collectionId = defaultCollectionId,
                name = "Recently Added",
                type = PlaylistType.BuiltIn,
                builtInType = BuiltInPlaylistType.RecentlyAdded
            )
        )
    }

    fun observeCollectionsWithPlaylists() = playlistDao.observeCollectionsWithPlaylists()

    fun observPlaylists() = playlistDao.getPlaylists()

    fun searchPlaylists(query: String) = playlistDao.searchPlaylists(query)

    suspend fun createCollection(name: String)
    {
        playlistDao.insertCollection(PlaylistCollection(name = name))
    }

    suspend fun renameCollection(collectionId: Long, newName: String)
    {
        playlistDao.renameCollection(collectionId, newName)
    }

    suspend fun deleteCollection(collection: PlaylistCollection)
    {
        playlistDao.deleteCollection(collection)
    }

    fun playlistsForCollection(collectionId: Long) = playlistDao.playlistsForCollection(collectionId)

    suspend fun createPlaylist(collectionId: Long, name: String)
    {
        playlistDao.insertPlaylist(Playlist(collectionId = collectionId, name = name))
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String)
    {
        playlistDao.renamePlaylist(playlistId, newName)
    }

    suspend fun deletePlaylist(playlist: Playlist)
    {
        playlistDao.deletePlaylist(playlist)
    }

    suspend fun movePlaylistToCollection(playlistId: Long, collectionId: Long)
    {
        playlistDao.movePlaylistToCollection(playlistId, collectionId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: String)
    {
        playlistDao.addSongToPlaylist(
            PlaylistSongCrossRef(
                playlistId = playlistId,
                songId = songId
            )
        )
    }

    fun playlistContent(playlist: Playlist): Flow<PlaylistWithSongs>
    {
        return when (playlist.type)
        {
            PlaylistType.BuiltIn if playlist.builtInType == BuiltInPlaylistType.AllSongs ->
                musicRepository
                    .observeSongs()
                    .map { songs ->
                        PlaylistWithSongs(
                            playlist = playlist,
                            songs = songs
                        )
                    }

            PlaylistType.BuiltIn if playlist.builtInType == BuiltInPlaylistType.MostPlayed ->
                playbackStatsRepository
                    .mostPlayedSongs()
                    .map { songs ->
                        PlaylistWithSongs(
                            playlist = playlist,
                            songs = songs
                        )
                    }

            PlaylistType.BuiltIn if playlist.builtInType == BuiltInPlaylistType.RecentlyPlayed ->
                playbackStatsRepository
                    .recentlyPlayedSongs()
                    .map { songs ->
                        PlaylistWithSongs(
                            playlist = playlist,
                            songs = songs
                        )
                    }

            else -> playlistSongs(playlist.id)
        }
    }

    private fun playlistSongs(playlistId: Long) = playlistDao.playlistWithSongs(playlistId)

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: String)
    {
        playlistDao.removeSongFromPlaylist(playlistId, songId)
    }

}