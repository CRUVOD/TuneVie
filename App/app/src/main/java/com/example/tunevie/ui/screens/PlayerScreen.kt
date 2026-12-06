package com.example.tunevie.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.graphics.BitmapFactory
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.tunevie.ui.components.states.NowPlayingState
import com.example.tunevie.ui.components.formatDuration

@Composable
fun PlayerScreen(
    modifier: Modifier = Modifier,
    state: NowPlayingState,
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .aspectRatio(1f)
            ){
                state.artwork?.let { artworkBytes ->
                    val bitmap =
                        remember(artworkBytes) {

                            BitmapFactory.decodeByteArray(
                                artworkBytes,
                                0,
                                artworkBytes.size
                            )
                        }

                    Image(
                        bitmap = bitmap.asImageBitmap(),

                        contentDescription = null,

                        contentScale = ContentScale.Crop,

                        modifier = Modifier.fillMaxSize()
                    )

                } ?: run {

                    Icon(
                        imageVector = Icons.Default.Album,
                        contentDescription = null,
                        modifier = Modifier.size(128.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        state.title?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Text(
            text = state.artist,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { onArtistSelected(state.artist) }
        )

        Text(
            text = state.album,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { onAlbumSelected(state.album) }
        )

        Spacer(Modifier.height(24.dp))

        Slider(
            value = state.currentPositionMs.toFloat(),

            onValueChange = {value -> onSeek(value.toLong())},

            valueRange =
                0f..maxOf(
                    1f,
                    state.durationMs.toFloat()
                )
        )

        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween)
        {
            Text(formatDuration(state.currentPositionMs))

            Text(formatDuration(state.durationMs))
        }

        Spacer(Modifier.height(24.dp))

        Row {
            IconButton(onClick = { onCycleRepeatMode() })
            {
                Icon(
                    imageVector =
                        if (state.repeatMode == Player.REPEAT_MODE_OFF)
                            Icons.AutoMirrored.Filled.ArrowForwardIos
                        else if (state.repeatMode == Player.REPEAT_MODE_ONE)
                            Icons.Default.Repeat
                        else
                            Icons.Default.Recycling,
                    contentDescription = null
                )
            }

            IconButton(onClick = onPrevious)
            {
                Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = null)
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

            IconButton(onClick = onNext)
            {
                Icon(Icons.AutoMirrored.Default.ArrowForward, contentDescription = null)
            }

            IconButton(onClick = { onOpenQueue() })
            {
                Icon(imageVector = Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null)
            }
        }
    }
}