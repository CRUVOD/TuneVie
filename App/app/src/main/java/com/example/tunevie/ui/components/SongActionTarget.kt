package com.example.tunevie.ui.components

import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.player.QueueItem

data class SongActionTarget(
    val song: LocalSong,
    val queueItem: QueueItem? = null
)
