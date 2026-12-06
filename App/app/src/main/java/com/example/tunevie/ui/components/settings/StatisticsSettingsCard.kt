package com.example.tunevie.ui.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.ui.components.states.SettingsUiState

@Composable
fun StatisticsSettingsCard(
    uiState: SettingsUiState,
    onPlayCountThresholdChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
)
{
    ElevatedCard(
        modifier = modifier.fillMaxWidth()
    )
    {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        )
        {
            Text(
                text = "Playback Statistics",
                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )

            HorizontalDivider()

            StatisticRow(
                label = "Tracked Songs",
                value = uiState.trackedSongs.toString()
            )

            StatisticRow(
                label = "Total Plays",
                value = uiState.totalPlays.toString()
            )

            StatisticRow(label = "Listening Hours", value = String.format("%.1f", uiState.totalListeningHours))

            HorizontalDivider()

            Text(
                text = "Play Count Threshold",
                style =
                    MaterialTheme
                        .typography
                        .titleSmall
            )

            Text(
                text =
                    "A song counts as played once this percentage of the track has been listened to.",
                style =
                    MaterialTheme
                        .typography
                        .bodySmall,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )

            Row(
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(16.dp)
            )
            {
                Slider(
                    value =
                        uiState.playCountThreshold,
                    onValueChange =
                        onPlayCountThresholdChanged,
                    valueRange =
                        0.10f..1.00f,
                    modifier =
                        Modifier.weight(1f)
                )

                FilledTonalButton(
                    onClick = {}
                )
                {
                    Text(
                        "${(uiState.playCountThreshold * 100).toInt()}%"
                    )
                }
            }
        }
    }
}

@Composable
private fun StatisticRow(
    label: String,
    value: String
)
{
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.SpaceBetween
    )
    {
        Text(
            text = label,
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )

        Text(
            text = value,
            style =
                MaterialTheme
                    .typography
                    .bodyLarge
        )
    }
}