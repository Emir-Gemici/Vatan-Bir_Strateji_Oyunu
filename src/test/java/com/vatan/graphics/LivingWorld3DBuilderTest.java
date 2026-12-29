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

    @Test
    void searchlightEliminatesTower6ResidualAndMatchesR8AcrossAllConeSides() {
        TerrainGrid grid = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        assertNotNull(grid, "hakkari_dem.bin.gz should load");
        LivingWorldSceneBuilder.SceneData data = LivingWorldSceneBuilder.build(
                "ch5", WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, grid, 900);

        // 1. Cone geometry envelope must stay within raymarch span (0.55..10.90)
        float[] sPos = data.searchlightMesh().pos();
        float maxEnvelope = LivingWorldSceneBuilder.SEARCHLIGHT_LENGTH + 0.40f;
        float observedMaxSegLen = 0f;
        for (int i = 0; i < sPos.length; i += 3) {
            float segLen = (float) Math.sqrt(sPos[i] * sPos[i] + sPos[i + 1] * sPos[i + 1] + sPos[i + 2] * sPos[i + 2]);
            observedMaxSegLen = Math.max(observedMaxSegLen, segLen);
        }
        assertTrue(observedMaxSegLen <= maxEnvelope,
                "Searchlight cone envelope exceeds raymarch span: " + observedMaxSegLen + " > " + maxEnvelope);

        // 2. Shader parity & cost guard
        assertEquals(24, LivingWorldSceneBuilder.SEARCHLIGHT_RAY_STEPS);
        assertTrue(LivingWorldSceneBuilder.SEARCHLIGHT_RAY_STEPS <= 32);
        assertTrue(LivingWorldShaders.SEARCHLIGHT_FS.contains("const int STEPS = 24;"));
        assertTrue(LivingWorldShaders.SEARCHLIGHT_FS.contains("textureSize(uHeightMap, 0)"));
        assertTrue(LivingWorldShaders.SEARCHLIGHT_FS.contains("clear > 0.02 && clear < 0.65"));
        assertTrue(LivingWorldShaders.SEARCHLIGHT_FS.contains("0.50"));
        assertTrue(LivingWorldShaders.SEARCHLIGHT_FS.contains("0.40"));

        // 3. Real Hakkari DEM: 9 towers x 201 sweep angles x (centerline + 12 cone edges) on both CPU and 2x RGBA8 R8 mirror
        int rows = grid.getRows(), cols = grid.getCols();
        float maxH = EraWorldBuilder.maxHeightFor(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        double[][] triHeights = buildTriHeights(grid, maxH);
        int sw = cols * 2, sh = rows * 2;
        int[] r8 = buildR8HeightMap(grid, sw, sh);

        int cpuCenterMiss = 0, cpuSideMiss = 0, cpuReapp = 0;
        int r8CenterMiss = 0, r8SideMiss = 0, r8Reapp = 0;
        double cpuMaxRec = 0.0, r8MaxRec = 0.0;
        List<LivingWorldSceneBuilder.SearchlightCone> cones = data.searchlights();
        assertEquals(9, cones.size());
        for (LivingWorldSceneBuilder.SearchlightCone s : cones) {
            for (int j = -100; j <= 100; j++) {
                float theta = (float) (s.baseYawRad() + j * s.sweepAmpRad() / 100.0);
                for (int seg = -1; seg < 12; seg++) {
                    double aRad = seg < 0 ? 0.0 : (seg / 12.0) * Math.PI * 2.0;
                    double obs = 20.0;
                    boolean cpuOccd = false, r8Occd = false;
                    boolean cpuMiss = false, r8Miss = false;
                    boolean cpuBack = false, r8Back = false;
                    double cpuMinOcc = 1.0, r8MinOcc = 1.0;
                    for (int i = 1; i <= 105; i++) {
                        double t = i * 0.10;
                        double f = t / LivingWorldSceneBuilder.SEARCHLIGHT_LENGTH;
                        float lx = seg < 0 ? 0f : (float) (Math.cos(aRad) * LivingWorldSceneBuilder.SEARCHLIGHT_END_RADIUS * f);
                        float ly = seg < 0 ? (float) (LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP * f)
                                : (float) ((LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP
                                        + Math.sin(aRad) * LivingWorldSceneBuilder.SEARCHLIGHT_END_RADIUS * LivingWorldSceneBuilder.SEARCHLIGHT_VERT_RATIO) * f);
                        float[] wp = LivingWorldSceneBuilder.transformSearchlightLocalPoint(s, theta, lx, ly, (float) t);
                        double th = sampleTriTerrain(triHeights, rows, cols, wp[0], wp[2]);
                        float occCpu = LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                                grid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                                s.x(), s.y(), s.z(), wp[0], wp[1], wp[2]);
                        float occR8 = sampleSearchlightOcclusionR8Mirror(
                                r8, sw, sh, maxH, s.x(), s.y(), s.z(), wp[0], wp[1], wp[2]);

                        assertTrue(Float.isFinite(occCpu) && occCpu >= 0f && occCpu <= 1f);
                        assertTrue(Float.isFinite(occR8) && occR8 >= 0f && occR8 <= 1f);
                        if (th - wp[1] > 0.15) obs = Math.min(obs, t);
                        if (t > obs + 0.50 && wp[1] - th > 0.1) {
                            if (occCpu > 0.10f) cpuMiss = true;
                            if (occR8 > 0.10f) r8Miss = true;
                        }
                        cpuMaxRec = Math.max(cpuMaxRec, occCpu - cpuMinOcc);
                        r8MaxRec = Math.max(r8MaxRec, occR8 - r8MinOcc);
                        cpuMinOcc = Math.min(cpuMinOcc, occCpu);
                        r8MinOcc = Math.min(r8MinOcc, occR8);
                        if (cpuOccd && occCpu > 0.10f) cpuBack = true;
                        if (r8Occd && occR8 > 0.10f) r8Back = true;
                        if (!cpuOccd && occCpu == 0.0f) cpuOccd = true;
                        if (!r8Occd && occR8 == 0.0f) r8Occd = true;
                    }
                    if (seg < 0) {
                        if (cpuMiss) cpuCenterMiss++;
                        if (r8Miss) r8CenterMiss++;
                    } else {
                        if (cpuMiss) cpuSideMiss++;
                        if (r8Miss) r8SideMiss++;
                    }
                    if (cpuBack) cpuReapp++;
                    if (r8Back) r8Reapp++;
                }
            }
        }
        assertEquals(0, cpuCenterMiss, "CPU centerline geomMiss must be 0 across all 9 Ch5 towers");
        assertEquals(0, cpuSideMiss, "CPU 12-cone-side geomMiss must be 0 across all 9 Ch5 towers");
        assertEquals(0, cpuReapp, "CPU searchlight reappearance must be 0");
        assertTrue(cpuMaxRec <= 1e-3, "CPU maxRecovery too high: " + cpuMaxRec);
        assertEquals(0, r8CenterMiss, "R8 GLSL mirror centerline geomMiss must be 0 across all 9 Ch5 towers");
        assertEquals(0, r8SideMiss, "R8 GLSL mirror 12-cone-side geomMiss must be 0 across all 9 Ch5 towers");
        assertEquals(0, r8Reapp, "R8 GLSL mirror searchlight reappearance must be 0");
        assertTrue(r8MaxRec <= 1e-3, "R8 GLSL mirror maxRecovery too high: " + r8MaxRec);

        // Explicit Tower 6 (index 5, j=-32, t=8.2) regression behind t=7.7 ridge
        LivingWorldSceneBuilder.SearchlightCone t6 = cones.get(5);
        float t6Yaw = (float) (t6.baseYawRad() - 32 * t6.sweepAmpRad() / 100.0);
        float[] t6Behind = LivingWorldSceneBuilder.transformSearchlightLocalPoint(
                t6, t6Yaw, 0f, LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP * (8.2f / 10.5f), 8.2f);
        assertTrue(LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                grid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                t6.x(), t6.y(), t6.z(), t6Behind[0], t6Behind[1], t6Behind[2]) <= 0.10f,
                "Tower 6 CPU must clip behind t=7.7 ridge");
        assertTrue(sampleSearchlightOcclusionR8Mirror(
                r8, sw, sh, maxH, t6.x(), t6.y(), t6.z(), t6Behind[0], t6Behind[1], t6Behind[2]) <= 0.10f,
                "Tower 6 R8 GLSL mirror must clip behind t=7.7 ridge");

        // 4. Flat terrain preserves full 10.5 range on centerline AND rim sides; constant slope unchanged; knife diagonal ridge clips to 0
        int synCols = 141, synRows = 89;
        double[][] flat = new double[synRows][synCols];
        double[][] slope = new double[synRows][synCols];
        double[][] knife = new double[synRows][synCols];
        boolean[][] land = new boolean[synRows][synCols];
        for (int r = 0; r < synRows; r++) {
            for (int c = 0; c < synCols; c++) {
                land[r][c] = true;
                flat[r][c] = 0.08;
                slope[r][c] = Math.max(0.01, Math.min(0.95, 0.20 - (c - 70) * 0.004 - (r - 44) * 0.002));
                knife[r][c] = 0.08;
            }
        }
        for (int r = 40; r <= 48; r++) {
            int c = 119 - r;
            if (c >= 0 && c < synCols) knife[r][c] = 0.24;
        }
        TerrainGrid flatGrid = new TerrainGrid(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, synCols, synRows, flat, land);
        TerrainGrid slopeGrid = new TerrainGrid(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, synCols, synRows, slope, land);
        TerrainGrid knifeGrid = new TerrainGrid(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, synCols, synRows, knife, land);
        int[] flatR8 = buildR8HeightMap(flatGrid, synCols * 2, synRows * 2);
        int[] knifeR8 = buildR8HeightMap(knifeGrid, synCols * 2, synRows * 2);

        float flatGroundY = EraWorldBuilder.worldYAt(flatGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, 0.0, 0.0);
        float flatR8GroundY = (float) Math.pow(flatR8[0] / 255.0, 0.90) * maxH;
        float flatY = flatGroundY + 1.85f;
        LivingWorldSceneBuilder.SearchlightCone flatCone = new LivingWorldSceneBuilder.SearchlightCone(0f, flatY, 0f, (float) (Math.PI * 0.5), 0f, 0.4f, 0f);
        for (int seg = -1; seg < 12; seg++) {
            double aRad = seg < 0 ? 0.0 : (seg / 12.0) * Math.PI * 2.0;
            float lx = seg < 0 ? 0f : (float) (Math.cos(aRad) * LivingWorldSceneBuilder.SEARCHLIGHT_END_RADIUS);
            float ly = seg < 0 ? LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP
                    : (float) (LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP
                            + Math.sin(aRad) * LivingWorldSceneBuilder.SEARCHLIGHT_END_RADIUS * LivingWorldSceneBuilder.SEARCHLIGHT_VERT_RATIO);
            float[] end = LivingWorldSceneBuilder.transformSearchlightLocalPoint(
                    flatCone, flatCone.baseYawRad(), lx, ly, LivingWorldSceneBuilder.SEARCHLIGHT_LENGTH);
            float clearEnd = end[1] - flatGroundY;
            float tClear = Math.max(0f, Math.min(1f, (clearEnd - LivingWorldSceneBuilder.SEARCHLIGHT_OCCLUSION_MIN_CLEAR)
                    / (LivingWorldSceneBuilder.SEARCHLIGHT_OCCLUSION_MAX_CLEAR - LivingWorldSceneBuilder.SEARCHLIGHT_OCCLUSION_MIN_CLEAR)));
            float expectedFlatOcc = tClear * tClear * (3f - 2f * tClear);
            if (expectedFlatOcc <= 0.001f) expectedFlatOcc = 0f;

            float clearEndR8 = end[1] - flatR8GroundY;
            float tClearR8 = Math.max(0f, Math.min(1f, (clearEndR8 - LivingWorldSceneBuilder.SEARCHLIGHT_OCCLUSION_MIN_CLEAR)
                    / (LivingWorldSceneBuilder.SEARCHLIGHT_OCCLUSION_MAX_CLEAR - LivingWorldSceneBuilder.SEARCHLIGHT_OCCLUSION_MIN_CLEAR)));
            float expectedFlatR8Occ = tClearR8 * tClearR8 * (3f - 2f * tClearR8);
            if (expectedFlatR8Occ <= 0.001f) expectedFlatR8Occ = 0f;

            if (seg <= 6) {
                assertEquals(1.0f, expectedFlatOcc, 1e-6f,
                        "Centerline and horizontal/upper rim rays must clear flat ground (seg=" + seg + ")");
                assertEquals(1.0f, expectedFlatR8Occ, 1e-6f,
                        "Centerline and horizontal/upper rim rays must clear R8 flat ground (seg=" + seg + ")");
            }
            assertEquals(expectedFlatOcc, LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                    flatGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                    0f, flatY, 0f, end[0], end[1], end[2]), 1e-4f,
                    "Flat terrain CPU must match exact flat-ground occlusion with zero ridge bias (seg=" + seg + ")");
            assertEquals(expectedFlatR8Occ, sampleSearchlightOcclusionR8Mirror(
                    flatR8, synCols * 2, synRows * 2, maxH, 0f, flatY, 0f, end[0], end[1], end[2]), 1e-4f,
                    "Flat terrain R8 mirror must match exact R8 flat-ground occlusion with zero ridge bias (seg=" + seg + ")");
        }

        float slopeY = EraWorldBuilder.worldYAt(slopeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, 0.0, 0.0) + 1.85f;
        assertEquals(1.0f, LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                slopeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                0f, slopeY, 0f, 10.5f, slopeY + LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP, 0f), 1e-4f,
                "Constant linear slope must remain fully unoccluded at 10.5 range");

        float knifeY = EraWorldBuilder.worldYAt(knifeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, 0.0, 0.0) + 1.85f;
        assertEquals(0.0f, LivingWorldSceneBuilder.sampleSearchlightOcclusion(
                knifeGrid, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                0f, knifeY, 0f, 9.0f, knifeY + LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP * (9.0f / 10.5f), 0f), 1e-4f,
                "CPU must clip behind 1-cell NE-SW diagonal knife ridge");
        assertEquals(0.0f, sampleSearchlightOcclusionR8Mirror(
                knifeR8, synCols * 2, synRows * 2, maxH,
                0f, knifeY, 0f, 9.0f, knifeY + LivingWorldSceneBuilder.SEARCHLIGHT_END_DROP * (9.0f / 10.5f), 0f), 1e-4f,
                "R8 GLSL mirror must clip behind 1-cell NE-SW diagonal knife ridge");
    }

    private static double[][] buildTriHeights(TerrainGrid g, float maxH) {
        double[][] hs = new double[g.getRows()][g.getCols()];
        for (int i = 0; i < g.getRows(); i++) {
            for (int j = 0; j < g.getCols(); j++) {
                hs[i][j] = g.isLand(i, j) ? Math.pow(g.getHeight(i, j), 0.90) * maxH : -0.35;
            }
        }
        return hs;
    }

    private static double sampleTriTerrain(double[][] hs, int rows, int cols, double x, double z) {
        double col = (x / EraWorldBuilder.MAP_W + 0.5) * (cols - 1);
        double row = (z / EraWorldBuilder.MAP_D + 0.5) * (rows - 1);
        if (row < 0 || col < 0 || row >= rows - 1 || col >= cols - 1) return -100.0;
        int i = (int) row, j = (int) col;
        row -= i;
        col -= j;
        double a = hs[i][j], b = hs[i][j + 1], d = hs[i + 1][j], e = hs[i + 1][j + 1];
        return col + row <= 1.0 ? a + (b - a) * col + (d - a) * row : e + (d - e) * (1.0 - col) + (b - e) * (1.0 - row);
    }

    private static int[] buildR8HeightMap(TerrainGrid g, int sw, int sh) {
        int[] r8 = new int[sw * sh];
        for (int y = 0; y < sh; y++) {
            double v = (y + 0.5) / sh;
            double nz = v * 2.0 - 1.0;
            for (int x = 0; x < sw; x++) {
                double u = (x + 0.5) / sw;
                double nx = u * 2.0 - 1.0;
                float h = (float) Math.max(0.0, Math.min(1.0, g.sampleHeightNormalized(nx, nz)));
                r8[y * sw + x] = Math.round(h * 255f);
            }
        }
        return r8;
    }

    private static float sampleTexR8(int[] r8, int sw, int sh, double u, double v) {
        double cu = Math.max(0.0, Math.min(1.0, u));
        double cv = Math.max(0.0, Math.min(1.0, v));
        double fx = cu * sw - 0.5;
        double fy = cv * sh - 0.5;
        int x0 = Math.max(0, Math.min(sw - 1, (int) Math.floor(fx)));
        int y0 = Math.max(0, Math.min(sh - 1, (int) Math.floor(fy)));
        int x1 = Math.max(0, Math.min(sw - 1, x0 + 1));
        int y1 = Math.max(0, Math.min(sh - 1, y0 + 1));
        double tx = Math.max(0.0, Math.min(1.0, fx - x0));
        double ty = Math.max(0.0, Math.min(1.0, fy - y0));
        double c00 = r8[y0 * sw + x0] / 255.0;
        double c10 = r8[y0 * sw + x1] / 255.0;
        double c01 = r8[y1 * sw + x0] / 255.0;
        double c11 = r8[y1 * sw + x1] / 255.0;
        return (float) ((c00 + (c10 - c00) * tx) * (1.0 - ty) + (c01 + (c11 - c01) * tx) * ty);
    }

    private static float searchlightClearanceR8(int[] r8, int sw, int sh, float maxH,
                                                float ax, float ay, float az, float dx, float dy, float dz, float dist) {
        float px = ax + dx * dist;
        float py = ay + dy * dist;
        float pz = az + dz * dist;
        double u = Math.max(0.0, Math.min(1.0, px / (double) EraWorldBuilder.MAP_W + 0.5));
        double v = Math.max(0.0, Math.min(1.0, pz / (double) EraWorldBuilder.MAP_D + 0.5));
        float hn = sampleTexR8(r8, sw, sh, u, v);
        float clear = py - (float) Math.pow(Math.max(hn, 1e-5f), 0.90) * maxH;
        if (clear > 0.02f && clear < 0.65f) {
            double du = 1.0 / sw, dv = 1.0 / sh;
            float hNW = sampleTexR8(r8, sw, sh, u - du, v - dv);
            float hNE = sampleTexR8(r8, sw, sh, u + du, v - dv);
            float hSW = sampleTexR8(r8, sw, sh, u - du, v + dv);
            float hSE = sampleTexR8(r8, sw, sh, u + du, v + dv);
            float antiN = Math.max(0.0f, 0.5f * (hNE + hSW) - 0.5f * (hNW + hSE));
            float lapN = Math.max(0.0f, hn - 0.25f * (hNW + hNE + hSW + hSE));
            float delta = antiN * 0.50f + lapN * 0.40f;
            if (delta > 1e-5f) {
                clear = py - (float) Math.pow(Math.max(Math.min(1.0f, hn + delta), 1e-5f), 0.90) * maxH;
            }
        }
        return clear;
    }

    private static float sampleSearchlightOcclusionR8Mirror(int[] r8, int sw, int sh, float maxH,
                                                            float ax, float ay, float az, float wx, float wy, float wz) {
        float dx = wx - ax, dy = wy - ay, dz = wz - az;
        float segLen = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (segLen <= 0.55f) return 1.0f;
        float invSeg = 1.0f / segLen;
        float dirX = dx * invSeg, dirY = dy * invSeg, dirZ = dz * invSeg;
        float prevD = 0.55f;
        float prevMin = searchlightClearanceR8(r8, sw, sh, maxH, ax, ay, az, dirX, dirY, dirZ, prevD);
        float minClear = prevMin;
        for (int i = 1; i < 24; i++) {
            if (prevMin <= 0.02f) {
                minClear = prevMin;
                break;
            }
            float u = i / 23.0f;
            float d = 0.55f + 10.35f * u;
            float nextMin = Math.min(prevMin, searchlightClearanceR8(r8, sw, sh, maxH, ax, ay, az, dirX, dirY, dirZ, d));
            if (d >= segLen || i == 23) {
                float alpha = Math.max(0.0f, Math.min(1.0f, (segLen - prevD) / Math.max(d - prevD, 1e-4f)));
                minClear = prevMin + (nextMin - prevMin) * alpha;
                break;
            }
            prevD = d;
            prevMin = nextMin;
            minClear = prevMin;
        }
        float t = Math.max(0.0f, Math.min(1.0f, (minClear - 0.02f) / 0.38f));
        float rawOcc = t * t * (3.0f - 2.0f * t);
        float rw = Math.max(0.0f, Math.min(1.0f, (segLen - 0.55f) / 0.30f));
        float rayWeight = rw * rw * (3.0f - 2.0f * rw);
        float occ = 1.0f + (rawOcc - 1.0f) * rayWeight;
        return occ <= 0.001f ? 0.0f : occ;
    }

    private static void assertValidMesh(EraWorldBuilder.MeshCpuData m, String label) {
        assertTrue(m.vertexCount() > 3, label + " must have vertices");
        assertTrue(m.triangleCount() > 0, label + " must have triangles");
        for (float v : m.pos()) assertTrue(Float.isFinite(v), label + " NaN/Inf pos");
        for (float v : m.nrm()) assertTrue(Float.isFinite(v), label + " NaN/Inf nrm");
        for (int ix : m.idx()) assertTrue(ix >= 0 && ix < m.vertexCount(), label + " invalid index " + ix);
    }

    @Test
    void digitalTwinGroundingDesertBiomeRoadsAndAmasyaRiverHoldAcrossAllChapters() {
        var ottoman = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.OTTOMAN_GRAND);
        var hakkari = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        assertNotNull(ottoman);
        assertNotNull(hakkari);

        for (String ch : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            var profile = "ch5".equals(ch)
                    ? WarMapLayout.MapProfile.HAKKARI_MOUNTAINS
                    : WarMapLayout.MapProfile.OTTOMAN_GRAND;
            var grid = "ch5".equals(ch) ? hakkari : ottoman;
            var scene = LivingWorldSceneBuilder.build(ch, profile, grid, 1200);

            if (profile == WarMapLayout.MapProfile.OTTOMAN_GRAND) {
                for (var entry : scene.forestInstancesBySpecies().entrySet()) {
                    float[] inst = entry.getValue();
                    for (int i = 0; i < inst.length; i += 4) {
                        double nx = EraWorldBuilder.nxFromWorldX(inst[i]);
                        double nz = EraWorldBuilder.nzFromWorldZ(inst[i + 2]);
                        double h = grid.sampleHeightNormalized(nx, nz);
                        assertFalse(LivingWorldSceneBuilder.isAridDesert(profile, nx, nz, h),
                                ch + " tree spawned inside arid desert: " + entry.getKey());
                        if ("ch4".equals(ch) && entry.getKey() == Historical3DAssetBuilder.TreeSpecies.SNOW_SPRUCE) {
                            double lat = DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT
                                    - (nz + 1.0) * 0.5 * (DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT - DigitalTwinTerrainLoader.OTTOMAN_MIN_LAT);
                            assertTrue(lat >= 37.0, "ch4 SNOW_SPRUCE south of 37N: lat=" + lat);
                        }
                    }
                }
                for (var b : scene.banners()) {
                    assertTrue(LivingWorldSceneBuilder.isLandWorld(grid, profile, b.x(), b.z()),
                            ch + " banner placed on water");
                }
                for (var s : scene.smokeAnchors()) {
                    assertTrue(LivingWorldSceneBuilder.isLandWorld(grid, profile, s.x(), s.z()),
                            ch + " smoke placed on water");
                }
            }

            // Grounding: banners, campfires/beacons, smoke must sit at or above local DEM height
            for (var b : scene.banners()) {
                float ty = EraWorldBuilder.worldYAt(grid, profile,
                        EraWorldBuilder.nxFromWorldX(b.x()), EraWorldBuilder.nzFromWorldZ(b.z()));
                assertTrue(b.y() >= ty - 0.05f, ch + " banner buried below DEM: " + b.y() + " < " + ty);
            }
            for (var c : scene.campfires()) {
                float ty = EraWorldBuilder.worldYAt(grid, profile,
                        EraWorldBuilder.nxFromWorldX(c.x()), EraWorldBuilder.nzFromWorldZ(c.z()));
                assertTrue(c.y() >= ty - 0.05f, ch + " campfire/beacon buried below DEM: " + c.y() + " < " + ty);
            }
            for (var s : scene.smokeAnchors()) {
                float ty = EraWorldBuilder.worldYAt(grid, profile,
                        EraWorldBuilder.nxFromWorldX(s.x()), EraWorldBuilder.nzFromWorldZ(s.z()));
                assertTrue(s.y() >= ty - 0.05f, ch + " smoke buried below DEM: " + s.y() + " < " + ty);
            }

            if ("ch1".equals(ch)) {
                // Istanbul lighthouse glow aligned to tower
                var ist = WarMapLayout.coordFor(profile, "Istanbul");
                assertNotNull(ist);
                float expectedLx = EraWorldBuilder.worldXFromNx(ist.nx()) + Historical3DAssetBuilder.ISTANBUL_LIGHTHOUSE_OFFSET_X;
                float expectedLz = EraWorldBuilder.worldZFromNz(ist.nz()) + Historical3DAssetBuilder.ISTANBUL_LIGHTHOUSE_OFFSET_Z;
                boolean matched = scene.campfires().stream().anyMatch(c ->
                        Math.hypot(c.x() - expectedLx, c.z() - expectedLz) < 0.02);
                assertTrue(matched, "Istanbul lighthouse glow must align with tower coordinates");

                // Amasya river vertices must all clear DEM floor
                assertNotNull(scene.amasyaRiverPatch());
                float[] rPos = scene.amasyaRiverPatch().riverWaterMesh().pos();
                for (int i = 0; i < rPos.length; i += 3) {
                    float ty = EraWorldBuilder.worldYAt(grid, profile,
                            EraWorldBuilder.nxFromWorldX(rPos[i]), EraWorldBuilder.nzFromWorldZ(rPos[i + 2]));
                    assertTrue(rPos[i + 1] >= ty + 0.05f,
                            "Amasya river vertex buried below DEM: " + rPos[i + 1] + " < " + ty);
                }
            }
        }
    }
}
