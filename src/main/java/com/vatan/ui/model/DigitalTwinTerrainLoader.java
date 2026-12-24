package com.vatan.ui.model;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;

/**
 * AWS Mapzen / NASA SRTM + GEBCO Terrarium uydu verisinden üretilmiş sıkıştırılmış DEM (*.bin.gz) yükleyici.
 */
public final class DigitalTwinTerrainLoader {
    public static final int MAGIC = 0x5641544E; // "VATN"

    public static final double OTTOMAN_MIN_LON = 11.0;
    public static final double OTTOMAN_MAX_LON = 51.0;
    public static final double OTTOMAN_MIN_LAT = 13.0;
    public static final double OTTOMAN_MAX_LAT = 47.0;

    public static final double HAKKARI_MIN_LON = 42.0;
    public static final double HAKKARI_MAX_LON = 44.9;
    public static final double HAKKARI_MIN_LAT = 36.75;
    public static final double HAKKARI_MAX_LAT = 38.05;

    private static final Map<WarMapLayout.MapProfile, TerrainGrid> CACHE = new ConcurrentHashMap<>();

    private DigitalTwinTerrainLoader() {
    }

    public static void clearCache() {
        CACHE.clear();
    }

    public static String demResourceFor(WarMapLayout.MapProfile profile) {
        return profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS
                ? "/geo/hakkari_dem.bin.gz"
                : "/geo/ottoman_dem.bin.gz";
    }

    public static String textureResourceFor(String chapterId) {
        if (chapterId == null) {
            return "/geo/ottoman_ch1_1553.png";
        }
        return switch (chapterId.toLowerCase(Locale.ROOT)) {
            case "ch1" -> "/geo/ottoman_ch1_1553.png";
            case "ch2" -> "/geo/ottoman_ch2_1878.png";
            case "ch3" -> "/geo/ottoman_ch3_1914.png";
            case "ch4" -> "/geo/ottoman_ch4_1920.png";
            case "ch5" -> "/geo/hakkari_ch5_1993.png";
            default -> "/geo/ottoman_ch1_1553.png";
        };
    }

    public static TerrainGrid load(WarMapLayout.MapProfile profile) {
        TerrainGrid cached = CACHE.get(profile);
        if (cached != null) {
            return cached;
        }
        String resource = demResourceFor(profile);
        try (InputStream raw = DigitalTwinTerrainLoader.class.getResourceAsStream(resource)) {
            if (raw == null) {
                return null;
            }
            try (DataInputStream in = new DataInputStream(new GZIPInputStream(raw))) {
                int magic = in.readInt();
                if (magic != MAGIC) {
                    throw new IOException("Geçersiz DEM magic: " + Integer.toHexString(magic));
                }
                int version = in.readInt();
                if (version != 1) {
                    throw new IOException("Desteklenmeyen DEM sürümü: " + version);
                }
                int cols = in.readInt();
                int rows = in.readInt();
                if (cols < 2 || rows < 2 || cols > 4096 || rows > 4096) {
                    throw new IOException("Geçersiz DEM boyutları: " + cols + "x" + rows);
                }
                double minLon = in.readDouble();
                double maxLon = in.readDouble();
                double minLat = in.readDouble();
                double maxLat = in.readDouble();
                float maxElevM = in.readFloat();
                double normDiv = Math.max(1000.0, maxElevM);

                double[][] heights = new double[rows][cols];
                double[][] elevMeters = new double[rows][cols];
                boolean[][] land = new boolean[rows][cols];

                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        short m = in.readShort();
                        elevMeters[r][c] = m;
                        boolean isLand = profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS || m > 0;
                        land[r][c] = isLand;
                        if (isLand) {
                            if (profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS) {
                                // Hakkari vadi/doruk kabartmasını vurgula (taban ~900m, zirve ~4135m)
                                heights[r][c] = Math.max(0.0, Math.min(1.0, (m - 750.0) / 3450.0));
                            } else {
                                heights[r][c] = Math.max(0.035, Math.min(1.0, Math.pow(Math.max(0.0, m) / normDiv, 0.78)));
                            }
                        } else {
                            heights[r][c] = 0.0;
                        }
                    }
                }
                TerrainGrid grid = new TerrainGrid(profile, cols, rows, heights, land, elevMeters, minLon, maxLon, minLat, maxLat);
                CACHE.put(profile, grid);
                return grid;
            }
        } catch (IOException e) {
            System.err.println("DEM yüklenemedi (" + resource + "): " + e.getMessage());
            return null;
        }
    }
}
