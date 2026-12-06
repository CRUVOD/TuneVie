package cruvie.tunevie.record;

public record SongDetailsDTO(
        String id,
        String title,
        String artist,
        String album,
        String genre,
        Long durationMs,
        Long fileSize,
        String relativePath
) {}