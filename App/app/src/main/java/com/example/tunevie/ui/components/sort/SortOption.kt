package com.example.tunevie.ui.components.sort

interface SortOption
{
    val label: String
}

enum class SongSortOption(override val label: String) : SortOption
{
    Title("Title"),
    Artist("Artist"),
    Album("Album"),
    Duration("Duration"),
}
