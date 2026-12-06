package cruvie.tunevie.record;

public record SongSummaryDTO(
        String id,
        String title,
        String artist,
        String album,
        Long durationMs
) {}