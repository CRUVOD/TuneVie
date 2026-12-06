package com.example.tunevie.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.player.QueueSession
import com.example.tunevie.ui.components.dialogs.RenameDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueuePickerSheet(
    sessions: List<QueueSession>,
    activeSessionId: Long?,
    onSessionSelected: (Long) -> Unit,
    onRenameQueue: (Long, String) -> Unit,
    onDeleteQueue: (QueueSession) -> Unit,
    onDismiss: () -> Unit)
{
    var queueToRename by remember {
        mutableStateOf<QueueSession?>(
            null
        )
    }

    queueToRename?.let { queue ->
        RenameDialog(
            title = "Rename Queue",
            initialValue = queue.metadata.name,
            label = "Queue Name",
            onConfirm = { newName ->
                if (
                    newName.isNotBlank() &&
                    newName != queue.metadata.name
                ) {
                    onRenameQueue(queue.id, newName)
                }
                queueToRename = null
            },
            onDismiss = { queueToRename = null }
        )
    }

    ModalBottomSheet(onDismissRequest = onDismiss)
    {
        Text(
            text = "Queues",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )

        if (sessions.isEmpty() || activeSessionId == null)

        {
            Text(
                text = "No queues yet",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )
        }
        else
        {
            LazyColumn {
                items(sessions, key = { it.id })
                { session ->
                    QueueSessionRow(
                        session = session,
                        isActive = session.id == activeSessionId,
                        onClick = { onSessionSelected(session.id)},
                        onRename = {queueToRename = it},
                        onDelete = { onDeleteQueue(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun QueueSessionRow(
    session: QueueSession,
    isActive: Boolean,
    onClick: () -> Unit,
    onRename: (QueueSession) -> Unit,
    onDelete: (QueueSession) -> Unit)
{
    ListItem(
        headlineContent = { Text(session.metadata.name) },
        supportingContent = { Text("${session.songCount} songs • " + formatDuration(session.totalDurationMs)) },
        leadingContent = {
            Icon(
                imageVector =
                    if (isActive)
                        Icons.Default.PlayArrow
                    else
                        Icons.AutoMirrored.Filled.QueueMusic,

                contentDescription = null
            )
        },
        trailingContent = {
            QueueSessionMenu(
                session = session,
                onRename = onRename,
                onDelete = onDelete)
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@Composable
fun QueueSessionMenu(
    session: QueueSession,
    onRename: (QueueSession) -> Unit,
    onDelete: (QueueSession) -> Unit)
{
    var expanded by remember {
        mutableStateOf(false)
    }

    Box {
        IconButton(onClick = { expanded = true })
        {
            Icon(Icons.Default.MoreVert, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false })
        {
            DropdownMenuItem(
                text = { Text("Rename") },
                onClick = {
                    expanded = false
                    onRename(session)
                }
            )

            DropdownMenuItem(
                text = { Text("Delete") },
                onClick = {
                    expanded = false
                    onDelete(session)
                }
            )
        }
    }
}