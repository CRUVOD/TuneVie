package com.example.tunevie.viewmodel
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.playlists.PlaylistType
import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.data.remote.GenreSummary
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.data.repository.PlaylistRepository
import com.example.tunevie.ui.components.SongActionMode
import com.example.tunevie.ui.components.SongCollectionType
import com.example.tunevie.ui.components.sort.SongSortOption
import com.example.tunevie.ui.components.sort.SongSortState
import com.example.tunevie.ui.components.sort.SortDirection
import com.example.tunevie.ui.components.states.SongCollectionUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.tunevie.ui.components.sort.sorted
import kotlin.time.Duration.Companion.milliseconds

private const val SEARCH_DEBOUNCE_MS = 300L

internal class SongCollectionSongs
{
    var sourceSongs by mutableStateOf<List<LocalSong>>(emptyList())
    var canSort by mutableStateOf(true)
    var sortState by mutableStateOf(SongSortState())
    private var searchQuery by mutableStateOf("")
    private var searchJob: Job? = null

    val orderedSongs: List<LocalSong> by derivedStateOf {
        if (canSort) sourceSongs.sorted(sortState) else sourceSongs
    }

    val visibleSongs: List<LocalSong> by derivedStateOf {
        val query = searchQuery.trim()
        if (query.isEmpty())
        {
            orderedSongs
        }
        else
        {
            orderedSongs.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.artist.contains(query, ignoreCase = true) ||
                    it.album.contains(query, ignoreCase = true)
            }
        }
    }

    fun applySearch(query: String, scope: CoroutineScope, onApplied: () -> Unit)
    {
        searchJob?.cancel()
        searchJob = scope.launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            searchQuery = query
            onApplied()
        }
    }
}

class SongCollectionViewModel(
    private val musicRepository: MusicRepository,
    private val playlistRepository: PlaylistRepository) : ViewModel()
{
    var uiState by mutableStateOf(
        SongCollectionUiState()
    )
        private set

    private val collectionSongs = SongCollectionSongs()

    private var currentJob: Job? = null

    private fun launchCollectionLoad(block: suspend () -> Unit)
    {
        currentJob?.cancel()

        uiState = uiState.copy(isLoading = true)

        currentJob =
            viewModelScope.launch {
                block()
            }
    }

    private fun refreshVisibleSongs()
    {
        uiState = uiState.copy(songs = collectionSongs.visibleSongs)
    }

    private fun updateCollection(
        title: String,
        subtitle: String,
        songs: List<LocalSong>,
        type: SongCollectionType,
        actionMode: SongActionMode = SongActionMode.Generic,
        canSort: Boolean = true,
    )
    {
        collectionSongs.sourceSongs = songs
        collectionSongs.canSort = canSort

        uiState =
            uiState.copy(
                isLoading = false,
                title = title,
                subtitle = subtitle,
                type = type,
                actionMode = actionMode,
                canSort = canSort,
            )

        refreshVisibleSongs()
    }

    fun loadPlaylist(playlist: Playlist)
    {
        launchCollectionLoad {
            playlistRepository.playlistContent(playlist)
                .collect { result ->
                    updateCollection(
                        title = playlist.name,
                        subtitle = "${result.songs.size} songs",
                        songs = result.songs,
                        type = SongCollectionType.Playlist(playlist.id, playlist.name),
                        actionMode = SongActionMode.Playlist(
                            playlistId = playlist.id,
                            editable = playlist.type == PlaylistType.User,
                            sortable = playlist.isSortable
                        ),
                        canSort = playlist.isSortable
                    )
                }
        }
    }

    private fun collectAlbum(album: AlbumSummary)
    {
        launchCollectionLoad {
            musicRepository
                .songsForAlbum(album.album)
                .collect { songs ->
                    updateCollection(
                        title = album.album,
                        subtitle =
                            buildString {
                                append(album.displayArtist)
                                append(" • ")
                                append(songs.size)
                                append(" songs")
                            },
                        songs = songs,
                        type = SongCollectionType.Album(album),
                    )
                }
        }

        uiState = uiState.copy(headerArtworkPath = album.artworkPath)
    }

    fun loadAlbum(album: AlbumSummary)
    {
        uiState =
            uiState.copy(
                title = album.album,
                type = SongCollectionType.Album(album)
            )

        collectAlbum(album)
    }

    fun loadAlbum(album: String)
    {
        uiState = uiState.copy(title = album)

        launchCollectionLoad {
            musicRepository
                .albumSummary(album)
                .collect { summary ->
                    summary?.let { collectAlbum(it) }
                }
        }
    }

    private fun collectArtist(artist: ArtistSummary, isAlbumArtist: Boolean = false)
    {
        launchCollectionLoad {
            val songsFlow = if (isAlbumArtist)
                musicRepository.songsForAlbumArtist(artist.artist)
            else
                musicRepository.songsForArtist(artist.artist)

            songsFlow
                .collect { songs ->
                    updateCollection(
                        title = artist.artist,
                        subtitle =
                            buildString {
                                append(artist.albumCount)
                                append(" albums • ")
                                append(songs.size)
                                append(" songs")
                            },
                        songs = songs,
                        type = SongCollectionType.Artist(artist)
                    )
                }
        }
    }

    fun loadArtist(artist: ArtistSummary)
    {
        uiState =
            uiState.copy(
                title = artist.artist,
                type = SongCollectionType.Artist(artist)
            )

        collectArtist(artist)
    }

    fun loadArtist(artist: String)
    {
        uiState = uiState.copy(title = artist)

        launchCollectionLoad {
            musicRepository
                .artistSummary(artist)
                .collect { summary ->
                    summary?.let { collectArtist(it) }
                }
        }
    }

    fun loadAlbumArtist(artist: ArtistSummary)
    {
        uiState =
            uiState.copy(
                title = artist.artist,
                type = SongCollectionType.Artist(artist)
            )

        collectArtist(artist, isAlbumArtist = true)
    }

    fun loadAlbumArtist(artist: String)
    {
        uiState = uiState.copy(title = artist)

        launchCollectionLoad {
            musicRepository
                .albumArtistSummary(artist)
                .collect { summary ->
                    summary?.let { collectArtist(it, isAlbumArtist = true) }
                }
        }
    }

    fun loadGenre(genre: GenreSummary)
    {
        launchCollectionLoad {
            musicRepository.songsForGenre(genre.genre).collect {
                songs ->
                    updateCollection(
                        title = genre.genre,
                        subtitle = buildString {
                                append(genre.artistCount)
                                append(" artists • ")
                                append(genre.songCount)
                                append(" songs")
                            },
                        songs = songs,
                        type = SongCollectionType.Genre(genre)
                    )
                }
        }
    }

    fun setSortOption(option: SongSortOption)
    {
        val sortState = uiState.sortState.copy(option = option)
        collectionSongs.sortState = sortState
        uiState = uiState.copy(sortState = sortState)

        refreshVisibleSongs()
    }

    fun toggleSortDirection()
    {
        val sortState = uiState.sortState.copy(
            direction =
                if (uiState.sortState.direction == SortDirection.Ascending)
                {
                    SortDirection.Descending
                }
                else
                {
                    SortDirection.Ascending
                }
        )
        collectionSongs.sortState = sortState
        uiState = uiState.copy(sortState = sortState)

        refreshVisibleSongs()
    }

    fun setSearchQuery(query: String)
    {
        if (query == uiState.searchQuery)
        {
            return
        }

        uiState = uiState.copy(searchQuery = query)
        collectionSongs.applySearch(query, viewModelScope, ::refreshVisibleSongs)
    }
}