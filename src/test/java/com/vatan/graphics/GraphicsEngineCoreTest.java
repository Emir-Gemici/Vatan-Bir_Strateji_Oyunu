package com.vatan.graphics;

import com.vatan.gpu.GpuAdapterInfo;
import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.GraphicsSettings;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;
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
        assertFalse(GraphicsQuality.HIGH.isBloomEnabled());
    }

    @Test
    void hdrBloomAndVolumetricRaysAreGatedToUltraAndCinematic() {
        for (GraphicsQuality q : new GraphicsQuality[]{
                GraphicsQuality.POTATO, GraphicsQuality.LOW, GraphicsQuality.MEDIUM, GraphicsQuality.HIGH
        }) {
            assertFalse(LwjglOffscreenRenderer.shouldEnableHdrBloom(q), q + " should skip HDR bloom");
            assertFalse(LwjglOffscreenRenderer.shouldEnableVolumetricRays(q), q + " should skip volumetric rays");
        }
        assertTrue(LwjglOffscreenRenderer.shouldEnableHdrBloom(GraphicsQuality.ULTRA));
        assertTrue(LwjglOffscreenRenderer.shouldEnableVolumetricRays(GraphicsQuality.ULTRA));
        assertTrue(LwjglOffscreenRenderer.shouldEnableHdrBloom(GraphicsQuality.CINEMATIC));
        assertTrue(LwjglOffscreenRenderer.shouldEnableVolumetricRays(GraphicsQuality.CINEMATIC));
        assertFalse(LwjglOffscreenRenderer.shouldEnableHdrBloom(null));
        assertFalse(LwjglOffscreenRenderer.shouldEnableVolumetricRays(null));
    }

    @Test
    void worldLockedShadowAndPlanarReflectionCadencePreserveUltraAndSaveHighWork() {
        // World-locked shadow map: dirty or sun change ALWAYS triggers immediately
        assertTrue(LwjglOffscreenRenderer.shouldUpdateShadowMap(true, false, false, false, 0, GraphicsQuality.HIGH));
        assertTrue(LwjglOffscreenRenderer.shouldUpdateShadowMap(false, false, false, true, 0, GraphicsQuality.HIGH));
        // Static Ch5 (no moving ships): never re-renders once clean
        assertFalse(LwjglOffscreenRenderer.shouldUpdateShadowMap(false, false, false, false, 1000, GraphicsQuality.HIGH));
        assertFalse(LwjglOffscreenRenderer.shouldUpdateShadowMap(false, false, false, false, 1000, GraphicsQuality.ULTRA));
        // Fixed-time deterministic captures never churn after initial render
        assertFalse(LwjglOffscreenRenderer.shouldUpdateShadowMap(false, true, true, false, 1000, GraphicsQuality.ULTRA));
        // Ch1-Ch4 slow naval ships: 15-frame cadence on HIGH, 6-frame cadence on ULTRA/CINEMATIC
        assertFalse(LwjglOffscreenRenderer.shouldUpdateShadowMap(false, true, false, false, 14, GraphicsQuality.HIGH));
        assertTrue(LwjglOffscreenRenderer.shouldUpdateShadowMap(false, true, false, false, 15, GraphicsQuality.HIGH));
        assertFalse(LwjglOffscreenRenderer.shouldUpdateShadowMap(false, true, false, false, 5, GraphicsQuality.ULTRA));
        assertTrue(LwjglOffscreenRenderer.shouldUpdateShadowMap(false, true, false, false, 6, GraphicsQuality.ULTRA));
        assertTrue(LwjglOffscreenRenderer.shouldUpdateShadowMap(false, true, false, false, 6, GraphicsQuality.CINEMATIC));

        // Planar reflection divisor preserves 1/2-res on ULTRA/CINEMATIC and uses 1/3-res on HIGH/MEDIUM
        assertEquals(2, LwjglOffscreenRenderer.reflectionDivisorFor(GraphicsQuality.ULTRA));
        assertEquals(2, LwjglOffscreenRenderer.reflectionDivisorFor(GraphicsQuality.CINEMATIC));
        assertEquals(3, LwjglOffscreenRenderer.reflectionDivisorFor(GraphicsQuality.HIGH));
        assertEquals(3, LwjglOffscreenRenderer.reflectionDivisorFor(GraphicsQuality.MEDIUM));

        // Planar reflection cadence: immediate on invalid/state change; slower when camera stationary
        assertTrue(LwjglOffscreenRenderer.shouldUpdatePlanarReflection(false, false, false, false, 0, GraphicsQuality.HIGH));
        assertTrue(LwjglOffscreenRenderer.shouldUpdatePlanarReflection(true, true, false, false, 0, GraphicsQuality.HIGH));
        assertFalse(LwjglOffscreenRenderer.shouldUpdatePlanarReflection(true, false, true, true, 100, GraphicsQuality.ULTRA));
        assertFalse(LwjglOffscreenRenderer.shouldUpdatePlanarReflection(true, false, true, false, 2, GraphicsQuality.HIGH));
        assertTrue(LwjglOffscreenRenderer.shouldUpdatePlanarReflection(true, false, true, false, 3, GraphicsQuality.HIGH));
        assertTrue(LwjglOffscreenRenderer.shouldUpdatePlanarReflection(true, false, true, false, 2, GraphicsQuality.ULTRA));
        assertFalse(LwjglOffscreenRenderer.shouldUpdatePlanarReflection(true, false, false, false, 7, GraphicsQuality.HIGH));
        assertTrue(LwjglOffscreenRenderer.shouldUpdatePlanarReflection(true, false, false, false, 8, GraphicsQuality.HIGH));
        assertTrue(LwjglOffscreenRenderer.shouldUpdatePlanarReflection(true, false, false, false, 4, GraphicsQuality.ULTRA));
    }

    @Test
    void zeroAllocProjectPointIntoMatchesComputeProjectedPoint() {
        float[] vp = LwjglOffscreenRenderer.buildViewProjection(0f, 1.5f, 0f, 12f, -35f, 52f, 16f / 9f, false);
        double[] expected = LwjglOffscreenRenderer.computeProjectedPoint(vp, 5.0, 2.0, -3.0, 1920.0, 1080.0);
        assertNotNull(expected);
        double[] scratch = new double[2];
        assertTrue(LwjglOffscreenRenderer.projectPointInto(vp, 5.0, 2.0, -3.0, 1920.0, 1080.0, scratch));
        assertEquals(expected[0], scratch[0], 1e-9);
        assertEquals(expected[1], scratch[1], 1e-9);
        assertFalse(LwjglOffscreenRenderer.projectPointInto(vp, 0.0, 0.0, 0.0, 0.0, 1080.0, scratch));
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

    @Test
    void worldZMatchesNorthUpTerrainGridAndForestNeverSpawnsInSea() {
        assertEquals(-EraWorldBuilder.MAP_D * 0.5f, EraWorldBuilder.worldZFromNz(-1.0), 1e-4f);
        assertEquals(EraWorldBuilder.MAP_D * 0.5f, EraWorldBuilder.worldZFromNz(1.0), 1e-4f);
        assertEquals(-0.42, EraWorldBuilder.nzFromWorldZ(EraWorldBuilder.worldZFromNz(-0.42)), 1e-4);

        TerrainGrid grid = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.OTTOMAN_GRAND);
        assertNotNull(grid, "ottoman_dem.bin.gz kaynak dosyasi yuklenebilmeli");

        float[] trees = EraWorldBuilder.buildForestInstances("ch1", WarMapLayout.MapProfile.OTTOMAN_GRAND, grid, 800);
        int placed = trees.length / 4;
        assertTrue(placed >= 500, "En az 500 agac kara uzerine yerlesmeli; yerlesen=" + placed);

        int rows = grid.getRows();
        int cols = grid.getCols();
        for (int i = 0; i < placed; i++) {
            float wx = trees[i * 4];
            float wz = trees[i * 4 + 2];
            double nx = EraWorldBuilder.nxFromWorldX(wx);
            double nz = EraWorldBuilder.nzFromWorldZ(wz);
            int gr = Math.max(0, Math.min(rows - 1, (int) Math.round((nz + 1.0) * 0.5 * (rows - 1))));
            int gc = Math.max(0, Math.min(cols - 1, (int) Math.round((nx + 1.0) * 0.5 * (cols - 1))));
            assertTrue(grid.isLand(gr, gc), "Agac deniz hucresine yerlestirilemez: wx=" + wx + ", wz=" + wz + ", r=" + gr + ", c=" + gc);
        }
    }
}
