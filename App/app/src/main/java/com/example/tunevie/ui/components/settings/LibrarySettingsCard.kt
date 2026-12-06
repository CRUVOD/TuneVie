package com.example.tunevie.ui.components.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.ui.components.states.SettingsUiState

@Composable
fun LibrarySettingsCard(
    uiState: SettingsUiState,
    onSyncLibrary: () -> Unit)
{
    ElevatedCard {
        Column(
            modifier =
                Modifier.padding(16.dp)
        ) {

            Text(
                "Library",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(
                Modifier.height(8.dp)
            )

            FilledTonalButton(
                onClick =
                    onSyncLibrary,
                enabled =
                    !uiState.isSyncingLibrary
            )
            {
                if (uiState.isSyncingLibrary)
                {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                }
                else
                {
                    Icon(
                        Icons.Default.Sync,
                        contentDescription = null
                    )
                }

                Spacer(
                    Modifier.width(8.dp)
                )

                Text("Sync Library")
            }

            uiState.lastSyncTime?.let {
                Spacer(
                    Modifier.height(8.dp)
                )

                Text(
                    text =
                        "Last Sync: $it"
                )
            }
        }
    }
}