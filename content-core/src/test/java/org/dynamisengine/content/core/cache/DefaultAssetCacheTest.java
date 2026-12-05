package org.dynamisengine.content.core.cache;

import org.dynamisengine.content.api.id.AssetId;
import org.dynamisengine.content.api.id.AssetType;
import org.junit.jupiter.api.Test;
import org.dynamisengine.content.api.manifest.ContentDigest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultAssetCacheTest {

    private static final AssetType<String> TEXT = AssetType.of("demo.text", String.class);

    @Test
    void putAndGetWork() {
        DefaultAssetCache cache = new DefaultAssetCache();
        AssetId id = AssetId.of("alpha");

        cache.put(id, TEXT, null, "value");

        assertTrue(cache.get(id, TEXT, null).isPresent());
        assertEquals("value", cache.get(id, TEXT, null).orElseThrow());
    }

    @Test
    void invalidateRemovesAssetAcrossTypes() {
        DefaultAssetCache cache = new DefaultAssetCache();
        AssetId id = AssetId.of("alpha");

        cache.put(id, AssetType.of("demo.text", String.class), null, "value");
        cache.put(id, AssetType.of("demo.other", String.class), null, "other");

        cache.invalidate(id);

        assertTrue(cache.get(id, AssetType.of("demo.text", String.class), null).isEmpty());
        assertTrue(cache.get(id, AssetType.of("demo.other", String.class), null).isEmpty());
    }

    @Test
    void getWithWrongClassThrowsClassCastException() {
        DefaultAssetCache cache = new DefaultAssetCache();
        AssetId id = AssetId.of("alpha");

        cache.put(id, AssetType.of("demo.text", String.class), null, "value");

        assertThrows(ClassCastException.class, () -> cache.get(id, AssetType.of("demo.text", Integer.class), null));
    }
    @Test
    void sharedCacheDistinguishesManifestRevisionsOfOneId() {
        var cache = new DefaultAssetCache();
        var id = AssetId.of("text/revision");
        var oldDigest = ContentDigest.sha256(new byte[]{1});
        var newDigest = ContentDigest.sha256(new byte[]{2});
        cache.put(id, TEXT, oldDigest, "old");
        assertTrue(cache.get(id, TEXT, newDigest).isEmpty());
        cache.put(id, TEXT, newDigest, "new");
        assertEquals("new", cache.get(id, TEXT, newDigest).orElseThrow());
        cache.invalidate(id);
        assertTrue(cache.get(id, TEXT, oldDigest).isEmpty());
        assertTrue(cache.get(id, TEXT, newDigest).isEmpty());
    }
}
