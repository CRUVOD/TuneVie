package cruvie.tunevie.repository;

import cruvie.tunevie.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SongRepository
        extends JpaRepository<Song, String> {
}