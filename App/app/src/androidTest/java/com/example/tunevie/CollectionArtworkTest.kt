package com.example.tunevie

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.tunevie.data.playlists.CollectionType
import com.example.tunevie.data.playlists.PlaylistCollection
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.data.repository.PlaybackStatsRepository
import com.example.tunevie.data.repository.PlaylistRepository
import com.example.tunevie.data.repository.StorageManager
import com.example.tunevie.data.repository.TunevieDatabase
import com.example.tunevie.data.settings.SettingsRepository
import com.example.tunevie.service.ApiProvider
import com.example.tunevie.service.DownloadService
import com.example.tunevie.ui.screens.CollectionRow
import java.io.File
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CollectionArtworkTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun collectionMenuAllowsChangingArtworkForDefaultCollection() {
        val collection = PlaylistCollection(id = 1, name = "Default", type = CollectionType.Default)
        var selected: PlaylistCollection? = null
        composeRule.setContent {
            CollectionRow(collection, {}, {}, {}, { selected = it })
        }
        composeRule.onNodeWithContentDescription("Collection options for Default").performClick()
        composeRule.onNodeWithText("Change artwork").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(collection, selected) }
    }

    @Test
    fun migrationPreservesCollectionsAndAddsNullableArtwork() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(object : SupportSQLiteOpenHelper.Callback(13) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE PlaylistCollection (id INTEGER PRIMARY KEY NOT NULL, name TEXT NOT NULL, type TEXT NOT NULL)")
                    db.execSQL("INSERT INTO PlaylistCollection (id, name, type) VALUES (7, 'Favorites', 'User')")
                }
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }).build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(configuration)
        try {
            val db = helper.writableDatabase
            TunevieDatabase.MIGRATION_13_14.migrate(db)
            db.query("SELECT id, name, type, artworkPath FROM PlaylistCollection").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(7L, cursor.getLong(0))
                assertEquals("Favorites", cursor.getString(1))
                assertEquals("User", cursor.getString(2))
                assertTrue(cursor.isNull(3))
            }
        } finally {
            helper.close()
        }
    }

    @Test
    fun artworkIsCopiedReplacedAndDeletedWithoutLosingExistingImageOnFailure() = runBlocking {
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
        val repository = PlaylistRepository(context, db.playlistDao(), music, PlaybackStatsRepository(db.playbackHistoryDao(), music, settings))
        val image = File.createTempFile("collection-image", ".png", context.cacheDir)
        val invalidImage = File.createTempFile("collection-invalid", ".txt", context.cacheDir)
        try {
            val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)
            image.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            bitmap.recycle()
            invalidImage.writeText("not an image")
            val id = db.playlistDao().insertCollection(PlaylistCollection(name = "Favorites"))
            val original = db.playlistDao().collectionById(id)!!
            assertNull(original.artworkPath)

            repository.updateCollectionArtwork(id, Uri.fromFile(image))
            val first = db.playlistDao().collectionById(id)!!.artworkPath!!
            assertTrue(File(first).exists())
            try {
                repository.updateCollectionArtwork(id, Uri.fromFile(invalidImage))
                fail("Invalid artwork should be rejected")
            } catch (_: IOException) {
                assertEquals(first, db.playlistDao().collectionById(id)!!.artworkPath)
                assertTrue(File(first).exists())
            }
            repository.updateCollectionArtwork(id, Uri.fromFile(image))
            val second = db.playlistDao().collectionById(id)!!.artworkPath!!
            assertNotEquals(first, second)
            assertFalse(File(first).exists())
            assertTrue(File(second).exists())
            repository.deleteCollection(original)
            assertNull(db.playlistDao().collectionById(id))
            assertFalse(File(second).exists())
        } finally {
            image.delete()
            invalidImage.delete()
            db.close()
        }
    }
}
