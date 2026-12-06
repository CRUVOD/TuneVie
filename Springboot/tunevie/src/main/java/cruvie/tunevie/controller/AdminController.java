package cruvie.tunevie.controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import cruvie.tunevie.service.LibrarySyncService;
import cruvie.tunevie.record.ScanResult;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final LibrarySyncService librarySyncService;

    @PostMapping("/sync")
    public ScanResult syncLibrary() {
        return librarySyncService.SyncLibrary();
    }

}