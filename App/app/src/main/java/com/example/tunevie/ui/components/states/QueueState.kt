package com.example.tunevie.ui.components.states

import com.example.tunevie.data.remote.LocalSong

data class QueueState(

    val queue: List<LocalSong> = emptyList(),

    val currentIndex: Int = -1
)