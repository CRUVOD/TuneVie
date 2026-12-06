package cruvie.tunevie.service;

import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.data.domain.Sort;
import lombok.RequiredArgsConstructor;
import cruvie.tunevie.repository.SongRepository;
import cruvie.tunevie.entity.Song;
import cruvie.tunevie.record.SongSummaryDTO;
import cruvie.tunevie.record.SongDetailsDTO;

@Service
@RequiredArgsConstructor
public class SongService {

    private final SongRepository repository;
    private final SongMapperService mapper;

    public List<SongSummaryDTO> getAllSongs() {
        return repository.findAll(Sort.by("artist")
                .ascending()
                .and(
                        Sort.by("album"))
                .and(
                        Sort.by("title")))
                .stream()
                .map(mapper::toSummary)
                .toList();
    }

    public SongDetailsDTO getSong(String id) {
        Song song = repository.findById(id)
                .orElseThrow();

        return mapper.toDetails(song);
    }

    public Song getEntity(String id) {
        return repository.findById(id)
                .orElseThrow();
    }

}