package com.vatan.core;

public final class GameVersion {
    public static final String VERSION = "4.1.0";

    private GameVersion() {
    }

    public static String bannerTitle() {
        return "VATAN: Tarihsel Strateji Simülasyonu (v" + VERSION + ")";
    }
}
