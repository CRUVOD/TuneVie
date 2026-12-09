package com.example.tunevie.service

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.data.repository.PlaybackStatsRepository
import com.example.tunevie.player.PlaybackRepository
import com.example.tunevie.data.repository.PlaylistRepository
import com.example.tunevie.data.repository.StorageManager
import com.example.tunevie.data.repository.TunevieDatabase
import com.example.tunevie.data.settings.DataStoreSettingsRepository
import com.example.tunevie.data.settings.SettingsRepository

private const val SETTINGS_DATASTORE =
    "settings"

class AppContainer(context: Context)
{
    private val database =
        Room.databaseBuilder(
            context,
            TunevieDatabase::class.java,
            "tunevie.db"
        )
            .addMigrations(TunevieDatabase.MIGRATION_13_14)
            .fallbackToDestructiveMigration(true)
            .build()

    val Context.settingsDataStore by preferencesDataStore(name = SETTINGS_DATASTORE)

    val settingsRepository: SettingsRepository by lazy { DataStoreSettingsRepository(context.settingsDataStore) }

    val apiProvider = ApiProvider(settingsRepository)

    private val songDao = database.songDao()
    private val playbackHistoryDao = database.playbackHistoryDao()
    private val playlistDao = database.playlistDao()
    private val queueSessionDao = database.queueSessionDao()
    private val queueItemDao = database.queueItemDao()
    private val storageManager = StorageManager(context)
    private val downloadService = DownloadService(apiProvider, storageManager)
    val musicRepository = MusicRepository(context,apiProvider, songDao, downloadService)
    val playbackStatsRepository = PlaybackStatsRepository(playbackHistoryDao, musicRepository, settingsRepository)
    val playbackRepository = PlaybackRepository(context, songDao, queueSessionDao, queueItemDao, playbackStatsRepository)
    val playlistRepository = PlaylistRepository(context, playlistDao, musicRepository, playbackStatsRepository)
}
