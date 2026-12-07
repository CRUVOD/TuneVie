package com.example.tunevie.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.NotInterested
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.playlists.CollectionWithPlaylists
import com.example.tunevie.player.QueueItem
import com.example.tunevie.player.QueueSession
import com.example.tunevie.ui.components.QueuePickerSheet
import com.example.tunevie.ui.components.QueueSongListContent
import com.example.tunevie.ui.components.SongAction
import com.example.tunevie.ui.components.formatDuration
import com.example.tunevie.ui.components.states.QueueUiState
import kotlinx.coroutines.launch

@Composable
fun QueueScreen(
    uiState: QueueUiState,
    listState: LazyListState,
    collections: List<CollectionWithPlaylists>,
    sessions: List<QueueSession>,
    activeSessionId: Long?,
    onSwitchSession: (Long) -> Unit,
    actions: List<SongAction>,
    onPlay: (queue: List<QueueItem>, song: QueueItem) -> Unit,
    onAddSongToPlaylist: (Long, String) -> Unit,
    onMoveQueueItem: (from: Int, to: Int) -> Unit,
    onRemoveQueueItem: (Long) -> Unit,
    onShuffleUpcoming: () -> Unit,
    onClearUpcomingQueue: () -> Unit,
    onRenameQueue: (Long, String) -> Unit,
    onDeleteQueue: (QueueSession) -> Unit,
    modifier: Modifier = Modifier)
{
    val activeSession = sessions.firstOrNull { it.id == activeSessionId }

    val totalDurationMs = activeSession?.queue?.sumOf { it.song.durationMs } ?: 0L
    val coroutineScope = rememberCoroutineScope()
    val currentSongIndex = uiState.queue.indexOfFirst { it.id == uiState.currentSongId }

    var showQueuePicker by remember {
        mutableStateOf(false)
    }

    if (showQueuePicker) {
        QueuePickerSheet(
            sessions = sessions,
            activeSessionId = activeSessionId,
            onSessionSelected = {
                onSwitchSession(it)
                showQueuePicker = false
            },
            onDismiss = { showQueuePicker = false },
            onRenameQueue = onRenameQueue,
            onDeleteQueue = onDeleteQueue,
        )
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        {
            Text(
                text = activeSession?.metadata?.name ?: "Queue",
                style = MaterialTheme.typography.headlineMedium
            )
            activeSession?.let { session ->
                Text(
                    text = "${session.queue.size} songs • " + formatDuration(durationMs = totalDurationMs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp))
            {
                FilledTonalIconButton(onClick = { showQueuePicker = true })
                {
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = "Queues")
                }

                FilledTonalIconButton(
                    onClick = {
                        coroutineScope.launch {
                            listState.animateScrollToItem(currentSongIndex)
                        }
                    },
                    enabled = currentSongIndex >= 0
                )
                {
                    Icon(
                        Icons.Default.MyLocation,
                        contentDescription = "Scroll to currently playing song"
                    )
                }

                FilledTonalIconButton(onClick = onShuffleUpcoming)
                {
                    Icon(Icons.Default.Shuffle, contentDescription = "Shuffle Upcoming")
                }

                FilledTonalIconButton(onClick = onClearUpcomingQueue)
                {
                    Icon(Icons.Default.NotInterested, contentDescription = "Clear Upcoming")
                }
            }
        }
        if (uiState.queue.isEmpty() || uiState.currentSongId == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center)
            {
                Text("Queue is empty")
            }

        } else {
            QueueSongListContent(
                listState = listState,
                queueItems = uiState.queue,
                collections = collections,
                actions = actions,
                currentSongId = uiState.currentSongId,
                onPlay = onPlay,
                onAddSongToPlaylist = onAddSongToPlaylist,
                onMoveQueueItem = onMoveQueueItem,
                onRemoveQueueItem = onRemoveQueueItem,
                modifier = Modifier.weight(1f)
            )
        }
    }

}