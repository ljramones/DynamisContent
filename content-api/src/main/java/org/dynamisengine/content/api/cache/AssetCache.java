package org.dynamisengine.content.api.cache;

import org.dynamisengine.content.api.id.AssetId;
import org.dynamisengine.content.api.id.AssetType;
import org.dynamisengine.content.api.manifest.ContentDigest;

import java.util.Optional;

public interface AssetCache {

    <T> Optional<T> get(AssetId id, AssetType<T> type, ContentDigest digest);

    <T> void put(AssetId id, AssetType<T> type, ContentDigest digest, T asset);

    void invalidate(AssetId id);

    void clear();
}
