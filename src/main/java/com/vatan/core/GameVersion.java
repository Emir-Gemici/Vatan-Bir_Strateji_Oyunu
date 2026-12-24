package com.vatan.core;

public final class GameVersion {
    public static final String VERSION = "6.0.0";
    public static final String STAGE = "Definitive Edition";

    private GameVersion() {
    }

    public static String bannerTitle() {
        return "VATAN: Tarihsel Strateji Simülasyonu (v" + VERSION + " — " + STAGE + ")";
    }
}
