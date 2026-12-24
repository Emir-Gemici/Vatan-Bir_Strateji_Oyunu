package com.vatan.ui.model;

import java.util.Locale;

public enum EraTheme {
    OTTOMAN_GOLDEN(
            "OTTOMAN_GOLDEN",
            "theme-ottoman-golden",
            "#d4a843",
            "#f3d98f",
            "#1b1510",
            "#193b52",
            "#c5a066",
            "#4f6b3a",
            "#7a5c3a",
            "#e8dcc4",
            "#ffdd88",
            ParticleKind.GOLD_DUST
    ),
    YILDIZ_PALACE(
            "YILDIZ_PALACE",
            "theme-yildiz-palace",
            "#c89b54",
            "#e6c48a",
            "#12151f",
            "#132c45",
            "#b9a585",
            "#3c5646",
            "#5a4d3f",
            "#dcd6cc",
            "#f5c26b",
            ParticleKind.GOLD_DUST
    ),
    ENVER_WAR(
            "ENVER_WAR",
            "theme-enver-war",
            "#d95b43",
            "#f2b880",
            "#181111",
            "#132535",
            "#b79a78",
            "#4d5336",
            "#6b4735",
            "#e0d3c3",
            "#ff8a4c",
            ParticleKind.EMBERS
    ),
    INDEPENDENCE_EAST(
            "INDEPENDENCE_EAST",
            "theme-independence-east",
            "#5fa8d3",
            "#b8e1ff",
            "#101720",
            "#16324a",
            "#c2c8cc",
            "#496150",
            "#62686e",
            "#eef4f8",
            "#d4f0ff",
            ParticleKind.SNOW
    ),
    HAKKARI_NIGHT(
            "HAKKARI_NIGHT",
            "theme-hakkari-night",
            "#56c596",
            "#a8e6cf",
            "#0c1412",
            "#0f2228",
            "#42594f",
            "#2a4a3f",
            "#4f5954",
            "#d8ece6",
            "#7bf1a8",
            ParticleKind.SNOW
    );

    public enum ParticleKind {
        GOLD_DUST, EMBERS, SNOW
    }

    private final String id;
    private final String cssClass;
    private final String accentHex;
    private final String highlightHex;
    private final String backgroundHex;
    private final String seaHex;
    private final String lowlandHex;
    private final String highlandHex;
    private final String mountainHex;
    private final String peakHex;
    private final String lightHex;
    private final ParticleKind particleKind;

    EraTheme(
            String id,
            String cssClass,
            String accentHex,
            String highlightHex,
            String backgroundHex,
            String seaHex,
            String lowlandHex,
            String highlandHex,
            String mountainHex,
            String peakHex,
            String lightHex,
            ParticleKind particleKind
    ) {
        this.id = id;
        this.cssClass = cssClass;
        this.accentHex = accentHex;
        this.highlightHex = highlightHex;
        this.backgroundHex = backgroundHex;
        this.seaHex = seaHex;
        this.lowlandHex = lowlandHex;
        this.highlandHex = highlandHex;
        this.mountainHex = mountainHex;
        this.peakHex = peakHex;
        this.lightHex = lightHex;
        this.particleKind = particleKind;
    }

    public static EraTheme fromId(String id) {
        if (id == null || id.isBlank()) {
            return OTTOMAN_GOLDEN;
        }
        for (EraTheme t : values()) {
            if (t.id.equalsIgnoreCase(id.trim())) {
                return t;
            }
        }
        return OTTOMAN_GOLDEN;
    }

    public static EraTheme forChapter(String chapterId) {
        if (chapterId == null) {
            return OTTOMAN_GOLDEN;
        }
        return switch (chapterId.toLowerCase(Locale.ROOT)) {
            case "ch1" -> OTTOMAN_GOLDEN;
            case "ch2" -> YILDIZ_PALACE;
            case "ch3" -> ENVER_WAR;
            case "ch4" -> INDEPENDENCE_EAST;
            case "ch5" -> HAKKARI_NIGHT;
            default -> OTTOMAN_GOLDEN;
        };
    }

    public String getId() { return id; }
    public String getCssClass() { return cssClass; }
    public String getAccentHex() { return accentHex; }
    public String getHighlightHex() { return highlightHex; }
    public String getBackgroundHex() { return backgroundHex; }
    public String getSeaHex() { return seaHex; }
    public String getLowlandHex() { return lowlandHex; }
    public String getHighlandHex() { return highlandHex; }
    public String getMountainHex() { return mountainHex; }
    public String getPeakHex() { return peakHex; }
    public String getLightHex() { return lightHex; }
    public ParticleKind getParticleKind() { return particleKind; }
}
