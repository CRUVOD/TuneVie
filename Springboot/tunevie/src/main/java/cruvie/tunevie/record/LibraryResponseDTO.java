package cruvie.tunevie.record;
import java.util.List;

public record LibraryResponseDTO(
        List<LibrarySongDTO> songs
) {}