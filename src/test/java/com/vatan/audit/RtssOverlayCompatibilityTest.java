package com.vatan.audit;

import com.vatan.main.Vatan;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies smart opt-in / auto-detected MSI Afterburner / RTSS overlay compatibility.
 */
class RtssOverlayCompatibilityTest {

    @Test
    void doesNotForceDirtyOptsFalseWhenDisabledAndSetsItWhenRequested() {
        String prev = System.getProperty("prism.dirtyopts");
        try {
            System.clearProperty("prism.dirtyopts");
            Vatan.configureOverlayCompatibilityProperties(false);
            assertNull(System.getProperty("prism.dirtyopts"),
                    "Normal mode without RTSS must keep Prism dirtyopts default for iGPU performance");

            Vatan.configureOverlayCompatibilityProperties(true);
            assertEquals("false", System.getProperty("prism.dirtyopts"));

            System.setProperty("prism.dirtyopts", "true");
            Vatan.configureOverlayCompatibilityProperties(true);
            assertEquals("true", System.getProperty("prism.dirtyopts"),
                    "Explicit user override must be preserved");
        } finally {
            if (prev == null) {
                System.clearProperty("prism.dirtyopts");
            } else {
                System.setProperty("prism.dirtyopts", prev);
            }
        }
    }

    @Test
    void windowsPackagerDoesNotUnconditionallyForceFullFramePresent() throws Exception {
        String ps1 = Files.readString(Path.of("scripts/package-windows.ps1"), StandardCharsets.UTF_8);
        assertFalse(ps1.contains("-Dprism.dirtyopts=false"),
                "Packager must rely on smart RTSS auto-detect / user setting instead of penalizing all Intel users");
    }
}
