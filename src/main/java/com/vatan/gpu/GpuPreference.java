package com.vatan.gpu;

import java.util.Locale;

/**
 * Kullanıcı GPU tercih modu.
 * Öncelik sırası:
 *  1) MANUAL (kullanıcı seçimi ve uyumluysa)
 *  2) AUTO_DGPU / HIGH_PERFORMANCE (uyumlu yüksek performanslı harici GPU)
 *  3) Entegre GPU (POWER_SAVING veya harici GPU yoksa)
 *  4) Güvenli yazılımsal grafik modu
 */
public enum GpuPreference {
    AUTO_DGPU("Otomatik (Harici GPU Öncelikli)", "Auto (Discrete GPU Preferred)"),
    HIGH_PERFORMANCE("Yüksek Performans", "High Performance"),
    POWER_SAVING("Güç Tasarrufu", "Power Saving"),
    MANUAL("Manuel GPU Seçimi", "Manual GPU Selection");

    private final String labelTr;
    private final String labelEn;

    GpuPreference(String labelTr, String labelEn) {
        this.labelTr = labelTr;
        this.labelEn = labelEn;
    }

    public String getLabel(boolean english) {
        return english ? labelEn : labelTr;
    }

    public String getLabel() {
        return labelTr;
    }

    public boolean prefersDiscrete() {
        return this == AUTO_DGPU || this == HIGH_PERFORMANCE;
    }

    public static GpuPreference fromString(String value) {
        if (value == null || value.isBlank()) {
            return AUTO_DGPU;
        }
        String norm = value.trim().toUpperCase(Locale.ROOT);
        return switch (norm) {
            case "HIGH_PERFORMANCE", "HIGH", "PERFORMANCE", "DGPU" -> HIGH_PERFORMANCE;
            case "POWER_SAVING", "LOW_POWER", "INTEGRATED", "IGPU", "SAVING" -> POWER_SAVING;
            case "MANUAL", "CUSTOM" -> MANUAL;
            default -> AUTO_DGPU;
        };
    }
}
