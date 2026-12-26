package com.vatan.audit;

import com.vatan.core.DevAccessPolicy;
import com.vatan.graphics.LivingWorldShaders;
import com.vatan.graphics.LwjglOffscreenRenderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Self-contained regression test for GÖREV GO measurement hooks:
 * - Zero dependency on git-excluded final/kanit/ files.
 * - Release profile unconditionally blocks all GO capture/bench CLI hooks.
 * - Default shader path keeps uNeutralClay=0 unchanged.
 */
class GOCaptureAndBenchGateTest {

    @Test
    void releaseProfileBlocksGoCaptureAndBenchFlags() {
        assertFalse(DevAccessPolicy.isDevProbeCliAllowed(true),
                "Release profile must block --load-save/--hide-hud/--neutral-clay/--go-bench/--capture-meta");
        assertTrue(DevAccessPolicy.isDevProbeCliAllowed(false),
                "Dev/non-release profile may run local measurement probes");
    }

    @Test
    void neutralClayShaderUniformDefaultsToZeroNonDestructive() {
        String fs = LivingWorldShaders.PBR_FS;
        assertTrue(fs.contains("uNeutralClay"), "PBR_FS must declare uNeutralClay uniform");
        assertTrue(fs.contains("if (uNeutralClay == 1)"), "Neutral clay must only activate when explicitly set to 1");
    }

    @Test
    void cameraPoseSnapshotAndProjectionAreFinite() {
        float[] vp = LwjglOffscreenRenderer.buildViewProjection(0f, 0f, 0f, 0f, -38f, 62f, 16f / 9f, false);
        assertEquals(16, vp.length);
        for (float v : vp) {
            assertTrue(Float.isFinite(v), "VP matrix element must be finite");
        }
        double[] p = LwjglOffscreenRenderer.computeProjectedPoint(vp, 0, 0, 0, 1920, 1080);
        assertNotNull(p, "Origin must project onto viewport");
        assertEquals(2, p.length);
    }
}
