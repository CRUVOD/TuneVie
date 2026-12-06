package cruvie.tunevie.record;

public record LibrarySongDTO(

        String id,

        String title,

        String artist,

        String album,

        String genre,

        Long durationMs,

        String checksum,

        Long fileSize
) {}