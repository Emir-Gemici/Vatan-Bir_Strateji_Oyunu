package com.vatan.platform;

import com.vatan.profile.Achievement;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Steamworks entegrasyonu için güvenli köprü sınıfı.
 * Native {@code steamworks4j} veya {@code steam_appid.txt} mevcut olmadığında
 * çökmeden çevrimdışı yedek moda düşer ve kazanılan nişanları yerel bellekte izler.
 */
public final class SteamPlatformBridge implements PlatformBridge {
    private volatile boolean initialized = false;
    private volatile boolean steamActive = false;
    private final Set<String> syncedAchievements = Collections.synchronizedSet(new LinkedHashSet<>());

    public static String toSteamApiId(Achievement achievement) {
        if (achievement == null) return "";
        return "ACH_" + achievement.name().toUpperCase(Locale.ROOT);
    }

    @Override
    public boolean initialize() {
        if (initialized) return steamActive;
        initialized = true;
        try {
            Path appIdFile = Paths.get("steam_appid.txt");
            boolean hasAppId = Files.exists(appIdFile);
            boolean hasSdk = isClassPresent("com.codedisaster.steamworks.SteamAPI");
            steamActive = hasAppId && hasSdk;
        } catch (Exception ignored) {
            steamActive = false;
        }
        return steamActive;
    }

    private static boolean isClassPresent(String fqcn) {
        try {
            Class.forName(fqcn, false, SteamPlatformBridge.class.getClassLoader());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public String platformName() {
        return steamActive ? "Steam" : "Offline";
    }

    @Override
    public boolean unlockAchievement(Achievement achievement) {
        if (achievement == null) return false;
        String apiId = toSteamApiId(achievement);
        syncedAchievements.add(apiId);
        // Native steamworks4j aktif olduğunda SteamUserStats.setAchievement(apiId) çağrısı buraya bağlanır.
        return false;
    }

    @Override
    public void syncCloudSave(String relativePath) {
        // Steam Cloud RemoteStorage bağlandığında yerel ~/.vatan/saves dizini senkronize edilir.
    }

    public Set<String> getRecordedAchievementIds() {
        synchronized (syncedAchievements) {
            return new LinkedHashSet<>(syncedAchievements);
        }
    }

    @Override
    public void shutdown() {
        initialized = false;
        steamActive = false;
    }
}
