package com.vatan.ui.model;

public class TerrainGrid {
    private final WarMapLayout.MapProfile profile;
    private final int cols;
    private final int rows;
    private final double[][] heights;
    private final boolean[][] land;
    private final double[][] elevationMeters;
    private final double minLon;
    private final double maxLon;
    private final double minLat;
    private final double maxLat;

    public TerrainGrid(WarMapLayout.MapProfile profile, int cols, int rows, double[][] heights, boolean[][] land) {
        this(profile, cols, rows, heights, land, heights, -1.0, 1.0, -1.0, 1.0);
    }

    public TerrainGrid(
            WarMapLayout.MapProfile profile,
            int cols,
            int rows,
            double[][] heights,
            boolean[][] land,
            double[][] elevationMeters,
            double minLon,
            double maxLon,
            double minLat,
            double maxLat
    ) {
        this.profile = profile;
        this.cols = cols;
        this.rows = rows;
        this.heights = heights;
        this.land = land;
        this.elevationMeters = elevationMeters;
        this.minLon = minLon;
        this.maxLon = maxLon;
        this.minLat = minLat;
        this.maxLat = maxLat;
    }

    public WarMapLayout.MapProfile getProfile() { return profile; }
    public int getCols() { return cols; }
    public int getRows() { return rows; }
    public double getHeight(int r, int c) { return heights[r][c]; }
    public double getElevationMeters(int r, int c) { return elevationMeters[r][c]; }
    public boolean isLand(int r, int c) { return land[r][c]; }
    public double getMinLon() { return minLon; }
    public double getMaxLon() { return maxLon; }
    public double getMinLat() { return minLat; }
    public double getMaxLat() { return maxLat; }
    public boolean isRealDem() { return elevationMeters != heights; }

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
        return sampleBilinear(heights, nx, nz);
    }

    public double sampleElevationMeters(double lon, double lat) {
        double nx = ((lon - minLon) / (maxLon - minLon)) * 2.0 - 1.0;
        double nz = ((maxLat - lat) / (maxLat - minLat)) * 2.0 - 1.0;
        return sampleBilinear(elevationMeters, nx, nz);
    }

    private double sampleBilinear(double[][] grid, double nx, double nz) {
        double u = (nx + 1.0) * 0.5 * (cols - 1);
        double v = (nz + 1.0) * 0.5 * (rows - 1);
        int c0 = Math.max(0, Math.min(cols - 1, (int) Math.floor(u)));
        int r0 = Math.max(0, Math.min(rows - 1, (int) Math.floor(v)));
        int c1 = Math.min(cols - 1, c0 + 1);
        int r1 = Math.min(rows - 1, r0 + 1);
        double fc = u - c0;
        double fr = v - r0;
        double h00 = grid[r0][c0];
        double h01 = grid[r0][c1];
        double h10 = grid[r1][c0];
        double h11 = grid[r1][c1];
        double h0 = h00 + (h01 - h00) * fc;
        double h1 = h10 + (h11 - h10) * fc;
        return h0 + (h1 - h0) * fr;
    }
}
