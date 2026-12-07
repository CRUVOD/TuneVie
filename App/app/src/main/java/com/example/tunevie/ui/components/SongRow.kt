package com.example.tunevie.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.remote.LocalSong
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
import kotlin.math.roundToInt


@Composable
fun SongRow(
    song: LocalSong,
    onPlay: () -> Unit,
    onActions: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    dragHandle: (@Composable () -> Unit)? = null,
    isDragging: Boolean = false,
    compact: Boolean = false,
    onArtworkSwipeDismiss: (() -> Unit)? = null,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onLongPressText: () -> Unit = {},
    onToggleSelection: () -> Unit = {}
) {
    val artworkSize = if (compact) 42.dp else 48.dp
    val artworkSpacing = if (compact) 8.dp else 12.dp
    val shape = RoundedCornerShape(8.dp)
    val borderModifier = if (isHighlighted || isSelected) {
        Modifier.border(
            width = 2.dp,
            color = if (isHighlighted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondary,
            shape = shape
        )
    } else {
        Modifier
    }

    val screenWidthPx = LocalWindowInfo.current.containerSize.width.toFloat()
    val dismissThresholdPx = screenWidthPx * 0.35f
    val coroutineScope = rememberCoroutineScope()
    val artworkOffsetX = remember(song.id) { Animatable(0f) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(artworkOffsetX.value.roundToInt(), 0) }
            .shadow(
                elevation = if (isDragging) 8.dp else 0.dp,
                shape = shape
            )
            .clip(shape)
            .background(
                if (isDragging) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else if (isSelected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
            .then(borderModifier)
            .clickable(onClick = onPlay)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        dragHandle?.invoke()

        Spacer(Modifier.width(8.dp))

        Box(
            modifier = Modifier.then(
                if (onArtworkSwipeDismiss != null && !isDragging) {
                    Modifier.pointerInput(song.id, dismissThresholdPx) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                val shouldDismiss = artworkOffsetX.value >= dismissThresholdPx
                                coroutineScope.launch {
                                    if (shouldDismiss) {
                                        artworkOffsetX.animateTo(screenWidthPx)
                                        onArtworkSwipeDismiss()
                                    } else {
                                        artworkOffsetX.animateTo(0f)
                                    }
                                }
                            },
                            onDragCancel = {
                                coroutineScope.launch {
                                    artworkOffsetX.animateTo(0f)
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                if (dragAmount > 0f || artworkOffsetX.value > 0f) {
                                    change.consume()
                                    val next = (artworkOffsetX.value + dragAmount)
                                        .coerceIn(0f, screenWidthPx)
                                    coroutineScope.launch {
                                        artworkOffsetX.snapTo(next)
                                    }
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
        ) {
            ArtworkImage(
                artworkPath = song.artworkPath,
                modifier = Modifier
                    .size(artworkSize)
                    .clip(RoundedCornerShape(6.dp))
            )
        }

        Spacer(Modifier.width(artworkSpacing))

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        )
        {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        onClick = {
                            if (isSelectionMode) onToggleSelection() else onPlay()
                        },
                        onLongClick = onLongPressText
                    ),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            )
            {
                Text(text = song.title,
                    style =
                        if (compact) { MaterialTheme.typography.bodyLarge}
                        else { MaterialTheme.typography.bodyLarge },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color =
                        if (isHighlighted || isSelected) { MaterialTheme.colorScheme.primary }
                        else { MaterialTheme.colorScheme.onSurface }
                )

                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (song.album.isNotBlank()) {
                    Text(
                        text = song.album,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant
                            .copy(alpha = 0.75f)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End)
            {
                Text(
                    text = formatDuration( song.durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(onClick = onActions) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More actions for ${song.title}"
            )
        }
    }
}