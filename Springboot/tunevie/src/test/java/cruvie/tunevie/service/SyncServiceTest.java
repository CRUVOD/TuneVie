package cruvie.tunevie.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cruvie.tunevie.entity.Song;
import cruvie.tunevie.record.ScannedSong;
import cruvie.tunevie.repository.SongRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class SyncServiceTest {

    @Test
    void updatesYearOnUnchangedAndChangedFilesWithoutChangingDateAdded() {
        LibraryScanService scanner = mock(LibraryScanService.class);
        SongRepository repository = mock(SongRepository.class);
        Song unchangedFile = song("one", "same");
        Song changedFile = song("two", "old");
        Song matchingFile = song("three", "same");
        matchingFile.setYear(2021);
        Instant dateAdded = Instant.parse("2020-01-01T00:00:00Z");
        unchangedFile.setDateAdded(dateAdded);
        changedFile.setDateAdded(dateAdded);
        when(repository.findAll()).thenReturn(List.of(unchangedFile, changedFile, matchingFile));
        when(scanner.scan(anyMap())).thenReturn(List.of(
                scanned("one", "same", 2024),
                scanned("two", "new", 2023),
                scanned("three", "same", 2021)));

        var result = new SyncService(scanner, repository).SyncLibrary();

        assertEquals(2, result.updated());
        assertEquals(1, result.unchanged());
        assertEquals(2024, unchangedFile.getYear());
        assertEquals(2023, changedFile.getYear());
        assertEquals(dateAdded, unchangedFile.getDateAdded());
        assertEquals(dateAdded, changedFile.getDateAdded());
        verify(repository).save(unchangedFile);
        verify(repository).save(changedFile);
        verify(repository, never()).save(matchingFile);
    }

    @Test
    void storesYearForNewSongs() {
        LibraryScanService scanner = mock(LibraryScanService.class);
        SongRepository repository = mock(SongRepository.class);
        when(repository.findAll()).thenReturn(List.of());
        when(scanner.scan(anyMap())).thenReturn(List.of(scanned("new", "checksum", 2022)));

        var result = new SyncService(scanner, repository).SyncLibrary();

        var song = org.mockito.ArgumentCaptor.forClass(Song.class);
        verify(repository).save(song.capture());
        assertEquals(1, result.added());
        assertEquals(2022, song.getValue().getYear());
    }

    private Song song(String id, String checksum) {
        Song song = new Song();
        song.setId(id);
        song.setChecksum(checksum);
        return song;
    }

    private ScannedSong scanned(String id, String checksum, Integer year) {
        return new ScannedSong(id, "Title", "Artist", "Album Artist", "Album",
                "Genre", 1, year, 120L, 1000L, 100L, id + ".mp3", 1L, checksum);
    }
}
