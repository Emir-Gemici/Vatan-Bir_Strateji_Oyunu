package com.vatan.ui.model;

import java.text.Normalizer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Gerçek WGS84 koordinatlarını 3D harekat haritası normalize düzlemine (nx, nz in [-1, 1]) projekte eder.
 * nx: -1 = minLon (Batı), +1 = maxLon (Doğu)
 * nz: -1 = maxLat (Kuzey), +1 = minLat (Güney)
 */
public final class WarMapLayout {
    public enum MapProfile {
        OTTOMAN_GRAND,
        HAKKARI_MOUNTAINS
    }

    public record RegionCoord(double nx, double nz, String displayName, HistoricalGazetteer.PlaceRole role) {
        public boolean capital() {
            return role == HistoricalGazetteer.PlaceRole.IMPERIAL_CAPITAL;
        }

        public boolean commandHq() {
            return role == HistoricalGazetteer.PlaceRole.COMMAND_HQ;
        }
    }

    private static final Map<String, RegionCoord> OTTOMAN_COORDS;
    private static final Map<String, RegionCoord> HAKKARI_COORDS;

    static {
        OTTOMAN_COORDS = buildCoords(MapProfile.OTTOMAN_GRAND);
        HAKKARI_COORDS = buildCoords(MapProfile.HAKKARI_MOUNTAINS);
    }

    private static Map<String, RegionCoord> buildCoords(MapProfile profile) {
        double minLon = profile == MapProfile.HAKKARI_MOUNTAINS
                ? DigitalTwinTerrainLoader.HAKKARI_MIN_LON : DigitalTwinTerrainLoader.OTTOMAN_MIN_LON;
        double maxLon = profile == MapProfile.HAKKARI_MOUNTAINS
                ? DigitalTwinTerrainLoader.HAKKARI_MAX_LON : DigitalTwinTerrainLoader.OTTOMAN_MAX_LON;
        double minLat = profile == MapProfile.HAKKARI_MOUNTAINS
                ? DigitalTwinTerrainLoader.HAKKARI_MIN_LAT : DigitalTwinTerrainLoader.OTTOMAN_MIN_LAT;
        double maxLat = profile == MapProfile.HAKKARI_MOUNTAINS
                ? DigitalTwinTerrainLoader.HAKKARI_MAX_LAT : DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT;

        Map<String, RegionCoord> out = new LinkedHashMap<>();
        for (Map.Entry<String, HistoricalGazetteer.GeoPlace> e : HistoricalGazetteer.placesFor(profile).entrySet()) {
            HistoricalGazetteer.GeoPlace p = e.getValue();
            double nx = ((p.lon() - minLon) / (maxLon - minLon)) * 2.0 - 1.0;
            double nz = ((maxLat - p.lat()) / (maxLat - minLat)) * 2.0 - 1.0;
            out.put(e.getKey(), new RegionCoord(nx, nz, p.displayName(), p.role()));
        }
        return Collections.unmodifiableMap(out);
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
        return "ch5".equalsIgnoreCase(chapterId) ? "Ankara" : "Istanbul";
    }

    public static String primaryHqFor(String chapterId) {
        if (chapterId == null) return "Istanbul";
        return switch (chapterId.toLowerCase(Locale.ROOT)) {
            case "ch1" -> "Amasya";
            case "ch2", "ch3" -> "Istanbul";
            case "ch4" -> "Erzurum";
            case "ch5" -> "Hakkari";
            default -> "Istanbul";
        };
    }

    public static boolean isChapterHq(String chapterId, String regionKey) {
        if (chapterId == null || regionKey == null) {
            return false;
        }
        String ch = chapterId.toLowerCase(Locale.ROOT);
        String reg = normalize(regionKey);
        return switch (ch) {
            case "ch1" -> "amasya".equals(reg);
            case "ch4" -> "erzurum".equals(reg) || "ankara".equals(reg);
            case "ch5" -> "hakkari".equals(reg);
            default -> false;
        };
    }

    public static String normalize(String s) {
        if (s == null) return "";
        String pre = s.replace('İ', 'i')
                .replace('I', 'i')
                .replace('ı', 'i')
                .toLowerCase(Locale.ROOT);
        String decomposed = Normalizer.normalize(pre, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(decomposed.length());
        for (int i = 0; i < decomposed.length(); i++) {
            char ch = decomposed.charAt(i);
            if (Character.getType(ch) != Character.NON_SPACING_MARK) {
                sb.append(ch);
            }
        }
        return sb.toString().trim();
    }
}
