package com.example.tunevie.ui.components.sort

import com.example.tunevie.data.remote.AlbumSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class AlbumSortingTest {
    private fun album(name: String, songs: Int, duration: Long) =
        AlbumSummary(name, "Artist", songs, 1, duration, null)

    @Test
    fun sortsByDurationAndSongCountInBothDirections() {
        val alpha = album("Alpha", 5, 100)
        val beta = album("Beta", 2, 300)
        val gamma = album("Gamma", 3, 200)
        val albums = listOf(alpha, beta, gamma)

        assertEquals(listOf(alpha, gamma, beta), albums.sortedAlbums(AlbumSortOption.Duration, SortDirection.Ascending))
        assertEquals(listOf(beta, gamma, alpha), albums.sortedAlbums(AlbumSortOption.Duration, SortDirection.Descending))
        assertEquals(listOf(beta, gamma, alpha), albums.sortedAlbums(AlbumSortOption.SongCount, SortDirection.Ascending))
        assertEquals(listOf(alpha, gamma, beta), albums.sortedAlbums(AlbumSortOption.SongCount, SortDirection.Descending))
    }

    @Test
    fun preservesSourceOrderByDefaultAndForEqualValues() {
        val alpha = album("Alpha", 2, 100)
        val beta = album("Beta", 2, 100)
        val albums = listOf(alpha, beta)

        assertEquals(albums, albums.sortedAlbums(AlbumSortOption.Album, SortDirection.Ascending))
        assertEquals(listOf(beta, alpha), albums.sortedAlbums(AlbumSortOption.Album, SortDirection.Descending))
        for (option in listOf(AlbumSortOption.Duration, AlbumSortOption.SongCount)) {
            for (direction in SortDirection.entries) {
                assertEquals(albums, albums.sortedAlbums(option, direction))
                assertEquals(emptyList<AlbumSummary>(), emptyList<AlbumSummary>().sortedAlbums(option, direction))
            }
        }
    }
}
