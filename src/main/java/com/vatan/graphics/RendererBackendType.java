package com.vatan.graphics;

import java.util.Locale;

/**
 * 3B harita çizim motoru seçimi.
 * Kayıt dosyaları (SaveData/PlayerProfile) bu seçimden tamamen bağımsızdır.
 */
public enum RendererBackendType {
    AUTO("Otomatik (LWJGL OpenGL 3.3 Öncelikli)", "Auto (LWJGL OpenGL 3.3 Preferred)"),
    LWJGL_OPENGL("LWJGL OpenGL 3.3 PBR (Yeni Nesil)", "LWJGL OpenGL 3.3 PBR (Next-Gen)"),
    JAVAFX_COMPAT("JavaFX 3D (Güvenli Uyumluluk)", "JavaFX 3D (Safe Compatibility)");

    private final String labelTr;
    private final String labelEn;

    RendererBackendType(String labelTr, String labelEn) {
        this.labelTr = labelTr;
        this.labelEn = labelEn;
    }

    public String getLabel() { return labelTr; }
    public String getLabel(boolean english) { return english ? labelEn : labelTr; }

    public static RendererBackendType fromString(String value) {
        if (value == null || value.isBlank()) return AUTO;
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "LWJGL", "LWJGL_OPENGL", "OPENGL", "GL" -> LWJGL_OPENGL;
            case "JAVAFX", "JAVAFX_COMPAT", "COMPAT", "FX" -> JAVAFX_COMPAT;
            default -> AUTO;
        };
    }
}
