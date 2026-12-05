package org.dynamisengine.content.core.manifest;

import org.dynamisengine.core.exception.DynamisException;
import org.dynamisengine.content.api.id.AssetId;
import org.dynamisengine.content.api.manifest.AssetManifest;
import org.dynamisengine.content.api.manifest.ManifestEntry;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonAssetManifestReaderTest {

    @Test
    void readsValidManifest() throws Exception {
        Path file = Files.createTempFile("manifest", ".json");
        Files.writeString(file, """
                {
                  "version": 1,
                  "entries": [
                    {
                      "id": "mesh/props/crate",
                      "typeId": "mesh.mgi.v2",
                      "digest": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                      "uri": "cooked/mesh/props/crate.mgi",
                      "dependencies": ["material/props/crate"]
                    },
                    {
                      "id": "material/props/crate",
                      "typeId": "material.pbr.v0",
                      "digest": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                      "uri": "cooked/material/props/crate.mat",
                      "dependencies": []
                    }
                  ]
                }
                """);

        AssetManifest manifest = new JsonAssetManifestReader().read(file);

        ManifestEntry meshEntry = manifest.find(AssetId.of("mesh/props/crate")).orElseThrow();
        assertEquals("mesh.mgi.v2", meshEntry.typeId());
        assertEquals("cooked/mesh/props/crate.mgi", meshEntry.uri());
        assertEquals(List.of(AssetId.of("material/props/crate")), meshEntry.dependencies());

        assertTrue(manifest.find(AssetId.of("material/props/crate")).isPresent());
    }

    @Test
    void everyCookedTypeRequiresAFullDigest(@org.junit.jupiter.api.io.TempDir Path dir) throws Exception {
        Path file = dir.resolve("manifest.json");
        Files.writeString(file, """
                {"version":1,"entries":[{"id":"material/oak","typeId":"material.pbr","uri":"oak.mat"}]}
                """);
        var error = assertThrows(DynamisException.class, () -> new JsonAssetManifestReader().read(file));
        assertTrue(error.getMessage().contains("material/oak"));
    }

    @Test
    void rejectsInvalidVersion() throws Exception {
        Path file = Files.createTempFile("manifest", ".json");
        Files.writeString(file, """
                { "version": 0, "entries": [] }
                """);

        assertThrows(DynamisException.class, () -> new JsonAssetManifestReader().read(file));
    }

    @Test
    void rejectsMissingRequiredFields() throws Exception {
        Path file = Files.createTempFile("manifest", ".json");
        Files.writeString(file, """
                {
                  "version": 1,
                  "entries": [
                    {
                      "id": "mesh/props/crate",
                      "typeId": "mesh.mgi.v2",
                      "dependencies": []
                    }
                  ]
                }
                """);

        assertThrows(DynamisException.class, () -> new JsonAssetManifestReader().read(file));
    }
}
