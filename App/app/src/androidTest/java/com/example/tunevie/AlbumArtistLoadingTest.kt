package com.example.tunevie

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.data.repository.PlaybackStatsRepository
import com.example.tunevie.data.repository.PlaylistRepository
import com.example.tunevie.data.repository.StorageManager
import com.example.tunevie.data.repository.TunevieDatabase
import com.example.tunevie.data.settings.SettingsRepository
import com.example.tunevie.service.ApiProvider
import com.example.tunevie.service.DownloadService
import com.example.tunevie.viewmodel.ArtistViewModel
import com.example.tunevie.viewmodel.ArtistViewModelFactory
import com.example.tunevie.viewmodel.SongCollectionViewModel
import com.example.tunevie.viewmodel.SongCollectionViewModelFactory
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AlbumArtistLoadingTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun albumArtistsAreObservedAndTheirCollectionsUseAlbumArtistTags() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, TunevieDatabase::class.java).build()
        val settings = object : SettingsRepository {
            override val apiBaseUrl = MutableStateFlow("http://localhost/")
            override val playCountThreshold = MutableStateFlow(0.3f)
            override suspend fun setApiBaseUrl(url: String) { apiBaseUrl.value = url }
            override suspend fun setPlayCountThreshold(threshold: Float) { playCountThreshold.value = threshold }
            override suspend fun currentApiBaseUrl() = apiBaseUrl.value
        }
        val api = ApiProvider(settings)
        val music = MusicRepository(context, api, db.songDao(), DownloadService(api, StorageManager(context)))
        val playlists = PlaylistRepository(context, db.playlistDao(), music, PlaybackStatsRepository(db.playbackHistoryDao(), music, settings))
        val viewModelStore = ViewModelStore()
        val songs = listOf(
            song("1", "Singer one", "Band"),
            song("2", "Singer two", "Band"),
            song("3", "Band", "Another band")
        )
        try {
            runBlocking { db.songDao().upsertSongs(songs) }
            lateinit var artists: ArtistViewModel
            lateinit var collection: SongCollectionViewModel
            composeRule.runOnIdle {
                artists = ViewModelProvider(viewModelStore, ArtistViewModelFactory(music))[ArtistViewModel::class.java]
                collection = ViewModelProvider(viewModelStore, SongCollectionViewModelFactory(music, playlists))[SongCollectionViewModel::class.java]
            }
            composeRule.waitUntil(5_000) {
                artists.artists.size == 3 && artists.albumArtists.size == 2
            }
            val band = artists.albumArtists.single { it.artist == "Band" }
            assertEquals(2, band.songCount)

            composeRule.runOnIdle { collection.loadAlbumArtist(band) }
            composeRule.waitUntil(5_000) {
                !collection.uiState.isLoading && collection.uiState.songs.size == 2
            }
            assertEquals(setOf("1", "2"), collection.uiState.songs.map { it.id }.toSet())

            composeRule.runOnIdle { collection.loadArtist("Band") }
            composeRule.waitUntil(5_000) {
                !collection.uiState.isLoading && collection.uiState.songs.map { it.id } == listOf("3")
            }
            composeRule.runOnIdle { collection.loadAlbumArtist("Band") }
            composeRule.waitUntil(5_000) {
                !collection.uiState.isLoading && collection.uiState.songs.size == 2
            }
            assertEquals(setOf("1", "2"), collection.uiState.songs.map { it.id }.toSet())
            runBlocking { db.songDao().upsertSongs(listOf(song("4", "Singer three", "Band"))) }
            composeRule.waitUntil(5_000) {
                artists.artists.size == 4 &&
                    artists.albumArtists.single { it.artist == "Band" }.songCount == 3 &&
                    collection.uiState.songs.size == 3
            }
        } finally {
            composeRule.runOnIdle { viewModelStore.clear() }
            db.close()
        }
    }

    private fun song(id: String, artist: String, albumArtist: String) = LocalSong(
        id = id,
        title = "Song $id",
        artist = artist,
        albumArtist = albumArtist,
        album = "Album",
        genre = "",
        durationMs = 100,
        year = 2020,
        bpm = 120,
        checksum = null,
        dateAdded = LocalDate.of(2020, 1, 1),
        localPath = null,
        artworkPath = null,
        downloaded = false
    )
}
