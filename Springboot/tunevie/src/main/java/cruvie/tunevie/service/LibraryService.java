package cruvie.tunevie.service;

import cruvie.tunevie.record.LibraryResponseDTO;
import cruvie.tunevie.record.LibrarySongDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import cruvie.tunevie.repository.SongRepository;

@Service
@RequiredArgsConstructor
public class LibraryService {

    private final LibrarySyncService librarySyncService;

    private final SongRepository repository;

    public LibraryResponseDTO getLibrary() 
    {
        librarySyncService.SyncLibrary();

        List<LibrarySongDTO> songs =
                repository.findAll()
                        .stream()
                        .map(song ->
                                new LibrarySongDTO(
                                        song.getId(),
                                        song.getTitle(),
                                        song.getArtist(),
                                        song.getAlbum(),
                                        song.getGenre(),
                                        song.getDurationMs(),
                                        song.getChecksum(),
                                        song.getFileSize()
                                )
                        )
                        .toList();

        return new LibraryResponseDTO(
                songs
        );
    }
}