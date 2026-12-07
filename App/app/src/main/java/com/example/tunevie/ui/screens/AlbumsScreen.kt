package com.example.tunevie.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.ui.components.ArtworkImage
import com.example.tunevie.ui.components.simpleVerticalScrollbar

@Composable
fun AlbumsScreen(
    albums: List<AlbumSummary>,
    onAlbumSelected: (AlbumSummary) -> Unit,
    modifier: Modifier = Modifier)
{
    val listState = rememberLazyListState()

    LazyColumn(modifier = modifier.simpleVerticalScrollbar(state = listState), state = listState)
    {
        items(items = albums, key = { it.album })
        { album ->
            AlbumRow(
                album = album,
                onClick = { onAlbumSelected(album) }
            )
            HorizontalDivider()
        }
    }
}

@Composable
fun AlbumRow(
    album: AlbumSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier)
{
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        ArtworkImage(
            artworkPath = album.artworkPath,
            modifier =
                Modifier
                    .size(48.dp)
                    .clip(
                        RoundedCornerShape(8.dp)
                    )
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f))
        {
            Text(
                text = album.album,
                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )

            Text(
                text = "${album.displayArtist} • ${album.songCount} songs",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}