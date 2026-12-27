package com.vatan.ui.fx;

import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.GraphicsSettings;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PresentationStartupTest {
    @Test void respectsUserPreferenceAndExplicitQualityChange() {
        var high = GraphicsSettings.fromProfile(GraphicsQuality.HIGH, null, null, "");
        var ultra = GraphicsSettings.fromProfile(GraphicsQuality.ULTRA, null, null, "");
        assertTrue(PresentationStartup.vsync(high, new String[0], false));
        assertFalse(PresentationStartup.vsync(ultra, new String[0], false));
        assertFalse(PresentationStartup.vsync(high, new String[]{"--quality=ULTRA"}, false));
        assertTrue(PresentationStartup.vsync(ultra, new String[]{"--quality=HIGH"}, false));
    }

    @Test void onlyExplicitlyPacedDeveloperBenchmarksOverrideThePlayer() {
        var high = GraphicsSettings.fromProfile(GraphicsQuality.HIGH, null, null, "");
        String[] run = {"--fps-limit=60", "--go-bench=result.json"};
        assertTrue(PresentationStartup.vsync(high, run, false));
        assertFalse(PresentationStartup.vsync(high, run, true));
        assertTrue(PresentationStartup.vsync(high, new String[]{run[0]}, true));
        assertTrue(PresentationStartup.vsync(high, new String[]{run[1], "--fps-limit=none"}, true));
    }
}
