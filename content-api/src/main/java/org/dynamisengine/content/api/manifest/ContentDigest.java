package org.dynamisengine.content.api.manifest;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;

/** SHA-256 of the entire cooked file, including its container header. */
public record ContentDigest(String hex) {
    public ContentDigest {
        Objects.requireNonNull(hex, "hex");
        if (hex.length() != 64 || !hex.chars().allMatch(HexFormat::isHexDigit)) {
            throw new IllegalArgumentException("Expected a 64-digit hexadecimal SHA-256");
        }
        hex = hex.toLowerCase(Locale.ROOT);
    }

    public static ContentDigest sha256(byte[] bytes) {
        return fromHash(sha().digest(bytes));
    }

    /** Hashes a file without buffering its contents. */
    public static ContentDigest sha256(Path file) throws IOException {
        MessageDigest sha = sha();
        try (var input = new DigestInputStream(Files.newInputStream(file), sha)) {
            input.transferTo(OutputStream.nullOutputStream());
        }
        return fromHash(sha.digest());
    }

    private static ContentDigest fromHash(byte[] hash) {
        return new ContentDigest(HexFormat.of().formatHex(hash));
    }

    private static MessageDigest sha() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        }
    }
}
