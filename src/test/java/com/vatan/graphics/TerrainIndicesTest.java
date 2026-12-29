package com.vatan.graphics;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TerrainIndicesTest {
    @Test
    void preservesFullDetailAndClosesBoundariesAtEveryLevel() {
        // All chunk shapes in the two shipped DEMs, plus tiny and non-square grids.
        for (int columns : new int[]{1, 2, 4, 5, 40, 41, 45, 46}) {
            for (int rows : new int[]{1, 2, 5, 8, 28, 29, 35, 36}) {
                TerrainIndices mesh = TerrainIndices.build(columns, rows);
                int offset = 0;
                for (int lod = 0; lod < 3; lod++) {
                    assertEquals(offset, mesh.offsets()[lod]);
                    int end = offset + mesh.counts()[lod];
                    int[] actual = Arrays.copyOfRange(mesh.indices(), offset, end);
                    if (lod == 0) assertArrayEquals(reference(columns, rows, 1), actual);
                    verifySurface(actual, columns, rows);
                    offset = end;
                }
                assertEquals(offset, mesh.indices().length);
            }
        }
    }

    private static void verifySurface(int[] indices, int columns, int rows) {
        if (columns == 1 || rows == 1) {
            assertEquals(0, indices.length);
            return;
        }
        record Edge(int low, int high) {}
        Map<Edge, Integer> edges = new HashMap<>();
        int twiceArea = 0;
        for (int i = 0; i < indices.length; i += 3) {
            int a = indices[i], b = indices[i + 1], c = indices[i + 2];
            int area = (b / columns - a / columns) * (c % columns - a % columns)
                    - (c / columns - a / columns) * (b % columns - a % columns);
            assertTrue(area > 0, "inverted or empty triangle");
            twiceArea += area;
            for (int j = 0; j < 3; j++) {
                int from = indices[i + j], to = indices[i + (j + 1) % 3];
                assertTrue(from >= 0 && from < columns * rows);
                edges.merge(new Edge(Math.min(from, to), Math.max(from, to)), 1, Integer::sum);
            }
        }
        assertEquals(2 * (columns - 1) * (rows - 1), twiceArea);
        // A coarse neighbour must use every one of the fine neighbour's border segments.
        int bottom = (rows - 1) * columns;
        for (int x = 0; x < columns - 1; x++) {
            assertEquals(1, edges.remove(new Edge(x, x + 1)));
            assertEquals(1, edges.remove(new Edge(bottom + x, bottom + x + 1)));
        }
        for (int y = 0; y < rows - 1; y++) {
            int left = y * columns, right = left + columns - 1;
            assertEquals(1, edges.remove(new Edge(left, left + columns)));
            assertEquals(1, edges.remove(new Edge(right, right + columns)));
        }
        edges.values().forEach(count -> assertEquals(2, count));
    }

    private static int[] reference(int columns, int rows, int stride) {
        IntStream.Builder vertices = IntStream.builder();
        for (int y = 0; y < rows - 1; y += stride) {
            for (int x = 0; x < columns - 1; x += stride) {
                int x2 = Math.min(columns - 1, x + stride);
                int y2 = Math.min(rows - 1, y + stride);
                int a = y * columns + x, b = y * columns + x2;
                int d = y2 * columns + x, e = y2 * columns + x2;
                vertices.add(a).add(d).add(b).add(b).add(d).add(e);
            }
        }
        return vertices.build().toArray();
    }
}
