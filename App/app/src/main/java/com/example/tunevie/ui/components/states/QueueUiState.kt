package com.example.tunevie.ui.components.states

import androidx.compose.runtime.Immutable
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.player.QueueItem

@Immutable
data class QueueUiState(
    val queue: List<QueueItem>,
    val currentSongId: Long?,
    val queueSize: Int
)