package com.vatan.ui.model;

import java.util.Locale;

/**
 * Presentation mode controlling whether Chapter 1 renders in the new GB
 * "Kabartma Harita Masası" (Relief Table & Illustrated Folio) layout or the
 * classic GA 3D briefing layout. Chapters 2–5 stay on CLASSIC_3D_A until
 * explicit approval expands B beyond Chapter 1.
 */
public enum VisualPresentationMode {
    RELIEF_TABLE_B("B"),
    CLASSIC_3D_A("A");

    private final String code;

    VisualPresentationMode(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public static VisualPresentationMode effectiveForChapter(String chapterId, VisualPresentationMode preferred) {
        if (!"ch1".equalsIgnoreCase(chapterId == null ? "" : chapterId.trim())) {
            return CLASSIC_3D_A;
        }
        return preferred == null ? RELIEF_TABLE_B : preferred;
    }

    public static VisualPresentationMode fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return RELIEF_TABLE_B;
        }
        String norm = raw.trim().toUpperCase(Locale.ROOT);
        return switch (norm) {
            case "A", "CLASSIC", "CLASSIC_3D_A" -> CLASSIC_3D_A;
            case "B", "RELIEF", "RELIEF_TABLE", "RELIEF_TABLE_B" -> RELIEF_TABLE_B;
            default -> RELIEF_TABLE_B;
        };
    }
}
