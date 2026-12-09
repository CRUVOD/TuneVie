package cruvie.tunevie.service;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import cruvie.tunevie.entity.Song;
import cruvie.tunevie.record.ScanResult;
import cruvie.tunevie.record.ScannedSong;
import cruvie.tunevie.repository.SongRepository;
import jakarta.transaction.Transactional;

@Service
public class SyncService {

    private final LibraryScanService scanner;
    private final SongRepository repository;

    public SyncService(LibraryScanService scanner, SongRepository repository) {
        this.scanner = scanner;
        this.repository = repository;
    }

    @Transactional 
    public ScanResult SyncLibrary() {
        Map<String, Song> existingSongs = repository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        Song::getId,
                        Function.identity()));

        List<ScannedSong> scannedSongs = scanner.scan(existingSongs);
        Set<String> discoveredIds = new HashSet<>();

        int added = 0;
        int updated = 0;
        int unchanged = 0;

        for (ScannedSong scanned : scannedSongs) {

            discoveredIds.add(scanned.id());

            Song existing = existingSongs.get(scanned.id());

            if (existing == null) {

                repository.save(Song.toEntity(scanned));

                added++;

                continue;
            }

            if (existing.getChecksum().equals(scanned.checksum())) {
                if (!Objects.equals(existing.getYear(), scanned.year())) {
                    existing.setYear(scanned.year());
                    repository.save(existing);
                    updated++;
                } else {
                    unchanged++;
                }
                continue;
            }

            if (!existing.getChecksum().equals(scanned.checksum())) {
                existing.setTitle(scanned.title());
                existing.setArtist(scanned.artist());
                existing.setAlbum(scanned.album());
                existing.setYear(scanned.year());
                existing.setDurationMs(scanned.durationMs());
                existing.setFileSize(scanned.fileSize());
                existing.setRelativePath(scanned.relativePath());
                existing.setLastModified(scanned.lastModified());
                existing.setChecksum(scanned.checksum());

                repository.save(existing);

                updated++;
            }
        }

        List<Song> deletedSongs = repository.findAll()
                .stream()
                .filter(song -> !discoveredIds.contains(
                        song.getId()))
                .toList();
        repository.deleteAll(deletedSongs);

        return new ScanResult(
                added,
                updated,
                deletedSongs.size(),
                unchanged,
                scannedSongs.size());
    }
}