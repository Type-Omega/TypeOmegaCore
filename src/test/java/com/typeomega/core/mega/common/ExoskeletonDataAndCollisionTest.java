package com.typeomega.core.mega.common;

import com.typeomega.core.mega.common.collision.ExoskeletonCollisionGrid;
import com.typeomega.core.mega.common.model.MegaExoskeletonData;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class ExoskeletonDataAndCollisionTest {

    @Test
    void readsTom2ExoskeletonPayload() throws IOException {
        var baos = new ByteArrayOutputStream();
        try (var gz = new GZIPOutputStream(baos); var out = new DataOutputStream(gz)) {
            out.writeInt(MegaExoskeletonData.MAGIC);
            out.writeShort(MegaExoskeletonData.VERSION);
            out.writeShort(1); // meshCount
            out.writeShort(1); // nodeCount
            for (int i = 0; i < 3; i++) out.writeFloat(-1.0f);
            for (int i = 0; i < 3; i++) out.writeFloat(1.0f);
            out.writeInt(3); // vertexCount
            out.writeInt(3); // lod0Count
            out.writeInt(3); // lod1Count
            out.write(new byte[3 * MegaExoskeletonData.VERTEX_STRIDE]);
            for (int i = 0; i < 3; i++) out.writeInt(i);
            for (int i = 0; i < 3; i++) out.writeInt(i);
            out.writeShort(-1); // parent
            out.writeShort(0); // mesh
            out.writeByte(1); // phase
            out.writeByte(0); // flags
            out.writeUTF("");
            for (int i = 0; i < 3; i++) out.writeFloat(0.0f);
            out.writeFloat(0.0f);
            out.writeFloat(0.0f);
            out.writeFloat(0.0f);
            out.writeFloat(1.0f);
            for (int i = 0; i < 3; i++) out.writeFloat(1.0f);
        }

        var model = MegaExoskeletonData.read("synthetic", new ByteArrayInputStream(baos.toByteArray()));
        assertNotNull(model);
        assertEquals(1, model.meshes.size());
        assertEquals(1, model.nodes.size());
        var mesh = model.meshes.get(0);
        assertEquals(3, mesh.vertexCount());
        assertEquals(3 * MegaExoskeletonData.VERTEX_STRIDE, mesh.vertexBytes().length);
        assertEquals(3, mesh.lod0Indices().length);
        assertEquals(3, mesh.lod1Indices().length);
    }

    @Test
    void rejectsInvalidTom2Magic() throws IOException {
        var baos = new ByteArrayOutputStream();
        try (var gz = new GZIPOutputStream(baos); var out = new DataOutputStream(gz)) {
            out.writeInt(0x12345678);
        }
        assertThrows(IOException.class, () -> MegaExoskeletonData.read("bad",
                new ByteArrayInputStream(baos.toByteArray())));
    }

    @Test
    void readsToc1CollisionAndRotatesBijectively() throws IOException {
        var baos = new ByteArrayOutputStream();
        try (var gz = new GZIPOutputStream(baos); var out = new DataOutputStream(gz)) {
            out.writeInt(ExoskeletonCollisionGrid.MAGIC);
            out.writeShort(ExoskeletonCollisionGrid.VERSION);
            for (int i = 0; i < 3; i++) out.writeShort(-4);
            for (int i = 0; i < 3; i++) out.writeShort(4);
            out.writeShort(1); // pageCount
            out.writeByte(0);
            out.writeByte(0);
            out.writeByte(0);
            byte[] page = new byte[512];
            page[0] = (byte) 0xFF;
            out.write(page);
        }
        var grid = ExoskeletonCollisionGrid.read(new ByteArrayInputStream(baos.toByteArray()));
        assertNotNull(grid);
        assertEquals(1, grid.pageCount());
        assertEquals(0xFF, grid.mask(0, 0, 0));

        int[][] cardinals = { { 0, -1 }, { 0, 1 }, { 1, 0 }, { -1, 0 } };
        for (int[] dir : cardinals) {
            int[] table = ExoskeletonCollisionGrid.rotateMasks(dir[0], dir[1]);
            assertEquals(256, table.length);
            var seen = new HashSet<Integer>();
            for (int m = 0; m < 256; m++) {
                assertTrue(seen.add(table[m]), "rotateMasks must be bijective");
            }
        }
    }
}
