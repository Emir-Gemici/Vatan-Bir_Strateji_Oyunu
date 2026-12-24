package com.vatan.platform;

import com.vatan.profile.Achievement;

/**
 * Platform entegrasyon soyutlaması (Steam / GOG / çevrimdışı masaüstü).
 * Çekirdek oyun kodu hiçbir yerel SDK'ya doğrudan bağımlı değildir.
 */
public interface PlatformBridge {
    /** @return Platform bağlantısı etkinleştirildiyse {@code true}, çevrimdışı yedek modda {@code false}. */
    boolean initialize();

    /** @return Etkin platform adı (örn. "Steam", "Offline"). */
    String platformName();

    /** @return Başarım başarıyla platforma iletildiyse {@code true}. */
    boolean unlockAchievement(Achievement achievement);

    /** Bulut kaydı senkronizasyonunu tetikler (desteklenmiyorsa sessiz no-op). */
    void syncCloudSave(String relativePath);

    /** Platform kaynaklarını güvenle serbest bırakır. */
    void shutdown();
}
