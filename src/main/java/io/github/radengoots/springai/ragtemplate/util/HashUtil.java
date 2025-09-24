package io.github.radengoots.springai.ragtemplate.util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.core.io.Resource;

public class HashUtil {
 
	private static final int BUFFER_SIZE = 8192;

    // Hash a Path
    public static String sha256(Path path) throws IOException {
        try (InputStream is = Files.newInputStream(path)) {
            return digest(is, "SHA-256");
        }
    }

    // Hash a Spring Resource
    public static String sha256(Resource resource) throws IOException {
        try (InputStream is = resource.getInputStream()) {
            return digest(is, "SHA-256");
        }
    }
    
    public static String sha256(String text) throws IOException {
        try (InputStream is = new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8))) {
            return digest(is, "SHA-256");
        }
    }

    // Common hashing logic
    private static String digest(InputStream is, String algo) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance(algo);
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = is.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            byte[] hashBytes = digest.digest();
            return toHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hash algorithm not available: " + algo, e);
        }
    }

    // Convert bytes to hex
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}