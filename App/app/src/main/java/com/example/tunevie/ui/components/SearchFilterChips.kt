package com.example.tunevie.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.tunevie.ui.components.states.SearchFilter

@Composable
fun SearchFilterChips(
    selectedFilter: SearchFilter,
    onFilterChanged: (SearchFilter) -> Unit)
{
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp))
    {

        items(SearchFilter.entries)
        { filter ->
            FilterChip(
                selected = filter == selectedFilter,
                onClick = { onFilterChanged(filter) },
                label = {
                    Text(
                        filter.name
                            .lowercase()
                            .replaceFirstChar {
                                it.uppercase()
                            }
                    )
                }
            )
        }
    }
}