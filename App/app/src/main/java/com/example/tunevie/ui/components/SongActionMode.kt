package com.example.tunevie.ui.components

sealed interface SongActionMode
{
    data object Generic :
        SongActionMode

    data class Playlist(
        val playlistId: Long,
        val editable: Boolean,
        val sortable: Boolean,
    ) : SongActionMode
}