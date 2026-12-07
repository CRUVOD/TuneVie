package com.example.tunevie.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Slider
import androidx.compose.ui.unit.dp
import com.example.tunevie.ui.components.states.NowPlayingState

@Composable
fun MiniPlayer(
    state: NowPlayingState,
    currentPositionMs: Long,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onOpenPlayer: () -> Unit
) {

    val songTitle = state.title ?: return
    val songArtist = state.artist

    if (state.title.isBlank()) {
        return
    }

    val safeDuration =
        maxOf(
            1L,
            state.durationMs
        )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(8.dp)
            .clickable{onOpenPlayer()}
    ) {

        Column(modifier = Modifier.padding(12.dp))
        {
            Text(text = songTitle)
            Text(text = songArtist)

            Slider(
                value =
                    currentPositionMs
                        .coerceIn(
                            0L,
                            safeDuration
                        )
                        .toFloat(),
                onValueChange = { onSeek(it.toLong()) },
                valueRange = 0f..safeDuration.toFloat())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween)
            {
                Text(formatDuration(currentPositionMs))

                Text(formatDuration(state.durationMs))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center)
            {
                IconButton(
                    onClick = onPrevious
                ) {
                    Icon(
                        Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = null
                    )
                }

                IconButton(
                    onClick = {
                        if (state.isPlaying)
                            onPause()
                        else
                            onResume()
                    }
                ) {
                    Icon(
                        imageVector =
                            if (state.isPlaying)
                                Icons.Default.Pause
                            else
                                Icons.Default.PlayArrow,

                        contentDescription = null
                    )
                }

                IconButton(
                    onClick = onNext
                ) {
                    Icon(
                        Icons.AutoMirrored.Default.ArrowForward,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

fun formatDuration(durationMs: Long): String
{
    val totalSeconds = durationMs / 1000

    val minutes = totalSeconds / 60

    val seconds = totalSeconds % 60

    return "%d:%02d".format(minutes, seconds)
}