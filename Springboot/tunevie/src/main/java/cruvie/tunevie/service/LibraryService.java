package cruvie.tunevie.service;

import cruvie.tunevie.record.LibraryResponseDTO;
import cruvie.tunevie.record.LibrarySongDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import cruvie.tunevie.repository.SongRepository;

@Service
@RequiredArgsConstructor
public class LibraryService {

    private final SongRepository repository;

    public LibraryResponseDTO getLibrary() 
    {
        List<LibrarySongDTO> songs =
                repository.findAll()
                        .stream()
                        .map(song ->
                                new LibrarySongDTO(
                                        song.getId(),
                                        song.getTitle(),
                                        song.getArtist(),
                                        song.getAlbumArtist(),
                                        song.getAlbum(),
                                        song.getGenre(),
                                        song.getDurationMs(),
                                        song.getYear(),
                                        song.getBPM(),
                                        song.getChecksum(),
                                        song.getFileSize(),
                                        LocalDate.ofInstant(song.getDateAdded(), java.time.ZoneId.systemDefault())
                                )
                        )
                        .toList();

        return new LibraryResponseDTO(
                songs
        );
    }
}