package com.vatan.graphics;

import com.vatan.ui.model.WarMapLayout;

/** Visual map policy only. A date never changes an event or its outcome. */
public final class MapSnow {
    private MapSnow() {}

    /** In March and November precipitation is restricted to higher ground. */
    public static String season(String date) {
        if (date == null || date.isBlank()) return null;
        for (String word : WarMapLayout.normalize(date).split("[^a-z]+")) {
            switch (word) {
                case "aralik", "ocak", "subat", "kis", "kisi", "kisin",
                     "december", "january", "february", "winter" -> { return "WINTER"; }
                case "mart", "kasim", "march", "november" -> { return "HIGHLANDS"; }
                default -> { }
            }
        }
        return null;
    }

    public static boolean cold(String season) {
        return "WINTER".equalsIgnoreCase(season) || "HIGHLANDS".equalsIgnoreCase(season);
    }

    // Normalized DEM coordinates. North is -1. JavaFX reverses world Z.
    // The grand map spans 47°N to 13°N. Fade from 36.46°N down to 34.25°N.
    // The regional Hakkari map uses a different elevation scale and no desert tiles.
    public static double coverage(double nx, double nz, double height, boolean hakkari, boolean highOnly) {
        if (Math.abs(nx) > 1 || Math.abs(nz) > 1) return 0;
        double north = hakkari ? 1 : 1 - fade(-0.38, -0.25, nz);
        double line = hakkari ? (highOnly ? 0.34 : 0.20) : (highOnly ? 0.32 : 0.13);
        return north * fade(line, line + 0.14, height);
    }

    private static double fade(double lo, double hi, double x) {
        double t = Math.max(0, Math.min(1, (x - lo) / (hi - lo)));
        return t * t * (3 - 2 * t);
    }

    // Same function in the surface and particle programs. Evaluate after wind displacement.
    static final String GLSL = """
            float snowCoverage(vec2 uv, float h, int era, bool highOnly) {
                if (any(lessThan(uv, vec2(0.0))) || any(greaterThan(uv, vec2(1.0)))) return 0.0;
                float nz = 2.0 * uv.y - 1.0;
                float north = era == 5 ? 1.0 : 1.0 - smoothstep(-0.38, -0.25, nz);
                float line = era == 5 ? (highOnly ? 0.34 : 0.20) : (highOnly ? 0.32 : 0.13);
                return north * smoothstep(line, line + 0.14, h);
            }
            """;
}
