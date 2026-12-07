package com.example.tunevie.ui.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.ui.components.SongAction

@Composable
fun SongActionsDialog(
    song: LocalSong,
    title: String = song.title,
    actions: List<SongAction>,
    onActionSelected: (SongAction) -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column {
                actions.forEach { action ->
                    TextButton(
                        onClick = {
                            onActionSelected(action)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        )
                        {
                            Box(
                                modifier = Modifier.width(24.dp),
                                contentAlignment = Alignment.CenterStart
                            )
                            {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null
                                )
                            }

                            Spacer(
                                Modifier.width(16.dp)
                            )

                            Text(
                                text = action.label,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },

        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}