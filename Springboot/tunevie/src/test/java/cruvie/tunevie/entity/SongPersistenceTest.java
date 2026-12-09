package cruvie.tunevie.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import cruvie.tunevie.repository.SongRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite::memory:",
        "spring.datasource.hikari.maximum-pool-size=1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SongPersistenceTest {

    @Autowired
    private SongRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void recordsInsertTimeAndDoesNotOverwriteItOnUpdate() {
        Song song = new Song();
        song.setId("new");
        repository.saveAndFlush(song);
        Instant dateAdded = repository.findById("new").orElseThrow().getDateAdded();
        assertNotNull(dateAdded);

        song.setDateAdded(Instant.parse("2000-01-01T00:00:00Z"));
        song.setYear(2024);
        repository.saveAndFlush(song);
        Song saved = repository.findById("new").orElseThrow();
        assertEquals(dateAdded, saved.getDateAdded());
        assertEquals(2024, saved.getYear());
    }

    @Test
    void leavesLegacyDateUnknownWhenUpdatingExistingSong() {
        Song song = new Song();
        song.setId("legacy");
        repository.saveAndFlush(song);
        jdbc.update("update songs set date_added = null where id = ?", "legacy");

        Song legacy = repository.findById("legacy").orElseThrow();
        legacy.setYear(1990);
        repository.saveAndFlush(legacy);

        assertNull(repository.findById("legacy").orElseThrow().getDateAdded());
    }
}
