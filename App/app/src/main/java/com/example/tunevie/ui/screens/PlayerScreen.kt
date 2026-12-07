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
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.tunevie.ui.components.ArtworkImage
import com.example.tunevie.ui.components.states.NowPlayingState
import com.example.tunevie.ui.components.formatDuration

@Composable
fun PlayerScreen(
    modifier: Modifier = Modifier,
    state: NowPlayingState,
    currentPositionMs: () -> Long,
    onArtistSelected : (String) -> Unit,
    onAlbumSelected : (String) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onOpenQueue: () -> Unit,
    onSeek: (Long) -> Unit,
    onCycleRepeatMode: () -> Unit,)
{
    val backgroundColor =
        state.artworkColors?.background?.copy(alpha = 0.35f)
            ?: MaterialTheme.colorScheme.surface
    val accentColor =
        state.artworkColors?.accent
            ?: MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(backgroundColor)
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Card(modifier = Modifier.fillMaxWidth(0.95f).aspectRatio(1f))
            {
                ArtworkImage(
                    artworkPath = state.artworkPath,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        )
        {
            state.title?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = state.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = accentColor,
                modifier = Modifier.clickable { onArtistSelected(state.artist) }
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = state.album,
                style = MaterialTheme.typography.bodyMedium,
                color = accentColor,
                modifier = Modifier.clickable { onAlbumSelected(state.album) }
            )
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        )
        {
            Text(text = "Played ${state.playCount} times",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,)
            Text(text = "Queue: ${state.queueName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,)
        }

        Spacer(Modifier.height(14.dp))

        PlayerProgress(
            durationMs = state.durationMs,
            accentColor = accentColor,
            currentPositionMs = currentPositionMs,
            onSeek = onSeek
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceEvenly,
            verticalAlignment =
                Alignment.CenterVertically
        )
        {
            IconButton(onClick = onCycleRepeatMode)
            {
                Icon(
                    imageVector =
                        when (state.repeatMode)
                        {
                            Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                            Player.REPEAT_MODE_ALL -> Icons.Default.Repeat
                            else -> Icons.Default.KeyboardDoubleArrowRight
                        },
                    contentDescription = "Repeat Mode"
                )
            }

            FilledTonalIconButton(
                onClick = onPrevious,
                modifier = Modifier.size(56.dp)
            )
            {
                Icon(
                    Icons.Default.SkipPrevious,
                    contentDescription = null
                )
            }

            FilledIconButton(
                onClick = {
                    if (state.isPlaying)
                        onPause()
                    else
                        onResume()
                },
                colors = IconButtonColors(
                    contentColor = Color.Black,
                    containerColor = accentColor,
                    disabledContentColor = Color.Black,
                    disabledContainerColor = accentColor,
                ),
                modifier = Modifier.size(88.dp)
            )
            {
                Icon(
                    imageVector =
                        if (state.isPlaying)
                            Icons.Default.Pause
                        else
                            Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier =
                        Modifier.size(48.dp)
                )
            }

            FilledTonalIconButton(
                onClick = onNext,
                modifier = Modifier.size(56.dp)
            )
            {
                Icon(
                    Icons.Default.SkipNext,
                    contentDescription = null
                )
            }

            IconButton(onClick = onOpenQueue)
            {
                Icon(imageVector = Icons.AutoMirrored.Filled.QueueMusic, contentDescription = "Queue")
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun PlayerProgress(
    durationMs: Long,
    accentColor: Color,
    currentPositionMs: () -> Long,
    onSeek: (Long) -> Unit
)
{
    val positionMs = currentPositionMs()

    Slider(
        value = positionMs.toFloat(),
        onValueChange = { onSeek(it.toLong()) },
        valueRange = 0f..maxOf(1f, durationMs.toFloat()),
        colors = SliderDefaults.colors(
            thumbColor = accentColor,
            activeTrackColor = accentColor,
            inactiveTrackColor = Color.White.copy(alpha = 0.20f)
        )
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(formatDuration(positionMs))
        Text(formatDuration(durationMs))
    }
}