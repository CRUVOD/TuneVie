package cruvie.tunevie.service;

import cruvie.tunevie.entity.Song;
import cruvie.tunevie.record.DiscoveredSong;
import cruvie.tunevie.record.SongMetadata;
import cruvie.tunevie.util.SongIdGenerator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import cruvie.tunevie.record.ScannedSong;

@Service
public class LibraryScanService {

    private final MusicScannerService scanner;
    private final MetadataExtractorService extractor;
    private final SongIdGenerator idGenerator;
    private final ChecksumService checksumService;

    public LibraryScanService(
            MusicScannerService scanner,
            MetadataExtractorService extractor,
            SongIdGenerator idGenerator,
            ChecksumService checksumService) {
        this.scanner = scanner;
        this.extractor = extractor;
        this.idGenerator = idGenerator;
        this.checksumService = checksumService;
    }

    public List<ScannedSong> scan(Map<String, Song> existingSongs) {
        try {
            List<DiscoveredSong> files = scanner.discoverSongs();

            return files.stream().map(file -> ScanSong(file, existingSongs)).toList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to scan library", e);
        }
    }

    private ScannedSong ScanSong(DiscoveredSong file, Map<String, Song> existingSongs) {
        SongMetadata metadata = extractor.extract(file.absolutePath());

        String relativePath = file.relativePath().toString();

        String id = idGenerator.generate(relativePath);

        Song existing = existingSongs.get(id);

        // If the song exists and the last modified timestamp matches, we can reuse the existing checksum.
        
        if (existing != null && Objects.equals(
                existing.getLastModified(),
                file.lastModified())) {

            return new ScannedSong(
                    id,
                    metadata.title(),
                    metadata.artist(),
                    metadata.albumArtist(),
                    metadata.album(),
                    metadata.genre(),
                    metadata.trackNumber(),
                    metadata.year(),
                    metadata.BPM(),
                    metadata.durationMs(),
                    file.fileSize(),
                    relativePath,
                    file.lastModified(),
                    existing.getChecksum());
        }

        // Otherwise, we need to calculate a new checksum.

        String checksum = checksumService.calculate(file.absolutePath());

        return new ScannedSong(
                id,
                metadata.title(),
                metadata.artist(),
                metadata.albumArtist(),
                metadata.album(),
                metadata.genre(),
                metadata.trackNumber(),
                metadata.year(),
                metadata.BPM(),
                metadata.durationMs(),
                file.fileSize(),
                relativePath,
                file.lastModified(),
                checksum);
    }
}
