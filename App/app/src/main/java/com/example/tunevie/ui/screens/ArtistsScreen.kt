package com.example.tunevie.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.tunevie.data.remote.ArtistSummary

@Composable
fun ArtistsScreen(
    artists: List<ArtistSummary>,
    onArtistSelected: (ArtistSummary) -> Unit,
    modifier: Modifier = Modifier)
{
    LazyColumn(modifier = modifier)
    {
        items(artists) { artist ->
            ListItem(
                headlineContent = { Text(artist.artist) },
                supportingContent = { Text("${artist.songCount} songs · ${artist.albumCount} albums") },

                modifier = Modifier.clickable { onArtistSelected(artist) }
            )

            HorizontalDivider()
        }
    }
}