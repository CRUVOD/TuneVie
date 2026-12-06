package cruvie.tunevie.service;

import org.springframework.stereotype.Service;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

@Service
public class ChecksumService {

    public String calculate(Path absolutePath) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            try (InputStream input = Files.newInputStream(absolutePath)) {

                byte[] buffer = new byte[8192];

                int read;

                while ((read = input.read(buffer)) != -1) {

                    digest.update(
                            buffer,
                            0,
                            read);
                }
            }

            return bytesToHex(
                    digest.digest());

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String bytesToHex(byte[] bytes) {

        StringBuilder sb = new StringBuilder();

        for (byte b : bytes) {
            sb.append(
                    String.format("%02x", b));
        }

        return sb.toString();
    }
}
