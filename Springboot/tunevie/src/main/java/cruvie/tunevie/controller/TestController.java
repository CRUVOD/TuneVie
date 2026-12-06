package cruvie.tunevie.controller;

import cruvie.tunevie.service.MusicScannerService;
import cruvie.tunevie.service.MetadataExtractorService;
import cruvie.tunevie.service.LibraryScanService;
import cruvie.tunevie.record.DiscoveredSong;
import cruvie.tunevie.record.SongMetadata;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final MusicScannerService scanner;
    private final MetadataExtractorService extractor;

    public TestController(MusicScannerService scanner, MetadataExtractorService extractor,
            LibraryScanService libraryScanService) {
        this.scanner = scanner;
        this.extractor = extractor;
    }

    @GetMapping("/scan")
    public List<DiscoveredSong> scan() throws IOException {
        return scanner.discoverSongs();
    }

    @GetMapping("/metadata")
    public SongMetadata metadata()
            throws IOException {

        DiscoveredSong song = scanner.discoverSongs()
                .get(0);

        return extractor.extract(
                song.absolutePath());
    }
}