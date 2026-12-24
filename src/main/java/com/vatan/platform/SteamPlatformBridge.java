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
 * Native {@code steamworks4j} ve {@code steam_appid.txt} yoksa asla sahte başarı döndürmez.
 */
public final class SteamPlatformBridge implements PlatformBridge {
    private volatile boolean initialized = false;
    private volatile boolean steamActive = false;
    private volatile String statusDetail = "Offline — Steamworks SDK not bundled";
    private volatile Object steamUserStats = null;
    private volatile Object steamRemoteStorage = null;
    private final Set<String> pendingAchievements = Collections.synchronizedSet(new LinkedHashSet<>());
    private final Set<String> syncedAchievements = Collections.synchronizedSet(new LinkedHashSet<>());

    public static String toSteamApiId(Achievement achievement) {
        if (achievement == null) return "";
        return "ACH_" + achievement.name().toUpperCase(Locale.ROOT);
    }

    public String getStatusDetail() {
        return statusDetail;
    }

    @Override
    public synchronized boolean initialize() {
        if (initialized) return steamActive;
        initialized = true;
        try {
            Path appIdFile = Paths.get("steam_appid.txt");
            if (!Files.exists(appIdFile)) {
                steamActive = false;
                statusDetail = "Offline — steam_appid.txt absent";
                return false;
            }
            Class<?> apiClass = Class.forName("com.codedisaster.steamworks.SteamAPI", false,
                    SteamPlatformBridge.class.getClassLoader());
            Method initMethod = apiClass.getMethod("init");
            boolean ok = Boolean.TRUE.equals(initMethod.invoke(null));
            steamActive = ok;
            statusDetail = ok ? "Steam API initialized (Stats/Cloud unbound)" : "Offline — SteamAPI.init() returned false";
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
        if (!steamActive || steamUserStats == null) {
            pendingAchievements.add(apiId);
            return false;
        }
        try {
            Method setAch = steamUserStats.getClass().getMethod("setAchievement", String.class);
            Method store = steamUserStats.getClass().getMethod("storeStats");
            boolean setOk = Boolean.TRUE.equals(setAch.invoke(steamUserStats, apiId))
                    && Boolean.TRUE.equals(store.invoke(steamUserStats));
            if (setOk) {
                syncedAchievements.add(apiId);
                pendingAchievements.remove(apiId);
            } else {
                pendingAchievements.add(apiId);
            }
            return setOk;
        } catch (Throwable ignored) {
            pendingAchievements.add(apiId);
            return false;
        }
    }

    @Override
    public void syncCloudSave(String relativePath) {
        if (!steamActive || steamRemoteStorage == null || relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            Path rel = Paths.get(relativePath);
            if (rel.isAbsolute()) return;
            Path base = Paths.get(System.getProperty("user.home"), ".vatan", "saves").normalize();
            Path p = base.resolve(rel).normalize();
            if (!p.startsWith(base) || !Files.isRegularFile(p) || Files.isSymbolicLink(p)) return;
            byte[] bytes = Files.readAllBytes(p);
            ByteBuffer direct = ByteBuffer.allocateDirect(bytes.length).put(bytes).flip();
            Method fileWrite = steamRemoteStorage.getClass().getMethod("fileWrite", String.class, ByteBuffer.class);
            fileWrite.invoke(steamRemoteStorage, relativePath, direct);
        } catch (Throwable ignored) { }
    }

    public Set<String> getRecordedAchievementIds() {
        Set<String> all = new LinkedHashSet<>();
        synchronized (pendingAchievements) { all.addAll(pendingAchievements); }
        synchronized (syncedAchievements) { all.addAll(syncedAchievements); }
        return all;
    }

    @Override
    public synchronized void shutdown() {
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
