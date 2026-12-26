package com.vatan.audit;

import com.vatan.graphics.AtmosphericSkyPass;
import com.vatan.graphics.LivingWorldSceneBuilder;
import com.vatan.graphics.LivingWorldShaders;
import com.vatan.graphics.RenderDebugMode;
import com.vatan.graphics.VisualEnvironmentState;
import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Self-contained GA 3D visual regression checks (zero reads from final/kanit/).
 */
class GAVisualRegressionTest {

    @Test
    void neutralClayAndRenderDebugModesAreCoherent() {
        assertTrue(LivingWorldShaders.PBR_FS.contains("uniform int uNeutralClay;"));
        assertTrue(LivingWorldShaders.PBR_FS.contains("uNeutralClay == 1"));
        assertTrue(LivingWorldShaders.PBR_FS.contains("uRenderMode == 1"));
        assertTrue(LivingWorldShaders.WATER_FS.contains("uRenderMode == 1"));
        assertTrue(LivingWorldShaders.WATER_FS.contains("uNeutralClay"));
        assertTrue(LivingWorldShaders.PBR_FS.contains("uGxFeatureMask"));
        assertTrue(LivingWorldShaders.WATER_FS.contains("uGxFeatureMask"));
        assertFalse(LivingWorldShaders.PBR_FS.contains("sin(wp.y * 5.2"),
                "Height-sinus zebra banding must be removed from PBR_FS");
        assertEquals(RenderDebugMode.CLAY, RenderDebugMode.fromString("clay"));
        assertEquals(RenderDebugMode.FINAL, RenderDebugMode.fromString("unknown"));
    }

    @Test
    void visualEnvironmentRngAndAtmosphereRemainIsolatedAndEraTuned() {
        Random r1 = VisualEnvironmentState.createVisualRng(20261226L);
        Random r2 = VisualEnvironmentState.createVisualRng(20261226L);
        assertEquals(r1.nextInt(), r2.nextInt());
        assertEquals(r1.nextDouble(), r2.nextDouble(), 1e-12);

        AtmosphericSkyPass.SkyConfig ch1Day = AtmosphericSkyPass.configForChapter("ch1", 0.0, "");
        AtmosphericSkyPass.SkyConfig ch5Night = AtmosphericSkyPass.configForChapter("ch5", 0.4, "");
        assertEquals(0.0f, ch1Day.starIntensity(), 1e-4f, "Daylight Ch1 must not show starry sky");
        assertTrue(ch5Night.starIntensity() > 0.5f, "Night Ch5 should show stars");
    }

    @Test
    void shipsKeepClearSeparationAndCh5BuildsZeroShips() {
        TerrainGrid grand = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.OTTOMAN_GRAND);
        assertNotNull(grand);
        LivingWorldSceneBuilder.SceneData ch1 = LivingWorldSceneBuilder.build(
                "ch1", WarMapLayout.MapProfile.OTTOMAN_GRAND, grand, 800, 8);
        List<LivingWorldSceneBuilder.ShipActor> ships = ch1.ships();
        assertFalse(ships.isEmpty(), "Ch1 should have coastal fleet actors");
        for (int i = 0; i < ships.size(); i++) {
            for (int j = i + 1; j < ships.size(); j++) {
                double dist = Math.hypot(ships.get(i).baseX() - ships.get(j).baseX(),
                        ships.get(i).baseZ() - ships.get(j).baseZ());
                assertTrue(dist > 4.0, "Ships must not collide or overlap: dist=" + dist);
            }
        }

        TerrainGrid hakkari = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        assertNotNull(hakkari);
        LivingWorldSceneBuilder.SceneData ch5 = LivingWorldSceneBuilder.build(
                "ch5", WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, hakkari, 600, 8);
        assertTrue(ch5.ships().isEmpty(), "Inland Hakkari Ch5 must place 0 ships");
        assertTrue(ch5.architectureMesh().triangleCount() > 400, "Ch5 must build grounded outpost/helipad mesh");
    }
}
