package com.vatan.platform;

import com.vatan.profile.Achievement;

import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Steamworks entegrasyonu için dürüst ve güvenli yansıma (reflection) köprüsü.
 *
 * <p>Native {@code steamworks4j} ve {@code steam_appid.txt} mevcut olmadığında
 * asla sahte başarı döndürmez; {@link #initialize()} ve {@link #unlockAchievement(Achievement)}
 * {@code false} döndürerek çevrimdışı yerel yedek modda kalır.</p>
 */
public final class SteamPlatformBridge implements PlatformBridge {
    private volatile boolean initialized = false;
    private volatile boolean steamActive = false;
    private volatile String statusDetail = "Offline — Steamworks SDK not bundled";
    private volatile Object steamUserStats = null;
    private volatile Object steamRemoteStorage = null;
    private final Set<String> syncedAchievements = Collections.synchronizedSet(new LinkedHashSet<>());

    public static String toSteamApiId(Achievement achievement) {
        if (achievement == null) return "";
        return "ACH_" + achievement.name().toUpperCase(Locale.ROOT);
    }

    public String getStatusDetail() {
        return statusDetail;
    }

    @Override
    public boolean initialize() {
        if (initialized) return steamActive;
        initialized = true;
        try {
            Path appIdFile = Paths.get("steam_appid.txt");
            boolean hasAppId = Files.exists(appIdFile);
            if (!hasAppId) {
                steamActive = false;
                statusDetail = "Offline — steam_appid.txt absent";
                return false;
            }
            Class<?> apiClass = Class.forName("com.codedisaster.steamworks.SteamAPI", false,
                    SteamPlatformBridge.class.getClassLoader());
            Method initMethod = apiClass.getMethod("init");
            boolean ok = Boolean.TRUE.equals(initMethod.invoke(null));
            steamActive = ok;
            statusDetail = ok ? "Steam Active (steamworks4j)" : "Offline — SteamAPI.init() returned false";
        } catch (ClassNotFoundException e) {
            steamActive = false;
            statusDetail = "Offline — Steamworks SDK (steamworks4j) not bundled";
        } catch (Throwable t) {
            steamActive = false;
            statusDetail = "Offline — " + t.getClass().getSimpleName();
        }
        return steamActive;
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
        if (!steamActive || steamUserStats == null) {
            return false;
        }
        try {
            Method setAch = steamUserStats.getClass().getMethod("setAchievement", String.class);
            Method store = steamUserStats.getClass().getMethod("storeStats");
            boolean setOk = Boolean.TRUE.equals(setAch.invoke(steamUserStats, apiId));
            return setOk && Boolean.TRUE.equals(store.invoke(steamUserStats));
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public void syncCloudSave(String relativePath) {
        if (!steamActive || steamRemoteStorage == null || relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            Path p = Paths.get(System.getProperty("user.home"), ".vatan", "saves", relativePath).normalize();
            Path base = Paths.get(System.getProperty("user.home"), ".vatan", "saves").normalize();
            if (!p.startsWith(base) || !Files.exists(p)) return;
            byte[] bytes = Files.readAllBytes(p);
            ByteBuffer direct = ByteBuffer.allocateDirect(bytes.length).put(bytes).flip();
            Method fileWrite = steamRemoteStorage.getClass().getMethod("fileWrite", String.class, ByteBuffer.class);
            fileWrite.invoke(steamRemoteStorage, relativePath, direct);
        } catch (Throwable ignored) {
            // Safe no-op on offline/SDK error
        }
    }

    public Set<String> getRecordedAchievementIds() {
        synchronized (syncedAchievements) {
            return new LinkedHashSet<>(syncedAchievements);
        }
    }

    @Override
    public void shutdown() {
        if (steamActive) {
            try {
                Class<?> apiClass = Class.forName("com.codedisaster.steamworks.SteamAPI", false,
                        SteamPlatformBridge.class.getClassLoader());
                apiClass.getMethod("shutdown").invoke(null);
            } catch (Throwable ignored) { }
        }
        steamUserStats = null;
        steamRemoteStorage = null;
        initialized = false;
        steamActive = false;
        statusDetail = "Offline — Shutdown";
    }
}
