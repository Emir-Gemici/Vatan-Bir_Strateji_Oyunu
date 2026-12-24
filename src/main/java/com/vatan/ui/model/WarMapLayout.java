package com.vatan.ui.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class WarMapLayout {
    public enum MapProfile {
        OTTOMAN_GRAND,
        HAKKARI_MOUNTAINS
    }

    /**
     * Normalized 3D map coordinates:
     * nx in [-1.0, 1.0] (West -> East)
     * nz in [-1.0, 1.0] (North -> South)
     */
    public record RegionCoord(double nx, double nz, String displayName, boolean capital) {
    }

    private static final Map<String, RegionCoord> OTTOMAN_COORDS;
    private static final Map<String, RegionCoord> HAKKARI_COORDS;

    static {
        Map<String, RegionCoord> o = new LinkedHashMap<>();
        // Capitals / West / Balkans
        o.put("Istanbul", new RegionCoord(-0.27, -0.27, "İstanbul", true));
        o.put("Edirne", new RegionCoord(-0.41, -0.31, "Edirne", false));
        o.put("Canakkale", new RegionCoord(-0.37, -0.17, "Çanakkale", false));
        o.put("Selanik", new RegionCoord(-0.58, -0.25, "Selanik", false));
        o.put("Manastır", new RegionCoord(-0.66, -0.34, "Manastır", false));
        o.put("Balkanlar", new RegionCoord(-0.58, -0.45, "Balkanlar", false));
        o.put("Trablusgarp", new RegionCoord(-0.74, 0.56, "Trablusgarp", false));

        // Anatolia
        o.put("Manisa", new RegionCoord(-0.34, -0.02, "Manisa", false));
        o.put("Anadolu", new RegionCoord(-0.08, -0.02, "Anadolu", false));
        o.put("Ankara", new RegionCoord(-0.07, -0.14, "Ankara", false));
        o.put("Konya", new RegionCoord(-0.09, 0.09, "Konya", false));
        o.put("Amasya", new RegionCoord(0.11, -0.22, "Amasya", false));
        o.put("Trabzon", new RegionCoord(0.30, -0.31, "Trabzon", false));
        o.put("Erzurum", new RegionCoord(0.39, -0.18, "Erzurum", false));
        o.put("Sarikamis", new RegionCoord(0.49, -0.23, "Sarıkamış", false));
        o.put("Kars", new RegionCoord(0.56, -0.27, "Kars", false));
        o.put("Batum", new RegionCoord(0.46, -0.36, "Batum", false));
        o.put("Kafkas", new RegionCoord(0.62, -0.42, "Kafkas", false));
        o.put("Van", new RegionCoord(0.52, -0.05, "Van", false));

        // Mediterranean / Levant / Mesopotamia / Arabia
        o.put("Akdeniz", new RegionCoord(-0.18, 0.34, "Akdeniz", false));
        o.put("Kibris", new RegionCoord(-0.01, 0.28, "Kıbrıs", false));
        o.put("Suriye", new RegionCoord(0.24, 0.26, "Suriye", false));
        o.put("Irak", new RegionCoord(0.50, 0.24, "Irak", false));
        o.put("Bagdat", new RegionCoord(0.58, 0.32, "Bağdat", false));
        o.put("Hicaz", new RegionCoord(0.36, 0.63, "Hicaz", false));
        o.put("Yemen", new RegionCoord(0.56, 0.80, "Yemen", false));
        OTTOMAN_COORDS = Collections.unmodifiableMap(o);

        Map<String, RegionCoord> h = new LinkedHashMap<>();
        h.put("Hakkari", new RegionCoord(-0.12, 0.02, "Hakkari Tugayı", true));
        h.put("Cilo", new RegionCoord(0.22, -0.14, "Cilo Dağları", false));
        h.put("Ikiyaka", new RegionCoord(0.48, -0.02, "İkiyaka Dağları", false));
        h.put("Balkaya", new RegionCoord(0.36, 0.34, "Balkaya Hattı", false));
        h.put("Kato", new RegionCoord(-0.56, -0.08, "Kato Dağı", false));
        h.put("Gabar", new RegionCoord(-0.70, 0.14, "Gabar Geçidi", false));
        h.put("KuzeyIrak", new RegionCoord(-0.04, 0.56, "Kuzey Irak Sınırı", false));
        HAKKARI_COORDS = Collections.unmodifiableMap(h);
    }

    private WarMapLayout() {
    }

    public static MapProfile profileForChapter(String chapterId) {
        return "ch5".equalsIgnoreCase(chapterId) ? MapProfile.HAKKARI_MOUNTAINS : MapProfile.OTTOMAN_GRAND;
    }

    public static Map<String, RegionCoord> coordsFor(MapProfile profile) {
        return profile == MapProfile.HAKKARI_MOUNTAINS ? HAKKARI_COORDS : OTTOMAN_COORDS;
    }

    public static RegionCoord coordFor(MapProfile profile, String regionName) {
        if (regionName == null) {
            return null;
        }
        Map<String, RegionCoord> map = coordsFor(profile);
        if (map.containsKey(regionName)) {
            return map.get(regionName);
        }
        String norm = normalize(regionName);
        for (Map.Entry<String, RegionCoord> e : map.entrySet()) {
            if (normalize(e.getKey()).equals(norm) || normalize(e.getValue().displayName()).equals(norm)) {
                return e.getValue();
            }
        }
        return null;
    }

    public static String capitalFor(String chapterId) {
        if (chapterId == null) return "Istanbul";
        return switch (chapterId.toLowerCase()) {
            case "ch1" -> "Amasya";
            case "ch2", "ch3" -> "Istanbul";
            case "ch4" -> "Erzurum";
            case "ch5" -> "Hakkari";
            default -> "Istanbul";
        };
    }

    public static String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase()
                .replace('ı', 'i')
                .replace('İ', 'i')
                .replace('ş', 's')
                .replace('ğ', 'g')
                .replace('ü', 'u')
                .replace('ö', 'o')
                .replace('ç', 'c')
                .trim();
    }
}
