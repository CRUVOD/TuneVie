package com.example.tunevie.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp

import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.player.QueueItem
import com.example.tunevie.ui.components.SongActionTarget
import com.example.tunevie.ui.components.states.rememberSongActionState
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun QueueSongListContent(
    listState: LazyListState,
    queueItems: List<QueueItem>,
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

    val queue = remember(queueItems) {
        mutableStateListOf<QueueItem>().apply { addAll(queueItems) }
    }
    var draggedItemId by remember { mutableStateOf<Long?>(null) }

    val haptics = LocalHapticFeedback.current

    LaunchedEffect(queueItems) {
        songActionState.retainSelection(
            queueItems.map { SongActionTarget(song = it.song, queueItem = it) }
        )
    }

    val reorderableLazyListState = rememberReorderableLazyListState(
        lazyListState = listState,
        onMove = { from, to ->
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

    Column(modifier = modifier.fillMaxSize()) {
        SongActionHost(
            state = songActionState,
            orderedTargets = queue.map { SongActionTarget(song = it.song, queueItem = it) },
            collections = collections,
            actions = actions,
            onAddSongToPlaylist = onAddSongToPlaylist,
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().simpleVerticalScrollbar(state = listState),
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
                    val target = SongActionTarget(song = queueItem.song, queueItem = queueItem)

                    SongRow(
                        song = queueItem.song,
                        isHighlighted = queueItem.id == currentSongId,
                        isDragging = activeDrag,
                        onPlay = { onPlay(queue, queueItem) },
                        onActions = { songActionState.openQueueActions(queueItem) },
                        onArtworkSwipeDismiss = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            queue.remove(queueItem)
                            songActionState.retainSelection(
                                queue.map { SongActionTarget(song = it.song, queueItem = it) }
                            )
                            onRemoveQueueItem(queueItem.id)
                        },
                        isSelectionMode = songActionState.selectedTargets.isNotEmpty(),
                        isSelected = songActionState.isSelected(target),
                        onLongPressText = { songActionState.toggleSelection(target) },
                        onToggleSelection = { songActionState.toggleSelection(target) },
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
