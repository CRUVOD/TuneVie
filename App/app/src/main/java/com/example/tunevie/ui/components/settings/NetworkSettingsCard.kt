package com.example.tunevie.ui.components.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.ui.components.states.SettingsUiState

@Composable
fun NetworkSettingsCard(
    uiState: SettingsUiState,
    onApiBaseUrlChanged: (String) -> Unit)
{
    ElevatedCard {
        Column(modifier = Modifier.padding(16.dp))
        {
            Text("Network", style = MaterialTheme.typography.titleMedium)

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.apiBaseUrl,
                onValueChange = onApiBaseUrlChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("API Base Address") },
                singleLine = true
            )
        }
    }
}