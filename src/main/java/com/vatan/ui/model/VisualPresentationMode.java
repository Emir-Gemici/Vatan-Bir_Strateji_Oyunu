package com.vatan.ui.model;

import java.util.Locale;

/**
 * Presentation mode controlling whether Chapter 1 renders in the local-dev
 * "Kabartma Harita Masası" (Relief Table & Illustrated Folio) comparison layout
 * or the primary CLASSIC_3D_A layout. Release and demo builds always stay on
 * CLASSIC_3D_A; Chapters 2–5 always stay on CLASSIC_3D_A.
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
        return effectiveForChapter(chapterId, preferred, false, false);
    }

    public static VisualPresentationMode effectiveForChapter(String chapterId,
                                                             VisualPresentationMode preferred,
                                                             boolean localDevComparisonAllowed,
                                                             boolean demoMode) {
        if (!localDevComparisonAllowed || demoMode) {
            return CLASSIC_3D_A;
        }
        if (!"ch1".equalsIgnoreCase(chapterId == null ? "" : chapterId.trim())) {
            return CLASSIC_3D_A;
        }
        return preferred == RELIEF_TABLE_B ? RELIEF_TABLE_B : CLASSIC_3D_A;
    }

    public static VisualPresentationMode fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return CLASSIC_3D_A;
        }
        String norm = raw.trim().toUpperCase(Locale.ROOT);
        return switch (norm) {
            case "B", "RELIEF", "RELIEF_TABLE", "RELIEF_TABLE_B" -> RELIEF_TABLE_B;
            case "A", "CLASSIC", "CLASSIC_3D_A" -> CLASSIC_3D_A;
            default -> CLASSIC_3D_A;
        };
    }
}
