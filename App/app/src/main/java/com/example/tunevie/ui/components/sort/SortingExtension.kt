package com.example.tunevie.ui.components.sort

import com.example.tunevie.data.remote.LocalSong

fun List<LocalSong>.sorted(state: SongSortState): List<LocalSong>
{
    val sorted =
        when (state.option)
        {
            SongSortOption.Title ->
                sortedBy {
                    it.title.lowercase()
                }

            SongSortOption.Artist ->
                sortedBy {
                    it.artist.lowercase()
                }

            SongSortOption.Album ->
                sortedBy {
                    it.album.lowercase()
                }

            SongSortOption.Duration ->
                sortedBy {
                    it.durationMs
                }

//            SongSortOption.RecentlyAdded ->
//                sortedByDescending {
//                    it.dateAdded
//                }
        }

    return when (state.direction)
    {
        SortDirection.Ascending ->
            sorted

        SortDirection.Descending ->
            sorted.reversed()
    }
}