package cruvie.tunevie.controller;
import cruvie.tunevie.record.LibraryResponseDTO;
import cruvie.tunevie.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/library")
@RequiredArgsConstructor
public class LibraryController {

    private final LibraryService libraryService;

    @GetMapping
    public LibraryResponseDTO getLibrary() 
    {
        return libraryService.getLibrary();
    }
}