package cruvie.tunevie.record;

public record SongMetadata(
        String title,
        String artist,
        String albumArtist,
        String album,
        String genre,
        Integer trackNumber,
        Integer year,
        Long BPM,
        Long durationMs
) {}