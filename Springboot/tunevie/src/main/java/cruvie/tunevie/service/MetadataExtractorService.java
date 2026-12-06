package cruvie.tunevie.service;

import java.nio.file.Path;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.springframework.stereotype.Service;

import cruvie.tunevie.record.SongMetadata;

@Service
public class MetadataExtractorService {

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

            String album = getOrDefault(
                    tag.getFirst(FieldKey.ALBUM),
                    "Unknown Album");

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

            return new SongMetadata(
                    title,
                    artist,
                    album,
                    genre,
                    trackNumber,
                    durationMs);

        } catch (Exception e) {

            return new SongMetadata(
                    removeExtension(mp3File),
                    "Unknown Artist",
                    "Unknown Album",
                    "Unknown Genre",
                    null,
                    0L);
        }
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
