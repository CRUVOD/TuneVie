package cruvie.tunevie.entity;

import cruvie.tunevie.record.ScannedSong;
import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "songs")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Song {

    @Id
    private String id;

    private String title;

    private String artist;

    private String album;

    private String albumArtist;

    private String genre;

    private Integer trackNumber;

    private Integer year;

    private Long BPM;

    @Column(updatable = false)
    private Instant dateAdded;

    private Long durationMs;

    private Long fileSize;

    private String relativePath;

    private Long lastModified;

    private String checksum;

    @PrePersist
    void setDateAddedOnInsert() {
        if (dateAdded == null) {
            dateAdded = Instant.now();
        }
    }

    public static Song toEntity(ScannedSong scannedSong) {
        Song song = new Song();
        song.setId(scannedSong.id());
        song.setTitle(scannedSong.title());
        song.setArtist(scannedSong.artist());
        song.setAlbum(scannedSong.album());
        song.setAlbumArtist(scannedSong.albumArtist());
        song.setGenre(scannedSong.genre());
        song.setTrackNumber(scannedSong.trackNumber());
        song.setYear(scannedSong.year());
        song.setBPM(scannedSong.BPM());
        song.setDurationMs(scannedSong.durationMs());
        song.setFileSize(scannedSong.fileSize());
        song.setRelativePath(scannedSong.relativePath());
        song.setLastModified(scannedSong.lastModified());
        song.setChecksum(scannedSong.checksum());

        return song;
    }
}