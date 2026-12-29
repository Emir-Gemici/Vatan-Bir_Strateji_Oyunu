package com.vatan.graphics;

import com.vatan.ui.fx.WarMap3DView;
import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies the real living 3D world pipeline:
 * - Zero floating slab, seamless extended horizon skirt
 * - Asymmetric vertical frustum shift (gameplay sy ≈ 0.41*H vs atlas sy ≈ 0.50*H)
 * - Grounded multi-part era architecture, ships strictly on water (0 in Ch5!),
 *   multi-species forests (cypress, oak, pine, elevation-gated snow spruce),
 *   inland stone bridges, banners, campfires, searchlights & campaign arc.
 */
class LivingWorld3DBuilderTest {

    @Test
    void asymmetricFrustumShiftLiftsHeroToUpperStrip() {
        float[] vpGameplay = LwjglOffscreenRenderer.buildViewProjection(0f, 1.5f, 0f, 0f, -35f, 50f, 16f / 9f, false);
        float[] vpAtlas = LwjglOffscreenRenderer.buildViewProjection(0f, 1.5f, 0f, 0f, -35f, 50f, 16f / 9f, true);

        double[] gPt = LwjglOffscreenRenderer.computeProjectedPoint(vpGameplay, 0.0, 1.5, 0.0, 1920.0, 1080.0);
        double[] aPt = LwjglOffscreenRenderer.computeProjectedPoint(vpAtlas, 0.0, 1.5, 0.0, 1920.0, 1080.0);
        assertNotNull(gPt);
        assertNotNull(aPt);
        assertEquals(0.41 * 1080.0, gPt[1], 12.0, "Gameplay frustum shift should lift target near 41% height");
        assertEquals(0.50 * 1080.0, aPt[1], 4.0, "Atlas frustum should center target at 50% height");
    }

    @Test
    void ottomanChaptersBuildRichArchitectureFleetsCampsBannersAndMultiSpeciesForest() {
        TerrainGrid grid = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.OTTOMAN_GRAND);
        assertNotNull(grid, "ottoman_dem.bin.gz should load");

        for (String ch : new String[]{"ch1", "ch2", "ch3", "ch4"}) {
            LivingWorldSceneBuilder.SceneData data = LivingWorldSceneBuilder.build(
                    ch, WarMapLayout.MapProfile.OTTOMAN_GRAND, grid, 1200);
            assertTrue(data.architectureMesh().triangleCount() > 2500, ch + " should have rich multi-part architecture");
            assertTrue(data.roadMesh().triangleCount() > 150, ch + " should have draped imperial roads");
            assertTrue(data.distantSkirtMesh().triangleCount() > 200, ch + " should have seamless horizon skirt");
            assertFalse(data.ships().isEmpty(), ch + " should include naval fleets on water");
            assertFalse(data.banners().isEmpty(), ch + " should include waving cloth banners");
            assertFalse(data.campfires().isEmpty(), ch + " should include campfires/beacons");
            assertFalse(data.smokeAnchors().isEmpty(), ch + " should include rising hearth/camp smoke anchors");
            assertTrue(data.searchlights().isEmpty(), ch + " should NOT have modern searchlights");

            // Every ship track center must lie strictly over open water!
            for (LivingWorldSceneBuilder.ShipActor s : data.ships()) {
                double nx = EraWorldBuilder.nxFromWorldX(s.baseX());
                double nz = EraWorldBuilder.nzFromWorldZ(s.baseZ());
                assertTrue(grid.sampleHeightNormalized(nx, nz) < 0.02,
                        ch + " ship spawned on land: wx=" + s.baseX() + ", wz=" + s.baseZ());
            }

            // Verify era ship types
            if ("ch1".equals(ch)) {
                assertEquals(Historical3DAssetBuilder.ShipKind.GALLEY, data.ships().get(0).kind());
                assertFalse(data.ships().get(0).hasSmoke(), "Ch1 wooden galleys must NOT emit steam smoke");
            } else if ("ch2".equals(ch) || "ch3".equals(ch)) {
                assertEquals(Historical3DAssetBuilder.ShipKind.IRONCLAD, data.ships().get(0).kind());
                assertTrue(data.ships().get(0).hasSmoke(), ch + " steam ironclads should emit funnel smoke");
            } else {
                assertEquals(Historical3DAssetBuilder.ShipKind.SUPPLY_SHIP, data.ships().get(0).kind());
            }

            // Verify multi-species tree diversity & zero trees in water
            Map<Historical3DAssetBuilder.TreeSpecies, float[]> forest = data.forestInstancesBySpecies();
            assertTrue(forest.size() >= 2, ch + " should have at least 2 distinct tree species");
            int totalPlaced = 0;
            for (float[] inst : forest.values()) {
                totalPlaced += inst.length / 4;
                for (int i = 0; i < inst.length / 4; i++) {
                    double nx = EraWorldBuilder.nxFromWorldX(inst[i * 4]);
                    double nz = EraWorldBuilder.nzFromWorldZ(inst[i * 4 + 2]);
                    assertTrue(grid.sampleHeightNormalized(nx, nz) > 0.02, "Tree spawned in water in " + ch);
                }
            }
            assertTrue(totalPlaced >= 700, ch + " should place dense multi-species forest; got=" + totalPlaced);
        }
    }

    @Test
    void hakkariChapterHasModernKarakolsSearchlightsZeroShipsAndZeroWater() {
        TerrainGrid grid = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        assertNotNull(grid, "hakkari_dem.bin.gz should load");

        LivingWorldSceneBuilder.SceneData data = LivingWorldSceneBuilder.build(
                "ch5", WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, grid, 900);
        assertTrue(data.architectureMesh().triangleCount() > 1500, "Ch5 should have detailed concrete karakols/radars/helipads");
        assertTrue(data.roadMesh().triangleCount() > 100, "Ch5 should have mountain tracks");
        assertTrue(data.ships().isEmpty(), "Landlocked Hakkari MUST have zero ships!");
        assertFalse(data.searchlights().isEmpty(), "Ch5 watchtowers should have sweeping searchlight cones");
        assertFalse(data.campfires().isEmpty(), "Ch5 should have tactical beacon lights");
    }

    @Test
    void allAssetBuildersProduceValidFiniteNonEmptyGeometry() {
        for (Historical3DAssetBuilder.ShipKind sk : Historical3DAssetBuilder.ShipKind.values()) {
            EraWorldBuilder.MeshCpuData m = Historical3DAssetBuilder.buildShipMesh(sk);
            assertValidMesh(m, "ship:" + sk);
        }
        for (Historical3DAssetBuilder.TreeSpecies ts : Historical3DAssetBuilder.TreeSpecies.values()) {
            EraWorldBuilder.MeshCpuData m = Historical3DAssetBuilder.buildTreeSpeciesMesh(
                    ts, new float[]{0.12f, 0.28f, 0.14f}, new float[]{0.22f, 0.42f, 0.18f});
            assertValidMesh(m, "tree:" + ts);
        }
        assertValidMesh(Historical3DAssetBuilder.buildBannerClothMesh(1.3f, 0.7f, 8, 0.8f, 0.15f, 0.15f), "banner");

        TerrainGrid grid = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.OTTOMAN_GRAND);
        EraWorldBuilder.MeshCpuData arc = LivingWorldSceneBuilder.buildCampaignArcMesh(
                "Istanbul", "Amasya", WarMapLayout.MapProfile.OTTOMAN_GRAND, grid);
        assertNotNull(arc);
        assertValidMesh(arc, "campaignArc");
    }

    @Test
    void atmosphericSkyConfigsDifferPerEraWithStarsOnlyAtNight() {
        AtmosphericSkyPass.SkyConfig ch1 = AtmosphericSkyPass.configForChapter("ch1", 0.2, null);
        AtmosphericSkyPass.SkyConfig ch4 = AtmosphericSkyPass.configForChapter("ch4", 0.3, "WINTER");
        AtmosphericSkyPass.SkyConfig ch5 = AtmosphericSkyPass.configForChapter("ch5", 0.4, null);
        assertEquals(0.0f, ch1.moonMode());
        assertEquals(0.0f, ch4.starIntensity());
        assertEquals(1.0f, ch5.moonMode());
        assertTrue(ch5.starIntensity() > 0.7f, "Ch5 Hakkari night sky should render stars");
    }

    @Test
    void ch5FobTentsSitOnGroundedMountainTerracesWithoutTallCanvasColumns() {
        TerrainGrid grid = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        assertNotNull(grid);
        String[][] fobs = {
                {"Hakkari", "5.8", "4.2"},
                {"Yuksekova", "-5.6", "3.6"},
                {"Cukurca", "5.2", "-3.4"}
        };
        for (String[] spec : fobs) {
            WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, spec[0]);
            assertNotNull(rc, spec[0] + " coord missing");
            float cx = EraWorldBuilder.worldXFromNx(rc.nx()) + Float.parseFloat(spec[1]);
            float cz = EraWorldBuilder.worldZFromNz(rc.nz()) + Float.parseFloat(spec[2]);
            float fallbackY = LivingWorldSceneBuilder.lowestCornerY(grid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, cx, cz, 1.8f, 1.8f);
            for (int i = 0; i < 3; i++) {
                float tx = cx + (float) Math.cos(i * 2.1) * 1.45f;
                float tz = cz + (float) Math.sin(i * 2.1) * 1.35f;
                float[] g = Historical3DAssetBuilder.computeFobTentGrounding(grid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, tx, tz, fallbackY);
                float padBottom = g[0];
                float padTop = g[1];
                float wallBottom = g[2];
                float wallTop = g[3];
                float minCornerY = g[4];
                assertTrue(padBottom <= minCornerY - 0.20f, spec[0] + " tent " + i + " pad not grounded below min corner");
                assertTrue(padTop >= wallBottom, spec[0] + " tent " + i + " wall floating above terrace pad");
                assertTrue(wallTop - wallBottom <= 0.46f, spec[0] + " tent " + i + " canvas wall stretched too tall: " + (wallTop - wallBottom));
            }
        }
    }

    @Test
    void bottomOverlayClampAndPitchZoomCouplingWorkCleanly() {
        assertEquals(732.0, WarMap3DView.clampLabelYForBottomOverlay(950.0, 1080.0, 320.0), 0.1);
        assertEquals(62.0, WarMap3DView.clampLabelYForBottomOverlay(-50.0, 1080.0, 320.0), 0.1);
        double pNear = WarMap3DView.coupledPitchForGlDistance(26.0, -45.0);
        double pFar = WarMap3DView.coupledPitchForGlDistance(100.0, -45.0);
        assertTrue(pNear > pFar, "Zoomed-in pitch should be shallower than zoomed-out pitch");
    }

    private static void assertValidMesh(EraWorldBuilder.MeshCpuData m, String label) {
        assertTrue(m.vertexCount() > 3, label + " must have vertices");
        assertTrue(m.triangleCount() > 0, label + " must have triangles");
        for (float v : m.pos()) assertTrue(Float.isFinite(v), label + " NaN/Inf pos");
        for (float v : m.nrm()) assertTrue(Float.isFinite(v), label + " NaN/Inf nrm");
        for (int ix : m.idx()) assertTrue(ix >= 0 && ix < m.vertexCount(), label + " invalid index " + ix);
    }
}
