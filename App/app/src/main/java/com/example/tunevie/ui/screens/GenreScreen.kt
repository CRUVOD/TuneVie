package com.example.tunevie.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.tunevie.data.remote.GenreSummary

@Composable
fun GenreScreen(
    genres: List<GenreSummary>,
    onGenreSelected: (GenreSummary) -> Unit,
    modifier: Modifier = Modifier)
{
    LazyColumn(modifier = modifier)
    {
        items(genres) { genre ->
            ListItem(
                headlineContent = { Text(genre.genre) },
                supportingContent = { Text("${genre.songCount} songs · ${genre.artistCount} artists") },

                modifier = Modifier.clickable { onGenreSelected(genre) }
            )
            HorizontalDivider()
        }
    }
}