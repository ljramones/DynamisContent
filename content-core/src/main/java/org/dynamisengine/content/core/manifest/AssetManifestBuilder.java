package org.dynamisengine.content.core.manifest;

import org.dynamisengine.content.api.id.AssetId;
import org.dynamisengine.content.api.manifest.AssetManifest;
import org.dynamisengine.content.api.manifest.ManifestEntry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class AssetManifestBuilder {

    private final Map<AssetId, ManifestEntry> entries = new HashMap<>();

    public AssetManifestBuilder add(ManifestEntry entry) {
        Objects.requireNonNull(entry, "entry");
        entries.put(entry.id(), entry);
        return this;
    }

    public AssetManifestBuilder addVirtual(AssetId id, String typeId, String name) {
        return addVirtual(id, typeId, name, List.of());
    }

    public AssetManifestBuilder addVirtual(AssetId id, String typeId, String name, List<AssetId> deps) {
        return add(new ManifestEntry(id, typeId, "virtual:" + name, deps, null));
    }

    public AssetManifest build() {
        return new AssetManifest(entries);
    }
}
