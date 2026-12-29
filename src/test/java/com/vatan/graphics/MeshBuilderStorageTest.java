package com.vatan.graphics;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MeshBuilderStorageTest {
    @Test
    void listBasedPrimitivesAndDirectVerticesShareStorageAndBuildIndependentSnapshots() {
        var mesh = new Historical3DAssetBuilder.MeshBuilder();
        List<Float> pos = new ArrayList<>(), normals = new ArrayList<>();
        List<Float> uv = new ArrayList<>(), colors = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();
        EraWorldBuilder.addBox(pos, normals, uv, colors, indices, 1, 2, 3, 4, 5, 6, .7f, .8f, .9f);
        mesh.box(1, 2, 3, 4, 5, 6, .7f, .8f, .9f);
        EraWorldBuilder.addCone(pos, normals, uv, colors, indices, 3, 4, 5, 6, 7, 64, .4f, .5f, .6f);
        mesh.cone(3, 4, 5, 6, 7, 64, .4f, .5f, .6f);
        assertEquals(pos, mesh.p);
        assertEquals(normals, mesh.n);
        assertEquals(uv, mesh.u);
        assertEquals(colors, mesh.c);
        assertEquals(indices, mesh.idx);

        var first = mesh.build();
        mesh.addV(9, 8, 7, 0, 1, 0, .5f, .5f, -1, .5f, 2);
        var next = mesh.build();
        assertEquals(first.vertexCount() + 1, next.vertexCount());
        assertArrayEquals(new float[]{0, .5f, 1},
                java.util.Arrays.copyOfRange(next.col(), first.col().length, next.col().length));
        mesh.p.set(0, 123f);
        mesh.p.add(0, 456f);
        assertEquals(456f, mesh.p.remove(0));
        assertEquals(123f, mesh.build().pos()[0]);
        mesh.p.clear();
        assertEquals(0, mesh.vertexCount());
        assertEquals(pos.getFirst(), first.pos()[0]);
        assertArrayEquals(first.idx(), next.idx());
    }
}
