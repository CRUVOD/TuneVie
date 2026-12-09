package cruvie.tunevie.record;

public record ScannedSong(

        String id,

        String title,

        String artist,

        String albumArtist,

        String album,

        String genre,

        Integer trackNumber,

        Integer year,

        Long BPM,

        Long durationMs,

        Long fileSize,

        String relativePath,

        Long lastModified,

        String checksum
) {}