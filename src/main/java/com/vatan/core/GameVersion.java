package com.vatan.core;

import com.vatan.ui.UiI18n;

import java.io.InputStream;
import java.util.Properties;

/**
 * Single source of truth for VATAN build identity, read once from
 * {@code META-INF/vatan-build.properties} stamped by Maven / {@code package-windows.ps1}.
 */
public final class GameVersion {
    public static final String VERSION = loadProp("build.version", "7.0.0");
    public static final String CHANNEL = loadProp("build.channel", "M4");
    public static final String PROFILE = loadProp("build.profile", "Full");
    public static final String GIT_SHA = loadProp("build.git.sha", "local");
    public static final boolean DEMO_BUILD = Boolean.parseBoolean(loadProp("demo.build", "false"));
    public static final String STAGE = CHANNEL.isBlank() ? "M4" : CHANNEL;

    private static Properties cachedProps;

    private GameVersion() {
    }

    private static synchronized String loadProp(String key, String fallback) {
        if (cachedProps == null) {
            cachedProps = new Properties();
            try (InputStream is = GameVersion.class.getResourceAsStream("/META-INF/vatan-build.properties")) {
                if (is != null) {
                    cachedProps.load(is);
                }
            } catch (Exception ignored) {
                // Fall back to safe built-in defaults.
            }
        }
        String v = cachedProps.getProperty(key);
        return (v == null || v.isBlank() || v.startsWith("${")) ? fallback : v.trim();
    }

    public static String version() {
        return VERSION;
    }

    public static String channel() {
        return CHANNEL;
    }

    public static String profile() {
        return PROFILE;
    }

    public static String gitSha() {
        return GIT_SHA;
    }

    public static boolean isDemoBuild() {
        return DEMO_BUILD;
    }

    public static String displayTag() {
        StringBuilder sb = new StringBuilder("v").append(VERSION);
        if (!CHANNEL.isBlank()) {
            sb.append('-').append(CHANNEL);
        }
        if (DEMO_BUILD) {
            sb.append(" • Demo");
        } else if ("CommercialClean".equalsIgnoreCase(PROFILE)) {
            sb.append(" • Commercial-Clean");
        }
        return sb.toString();
    }

    public static String bannerTitle() {
        return bannerTitle(UiI18n.isEnglish());
    }

    public static String bannerTitle(boolean english) {
        String subtitle = english ? "Historical Strategy Simulation" : "Tarihsel Strateji Simülasyonu";
        return "VATAN: " + subtitle + " (" + displayTag() + ")";
    }
}
