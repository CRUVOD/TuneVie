package com.example.tunevie.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.remote.GenreSummary
import com.example.tunevie.ui.components.simpleVerticalScrollbar
import com.example.tunevie.ui.components.sort.GenreSortOption
import com.example.tunevie.ui.components.sort.SortDirection
import com.example.tunevie.ui.components.sort.sortedGenres
import kotlinx.coroutines.launch

@Composable
fun GenreScreen(
    genres: List<GenreSummary>,
    onGenreSelected: (GenreSummary) -> Unit,
    modifier: Modifier = Modifier)
{

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var sortOption by rememberSaveable { mutableStateOf(GenreSortOption.Genre) }
    var sortDirection by rememberSaveable { mutableStateOf(SortDirection.Ascending) }
    var showSortMenu by remember { mutableStateOf(false) }
    val sortedGenres = remember(genres, sortOption, sortDirection) {
        genres.sortedGenres(sortOption, sortDirection)
    }

    Column(modifier = modifier.fillMaxSize())
    {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        )
        {
            Box {
                FilledTonalButton(onClick = { showSortMenu = true }) {
                    Text(sortOption.label)
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    GenreSortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (option == sortOption) {
                                        Icon(Icons.Default.Check, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(option.label)
                                }
                            },
                            onClick = {
                                if (sortOption != option) {
                                    scope.launch { listState.scrollToItem(0) }
                                }
                                sortOption = option
                                showSortMenu = false
                            }
                        )
                    }
                }
            }
            FilledTonalIconButton(onClick = {
                sortDirection = if (sortDirection == SortDirection.Ascending)
                    SortDirection.Descending else SortDirection.Ascending
                scope.launch { listState.scrollToItem(0) }
            }) {
                Icon(
                    if (sortDirection == SortDirection.Ascending)
                        Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = "Sort direction: ${sortDirection.name}"
                )
            }
        }

        LazyColumn(modifier = modifier.simpleVerticalScrollbar(state = listState), state = listState)
        {
            items(items = sortedGenres, key = { it.genre }) { genre ->
                ListItem(
                    headlineContent = { Text(genre.genre) },
                    supportingContent = { Text("${genre.songCount} songs · ${genre.artistCount} artists") },

                    modifier = Modifier.clickable { onGenreSelected(genre) }
                )
                HorizontalDivider()
            }
        }
    }
}