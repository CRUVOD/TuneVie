package cruvie.tunevie.entity;

import cruvie.tunevie.record.ScannedSong;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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

    private String genre;

    private Integer trackNumber;

    private Long durationMs;

    private Long fileSize;

    private String relativePath;

    private Long lastModified;

    private String checksum;

    public static Song toEntity(ScannedSong scannedSong) {
        Song song = new Song();
        song.setId(scannedSong.id());
        song.setTitle(scannedSong.title());
        song.setArtist(scannedSong.artist());
        song.setAlbum(scannedSong.album());
        song.setGenre(scannedSong.genre());
        song.setTrackNumber(scannedSong.trackNumber());
        song.setDurationMs(scannedSong.durationMs());
        song.setFileSize(scannedSong.fileSize());
        song.setRelativePath(scannedSong.relativePath());
        song.setLastModified(scannedSong.lastModified());
        song.setChecksum(scannedSong.checksum());

        return song;
    }
}