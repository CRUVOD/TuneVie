package cruvie.tunevie.record;

public record SongMetadata(
        String title,
        String artist,
        String album,
        String genre,
        Integer trackNumber,
        Long durationMs
) {}