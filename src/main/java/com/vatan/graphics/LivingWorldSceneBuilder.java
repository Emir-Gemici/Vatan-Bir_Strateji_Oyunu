package com.vatan.graphics;

import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Assembles the complete lived-in historical 3D world around the playable 140x88 DEM area:
 * - Seamless extended ocean + distant horizon mountain-range skirt (kills the floating slab forever!)
 * - Grounded hero-scale era architecture (Istanbul grand mosque/palace/lighthouse, walled sancaks,
 *   Ch4 winter basalt fortresses, Ch5 modern concrete karakols w/ H-helipads & radar masts)
 * - Draped 40-segment road/rail network + arched stone viaduct bridges across inland valleys/rivers
 *   (zero bridges over open seas or Bosphorus!)
 * - Animated naval fleet patrol tracks strictly over water (Ch1 galleys, Ch2/3 ironclads, Ch4 supply ships; 0 in Ch5)
 * - Grounded military encampments (Otağ-ı Hümayun, tents, cannons, campfires, modern Ch5 FOBs)
 * - Shader-animated waving cloth war banners, smoke plume anchors & Ch5 watchtower searchlight cones
 * - Multi-species instanced forests (cypress, oak, pine, elevation-gated snow spruce)
 */
public final class LivingWorldSceneBuilder {

    public static final float SKIRT_HALF_W = 290.0f;
    public static final float SKIRT_HALF_D = 220.0f;
    public static final float SEARCHLIGHT_LENGTH = 10.5f;
    public static final float SEARCHLIGHT_END_RADIUS = 2.25f;
    public static final float SEARCHLIGHT_END_DROP = -1.35f;
    public static final float SEARCHLIGHT_VERT_RATIO = 0.40f;
    public static final float SEARCHLIGHT_TURRET_CLEARANCE = 0.55f;
    public static final float SEARCHLIGHT_BLEND_END = 0.85f;
    public static final int SEARCHLIGHT_RAY_STEPS = 24;
    public static final float SEARCHLIGHT_OCCLUSION_MIN_CLEAR = 0.02f;
    public static final float SEARCHLIGHT_OCCLUSION_MAX_CLEAR = 0.40f;
    public static final float SEARCHLIGHT_RIDGE_GUARD_CLEAR = 0.65f;
    public static final float SEARCHLIGHT_ANTI_DIAG_WEIGHT = 0.50f;
    public static final float SEARCHLIGHT_CREST_WEIGHT = 0.40f;

    public record ShipActor(
            Historical3DAssetBuilder.ShipKind kind,
            float baseX,
            float baseZ,
            float radiusX,
            float radiusZ,
            float speed,
            float phase,
            boolean hasSmoke
    ) {}

    public record BannerActor(
            float x, float y, float z,
            float scale, float phase,
            float r, float g, float b
    ) {}

    public record CampfireGlow(
            float x, float y, float z,
            float r, float g, float b,
            float phase, boolean modernBeacon
    ) {}

    public record SmokeAnchor(
            float x, float y, float z,
            float scale, float speed, float darkness
    ) {}

    public record SearchlightCone(
            float x, float y, float z,
            float baseYawRad, float sweepAmpRad, float sweepSpeed, float phase
    ) {
        public float yawAt(float timeSec, float alertLevel) {
            float alertSpeed = 0.75f + alertLevel * 0.9f;
            return baseYawRad + (float) Math.sin(timeSec * sweepSpeed * alertSpeed + phase) * sweepAmpRad;
        }
    }

    public record SceneData(
            EraWorldBuilder.MeshCpuData architectureMesh,
            EraWorldBuilder.MeshCpuData roadMesh,
            EraWorldBuilder.MeshCpuData distantSkirtMesh,
            EraWorldBuilder.MeshCpuData searchlightMesh,
            Map<Historical3DAssetBuilder.TreeSpecies, float[]> forestInstancesBySpecies,
            List<ShipActor> ships,
            List<BannerActor> banners,
            List<CampfireGlow> campfires,
            List<SmokeAnchor> smokeAnchors,
            List<SearchlightCone> searchlights,
            SettlementLayerBuilder.AmasyaRiverPatch amasyaRiverPatch
    ) {}

    private LivingWorldSceneBuilder() {
    }

    public static SceneData build(String chapterId, WarMapLayout.MapProfile profile,
                                  TerrainGrid grid, int totalTreeBudget) {
        return build(chapterId, profile, grid, totalTreeBudget, 8);
    }

    public static SceneData build(String chapterId, WarMapLayout.MapProfile profile,
                                  TerrainGrid grid, int totalTreeBudget, int cityStage) {
        int maxCityStage = (cityStage <= 0 || cityStage > 8) ? 8 : cityStage;
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        Random rnd = new Random(ch.hashCode() * 97L + 1553L);
        Historical3DAssetBuilder.MeshBuilder arch = new Historical3DAssetBuilder.MeshBuilder();
        Historical3DAssetBuilder.MeshBuilder roads = new Historical3DAssetBuilder.MeshBuilder();
        List<BannerActor> banners = new ArrayList<>();
        List<CampfireGlow> campfires = new ArrayList<>();
        List<SmokeAnchor> smokeAnchors = new ArrayList<>();
        List<SearchlightCone> searchlights = new ArrayList<>();

        // 1) Seamless grounded era architecture (ZERO wooden slab plinth!)
        Set<String> easternSnowHubs = Set.of("Erzurum", "Sarikamis", "Kars", "Van", "Batum", "Kafkas");
        for (HistoricalGazetteer.GeoPlace place : HistoricalGazetteer.placesFor(profile).values()) {
            // Never place buildings in open sea points!
            if (!place.capital() && place.elevationMeters() == 0 && "Akdeniz".equalsIgnoreCase(place.key())) {
                continue;
            }
            WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(profile, place.key());
            if (rc == null) continue;
            float wx = EraWorldBuilder.worldXFromNx(rc.nx());
            float wz = EraWorldBuilder.worldZFromNz(rc.nz());
            float wy = lowestCornerY(grid, profile, wx, wz, 2.2f, 2.2f);
            boolean isCapital = rc.capital() && !"ch5".equals(ch);
            boolean isHq = !isCapital && rc.commandHq() && WarMapLayout.isChapterHq(ch, place.key());

            if (maxCityStage < 2 && !"ch1".equals(ch)) {
                arch.box(wx, wy + 0.1f, wz, 3.2f, 0.55f, 3.2f, 0.55f, 0.50f, 0.43f);
                continue;
            }
            if ("ch1".equals(ch) && "Amasya".equalsIgnoreCase(place.key())) {
                continue;
            }

            if ("ch5".equals(ch)) {
                Historical3DAssetBuilder.buildHakkariOutpost(arch, wx, wy, wz, isHq, place.key(), rnd, grid, profile);
                // Crisp emerald/amber tactical beacons & subtle watchtower searchlights against night snow
                float b1y = groundedY(grid, profile, wx, wz, wy);
                float b2x = wx - 3.6f, b2z = wz + 0.6f;
                float b2y = groundedY(grid, profile, b2x, b2z, wy);
                float smx = wx - 0.5f, smz = wz - 0.4f;
                float smy = groundedY(grid, profile, smx, smz, wy);
                campfires.add(new CampfireGlow(wx, b1y + 2.8f, wz, 0.48f, 1.95f, 1.45f, rnd.nextFloat() * 6.28f, true));
                campfires.add(new CampfireGlow(b2x, b2y + 1.4f, b2z, 2.1f, 1.55f, 0.42f, rnd.nextFloat() * 6.28f, true));
                float[] mount = Historical3DAssetBuilder.primaryWatchtowerMount(wx, wy, wz, isHq, grid, profile);
                searchlights.add(new SearchlightCone(mount[0], mount[1], mount[2],
                        0.6f + rnd.nextFloat() * 1.4f, 0.55f, 0.42f, rnd.nextFloat() * 6.28f));
                smokeAnchors.add(new SmokeAnchor(smx, smy + 1.8f, smz, 0.55f, 0.9f, 0.35f));
            } else if (isCapital) {
                Historical3DAssetBuilder.buildImperialCapital(arch, wx, wy, wz, ch, grid, profile);
                // Imperial crimson war banner atop Topkapı/Yıldız gate (snapped onto solid land)
                float[] bp = snapToNearestLand(grid, profile, wx + 1.3f, wz - 2.9f, 4.5f);
                float bBaseY = groundedY(grid, profile, bp[0], bp[1], wy);
                arch.cylinder(bp[0], bBaseY + 0.6f, bp[1], 0.08f, 0.05f, 3.3f, 6, 0.88f, 0.72f, 0.30f, true);
                banners.add(new BannerActor(bp[0], bBaseY + 3.2f, bp[1], 1.25f, 0.2f, 0.80f, 0.14f, 0.14f));
                // Warm lighthouse lantern glow aligned directly on top of the lighthouse tower
                float lhx = wx + Historical3DAssetBuilder.ISTANBUL_LIGHTHOUSE_OFFSET_X;
                float lhz = wz + Historical3DAssetBuilder.ISTANBUL_LIGHTHOUSE_OFFSET_Z;
                float lhy = Math.max(0.18f, sampleY(grid, profile, lhx, lhz, 0.12f)) + 2.2f;
                campfires.add(new CampfireGlow(lhx, lhy, lhz, 2.4f, 1.85f, 0.65f, 0.5f, false));
                // Gentle city hearth smoke wisps snapped onto land
                float[] s1 = snapToNearestLand(grid, profile, wx - 2.5f, wz + 4.2f, 4.5f);
                float[] s2 = snapToNearestLand(grid, profile, wx + 3.4f, wz - 1.2f, 4.5f);
                smokeAnchors.add(new SmokeAnchor(s1[0], groundedY(grid, profile, s1[0], s1[1], wy) + 1.5f, s1[1], 0.75f, 0.65f, 0.28f));
                smokeAnchors.add(new SmokeAnchor(s2[0], groundedY(grid, profile, s2[0], s2[1], wy) + 1.4f, s2[1], 0.70f, 0.55f, 0.26f));
            } else if ("ch4".equals(ch) && easternSnowHubs.contains(place.key())) {
                Historical3DAssetBuilder.buildEasternBasaltFortress(arch, wx, wy, wz, isHq, place.key(), rnd, grid, profile);
                addCityBannerAndSmoke(arch, banners, smokeAnchors, grid, profile, wx, wy, wz, isHq ? 1.05f : 0.82f, rnd, 0.76f, 0.15f, 0.15f);
            } else if ("ch3".equals(ch)) {
                Historical3DAssetBuilder.buildWarfrontTabya(arch, wx, wy, wz, isHq, place.key(), rnd, grid, profile);
                addCityBannerAndSmoke(arch, banners, smokeAnchors, grid, profile, wx, wy, wz, isHq ? 1.05f : 0.85f, rnd, 0.78f, 0.14f, 0.14f);
            } else if ("ch2".equals(ch)) {
                Historical3DAssetBuilder.buildLateOttomanKonak(arch, wx, wy, wz, isHq, place.key(), rnd, grid, profile);
                addCityBannerAndSmoke(arch, banners, smokeAnchors, grid, profile, wx, wy, wz, isHq ? 1.0f : 0.80f, rnd, 0.78f, 0.16f, 0.16f);
            } else {
                Historical3DAssetBuilder.buildClassicalOttomanCitadel(arch, wx, wy, wz, isHq, place.key(), rnd, grid, profile);
                addCityBannerAndSmoke(arch, banners, smokeAnchors, grid, profile, wx, wy, wz, isHq ? 1.08f : 0.82f, rnd, 0.78f, 0.16f, 0.14f);
            }
        }

        SettlementLayerBuilder.AmasyaRiverPatch amasyaPatch = null;
        if ("ch1".equals(ch) && profile == WarMapLayout.MapProfile.OTTOMAN_GRAND) {
            amasyaPatch = SettlementLayerBuilder.buildAmasyaValley(
                    arch, roads, banners, campfires, smokeAnchors, grid, profile, maxCityStage);
        }

        // 2) Draped 40-segment imperial road/rail network + arched inland stone bridges
        buildDrapedRoadsAndBridges(roads, arch, ch, profile, grid);

        // 3) Grounded military encampments (Otağ-ı Hümayun, tents, campfires, artillery, waving banners)
        buildMilitaryEncampments(arch, banners, campfires, smokeAnchors, ch, profile, grid, rnd);

        // 4) Animated naval fleet patrol tracks strictly on open water (0 ships in Ch5 Hakkari!)
        List<ShipActor> ships = maxCityStage >= 2 ? buildFleetTracks(ch, profile, grid, rnd) : List.of();

        // 5) Distant horizon mountain/island silhouette ring so world NEVER ends in a black box edge
        EraWorldBuilder.MeshCpuData distantSkirt = buildDistantHorizonSkirt(ch, profile);

        // 6) Multi-species instanced forests (cypress, oak, pine, elevation-gated snow spruce)
        Map<Historical3DAssetBuilder.TreeSpecies, float[]> forestMap = maxCityStage >= 3
                ? buildMultiSpeciesForest(ch, profile, grid, totalTreeBudget)
                : Map.of();

        // 7) Optional Ch5 watchtower searchlight volumetric cones mesh
        EraWorldBuilder.MeshCpuData searchlightMesh = buildSearchlightConeMesh();

        return new SceneData(
                arch.build(),
                roads.build(),
                distantSkirt,
                searchlightMesh,
                forestMap,
                ships,
                banners,
                campfires,
                smokeAnchors,
                searchlights,
                amasyaPatch
        );
    }

    private static void addCityBannerAndSmoke(Historical3DAssetBuilder.MeshBuilder arch,
                                              List<BannerActor> banners, List<SmokeAnchor> smokeAnchors,
                                              TerrainGrid grid, WarMapLayout.MapProfile profile,
                                              float wx, float wy, float wz, float scale, Random rnd,
                                              float br, float bg, float bb) {
        float[] bp = snapToNearestLand(grid, profile, wx - 0.9f * scale, wz - 0.8f * scale, 4.5f);
        float by = groundedY(grid, profile, bp[0], bp[1], wy);
        arch.cylinder(bp[0], by + 0.6f, bp[1], 0.06f, 0.04f, 2.75f * scale, 6, 0.85f, 0.70f, 0.30f, true);
        banners.add(new BannerActor(bp[0], by + 2.65f * scale, bp[1], scale, rnd.nextFloat() * 6.28f, br, bg, bb));
        float[] sp = snapToNearestLand(grid, profile, wx + 0.7f, wz + 0.5f, 4.5f);
        float sy = groundedY(grid, profile, sp[0], sp[1], wy);
        smokeAnchors.add(new SmokeAnchor(sp[0], sy + 1.4f, sp[1], 0.55f * scale, 0.55f, 0.28f));
    }

    private static void buildDrapedRoadsAndBridges(Historical3DAssetBuilder.MeshBuilder roads,
                                                   Historical3DAssetBuilder.MeshBuilder arch,
                                                   String ch, WarMapLayout.MapProfile profile,
                                                   TerrainGrid grid) {
        String[][] links = switch (ch) {
            case "ch1" -> new String[][]{
                    {"Istanbul", "Manisa"}, {"Manisa", "Konya"}, {"Istanbul", "Ankara"},
                    {"Ankara", "Amasya"}, {"Amasya", "Erzurum"}, {"Istanbul", "Edirne"},
                    {"Ankara", "Konya"}, {"Edirne", "Selanik"}, {"Konya", "Suriye"}
            };
            case "ch2" -> new String[][]{
                    {"Istanbul", "Ankara"}, {"Ankara", "Konya"}, {"Istanbul", "Edirne"},
                    {"Edirne", "Selanik"}, {"Konya", "Suriye"}, {"Ankara", "Amasya"},
                    {"Amasya", "Erzurum"}, {"Istanbul", "Manisa"}
            };
            case "ch3" -> new String[][]{
                    {"Istanbul", "Edirne"}, {"Istanbul", "Canakkale"}, {"Istanbul", "Ankara"},
                    {"Ankara", "Amasya"}, {"Amasya", "Erzurum"}, {"Erzurum", "Sarikamis"},
                    {"Konya", "Suriye"}, {"Edirne", "Selanik"}
            };
            case "ch4" -> new String[][]{
                    {"Erzurum", "Sarikamis"}, {"Sarikamis", "Kars"}, {"Erzurum", "Trabzon"},
                    {"Erzurum", "Van"}, {"Amasya", "Erzurum"}, {"Ankara", "Amasya"}
            };
            case "ch5" -> new String[][]{
                    {"Hakkari", "Yuksekova"}, {"Hakkari", "Cukurca"}, {"Yuksekova", "Ikiyaka"},
                    {"Hakkari", "Kato"}, {"Ikiyaka", "Balkaya"}, {"Kato", "Gabar"}
            };
            default -> new String[0][];
        };

        float[] roadCol = "ch5".equals(ch)
                ? new float[]{0.46f, 0.45f, 0.41f}
                : ("ch2".equals(ch) || "ch3".equals(ch)
                ? new float[]{0.38f, 0.31f, 0.24f}
                : new float[]{0.68f, 0.56f, 0.39f});
        float[] bridgeStone = "ch4".equals(ch)
                ? new float[]{0.48f, 0.50f, 0.54f}
                : ("ch5".equals(ch) ? new float[]{0.56f, 0.58f, 0.56f} : new float[]{0.76f, 0.69f, 0.56f});
        float halfW = "ch5".equals(ch) ? 0.28f : 0.34f;

        for (String[] pair : links) {
            WarMapLayout.RegionCoord a = WarMapLayout.coordFor(profile, pair[0]);
            WarMapLayout.RegionCoord b = WarMapLayout.coordFor(profile, pair[1]);
            if (a == null || b == null) continue;
            // Subtle organic bend perpendicular to link direction so roads feel hand-laid through passes
            double dxN = b.nx() - a.nx(), dzN = b.nz() - a.nz();
            double lenN = Math.max(0.001, Math.hypot(dxN, dzN));
            double curve = ((pair[0].hashCode() ^ pair[1].hashCode()) & 1) == 0 ? 0.032 : -0.032;
            double midNx = (a.nx() + b.nx()) * 0.5 - (dzN / lenN) * curve;
            double midNz = (a.nz() + b.nz()) * 0.5 + (dxN / lenN) * curve;

            int segs = 40;
            boolean inGap = false;
            float gapStartX = 0, gapStartY = 0, gapStartZ = 0;
            int gapSteps = 0;

            for (int i = 0; i < segs; i++) {
                double t0 = i / (double) segs;
                double t1 = (i + 1) / (double) segs;
                double nx0 = quadBez(a.nx(), midNx, b.nx(), t0);
                double nz0 = quadBez(a.nz(), midNz, b.nz(), t0);
                double nx1 = quadBez(a.nx(), midNx, b.nx(), t1);
                double nz1 = quadBez(a.nz(), midNz, b.nz(), t1);
                double h0 = grid == null ? 0.2 : grid.sampleHeightNormalized(nx0, nz0);
                double h1 = grid == null ? 0.2 : grid.sampleHeightNormalized(nx1, nz1);
                float x0 = EraWorldBuilder.worldXFromNx(nx0), z0 = EraWorldBuilder.worldZFromNz(nz0);
                float x1 = EraWorldBuilder.worldXFromNx(nx1), z1 = EraWorldBuilder.worldZFromNz(nz1);
                float y0 = EraWorldBuilder.worldYAt(grid, profile, nx0, nz0);
                float y1 = EraWorldBuilder.worldYAt(grid, profile, nx1, nz1);

                // Strictly NEVER build roads or bridges over open seas/Bosphorus!
                boolean waterSeg = (profile != WarMapLayout.MapProfile.HAKKARI_MOUNTAINS)
                        && (h0 < 0.018 || h1 < 0.018
                        || !isLandAt(grid, nx0, nz0)
                        || !isLandAt(grid, nx1, nz1)
                        || !isLandAt(grid, (nx0 + nx1) * 0.5, (nz0 + nz1) * 0.5));
                if (waterSeg) {
                    inGap = true;
                    continue;
                }
                if (inGap) {
                    inGap = false;
                    gapSteps = 0;
                }

                // Slightly raised draped road ribbon + subtle dark shoulder curb so it stays crisp over hills
                float ry0 = y0 + 0.14f, ry1 = y1 + 0.14f;
                float sdx = x1 - x0, sdz = z1 - z0;
                float slen = (float) Math.sqrt(sdx * sdx + sdz * sdz);
                if (slen < 0.01f) continue;
                float px = -sdz / slen * halfW, pz = sdx / slen * halfW;

                roads.quad(x0 - px, ry0, z0 - pz, x0 + px, ry0, z0 + pz,
                        x1 + px, ry1, z1 + pz, x1 - px, ry1, z1 - pz,
                        roadCol[0], roadCol[1], roadCol[2]);

                // Detect crisp inland river/ravine dip where both banks are higher land (small bridge only!)
                double tm = (t0 + t1) * 0.5;
                if (i > 4 && i < segs - 5 && !inGap) {
                    double prevH = grid == null ? 0.2 : grid.sampleHeightNormalized(
                            quadBez(a.nx(), midNx, b.nx(), Math.max(0, t0 - 0.06)),
                            quadBez(a.nz(), midNz, b.nz(), Math.max(0, t0 - 0.06)));
                    double nextH = grid == null ? 0.2 : grid.sampleHeightNormalized(
                            quadBez(a.nx(), midNx, b.nx(), Math.min(1, t1 + 0.06)),
                            quadBez(a.nz(), midNz, b.nz(), Math.min(1, t1 + 0.06)));
                    boolean inlandValleyDip = (h0 < prevH - 0.055 && h0 < nextH - 0.055 && h0 > 0.03)
                            || ("ch5".equals(ch) && h0 < prevH - 0.085 && h0 < nextH - 0.085);
                    if (inlandValleyDip && gapSteps == 0 && tm > 0.18 && tm < 0.82) {
                        double bx0 = EraWorldBuilder.worldXFromNx(quadBez(a.nx(), midNx, b.nx(), t0 - 0.04));
                        double bz0 = EraWorldBuilder.worldZFromNz(quadBez(a.nz(), midNz, b.nz(), t0 - 0.04));
                        double by0 = EraWorldBuilder.worldYAt(grid, profile,
                                quadBez(a.nx(), midNx, b.nx(), t0 - 0.04),
                                quadBez(a.nz(), midNz, b.nz(), t0 - 0.04));
                        double bx1 = EraWorldBuilder.worldXFromNx(quadBez(a.nx(), midNx, b.nx(), t1 + 0.04));
                        double bz1 = EraWorldBuilder.worldZFromNz(quadBez(a.nz(), midNz, b.nz(), t1 + 0.04));
                        double by1 = EraWorldBuilder.worldYAt(grid, profile,
                                quadBez(a.nx(), midNx, b.nx(), t1 + 0.04),
                                quadBez(a.nz(), midNz, b.nz(), t1 + 0.04));
                        gapStartX = (float) bx0; gapStartY = (float) by0; gapStartZ = (float) bz0;
                        Historical3DAssetBuilder.addArchedBridge(arch, gapStartX, gapStartY, gapStartZ,
                                (float) bx1, (float) by1, (float) bz1,
                                halfW * 2.4f, bridgeStone[0], bridgeStone[1], bridgeStone[2]);
                        gapSteps = 6;
                    } else if (gapSteps > 0) {
                        gapSteps--;
                    }
                }
            }
        }

        // Add iconic inland stone river bridges in the lowest flat-banked valley beside key hubs (skip Ch1 Amasya built by SettlementLayerBuilder)
        if ("ch5".equals(ch)) {
            WarMapLayout.RegionCoord hk = WarMapLayout.coordFor(profile, "Hakkari");
            if (hk != null) {
                float[] vb = findValleyBridgeSite(grid, profile,
                        EraWorldBuilder.worldXFromNx(hk.nx()), EraWorldBuilder.worldZFromNz(hk.nz()), 2.1f, 0.55f);
                if (vb != null) {
                    Historical3DAssetBuilder.addArchedBridge(arch, vb[0], vb[1], vb[2], vb[3], vb[4], vb[5],
                            0.85f, 0.56f, 0.58f, 0.56f);
                }
            }
        } else if (!"ch1".equals(ch)) {
            WarMapLayout.RegionCoord am = WarMapLayout.coordFor(profile, "Amasya");
            if (am != null) {
                float[] vb = findValleyBridgeSite(grid, profile,
                        EraWorldBuilder.worldXFromNx(am.nx()), EraWorldBuilder.worldZFromNz(am.nz()), 1.9f, 0.55f);
                if (vb != null) {
                    Historical3DAssetBuilder.addArchedBridge(arch, vb[0], vb[1], vb[2], vb[3], vb[4], vb[5],
                            0.82f, 0.78f, 0.71f, 0.58f);
                }
            }
        }
    }

    private static float[] findValleyBridgeSite(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                                float hubX, float hubZ, float halfSpan, float maxAbutmentDelta) {
        if (grid == null) {
            return new float[]{hubX - halfSpan, 1.0f, hubZ, hubX + halfSpan, 1.0f, hubZ + 0.5f};
        }
        float[] best = null;
        float bestScore = Float.MAX_VALUE;
        for (float dx = -6.0f; dx <= 6.0f; dx += 0.6f) {
            for (float dz = -6.0f; dz <= 6.0f; dz += 0.6f) {
                float dist = (float) Math.hypot(dx, dz);
                if (dist < 2.7f || dist > 6.6f) continue;
                float cx = hubX + dx, cz = hubZ + dz;
                if (!isLandWorld(grid, profile, cx, cz)) continue;
                float yC = sampleY(grid, profile, cx, cz, 0f);
                for (int dir = 0; dir < 2; dir++) {
                    float sx = dir == 0 ? halfSpan : 0f;
                    float sz = dir == 0 ? 0f : halfSpan;
                    float lx = cx - sx, lz = cz - sz;
                    float rx = cx + sx, rz = cz + sz;
                    if (!isLandWorld(grid, profile, lx, lz) || !isLandWorld(grid, profile, rx, rz)) continue;
                    float yL = sampleY(grid, profile, lx, lz, yC);
                    float yR = sampleY(grid, profile, rx, rz, yC);
                    float delta = Math.abs(yL - yR);
                    if (delta > maxAbutmentDelta) continue;
                    float score = yC + delta * 1.6f;
                    if (score < bestScore) {
                        bestScore = score;
                        best = new float[]{lx, yL, lz, rx, yR, rz};
                    }
                }
            }
        }
        if (best != null) return best;
        float[] land = snapToNearestLand(grid, profile, hubX + 3.2f, hubZ + 1.8f, 5.0f);
        float ly = sampleY(grid, profile, land[0], land[1], 1.0f);
        return new float[]{land[0] - halfSpan * 0.6f, ly, land[1], land[0] + halfSpan * 0.6f, ly, land[1]};
    }

    private static void buildMilitaryEncampments(Historical3DAssetBuilder.MeshBuilder arch,
                                                 List<BannerActor> banners,
                                                 List<CampfireGlow> campfires,
                                                 List<SmokeAnchor> smokeAnchors,
                                                 String ch, WarMapLayout.MapProfile profile,
                                                 TerrainGrid grid, Random rnd) {
        String[][] camps = switch (ch) {
            case "ch1" -> new String[][]{
                    {"Amasya", "7.6", "2.6", "OTAG"},
                    {"Konya", "-4.6", "2.8", "CAMP"},
                    {"Erzurum", "-4.2", "3.2", "CAMP"},
                    {"Edirne", "4.4", "2.9", "CAMP"}
            };
            case "ch2" -> new String[][]{
                    {"Edirne", "4.6", "3.2", "OTAG"},
                    {"Selanik", "4.5", "-2.4", "CAMP"},
                    {"Erzurum", "-4.5", "3.0", "CAMP"},
                    {"Suriye", "-4.2", "-2.6", "CAMP"}
            };
            case "ch3" -> new String[][]{
                    {"Canakkale", "3.9", "-3.2", "OTAG"},
                    {"Edirne", "4.6", "2.8", "CAMP"},
                    {"Erzurum", "-4.4", "3.1", "CAMP"},
                    {"Suriye", "-4.2", "2.4", "CAMP"}
            };
            case "ch4" -> new String[][]{
                    {"Erzurum", "-5.0", "3.2", "OTAG"},
                    {"Sarikamis", "4.2", "2.8", "CAMP"},
                    {"Kars", "-4.2", "-2.6", "CAMP"}
            };
            case "ch5" -> new String[][]{
                    {"Hakkari", "5.8", "4.2", "FOB"},
                    {"Yuksekova", "-5.6", "3.6", "FOB"},
                    {"Cukurca", "5.2", "-3.4", "FOB"}
            };
            default -> new String[0][];
        };

        for (String[] spec : camps) {
            WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(profile, spec[0]);
            if (rc == null) continue;
            float cx = EraWorldBuilder.worldXFromNx(rc.nx()) + Float.parseFloat(spec[1]);
            float cz = EraWorldBuilder.worldZFromNz(rc.nz()) + Float.parseFloat(spec[2]);
            if (profile != WarMapLayout.MapProfile.HAKKARI_MOUNTAINS && grid != null
                    && (!isLandWorld(grid, profile, cx, cz)
                    || grid.sampleHeightNormalized(EraWorldBuilder.nxFromWorldX(cx), EraWorldBuilder.nzFromWorldZ(cz)) < 0.025)) {
                float[] snapped = snapToNearestLand(grid, profile, cx, cz, 4.5f);
                if (!isLandWorld(grid, profile, snapped[0], snapped[1])) continue;
                cx = snapped[0];
                cz = snapped[1];
            }
            float cy = lowestCornerY(grid, profile, cx, cz, 1.8f, 1.8f);
            boolean modernFob = "FOB".equals(spec[3]);
            boolean imperialOtag = "OTAG".equals(spec[3]);
            Historical3DAssetBuilder.addArmyCamp(arch, cx, cy, cz, modernFob, imperialOtag, rnd, grid, profile);

            // Tall waving battle banner pole beside camp (snapped to land & grounded to local DEM)
            float[] bp = snapToNearestLand(grid, profile, cx - 1.2f, cz - 0.9f, 4.0f);
            float bBaseY = groundedY(grid, profile, bp[0], bp[1], cy);
            arch.cylinder(bp[0], bBaseY - 0.1f, bp[1], 0.055f, 0.04f, 2.85f, 6, 0.85f, 0.68f, 0.28f, true);
            banners.add(new BannerActor(bp[0], bBaseY + 2.15f, bp[1], imperialOtag ? 1.15f : 0.92f,
                    rnd.nextFloat() * 6.28f,
                    modernFob ? 0.82f : 0.78f,
                    modernFob ? 0.16f : 0.14f,
                    modernFob ? 0.18f : 0.14f));

            // Warm flickering campfire light & rising hearth smoke wisp (snapped & grounded)
            if (!modernFob) {
                float[] fp = snapToNearestLand(grid, profile, cx + 0.95f, cz + 0.85f, 4.0f);
                float fBaseY = groundedY(grid, profile, fp[0], fp[1], cy);
                campfires.add(new CampfireGlow(fp[0], fBaseY + 0.65f, fp[1],
                        2.15f, 1.05f, 0.28f, rnd.nextFloat() * 6.28f, false));
                smokeAnchors.add(new SmokeAnchor(fp[0], fBaseY + 0.35f, fp[1],
                        0.68f, 0.72f, 0.30f));
            } else {
                float fBaseY = groundedY(grid, profile, cx, cz, cy);
                campfires.add(new CampfireGlow(cx, fBaseY + 1.4f, cz,
                        0.55f, 1.75f, 1.20f, rnd.nextFloat() * 6.28f, true));
            }
        }
    }

    private static List<ShipActor> buildFleetTracks(String ch, WarMapLayout.MapProfile profile,
                                                    TerrainGrid grid, Random rnd) {
        List<ShipActor> list = new ArrayList<>();
        // STRICT ERA RULE: Zero ships in landlocked Hakkari (Ch5)!
        if (profile != WarMapLayout.MapProfile.OTTOMAN_GRAND || "ch5".equals(ch)) {
            return list;
        }
        Historical3DAssetBuilder.ShipKind primaryKind = switch (ch) {
            case "ch1" -> Historical3DAssetBuilder.ShipKind.GALLEY;
            case "ch4" -> Historical3DAssetBuilder.ShipKind.SUPPLY_SHIP;
            default -> Historical3DAssetBuilder.ShipKind.IRONCLAD;
        };
        boolean hasSmoke = primaryKind != Historical3DAssetBuilder.ShipKind.GALLEY;

        // Verified open-water coordinates across Black Sea, Aegean & Med with strict coastal clearance!
        double[][] fleetLonLat = {
                {30.8, 42.6},  // Western Black Sea (deep open water)
                {34.6, 43.1},  // Central Black Sea (well north of Sinop)
                {38.0, 42.6},  // Eastern Black Sea (deep open water)
                {40.3, 42.8},  // Far-East Black Sea
                {25.2, 38.9},  // Central Aegean (clear of Euboea/Chios)
                {27.6, 35.1},  // Deep Cretan/Levantine basin
                {32.2, 34.4},  // Deep Eastern Mediterranean south of Cyprus
                {19.4, 35.6}   // Deep Ionian Sea (far from Peloponnese coast!)
        };
        float minPairDistSq = 8.0f * 8.0f;
        for (int i = 0; i < fleetLonLat.length; i++) {
            double lon = fleetLonLat[i][0], lat = fleetLonLat[i][1];
            double nx = ((lon - DigitalTwinTerrainLoader.OTTOMAN_MIN_LON)
                    / (DigitalTwinTerrainLoader.OTTOMAN_MAX_LON - DigitalTwinTerrainLoader.OTTOMAN_MIN_LON)) * 2.0 - 1.0;
            double nz = ((DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT - lat)
                    / (DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT - DigitalTwinTerrainLoader.OTTOMAN_MIN_LAT)) * 2.0 - 1.0;
            if (grid != null && grid.sampleHeightNormalized(nx, nz) >= 0.008) {
                continue;
            }
            float wx = EraWorldBuilder.worldXFromNx(nx);
            float wz = EraWorldBuilder.worldZFromNz(nz);
            boolean tooClose = false;
            for (ShipActor other : list) {
                float dx = wx - other.baseX(), dz = wz - other.baseZ();
                if (dx * dx + dz * dz < minPairDistSq) { tooClose = true; break; }
            }
            if (tooClose) continue;
            // Enforce full 12-direction open-water hull clearance ring before placing ship (Cyprus & capes!)
            if (grid != null && !isOpenWaterRing(grid, wx, wz, 3.4f)) {
                continue;
            }
            float rx = isOpenWaterRing(grid, wx, wz, 4.8f) ? 1.6f : 0.75f;
            float rz = isOpenWaterRing(grid, wx, wz, 4.2f) ? 0.9f : 0.45f;
            list.add(new ShipActor(primaryKind, wx, wz, rx, rz,
                    0.15f + (i % 3) * 0.05f, rnd.nextFloat() * 6.283f, hasSmoke));
        }
        return list;
    }

    private static boolean isOpenWaterRing(TerrainGrid grid, float wx, float wz, float radius) {
        if (grid == null) return true;
        for (int k = 0; k < 12; k++) {
            double ang = (k / 12.0) * Math.PI * 2.0;
            double nx = EraWorldBuilder.nxFromWorldX(wx + (float) Math.cos(ang) * radius);
            double nz = EraWorldBuilder.nzFromWorldZ(wz + (float) Math.sin(ang) * radius);
            if (nx < -0.96 || nx > 0.96 || nz < -0.96 || nz > 0.96) return false;
            if (grid.sampleHeightNormalized(nx, nz) >= 0.008) return false;
        }
        return true;
    }

    /**
     * Seamless distant mountain/coastal ring around the playable 140x88 border
     * fading into horizon fog — permanently removes the floating-slab box cut!
     */
    private static EraWorldBuilder.MeshCpuData buildDistantHorizonSkirt(String ch, WarMapLayout.MapProfile profile) {
        Historical3DAssetBuilder.MeshBuilder mb = new Historical3DAssetBuilder.MeshBuilder();
        boolean alpine = profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS;
        float[] lowCol = alpine
                ? new float[]{0.14f, 0.21f, 0.25f}
                : ("ch4".equals(ch) ? new float[]{0.38f, 0.41f, 0.44f} : new float[]{0.28f, 0.29f, 0.26f});
        float[] peakCol = alpine
                ? new float[]{0.56f, 0.64f, 0.72f}
                : ("ch4".equals(ch) ? new float[]{0.58f, 0.60f, 0.63f} : new float[]{0.46f, 0.42f, 0.36f});

        int segs = 72;
        float innerRx = EraWorldBuilder.MAP_W * 0.50f;
        float innerRz = EraWorldBuilder.MAP_D * 0.50f;
        float outerRx = SKIRT_HALF_W;
        float outerRz = SKIRT_HALF_D;

        Random rnd = new Random(alpine ? 1993L : 1553L);
        float[] ridgeHeights = new float[segs + 1];
        for (int i = 0; i < segs; i++) {
            float a = (i / (float) segs) * (float) Math.PI * 2.0f;
            float wave = (float) (Math.sin(a * 5.0) * 0.4 + Math.cos(a * 11.0 + 1.2) * 0.3 + Math.sin(a * 19.0) * 0.2);
            // Keep mountain ring high for Hakkari landlocked border, gentler hazy distant coast for Ottoman seas!
            ridgeHeights[i] = alpine
                    ? Math.max(2.5f, 11.5f + wave * 8.5f + rnd.nextFloat() * 3.0f)
                    : Math.max(-0.4f, (Math.sin(a * 3.0 - 0.6) > -0.15 ? 4.2f + wave * 3.2f : -0.3f));
        }
        ridgeHeights[segs] = ridgeHeights[0];

        // 3 radial rings: playable border -> misty mid-shelf -> distant horizon peaks/sea skirt
        for (int r = 0; r < 2; r++) {
            float t0 = r == 0 ? 0.98f : 1.75f;
            float t1 = r == 0 ? 1.75f : 3.45f;
            for (int i = 0; i < segs; i++) {
                double a0 = (i / (double) segs) * Math.PI * 2.0;
                double a1 = ((i + 1) / (double) segs) * Math.PI * 2.0;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
                float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

                float x00 = c0 * innerRx * t0, z00 = s0 * innerRz * t0;
                float x10 = c1 * innerRx * t0, z10 = s1 * innerRz * t0;
                float x01 = c0 * Math.min(outerRx, innerRx * t1), z01 = s0 * Math.min(outerRz, innerRz * t1);
                float x11 = c1 * Math.min(outerRx, innerRx * t1), z11 = s1 * Math.min(outerRz, innerRz * t1);

                float y00 = r == 0 ? -0.38f : ridgeHeights[i] * 0.45f;
                float y10 = r == 0 ? -0.38f : ridgeHeights[i + 1] * 0.45f;
                float y01 = r == 0 ? ridgeHeights[i] * 0.45f : ridgeHeights[i] * 1.15f;
                float y11 = r == 0 ? ridgeHeights[i + 1] * 0.45f : ridgeHeights[i + 1] * 1.15f;

                float mixT = r == 0 ? 0.25f : 0.78f;
                float cr = lowCol[0] * (1f - mixT) + peakCol[0] * mixT;
                float cg = lowCol[1] * (1f - mixT) + peakCol[1] * mixT;
                float cb = lowCol[2] * (1f - mixT) + peakCol[2] * mixT;
                // Outward upward CCW facing
                mb.quad(x00, y00, z00, x01, y01, z01, x11, y11, z11, x10, y10, z10, cr, cg, cb);
            }
        }
        return mb.build();
    }

    /** Multi-species forest scatter (Mediterranean cypresses near cities/coasts, broad oaks, pines, snow spruces). */
    public static Map<Historical3DAssetBuilder.TreeSpecies, float[]> buildMultiSpeciesForest(
            String chapterId, WarMapLayout.MapProfile profile, TerrainGrid grid, int totalBudget) {
        Map<Historical3DAssetBuilder.TreeSpecies, float[]> out = new EnumMap<>(Historical3DAssetBuilder.TreeSpecies.class);
        if (grid == null || totalBudget <= 0) {
            return out;
        }
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        float maxH = EraWorldBuilder.maxHeightFor(profile);

        List<float[]> hubs = new ArrayList<>();
        float[] amasyaBox = null;
        for (HistoricalGazetteer.GeoPlace place : HistoricalGazetteer.placesFor(profile).values()) {
            WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(profile, place.key());
            if (rc == null) continue;
            float r = rc.capital() ? 6.6f : (rc.commandHq() ? 4.8f : 3.9f);
            float hx = EraWorldBuilder.worldXFromNx(rc.nx());
            float hz = EraWorldBuilder.worldZFromNz(rc.nz());
            hubs.add(new float[]{hx, hz, r * r});
            if ("ch1".equals(ch) && "Amasya".equalsIgnoreCase(place.key())) {
                amasyaBox = new float[]{hx, hz};
            }
        }

        List<Float> cypress = new ArrayList<>();
        List<Float> oak = new ArrayList<>();
        List<Float> pine = new ArrayList<>();
        List<Float> snowSpruce = new ArrayList<>();

        Random rnd = new Random(1541L + ch.hashCode() * 17L);
        int placed = 0;
        int tries = 0;
        float minH = "ch5".equals(ch) ? 0.14f : 0.055f;
        float maxTreeH = "ch5".equals(ch) ? 0.44f : ("ch4".equals(ch) ? 0.56f : 0.62f);

        int effectiveBudget = (profile == WarMapLayout.MapProfile.OTTOMAN_GRAND)
                ? Math.max(1, (int) Math.round(totalBudget * 0.65))
                : totalBudget;
        while (placed < effectiveBudget && tries < effectiveBudget * 64) {
            tries++;
            double nx = (rnd.nextDouble() * 1.90) - 0.95;
            double nz = (rnd.nextDouble() * 1.88) - 0.94;
            double h = grid.sampleHeightNormalized(nx, nz);
            if (h < minH || h > maxTreeH) continue;
            if (isAridDesert(profile, nx, nz, h)) continue;
            int rows = grid.getRows(), cols = grid.getCols();
            int gr = Math.max(0, Math.min(rows - 1, (int) Math.round((nz + 1.0) * 0.5 * (rows - 1))));
            int gc = Math.max(0, Math.min(cols - 1, (int) Math.round((nx + 1.0) * 0.5 * (cols - 1))));
            if (!grid.isLand(gr, gc)
                    || !grid.isLand(Math.max(0, gr - 1), gc) || !grid.isLand(Math.min(rows - 1, gr + 1), gc)
                    || !grid.isLand(gr, Math.max(0, gc - 1)) || !grid.isLand(gr, Math.min(cols - 1, gc + 1))) {
                continue;
            }
            float wx = EraWorldBuilder.worldXFromNx(nx);
            float wz = EraWorldBuilder.worldZFromNz(nz);
            boolean insideCity = false;
            boolean nearCity = false;
            for (float[] hub : hubs) {
                float dx = wx - hub[0], dz = wz - hub[1];
                float d2 = dx * dx + dz * dz;
                if (d2 < hub[2]) { insideCity = true; break; }
                if (d2 < hub[2] * 2.6f) { nearCity = true; }
            }
            if (insideCity) continue;
            // Clear elongated Amasya Yeşilırmak valley so ZERO trees ever spawn in river, bridge, or depot!
            if (amasyaBox != null && Math.abs(wx - amasyaBox[0]) < 7.6f && Math.abs(wz - (amasyaBox[1] + 0.8f)) < 5.6f) {
                continue;
            }

            float wy = (float) (Math.pow(h, 0.90) * maxH) - 0.14f;
            float scale = ("ch5".equals(ch) ? 0.52f : 0.68f) + rnd.nextFloat() * 0.72f;

            // Elevation- & era-gated biome selection!
            List<Float> target;
            if ("ch5".equals(ch)) {
                target = h > 0.30 ? snowSpruce : pine;
            } else if ("ch4".equals(ch)) {
                // Trabzon coast (low elev) stays green pine/oak; snow spruce ONLY on high eastern Anatolian plateau (>= 37.1°N)!
                double lat = DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT
                        - (nz + 1.0) * 0.5 * (DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT - DigitalTwinTerrainLoader.OTTOMAN_MIN_LAT);
                boolean easternHigh = nx > 0.20 && lat >= 37.1 && MapSnow.coverage(nx, nz, h, false, true) > 0.5;
                target = easternHigh ? snowSpruce : (h < 0.16 && rnd.nextFloat() < 0.45f ? oak : pine);
            } else {
                if (nearCity && rnd.nextFloat() < 0.55f) {
                    target = cypress;
                } else if (h < 0.20 && rnd.nextFloat() < 0.52f) {
                    target = oak;
                } else {
                    target = (rnd.nextFloat() < 0.22f) ? cypress : pine;
                }
            }
            target.add(wx); target.add(wy); target.add(wz); target.add(scale);
            placed++;
        }

        if (!cypress.isEmpty()) out.put(Historical3DAssetBuilder.TreeSpecies.CYPRESS, toF(cypress));
        if (!oak.isEmpty()) out.put(Historical3DAssetBuilder.TreeSpecies.OAK, toF(oak));
        if (!pine.isEmpty()) out.put(Historical3DAssetBuilder.TreeSpecies.PINE, toF(pine));
        if (!snowSpruce.isEmpty()) out.put(Historical3DAssetBuilder.TreeSpecies.SNOW_SPRUCE, toF(snowSpruce));
        return out;
    }

    /** Translucent conical searchlight beam mesh originating at (0,0,0) sweeping forward along +Z & down. */
    private static EraWorldBuilder.MeshCpuData buildSearchlightConeMesh() {
        Historical3DAssetBuilder.MeshBuilder mb = new Historical3DAssetBuilder.MeshBuilder();
        int segs = 12;
        float len = SEARCHLIGHT_LENGTH, rEnd = SEARCHLIGHT_END_RADIUS, drop = SEARCHLIGHT_END_DROP;
        for (int i = 0; i < segs; i++) {
            double a0 = (i / (double) segs) * Math.PI * 2.0;
            double a1 = ((i + 1) / (double) segs) * Math.PI * 2.0;
            float x0 = (float) Math.cos(a0) * rEnd, y0 = drop + (float) Math.sin(a0) * rEnd * SEARCHLIGHT_VERT_RATIO;
            float x1 = (float) Math.cos(a1) * rEnd, y1 = drop + (float) Math.sin(a1) * rEnd * SEARCHLIGHT_VERT_RATIO;
            mb.tri(0f, 0f, 0f, x1, y1, len, x0, y0, len, 0.96f, 0.98f, 0.85f);
        }
        return mb.build();
    }

    /** Transforms a local searchlight cone point (lx, ly, lz) into world space using the renderer's yaw matrix. */
    public static float[] transformSearchlightLocalPoint(SearchlightCone sl, float yawRad,
                                                         float lx, float ly, float lz) {
        float c = (float) Math.cos(yawRad);
        float s = (float) Math.sin(yawRad);
        return new float[]{
                sl.x() + c * lx + s * lz,
                sl.y() + ly,
                sl.z() - s * lx + c * lz
        };
    }

    /** Deterministic CPU mirror of SEARCHLIGHT_FS terrain ridge occlusion along the ray from apex to worldPos. */
    public static float sampleSearchlightOcclusion(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                                   float apexX, float apexY, float apexZ,
                                                   float worldX, float worldY, float worldZ) {
        return sampleSearchlightOcclusion(grid, EraWorldBuilder.maxHeightFor(profile),
                apexX, apexY, apexZ, worldX, worldY, worldZ);
    }

    static float sampleSearchlightOcclusion(TerrainGrid grid, float maxTerrainH,
                                            float apexX, float apexY, float apexZ,
                                            float worldX, float worldY, float worldZ) {
        if (grid == null) {
            return 1.0f;
        }
        float dx = worldX - apexX;
        float dy = worldY - apexY;
        float dz = worldZ - apexZ;
        float segLen = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (segLen <= SEARCHLIGHT_TURRET_CLEARANCE) {
            return 1.0f;
        }
        float invSeg = 1.0f / segLen;
        float dirX = dx * invSeg;
        float dirY = dy * invSeg;
        float dirZ = dz * invSeg;
        float marchSpan = (SEARCHLIGHT_LENGTH + 0.40f) - SEARCHLIGHT_TURRET_CLEARANCE;
        float prevD = SEARCHLIGHT_TURRET_CLEARANCE;
        float prevMin = sampleSearchlightClearanceAt(grid, maxTerrainH, apexX, apexY, apexZ, dirX, dirY, dirZ, prevD);
        float minClear = prevMin;
        for (int i = 1; i < SEARCHLIGHT_RAY_STEPS; i++) {
            if (prevMin <= SEARCHLIGHT_OCCLUSION_MIN_CLEAR) {
                minClear = prevMin;
                break;
            }
            float uStep = i / (float) (SEARCHLIGHT_RAY_STEPS - 1);
            float d = SEARCHLIGHT_TURRET_CLEARANCE + marchSpan * uStep;
            float nextMin = Math.min(prevMin,
                    sampleSearchlightClearanceAt(grid, maxTerrainH, apexX, apexY, apexZ, dirX, dirY, dirZ, d));
            if (d >= segLen || i == SEARCHLIGHT_RAY_STEPS - 1) {
                float alpha = Math.max(0.0f, Math.min(1.0f, (segLen - prevD) / Math.max(d - prevD, 1e-4f)));
                minClear = prevMin + (nextMin - prevMin) * alpha;
                break;
            }
            prevD = d;
            prevMin = nextMin;
            minClear = prevMin;
        }
        float rawOcc = smoothstep(SEARCHLIGHT_OCCLUSION_MIN_CLEAR, SEARCHLIGHT_OCCLUSION_MAX_CLEAR, minClear);
        float rayWeight = smoothstep(SEARCHLIGHT_TURRET_CLEARANCE, SEARCHLIGHT_BLEND_END, segLen);
        float occ = 1.0f + (rawOcc - 1.0f) * rayWeight;
        return occ <= 0.001f ? 0.0f : occ;
    }

    private static float sampleSearchlightClearanceAt(TerrainGrid grid, float maxTerrainH,
                                                      float apexX, float apexY, float apexZ,
                                                      float dirX, float dirY, float dirZ, float dist) {
        float px = apexX + dirX * dist;
        float py = apexY + dirY * dist;
        float pz = apexZ + dirZ * dist;
        double u = Math.max(0.0, Math.min(1.0, px / (double) EraWorldBuilder.MAP_W + 0.5));
        double v = Math.max(0.0, Math.min(1.0, pz / (double) EraWorldBuilder.MAP_D + 0.5));
        float hn = sampleGridHeightNorm(grid, u, v);
        float clear = py - searchlightTerrainY(hn, maxTerrainH);
        if (clear > SEARCHLIGHT_OCCLUSION_MIN_CLEAR && clear < SEARCHLIGHT_RIDGE_GUARD_CLEAR) {
            double du = 0.5 / Math.max(1, grid.getCols());
            double dv = 0.5 / Math.max(1, grid.getRows());
            float hNW = sampleGridHeightNorm(grid, u - du, v - dv);
            float hNE = sampleGridHeightNorm(grid, u + du, v - dv);
            float hSW = sampleGridHeightNorm(grid, u - du, v + dv);
            float hSE = sampleGridHeightNorm(grid, u + du, v + dv);
            float antiN = Math.max(0.0f, 0.5f * (hNE + hSW) - 0.5f * (hNW + hSE));
            float lapN = Math.max(0.0f, hn - 0.25f * (hNW + hNE + hSW + hSE));
            float delta = antiN * SEARCHLIGHT_ANTI_DIAG_WEIGHT + lapN * SEARCHLIGHT_CREST_WEIGHT;
            if (delta > 1e-5f) {
                clear = py - searchlightTerrainY(Math.min(1.0f, hn + delta), maxTerrainH);
            }
        }
        return clear;
    }

    private static float sampleGridHeightNorm(TerrainGrid grid, double u, double v) {
        double cu = Math.max(0.0, Math.min(1.0, u));
        double cv = Math.max(0.0, Math.min(1.0, v));
        return (float) Math.max(0.0, Math.min(1.0, grid.sampleHeightNormalized(cu * 2.0 - 1.0, cv * 2.0 - 1.0)));
    }

    private static float searchlightTerrainY(float hn, float maxTerrainH) {
        return (float) Math.pow(Math.max(hn, 1e-5f), 0.90) * maxTerrainH;
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = Math.max(0.0f, Math.min(1.0f, (x - edge0) / (edge1 - edge0)));
        return t * t * (3.0f - 2.0f * t);
    }

    /** Builds a glowing dotted Bezier campaign arc mesh connecting active HQ to focus region in GL mode. */
    public static EraWorldBuilder.MeshCpuData buildCampaignArcMesh(
            String fromRegion, String toRegion, WarMapLayout.MapProfile profile, TerrainGrid grid) {
        if (fromRegion == null || toRegion == null || fromRegion.equalsIgnoreCase(toRegion) || grid == null) {
            return null;
        }
        WarMapLayout.RegionCoord a = WarMapLayout.coordFor(profile, fromRegion);
        WarMapLayout.RegionCoord b = WarMapLayout.coordFor(profile, toRegion);
        if (a == null || b == null) {
            return null;
        }
        Historical3DAssetBuilder.MeshBuilder mb = new Historical3DAssetBuilder.MeshBuilder();
        float ax = EraWorldBuilder.worldXFromNx(a.nx()), az = EraWorldBuilder.worldZFromNz(a.nz());
        float ay = EraWorldBuilder.worldYAt(grid, profile, a.nx(), a.nz()) + 1.8f;
        float bx = EraWorldBuilder.worldXFromNx(b.nx()), bz = EraWorldBuilder.worldZFromNz(b.nz());
        float by = EraWorldBuilder.worldYAt(grid, profile, b.nx(), b.nz()) + 1.8f;
        float dist = (float) Math.hypot(bx - ax, bz - az);
        float apex = Math.min(11.5f, Math.max(4.5f, dist * 0.24f));
        int steps = 28;
        for (int i = 1; i < steps; i++) {
            float t = i / (float) steps;
            float x = ax + (bx - ax) * t;
            float z = az + (bz - az) * t;
            float y = ay + (by - ay) * t + (float) Math.sin(t * Math.PI) * apex;
            float rad = (i % 4 == 0) ? 0.34f : 0.20f;
            mb.ellipsoid(x, y, z, rad, rad * 0.72f, rad, 6, 4, 0.99f, 0.85f, 0.36f);
        }
        return mb.build();
    }

    static boolean isAridDesert(WarMapLayout.MapProfile profile, double nx, double nz, double hNorm) {
        if (profile != WarMapLayout.MapProfile.OTTOMAN_GRAND) return false;
        double lon = DigitalTwinTerrainLoader.OTTOMAN_MIN_LON
                + (nx + 1.0) * 0.5 * (DigitalTwinTerrainLoader.OTTOMAN_MAX_LON - DigitalTwinTerrainLoader.OTTOMAN_MIN_LON);
        double lat = DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT
                - (nz + 1.0) * 0.5 * (DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT - DigitalTwinTerrainLoader.OTTOMAN_MIN_LAT);
        if (lon < 34.8 && lat < 31.8) return true; // Sahara / Libya / Egypt desert
        if (lon >= 34.8 && lat < 30.2) return true; // Arabian / Hejaz / Red Sea desert
        return lon >= 37.2 && lon <= 45.8 && lat >= 30.2 && lat < 34.5 && hNorm < 0.24; // Interior Syrian/Iraqi steppe desert
    }

    static boolean isLandAt(TerrainGrid grid, double nx, double nz) {
        if (grid == null) return true;
        int rows = grid.getRows(), cols = grid.getCols();
        int gr = Math.max(0, Math.min(rows - 1, (int) Math.round((nz + 1.0) * 0.5 * (rows - 1))));
        int gc = Math.max(0, Math.min(cols - 1, (int) Math.round((nx + 1.0) * 0.5 * (cols - 1))));
        return grid.isLand(gr, gc);
    }

    static boolean isLandWorld(TerrainGrid grid, WarMapLayout.MapProfile profile, float wx, float wz) {
        if (grid == null || profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS) return true;
        return isLandAt(grid, EraWorldBuilder.nxFromWorldX(wx), EraWorldBuilder.nzFromWorldZ(wz));
    }

    static float[] snapToNearestLand(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                     float wx, float wz, float maxRadius) {
        if (grid == null || profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS) {
            return new float[]{wx, wz};
        }
        double nx = EraWorldBuilder.nxFromWorldX(wx), nz = EraWorldBuilder.nzFromWorldZ(wz);
        if (isLandAt(grid, nx, nz) && grid.sampleHeightNormalized(nx, nz) >= 0.02) {
            return new float[]{wx, wz};
        }
        for (float r = 0.4f; r <= maxRadius; r += 0.4f) {
            for (int i = 0; i < 16; i++) {
                double ang = (i / 16.0) * Math.PI * 2.0;
                float cx = wx + (float) Math.cos(ang) * r;
                float cz = wz + (float) Math.sin(ang) * r;
                double cnx = EraWorldBuilder.nxFromWorldX(cx), cnz = EraWorldBuilder.nzFromWorldZ(cz);
                if (Math.abs(cnx) <= 0.99 && Math.abs(cnz) <= 0.99
                        && isLandAt(grid, cnx, cnz)
                        && grid.sampleHeightNormalized(cnx, cnz) >= 0.02) {
                    return new float[]{cx, cz};
                }
            }
        }
        return new float[]{wx, wz};
    }

    static float groundedY(TerrainGrid grid, WarMapLayout.MapProfile profile,
                           float wx, float wz, float fallbackY) {
        return Math.max(fallbackY, sampleY(grid, profile, wx, wz, fallbackY));
    }

    public static float lowestCornerY(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                      float wx, float wz, float halfW, float halfD) {
        if (grid == null) return 0f;
        float yC = sampleY(grid, profile, wx, wz, 0f);
        float y1 = sampleY(grid, profile, wx - halfW, wz - halfD, yC);
        float y2 = sampleY(grid, profile, wx + halfW, wz - halfD, yC);
        float y3 = sampleY(grid, profile, wx - halfW, wz + halfD, yC);
        float y4 = sampleY(grid, profile, wx + halfW, wz + halfD, yC);
        return Math.min(yC, Math.min(Math.min(y1, y2), Math.min(y3, y4)));
    }

    private static float sampleY(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                 float wx, float wz, float fallback) {
        if (grid == null) return fallback;
        return EraWorldBuilder.worldYAt(grid, profile,
                EraWorldBuilder.nxFromWorldX(wx), EraWorldBuilder.nzFromWorldZ(wz));
    }

    private static double quadBez(double p0, double p1, double p2, double t) {
        double omt = 1.0 - t;
        return omt * omt * p0 + 2.0 * omt * t * p1 + t * t * p2;
    }

    private static float[] toF(List<Float> l) {
        float[] a = new float[l.size()];
        for (int i = 0; i < l.size(); i++) a[i] = l.get(i);
        return a;
    }
}
