package com.example.tunevie.ui.components

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.ui.components.states.rememberSongActionState
import com.example.tunevie.ui.screens.SongRow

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

    val songActionState =
        rememberSongActionState()

    SongActionHost(
        state = songActionState,
        collections = collections,
        actions = actions,
        onAddSongToPlaylist = onAddSongToPlaylist
    )

    LazyColumn(modifier = modifier)
    {
        items(items = songs, key = { it.id })
        { song ->
            SongRow(
                song = song,
                onPlay = { onPlay(queue, song) },
                onActions = { songActionState.openSongActions(song) }
            )
        }
    }
}