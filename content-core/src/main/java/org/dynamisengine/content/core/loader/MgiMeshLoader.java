package org.dynamisengine.content.core.loader;

import org.dynamisengine.content.api.id.AssetId;
import org.dynamisengine.content.api.id.AssetType;
import org.dynamisengine.content.api.loader.AssetLoader;
import org.dynamisengine.content.api.loader.AssetResolver;
import org.dynamisengine.content.api.manifest.ManifestEntry;
import org.dynamisengine.core.exception.DynamisException;
import org.dynamisengine.meshforge.mgi.MgiPackedMeshCodec;
import org.dynamisengine.meshforge.mgi.MgiValidationException;
import org.dynamisengine.meshforge.pack.buffer.PackedMesh;

import java.io.IOException;

public final class MgiMeshLoader implements AssetLoader<PackedMesh> {
    public static final AssetType<PackedMesh> TYPE = AssetType.of(MgiPackedMeshCodec.TYPE_ID, PackedMesh.class);

    @Override
    public AssetType<PackedMesh> type() {
        return TYPE;
    }

    @Override
    public PackedMesh load(AssetId id, ManifestEntry entry, AssetResolver resolver, byte[] cookedBytes) {
        if (cookedBytes == null) {
            throw new DynamisException("Missing cooked MGI for " + id);
        }
        try {
            return MgiPackedMeshCodec.read(cookedBytes).mesh();
        } catch (IOException | MgiValidationException e) {
            throw new DynamisException("Invalid MGI for " + id + " at " + entry.uri(), e);
        }
    }
}
