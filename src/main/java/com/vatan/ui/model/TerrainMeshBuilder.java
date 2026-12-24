package com.vatan.ui.model;

import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.TriangleMesh;

public final class TerrainMeshBuilder {
    private TerrainMeshBuilder() {
    }

    public static TerrainGrid loadDigitalTwinOrFallback(WarMapLayout.MapProfile profile) {
        TerrainGrid real = DigitalTwinTerrainLoader.load(profile);
        if (real != null) {
            return real;
        }
        return buildHeightmap(profile, 72, 48);
    }

    /**
     * Düşük/orta grafik kalitesi için DEM ızgarasını sınır noktalarını koruyarak seyreltir.
     */
    public static TerrainGrid downsample(TerrainGrid grid, int stride) {
        if (grid == null || stride <= 1) {
            return grid;
        }
        int srcRows = grid.getRows();
        int srcCols = grid.getCols();
        int[] rowIdx = buildSampleIndices(srcRows, stride);
        int[] colIdx = buildSampleIndices(srcCols, stride);
        int newRows = rowIdx.length;
        int newCols = colIdx.length;

        double[][] heights = new double[newRows][newCols];
        boolean[][] land = new boolean[newRows][newCols];
        double[][] elev = grid.isRealDem() ? new double[newRows][newCols] : null;
        for (int r = 0; r < newRows; r++) {
            int sr = rowIdx[r];
            for (int c = 0; c < newCols; c++) {
                int sc = colIdx[c];
                heights[r][c] = grid.getHeight(sr, sc);
                land[r][c] = grid.isLand(sr, sc);
                if (elev != null) {
                    elev[r][c] = grid.getElevationMeters(sr, sc);
                }
            }
        }
        if (elev != null) {
            return new TerrainGrid(grid.getProfile(), newCols, newRows, heights, land, elev,
                    grid.getMinLon(), grid.getMaxLon(), grid.getMinLat(), grid.getMaxLat());
        }
        return new TerrainGrid(grid.getProfile(), newCols, newRows, heights, land);
    }

    private static int[] buildSampleIndices(int length, int stride) {
        int count = (length - 1) / stride + 1;
        boolean needLast = ((count - 1) * stride) < (length - 1);
        int[] out = new int[count + (needLast ? 1 : 0)];
        for (int i = 0; i < count; i++) {
            out[i] = i * stride;
        }
        if (needLast) {
            out[out.length - 1] = length - 1;
        }
        return out;
    }

    public static TerrainGrid buildHeightmap(WarMapLayout.MapProfile profile, int cols, int rows) {
        if (cols < 8 || rows < 8) {
            throw new IllegalArgumentException("Terrain ızgara boyutu en az 8x8 olmalıdır.");
        }
        double[][] heights = new double[rows][cols];
        boolean[][] land = new boolean[rows][cols];

        for (int r = 0; r < rows; r++) {
            double nz = (r / (double) (rows - 1)) * 2.0 - 1.0;
            for (int c = 0; c < cols; c++) {
                double nx = (c / (double) (cols - 1)) * 2.0 - 1.0;
                double h = profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS
                        ? hakkariHeight(nx, nz)
                        : ottomanHeight(nx, nz);
                heights[r][c] = h;
                land[r][c] = h > 0.04;
            }
        }
        return new TerrainGrid(profile, cols, rows, heights, land);
    }

    private static double ottomanHeight(double x, double z) {
        // Temel kara kütleleri (Gaussian loblar ile stilize gerçekçi Anadolu / Balkanlar / Kafkasya / Levant / Arabistan / Libya)
        double anatolia = lobe(x, z, 0.02, -0.06, 0.44, 0.19, 0.62);
        double anatoliaEast = lobe(x, z, 0.42, -0.10, 0.24, 0.20, 0.85);
        double balkans = lobe(x, z, -0.58, -0.34, 0.34, 0.24, 0.65);
        double thrace = lobe(x, z, -0.36, -0.26, 0.14, 0.10, 0.42);
        double caucasus = lobe(x, z, 0.62, -0.44, 0.36, 0.20, 0.92);
        double crimea = lobe(x, z, -0.04, -0.68, 0.20, 0.10, 0.34);
        double ukraine = lobe(x, z, 0.02, -0.88, 0.72, 0.18, 0.36);
        double levant = lobe(x, z, 0.28, 0.28, 0.14, 0.24, 0.46);
        double mesopotamia = lobe(x, z, 0.56, 0.28, 0.28, 0.28, 0.44);
        double arabia = lobe(x, z, 0.48, 0.68, 0.34, 0.32, 0.56);
        double cyprus = lobe(x, z, -0.01, 0.27, 0.07, 0.04, 0.36);
        double libya = lobe(x, z, -0.72, 0.62, 0.34, 0.28, 0.48);
        double egypt = lobe(x, z, -0.12, 0.68, 0.30, 0.22, 0.34);

        double base = maxAll(anatolia, anatoliaEast, balkans, thrace, caucasus, crimea, ukraine,
                levant, mesopotamia, arabia, cyprus, libya, egypt);

        // Deniz çukurlarını netleştir (Karadeniz, Akdeniz, Ege, Kızıldeniz)
        double blackSea = lobe(x, z, 0.08, -0.48, 0.34, 0.15, 0.78);
        double aegean = lobe(x, z, -0.42, 0.02, 0.11, 0.19, 0.52);
        double medSea = lobe(x, z, -0.34, 0.34, 0.46, 0.20, 0.72);
        double redSea = lobe(x, z, 0.18, 0.66, 0.09, 0.26, 0.62);
        double seaCarve = maxAll(blackSea, aegean, medSea, redSea);

        // Dağ silsileleri (Toroslar, Kaçkar/Kuzey Anadolu, Balkanlar, Kafkas, Ağrı)
        double taurus = ridge(x, z, -0.22, 0.08, 0.34, 0.06, 0.06, 0.42);
        double pontic = ridge(x, z, -0.12, -0.24, 0.48, -0.28, 0.055, 0.38);
        double ararat = lobe(x, z, 0.55, -0.17, 0.08, 0.07, 0.48);
        double balkanMountains = ridge(x, z, -0.78, -0.28, -0.40, -0.42, 0.07, 0.34);
        double caucasusRidge = ridge(x, z, 0.42, -0.42, 0.85, -0.52, 0.07, 0.56);

        double detail = fbm(x * 6.5, z * 6.5) * 0.14;
        double h = base - seaCarve * 0.72 + (base > 0.28 ? (taurus + pontic + ararat + balkanMountains + caucasusRidge) * 0.65 : 0.0) + detail;

        return Math.max(0.0, Math.min(1.0, h - 0.18));
    }

    private static double hakkariHeight(double x, double z) {
        // Sarp Hakkari Dağları ve vadileri (Cilo, İkiyaka, Balkaya, Kato, Gabar)
        double base = 0.26 + fbm(x * 4.2 + 2.1, z * 4.2 - 1.3) * 0.22;
        double cilo = lobe(x, z, 0.22, -0.14, 0.28, 0.22, 0.78);
        double ikiyaka = lobe(x, z, 0.48, -0.02, 0.24, 0.24, 0.72);
        double balkaya = lobe(x, z, 0.36, 0.34, 0.26, 0.22, 0.64);
        double kato = lobe(x, z, -0.54, -0.08, 0.24, 0.24, 0.68);
        double gabar = lobe(x, z, -0.74, 0.16, 0.24, 0.20, 0.62);
        double northernRange = ridge(x, z, -0.90, -0.42, 0.90, -0.46, 0.14, 0.52);

        // Derin Zap Suyu vadisi (görsel kontrast + doğal rota hissi)
        double zapValley = ridge(x, z, -0.18, -0.75, 0.02, 0.85, 0.09, 0.48);
        double borderValley = ridge(x, z, -0.85, 0.58, 0.85, 0.62, 0.10, 0.34);

        double crag = Math.abs(fbm(x * 9.0, z * 9.0)) * 0.20;
        double h = base + maxAll(cilo, ikiyaka, balkaya, kato, gabar, northernRange) * 0.72 + crag - zapValley * 0.46 - borderValley * 0.30;
        return Math.max(0.0, Math.min(1.0, h));
    }

    public static TriangleMesh toTriangleMesh(TerrainGrid grid, double width, double depth, double maxHeight) {
        int cols = grid.getCols();
        int rows = grid.getRows();
        TriangleMesh mesh = new TriangleMesh();

        float[] points = new float[cols * rows * 3];
        float[] texCoords = new float[cols * rows * 2];
        int pIdx = 0;
        int tIdx = 0;

        for (int r = 0; r < rows; r++) {
            float tz = r / (float) (rows - 1);
            float wz = (float) ((0.5 - tz) * depth); // Kuzey (+Z = üstte), Güney (-Z = altta)
            int edgeR = Math.min(r, rows - 1 - r);
            double fadeR = edgeR < 3 ? (0.18 + 0.82 * (edgeR / 3.0)) : 1.0;
            for (int c = 0; c < cols; c++) {
                float tx = c / (float) (cols - 1);
                float wx = (float) ((tx - 0.5) * width);
                int edgeC = Math.min(c, cols - 1 - c);
                double fadeC = edgeC < 3 ? (0.18 + 0.82 * (edgeC / 3.0)) : 1.0;
                double edgeFade = Math.min(fadeR, fadeC);
                double hNorm = grid.getHeight(r, c);
                // Yumuşak eğim dengelemesi: vadileri korur, aşırı sivri zirve iğnelerini yumuşatır
                double balancedH = Math.pow(Math.max(0.0, hNorm), 0.90) * edgeFade;
                float wy = (float) (-balancedH * maxHeight);

                points[pIdx++] = wx;
                points[pIdx++] = wy;
                points[pIdx++] = wz;

                texCoords[tIdx++] = tx;
                texCoords[tIdx++] = tz;
            }
        }

        int quadCount = (cols - 1) * (rows - 1);
        int[] faces = new int[quadCount * 2 * 6];
        int fIdx = 0;
        for (int r = 0; r < rows - 1; r++) {
            for (int c = 0; c < cols - 1; c++) {
                int p00 = r * cols + c;
                int p10 = p00 + 1;
                int p01 = p00 + cols;
                int p11 = p01 + 1;

                // Yukarı bakan (-Y) ön yüz üçgenleri
                faces[fIdx++] = p00; faces[fIdx++] = p00;
                faces[fIdx++] = p10; faces[fIdx++] = p10;
                faces[fIdx++] = p01; faces[fIdx++] = p01;

                faces[fIdx++] = p10; faces[fIdx++] = p10;
                faces[fIdx++] = p11; faces[fIdx++] = p11;
                faces[fIdx++] = p01; faces[fIdx++] = p01;
            }
        }

        mesh.getPoints().addAll(points);
        mesh.getTexCoords().addAll(texCoords);
        mesh.getFaces().addAll(faces);
        return mesh;
    }

    /**
     * Gerçek DEM yükseklik gradyanından donanım dostu teğet uzay normal / kabartma haritası (bumpMap) üretir.
     * Sıfır ek üçgen maliyetiyle dağ sırtlarında keskin ışık-gölge derinliği sağlar.
     */
    public static WritableImage buildBumpMap(TerrainGrid grid, int texW, int texH, double strength) {
        int w = Math.max(64, texW);
        int h = Math.max(64, texH);
        WritableImage image = new WritableImage(w, h);
        PixelWriter pw = image.getPixelWriter();
        double invX = 2.0 / Math.max(1, w - 1);
        double invZ = 2.0 / Math.max(1, h - 1);
        double step = 0.012;
        for (int y = 0; y < h; y++) {
            double nz = y * invZ - 1.0;
            for (int x = 0; x < w; x++) {
                double nx = x * invX - 1.0;
                double hL = grid.sampleHeightNormalized(nx - step, nz);
                double hR = grid.sampleHeightNormalized(nx + step, nz);
                double hU = grid.sampleHeightNormalized(nx, nz - step);
                double hD = grid.sampleHeightNormalized(nx, nz + step);
                double dx = (hL - hR) * strength;
                double dy = (hU - hD) * strength;
                double dz = 1.0;
                double invLen = 1.0 / Math.sqrt(dx * dx + dy * dy + dz * dz);
                int ri = Math.max(0, Math.min(255, (int) Math.round((dx * invLen * 0.5 + 0.5) * 255.0)));
                int gi = Math.max(0, Math.min(255, (int) Math.round((dy * invLen * 0.5 + 0.5) * 255.0)));
                int bi = Math.max(0, Math.min(255, (int) Math.round((dz * invLen * 0.5 + 0.5) * 255.0)));
                pw.setArgb(x, y, 0xFF000000 | (ri << 16) | (gi << 8) | bi);
            }
        }
        return image;
    }

    public static WritableImage buildReliefTexture(TerrainGrid grid, EraTheme theme, int texW, int texH) {
        WritableImage image = new WritableImage(texW, texH);
        PixelWriter pw = image.getPixelWriter();

        Color sea = Color.web(theme.getSeaHex());
        Color deepSea = sea.darker().darker();
        Color low = Color.web(theme.getLowlandHex());
        Color high = Color.web(theme.getHighlandHex());
        Color mtn = Color.web(theme.getMountainHex());
        Color peak = Color.web(theme.getPeakHex());
        Color gridLine = Color.web(theme.getAccentHex(), 0.20);

        Color shallowSea = sea.interpolate(Color.web("#2f6e78"), 0.42);
        Color forestTint = Color.web("#263d28");
        Color shoreSand = low.interpolate(Color.web("#c7b28a"), 0.38);

        for (int y = 0; y < texH; y++) {
            double nz = (y / (double) (texH - 1)) * 2.0 - 1.0;
            for (int x = 0; x < texW; x++) {
                double nx = (x / (double) (texW - 1)) * 2.0 - 1.0;
                double h = grid.sampleHeightNormalized(nx, nz);

                // Hafif kabartma gölgeleme (NW ışık yönü)
                double hx = grid.sampleHeightNormalized(nx + 0.015, nz) - h;
                double hz = grid.sampleHeightNormalized(nx, nz + 0.015) - h;
                double shade = Math.max(0.66, Math.min(1.22, 1.0 - (hx + hz) * 2.8));

                Color c;
                if (h <= 0.025) {
                    c = deepSea.interpolate(sea, Math.max(0.0, h / 0.025));
                } else if (h <= 0.048) {
                    c = sea.interpolate(shallowSea, (h - 0.025) / 0.023);
                } else if (h <= 0.068) {
                    c = shallowSea.interpolate(shoreSand, (h - 0.048) / 0.020);
                } else if (h <= 0.32) {
                    double t = (h - 0.068) / 0.252;
                    c = shoreSand.interpolate(high, t);
                    double canopy = fbm(nx * 14.0 + 3.1, nz * 14.0 - 1.7);
                    if (canopy > 0.12) {
                        c = c.interpolate(forestTint, Math.min(0.42, (canopy - 0.12) * 0.55));
                    }
                } else if (h <= 0.60) {
                    c = high.interpolate(mtn, (h - 0.32) / 0.28);
                } else {
                    c = mtn.interpolate(peak, Math.min(1.0, (h - 0.60) / 0.30));
                }

                // İnce topografik eşyükselti çizgisi & vadi vurgusu
                if (h > 0.072) {
                    double contour = Math.abs((h * 14.0) - Math.round(h * 14.0));
                    if (contour < 0.028) {
                        c = c.interpolate(Color.rgb(24, 19, 14), 0.22);
                    }
                }

                // Hafif kartografik enlem-boylam ızgarası (yalnızca deniz ve düz bölgelerde çok zarif)
                if ((x % 64 == 0) || (y % 64 == 0)) {
                    c = c.interpolate(gridLine, h <= 0.05 ? 0.20 : 0.10);
                }

                // Kenarları obsidyen çerçeveye yumuşakça söndüren vinyet
                double edge = Math.max(Math.abs(nx), Math.abs(nz));
                double vig = edge > 0.82 ? 1.0 - ((edge - 0.82) / 0.18) * 0.58 : 1.0;

                int ri = Math.max(0, Math.min(255, (int) Math.round(c.getRed() * shade * vig * 255.0)));
                int gi = Math.max(0, Math.min(255, (int) Math.round(c.getGreen() * shade * vig * 255.0)));
                int bi = Math.max(0, Math.min(255, (int) Math.round(c.getBlue() * shade * vig * 255.0)));
                pw.setArgb(x, y, 0xFF000000 | (ri << 16) | (gi << 8) | bi);
            }
        }
        return image;
    }

    private static double lobe(double x, double z, double cx, double cz, double rx, double rz, double amp) {
        double dx = (x - cx) / rx;
        double dz = (z - cz) / rz;
        return amp * Math.exp(-(dx * dx + dz * dz));
    }

    private static double ridge(double x, double z, double x1, double z1, double x2, double z2, double width, double amp) {
        double vx = x2 - x1;
        double vz = z2 - z1;
        double wx = x - x1;
        double wz = z - z1;
        double len2 = vx * vx + vz * vz;
        double t = len2 == 0 ? 0 : Math.max(0.0, Math.min(1.0, (wx * vx + wz * vz) / len2));
        double px = x1 + t * vx;
        double pz = z1 + t * vz;
        double d2 = (x - px) * (x - px) + (z - pz) * (z - pz);
        return amp * Math.exp(-d2 / (width * width));
    }

    private static double fbm(double x, double z) {
        double v = 0.0;
        v += 0.50 * Math.sin(x * 1.3 + Math.cos(z * 1.1)) * Math.cos(z * 1.4 - Math.sin(x * 0.9));
        v += 0.25 * Math.sin(x * 2.7 - z * 2.1 + 1.2);
        v += 0.15 * Math.cos(x * 4.3 + z * 3.9 - 0.7);
        v += 0.10 * Math.sin(x * 7.1 + z * 6.5 + 2.4);
        return v;
    }

    private static double maxAll(double... values) {
        double m = values[0];
        for (int i = 1; i < values.length; i++) {
            if (values[i] > m) m = values[i];
        }
        return m;
    }
}
