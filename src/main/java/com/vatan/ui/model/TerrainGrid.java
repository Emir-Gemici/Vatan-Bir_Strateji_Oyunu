package com.vatan.ui.model;

public class TerrainGrid {
    private final WarMapLayout.MapProfile profile;
    private final int cols;
    private final int rows;
    private final double[][] heights;
    private final boolean[][] land;

    public TerrainGrid(WarMapLayout.MapProfile profile, int cols, int rows, double[][] heights, boolean[][] land) {
        this.profile = profile;
        this.cols = cols;
        this.rows = rows;
        this.heights = heights;
        this.land = land;
    }

    public WarMapLayout.MapProfile getProfile() { return profile; }
    public int getCols() { return cols; }
    public int getRows() { return rows; }
    public double getHeight(int r, int c) { return heights[r][c]; }
    public boolean isLand(int r, int c) { return land[r][c]; }

    public int landCount() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (land[r][c]) count++;
            }
        }
        return count;
    }

    public int waterCount() {
        return cols * rows - landCount();
    }

    public double sampleHeightNormalized(double nx, double nz) {
        double u = (nx + 1.0) * 0.5 * (cols - 1);
        double v = (nz + 1.0) * 0.5 * (rows - 1);
        int c0 = Math.max(0, Math.min(cols - 1, (int) Math.floor(u)));
        int r0 = Math.max(0, Math.min(rows - 1, (int) Math.floor(v)));
        int c1 = Math.min(cols - 1, c0 + 1);
        int r1 = Math.min(rows - 1, r0 + 1);
        double fc = u - c0;
        double fr = v - r0;
        double h00 = heights[r0][c0];
        double h01 = heights[r0][c1];
        double h10 = heights[r1][c0];
        double h11 = heights[r1][c1];
        double h0 = h00 + (h01 - h00) * fc;
        double h1 = h10 + (h11 - h10) * fc;
        return h0 + (h1 - h0) * fr;
    }
}
