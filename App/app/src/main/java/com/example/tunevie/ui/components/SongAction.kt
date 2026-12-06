package com.example.tunevie.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.player.QueueItem

sealed interface SongAction {

    val label: String
    val icon: ImageVector

    data class Immediate(
        override val label: String,
        override val icon: ImageVector,
        val execute: (LocalSong) -> Unit
    ) : SongAction

    data object AddToPlaylist : SongAction {
        override val label = "Add To Playlist"
        override val icon = Icons.AutoMirrored.Filled.PlaylistAdd
    }
    data class QueueAction(
        override val label: String,
        override val icon: ImageVector,
        val execute: (QueueItem) -> Unit
    ) : SongAction

}