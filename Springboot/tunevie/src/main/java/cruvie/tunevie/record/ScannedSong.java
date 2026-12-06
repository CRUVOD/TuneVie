package cruvie.tunevie.record;

public record ScannedSong(

        String id,

        String title,

        String artist,

        String album,

        String genre,

        Integer trackNumber,

        Long durationMs,

        Long fileSize,

        String relativePath,

        Long lastModified,

        String checksum
) {}