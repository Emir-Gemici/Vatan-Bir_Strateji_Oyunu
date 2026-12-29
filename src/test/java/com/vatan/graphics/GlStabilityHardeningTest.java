package com.vatan.graphics;

import com.vatan.main.Vatan;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression guards for OpenGL / GLSL stability hardening (T3 / nvlddmkm crash audit).
 */
class GlStabilityHardeningTest {

    @Test
    void waterAndPbrShadersAvoidNegativePowAndZeroNormalizeUb() {
        assertFalse(LivingWorldShaders.WATER_FS.contains("pow(across - spread"),
                "Negative-base pow(across - spread, 2.0) is GLSL UB and can produce NaN");
        assertTrue(LivingWorldShaders.WATER_FS.contains("dd * dd"),
                "Ship wake Gaussian must use multiplication instead of pow(negative, 2.0)");

        Pattern unsafeOneMinusPow = Pattern.compile("pow\\(\\s*1\\.0\\s*-");
        assertFalse(unsafeOneMinusPow.matcher(LivingWorldShaders.PBR_FS).find(),
                "PBR_FS Fresnel/rim pow(1.0 - x, ...) must clamp base with max(0.0, ...)");
        assertFalse(unsafeOneMinusPow.matcher(LivingWorldShaders.WATER_FS).find(),
                "WATER_FS Fresnel pow(1.0 - x, ...) must clamp base with max(0.0, ...)");
        assertFalse(unsafeOneMinusPow.matcher(LivingWorldShaders.SEARCHLIGHT_FS).find(),
                "SEARCHLIGHT_FS pow(1.0 - vDist, ...) must clamp base with max(0.0, ...)");

        assertTrue(LivingWorldShaders.PBR_FS.contains("inversesqrt(max(dot(toL, toL), 1e-6))"),
                "Point-light direction normalization must guard against zero-length vectors");
        assertTrue(PostProcessHdrPass.BRIGHT_EXTRACT_FS.contains("isnan(c)"),
                "Bloom extract pass must sanitize NaN/Inf texels before blurring");
        assertTrue(PostProcessHdrPass.COMPOSITE_FS.contains("isnan(col)"),
                "HDR composite pass must sanitize NaN/Inf texels before tone mapping");
    }

    @Test
    void shaderCacheHashInvalidatesOnDriverVersionChange() {
        String hOld = ShaderProgramCache.hashSources("pbr_rc2", "vs", "fs",
                "NVIDIA GeForce RTX 5080 Laptop GPU|OpenGL 3.3.0 NVIDIA 617.42");
        String hNew = ShaderProgramCache.hashSources("pbr_rc2", "vs", "fs",
                "NVIDIA GeForce RTX 5080 Laptop GPU|OpenGL 3.3.0 NVIDIA 621.47");
        assertNotEquals(hOld, hNew, "Shader binary cache key must change when GL/driver version changes");
    }

    @Test
    void glRendererSourceEnforcesStateHygieneOffThreadNvmlAndFallback() throws Exception {
        String renderer = Files.readString(
                Path.of("src/main/java/com/vatan/graphics/LwjglOffscreenRenderer.java"), StandardCharsets.UTF_8);
        String hdr = Files.readString(
                Path.of("src/main/java/com/vatan/graphics/PostProcessHdrPass.java"), StandardCharsets.UTF_8);
        String refl = Files.readString(
                Path.of("src/main/java/com/vatan/graphics/PlanarReflectionPass.java"), StandardCharsets.UTF_8);
        String mapView = Files.readString(
                Path.of("src/main/java/com/vatan/ui/fx/WarMap3DView.java"), StandardCharsets.UTF_8);

        assertTrue(renderer.contains("actualRenderer + \"|\" + actualGlVersion"),
                "GL renderer must include driver/GL version in shader cache key");
        assertTrue(renderer.contains("NvmlTelemetryBridge.NvmlSample nvml = cachedNvmlSample;"),
                "GL thread must read cached NVML samples instead of calling nvml.dll inline");
        assertTrue(renderer.contains("glGetGraphicsResetStatusARB"),
                "GL renderer must check GL_ARB_robustness reset status when supported");
        assertTrue(renderer.contains("glFenceSync returned 0"),
                "GL renderer must not silently accept a null fence sync handle");
        assertTrue(renderer.contains("glActiveTexture(GL_TEXTURE0)"),
                "GL renderer must reset active texture unit before uploads");
        assertTrue(hdr.contains("glActiveTexture(GL_TEXTURE0)"),
                "PostProcessHdrPass must reset active texture unit before creating FBO textures");
        assertTrue(refl.contains("GL_TEXTURE0"),
                "PlanarReflectionPass must reset active texture unit before creating FBO textures");
        assertTrue(mapView.contains("glActive && glBackend != null && !glBackend.isInitialized()"),
                "WarMap3DView must automatically fall back to JavaFX 3D if GL backend stops");
    }

    @Test
    void overlayDetectionAndWarningDoNotThrowOrMutateDirtyOpts() {
        String prev = System.getProperty("prism.dirtyopts");
        try {
            System.clearProperty("prism.dirtyopts");
            List<String> overlays = Vatan.detectActiveOverlays();
            assertNotNull(overlays);
            assertDoesNotThrow(() -> Vatan.logOverlayWarningIfPresent(List.of("NVIDIA Overlay", "RTSS")));
            assertNull(System.getProperty("prism.dirtyopts"),
                    "Logging overlay warnings must not mutate prism.dirtyopts directly");
        } finally {
            if (prev == null) {
                System.clearProperty("prism.dirtyopts");
            } else {
                System.setProperty("prism.dirtyopts", prev);
            }
        }
    }
}
