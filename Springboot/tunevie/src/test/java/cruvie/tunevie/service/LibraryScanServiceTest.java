package cruvie.tunevie.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cruvie.tunevie.entity.Song;
import cruvie.tunevie.record.DiscoveredSong;
import cruvie.tunevie.record.SongMetadata;
import cruvie.tunevie.util.SongIdGenerator;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LibraryScanServiceTest {

    @Test
    void carriesYearThroughNewAndExistingFileScans() throws Exception {
        MusicScannerService scanner = mock(MusicScannerService.class);
        MetadataExtractorService extractor = mock(MetadataExtractorService.class);
        ChecksumService checksum = mock(ChecksumService.class);
        SongIdGenerator idGenerator = new SongIdGenerator();
        Path path = Path.of("song.mp3");
        when(scanner.discoverSongs()).thenReturn(List.of(new DiscoveredSong(path, path, 100, 1)));
        when(extractor.extract(path)).thenReturn(new SongMetadata(
                "Title", "Artist", "Album Artist", "Album", "Genre", 1, 2024, 120L, 1000L));
        when(checksum.calculate(path)).thenReturn("checksum");
        LibraryScanService service = new LibraryScanService(scanner, extractor, idGenerator, checksum);

        assertEquals(2024, service.scan(Map.of()).get(0).year());
        Song existing = new Song();
        existing.setLastModified(1L);
        existing.setChecksum("checksum");
        assertEquals(2024, service.scan(Map.of(idGenerator.generate(path.toString()), existing)).get(0).year());
    }
}
