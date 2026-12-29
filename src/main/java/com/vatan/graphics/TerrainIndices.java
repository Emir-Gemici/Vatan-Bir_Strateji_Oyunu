package com.vatan.graphics;

/** Packed triangle indices for one chunk shape. Offsets are in indices, not bytes. */
record TerrainIndices(int[] indices, int[] counts, int[] offsets) {
    static TerrainIndices build(int columns, int rows) {
        int[] counts = new int[3];
        int[] offsets = new int[3];
        int size = 0;
        for (int lod = 0; lod < counts.length; lod++) {
            int stride = 1 << lod;
            offsets[lod] = size;
            int across = Math.ceilDiv(columns - 1, stride);
            int down = Math.ceilDiv(rows - 1, stride);
            // Every outer edge uses the original DEM samples, even next to a finer chunk.
            int edgeSplits = (columns - 1 - across) + (rows - 1 - down);
            counts[lod] = across == 0 || down == 0 ? 0 : 6 * (across * down + edgeSplits);
            size += counts[lod];
        }

        int[] indices = new int[size];
        int next = 0;
        for (int lod = 0; lod < counts.length; lod++) {
            int stride = 1 << lod;
            for (int r = 0; r < rows - 1; r += stride) {
                int top = r * columns;
                int lowerRow = Math.min(r + stride, rows - 1);
                int bottom = lowerRow * columns;
                int height = lowerRow - r;
                for (int c = 0; c < columns - 1; c += stride) {
                    int right = Math.min(c + stride, columns - 1);
                    int width = right - c;
                    next = triangle(indices, next, top + c, 1, columns, width, height,
                            top == 0, c == 0);
                    boolean splitRight = right == columns - 1 && height > 1;
                    boolean splitBottom = lowerRow == rows - 1 && width > 1;
                    if (splitRight || splitBottom) {
                        next = triangle(indices, next, bottom + right, -1, -columns, width, height,
                                splitBottom, splitRight);
                    } else {
                        indices[next++] = top + right;
                        indices[next++] = bottom + c;
                        indices[next++] = bottom + right;
                    }
                }
            }
        }
        return new TerrainIndices(indices, counts, offsets);
    }

    // Fan the two outer legs independently. The cell diagonal stays intact.
    private static int triangle(int[] out, int at, int corner, int dx, int dy, int width, int height,
                                boolean splitX, boolean splitY) {
        int side = corner + (splitY ? 1 : height) * dy;
        int step = splitX ? 1 : width;
        for (int x = 0; x < width; x += step) {
            out[at++] = corner + x * dx;
            out[at++] = side;
            out[at++] = corner + (x + step) * dx;
        }
        if (splitY) {
            for (int y = 1; y < height; y++) {
                out[at++] = corner + y * dy;
                out[at++] = corner + (y + 1) * dy;
                out[at++] = corner + width * dx;
            }
        }
        return at;
    }
}
