package cruvie.tunevie.record;

import java.time.LocalDate;

public record LibrarySongDTO(

        String id,

        String title,

        String artist,

        String albumArtist,

        String album,

        String genre,
        
        Long durationMs,

        Integer year,

        Long BPM,

        String checksum,

        Long fileSize,

        LocalDate dateAdded
) {}