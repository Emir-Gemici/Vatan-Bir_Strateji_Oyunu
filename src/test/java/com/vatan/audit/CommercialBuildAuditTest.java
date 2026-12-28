package com.vatan.audit;

import com.vatan.core.FeedbackReporter;
import com.vatan.core.KararKaydi;
import com.vatan.core.MuzikKutusu;
import com.vatan.platform.SteamPlatformBridge;
import com.vatan.profile.Achievement;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CommercialBuildAuditTest {

    @Test
    void steamBridgeFallsBackSafelyOfflineAndMapsAllAchievements() {
        SteamPlatformBridge bridge = new SteamPlatformBridge();
        assertDoesNotThrow(bridge::initialize);
        assertEquals("Offline", bridge.platformName());

        for (Achievement a : Achievement.values()) {
            String apiId = SteamPlatformBridge.toSteamApiId(a);
            assertTrue(apiId.startsWith("ACH_"), "Geçersiz Steam başarım kimliği: " + apiId);
            bridge.unlockAchievement(a);
        }
        assertEquals(Achievement.values().length, bridge.getRecordedAchievementIds().size());
        assertDoesNotThrow(() -> bridge.syncCloudSave("saves/slot1.json"));
        assertDoesNotThrow(bridge::shutdown);
    }

    @Test
    void commercialCleanBuildFlagMatchesMp3Presence() {
        if (MuzikKutusu.isCommercialCleanBuild()) {
            assertFalse(MuzikKutusu.kaynakVarMi("music3Komunist.mp3"),
                    "commercial-clean derlemede MP3 dosyaları çıkarılmış olmalıdır");
            assertTrue(MuzikKutusu.isCleanAudioOnly(),
                    "commercial-clean derlemede cleanAudioOnly zorunlu olarak true olmalıdır");
        } else {
            assertFalse(MuzikKutusu.kaynakVarMi("music3Komunist.mp3"), "Emekli müzik pakette kalmamalı");
            assertTrue(MuzikKutusu.kaynakVarMi("Chapter3_01.mp3"), "Standart profilde konuşma eksik");
        }
    }

    @Test
    void feedbackReporterWritesPacingTelemetryAndFlagsOutliers() throws IOException {
        Map<Integer, Long> durations = new LinkedHashMap<>();
        durations.put(1, 3L);
        durations.put(2, 42L);
        durations.put(3, 145L);

        Path out = FeedbackReporter.writeReport(
                "D3DPipeline", "HIGH", "ch1", 3,
                List.of(new KararKaydi(1, "Amasya Divanı", 1, "Tedbir al", "TARIHSEL")),
                "Test raporu", durations);
        try {
            assertTrue(Files.exists(out));
            String content = Files.readString(out, StandardCharsets.UTF_8);
            assertTrue(content.contains("Tur Bazlı Ritim Özeti"));
            assertTrue(content.contains("Tur 1: 3 sn"));
            assertTrue(content.contains("okumadan geçildi"));
            assertTrue(content.contains("Tur 3: 145 sn"));
            assertTrue(content.contains("uzun"));
        } finally {
            Files.deleteIfExists(out);
        }
    }

    @Test
    void steamStoreCapsulesExistWithExactDimensions() throws IOException {
        Map<String, int[]> expected = Map.of(
                "docs/store/capsules/header_capsule_460x215.png", new int[]{460, 215},
                "docs/store/capsules/main_capsule_616x353.png", new int[]{616, 353},
                "docs/store/capsules/small_capsule_231x87.png", new int[]{231, 87},
                "docs/store/capsules/library_hero_1920x620.png", new int[]{1920, 620}
        );
        for (Map.Entry<String, int[]> e : expected.entrySet()) {
            Path p = Path.of(e.getKey());
            assertTrue(Files.exists(p), "Eksik Steam kapsülü: " + p);
            BufferedImage img = ImageIO.read(p.toFile());
            assertNotNull(img, "Okunamayan Steam kapsülü: " + p);
            assertEquals(e.getValue()[0], img.getWidth(), "Genişlik uyuşmazlığı: " + p);
            assertEquals(e.getValue()[1], img.getHeight(), "Yükseklik uyuşmazlığı: " + p);
        }
    }
}
