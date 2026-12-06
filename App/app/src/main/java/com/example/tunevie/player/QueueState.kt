package com.example.tunevie.player

import com.example.tunevie.data.remote.LocalSong

data class QueueState(
    val items: List<QueueItem> = emptyList(),
    val currentIndex: Int = -1)
{
    val currentItem: QueueItem? get() = items.getOrNull(currentIndex)

    val currentSong: LocalSong? get() = currentItem?.song
}