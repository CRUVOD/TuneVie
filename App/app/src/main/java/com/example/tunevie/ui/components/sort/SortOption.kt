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

enum class AlbumSortOption(override val label: String) : SortOption
{
    Album("Name"),
    Duration("Duration"),
    SongCount("Song count"),
}

enum class ArtistSortOption(override val label: String) : SortOption
{
    Artist("Name"),
    Duration("Duration"),
    SongCount("Song count"),
}

enum class GenreSortOption(override val label: String) : SortOption
{
    Genre("Genre"),
    Duration("Duration"),
    SongCount("Song count"),
}