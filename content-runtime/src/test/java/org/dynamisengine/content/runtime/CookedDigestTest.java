package org.dynamisengine.content.runtime;

import org.dynamisengine.content.api.id.AssetId;
import org.dynamisengine.content.api.id.AssetType;
import org.dynamisengine.content.api.loader.AssetLoader;
import org.dynamisengine.content.api.loader.AssetResolver;
import org.dynamisengine.content.api.manifest.ManifestEntry;
import org.dynamisengine.core.exception.DynamisException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class CookedDigestTest {
    private static final AssetId ID = AssetId.of("material/test");
    private static final AssetType<String> TYPE = AssetType.of("material.test", String.class);

    @Test
    void checksCompleteFileEvenOnCacheHits(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("material.bin");
        byte[] original = {1, 2, 3};
        byte[] changed = {1, 2, 4};
        String expected = sha(original);
        Path manifest = dir.resolve("manifest.json");
        Files.writeString(manifest, """
                {"version":1,"entries":[{"id":"material/test","typeId":"material.test",
                 "uri":"material.bin","digest":"%s"}]}
                """.formatted(expected));
        Files.write(file, original);
        var runtime = ContentRuntime.builder().baseDir(dir).manifest(manifest).loader(new AssetLoader<String>() {
            public AssetType<String> type() { return TYPE; }
            public String load(AssetId id, ManifestEntry entry, AssetResolver resolver, byte[] cookedBytes) {
                assertArrayEquals(original, cookedBytes);
                return "loaded";
            }
        }).build();
        assertEquals("loaded", runtime.assets().get(ID, TYPE));
        Files.write(file, changed);
        for (boolean cached : new boolean[] {true, false}) {
            if (!cached) runtime.assets().invalidate(ID);
            var error = assertThrows(DynamisException.class, () -> runtime.assets().get(ID, TYPE));
            for (String detail : new String[] {ID.value(), expected, sha(changed)}) {
                assertTrue(error.getMessage().contains(detail), error::getMessage);
            }
        }
    }

    private static String sha(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
}
