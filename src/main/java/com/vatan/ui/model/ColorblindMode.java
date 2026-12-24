package com.vatan.ui.model;

import java.util.Locale;

/**
 * Renk körlüğüne uygun erişilebilirlik paletleri ve geometrik durum göstergeleri.
 * Yalnızca kırmızı/yeşil renge dayanmak yerine ▲ / ◆ / ▼ simgeleriyle de bilgi verir.
 */
public enum ColorblindMode {
    NONE("Kapalı (Standart)", "Off (Standard)", "", "#4ade80", "#facc15", "#f87171"),
    DEUTERANOPIA("Döteranopi (Kırmızı-Yeşil)", "Deuteranopia (Red-Green)", "cb-deuteranopia", "#38bdf8", "#facc15", "#f97316"),
    PROTANOPIA("Protanopi", "Protanopia", "cb-protanopia", "#60a5fa", "#fde047", "#fb923c"),
    TRITANOPIA("Tritanopi (Mavi-Sarı)", "Tritanopia (Blue-Yellow)", "cb-tritanopia", "#2dd4bf", "#f472b6", "#ef4444"),
    HIGH_CONTRAST("Yüksek Kontrast", "High Contrast", "cb-high-contrast", "#00f5d4", "#ffe600", "#ff3b6b");

    private final String labelTr;
    private final String labelEn;
    private final String cssClass;
    private final String positiveHex;
    private final String neutralHex;
    private final String negativeHex;

    ColorblindMode(String labelTr, String labelEn, String cssClass,
                   String positiveHex, String neutralHex, String negativeHex) {
        this.labelTr = labelTr;
        this.labelEn = labelEn;
        this.cssClass = cssClass;
        this.positiveHex = positiveHex;
        this.neutralHex = neutralHex;
        this.negativeHex = negativeHex;
    }

    public String getLabel(boolean english) { return english ? labelEn : labelTr; }
    public String getCssClass() { return cssClass; }
    public String getPositiveHex() { return positiveHex; }
    public String getNeutralHex() { return neutralHex; }
    public String getNegativeHex() { return negativeHex; }

    public static String deltaSymbol(int delta) {
        if (delta > 0) return "▲";
        if (delta < 0) return "▼";
        return "◆";
    }

    public static ColorblindMode fromString(String value) {
        if (value == null || value.isBlank()) return NONE;
        String norm = value.trim().toUpperCase(Locale.ROOT);
        for (ColorblindMode m : values()) {
            if (m.name().equals(norm)) return m;
        }
        return NONE;
    }
}
