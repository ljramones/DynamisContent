package org.dynamisengine.content.runtime;

import org.dynamisengine.content.api.id.AssetId;
import org.dynamisengine.content.api.manifest.ContentDigest;
import org.dynamisengine.content.core.loader.MgiMeshLoader;
import org.dynamisengine.core.exception.DynamisException;
import org.dynamisengine.meshforge.api.Meshes;
import org.dynamisengine.meshforge.api.Packers;
import org.dynamisengine.meshforge.api.Pipelines;
import org.dynamisengine.meshforge.core.bounds.Aabbf;
import org.dynamisengine.meshforge.mgi.MgiPackedMeshCodec;
import org.dynamisengine.meshforge.pack.packer.MeshPacker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ContentRuntimeMgiTest {
    private static final AssetId ID = AssetId.of("mesh/cube");

    @Test
    void defaultLoaderReturnsOwnedMeshAndReusesItAfterVerification(@TempDir Path root) throws Exception {
        var packed = MeshPacker.pack(Pipelines.realtime(Meshes.cube(1)), Packers.realtimeWithMeshlets());
        byte[] bytes = MgiPackedMeshCodec.write(packed, new Aabbf(-1, -1, -1, 1, 1, 1));
        var runtime = runtime(root, bytes);
        var mesh = runtime.assets().get(ID, MgiMeshLoader.TYPE);
        assertSame(mesh, runtime.assets().get(ID, MgiMeshLoader.TYPE));
        Files.delete(root.resolve("cube.mgi"));
        assertEquals(packed.vertexBuffer(), mesh.vertexBuffer());
        assertEquals(packed.indexBytes(), mesh.indexBytes());
        assertEquals(packed.submeshes(), mesh.submeshes());
        assertNotNull(mesh.meshletsOrNull());
        assertSame(mesh, runtime.assets().get(ID, MgiMeshLoader.TYPE));
        runtime.assets().invalidate(ID);
        assertThrows(DynamisException.class, () -> runtime.assets().get(ID, MgiMeshLoader.TYPE));
    }

    @Test
    void refusesInvalidMgiEvenWithMatchingDigest(@TempDir Path root) throws Exception {
        var runtime = runtime(root, new byte[16]);
        var failure = assertThrows(DynamisException.class, () -> runtime.assets().get(ID, MgiMeshLoader.TYPE));
        assertTrue(failure.getMessage().contains(ID.value()));
    }

    private ContentRuntime runtime(Path root, byte[] bytes) throws Exception {
        Files.write(root.resolve("cube.mgi"), bytes);
        Path json = root.resolve("manifest.json");
        Files.writeString(json, """
                {"version":1,"entries":[{"id":"mesh/cube","typeId":"mesh.mgi.v2","uri":"cube.mgi","digest":"%s"}]}
                """.formatted(ContentDigest.sha256(bytes).hex()));
        return ContentRuntime.builder().manifest(json).registerDefaultLoaders(root).build();
    }
}
