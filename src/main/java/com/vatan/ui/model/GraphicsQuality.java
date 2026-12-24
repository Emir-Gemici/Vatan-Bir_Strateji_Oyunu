package com.vatan.ui.model;

import java.util.Locale;

/**
 * 3D harekat haritası için kullanıcı tarafından seçilebilir grafik kalite seviyeleri.
 */
public enum GraphicsQuality {
    LOW("Düşük", 3, 0, 30, false),
    MEDIUM("Orta", 2, 18, 45, true),
    HIGH("Yüksek", 1, 40, 60, true);

    private final String label;
    private final int terrainStride;
    private final int particleCount;
    private final int targetFps;
    private final boolean showFleet;

    GraphicsQuality(String label, int terrainStride, int particleCount, int targetFps, boolean showFleet) {
        this.label = label;
        this.terrainStride = terrainStride;
        this.particleCount = particleCount;
        this.targetFps = targetFps;
        this.showFleet = showFleet;
    }

    public String getLabel() { return label; }
    public int getTerrainStride() { return terrainStride; }
    public int getParticleCount() { return particleCount; }
    public int getTargetFps() { return targetFps; }
    public boolean isShowFleet() { return showFleet; }

    public GraphicsQuality next() {
        return switch (this) {
            case LOW -> MEDIUM;
            case MEDIUM -> HIGH;
            case HIGH -> LOW;
        };
    }

    public static GraphicsQuality fromString(String value) {
        if (value == null || value.isBlank()) {
            return HIGH;
        }
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "LOW", "DUSUK", "DÜŞÜK" -> LOW;
            case "MEDIUM", "ORTA" -> MEDIUM;
            default -> HIGH;
        };
    }
}
