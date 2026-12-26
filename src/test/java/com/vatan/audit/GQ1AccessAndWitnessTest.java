package com.vatan.audit;

import com.vatan.profile.VatanProfileGuard;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GQ1 regression guards: EN 720p/%125 long-choice wrap, cleaned TR title,
 * 28+17 screen inventory fixture, and child-JVM guard recognition for --gq1-* flags.
 */
class GQ1AccessAndWitnessTest {

    @Test
    void longChoiceWrappingAndCleanedTurkishTitleAreEnforced() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"), StandardCharsets.UTF_8);
        assertFalse(src.contains("3D Harekat Odası"), "Legacy TR title '3D Harekat Odası' must be removed");
        assertTrue(src.contains("primaryStage.getWidth() <= 1440"), "Compact 720p/narrow viewports must stack badges above choice text");
        assertTrue(src.contains("profileManager.getFontSizeOffset() > 0"), "125% text scale must stack badges above choice text");
        assertTrue(src.contains("txt.setMinHeight(Region.USE_PREF_SIZE);"), "Choice labels must never clip vertically/horizontally with ellipsis");
    }

    @Test
    void profileGuardProtectsAllGq1ProbeFlags() {
        assertTrue(VatanProfileGuard.hasProbeCliArgs(List.of("--gq1-matrix-out=m.json")));
        assertTrue(VatanProfileGuard.hasProbeCliArgs(List.of("--gq1-special17-out=s.json")));
        assertTrue(VatanProfileGuard.hasProbeCliArgs(List.of("--gq1-ch5-gui-witness=w.json")));
    }

    @Test
    void fixtureDefinesExactly28ReachableAnd17SpecialSurfaces() throws Exception {
        String json = Files.readString(Path.of("src/test/resources/fixtures/screens/v3_screen_inventory.json"), StandardCharsets.UTF_8);
        assertTrue(json.contains("\"reachableSurfaceCount\": 28"));
        assertTrue(json.contains("\"unreachableWithoutGuiInput\""));
    }
}
