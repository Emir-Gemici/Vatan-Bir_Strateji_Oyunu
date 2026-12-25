package com.vatan.ui;

import com.vatan.profile.ProfileManager;
import com.vatan.ui.model.DisplayPreset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 16:10 (örn. 2560×1600, 1920×1200), 16:9 ve 21:9 ekran ön ayarları, kaplama kırpması ve ölçek testleri.
 */
class DisplayPresetTest {

    @Test
    void sixteenByTenPresetsInclude2560x1600And1920x1200() {
        List<DisplayPreset.ResolutionOption> r1610 = DisplayPreset.filterBy(DisplayPreset.AspectFilter.RATIO_16_10);
        assertTrue(r1610.stream().anyMatch(o -> o.width() == 2560 && o.height() == 1600),
                "2560×1600 (16:10 WQXGA) ön ayarı bulunmalı");
        assertTrue(r1610.stream().anyMatch(o -> o.width() == 1920 && o.height() == 1200),
                "1920×1200 (16:10 WUXGA) ön ayarı bulunmalı");
        assertTrue(r1610.stream().anyMatch(o -> o.width() == 1280 && o.height() == 800),
                "1280×800 (16:10 WXGA) ön ayarı bulunmalı");
        assertEquals("16:10", DisplayPreset.detectAspectLabel(2560, 1600));
        assertEquals("16:10", DisplayPreset.detectAspectLabel(1920, 1200));
        assertEquals("16:9", DisplayPreset.detectAspectLabel(1920, 1080));
        assertEquals("21:9", DisplayPreset.detectAspectLabel(3440, 1440));
    }

    @Test
    void coverViewportPreservesExactAspectRatioFor1610And219() {
        double[] vp1610 = DisplayPreset.computeCoverViewport(1920, 1080, 2560, 1600);
        assertEquals(2560.0 / 1600.0, vp1610[2] / vp1610[3], 1e-3);
        assertTrue(vp1610[0] >= 0 && vp1610[1] >= 0);

        double[] vp219 = DisplayPreset.computeCoverViewport(1920, 1080, 3440, 1440);
        assertEquals(3440.0 / 1440.0, vp219[2] / vp219[3], 1e-3);
        assertTrue(vp219[0] >= 0 && vp219[1] >= 0);
    }

    @Test
    void autoUiScaleScalesMonotonicallyAndClampsSafely() {
        double s720 = DisplayPreset.computeAutoUiScale(1280, 720);
        double s1080 = DisplayPreset.computeAutoUiScale(1920, 1080);
        double s1600 = DisplayPreset.computeAutoUiScale(2560, 1600);
        double s4k = DisplayPreset.computeAutoUiScale(3840, 2160);

        assertTrue(s720 >= 0.90 && s720 < s1080, "720p < 1080p olmalı: " + s720 + " vs " + s1080);
        assertTrue(s1080 < s1600, "1080p < 2560×1600 olmalı: " + s1080 + " vs " + s1600);
        assertTrue(s1600 <= s4k && s4k <= 1.85, "4K sınırı korunmalı: " + s4k);

        assertEquals(1.25, DisplayPreset.resolveUiScale("125%", 1920, 1080), 1e-4);
        assertEquals(s1600, DisplayPreset.resolveUiScale("AUTO", 2560, 1600), 1e-4);
    }

    @Test
    void profileManagerPersistsDisplaySettingsBackwardCompatibly(@TempDir Path tmp) throws Exception {
        Path legacy = tmp.resolve("profile.json");
        Files.writeString(legacy, "{\"language\":\"tr\"}");

        ProfileManager pm = new ProfileManager(legacy);
        assertEquals("AUTO", pm.getDisplayResolution());
        assertEquals("WINDOWED", pm.getWindowMode());
        assertEquals("AUTO", pm.getUiScaleMode());

        pm.setDisplayResolution("2560x1600");
        pm.setWindowMode("BORDERLESS");
        pm.setUiScaleMode("125%");

        ProfileManager reloaded = new ProfileManager(legacy);
        assertEquals("2560x1600", reloaded.getDisplayResolution());
        assertEquals("BORDERLESS", reloaded.getWindowMode());
        assertEquals("125%", reloaded.getUiScaleMode());
    }

    @Test
    void clampModalSizeFits720pAndNeverInflatesCompactDialogs() {
        double[] clampedLarge = DisplayPreset.clampModalSize(880, 680, 1280, 720);
        assertEquals(880.0, clampedLarge[0], 1e-4);
        assertEquals(672.0, clampedLarge[1], 1e-4);

        double[] clampedNarrow = DisplayPreset.clampModalSize(880, 680, 960, 600);
        assertEquals(880.0, clampedNarrow[0], 1e-4);
        assertEquals(552.0, clampedNarrow[1], 1e-4);

        double[] compact = DisplayPreset.clampModalSize(460, 320, 2560, 1600);
        assertEquals(460.0, compact[0], 1e-4);
        assertEquals(320.0, compact[1], 1e-4);
    }

    @Test
    void toggleFullscreenKeyExitsBothFullscreenAndBorderless() {
        assertEquals(DisplayPreset.WindowMode.FULLSCREEN, DisplayPreset.toggleFullscreenKey(DisplayPreset.WindowMode.WINDOWED));
        assertEquals(DisplayPreset.WindowMode.WINDOWED, DisplayPreset.toggleFullscreenKey(DisplayPreset.WindowMode.FULLSCREEN));
        assertEquals(DisplayPreset.WindowMode.WINDOWED, DisplayPreset.toggleFullscreenKey(DisplayPreset.WindowMode.BORDERLESS));
    }

    @Test
    void displayPresetLabelsLocalizeCleanlyInTurkishAndEnglish() {
        String prev = UiI18n.getLanguage();
        try {
            UiI18n.setLanguage("tr");
            assertEquals("Tümü", DisplayPreset.AspectFilter.ALL.getLabel());
            assertEquals("Pencereli", DisplayPreset.WindowMode.WINDOWED.getLabel());
            assertEquals("Otomatik (Ekran Çözünürlüğü)", DisplayPreset.findById("AUTO").toString());
            assertEquals("Bilinmiyor", DisplayPreset.detectAspectLabel(0, 0));

            UiI18n.setLanguage("en");
            assertEquals("All", DisplayPreset.AspectFilter.ALL.getLabel());
            assertEquals("Windowed", DisplayPreset.WindowMode.WINDOWED.getLabel());
            assertEquals("Borderless Fullscreen", DisplayPreset.WindowMode.BORDERLESS.getLabel());
            assertEquals("Fullscreen", DisplayPreset.WindowMode.FULLSCREEN.getLabel());
            assertEquals("Automatic (Native Display)", DisplayPreset.findById("AUTO").toString());
            assertEquals("Unknown", DisplayPreset.detectAspectLabel(0, 0));
        } finally {
            UiI18n.setLanguage(prev);
        }
    }
}
