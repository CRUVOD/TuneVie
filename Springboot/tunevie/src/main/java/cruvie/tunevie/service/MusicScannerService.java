package cruvie.tunevie.service;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import cruvie.tunevie.configuration.MusicProperties;
import cruvie.tunevie.record.DiscoveredSong;

import java.io.IOException;

import org.springframework.stereotype.Service;

@Service
public class MusicScannerService {

    private final MusicProperties properties;

    public MusicScannerService(MusicProperties properties) {
        System.out.println(properties);
        this.properties = properties;
    }

    public List<DiscoveredSong> discoverSongs() throws IOException {

    Path musicRoot = Path.of(properties.libraryPath());

    try (Stream<Path> stream = Files.walk(musicRoot)) {

        return stream
                .filter(Files::isRegularFile)
                .filter(path ->
                        path.getFileName()
                                .toString()
                                .toLowerCase()
                                .endsWith(".mp3"))
                .map(path -> {
                    try {

                        return new DiscoveredSong(
                                path,
                                musicRoot.relativize(path),
                                Files.size(path),
                                Files.getLastModifiedTime(path)
                                        .toMillis()
                        );

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();
    }
}
}