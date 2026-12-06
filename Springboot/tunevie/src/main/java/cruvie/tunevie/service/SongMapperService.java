package cruvie.tunevie.service;

import org.springframework.stereotype.Service;
import cruvie.tunevie.record.SongSummaryDTO;
import cruvie.tunevie.record.SongDetailsDTO;

import cruvie.tunevie.entity.Song;

@Service
public class SongMapperService {
    public SongSummaryDTO toSummary(Song song) {
        return new SongSummaryDTO(
                song.getId(),
                song.getTitle(),
                song.getArtist(),
                song.getAlbum(),
                song.getDurationMs());
    }

    public SongDetailsDTO toDetails(Song song) {
        return new SongDetailsDTO(
                song.getId(),
                song.getTitle(),
                song.getArtist(),
                song.getAlbum(),
                song.getGenre(),
                song.getDurationMs(),
                song.getFileSize(),
                song.getRelativePath());
    }

}