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
    void climateSkyAndRainUseOrderedSmoothstepEdges() {
        Pattern edges = Pattern.compile("smoothstep\\(\\s*(-?[\\d.]+)\\s*,\\s*(-?[\\d.]+)\\s*,");
        for (String shader : List.of(LivingWorldShaders.PBR_FS, LivingWorldShaders.PARTICLE_VS,
                AtmosphericSkyPass.SKY_FS, PostProcessHdrPass.COMPOSITE_FS)) {
            var calls = edges.matcher(shader);
            while (calls.find()) {
                assertTrue(Double.parseDouble(calls.group(1)) < Double.parseDouble(calls.group(2)),
                        "Undefined GLSL interpolation in " + calls.group());
            }
        }
    }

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
        assertTrue(LivingWorldShaders.SEARCHLIGHT_VS.contains("vWorldPos")
                        && LivingWorldShaders.SEARCHLIGHT_VS.contains("vApex"),
                "SEARCHLIGHT_VS must forward world-space fragment and apex coordinates for terrain occlusion");
        assertTrue(LivingWorldShaders.SEARCHLIGHT_FS.contains("pow(max(hn, 1e-5), 0.90)")
                        && LivingWorldShaders.SEARCHLIGHT_FS.contains("textureLod(uHeightMap,")
                        && LivingWorldShaders.SEARCHLIGHT_FS.contains("uMaxTerrainH"),
                "SEARCHLIGHT_FS must safely decode DEM height from uHeightMap via textureLod without zero/negative pow UB");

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
        assertTrue(renderer.contains("uSearchHeightMap") && renderer.contains("uSearchMaxH"),
                "GL renderer must cache searchlight terrain occlusion uniform locations at init");
        assertTrue(renderer.contains("checkContextResetOrThrow(\"rebuildRenderTargets:glFinish\")"),
                "GL renderer must check context reset immediately after glFinish on target rebuild");
        assertTrue(renderer.contains("if (glCheckFramebufferStatus(GL_FRAMEBUFFER) == GL_FRAMEBUFFER_COMPLETE)"),
                "MSAA FBO handles must only be tracked in targetRegistry after completeness check passes");
        assertTrue(hdr.contains("glActiveTexture(GL_TEXTURE0)"),
                "PostProcessHdrPass must reset active texture unit before creating FBO textures");
        assertTrue(refl.contains("GL_TEXTURE0"),
                "PlanarReflectionPass must reset active texture unit before creating FBO textures");
        assertTrue(mapView.contains("glActive && glBackend != null && !glBackend.isInitialized()"),
                "WarMap3DView must automatically fall back to JavaFX 3D if GL backend stops");

        String ambient = Files.readString(
                Path.of("src/main/java/com/vatan/core/OriginalAmbientAudio.java"), StandardCharsets.UTF_8);
        assertTrue(ambient.contains("prev != Thread.currentThread()") && ambient.contains("prev.join(500L)"),
                "OriginalAmbientAudio.stop must join workerThread outside the class monitor before closing line");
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

    @Test
    void tasklistCsvParserDetectsElevatedOverlaysAndIgnoresUnrelatedProcesses() {
        String csv = String.join("\r\n",
                "\"explorer.exe\",\"1000\",\"Console\",\"1\",\"50,000 K\"",
                "\"rtss.exe\",\"26716\",\"Console\",\"1\",\"12,340 K\"",
                "\"RTSSHooksLoader64.exe\",\"27428\",\"Console\",\"1\",\"5,120 K\"",
                "\"MSIAfterburner.exe\",\"14256\",\"Console\",\"1\",\"28,400 K\"",
                "\"NVIDIA Overlay.exe\",\"30312\",\"Console\",\"1\",\"90,000 K\"",
                "\"IntelGraphicsSoftware.Overlay.exe\",\"24912\",\"Console\",\"1\",\"45,000 K\"",
                "\"OBS64.EXE\",\"9999\",\"Console\",\"1\",\"100,000 K\"",
                "INFO: No tasks are running which match the specified criteria.",
                "\"malformed",
                "\"svchost.exe\",\"800\",\"Services\",\"0\",\"10,000 K\"");
        assertEquals(
                List.of("RTSS", "MSIAfterburner", "NVIDIA Overlay", "IntelGraphicsSoftware.Overlay", "OBS"),
                Vatan.detectOverlaysFromTasklistCsv(csv));
        assertEquals(
                List.of("OBS"),
                Vatan.detectOverlaysFromTasklistCsv("\"obs32.exe\",\"42\",\"Console\",\"1\",\"1 K\""));
        assertTrue(Vatan.detectOverlaysFromTasklistCsv("").isEmpty());
        assertTrue(Vatan.detectOverlaysFromTasklistCsv(null).isEmpty());
    }

    @Test
    void tasklistByteDecoderHandlesRawCp857BytesWithoutDroppingOverlays() {
        // Simulated Turkish Windows OEM/CP857 output: "BİLGİ:" uses 0x98/0x9E non-UTF-8 bytes.
        byte[] cp857Prefix = new byte[]{'B', (byte) 0x98, 'L', 'G', (byte) 0x98, ':', ' ', 'y', 'o', 'k', '\r', '\n'};
        byte[] csvTail = "\"RTSS.exe\",\"1234\",\"Console\",\"1\",\"12.000 K\"\r\n\"NVIDIA Overlay.exe\",\"5678\",\"Console\",\"1\",\"80.000 K\"\r\n"
                .getBytes(StandardCharsets.US_ASCII);
        byte[] combined = new byte[cp857Prefix.length + csvTail.length];
        System.arraycopy(cp857Prefix, 0, combined, 0, cp857Prefix.length);
        System.arraycopy(csvTail, 0, combined, cp857Prefix.length, csvTail.length);

        String decoded = Vatan.decodeTasklistBytes(combined);
        assertFalse(decoded.contains("\uFFFD"), "Lossless single-byte decode must not emit U+FFFD");
        assertEquals(List.of("RTSS", "NVIDIA Overlay"), Vatan.detectOverlaysFromTasklistCsv(decoded));
        assertEquals("", Vatan.decodeTasklistBytes(null));
    }

    @Test
    void ambientAudioStopIsIdempotentAndDoesNotDeadlock() {
        assertDoesNotThrow(() -> {
            com.vatan.core.OriginalAmbientAudio.stop();
            com.vatan.core.OriginalAmbientAudio.stop();
            assertFalse(com.vatan.core.OriginalAmbientAudio.isRunning());
        });
    }

    @Test
    void fxPhaseAlignmentRespectsDeadbandFrequencyMatchAndClamp() {
        long targetNs = 16_666_666L;
        long pulse = 1_000_000_000L;
        long leadTarget = pulse - Math.min(4_500_000L, targetNs / 3L);
        // Inside ±1.5 ms deadband around desired pre-pulse lead: untouched
        assertEquals(leadTarget + 800_000L,
                LwjglOffscreenRenderer.phaseAlignedDeadlineNs(leadTarget + 800_000L, pulse, targetNs, targetNs));
        // Frequency mismatch (> 0.35 ms away from targetNs): untouched
        assertEquals(pulse,
                LwjglOffscreenRenderer.phaseAlignedDeadlineNs(pulse, pulse, targetNs + 1_000_000L, targetNs));
        // Missing or stale pulse: untouched
        assertEquals(pulse, LwjglOffscreenRenderer.phaseAlignedDeadlineNs(pulse, 0L, targetNs, targetNs));
        assertEquals(pulse, LwjglOffscreenRenderer.phaseAlignedDeadlineNs(pulse, pulse - 500_000_000L, targetNs, targetNs));
        // Slightly late vs target phase: pull forward clamped to at most 0.12 ms
        long pulled = LwjglOffscreenRenderer.phaseAlignedDeadlineNs(pulse, pulse, targetNs, targetNs);
        assertEquals(pulse - 120_000L, pulled);
        // Slightly early vs target phase: delay clamped to at most 0.20 ms
        long early = leadTarget - 4_000_000L;
        long delayed = LwjglOffscreenRenderer.phaseAlignedDeadlineNs(early, pulse, targetNs, targetNs);
        assertEquals(early + 200_000L, delayed);
    }
}
