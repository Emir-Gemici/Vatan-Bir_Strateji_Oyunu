package com.vatan.stability;

import com.vatan.graphics.GpuResourceRegistry;
import com.vatan.graphics.RendererBackendType;
import com.vatan.gpu.GpuPreference;
import com.vatan.platform.SteamPlatformBridge;
import com.vatan.profile.Achievement;
import com.vatan.profile.PlayerProfile;
import com.vatan.profile.ProfileManager;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.model.ColorblindMode;
import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.GraphicsSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LongRunStabilityAndLeakTest {

    @TempDir
    Path tempDir;

    @Test
    void repeatedSaveLoadCyclesPreserveIntegrityWithoutLoss() {
        SaveManager sm = new SaveManager(tempDir.resolve("saves"));
        for (int i = 0; i < 40; i++) {
            SaveData d = new SaveData();
            d.setChapterId("ch1");
            d.setChapterTitle("Chapter 1: Şehzade Mustafa");
            d.setCurrentQuestionIndex(i % 15);
            d.setCommandPoints(i % 3);
            d.setScenarioState(new com.vatan.engine.ScenarioState());
            sm.kaydet("cycle", d);
            SaveData loaded = sm.yukle("cycle").orElseThrow();
            assertEquals("ch1", loaded.getChapterId());
            assertEquals(i % 15, loaded.getCurrentQuestionIndex());
        }
    }

    @Test
    void legacyV4AndV5ProfileJsonLoadsCleanlyWithV6Defaults() throws Exception {
        Path p = tempDir.resolve("legacy_profile.json");
        Files.writeString(p, """
                {
                  "completedChapters": ["ch1"],
                  "graphicsQuality": "HIGH",
                  "language": "tr"
                }
                """, StandardCharsets.UTF_8);
        ProfileManager pm = new ProfileManager(p);
        GraphicsSettings gs = pm.getGraphicsSettings();
        assertEquals(GraphicsQuality.HIGH, gs.quality());
        assertEquals(RendererBackendType.AUTO, gs.rendererBackend());
        assertEquals(GpuPreference.AUTO_DGPU, gs.gpuPreference());
        assertEquals(ColorblindMode.NONE, ColorblindMode.fromString(pm.getColorblindMode()));
        assertTrue(pm.getKeyBindings().isEmpty());
    }

    @Test
    void resourceRegistryHandlesRepeatedInitDisposeCyclesWithZeroLeak() {
        GpuResourceRegistry reg = new GpuResourceRegistry();
        int[] freed = {0};
        for (int cycle = 0; cycle < 50; cycle++) {
            reg.trackVao(10 + cycle);
            reg.trackBuffer(20 + cycle);
            reg.trackTexture(30 + cycle);
            reg.trackFramebuffer(40 + cycle);
            reg.trackRenderbuffer(50 + cycle);
            reg.trackProgram(60 + cycle);
            assertEquals(6, reg.activeResourceCount());
            reg.disposeAll(
                    i -> freed[0]++, i -> freed[0]++, i -> freed[0]++,
                    i -> freed[0]++, i -> freed[0]++, i -> freed[0]++
            );
            assertEquals(0, reg.activeResourceCount());
        }
        assertEquals(300, freed[0]);
    }

    @Test
    void steamBridgeIsHonestWhenSdkIsAbsent() {
        SteamPlatformBridge bridge = new SteamPlatformBridge();
        assertFalse(bridge.initialize(), "Must not fake active Steam without SDK + appid");
        assertEquals("Offline", bridge.platformName());
        assertFalse(bridge.unlockAchievement(Achievement.CH1_COMPLETE));
        assertTrue(bridge.getStatusDetail().contains("Offline"));
        assertTrue(bridge.getRecordedAchievementIds().contains("ACH_CH1_COMPLETE"));
        bridge.shutdown();
    }

    @Test
    void graphicsSettingsAndKeyBindingsPersistAcrossRestart() {
        Path p = tempDir.resolve("v6_profile.json");
        ProfileManager pm1 = new ProfileManager(p);
        GraphicsSettings custom = GraphicsSettings.fromProfile(
                GraphicsQuality.ULTRA, RendererBackendType.LWJGL_OPENGL, GpuPreference.AUTO_DGPU, "");
        pm1.saveGraphicsSettings(custom, "DISCRETE");
        pm1.setColorblindMode("DEUTERANOPIA");
        pm1.setKeyBindings(Map.of("CINEMATIC", "V"));

        ProfileManager pm2 = new ProfileManager(p);
        GraphicsSettings loaded = pm2.getGraphicsSettings();
        assertEquals(GraphicsQuality.ULTRA, loaded.quality());
        assertEquals(RendererBackendType.LWJGL_OPENGL, loaded.rendererBackend());
        assertEquals(GpuPreference.AUTO_DGPU, loaded.gpuPreference());
        assertEquals("DEUTERANOPIA", pm2.getColorblindMode());
        assertEquals("V", pm2.getKeyBindings().get("CINEMATIC"));
    }
}
