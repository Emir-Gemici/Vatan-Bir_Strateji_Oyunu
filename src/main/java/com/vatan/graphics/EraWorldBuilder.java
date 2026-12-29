package com.vatan.graphics;

import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Beş farklı yüzyılın tarihî mimarisini, yol/demiryolu ağlarını, ışık atmosferini,
 * mevsim/zaman döngüsünü ve döneme özgü bitki örtüsünü üreten 3B dünya inşa motoru.
 *
 * <p>Coğrafi gerçekçilik notu: Arazi yükseklikleri modern NASA SRTM DEM verisinden
 * türetilmiştir; baraj gölleri, modern kent silüetleri ve 20. yy sonrası kara yolu izleri
 * tarihî doku katmanlarıyla ayrıştırılsa da dönem coğrafyası yaklaşık temsil olarak sunulur.</p>
 */
public final class EraWorldBuilder {

    public record EraLighting(
            float[] sunDir,
            float[] sunColor,
            float[] skyTop,
            float[] skyMid,
            float[] skyHorizon,
            float[] fogColor,
            float fogDensity,
            float fogHeightFalloff,
            float[] ambientSky,
            float[] ambientGround,
            float[] waterDeep,
            float[] waterShallow,
            float[] treeBaseColor,
            float[] treeTipColor,
            int particleKind, // 0=gold dust, 1=embers, 2=snow, 3=blizzard
            float exposure
    ) {}

    public record MeshCpuData(float[] pos, float[] nrm, float[] uv, float[] col, int[] idx) {
        public int vertexCount() { return pos.length / 3; }
        public int triangleCount() { return idx.length / 3; }
    }

    public static final float MAP_W = 140.0f;
    public static final float MAP_D = 88.0f;
    public static final float MAX_H_OTTOMAN = 6.6f;
    public static final float MAX_H_HAKKARI = 11.8f;

    private EraWorldBuilder() {
    }

    public static float maxHeightFor(WarMapLayout.MapProfile profile) {
        return profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? MAX_H_HAKKARI : MAX_H_OTTOMAN;
    }

    public static float worldXFromNx(double nx) {
        return (float) (nx * (MAP_W * 0.5));
    }

    public static float worldZFromNz(double nz) {
        return (float) (nz * (MAP_D * 0.5));
    }

    public static double nxFromWorldX(float wx) {
        return wx / (MAP_W * 0.5);
    }

    public static double nzFromWorldZ(float wz) {
        return wz / (MAP_D * 0.5);
    }

    private static float sampleWorldY(TerrainGrid grid, WarMapLayout.MapProfile profile, float wx, float wz, float fallbackY) {
        if (grid == null) return fallbackY;
        return worldYAt(grid, profile, nxFromWorldX(wx), nzFromWorldZ(wz));
    }

    public static float worldYAt(TerrainGrid grid, WarMapLayout.MapProfile profile, double nx, double nz) {
        if (grid == null) return 0f;
        double hNorm = grid.sampleHeightNormalized(nx, nz);
        return (float) (Math.pow(Math.max(0.0, hNorm), 0.90) * maxHeightFor(profile));
    }

    /**
     * Dönem, mevsim, kriz ve günün saati (0=şafak, 0.35=altın saat, 0.65=gün batımı, 0.95=gece)
     * değerlerine göre HDR uyumlu atmosfer ve ışık parametrelerini hesaplar.
     */
    public static EraLighting lightingFor(String chapterId, EraTheme theme,
                                          double crisisLevel, String seasonOverride, float timeOfDay) {
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        float c = (float) Math.max(0.0, Math.min(1.0, crisisLevel));
        boolean winter = "WINTER".equalsIgnoreCase(seasonOverride);
        boolean highlands = "HIGHLANDS".equalsIgnoreCase(seasonOverride);
        float tod = Math.max(0f, Math.min(1f, timeOfDay));

        return switch (ch) {
            case "ch2" -> new EraLighting(
                    norm(new float[]{-0.58f, 0.38f - tod * 0.12f, 0.68f}),
                    winter ? new float[]{0.96f, 0.94f, 0.96f} : (highlands ? new float[]{1.00f, 0.88f, 0.68f} : new float[]{1.05f, 0.80f, 0.50f}),
                    winter ? new float[]{0.08f, 0.14f, 0.28f} : new float[]{0.05f, 0.09f, 0.22f},
                    highlands ? new float[]{0.25f, 0.26f, 0.34f} : new float[]{0.22f, 0.20f, 0.28f},
                    winter ? new float[]{0.64f, 0.68f, 0.76f} : (highlands ? new float[]{0.70f, 0.58f, 0.46f} : new float[]{0.76f, 0.50f, 0.30f}),
                    winter ? new float[]{0.34f, 0.36f, 0.42f} : (highlands ? new float[]{0.30f, 0.28f, 0.30f} : new float[]{0.28f, 0.23f, 0.24f}),
                    0.0028f, 0.22f,
                    new float[]{0.20f, 0.24f, 0.36f},
                    new float[]{0.09f, 0.08f, 0.07f},
                    new float[]{0.015f, 0.068f, 0.140f},
                    new float[]{0.045f, 0.215f, 0.305f},
                    winter ? new float[]{0.14f, 0.22f, 0.20f} : (highlands ? new float[]{0.11f, 0.21f, 0.15f} : new float[]{0.09f, 0.22f, 0.11f}),
                    winter ? new float[]{0.64f, 0.72f, 0.76f} : (highlands ? new float[]{0.34f, 0.42f, 0.34f} : new float[]{0.16f, 0.31f, 0.13f}),
                    (winter || highlands) ? 2 : 0, 0.96f);
            case "ch3" -> new EraLighting(
                    norm(new float[]{0.56f, 0.40f + (0.35f - tod) * 0.12f, 0.60f}),
                    new float[]{1.06f, highlands ? 0.80f - c * 0.10f : 0.74f - c * 0.14f, highlands ? 0.60f - c * 0.06f : 0.48f - c * 0.08f},
                    new float[]{0.07f, 0.08f, 0.16f},
                    highlands ? new float[]{0.25f + c * 0.05f, 0.23f, 0.22f} : new float[]{0.26f + c * 0.06f, 0.18f, 0.16f},
                    winter ? new float[]{0.62f + c * 0.04f, 0.58f, 0.56f} : (highlands ? new float[]{0.66f + c * 0.05f, 0.50f, 0.38f} : new float[]{0.70f + c * 0.08f, 0.42f, 0.25f}),
                    new float[]{0.26f + c * 0.04f, highlands ? 0.24f : 0.20f, highlands ? 0.24f : 0.18f},
                    0.0026f + c * 0.0008f, 0.22f,
                    new float[]{0.22f, 0.22f, 0.29f},
                    new float[]{0.10f, 0.08f, 0.07f},
                    new float[]{0.018f, 0.065f, 0.125f},
                    new float[]{0.055f, 0.185f, 0.265f},
                    new float[]{0.11f, 0.20f, 0.10f},
                    (winter || highlands) ? new float[]{0.42f, 0.48f, 0.44f} : new float[]{0.19f, 0.28f, 0.14f},
                    (winter || highlands) ? 2 : 1, 0.95f);
            case "ch4" -> new EraLighting(
                    norm(new float[]{0.66f, 0.44f + (0.35f - tod) * 0.12f, 0.52f}),
                    (winter || highlands) ? new float[]{0.98f, 0.96f, 1.00f} : new float[]{1.06f, 0.90f, 0.68f},
                    (winter || highlands) ? new float[]{0.11f, 0.20f, 0.34f} : new float[]{0.09f, 0.22f, 0.42f},
                    (winter || highlands) ? new float[]{0.30f, 0.40f, 0.52f} : new float[]{0.30f, 0.42f, 0.54f},
                    (winter || highlands) ? new float[]{0.68f, 0.74f, 0.80f} : new float[]{0.82f, 0.68f, 0.50f},
                    (winter || highlands) ? new float[]{0.44f, 0.52f, 0.60f} : new float[]{0.40f, 0.44f, 0.46f},
                    (winter || highlands) ? 0.0028f : 0.0022f, 0.20f,
                    new float[]{0.28f, 0.36f, 0.48f},
                    (winter || highlands) ? new float[]{0.13f, 0.16f, 0.20f} : new float[]{0.12f, 0.12f, 0.10f},
                    new float[]{0.018f, 0.075f, 0.155f},
                    new float[]{0.055f, 0.225f, 0.335f},
                    new float[]{0.09f, 0.19f, 0.16f},
                    (winter || highlands) ? new float[]{0.78f, 0.85f, 0.92f} : new float[]{0.22f, 0.34f, 0.18f},
                    (winter || highlands) ? 2 : 0, 0.92f);
            case "ch5" -> new EraLighting(
                    norm(new float[]{-0.48f, 0.42f + (0.35f - tod) * 0.10f, 0.72f}),
                    new float[]{0.52f, 0.66f, 0.92f},
                    new float[]{0.02f, 0.04f, 0.10f},
                    new float[]{0.06f, 0.11f, 0.20f},
                    new float[]{0.12f, 0.20f, 0.30f},
                    new float[]{0.08f, 0.14f, 0.22f},
                    0.0025f, 0.22f,
                    new float[]{0.11f, 0.18f, 0.28f},
                    new float[]{0.04f, 0.06f, 0.09f},
                    new float[]{0.02f, 0.06f, 0.11f},
                    new float[]{0.06f, 0.16f, 0.22f},
                    new float[]{0.07f, 0.14f, 0.12f},
                    new float[]{0.44f, 0.56f, 0.64f},
                    3, 0.86f);
            default -> new EraLighting(
                    norm(new float[]{0.68f, 0.38f + (0.35f - tod) * 0.12f, 0.48f}),
                    winter ? new float[]{0.98f, 0.96f, 0.94f} : (highlands ? new float[]{1.04f, 0.90f, 0.68f} : new float[]{1.10f, 0.86f, 0.56f}),
                    winter ? new float[]{0.12f, 0.22f, 0.38f} : (highlands ? new float[]{0.10f, 0.20f, 0.36f} : new float[]{0.07f, 0.15f, 0.30f}),
                    highlands ? new float[]{0.32f, 0.34f, 0.38f} : new float[]{0.28f, 0.25f, 0.24f},
                    winter ? new float[]{0.72f, 0.74f, 0.78f} : (highlands ? new float[]{0.74f, 0.64f, 0.48f} : new float[]{0.78f, 0.54f, 0.31f}),
                    winter ? new float[]{0.42f, 0.45f, 0.50f} : (highlands ? new float[]{0.36f, 0.35f, 0.34f} : new float[]{0.32f, 0.27f, 0.23f}),
                    0.0024f, 0.24f,
                    new float[]{0.22f, 0.28f, 0.40f},
                    new float[]{0.10f, 0.08f, 0.06f},
                    new float[]{0.015f, 0.072f, 0.148f},
                    new float[]{0.045f, 0.235f, 0.325f},
                    winter ? new float[]{0.11f, 0.22f, 0.16f} : (highlands ? new float[]{0.10f, 0.22f, 0.13f} : new float[]{0.08f, 0.22f, 0.10f}),
                    winter ? new float[]{0.68f, 0.74f, 0.78f} : (highlands ? new float[]{0.36f, 0.46f, 0.36f} : new float[]{0.15f, 0.33f, 0.13f}),
                    (winter || highlands) ? 2 : 0, 0.96f);
        };
    }

    /**
     * Dönemin tarihsel mimari minyatürlerini (Payitaht 4 minareli cami, Amasya Harşena kalesi
     * ve konakları, Yıldız saat kulesi, Çanakkale tabyaları, Erzurum/Kars bazalt kaleleri,
     * Hakkari beton karakolları/radom/helipad) ve yol/demiryolu ağlarını tek bir PBR mesh olarak üretir.
     */
    public static MeshCpuData buildArchitectureAndRoads(String chapterId, WarMapLayout.MapProfile profile, TerrainGrid grid) {
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        List<Float> p = new ArrayList<>(), n = new ArrayList<>(), u = new ArrayList<>(), c = new ArrayList<>();
        List<Integer> idx = new ArrayList<>();

        // 1) Dönem ana kaidesi (obsidian-walnut board skirt)
        addBox(p, n, u, c, idx, 0f, -1.55f, 0f, MAP_W + 4.0f, 2.2f, MAP_D + 4.0f, 0.09f, 0.07f, 0.055f);
        addBox(p, n, u, c, idx, 0f, -0.35f, -MAP_D * 0.5f - 1.3f, MAP_W + 4.4f, 0.55f, 1.4f, 0.42f, 0.31f, 0.18f);
        addBox(p, n, u, c, idx, 0f, -0.35f, MAP_D * 0.5f + 1.3f, MAP_W + 4.4f, 0.55f, 1.4f, 0.42f, 0.31f, 0.18f);
        addBox(p, n, u, c, idx, -MAP_W * 0.5f - 1.3f, -0.35f, 0f, 1.4f, 0.55f, MAP_D + 4.4f, 0.42f, 0.31f, 0.18f);
        addBox(p, n, u, c, idx, MAP_W * 0.5f + 1.3f, -0.35f, 0f, 1.4f, 0.55f, MAP_D + 4.4f, 0.42f, 0.31f, 0.18f);

        // 2) Tüm gazetteer noktalarına döneme özgü detaylı mimari + yakın plan köy/mahalle kümesi
        Random rnd = new Random(ch.hashCode() * 31L + 1553L);
        java.util.Set<String> easternSnowHubs = java.util.Set.of("Erzurum", "Sarikamis", "Kars", "Van", "Batum", "Kafkas", "Trabzon", "Amasya");
        for (HistoricalGazetteer.GeoPlace place : HistoricalGazetteer.placesFor(profile).values()) {
            // Deniz noktalarına (ör. Akdeniz, 0 m) asla kale/bina inşa etme!
            if (!place.capital() && place.elevationMeters() == 0 && "Akdeniz".equalsIgnoreCase(place.key())) {
                continue;
            }
            WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(profile, place.key());
            if (rc == null) continue;
            float wx = worldXFromNx(rc.nx());
            float wz = worldZFromNz(rc.nz());
            float wy = worldYAt(grid, profile, rc.nx(), rc.nz());
            boolean isCapital = rc.capital();
            boolean isHq = !isCapital && rc.commandHq() && WarMapLayout.isChapterHq(ch, place.key());

            if ("ch5".equals(ch)) {
                buildHakkariOutpost(p, n, u, c, idx, wx, wy, wz, isHq, place.key(), rnd, grid, profile);
            } else if (isCapital) {
                buildImperialCapital(p, n, u, c, idx, wx, wy, wz, ch, grid, profile);
            } else if ("ch4".equals(ch) && easternSnowHubs.contains(place.key())) {
                buildEasternBasaltFortress(p, n, u, c, idx, wx, wy, wz, isHq, rnd, grid, profile);
            } else if ("ch3".equals(ch)) {
                buildWarfrontTabya(p, n, u, c, idx, wx, wy, wz, isHq, rnd, grid, profile);
            } else if ("ch2".equals(ch)) {
                buildLateOttomanKonak(p, n, u, c, idx, wx, wy, wz, isHq, rnd, grid, profile);
            } else {
                buildClassicalOttomanCitadel(p, n, u, c, idx, wx, wy, wz, isHq, rnd, grid, profile);
            }
        }

        // 3) Tarihî ana yollar ve demiryolu hatları (yalnız gerçek gazetteer düğümleri)
        String[][] links = switch (ch) {
            case "ch1" -> new String[][]{
                    {"Istanbul", "Manisa"}, {"Manisa", "Konya"}, {"Istanbul", "Amasya"},
                    {"Amasya", "Erzurum"}, {"Istanbul", "Edirne"}, {"Ankara", "Konya"}
            };
            case "ch2" -> new String[][]{
                    {"Istanbul", "Ankara"}, {"Ankara", "Konya"}, {"Istanbul", "Edirne"},
                    {"Edirne", "Selanik"}, {"Konya", "Suriye"}, {"Ankara", "Amasya"}
            };
            case "ch3" -> new String[][]{
                    {"Istanbul", "Edirne"}, {"Istanbul", "Canakkale"}, {"Istanbul", "Ankara"},
                    {"Ankara", "Amasya"}, {"Amasya", "Erzurum"}, {"Konya", "Suriye"}
            };
            case "ch4" -> new String[][]{
                    {"Erzurum", "Sarikamis"}, {"Sarikamis", "Kars"}, {"Erzurum", "Trabzon"},
                    {"Erzurum", "Van"}, {"Amasya", "Erzurum"}
            };
            case "ch5" -> new String[][]{
                    {"Hakkari", "Yuksekova"}, {"Hakkari", "Cukurca"}, {"Yuksekova", "Ikiyaka"},
                    {"Hakkari", "Kato"}
            };
            default -> new String[0][];
        };
        float[] roadCol = "ch2".equals(ch) || "ch3".equals(ch) || "ch4".equals(ch)
                ? new float[]{0.34f, 0.28f, 0.22f}
                : ("ch5".equals(ch) ? new float[]{0.42f, 0.44f, 0.43f} : new float[]{0.62f, 0.50f, 0.34f});
        for (String[] pair : links) {
            WarMapLayout.RegionCoord a = WarMapLayout.coordFor(profile, pair[0]);
            WarMapLayout.RegionCoord b = WarMapLayout.coordFor(profile, pair[1]);
            if (a == null || b == null) continue;
            addRoadRibbon(p, n, u, c, idx, grid, profile, a, b, roadCol);
        }

        // 4) Ch1/Ch2/Ch3 denizlerde dönem gemisi silüetleri (DigitalTwinTerrainLoader sınırlarıyla birebir!)
        if (profile == WarMapLayout.MapProfile.OTTOMAN_GRAND) {
            double[][] ships = {{24.8, 36.2}, {31.4, 34.4}, {33.2, 43.2}, {18.2, 35.6}};
            for (double[] s : ships) {
                double nx = ((s[0] - com.vatan.ui.model.DigitalTwinTerrainLoader.OTTOMAN_MIN_LON)
                        / (com.vatan.ui.model.DigitalTwinTerrainLoader.OTTOMAN_MAX_LON - com.vatan.ui.model.DigitalTwinTerrainLoader.OTTOMAN_MIN_LON)) * 2.0 - 1.0;
                double nz = ((com.vatan.ui.model.DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT - s[1])
                        / (com.vatan.ui.model.DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT - com.vatan.ui.model.DigitalTwinTerrainLoader.OTTOMAN_MIN_LAT)) * 2.0 - 1.0;
                if (grid != null && grid.sampleHeightNormalized(nx, nz) >= 0.02) continue;
                float sx = worldXFromNx(nx);
                float sz = worldZFromNz(nz);
                if ("ch2".equals(ch) || "ch3".equals(ch)) {
                    // Buharlı / zırhlı gemi silüeti
                    addBox(p, n, u, c, idx, sx, 0.28f, sz, 1.80f, 0.36f, 0.56f, 0.28f, 0.31f, 0.34f);
                    addBox(p, n, u, c, idx, sx - 0.15f, 0.62f, sz, 0.52f, 0.36f, 0.34f, 0.38f, 0.40f, 0.42f);
                    addBox(p, n, u, c, idx, sx + 0.10f, 0.88f, sz, 0.16f, 0.52f, 0.16f, 0.18f, 0.18f, 0.20f);
                } else {
                    addBox(p, n, u, c, idx, sx, 0.26f, sz, 1.55f, 0.34f, 0.55f, 0.28f, 0.19f, 0.12f);
                    addBox(p, n, u, c, idx, sx, 0.85f, sz, 0.09f, 1.05f, 0.09f, 0.82f, 0.68f, 0.32f);
                    addBox(p, n, u, c, idx, sx + 0.08f, 0.92f, sz, 0.12f, 0.72f, 0.78f, 0.92f, 0.87f, 0.74f);
                }
            }
        }

        return new MeshCpuData(toF(p), toF(n), toF(u), toF(c), toI(idx));
    }

    private static void buildImperialCapital(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                                             float x, float y, float z, String ch, TerrainGrid grid, WarMapLayout.MapProfile profile) {
        // Derin taş temel eteği (yamaçlarda havada kalmayı engeller)
        addBox(p, n, u, c, idx, x, y - 0.45f, z, 5.15f, 1.05f, 5.15f, 0.42f, 0.37f, 0.30f);
        // Surlu Topkapı / Yıldız avlu kaidesi
        addBox(p, n, u, c, idx, x, y + 0.40f, z, 4.9f, 0.80f, 4.9f, 0.68f, 0.60f, 0.47f);
        // Ana kubbeli cami / saray kütlesi
        addBox(p, n, u, c, idx, x, y + 1.05f, z, 3.6f, 1.45f, 3.6f, 0.82f, 0.75f, 0.60f);
        // 4 köşe yarım kubbe & kurşun ana kubbe
        for (float[] o : new float[][]{{-1.1f, 0f}, {1.1f, 0f}, {0f, -1.1f}, {0f, 1.1f}}) {
            addDome(p, n, u, c, idx, x + o[0], y + 1.50f, z + o[1], 0.78f, 0.65f, 10, 0.34f, 0.40f, 0.45f);
        }
        addDome(p, n, u, c, idx, x, y + 1.72f, z, 1.42f, 1.55f, 16, 0.37f, 0.43f, 0.49f);
        // Altın alem
        addBox(p, n, u, c, idx, x, y + 3.45f, z, 0.16f, 0.52f, 0.16f, 0.94f, 0.77f, 0.33f);
        // 4 zarif minare
        for (float[] off : new float[][]{{-1.75f, -1.75f}, {1.75f, -1.75f}, {-1.75f, 1.75f}, {1.75f, 1.75f}}) {
            addBox(p, n, u, c, idx, x + off[0], y + 2.35f, z + off[1], 0.27f, 3.6f, 0.27f, 0.87f, 0.80f, 0.66f);
            addBox(p, n, u, c, idx, x + off[0], y + 3.15f, z + off[1], 0.40f, 0.14f, 0.40f, 0.75f, 0.65f, 0.46f);
            addCone(p, n, u, c, idx, x + off[0], y + 4.15f, z + off[1], 0.23f, 1.05f, 8, 0.26f, 0.32f, 0.39f);
        }
        if ("ch2".equals(ch)) {
            float tx = x + 2.65f, tz = z - 0.9f, ty = sampleWorldY(grid, profile, tx, tz, y);
            addBox(p, n, u, c, idx, tx, ty - 0.35f, tz, 0.64f, 0.80f, 0.64f, 0.52f, 0.48f, 0.42f);
            addBox(p, n, u, c, idx, tx, ty + 1.4f, tz, 0.52f, 2.8f, 0.52f, 0.86f, 0.82f, 0.74f);
            addCone(p, n, u, c, idx, tx, ty + 2.8f, tz, 0.38f, 0.65f, 8, 0.35f, 0.38f, 0.42f);
        }
        // Çevre şehir konakları (her konak kendi arazi yüksekliğine oturur)
        for (float[] v : new float[][]{{-2.9f, 0.5f}, {2.9f, 1.1f}, {-1.2f, 3.0f}, {1.5f, -2.9f}, {-2.8f, -1.8f}}) {
            float hx = x + v[0], hz = z + v[1], hy = sampleWorldY(grid, profile, hx, hz, y);
            addBox(p, n, u, c, idx, hx, hy - 0.25f, hz, 0.88f, 0.58f, 0.78f, 0.46f, 0.41f, 0.33f);
            addBox(p, n, u, c, idx, hx, hy + 0.34f, hz, 0.82f, 0.68f, 0.72f, 0.76f, 0.68f, 0.54f);
            addCone(p, n, u, c, idx, hx, hy + 0.68f, hz, 0.62f, 0.36f, 4, 0.58f, 0.28f, 0.21f);
        }
    }

    private static void buildClassicalOttomanCitadel(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                                                     float x, float y, float z, boolean isHq, Random rnd,
                                                     TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? 1.25f : 0.86f;
        // Taş temel eteği
        addBox(p, n, u, c, idx, x, y - 0.42f, z, 2.40f * s, 0.96f, 2.40f * s, 0.40f, 0.34f, 0.26f);
        // Taş surlar & köşe burçları
        addBox(p, n, u, c, idx, x, y + 0.42f * s, z, 2.2f * s, 0.84f * s, 2.2f * s, 0.66f, 0.56f, 0.42f);
        addBox(p, n, u, c, idx, x, y + 1.15f * s, z, 1.15f * s, 1.1f * s, 1.15f * s, 0.78f, 0.67f, 0.51f);
        addCone(p, n, u, c, idx, x, y + 1.70f * s, z, 0.82f * s, 0.72f * s, 8, isHq ? 0.68f : 0.58f, 0.30f, 0.22f);
        for (float[] b : new float[][]{{-1.05f, -1.05f}, {1.05f, -1.05f}, {-1.05f, 1.05f}, {1.05f, 1.05f}}) {
            addBox(p, n, u, c, idx, x + b[0] * s, y + 0.78f * s, z + b[1] * s, 0.42f * s, 1.56f * s, 0.42f * s, 0.70f, 0.59f, 0.44f);
        }
        // Yakın plan ahşap-taş mahalle evleri (araziye tam oturur)
        int houses = isHq ? 5 : 2;
        for (int i = 0; i < houses; i++) {
            float hx = x + (rnd.nextFloat() - 0.5f) * 3.8f * s;
            float hz = z + (rnd.nextFloat() - 0.5f) * 3.8f * s;
            if (Math.abs(hx - x) < 1.25f * s && Math.abs(hz - z) < 1.25f * s) hx += 1.65f * s;
            float hy = sampleWorldY(grid, profile, hx, hz, y);
            if (hy < 0.10f) continue;
            addBox(p, n, u, c, idx, hx, hy - 0.24f, hz, 0.60f, 0.52f, 0.52f, 0.48f, 0.42f, 0.34f);
            addBox(p, n, u, c, idx, hx, hy + 0.24f, hz, 0.56f, 0.48f, 0.48f, 0.80f, 0.73f, 0.60f);
            addCone(p, n, u, c, idx, hx, hy + 0.48f, hz, 0.44f, 0.28f, 4, 0.58f, 0.27f, 0.20f);
        }
    }

    private static void buildLateOttomanKonak(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                                              float x, float y, float z, boolean isHq, Random rnd,
                                              TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? 1.20f : 0.85f;
        addBox(p, n, u, c, idx, x, y - 0.40f, z, 2.50f * s, 0.92f, 1.80f * s, 0.46f, 0.42f, 0.36f);
        addBox(p, n, u, c, idx, x, y + 0.55f * s, z, 2.3f * s, 1.10f * s, 1.6f * s, 0.84f, 0.78f, 0.66f);
        addCone(p, n, u, c, idx, x, y + 1.10f * s, z, 1.15f * s, 0.52f * s, 4, 0.52f, 0.26f, 0.22f);
        // Telgraf / saat kulesi
        addBox(p, n, u, c, idx, x + 1.25f * s, y + 1.0f * s, z, 0.36f * s, 2.0f * s, 0.36f * s, 0.78f, 0.74f, 0.68f);
        float ax = x - 1.1f * s, az = z + 1.2f * s, ay = sampleWorldY(grid, profile, ax, az, y);
        addBox(p, n, u, c, idx, ax, ay - 0.24f, az, 0.76f, 0.52f, 0.66f, 0.46f, 0.42f, 0.36f);
        addBox(p, n, u, c, idx, ax, ay + 0.30f, az, 0.72f, 0.56f, 0.62f, 0.72f, 0.67f, 0.58f);
        if (isHq) {
            float bx = x, bz = z - 1.7f, by = sampleWorldY(grid, profile, bx, bz, y);
            addBox(p, n, u, c, idx, bx, by - 0.24f, bz, 1.26f, 0.52f, 0.84f, 0.42f, 0.40f, 0.36f);
            addBox(p, n, u, c, idx, bx, by + 0.35f, bz, 1.2f, 0.62f, 0.78f, 0.65f, 0.62f, 0.56f);
        }
    }

    private static void buildWarfrontTabya(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                                           float x, float y, float z, boolean isHq, Random rnd,
                                           TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? 1.22f : 0.88f;
        addBox(p, n, u, c, idx, x, y - 0.42f, z, 2.70f * s, 0.94f, 2.30f * s, 0.31f, 0.27f, 0.21f);
        // Alçak toprak/taş tabya siperleri
        addBox(p, n, u, c, idx, x, y + 0.32f * s, z, 2.5f * s, 0.64f * s, 2.1f * s, 0.44f, 0.39f, 0.30f);
        addBox(p, n, u, c, idx, x, y + 0.72f * s, z, 1.2f * s, 0.55f * s, 1.1f * s, 0.54f, 0.46f, 0.35f);
        // Sancak / telgraf direği
        addBox(p, n, u, c, idx, x + 0.72f * s, y + 1.35f * s, z - 0.55f * s, 0.12f, 1.9f * s, 0.12f, 0.25f, 0.22f, 0.20f);
        addBox(p, n, u, c, idx, x + 0.98f * s, y + 2.05f * s, z - 0.55f * s, 0.52f, 0.34f, 0.06f, 0.72f, 0.16f, 0.16f);
        if (isHq || rnd.nextBoolean()) {
            float ax = x - 1.5f * s, az = z + 0.8f, ay = sampleWorldY(grid, profile, ax, az, y);
            addBox(p, n, u, c, idx, ax, ay - 0.24f, az, 0.90f, 0.52f, 0.60f, 0.34f, 0.30f, 0.24f);
            addBox(p, n, u, c, idx, ax, ay + 0.26f, az, 0.85f, 0.46f, 0.55f, 0.60f, 0.52f, 0.40f);
        }
    }

    private static void buildEasternBasaltFortress(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                                                   float x, float y, float z, boolean isHq, Random rnd,
                                                   TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? 1.30f : 0.92f;
        // Koyu bazalt kaya temel eteği
        addBox(p, n, u, c, idx, x, y - 0.48f, z, 2.82f * s, 1.08f, 2.52f * s, 0.20f, 0.22f, 0.26f);
        // Koyu bazalt Erzurum/Kars kalesi
        addBox(p, n, u, c, idx, x, y + 0.55f * s, z, 2.6f * s, 1.1f * s, 2.3f * s, 0.32f, 0.34f, 0.38f);
        // Kar örtülü burç üstleri
        addBox(p, n, u, c, idx, x, y + 1.14f * s, z, 2.68f * s, 0.14f * s, 2.38f * s, 0.86f, 0.90f, 0.95f);
        addBox(p, n, u, c, idx, x, y + 1.58f * s, z, 1.1f * s, 0.92f * s, 1.1f * s, 0.38f, 0.40f, 0.44f);
        addBox(p, n, u, c, idx, x, y + 2.08f * s, z, 1.18f * s, 0.14f * s, 1.18f * s, 0.88f, 0.92f, 0.97f);
        // Köşe kuleleri
        for (float[] b : new float[][]{{-1.15f, -1.0f}, {1.15f, -1.0f}, {-1.15f, 1.0f}, {1.15f, 1.0f}}) {
            addBox(p, n, u, c, idx, x + b[0] * s, y + 0.88f * s, z + b[1] * s, 0.46f * s, 1.76f * s, 0.46f * s, 0.28f, 0.30f, 0.34f);
        }
        if (isHq) {
            float ax = x + 2.1f, az = z + 0.7f, ay = sampleWorldY(grid, profile, ax, az, y);
            addBox(p, n, u, c, idx, ax, ay - 0.26f, az, 0.96f, 0.56f, 0.76f, 0.28f, 0.30f, 0.34f);
            addBox(p, n, u, c, idx, ax, ay + 0.32f, az, 0.92f, 0.56f, 0.72f, 0.70f, 0.73f, 0.76f);
        }
    }

    private static void buildHakkariOutpost(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                                            float x, float y, float z, boolean isHq, String key, Random rnd,
                                            TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? 1.32f : 0.96f;
        // Beton istinat duvarı / dağ temeli
        addBox(p, n, u, c, idx, x, y - 0.52f, z, 2.52f * s, 1.16f, 2.02f * s, 0.32f, 0.35f, 0.34f);
        // Beton dağ karakolu / tugay binası
        addBox(p, n, u, c, idx, x, y + 0.45f * s, z, 2.3f * s, 0.90f * s, 1.8f * s, 0.52f, 0.55f, 0.54f);
        addBox(p, n, u, c, idx, x, y + 0.96f * s, z, 1.6f * s, 0.32f * s, 1.3f * s, 0.40f, 0.43f, 0.42f);
        // Beyaz radar radomu
        addDome(p, n, u, c, idx, x + 0.85f * s, y + 0.95f * s, z - 0.55f * s, 0.48f * s, 0.62f * s, 12, 0.90f, 0.93f, 0.95f);
        // Helipad platformu (H) — kendi yüksekliğine ve derin beton ayağına oturur
        float hpx = x - 1.65f * s, hpz = z + 0.45f * s, hpy = sampleWorldY(grid, profile, hpx, hpz, y);
        addBox(p, n, u, c, idx, hpx, hpy - 0.42f, hpz, 1.50f * s, 0.96f, 1.50f * s, 0.28f, 0.30f, 0.32f);
        addBox(p, n, u, c, idx, hpx, hpy + 0.14f, hpz, 1.45f * s, 0.22f, 1.45f * s, 0.25f, 0.28f, 0.30f);
        addBox(p, n, u, c, idx, hpx, hpy + 0.27f, hpz, 0.65f * s, 0.04f, 0.16f * s, 0.95f, 0.80f, 0.22f);
        // Gözetleme kulesi
        addBox(p, n, u, c, idx, x + 1.45f * s, y + 0.95f * s, z + 0.85f * s, 0.32f, 1.9f * s, 0.32f, 0.34f, 0.38f, 0.36f);
        if (isHq || key.toLowerCase(Locale.ROOT).contains("cilo")) {
            // Yüksek irtifa iletişim anteni
            addBox(p, n, u, c, idx, x + 1.45f * s, y + 2.3f * s, z + 0.85f * s, 0.08f, 1.4f, 0.08f, 0.82f, 0.24f, 0.20f);
        }
    }

    private static void addRoadRibbon(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                                      TerrainGrid grid, WarMapLayout.MapProfile profile,
                                      WarMapLayout.RegionCoord a, WarMapLayout.RegionCoord b, float[] col) {
        int segs = 12;
        float halfW = 0.22f;
        for (int i = 0; i < segs; i++) {
            double t0 = i / (double) segs;
            double t1 = (i + 1) / (double) segs;
            double nx0 = a.nx() + (b.nx() - a.nx()) * t0;
            double nz0 = a.nz() + (b.nz() - a.nz()) * t0;
            double nx1 = a.nx() + (b.nx() - a.nx()) * t1;
            double nz1 = a.nz() + (b.nz() - a.nz()) * t1;
            // Karadeniz/deniz üstünden kara yolu çizme
            if (grid != null && (grid.sampleHeightNormalized(nx0, nz0) < 0.015 || grid.sampleHeightNormalized(nx1, nz1) < 0.015)) {
                continue;
            }
            float x0 = worldXFromNx(nx0), z0 = worldZFromNz(nz0), y0 = worldYAt(grid, profile, nx0, nz0) + 0.14f;
            float x1 = worldXFromNx(nx1), z1 = worldZFromNz(nz1), y1 = worldYAt(grid, profile, nx1, nz1) + 0.14f;
            float dx = x1 - x0, dz = z1 - z0;
            float len = (float) Math.sqrt(dx * dx + dz * dz);
            if (len < 0.01f) continue;
            float px = -dz / len * halfW, pz = dx / len * halfW;

            int base = p.size() / 3;
            p.add(x0 - px); p.add(y0); p.add(z0 - pz);
            p.add(x0 + px); p.add(y0); p.add(z0 + pz);
            p.add(x1 + px); p.add(y1); p.add(z1 + pz);
            p.add(x1 - px); p.add(y1); p.add(z1 - pz);
            for (int k = 0; k < 4; k++) {
                n.add(0f); n.add(1f); n.add(0f);
                u.add(k == 1 || k == 2 ? 1f : 0f); u.add(k >= 2 ? 1f : 0f);
                c.add(col[0]); c.add(col[1]); c.add(col[2]);
            }
            idx.add(base); idx.add(base + 1); idx.add(base + 2);
            idx.add(base); idx.add(base + 2); idx.add(base + 3);
        }
    }

    public static float[] buildForestInstances(String chapterId, WarMapLayout.MapProfile profile,
                                               TerrainGrid grid, int targetCount) {
        if (grid == null || targetCount <= 0) return new float[0];
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        float maxH = maxHeightFor(profile);
        List<float[]> hubs = new ArrayList<>();
        for (HistoricalGazetteer.GeoPlace place : HistoricalGazetteer.placesFor(profile).values()) {
            WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(profile, place.key());
            if (rc == null) continue;
            float r = rc.capital() ? 4.3f : (rc.commandHq() ? 3.2f : 2.5f);
            hubs.add(new float[]{worldXFromNx(rc.nx()), worldZFromNz(rc.nz()), r * r});
        }
        Random rnd = new Random(1541L + ch.hashCode());
        float[] inst = new float[targetCount * 4];
        int placed = 0;
        int tries = 0;
        float minH = "ch5".equals(ch) ? 0.14f : 0.07f;
        float maxTreeH = "ch5".equals(ch) ? 0.48f : ("ch4".equals(ch) ? 0.56f : 0.64f);
        while (placed < targetCount && tries < targetCount * 64) {
            tries++;
            double nx = (rnd.nextDouble() * 1.88) - 0.94;
            double nz = (rnd.nextDouble() * 1.86) - 0.93;
            double h = grid.sampleHeightNormalized(nx, nz);
            if (h < minH || h > maxTreeH) continue;
            if (LivingWorldSceneBuilder.isAridDesert(profile, nx, nz, h)) continue;
            int rows = grid.getRows(), cols = grid.getCols();
            int gr = Math.max(0, Math.min(rows - 1, (int) Math.round((nz + 1.0) * 0.5 * (rows - 1))));
            int gc = Math.max(0, Math.min(cols - 1, (int) Math.round((nx + 1.0) * 0.5 * (cols - 1))));
            if (!grid.isLand(gr, gc)
                    || !grid.isLand(Math.max(0, gr - 1), gc) || !grid.isLand(Math.min(rows - 1, gr + 1), gc)
                    || !grid.isLand(gr, Math.max(0, gc - 1)) || !grid.isLand(gr, Math.min(cols - 1, gc + 1))) {
                continue;
            }
            float wx = worldXFromNx(nx);
            float wz = worldZFromNz(nz);
            boolean tooClose = false;
            for (float[] hub : hubs) {
                float dx = wx - hub[0], dz = wz - hub[1];
                if (dx * dx + dz * dz < hub[2]) { tooClose = true; break; }
            }
            if (tooClose) continue;
            float wy = (float) (Math.pow(h, 0.90) * maxH) - 0.10f;
            float scale = ("ch5".equals(ch) ? 0.48f : 0.62f) + rnd.nextFloat() * 0.72f;
            inst[placed * 4] = wx;
            inst[placed * 4 + 1] = wy;
            inst[placed * 4 + 2] = wz;
            inst[placed * 4 + 3] = scale;
            placed++;
        }
        if (placed == targetCount) return inst;
        float[] trimmed = new float[placed * 4];
        System.arraycopy(inst, 0, trimmed, 0, trimmed.length);
        return trimmed;
    }

    public static MeshCpuData buildPineTreeMesh(float[] baseCol, float[] tipCol) {
        List<Float> p = new ArrayList<>(), n = new ArrayList<>(), u = new ArrayList<>(), c = new ArrayList<>();
        List<Integer> idx = new ArrayList<>();
        // Köke gömülü gövde (yamaçlarda havada duran ağaçları önler)
        addBox(p, n, u, c, idx, 0f, 0.14f, 0f, 0.14f, 0.64f, 0.14f, 0.28f, 0.19f, 0.11f);
        // 3 katmanlı organik çam tacı
        float[] midCol = {
                baseCol[0] * 0.55f + tipCol[0] * 0.45f,
                baseCol[1] * 0.55f + tipCol[1] * 0.45f,
                baseCol[2] * 0.55f + tipCol[2] * 0.45f
        };
        addCone(p, n, u, c, idx, 0f, 0.30f, 0f, 0.56f, 0.68f, 7, baseCol[0], baseCol[1], baseCol[2]);
        addCone(p, n, u, c, idx, 0f, 0.66f, 0f, 0.44f, 0.62f, 7, midCol[0], midCol[1], midCol[2]);
        addCone(p, n, u, c, idx, 0f, 1.00f, 0f, 0.30f, 0.56f, 7, tipCol[0], tipCol[1], tipCol[2]);
        return new MeshCpuData(toF(p), toF(n), toF(u), toF(c), toI(idx));
    }

    public static void addBox(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                              float cx, float cy, float cz, float sx, float sy, float sz, float r, float g, float b) {
        float hx = sx * 0.5f, hy = sy * 0.5f, hz = sz * 0.5f;
        float[][][] faces = {
                {{cx - hx, cy - hy, cz + hz}, {cx + hx, cy - hy, cz + hz}, {cx + hx, cy + hy, cz + hz}, {cx - hx, cy + hy, cz + hz}, {0, 0, 1}},
                {{cx + hx, cy - hy, cz - hz}, {cx - hx, cy - hy, cz - hz}, {cx - hx, cy + hy, cz - hz}, {cx + hx, cy + hy, cz - hz}, {0, 0, -1}},
                {{cx - hx, cy + hy, cz + hz}, {cx + hx, cy + hy, cz + hz}, {cx + hx, cy + hy, cz - hz}, {cx - hx, cy + hy, cz - hz}, {0, 1, 0}},
                {{cx - hx, cy - hy, cz - hz}, {cx + hx, cy - hy, cz - hz}, {cx + hx, cy - hy, cz + hz}, {cx - hx, cy - hy, cz + hz}, {0, -1, 0}},
                {{cx + hx, cy - hy, cz + hz}, {cx + hx, cy - hy, cz - hz}, {cx + hx, cy + hy, cz - hz}, {cx + hx, cy + hy, cz + hz}, {1, 0, 0}},
                {{cx - hx, cy - hy, cz - hz}, {cx - hx, cy - hy, cz + hz}, {cx - hx, cy + hy, cz + hz}, {cx - hx, cy + hy, cz - hz}, {-1, 0, 0}}
        };
        for (float[][] f : faces) {
            int base = p.size() / 3;
            for (int k = 0; k < 4; k++) {
                p.add(f[k][0]); p.add(f[k][1]); p.add(f[k][2]);
                n.add(f[4][0]); n.add(f[4][1]); n.add(f[4][2]);
                u.add(k == 1 || k == 2 ? 1f : 0f); u.add(k >= 2 ? 1f : 0f);
                c.add(r); c.add(g); c.add(b);
            }
            idx.add(base); idx.add(base + 1); idx.add(base + 2);
            idx.add(base); idx.add(base + 2); idx.add(base + 3);
        }
    }

    public static void addCone(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                               float cx, float by, float cz, float rad, float h, int segs, float r, float g, float b) {
        int base = p.size() / 3;
        p.add(cx); p.add(by + h); p.add(cz);
        n.add(0f); n.add(1f); n.add(0f);
        u.add(0.5f); u.add(1f);
        c.add(Math.min(1f, r * 1.12f)); c.add(Math.min(1f, g * 1.12f)); c.add(Math.min(1f, b * 1.12f));
        for (int i = 0; i < segs; i++) {
            double a = (i / (double) segs) * Math.PI * 2.0;
            float nx = (float) Math.cos(a), nz = (float) Math.sin(a);
            p.add(cx + nx * rad); p.add(by); p.add(cz + nz * rad);
            n.add(nx * 0.85f); n.add(0.52f); n.add(nz * 0.85f);
            u.add(i / (float) segs); u.add(0f);
            c.add(r); c.add(g); c.add(b);
        }
        for (int i = 0; i < segs; i++) {
            int next = (i + 1) % segs;
            idx.add(base); idx.add(base + 1 + next); idx.add(base + 1 + i);
        }
    }

    public static void addDome(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                               float cx, float by, float cz, float rad, float h, int segs, float r, float g, float b) {
        addCone(p, n, u, c, idx, cx, by + h * 0.48f, cz, rad * 0.72f, h * 0.52f, segs, r, g, b);
        int base = p.size() / 3;
        for (int i = 0; i < segs; i++) {
            double a = (i / (double) segs) * Math.PI * 2.0;
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            p.add(cx + ca * rad); p.add(by); p.add(cz + sa * rad);
            n.add(ca); n.add(0.25f); n.add(sa); u.add(0f); u.add(0f); c.add(r * 0.90f); c.add(g * 0.90f); c.add(b * 0.90f);
            p.add(cx + ca * rad * 0.72f); p.add(by + h * 0.48f); p.add(cz + sa * rad * 0.72f);
            n.add(ca * 0.7f); n.add(0.7f); n.add(sa * 0.7f); u.add(1f); u.add(1f); c.add(r); c.add(g); c.add(b);
        }
        for (int i = 0; i < segs; i++) {
            int ni = (i + 1) % segs;
            int a = base + i * 2, b0 = a + 1, d = base + ni * 2, e = d + 1;
            idx.add(a); idx.add(d); idx.add(b0);
            idx.add(b0); idx.add(d); idx.add(e);
        }
    }

    private static float[] norm(float[] v) {
        float l = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return l < 1e-6f ? new float[]{0f, 1f, 0f} : new float[]{v[0] / l, v[1] / l, v[2] / l};
    }

    private static float[] toF(List<Float> l) {
        float[] a = new float[l.size()];
        for (int i = 0; i < l.size(); i++) a[i] = l.get(i);
        return a;
    }

    private static int[] toI(List<Integer> l) {
        int[] a = new int[l.size()];
        for (int i = 0; i < l.size(); i++) a[i] = l.get(i);
        return a;
    }
}
