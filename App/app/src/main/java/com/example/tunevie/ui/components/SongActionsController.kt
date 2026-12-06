package com.example.tunevie.ui.components

import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.viewmodel.PlaybackViewModel
import com.example.tunevie.viewmodel.PlaylistViewModel

class SongActionsController(
    private val playbackViewModel: PlaybackViewModel,
    private val playlistViewModel: PlaylistViewModel
)
{
    fun addToQueue(song: LocalSong)
    {
        playbackViewModel.addToQueue(song)
    }

    fun addToPlaylist(playlistId: Long, songId: String)
    {
        playlistViewModel.addSongToPlaylist(playlistId, songId)
    }

    fun removeFromPlaylist(song: LocalSong)
    {
        playlistViewModel.removeSongFromPlaylist(song.id)
    }
}