package cruvie.tunevie.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.AudioHeader;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class MetadataExtractorServiceTest {

    @Test
    void extractsYearWithoutLosingOtherMetadataForInvalidOrMissingYear() throws Exception {
        AudioFile audioFile = mock(AudioFile.class);
        AudioHeader header = mock(AudioHeader.class);
        Tag tag = mock(Tag.class);
        when(audioFile.getTag()).thenReturn(tag);
        when(audioFile.getAudioHeader()).thenReturn(header);
        when(tag.getFirst(FieldKey.TITLE)).thenReturn("Title");
        when(tag.getFirst(FieldKey.YEAR)).thenReturn(" 2024 ", "1999-12-31", "2020-04-03T10:30", "", "invalid");

        try (MockedStatic<AudioFileIO> audioFileIO = mockStatic(AudioFileIO.class)) {
            audioFileIO.when(() -> AudioFileIO.read(any())).thenReturn(audioFile);
            MetadataExtractorService extractor = new MetadataExtractorService();
            Path file = Path.of("song.mp3");

            assertEquals(2024, extractor.extract(file).year());
            assertEquals(1999, extractor.extract(file).year());
            assertEquals(2020, extractor.extract(file).year());
            var missing = extractor.extract(file);
            var invalid = extractor.extract(file);
            assertNull(missing.year());
            assertNull(invalid.year());
            assertEquals("Title", invalid.title());
        }
    }
}
