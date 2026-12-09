package cruvie.tunevie.controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import lombok.RequiredArgsConstructor;
import cruvie.tunevie.service.SyncService;
import cruvie.tunevie.record.ScanResult;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final SyncService syncService;

    @GetMapping("/sync")
    public ScanResult syncLibrary() {
        return syncService.SyncLibrary();
    }

}