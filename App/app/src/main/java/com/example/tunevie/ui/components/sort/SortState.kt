package com.example.tunevie.ui.components.sort

data class SongSortState(
    val option: SongSortOption =
        SongSortOption.Title,
    val direction: SortDirection =
        SortDirection.Ascending
)