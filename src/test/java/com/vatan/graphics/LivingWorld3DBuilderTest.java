package com.vatan.graphics;

import com.vatan.ui.fx.WarMap3DView;
import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.util.List;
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

    @Test
    void ch5WatchtowersAreGroundedAboveLocalTerrainAndSearchlightsAnchorToTurrets() {
        TerrainGrid grid = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        assertNotNull(grid, "hakkari_dem.bin.gz should load");

        LivingWorldSceneBuilder.SceneData data = LivingWorldSceneBuilder.build(
                "ch5", WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, grid, 900);
        List<LivingWorldSceneBuilder.SearchlightCone> cones = data.searchlights();
        assertEquals(9, cones.size(), "All 9 Ch5 Hakkari outposts should have a watchtower searchlight");
        assertValidMesh(data.searchlightMesh(), "searchlightCone");

        // Verify searchlight cone mesh preserves flat-terrain range constants
        float[] sPos = data.searchlightMesh().pos();
        float maxZ = 0f, minCenterY = Float.MAX_VALUE;
        for (int i = 0; i < sPos.length; i += 3) {
            maxZ = Math.max(maxZ, sPos[i + 2]);
            if (sPos[i + 2] > 1.0f && Math.abs(sPos[i]) > 2.0f) {
                minCenterY = Math.min(minCenterY, sPos[i + 1]);
            }
        }
        assertEquals(LivingWorldSceneBuilder.SEARCHLIGHT_LENGTH, maxZ, 1e-4f);
        assertEquals(LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP, minCenterY, 0.15f);

        int idx = 0;
        for (HistoricalGazetteer.GeoPlace place : HistoricalGazetteer.placesFor(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS).values()) {
            WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, place.key());
            assertNotNull(rc);
            float wx = EraWorldBuilder.worldXFromNx(rc.nx());
            float wz = EraWorldBuilder.worldZFromNz(rc.nz());
            float wy = LivingWorldSceneBuilder.lowestCornerY(grid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, wx, wz, 2.2f, 2.2f);
            boolean isHq = WarMapLayout.isChapterHq("ch5", place.key());
            float scale = isHq ? 0.98f : 0.82f;
            float hw = 2.25f * scale;
            float hd = 1.85f * scale;

            // Both corner watchtowers must rise above their own local terrain (never buried!)
            for (float[] offset : new float[][]{{hw, hd}, {-hw, -hd}}) {
                float tx = wx + offset[0];
                float tz = wz + offset[1];
                float localGround = EraWorldBuilder.worldYAt(grid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                        EraWorldBuilder.nxFromWorldX(tx), EraWorldBuilder.nzFromWorldZ(tz));
                float towerTop = Historical3DAssetBuilder.watchtowerTopY(
                        grid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, tx, tz, wy, scale);
                assertTrue(towerTop >= localGround + 2.25f * scale - 1e-4f,
                        place.key() + " watchtower buried below local ground");
                assertTrue(towerTop >= wy + 2.25f * scale - 1e-4f,
                        place.key() + " watchtower lower than outpost base");
            }

            // SearchlightCone must sit directly on the primary watchtower turret
            float[] mount = Historical3DAssetBuilder.primaryWatchtowerMount(
                    wx, wy, wz, isHq, grid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
            LivingWorldSceneBuilder.SearchlightCone cone = cones.get(idx++);
            assertEquals(mount[0], cone.x(), 1e-4f, place.key() + " searchlight X detached from watchtower");
            assertEquals(mount[1], cone.y(), 1e-4f, place.key() + " searchlight Y detached from watchtower");
            assertEquals(mount[2], cone.z(), 1e-4f, place.key() + " searchlight Z detached from watchtower");

            // Dynamic yaw(t) sweep varies with time and alert speed, and occlusion is monotonic along each ray
            float yawT0 = cone.yawAt(0.0f, 0.0f);
            float yawT1 = cone.yawAt(1.8f, 0.0f);
            float yawAlert = cone.yawAt(1.8f, 1.0f);
            assertNotEquals(yawT0, yawT1, 1e-3f, place.key() + " searchlight yaw should sweep over time");
            assertNotEquals(yawT1, yawAlert, 1e-3f, place.key() + " searchlight sweep should respond to alert level");

            for (float yaw : new float[]{
                    yawT0,
                    yawT1,
                    yawAlert,
                    cone.baseYawRad() - cone.sweepAmpRad(),
                    cone.baseYawRad() + cone.sweepAmpRad()
            }) {
                float[] tip = LivingWorldSceneBuilder.transformSearchlightLocalPoint(
                        cone, yaw, 0f, LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP, LivingWorldSceneBuilder.SEARCHLIGHT_LENGTH);
                float prevOcc = 1.0f;
                boolean occluded = false;
                for (int step = 1; step <= 40; step++) {
                    float frac = step / 40.0f;
                    float px = cone.x() + (tip[0] - cone.x()) * frac;
                    float py = cone.y() + (tip[1] - cone.y()) * frac;
                    float pz = cone.z() + (tip[2] - cone.z()) * frac;
                    float occ = LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                            grid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                            cone.x(), cone.y(), cone.z(), px, py, pz);
                    assertTrue(occ >= 0.0f && occ <= 1.0f && Float.isFinite(occ));
                    if (frac * LivingWorldSceneBuilder.SEARCHLIGHT_LENGTH >= LivingWorldSceneBuilder.SEARCHLIGHT_BLEND_END) {
                        assertTrue(occ <= prevOcc + 1e-3f,
                                place.key() + " searchlight reappeared behind terrain obstacle at frac=" + frac);
                        prevOcc = Math.min(prevOcc, occ);
                        if (occ <= 0.001f) {
                            occluded = true;
                        } else if (occluded) {
                            assertTrue(occ < 0.001f,
                                    place.key() + " searchlight reappeared after full occlusion at frac=" + frac + " occ=" + occ);
                        }
                    }
                }
            }
        }
    }

    @Test
    void searchlightPreservesFullRangeOnFlatTerrainAndClipsAtFirstMountainRidge() {
        int cols = 141, rows = 89;
        double[][] flatHeights = new double[rows][cols];
        double[][] ridgeHeights = new double[rows][cols];
        boolean[][] land = new boolean[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                land[r][c] = true;
                flatHeights[r][c] = 0.08;
                double wx = (c / (double) (cols - 1) - 0.5) * EraWorldBuilder.MAP_W;
                // Steep mountain ridge across wx = [3.5, 5.5], dropping into deep valley at wx >= 7.0
                double ridge = Math.exp(-Math.pow((wx - 4.5) / 1.1, 2.0)) * 0.72;
                ridgeHeights[r][c] = 0.08 + ridge;
            }
        }

        TerrainGrid flatGrid = new TerrainGrid(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, cols, rows, flatHeights, land);
        TerrainGrid ridgeGrid = new TerrainGrid(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, cols, rows, ridgeHeights, land);

        for (boolean isHq : new boolean[]{false, true}) {
            float[] mount = Historical3DAssetBuilder.primaryWatchtowerMount(
                    -2.25f * (isHq ? 0.98f : 0.82f),
                    EraWorldBuilder.worldYAt(flatGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, 0.0, 0.0),
                    -1.85f * (isHq ? 0.98f : 0.82f),
                    isHq, flatGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
            LivingWorldSceneBuilder.SearchlightCone cone = new LivingWorldSceneBuilder.SearchlightCone(
                    mount[0], mount[1], mount[2], (float) (Math.PI * 0.5), 0.4f, 0.5f, 0f);

            // On flat terrain, full 10.5 range preserves occ == 1.0 in every sweep direction
            for (float yaw : new float[]{0f, 1.1f, (float) (Math.PI * 0.5), 2.4f, 4.2f}) {
                float[] endPt = LivingWorldSceneBuilder.transformSearchlightLocalPoint(
                        cone, yaw, 0f, LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP, LivingWorldSceneBuilder.SEARCHLIGHT_LENGTH);
                float occ = LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                        flatGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                        cone.x(), cone.y(), cone.z(), endPt[0], endPt[1], endPt[2]);
                assertEquals(1.0f, occ, 1e-4f, "Flat terrain centerline must preserve full 10.5 range (isHq=" + isHq + ")");
            }
        }

        // On ridge terrain aiming East (+X) from (0, mountY, 0):
        float[] ridgeMount = Historical3DAssetBuilder.primaryWatchtowerMount(
                -2.25f * 0.82f,
                EraWorldBuilder.worldYAt(ridgeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, 0.0, 0.0),
                -1.85f * 0.82f,
                false, ridgeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        LivingWorldSceneBuilder.SearchlightCone eastBeam = new LivingWorldSceneBuilder.SearchlightCone(
                ridgeMount[0], ridgeMount[1], ridgeMount[2], (float) (Math.PI * 0.5), 0f, 0.4f, 0f);

        float[] basePt = LivingWorldSceneBuilder.transformSearchlightLocalPoint(eastBeam, (float) (Math.PI * 0.5), 0f, -0.05f, 0.40f);
        assertEquals(1.0f, LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                ridgeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                eastBeam.x(), eastBeam.y(), eastBeam.z(), basePt[0], basePt[1], basePt[2]), 1e-4f,
                "Lamp base inside turret clearance must stay smoothly lit");

        float[] beforeRidge = LivingWorldSceneBuilder.transformSearchlightLocalPoint(
                eastBeam, (float) (Math.PI * 0.5), 0f, LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP * (2.0f / 10.5f), 2.0f);
        assertEquals(1.0f, LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                ridgeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                eastBeam.x(), eastBeam.y(), eastBeam.z(), beforeRidge[0], beforeRidge[1], beforeRidge[2]), 1e-4f,
                "Beam in front of first ridge should remain visible");

        float[] atRidge = LivingWorldSceneBuilder.transformSearchlightLocalPoint(
                eastBeam, (float) (Math.PI * 0.5), 0f, LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP * (4.5f / 10.5f), 4.5f);
        assertEquals(0.0f, LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                ridgeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                eastBeam.x(), eastBeam.y(), eastBeam.z(), atRidge[0], atRidge[1], atRidge[2]), 1e-4f,
                "Beam hitting mountain ridge must clip to zero");

        float[] behindRidgeValley = LivingWorldSceneBuilder.transformSearchlightLocalPoint(
                eastBeam, (float) (Math.PI * 0.5), 0f, LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP * (8.5f / 10.5f), 8.5f);
        assertEquals(0.0f, LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                ridgeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                eastBeam.x(), eastBeam.y(), eastBeam.z(), behindRidgeValley[0], behindRidgeValley[1], behindRidgeValley[2]), 1e-4f,
                "Beam must NOT reappear in open valley behind mountain ridge");
    }

    private static void assertValidMesh(EraWorldBuilder.MeshCpuData m, String label) {
        assertTrue(m.vertexCount() > 3, label + " must have vertices");
        assertTrue(m.triangleCount() > 0, label + " must have triangles");
        for (float v : m.pos()) assertTrue(Float.isFinite(v), label + " NaN/Inf pos");
        for (float v : m.nrm()) assertTrue(Float.isFinite(v), label + " NaN/Inf nrm");
        for (int ix : m.idx()) assertTrue(ix >= 0 && ix < m.vertexCount(), label + " invalid index " + ix);
    }
}
