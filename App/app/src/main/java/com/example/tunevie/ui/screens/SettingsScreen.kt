package com.example.tunevie.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.remote.SyncState
import com.example.tunevie.ui.components.dialogs.SyncProgressDialog
import com.example.tunevie.ui.components.states.SettingsUiState
import com.example.tunevie.ui.components.settings.LibrarySettingsCard
import com.example.tunevie.ui.components.settings.NetworkSettingsCard
import com.example.tunevie.ui.components.settings.StatisticsSettingsCard

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onSyncLibrary: () -> Unit,
    syncState: SyncState,
    onApiBaseUrlChanged: (String) -> Unit,
    onPlayCountThresholdChanged : (Float) -> Unit,
    modifier: Modifier = Modifier,
    showSyncProgress: Boolean = true
)
{
    if (showSyncProgress) {
        SyncProgressDialog(syncState)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp))
    {

        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            LibrarySettingsCard(
                uiState = uiState,
                onSyncLibrary = onSyncLibrary
            )
        }

        item {
            NetworkSettingsCard(
                uiState = uiState,
                onApiBaseUrlChanged = onApiBaseUrlChanged
            )
        }

        item {
            StatisticsSettingsCard(uiState, onPlayCountThresholdChanged)
        }
    }
}