package com.vatan.audit;

import com.vatan.main.Vatan;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies MSI Afterburner / RTSS overlay compatibility defaults for JavaFX Prism D3D9Ex.
 */
class RtssOverlayCompatibilityTest {

    @Test
    void setsPrismDirtyOptsFalseOnlyWhenUnset() {
        String prev = System.getProperty("prism.dirtyopts");
        try {
            System.clearProperty("prism.dirtyopts");
            Vatan.configureOverlayCompatibilityProperties();
            assertEquals("false", System.getProperty("prism.dirtyopts"));

            System.setProperty("prism.dirtyopts", "true");
            Vatan.configureOverlayCompatibilityProperties();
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
    void windowsPackagerPassesFullFramePresentOption() throws Exception {
        String ps1 = Files.readString(Path.of("scripts/package-windows.ps1"), StandardCharsets.UTF_8);
        assertTrue(ps1.contains("-Dprism.dirtyopts=false"),
                "package-windows.ps1 must set -Dprism.dirtyopts=false for RTSS/Afterburner OSD");
    }
}
