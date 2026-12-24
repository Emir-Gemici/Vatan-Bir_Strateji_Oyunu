package com.vatan.core;

public final class GameVersion {
    public static final String VERSION = "5.2.0";
    public static final String STAGE = "Director's Cut";

    private GameVersion() {
    }

    public static String bannerTitle() {
        return "VATAN: Tarihsel Strateji Simülasyonu (v" + VERSION + " — " + STAGE + ")";
    }
}
