package com.example.tunevie.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.ui.components.states.rememberSongActionState

@Composable
fun SongListContent(
    songs: List<LocalSong>,
    queue: List<LocalSong>,
    collections: List<CollectionWithPlaylists>,
    actions: List<SongAction>,
    onPlay: (List<LocalSong>, LocalSong) -> Unit,
    onAddSongToPlaylist: (Long, String) -> Unit,
    modifier: Modifier = Modifier)
{

    val listState = rememberLazyListState()

    val songActionState = rememberSongActionState()

    LaunchedEffect(songs) {
        songActionState.retainSelection(songs.map { SongActionTarget(song = it) })
    }

    Column(modifier = modifier.fillMaxSize()) {
        SongActionHost(
            state = songActionState,
            orderedTargets = songs.map { SongActionTarget(song = it) },
            collections = collections,
            actions = actions,
            onAddSongToPlaylist = onAddSongToPlaylist
        )

        LazyColumn(modifier = Modifier.weight(1f).simpleVerticalScrollbar(state = listState), state = listState) {
            items(items = songs, key = { it.id }) { song ->
                val target = SongActionTarget(song = song)
                SongRow(
                    song = song,
                    onPlay = { onPlay(queue, song) },
                    onActions = { songActionState.openSongActions(song) },
                    isSelectionMode = songActionState.selectedTargets.isNotEmpty(),
                    isSelected = songActionState.isSelected(target),
                    onLongPressText = { songActionState.toggleSelection(target) },
                    onToggleSelection = { songActionState.toggleSelection(target) }
                )
            }
        }
    }
}