package com.typeomega.core.client.render.conduit;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class StructureConduitDataTest {

    @Test
    void loadsCryoFissileConduits() {
        var cryo = StructureConduitData.get("assets/typeomega/render/cryo_fissile_reactor/conduits.json");
        assertNotNull(cryo, "Cryo-Fissile conduits.json should load");
        assertEquals(4, cryo.feeds.size());
        assertEquals(3, cryo.channels.size());
        assertEquals(4, cryo.waves.size());
    }

    @Test
    void rejectsInvalidWidthOrSinglePoint() {
        String badPoints = "{\"arcs\":[{\"points\":[[0,0,0]],\"width\":0.2}]}";
        assertThrows(IOException.class, () -> StructureConduitData.read(
                new ByteArrayInputStream(badPoints.getBytes(StandardCharsets.UTF_8))));

        String badWidth = "{\"arcs\":[{\"points\":[[0,0,0],[1,0,0]],\"width\":0.0}]}";
        assertThrows(IOException.class, () -> StructureConduitData.read(
                new ByteArrayInputStream(badWidth.getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void strideAndVisibilityFollowDistanceCurve() {
        assertEquals(1, StructureConduitData.stride(50.0));
        assertEquals(2, StructureConduitData.stride(120.0));
        assertEquals(4, StructureConduitData.stride(240.0));

        assertEquals(1.0f, StructureConduitData.visibility(100.0, 320.0), 1e-5f);
        assertEquals(0.0f, StructureConduitData.visibility(320.0, 320.0), 1e-5f);
        float mid = StructureConduitData.visibility(300.0, 320.0);
        assertTrue(mid > 0.0f && mid < 1.0f);
    }
}
