package com.example.tunevie

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tunevie.player.QueueMetadata
import com.example.tunevie.player.QueueOrigin
import com.example.tunevie.ui.components.AlbumHeader
import com.example.tunevie.ui.components.SongActionFactory
import com.example.tunevie.ui.components.SongActionMode
import com.example.tunevie.ui.components.SongCollectionType
import com.example.tunevie.ui.components.TabItem
import com.example.tunevie.ui.theme.TuneVieTheme
import com.example.tunevie.viewmodel.PlaybackViewModel
import com.example.tunevie.viewmodel.PlaybackViewModelFactory
import com.example.tunevie.ui.screens.AlbumsScreen
import com.example.tunevie.ui.screens.ArtistsScreen
import com.example.tunevie.ui.screens.CollectionDetailScreen
import com.example.tunevie.ui.screens.CollectionsScreen
import com.example.tunevie.ui.screens.GenreScreen
import com.example.tunevie.ui.screens.PlayerScreen
import com.example.tunevie.ui.screens.QueueScreen
import com.example.tunevie.ui.screens.SearchScreen
import com.example.tunevie.ui.screens.SettingsScreen
import com.example.tunevie.ui.screens.SongCollectionScreen
import com.example.tunevie.viewmodel.AlbumViewModel
import com.example.tunevie.viewmodel.AlbumViewModelFactory
import com.example.tunevie.viewmodel.ArtistViewModel
import com.example.tunevie.viewmodel.ArtistViewModelFactory
import com.example.tunevie.viewmodel.CollectionDetailViewModel
import com.example.tunevie.viewmodel.CollectionDetailViewModelFactory
import com.example.tunevie.viewmodel.CollectionsViewModel
import com.example.tunevie.viewmodel.CollectionsViewModelFactory
import com.example.tunevie.viewmodel.GenreViewModel
import com.example.tunevie.viewmodel.GenreViewModelFactory
import com.example.tunevie.viewmodel.PlaylistViewModel
import com.example.tunevie.viewmodel.PlaylistViewModelFactory
import com.example.tunevie.viewmodel.SearchViewModel
import com.example.tunevie.viewmodel.SearchViewModelFactory
import com.example.tunevie.viewmodel.SettingsViewModel
import com.example.tunevie.viewmodel.SettingsViewModelFactory
import com.example.tunevie.viewmodel.SongCollectionViewModel
import com.example.tunevie.viewmodel.SongCollectionViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

enum class MainTab {
    NOW_PLAYING,
    QUEUE,
    ARTISTS,
    ALBUMS,
    COLLECTIONS,
    SEARCH,
    GENRES,
    SETTINGS,
}

enum class OverlayScreen {
    NONE,
    COLLECTION_DETAIL,
    SONG_COLLECTION,
}

data class NavigationState(
    val tab: MainTab,
    val overlay: OverlayScreen
)

val tabs = listOf(
    TabItem(
        MainTab.QUEUE,
        Icons.AutoMirrored.Filled.QueueMusic,
        "Queue"
    ),
    TabItem(
        MainTab.NOW_PLAYING,
        Icons.Default.PlayCircle,
        "Now Playing"
    ),
    TabItem(
        MainTab.COLLECTIONS,
        Icons.Default.Folder,
        "Collections"
    ),
    TabItem(
        MainTab.ARTISTS,
        Icons.Default.Person,
        "Artists"
    ),
    TabItem(
        MainTab.GENRES,
        Icons.Default.MusicNote,
        "Artists"
    ),
    TabItem(
        MainTab.ALBUMS,
        Icons.Default.Album,
        "Albums"
    ),
    TabItem(
        MainTab.SEARCH,
        Icons.Default.Search,
        "Search"
    ),
    TabItem(
        MainTab.SETTINGS,
        Icons.Default.Settings,
        "Settings"
    ),
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)

        setContent {

            TuneVieTheme {
                val application =
                    LocalContext.current.applicationContext
                            as TunevieApplication
                val playbackViewModel: PlaybackViewModel =
                    viewModel(
                        factory = PlaybackViewModelFactory(
                            application.container.playbackRepository
                        )
                    )
                val songCollectionViewModel: SongCollectionViewModel =
                    viewModel(
                        factory = SongCollectionViewModelFactory(
                            application.container.musicRepository,
                            application.container.playlistRepository
                        )
                    )
                val playlistViewModel : PlaylistViewModel =
                    viewModel(
                        factory = PlaylistViewModelFactory(
                            application.container.playlistRepository
                        )
                    )
                val albumViewModel : AlbumViewModel =
                    viewModel(
                        factory = AlbumViewModelFactory(
                            application.container.musicRepository
                        )
                    )
                val artistViewModel : ArtistViewModel =
                    viewModel(
                        factory = ArtistViewModelFactory(
                            application.container.musicRepository
                        )
                    )
                val collectionViewModel : CollectionsViewModel =
                    viewModel(
                        factory = CollectionsViewModelFactory(
                            application.container.playlistRepository
                        )
                    )
                val collectionDetailViewModel : CollectionDetailViewModel =
                    viewModel(
                        factory = CollectionDetailViewModelFactory(
                            application.container.playlistRepository
                        )
                    )
                val genreViewModel : GenreViewModel =
                    viewModel(
                        factory = GenreViewModelFactory(
                            application.container.musicRepository
                        )
                    )
                val searchViewModel : SearchViewModel =
                    viewModel(
                        factory = SearchViewModelFactory(
                            application.container.musicRepository,
                            application.container.playlistRepository
                        )
                    )
                val settingsViewModel : SettingsViewModel =
                    viewModel(
                        factory = SettingsViewModelFactory(
                            application.container.musicRepository,
                            application.container.playbackStatsRepository,
                            application.container.settingsRepository,
                        )
                    )
                val songActionFactory =
                    SongActionFactory(
                        application.container.playbackRepository,
                        application.container.playlistRepository,
                        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
                    )
                TunevieApp(
                    playbackViewModel,
                    songCollectionViewModel,
                    playlistViewModel,
                    albumViewModel, artistViewModel,
                    collectionViewModel, collectionDetailViewModel,
                    genreViewModel,
                    searchViewModel,
                    settingsViewModel,
                    songActionFactory)
            }
        }
    }
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun TunevieApp(
        playbackViewModel: PlaybackViewModel,
        songCollectionViewModel: SongCollectionViewModel,
        playlistViewModel: PlaylistViewModel,
        albumViewModel: AlbumViewModel,
        artistViewModel: ArtistViewModel,
        collectionsViewModel: CollectionsViewModel,
        collectionDetailViewModel: CollectionDetailViewModel,
        genreViewModel: GenreViewModel,
        searchViewModel: SearchViewModel,
        settingsViewModel: SettingsViewModel,
        songActionFactory: SongActionFactory
    ) {
        var navigationHistory by remember {
            mutableStateOf(
                listOf(
                    NavigationState(
                        tab = MainTab.COLLECTIONS,
                        overlay = OverlayScreen.NONE
                    )
                )
            )
        }

        val activity = LocalContext.current as? Activity
        val currentState = navigationHistory.last()
        val selectedTab = currentState.tab
        val overlayScreen = currentState.overlay

        val initialPage = tabs.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)
        val pagerState = rememberPagerState(
            initialPage = initialPage,
            pageCount = { tabs.size }
        )
        val coroutineScope = rememberCoroutineScope()

        val queueListState = rememberLazyListState()
        val defaultSongActions = songActionFactory.defaultActions()

        val collectionActions =
            when (val mode = songCollectionViewModel.uiState.actionMode) {
                SongActionMode.Generic ->
                    songActionFactory.defaultActions()

                is SongActionMode.Playlist ->
                    songActionFactory.playlistActions(
                        playlistId = mode.playlistId,
                        editable = mode.editable
                    )
            }

        val queueActions = songActionFactory.queueActions()

        fun navigateTo(tab: MainTab) {
            val targetIndex = tabs.indexOfFirst { it.tab == tab }
            if (targetIndex != -1 && pagerState.currentPage != targetIndex) {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(targetIndex)
                }
            }

            if (selectedTab == tab && overlayScreen == OverlayScreen.NONE) {
                return
            }

            navigationHistory += NavigationState(
                tab = tab,
                overlay = OverlayScreen.NONE
            )
        }

        fun openOverlay(overlay: OverlayScreen) {
            navigationHistory += NavigationState(
                tab = selectedTab,
                overlay = overlay
            )
        }

        // Sync back-stack / tab state when the user finishes swiping to a new page
        LaunchedEffect(pagerState.currentPage, overlayScreen) {
            if (overlayScreen == OverlayScreen.NONE) {
                val swipedTab = tabs[pagerState.currentPage].tab
                if (swipedTab != selectedTab) {
                    navigationHistory += NavigationState(
                        tab = swipedTab,
                        overlay = OverlayScreen.NONE
                    )
                }
            }
        }

        BackHandler {
            if (navigationHistory.size > 1) {
                val previousHistory = navigationHistory.dropLast(1)
                navigationHistory = previousHistory
                val previousTabIndex = tabs.indexOfFirst { it.tab == previousHistory.last().tab }
                if (previousTabIndex != -1 && pagerState.currentPage != previousTabIndex) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(previousTabIndex)
                    }
                }
            } else {
                activity?.finish()
            }
        }

        val activeTabIndex = tabs.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        TabRow(selectedTabIndex = activeTabIndex) {
                            tabs.forEach { item ->
                                Tab(
                                    selected = selectedTab == item.tab,
                                    onClick = { navigateTo(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.contentDescription
                                        )
                                    }
                                )
                            }
                        }
                    }
                )
            }
        ) { padding ->
            when (overlayScreen) {
                OverlayScreen.COLLECTION_DETAIL -> {
                    CollectionDetailScreen(
                        modifier = Modifier.padding(padding),
                        uiState = collectionDetailViewModel.uiState,
                        collections = collectionsViewModel.collections,
                        onPlaylistSelected = { playlist ->
                            songCollectionViewModel.loadPlaylist(playlist)
                            playlistViewModel.loadPlaylist(playlist)
                            openOverlay(OverlayScreen.SONG_COLLECTION)
                        },
                        onCreatePlaylist = { collectionDetailViewModel.createPlaylist(it) },
                        onRenamePlaylist = { id, name -> playlistViewModel.renamePlaylist(id, name) },
                        onDeletePlaylist = { playlistViewModel.deletePlaylist(it) },
                        onMovePlaylist = { playlistId, collectionId ->
                            playlistViewModel.movePlaylistToCollection(playlistId, collectionId)
                        }
                    )
                }

                OverlayScreen.SONG_COLLECTION -> {
                    val collectionMetadata =
                        songCollectionViewModel
                            .uiState
                            .type
                            ?.toQueueMetadata()
                            ?: QueueMetadata(name = "Manual Queue", origin = QueueOrigin.Manual)
                    SongCollectionScreen(
                        modifier = Modifier.padding(padding),
                        uiState = songCollectionViewModel.uiState,
                        collections = collectionsViewModel.collectionsWithPlaylists,
                        onSortOptionSelected = { option -> songCollectionViewModel.setSortOption(option) },
                        onToggleSortDirection = { songCollectionViewModel.toggleSortDirection() },
                        onSearchQueryChanged = { query -> songCollectionViewModel.setSearchQuery(query) },
                        actions = collectionActions,
                        onPlay = { queue, song ->
                            playbackViewModel.playSong(queue, song, collectionMetadata)
                        },
                        onAddSongToPlaylist = { playlistId, songId ->
                            playlistViewModel.addSongToPlaylist(playlistId, songId)
                        },
                        onQueueAll = { songs -> playbackViewModel.addAllToQueue(songs, collectionMetadata) },
                        onShuffleAll = { songs -> playbackViewModel.playShuffled(songs, collectionMetadata) },
                        headerContent = {
                            when (songCollectionViewModel.uiState.type) {
                                is SongCollectionType.Album -> {
                                    AlbumHeader(artworkPath = songCollectionViewModel.uiState.headerArtworkPath)
                                }
                                else -> Unit
                            }
                        }
                    )
                }

                OverlayScreen.NONE -> {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.padding(padding),
                        beyondViewportPageCount = 1
                    ) { pageIndex ->
                        when (tabs[pageIndex].tab) {
                            MainTab.NOW_PLAYING -> {
                                PlayerScreen(
                                    state = playbackViewModel.nowPlayingState,
                                    onArtistSelected = { artist ->
                                        songCollectionViewModel.loadArtist(artist)
                                        openOverlay(OverlayScreen.SONG_COLLECTION)
                                    },
                                    onAlbumSelected = { album ->
                                        songCollectionViewModel.loadAlbum(album)
                                        openOverlay(OverlayScreen.SONG_COLLECTION)
                                    },
                                    onPause = { playbackViewModel.pause() },
                                    onResume = { playbackViewModel.resume() },
                                    onNext = { playbackViewModel.next() },
                                    onPrevious = { playbackViewModel.previous() },
                                    onSeek = { playbackViewModel.seekTo(it) },
                                    onOpenQueue = { navigateTo(MainTab.QUEUE) },
                                    onCycleRepeatMode = { playbackViewModel.cycleRepeatMode() }
                                )
                            }

                            MainTab.QUEUE -> {
                                QueueScreen(
                                    uiState = playbackViewModel.queueUiState,
                                    listState = queueListState,
                                    collections = collectionsViewModel.collectionsWithPlaylists,
                                    actions = queueActions,
                                    sessions = playbackViewModel.sessions,
                                    activeSessionId = playbackViewModel.activeSessionId,
                                    onSwitchSession = { id -> playbackViewModel.switchSession(id) },
                                    onPlay = { queue, song -> playbackViewModel.playSongFromQueue(queue, song) },
                                    onAddSongToPlaylist = { playlistId, songId ->
                                        playlistViewModel.addSongToPlaylist(playlistId, songId)
                                    },
                                    onMoveQueueItem = { from, to -> playbackViewModel.moveQueueItem(from, to) },
                                    onRemoveQueueItem = { id -> playbackViewModel.removeQueueItem(id) },
                                    onShuffleUpcoming = { playbackViewModel.shuffleUpcoming() },
                                    onClearUpcomingQueue = { playbackViewModel.clearUpcomingQueue() },
                                    onRenameQueue = { id, name -> playbackViewModel.renameSession(id, name) },
                                    onDeleteQueue = { session -> playbackViewModel.deleteSession(session) }
                                )
                            }

                            MainTab.COLLECTIONS -> {
                                CollectionsScreen(
                                    collections = collectionsViewModel.collections,
                                    onCollectionSelected = {
                                        collectionDetailViewModel.loadCollection(it)
                                        openOverlay(OverlayScreen.COLLECTION_DETAIL)
                                    },
                                    onCreateCollection = { collectionsViewModel.createCollection(it) },
                                    onRenameCollection = { id, name -> collectionsViewModel.renameCollection(id, name) },
                                    onDeleteCollection = { collection ->
                                        collectionsViewModel.deleteCollection(collection)
                                    }
                                )
                            }

                            MainTab.ARTISTS -> {
                                ArtistsScreen(
                                    artists = artistViewModel.artists,
                                    onArtistSelected = { artist ->
                                        songCollectionViewModel.loadArtist(artist)
                                        openOverlay(OverlayScreen.SONG_COLLECTION)
                                    }
                                )
                            }

                            MainTab.ALBUMS -> {
                                AlbumsScreen(
                                    albums = albumViewModel.albums,
                                    onAlbumSelected = { album ->
                                        songCollectionViewModel.loadAlbum(album)
                                        openOverlay(OverlayScreen.SONG_COLLECTION)
                                    }
                                )
                            }

                            MainTab.SEARCH -> {
                                SearchScreen(
                                    uiState = searchViewModel.uiState,
                                    collections = collectionsViewModel.collectionsWithPlaylists,
                                    actions = defaultSongActions,
                                    onAddSongToPlaylist = { playlistId, songId ->
                                        playlistViewModel.addSongToPlaylist(playlistId, songId)
                                    },
                                    onQueryChanged = { query -> searchViewModel.updateQuery(query) },
                                    onFilterChanged = { filter -> searchViewModel.setFilter(filter) },
                                    onSongSelected = { queue, song ->
                                        playbackViewModel.playSong(
                                            queue,
                                            song,
                                            metadata = QueueMetadata(
                                                name = searchViewModel.uiState.query,
                                                origin = QueueOrigin.Search
                                            )
                                        )
                                    },
                                    onArtistSelected = { artist ->
                                        songCollectionViewModel.loadArtist(artist)
                                        openOverlay(OverlayScreen.SONG_COLLECTION)
                                    },
                                    onAlbumSelected = { album ->
                                        songCollectionViewModel.loadAlbum(album)
                                        openOverlay(OverlayScreen.SONG_COLLECTION)
                                    },
                                    onPlaylistSelected = { playlist ->
                                        songCollectionViewModel.loadPlaylist(playlist)
                                        openOverlay(OverlayScreen.SONG_COLLECTION)
                                    },
                                    onGenreSelected = { genre ->
                                        songCollectionViewModel.loadGenre(genre)
                                        openOverlay(OverlayScreen.SONG_COLLECTION)
                                    }
                                )
                            }

                            MainTab.GENRES -> {
                                GenreScreen(
                                    genres = genreViewModel.genres,
                                    onGenreSelected = { genre ->
                                        songCollectionViewModel.loadGenre(genre)
                                        openOverlay(OverlayScreen.SONG_COLLECTION)
                                    }
                                )
                            }

                            MainTab.SETTINGS -> {
                                SettingsScreen(
                                    uiState = settingsViewModel.uiState,
                                    syncState = settingsViewModel.syncState,
                                    onSyncLibrary = { settingsViewModel.syncLibrary() },
                                    onApiBaseUrlChanged = { settingsViewModel.updateApiBaseUrl(it) },
                                    onPlayCountThresholdChanged = { settingsViewModel.setPlayCountThreshold(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

