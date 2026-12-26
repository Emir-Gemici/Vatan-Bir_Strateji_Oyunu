package com.vatan.graphics;

import java.util.Locale;

/**
 * Same-camera diagnostic & showcase render modes (Ref #3: neutral matte clay vs final split).
 * Production gameplay always runs in {@link #FINAL}.
 */
public enum RenderDebugMode {
    FINAL(0),
    CLAY(1),
    ALBEDO(2),
    LIT(3),
    CLAY_SPLIT(4);

    private final int shaderId;

    RenderDebugMode(int shaderId) {
        this.shaderId = shaderId;
    }

    public int shaderId() {
        return shaderId;
    }

    public boolean isClayCompare() {
        return this == CLAY || this == CLAY_SPLIT;
    }

    public static RenderDebugMode fromString(String raw) {
        if (raw == null || raw.isBlank()) return FINAL;
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "clay", "kil" -> CLAY;
            case "albedo", "color", "base" -> ALBEDO;
            case "lit", "lighting" -> LIT;
            case "split", "clay_split", "clay-split", "compare" -> CLAY_SPLIT;
            default -> FINAL;
        };
    }
}
