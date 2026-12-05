package org.dynamisengine.content.api.manifest;

import org.junit.jupiter.api.Test;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

class ContentDigestTest {
    @Test
    void hashesEveryByteAndComparesAll256Bits() {
        String empty = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        var digest = ContentDigest.sha256(new byte[0]);
        assertEquals(new ContentDigest(empty.toUpperCase(Locale.ROOT)), digest);
        assertEquals(empty, digest.hex());
        assertNotEquals(new ContentDigest(empty.substring(0, 63) + "6"), digest);
    }

    @Test
    void rejectsTruncationAndNonHexDigits() {
        assertThrows(IllegalArgumentException.class, () -> new ContentDigest("0123456789abcdef"));
        assertThrows(IllegalArgumentException.class, () -> new ContentDigest("z".repeat(64)));
    }
}
