package com.example.tunevie.ui.components

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp

import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.player.QueueItem
import com.example.tunevie.ui.components.states.rememberSongActionState
import com.example.tunevie.ui.screens.SongRow
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun QueueSongListContent(
    listState: LazyListState,
    queue: List<QueueItem>,
    currentSongId: Long,
    collections: List<CollectionWithPlaylists>,
    actions: List<SongAction>,
    onPlay: (List<QueueItem>, QueueItem) -> Unit,
    onAddSongToPlaylist: (Long, String) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onRemoveQueueItem: (Long) -> Unit,
    modifier: Modifier = Modifier, )
{
    val songActionState = rememberSongActionState()

    val queue = remember(queue) {
        mutableStateListOf<QueueItem>().apply { addAll(queue) }
    }
    var draggedItemId by remember { mutableStateOf<Long?>(null) }

    val haptics = LocalHapticFeedback.current

    val reorderableLazyListState = rememberReorderableLazyListState(
        lazyListState = listState,
        onMove = { from, to ->
            // Adjust indices if you ever add a header item before the queue
            val fromIndex = from.index
            val toIndex = to.index

            if (fromIndex in queue.indices && toIndex in queue.indices) {
                val movedSong = queue.removeAt(fromIndex)
                queue.add(toIndex, movedSong)
                haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                onMoveQueueItem(from.index,to.index)
            }
        }
    )

    SongActionHost(
        state = songActionState,
        collections = collections,
        actions = actions,
        onAddSongToPlaylist = onAddSongToPlaylist,
    )

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(
            items = queue,
            key = { queueItem -> queueItem.id }
        ) { queueItem ->
            ReorderableItem(
                state = reorderableLazyListState,
                key = queueItem.id
            ) { isDragging ->
                val activeDrag = isDragging || draggedItemId == queueItem.id
                val dismissState = rememberSwipeToDismissBoxState(
                    positionalThreshold = { totalDistance -> totalDistance * 0.7f }
                )

                // Trigger removal once the swipe animation settles
                LaunchedEffect(dismissState.currentValue) {
                    if (dismissState.currentValue == SwipeToDismissBoxValue.StartToEnd) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        queue.remove(queueItem)
                        onRemoveQueueItem(queueItem.id)
                    }
                }

                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromEndToStart = false,
                    gesturesEnabled = !activeDrag, // Prevent swiping while dragging
                    backgroundContent = {}
                ) {
                    SongRow(
                        song = queueItem.song,
                        isHighlighted = queueItem.id == currentSongId,
                        isDragging = activeDrag,
                        onPlay = { onPlay(queue, queueItem) },
                        onActions = { songActionState.openQueueActions(queueItem) },
                        dragHandle = {
                            IconButton(
                                onClick = {},
                                modifier = Modifier.draggableHandle(
                                    onDragStarted = {
                                        draggedItemId = queueItem.id
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDragStopped = {
                                        draggedItemId = null
                                    }
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DragHandle,
                                    contentDescription = "Reorder ${queueItem.song.title}"
                                )
                            }
                        },
                        compact = true
                    )
                }
            }
        }
    }
}
