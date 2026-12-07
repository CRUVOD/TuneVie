package com.example.tunevie.viewmodel

import com.example.tunevie.data.remote.LocalSong
import com.example.tunevie.ui.components.sort.SongSortOption
import com.example.tunevie.ui.components.sort.SongSortState
import com.example.tunevie.ui.components.sort.SortDirection
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SongCollectionSongsTest {
    private fun song(id: String, title: String, artist: String = "", album: String = "") =
        LocalSong(
            id = id,
            title = title,
            artist = artist,
            album = album,
            genre = "",
            durationMs = 0,
            checksum = null,
            localPath = null,
            artworkPath = null,
            downloaded = false
        )

    @Test
    fun searchingReusesSortedSongsAndMatchesTitleArtistAndAlbum() = runBlocking {
        val songs = SongCollectionSongs()
        val alpha = song("1", "Alpha", artist = "Singer")
        val beta = song("2", "Beta", album = "Record")
        songs.sourceSongs = listOf(beta, alpha)

        val ordered = songs.orderedSongs
        assertEquals(listOf(alpha, beta), songs.visibleSongs)

        val applied = Channel<Unit>(Channel.UNLIMITED)
        suspend fun search(query: String) {
            songs.applySearch(query, this, { applied.trySend(Unit) })
            withTimeout(2000) { applied.receive() }
        }

        search(" SINGER ")
        assertEquals(listOf(alpha), songs.visibleSongs)
        assertSame(ordered, songs.orderedSongs)

        search("rec")
        assertEquals(listOf(beta), songs.visibleSongs)
        assertSame(ordered, songs.orderedSongs)

        search("ALP")
        assertEquals(listOf(alpha), songs.visibleSongs)
        assertSame(ordered, songs.orderedSongs)
    }

    @Test
    fun sourceAndSortChangesRecomputeWhileUnsortableCollectionsKeepSourceOrder() = runBlocking {
        val songs = SongCollectionSongs()
        val alpha = song("1", "Alpha")
        val beta = song("2", "Beta")
        val charlie = song("3", "Charlie")
        songs.sourceSongs = listOf(beta, alpha)
        assertEquals(listOf(alpha, beta), songs.visibleSongs)

        songs.sortState = SongSortState(SongSortOption.Title, SortDirection.Descending)
        assertEquals(listOf(beta, alpha), songs.visibleSongs)

        songs.canSort = false
        songs.sourceSongs = listOf(alpha, charlie, beta)
        val applied = Channel<Unit>(Channel.UNLIMITED)
        songs.applySearch("a", this) { applied.trySend(Unit) }
        withTimeout(2000) { applied.receive() }
        assertEquals(listOf(alpha, charlie, beta), songs.visibleSongs)

        songs.applySearch(" ", this) { applied.trySend(Unit) }
        withTimeout(2000) { applied.receive() }
        assertEquals(listOf(alpha, charlie, beta), songs.visibleSongs)
    }

    @Test
    fun searchWaitsFor300MillisecondsAndCancelsEarlierQueries() = runBlocking {
        val songs = SongCollectionSongs()
        val alpha = song("1", "Alpha")
        val beta = song("2", "Beta")
        songs.sourceSongs = listOf(beta, alpha)
        val applied = Channel<String>(Channel.UNLIMITED)

        songs.applySearch("alpha", this) { applied.trySend("alpha") }
        assertEquals(null, withTimeoutOrNull(200) { applied.receive() })
        assertEquals(listOf(alpha, beta), songs.visibleSongs)

        val started = System.nanoTime()
        songs.applySearch("beta", this) { applied.trySend("beta") }
        assertEquals(null, withTimeoutOrNull(200) { applied.receive() })
        assertEquals(listOf(alpha, beta), songs.visibleSongs)
        assertEquals("beta", withTimeout(2000) { applied.receive() })
        val elapsedMs = (System.nanoTime() - started) / 1_000_000
        org.junit.Assert.assertTrue("Search applied before 300 ms: $elapsedMs", elapsedMs >= 300)
        assertEquals(listOf(beta), songs.visibleSongs)
        assertEquals(null, applied.tryReceive().getOrNull())
    }
}
