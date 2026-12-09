package cruvie.tunevie.service;

import java.nio.file.Path;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import cruvie.tunevie.record.SongMetadata;

@Service
public class MetadataExtractorService {

    private static final Logger logger = LoggerFactory.getLogger(MetadataExtractorService.class);

    public SongMetadata extract(Path mp3File) {

        try {

            AudioFile audioFile = AudioFileIO.read(mp3File.toFile());

            var tag = audioFile.getTag();

            String title = getOrDefault(
                    tag.getFirst(FieldKey.TITLE),
                    removeExtension(mp3File));

            String artist = getOrDefault(
                    tag.getFirst(FieldKey.ARTIST),
                    "Unknown Artist");

            String albumArtist = getOrDefault(
                    tag.getFirst(FieldKey.ALBUM_ARTIST),
                    artist);

            String album = getOrDefault(
                    tag.getFirst(FieldKey.ALBUM),
                    "Unknown Album");

            long BPM = 0L;
            try {
                BPM = Long.parseLong(tag.getFirst(FieldKey.BPM));
            } catch (NumberFormatException ignored) {
            }

            long durationMs = audioFile.getAudioHeader()
                    .getTrackLength() * 1000L;

            String genre = getOrDefault(
                    tag.getFirst(FieldKey.GENRE),
                    "Unknown Genre");

            Integer trackNumber = null;
            try {
                trackNumber = Integer.parseInt(tag.getFirst(FieldKey.TRACK));
            } catch (NumberFormatException ignored) {
            }

            Integer year = parseYear(tag.getFirst(FieldKey.YEAR), mp3File);

            return new SongMetadata(
                    title,
                    artist,
                    albumArtist,
                    album,
                    genre,
                    trackNumber,
                    year,
                    BPM,
                    durationMs);

        } catch (Exception e) {

            return new SongMetadata(
                    removeExtension(mp3File),
                    "Unknown Artist",
                    "Unknown Album Artist",
                    "Unknown Album",
                    "Unknown Genre",
                    null,
                    null,
                    0L,
                    0L);
        }
    }

    private Integer parseYear(String value, Path mp3File) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        String year = value.trim();
        if (!year.matches("\\d{4}(?:-\\d{2}(?:-\\d{2}(?:T\\d{2}:\\d{2}.*)?)?)?")) {
            logger.warn("Invalid year metadata '{}' in {}", value, mp3File);
            return 0;
        }
        return Integer.parseInt(year.substring(0, 4));
    }

    private String getOrDefault(
            String value,
            String fallback) {

        if (value == null || value.isBlank()) {
            return fallback;
        }

        return value;
    }

    private String removeExtension(Path mp3File) {
        String fileName = mp3File.getFileName().toString();
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return fileName;
        }
        return fileName.substring(0, lastDotIndex);
    }
}
