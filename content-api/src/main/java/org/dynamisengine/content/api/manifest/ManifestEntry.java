package org.dynamisengine.content.api.manifest;

import org.dynamisengine.content.api.id.AssetId;

import java.util.List;
import java.util.Objects;

public record ManifestEntry(
        AssetId id,
        String typeId,
        String uri,
        List<AssetId> dependencies,
        ContentDigest digest
) {
    public ManifestEntry {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(typeId, "typeId");
        if (typeId.isBlank()) {
            throw new IllegalArgumentException("typeId must not be blank");
        }
        Objects.requireNonNull(uri, "uri");
        if (uri.isBlank()) {
            throw new IllegalArgumentException("uri must not be blank");
        }
        // A virtual URI identifies loader-generated content with no cooked file.
        if (uri.startsWith("virtual:") != (digest == null)) {
            throw new IllegalArgumentException("Cooked assets require a digest and virtual assets omit it: " + id);
        }
        dependencies = dependencies == null ? List.of() : List.copyOf(dependencies);
    }
}
