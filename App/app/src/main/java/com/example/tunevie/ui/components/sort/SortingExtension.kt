package com.example.tunevie.ui.components.sort

import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.data.remote.GenreSummary

fun List<AlbumSummary>.sortedAlbums(
    option: AlbumSortOption,
    direction: SortDirection
): List<AlbumSummary>
{
    return when (option)
    {
        AlbumSortOption.Album ->
            if (direction == SortDirection.Ascending) this else reversed()
        AlbumSortOption.Duration ->
            if (direction == SortDirection.Ascending) sortedBy { it.totalDuration }
            else sortedByDescending { it.totalDuration }
        AlbumSortOption.SongCount ->
            if (direction == SortDirection.Ascending) sortedBy { it.songCount }
            else sortedByDescending { it.songCount }
    }
}

fun List<ArtistSummary>.sortedArtists(
    option: ArtistSortOption,
    direction: SortDirection
): List<ArtistSummary>
{
    return when (option)
    {
        ArtistSortOption.Artist ->
            if (direction == SortDirection.Ascending) this else reversed()
        ArtistSortOption.Duration ->
            if (direction == SortDirection.Ascending) sortedBy { it.totalDuration }
            else sortedByDescending { it.totalDuration }
        ArtistSortOption.SongCount ->
            if (direction == SortDirection.Ascending) sortedBy { it.songCount }
            else sortedByDescending { it.songCount }
    }
}

fun List<GenreSummary>.sortedGenres(
    option: GenreSortOption,
    direction: SortDirection
): List<GenreSummary>
{
    return when (option)
    {
        GenreSortOption.Genre ->
            if (direction == SortDirection.Ascending) this else reversed()
        GenreSortOption.Duration ->
            if (direction == SortDirection.Ascending) sortedBy { it.totalDuration }
            else sortedByDescending { it.totalDuration }
        GenreSortOption.SongCount ->
            if (direction == SortDirection.Ascending) sortedBy { it.songCount }
            else sortedByDescending { it.songCount }
    }
}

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