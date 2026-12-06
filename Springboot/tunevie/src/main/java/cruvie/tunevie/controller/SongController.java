package cruvie.tunevie.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.RequiredArgsConstructor;
import cruvie.tunevie.service.SongService;
import cruvie.tunevie.entity.Song;
import cruvie.tunevie.record.SongDetailsDTO;
import java.nio.file.Path;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import cruvie.tunevie.configuration.MusicProperties;

@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
public class SongController 
{
    private final SongService service;
    private final MusicProperties musicProperties;

    @GetMapping("/{id}")
    public SongDetailsDTO getSong(@PathVariable("id") String id) 
    {
        return service.getSong(id);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable("id") String id) 
    {
        Song song = service.getEntity(id);
        Path path = Path.of(
                musicProperties.libraryPath(),
                song.getRelativePath());

        Resource resource = new FileSystemResource(
                path.toFile());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(resource);
    }
}