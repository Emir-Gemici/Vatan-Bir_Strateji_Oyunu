package com.vatan.graphics;

import com.vatan.gpu.GpuAdapterInfo;
import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.GraphicsSettings;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GraphicsEngineCoreTest {

    @Test
    void sixGraphicsProfilesHaveMonotonicQualityAndBackwardCompat() {
        assertEquals(6, GraphicsQuality.values().length);
        assertEquals(GraphicsQuality.LOW, GraphicsQuality.fromString("LOW"));
        assertEquals(GraphicsQuality.MEDIUM, GraphicsQuality.fromString("ORTA"));
        assertEquals(GraphicsQuality.HIGH, GraphicsQuality.fromString("HIGH"));
        assertEquals(GraphicsQuality.POTATO, GraphicsQuality.fromString("potato"));
        assertEquals(GraphicsQuality.ULTRA, GraphicsQuality.fromString("ULTRA"));
        assertEquals(GraphicsQuality.CINEMATIC, GraphicsQuality.fromString("Sinematik"));

        assertTrue(GraphicsQuality.POTATO.getShadowResolution() < GraphicsQuality.LOW.getShadowResolution());
        assertTrue(GraphicsQuality.LOW.getFoliageTrees() < GraphicsQuality.MEDIUM.getFoliageTrees());
        assertTrue(GraphicsQuality.MEDIUM.getFoliageTrees() < GraphicsQuality.HIGH.getFoliageTrees());
        assertTrue(GraphicsQuality.HIGH.getFoliageTrees() < GraphicsQuality.ULTRA.getFoliageTrees());
        assertTrue(GraphicsQuality.ULTRA.getShadowResolution() < GraphicsQuality.CINEMATIC.getShadowResolution());
        assertTrue(GraphicsQuality.CINEMATIC.isBloomEnabled());
    }

    @Test
    void hardwareRecommendationPicksUltraForRtx5080() {
        GpuAdapterInfo rtx = new GpuAdapterInfo("vk:10de:1:0", "NVIDIA GeForce RTX 5080 Laptop GPU",
                "NVIDIA", GpuAdapterInfo.AdapterKind.DISCRETE, 16303, "621.47", "", false);
        assertEquals(GraphicsQuality.ULTRA, GraphicsSettings.recommendForHardware(List.of(rtx)));

        GpuAdapterInfo mid = new GpuAdapterInfo("vk:10de:2:0", "RTX 4050",
                "NVIDIA", GpuAdapterInfo.AdapterKind.DISCRETE, 6144, "560", "", false);
        assertEquals(GraphicsQuality.HIGH, GraphicsSettings.recommendForHardware(List.of(mid)));

        GpuAdapterInfo igpu = new GpuAdapterInfo("vk:8086:3:0", "Intel(R) Graphics",
                "Intel", GpuAdapterInfo.AdapterKind.INTEGRATED, 0, "32", "", true);
        assertEquals(GraphicsQuality.MEDIUM, GraphicsSettings.recommendForHardware(List.of(igpu)));
    }

    @Test
    void frustumCullerAcceptsVisibleAndRejectsBehindCamera() {
        FrustumCuller culler = new FrustumCuller();
        // Simple identity ortho projection [-1..1]^3
        float[] id = {
                1, 0, 0, 0,
                0, 1, 0, 0,
                0, 0, 1, 0,
                0, 0, 0, 1
        };
        culler.extractFromColumnMajorVp(id);
        assertTrue(culler.intersectsAabb(-0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f));
        assertFalse(culler.intersectsAabb(2.0f, -0.5f, -0.5f, 3.0f, 0.5f, 0.5f));
        assertFalse(culler.intersectsAabb(-0.5f, -0.5f, -5.0f, 0.5f, 0.5f, -2.0f));
    }

    @Test
    void gpuResourceRegistryDisposesEveryTrackedHandleOnce() {
        GpuResourceRegistry reg = new GpuResourceRegistry();
        reg.trackVao(1);
        reg.trackBuffer(2);
        reg.trackBuffer(3);
        reg.trackTexture(4);
        reg.trackFramebuffer(5);
        reg.trackRenderbuffer(6);
        reg.trackProgram(7);
        assertEquals(7, reg.activeResourceCount());

        int[] deleted = new int[1];
        reg.disposeAll(
                id -> deleted[0]++, id -> deleted[0]++, id -> deleted[0]++,
                id -> deleted[0]++, id -> deleted[0]++, id -> deleted[0]++
        );
        assertEquals(7, deleted[0]);
        assertEquals(0, reg.activeResourceCount());
    }

    @Test
    void shaderHashIsDeterministicAndSensitiveToSource() {
        String h1 = ShaderProgramCache.hashSources("pbr", "vs1", "fs1", "RTX 5080");
        String h2 = ShaderProgramCache.hashSources("pbr", "vs1", "fs1", "RTX 5080");
        String h3 = ShaderProgramCache.hashSources("pbr", "vs2", "fs1", "RTX 5080");
        assertEquals(h1, h2);
        assertNotEquals(h1, h3);
    }
}
