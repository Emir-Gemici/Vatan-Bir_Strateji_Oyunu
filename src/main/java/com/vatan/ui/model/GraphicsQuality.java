package com.vatan.ui.model;

import java.util.Locale;

/**
 * 3D harekat haritası için 6 kademeli, donanım ve görsel kalite açısından gerçek
 * farklılık üreten grafik profilleri.
 * Eski {@code LOW}/{@code MEDIUM}/{@code HIGH} kayıt değerleriyle tam uyumludur.
 */
public enum GraphicsQuality {
    POTATO("Uyumluluk / Potato", "Compatibility / Potato", 4, 0, 0, 0, 30, 0.70, 0, false, false),
    LOW("Düşük", "Low", 3, 512, 250, 120, 30, 0.85, 0, false, false),
    MEDIUM("Orta", "Medium", 2, 1024, 600, 300, 60, 1.00, 2, true, false),
    HIGH("Yüksek", "High", 1, 2048, 1200, 600, 60, 1.00, 2, true, false),
    ULTRA("Ultra", "Ultra", 1, 2048, 2400, 1200, 120, 1.00, 4, true, false),
    CINEMATIC("Sinematik", "Cinematic", 1, 4096, 3200, 2000, 60, 1.00, 4, true, true);

    private final String labelTr;
    private final String labelEn;
    private final int terrainStride;
    private final int shadowResolution;
    private final int foliageTrees;
    private final int particleCount;
    private final int targetFps;
    private final double renderScale;
    private final int msaaSamples;
    private final boolean showFleet;
    private final boolean bloomEnabled;

    GraphicsQuality(String labelTr, String labelEn, int terrainStride, int shadowResolution,
                    int foliageTrees, int particleCount, int targetFps, double renderScale,
                    int msaaSamples, boolean showFleet, boolean bloomEnabled) {
        this.labelTr = labelTr;
        this.labelEn = labelEn;
        this.terrainStride = terrainStride;
        this.shadowResolution = shadowResolution;
        this.foliageTrees = foliageTrees;
        this.particleCount = particleCount;
        this.targetFps = targetFps;
        this.renderScale = renderScale;
        this.msaaSamples = msaaSamples;
        this.showFleet = showFleet;
        this.bloomEnabled = bloomEnabled;
    }

    public String getLabel() { return labelTr; }
    public String getLabel(boolean english) { return english ? labelEn : labelTr; }
    public int getTerrainStride() { return terrainStride; }
    public int getShadowResolution() { return shadowResolution; }
    public int getFoliageTrees() { return foliageTrees; }
    public int getParticleCount() { return particleCount; }
    public int getTargetFps() { return targetFps; }
    public double getRenderScale() { return renderScale; }
    public int getMsaaSamples() { return msaaSamples; }
    public boolean isShowFleet() { return showFleet; }
    public boolean isBloomEnabled() { return bloomEnabled; }

    public GraphicsQuality next() {
        GraphicsQuality[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }

    public static GraphicsQuality fromString(String value) {
        if (value == null || value.isBlank()) {
            return HIGH;
        }
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "POTATO", "COMPAT", "COMPATIBILITY", "UYUMLULUK" -> POTATO;
            case "LOW", "DUSUK", "DÜŞÜK" -> LOW;
            case "MEDIUM", "ORTA" -> MEDIUM;
            case "ULTRA" -> ULTRA;
            case "CINEMATIC", "SINEMATIK", "SİNEMATİK" -> CINEMATIC;
            default -> HIGH;
        };
    }
}
