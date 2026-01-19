package vn.edu.doanhnguyen.securedocs.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class Sha256Util {
    private Sha256Util() {}

    public static String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : out) sb.append(String.format("%02x", b));
            return sb.toString(); // 64 hex chars
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 error", e);
        }
    }
}
