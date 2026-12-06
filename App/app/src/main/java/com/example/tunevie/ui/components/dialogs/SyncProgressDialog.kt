package com.example.tunevie.ui.components.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.remote.SyncState

@Composable
fun SyncProgressDialog(
    syncState: SyncState
) {

    if (syncState !is SyncState.Running) {
        return
    }

    AlertDialog(
        onDismissRequest = {},

        title = {
            Text("Synchronising Library")
        },

        text = {

            Column {

                Text(syncState.status)

                Spacer(
                    Modifier.height(8.dp)
                )

                LinearProgressIndicator(
                    progress = {
                        syncState.current.toFloat() /
                                syncState.total.toFloat()
                    }
                )

                Spacer(
                    Modifier.height(8.dp)
                )

                Text(
                    "${syncState.current}/${syncState.total}"
                )
            }
        },

        confirmButton = {}
    )
}