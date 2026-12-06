package com.example.tunevie.player

import com.example.tunevie.data.remote.LocalSong

data class QueueItem(

    val id: Long,

    val song: LocalSong
)
