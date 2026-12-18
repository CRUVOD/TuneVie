package com.example.tunevie.data.repository

import android.content.Context
import android.media.MediaMetadataRetriever
import android.util.Log
import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.data.remote.GenreSummary
import com.example.tunevie.data.remote.LibraryResponseDTO
import com.example.tunevie.data.remote.LibrarySongDTO
import com.example.tunevie.service.MusicApi
import kotlinx.coroutines.flow.Flow
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.remote.SyncPlan
import com.example.tunevie.service.ApiProvider
import com.example.tunevie.service.DownloadService
import java.io.File

class MusicRepository(
    private val context: Context,
    private val apiProvider: ApiProvider,
    private val dao: SongDao,
    private val downloadService: DownloadService)
{
    fun observeSongs(): Flow<List<LocalSong>> {
        return dao.getSongs()
    }

    suspend fun songsByIds(songIds: List<String>): List<LocalSong>
    {
        return dao.getSongs(songIds)
    }

    fun searchSongs(query: String): Flow<List<LocalSong>>
    {
        return dao.searchSongs(query)
    }

    fun observeAlbums(): Flow<List<AlbumSummary>>
    {
        return dao.getAlbums()
    }

    fun songsForAlbum(album: String) = dao.songsForAlbum(album)

    fun searchAlbums(query: String) : Flow<List<AlbumSummary>>
    {
        return dao.searchAlbums(query)
    }

    fun albumSummary(album: String) = dao.albumSummary(album)

    fun observeArtists(): Flow<List<ArtistSummary>>
    {
        return dao.getArtists()
    }

    fun songsForArtist(artist: String) = dao.songsForArtist(artist)

    fun searchArtists(query: String) : Flow<List<ArtistSummary>>
    {
        return dao.searchArtists(query)
    }

    fun artistSummary(artist: String) = dao.artistSummary(artist)

    fun observeAlbumArtists(): Flow<List<ArtistSummary>>
    {
        return dao.getAlbumArtists()
    }

    fun songsForAlbumArtist(artist: String) = dao.songsForAlbumArtist(artist)

    fun albumArtistSummary(artist: String) = dao.albumArtistSummary(artist)

    fun observeGenres(): Flow<List<GenreSummary>>
    {
        return dao.getGenres()
    }

    fun songsForGenre(genre: String) = dao.songsForGenre(genre)

    fun searchGenres(query: String) : Flow<List<GenreSummary>>
    {
        return dao.searchGenres(query)
    }

    fun recentlyAddedSongs(): Flow<List<LocalSong>>
    {
        return dao.recentlyAddedSongs()
    }

    suspend fun downloadSong(remoteSong: LibrarySongDTO)
    {
        val file = downloadService.downloadSong(remoteSong.id)

        val artworkPath =
            extractArtwork(file)
                ?.let { saveArtwork(remoteSong.id, it) }

        val song = dao.getSong(remoteSong.id) ?: return

        dao.upsertSongs(
            listOf(
                song.copy(
                    checksum = remoteSong.checksum,
                    localPath = file.absolutePath,
                    artworkPath = artworkPath,
                    downloaded = true
                )
            )
        )
    }

    private fun extractArtwork(audioFile: File): ByteArray?
    {
        val retriever = MediaMetadataRetriever()

        return try {
            retriever.setDataSource(audioFile.absolutePath)
            retriever.embeddedPicture
        }
        catch (exception: Exception) {
            Log.d("MusicRepository", "Failed to extract artwork from ${audioFile.absolutePath}", exception)
            throw exception
        }
        finally { retriever.release() }
    }

    private fun saveArtwork(songId: String, artwork: ByteArray): String
    {
        val artworkDir = File(context.filesDir, "artwork")

        if (!artworkDir.exists()) { artworkDir.mkdirs() }

        val artworkFile = File(artworkDir, "$songId.jpg")

        if (artworkFile.exists()) { artworkFile.delete() }

        artworkFile.writeBytes(artwork)

        return artworkFile.absolutePath
    }

    suspend fun updateSong(remoteSong: LibrarySongDTO)
    {
        val localSong =
            dao.getSong(remoteSong.id)
                ?: return

        localSong.localPath?.let {
            File(it).delete()
        }

        val file =
            downloadService.downloadSong(
                remoteSong.id
            )

        val artworkPath =
            extractArtwork(file)
                ?.let { saveArtwork(remoteSong.id, it) }

        dao.upsertSongs(
            listOf(
                localSong.copy(
                    title = remoteSong.title,
                    artist = remoteSong.artist,
                    albumArtist = remoteSong.albumArtist,
                    album = remoteSong.album,
                    genre = remoteSong.genre,
                    durationMs = remoteSong.durationMs,
                    year = remoteSong.year,
                    bpm = remoteSong.BPM,
                    dateAdded = remoteSong.dateAdded,
                    checksum = remoteSong.checksum,
                    localPath = file.absolutePath,
                    artworkPath = artworkPath,
                    downloaded = true
                )
            )
        )
    }

    private suspend fun deleteSong(song: LocalSong)
    {
        song.localPath?.let { File(it).delete() }
        dao.deleteSong(song.id)
    }

    private fun buildSyncPlan(localSongs: List<LocalSong>, remoteSongs: List<LibrarySongDTO>): SyncPlan
    {
        // Lookup maps
        val remoteMap = remoteSongs.associateBy { it.id }
        val localMap = localSongs.associateBy { it.id }

        // Result buckets
        val toDownload = mutableListOf<LibrarySongDTO>()
        val toUpdate = mutableListOf<LibrarySongDTO>()
        val unchanged = mutableListOf<LocalSong>()
        val toDelete = localSongs.filter { !remoteMap.containsKey(it.id) }

        // Decision tree
        remoteSongs.forEach { remote ->
            val local =
                localMap[remote.id]
            when {
                // Song not known locally
                local == null -> {

                    toDownload += remote
                }
                // Metadata exists but file was never downloaded
                !local.downloaded -> {

                    toDownload += remote
                }
                // Missing file path
                local.localPath == null -> {

                    toDownload += remote
                }
                // File path exists but actual file is gone
                !File(local.localPath).exists() -> {

                    toDownload += remote
                }
                // Downloaded but checksum changed
                local.checksum != remote.checksum -> {

                    toUpdate += remote
                }
                // Fully synced
                else -> {

                    unchanged += local
                }
            }
        }

        Log.d(
        "Sync",
        """
        Download: ${toDownload.size}
        Update: ${toUpdate.size}
        Delete: ${toDelete.size}
        Keep: ${unchanged.size}
        """.trimIndent()
        )

        return SyncPlan(
            toDownload = toDownload,
            toUpdate = toUpdate,
            toDelete = toDelete,
            unchanged = unchanged
        )
    }

    suspend fun syncLibrary(
        onProgress: (
            current: Int,
            total: Int,
            message: String
        ) -> Unit)
    {
        val libraryResponseDTO = refreshLibrary()

        val localSongs = dao.getAllSongsNow()

        val plan = buildSyncPlan(localSongs, libraryResponseDTO.songs)
        val totalWork = plan.toDelete.size + plan.toUpdate.size + plan.toDownload.size
        var currentWork = 0

        plan.toDelete.forEach {
            deleteSong(it)
            currentWork++
            onProgress(
                currentWork,
                totalWork,
                "Removing old songs")
        }
        plan.toUpdate.forEach {
            updateSong(it)
            currentWork++
            onProgress(
                currentWork,
                totalWork,
                "Updating songs")
        }
        plan.toDownload.forEach {
            downloadSong(it)
            currentWork++
            onProgress(
                currentWork,
                totalWork,
                "Downloading songs")
        }
    }

    suspend fun refreshLibrary() : LibraryResponseDTO
    {
        val library = apiProvider.api().getLibrary()

        val existingSongs = dao.getAllSongsNow().associateBy { it.id }

        val entities =
            library.songs.map { remote ->
                val existing = existingSongs[remote.id]

                LocalSong(
                    id = remote.id,
                    title = remote.title,
                    artist = remote.artist,
                    albumArtist = remote.albumArtist,
                    album = remote.album,
                    genre = remote.genre,
                    durationMs = remote.durationMs,
                    year = remote.year,
                    bpm = remote.BPM,
                    dateAdded = remote.dateAdded,
                    checksum = if (existing == null) remote.checksum else existing.checksum,
                    localPath = existing?.localPath,
                    artworkPath = existing?.artworkPath,
                    downloaded = existing?.downloaded ?: false
                )
            }

        dao.upsertSongs(entities)

        return library
    }
}