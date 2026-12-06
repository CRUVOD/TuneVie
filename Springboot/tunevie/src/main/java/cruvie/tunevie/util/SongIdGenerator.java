package cruvie.tunevie.util;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class SongIdGenerator {

    public String generate(String relativePath) {
        
        String normalized = relativePath.replace("\\", "/");

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    normalized.getBytes(
                            StandardCharsets.UTF_8));

            return bytesToHex(hash);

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