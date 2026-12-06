package cruvie.tunevie.record;

import java.nio.file.Path;

public record DiscoveredSong(
        Path absolutePath,
        Path relativePath,
        long fileSize,
        long lastModified
) {
}