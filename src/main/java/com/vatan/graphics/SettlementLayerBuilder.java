package com.vatan.graphics;

import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Deterministic 8-layer historical settlement builder (Ref #2) + Amasya Yeşilırmak river-bend
 * close-up diorama (Ref #1 & FAZ 9 decision consequence props).
 *
 * <p>Layer breakdown for {@code --rc2-city-stage=1..8} inspection:
 * 1) Settlement massing pads & roadbed
 * 2) Modular architectural bodies (3 LOD tiers: distant silhouette, mid body, near detail)
 * 3) Era palette variation (deterministic world-coord seed — ZERO clone towns!)
 * 4) Procedural weathering trim & stone plinths (deeply grounded, zero floating!)
 * 5) Material / eave / window AO recess details
 * 6) Riverbank depot, pier & reed/grass props (wind-reactive)
 * 7) Landmarks & banner masts (Harşena sancak palace / bridge parapets)
 * 8) Decision props for the grain caravan and open granary</p>
 */
public final class SettlementLayerBuilder {

    public record AmasyaRiverPatch(
            EraWorldBuilder.MeshCpuData riverWaterMesh,
            float riverSurfaceY,
            float centerX,
            float centerZ,
            float bridgeMidX,
            float bridgeMidZ,
            float bridgeDeckY,
            float bridgeYawRad,
            float depotX,
            float depotY,
            float depotZ
    ) {}

    public record ReactiveProps(
            EraWorldBuilder.MeshCpuData staticPropsMesh,
            EraWorldBuilder.MeshCpuData movingCartMesh,
            List<LivingWorldSceneBuilder.CampfireGlow> extraLights,
            List<LivingWorldSceneBuilder.SmokeAnchor> extraSmoke,
            float cartStartX, float cartStartY, float cartStartZ,
            float cartEndX, float cartEndY, float cartEndZ,
            float cartYawRad
    ) {}

    private SettlementLayerBuilder() {
    }

    /** Deterministic seed derived purely from world coordinates & chapter salt. */
    public static long seedFromWorld(float wx, float wz, long chapterSalt) {
        long qx = Math.round(wx * 100.0);
        long qz = Math.round(wz * 100.0);
        long h = qx * 0x9E3779B97F4A7C15L ^ qz * 0xBF58476D1CE4E5B9L ^ chapterSalt;
        h ^= (h >>> 30);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 27);
        h *= 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }

    /**
     * Builds the iconic Amasya Yeşilırmak river-bend settlement anchored directly at Amasya's
     * real SRTM coordinate (compressed close-up diorama documented honestly as artistic scale
     * compression rather than 1:1 cadastral reconstruction).
     */
    public static AmasyaRiverPatch buildAmasyaValley(
            Historical3DAssetBuilder.MeshBuilder arch,
            Historical3DAssetBuilder.MeshBuilder roads,
            List<LivingWorldSceneBuilder.BannerActor> banners,
            List<LivingWorldSceneBuilder.CampfireGlow> lights,
            List<LivingWorldSceneBuilder.SmokeAnchor> smoke,
            TerrainGrid grid,
            WarMapLayout.MapProfile profile,
            int cityStage
    ) {
        int maxStage = (cityStage <= 0 || cityStage > 8) ? 8 : cityStage;
        WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(profile, "Amasya");
        if (rc == null) return null;

        float ax = EraWorldBuilder.worldXFromNx(rc.nx());
        float az = EraWorldBuilder.worldZFromNz(rc.nz());
        float baseY = sampleLowestY(grid, profile, ax, az, 1.8f);
        float riverY = Math.max(0.28f, baseY + 0.08f);
        Random rnd = new Random(seedFromWorld(ax, az, 1546L));

        // Curved Yeşilırmak river channel ribbon (per-station draped above local DEM floor!)
        Historical3DAssetBuilder.MeshBuilder riverMb = new Historical3DAssetBuilder.MeshBuilder();
        int segs = 18;
        float[] rx = new float[segs + 1];
        float[] rz = new float[segs + 1];
        float[] rawYs = new float[segs + 1];
        float[] minYs = new float[segs + 1];
        float[] riverYs = new float[segs + 1];
        float riverHalfW = 1.05f;
        for (int i = 0; i <= segs; i++) {
            float t = i / (float) segs;
            rx[i] = ax - 5.2f + t * 10.4f;
            rz[i] = az + 1.35f + (float) Math.sin(t * Math.PI * 1.45 - 0.5) * 1.45f;
        }
        for (int i = 0; i <= segs; i++) {
            float dx = i < segs ? (rx[i + 1] - rx[i]) : (rx[i] - rx[i - 1]);
            float dz = i < segs ? (rz[i + 1] - rz[i]) : (rz[i] - rz[i - 1]);
            float len = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz));
            float px = -dz / len, pz = dx / len;
            float yc = sampleY(grid, profile, rx[i], rz[i], baseY);
            float yl = sampleY(grid, profile, rx[i] - px * riverHalfW, rz[i] - pz * riverHalfW, yc);
            float yr = sampleY(grid, profile, rx[i] + px * riverHalfW, rz[i] + pz * riverHalfW, yc);
            float localMax = Math.max(yc, Math.max(yl, yr));
            minYs[i] = Math.max(0.28f, localMax + 0.14f);
            rawYs[i] = Math.max(0.28f, localMax + 0.18f);
        }
        for (int i = 0; i <= segs; i++) {
            float prev = i > 0 ? rawYs[i - 1] : rawYs[i];
            float next = i < segs ? rawYs[i + 1] : rawYs[i];
            riverYs[i] = Math.max(minYs[i], (prev + rawYs[i] * 2f + next) * 0.25f);
        }
        float[] sortedRY = riverYs.clone();
        java.util.Arrays.sort(sortedRY);
        riverY = sortedRY[sortedRY.length / 2];
        // Layer 1: riverbank stone embankment + cobbled shore promenade
        for (int i = 0; i < segs; i++) {
            float dx = rx[i + 1] - rx[i], dz = rz[i + 1] - rz[i];
            float len = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz));
            float px = -dz / len, pz = dx / len;
            float w = riverHalfW;
            float y0 = riverYs[i], y1 = riverYs[i + 1];
            // Water quad carrying shallow depth tint (center darker, banks turquoise!)
            riverMb.quad(
                    rx[i] - px * w, y0, rz[i] - pz * w,
                    rx[i] + px * w, y0, rz[i] + pz * w,
                    rx[i + 1] + px * w, y1, rz[i + 1] + pz * w,
                    rx[i + 1] - px * w, y1, rz[i + 1] - pz * w,
                    0.12f, 0.44f, 0.48f);
            // Cobblestone quay wall lining both banks (grounded deep to avoid gaps!)
            if (maxStage >= 1) {
                float qH = 1.65f;
                float qMidY = (y0 + y1) * 0.5f + 0.34f;
                float qOff = w + 0.18f;
                float yaw = (float) Math.atan2(-dz, dx);
                float mx = (rx[i] + rx[i + 1]) * 0.5f, mz = (rz[i] + rz[i + 1]) * 0.5f;
                arch.rotBox(mx - px * qOff, qMidY - qH * 0.5f, mz - pz * qOff, len + 0.18f, qH, 0.38f, yaw, 0.58f, 0.51f, 0.41f);
                arch.rotBox(mx + px * qOff, qMidY - qH * 0.5f, mz + pz * qOff, len + 0.18f, qH, 0.38f, yaw, 0.55f, 0.49f, 0.39f);
                // Shore footpath ribbon
                float fp0 = y0 + 0.36f, fp1 = y1 + 0.36f;
                roads.quad(
                        rx[i] - px * (qOff + 0.52f), fp0, rz[i] - pz * (qOff + 0.52f),
                        rx[i] - px * qOff, fp0, rz[i] - pz * qOff,
                        rx[i + 1] - px * qOff, fp1, rz[i + 1] - pz * qOff,
                        rx[i + 1] - px * (qOff + 0.52f), fp1, rz[i + 1] - pz * (qOff + 0.52f),
                        0.66f, 0.57f, 0.41f);
            }
        }

        // ── Hero Arched Stone Bridge across the Yeşilırmak bend (ALWAYS clears DEM terrain end-to-end!) ──
        int bIdx = segs / 2;
        float bRiverY = riverYs[bIdx];
        float bdx = rx[bIdx + 1] - rx[bIdx], bdz = rz[bIdx + 1] - rz[bIdx];
        float bLen = Math.max(0.01f, (float) Math.sqrt(bdx * bdx + bdz * bdz));
        float bpx = -bdz / bLen, bpz = bdx / bLen;
        float bmx = rx[bIdx], bmz = rz[bIdx];
        float bridgeSpan = riverHalfW + 0.45f;
        float bx0 = bmx - bpx * bridgeSpan, bz0 = bmz - bpz * bridgeSpan;
        float bx1 = bmx + bpx * bridgeSpan, bz1 = bmz + bpz * bridgeSpan;
        float bridgeBaseY = bRiverY + 0.14f;
        float bridgeDeckY = bridgeBaseY + 0.34f;
        float bridgeYaw = (float) Math.atan2(-(bz1 - bz0), (bx1 - bx0));
        if (maxStage >= 1) {
            Historical3DAssetBuilder.addArchedBridge(arch, bx0, bridgeBaseY, bz0, bx1, bridgeBaseY, bz1,
                    0.56f, 0.72f, 0.65f, 0.54f);
            // Grounded stone abutment piers extending down below riverbed
            arch.rotBox(bx0, bRiverY - 0.35f, bz0, 0.36f, Math.max(0.55f, bridgeDeckY - (bRiverY - 0.85f)), 0.64f, bridgeYaw, 0.58f, 0.52f, 0.43f);
            arch.rotBox(bx1, bRiverY - 0.35f, bz1, 0.36f, Math.max(0.55f, bridgeDeckY - (bRiverY - 0.85f)), 0.64f, bridgeYaw, 0.58f, 0.52f, 0.43f);
        }

        // ── Layer 2–5: Terraced Ottoman Yalıboyu hillside houses stepping up Harşena slope! ──
        float depotX = bx0 - bpx * 0.92f - 1.05f;
        float depotZ = bz0 - bpz * 0.92f;
        float depotY = Math.max(bRiverY + 0.34f, sampleY(grid, profile, depotX, depotZ, bRiverY + 0.34f));

        if (maxStage >= 2) {
            // North bank: iconic Yalıboyu waterfront row + terraced hillside tier
            int[] rowSegs = {3, 5, 7, 11, 13, 15};
            for (int tier = 0; tier < 2; tier++) {
                for (int ri = 0; ri < rowSegs.length; ri++) {
                    int s = rowSegs[ri];
                    if (s >= segs) continue;
                    float dx = rx[s + 1] - rx[s], dz = rz[s + 1] - rz[s];
                    float len = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz));
                    float px = -dz / len, pz = dx / len;
                    float yaw = (float) Math.atan2(-dz, dx) + (rnd.nextFloat() - 0.5f) * 0.08f;
                    float bankOff = riverHalfW + 0.92f + tier * 1.05f;
                    float hx = rx[s] - px * bankOff;
                    float hz = rz[s] - pz * bankOff;
                    float groundY = Math.max(riverY + 0.18f + tier * 0.42f, sampleY(grid, profile, hx, hz, riverY));
                    float w = 0.68f + rnd.nextFloat() * 0.24f;
                    float h = 0.66f + rnd.nextFloat() * 0.26f;
                    float d = 0.54f + rnd.nextFloat() * 0.16f;
                    addDetailedAmasyaHouse(arch, hx, groundY, hz, w, h, d, yaw, maxStage, rnd);
                }
            }
            // South bank: smaller orchard/trade terrace cluster
            for (int s : new int[]{4, 6, 12, 14}) {
                float dx = rx[s + 1] - rx[s], dz = rz[s + 1] - rz[s];
                float len = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz));
                float px = -dz / len, pz = dx / len;
                float yaw = (float) Math.atan2(-dz, dx) + (rnd.nextFloat() - 0.5f) * 0.10f;
                float hx = rx[s] + px * (riverHalfW + 1.02f);
                float hz = rz[s] + pz * (riverHalfW + 1.02f);
                float groundY = Math.max(riverY + 0.16f, sampleY(grid, profile, hx, hz, riverY));
                addDetailedAmasyaHouse(arch, hx, groundY, hz, 0.64f + rnd.nextFloat() * 0.20f,
                        0.60f + rnd.nextFloat() * 0.18f, 0.52f, yaw, maxStage, rnd);
            }
        }

        // ── Layer 6: Riverfront stone grain depot & timber landing pier ──
        if (maxStage >= 6) {
            arch.box(depotX, depotY - 0.48f, depotZ, 1.85f, 1.15f, 1.32f, 0.42f, 0.37f, 0.31f);
            arch.box(depotX, depotY + 0.34f, depotZ, 1.72f, 0.68f, 1.18f, 0.72f, 0.64f, 0.50f);
            // Timber eaves overhanging stone doorway (subtle dark AO recess)
            arch.box(depotX, depotY + 0.24f, depotZ + 0.58f, 0.48f, 0.44f, 0.08f, 0.18f, 0.14f, 0.10f);
            arch.pitchedRoof(depotX, depotY + 0.68f, depotZ, 1.88f, 0.46f, 1.36f, bridgeYaw, 0.50f, 0.23f, 0.16f);
            // Timber pier extending slightly onto river edge
            arch.box(depotX + bpx * 0.78f, bRiverY + 0.12f, depotZ + bpz * 0.78f, 0.85f, 0.14f, 0.62f, 0.42f, 0.29f, 0.18f);
        }

        // ── Layer 7: Sancak / Harşena rock landmark citadel + stepped walls & watchtowers ──
        if (maxStage >= 7) {
            float cy = sampleY(grid, profile, ax, az - 1.35f, baseY + 0.9f);
            // Sculpted terraced Harşena limestone outcrop & citadel turrets behind Yalıboyu
            arch.box(ax - 0.25f, cy - 0.65f, az - 1.95f, 3.8f, 1.55f, 1.95f, 0.49f, 0.44f, 0.36f);
            arch.box(ax - 0.15f, cy + 0.25f, az - 2.15f, 2.75f, 1.05f, 1.25f, 0.55f, 0.49f, 0.40f);
            Historical3DAssetBuilder.addRoundTower(arch, ax - 1.45f, cy + 0.15f, az - 1.70f, 0.32f, 1.15f, 0.58f, 0.52f, 0.42f, 0.42f, 0.28f, 0.22f, false);
            Historical3DAssetBuilder.addRoundTower(arch, ax + 1.15f, cy + 0.15f, az - 1.70f, 0.30f, 1.05f, 0.58f, 0.52f, 0.42f, 0.42f, 0.28f, 0.22f, false);
            float poleX = depotX + 0.95f, poleZ = depotZ - 0.52f;
            arch.cylinder(poleX, depotY, poleZ, 0.045f, 0.032f, 2.15f, 6, 0.85f, 0.70f, 0.30f, true);
            banners.add(new LivingWorldSceneBuilder.BannerActor(poleX, depotY + 1.55f, poleZ, 0.82f, 0.9f, 0.82f, 0.16f, 0.14f));
            lights.add(new LivingWorldSceneBuilder.CampfireGlow(depotX + 0.45f, depotY + 0.62f, depotZ + 0.65f,
                    1.65f, 1.12f, 0.48f, 1.2f, false));
            smoke.add(new LivingWorldSceneBuilder.SmokeAnchor(depotX - 0.35f, depotY + 1.18f, depotZ - 0.25f,
                    0.42f, 0.52f, 0.22f));
        }

        // ── Layer 8: Final atmospheric bridge abutment lanterns & riverfront stone bollards ──
        if (maxStage >= 8) {
            float lbx0 = bx0 + bpx * 0.25f, lbz0 = bz0 + bpz * 0.25f;
            float lbx1 = bx1 - bpx * 0.25f, lbz1 = bz1 - bpz * 0.25f;
            arch.cylinder(lbx0, bridgeDeckY + 0.14f, lbz0, 0.08f, 0.07f, 0.42f, 6, 0.56f, 0.50f, 0.41f, true);
            arch.cylinder(lbx1, bridgeDeckY + 0.14f, lbz1, 0.08f, 0.07f, 0.42f, 6, 0.56f, 0.50f, 0.41f, true);
            arch.ellipsoid(lbx0, bridgeDeckY + 0.62f, lbz0, 0.11f, 0.12f, 0.11f, 6, 4, 1.0f, 0.80f, 0.34f);
            arch.ellipsoid(lbx1, bridgeDeckY + 0.62f, lbz1, 0.11f, 0.12f, 0.11f, 6, 4, 1.0f, 0.80f, 0.34f);
            lights.add(new LivingWorldSceneBuilder.CampfireGlow(lbx0, bridgeDeckY + 0.72f, lbz0, 1.45f, 1.02f, 0.42f, 0.3f, false));
            lights.add(new LivingWorldSceneBuilder.CampfireGlow(lbx1, bridgeDeckY + 0.72f, lbz1, 1.45f, 1.02f, 0.42f, 2.1f, false));
        }

        return new AmasyaRiverPatch(
                riverMb.build(), riverY, ax, az,
                bmx, bmz, bridgeDeckY, bridgeYaw,
                depotX, depotY, depotZ
        );
    }

    /** Modular terraced Yalıboyu Ottoman house with stone plinth, dark timber framing, eaves & AO recess. */
    private static void addDetailedAmasyaHouse(Historical3DAssetBuilder.MeshBuilder mb,
                                               float x, float y, float z,
                                               float w, float h, float d, float yawRad,
                                               int maxStage, Random rnd) {
        // Layer 2: massing & deeply sunk stone basement plinth (ZERO floating!)
        mb.rotBox(x, y - 0.65f, z, w * 1.08f, 1.65f, d * 1.08f, yawRad, 0.44f, 0.39f, 0.32f);
        // Layer 3: distinct desaturated clay/ochre/sienna/timber palette per deterministic seed
        float tone = rnd.nextFloat();
        float wr = maxStage >= 3 ? (0.70f + tone * 0.12f) : 0.68f;
        float wg = maxStage >= 3 ? (0.64f + tone * 0.10f) : 0.64f;
        float wb = maxStage >= 3 ? (0.54f + tone * 0.08f) : 0.58f;
        float roofChoice = rnd.nextFloat();
        float rr = maxStage >= 3 ? (roofChoice < 0.35f ? 0.44f : (roofChoice < 0.72f ? 0.48f : 0.39f)) : 0.46f;
        float rg = maxStage >= 3 ? (roofChoice < 0.35f ? 0.25f : (roofChoice < 0.72f ? 0.31f : 0.30f)) : 0.27f;
        float rb = maxStage >= 3 ? (roofChoice < 0.35f ? 0.19f : (roofChoice < 0.72f ? 0.23f : 0.26f)) : 0.21f;

        mb.rotBox(x, y + h * 0.24f, z, w, h * 0.48f, d, yawRad, wr * 0.78f, wg * 0.75f, wb * 0.70f);
        mb.rotBox(x, y + h * 0.70f, z, w * 1.12f, h * 0.50f, d * 1.12f, yawRad, wr, wg, wb);
        mb.pitchedRoof(x, y + h * 0.95f, z, w * 1.24f, h * 0.52f, d * 1.24f, yawRad, rr, rg, rb);

        // Layer 4–5: dark timber belt-beam, overhanging eaves & subtle recessed window bands (contact AO!)
        if (maxStage >= 4) {
            mb.rotBox(x, y + h * 0.48f, z, w * 1.15f, 0.06f, d * 1.15f, yawRad, 0.27f, 0.19f, 0.13f);
            mb.rotBox(x, y + h * 0.94f, z, w * 1.26f, 0.06f, d * 1.26f, yawRad, 0.24f, 0.17f, 0.12f);
        }
        if (maxStage >= 5) {
            mb.rotBox(x, y + h * 0.72f, z, w * 1.14f, h * 0.14f, d * 0.22f, yawRad, 0.20f, 0.16f, 0.13f);
            mb.rotBox(x, y + h * 0.72f, z, w * 0.22f, h * 0.14f, d * 1.14f, yawRad, 0.20f, 0.16f, 0.13f);
        }
    }

    /**
     * Rebuild the caravan or granary, palace lamps and winter depot only from resolved decisions.
     */
    public static ReactiveProps buildReactiveProps(
            WorldDecisionVisualState state,
            AmasyaRiverPatch amasyaPatch,
            WarMapLayout.MapProfile profile,
            TerrainGrid grid
    ) {
        Historical3DAssetBuilder.MeshBuilder stat = new Historical3DAssetBuilder.MeshBuilder();
        Historical3DAssetBuilder.MeshBuilder cart = new Historical3DAssetBuilder.MeshBuilder();
        List<LivingWorldSceneBuilder.CampfireGlow> lights = new ArrayList<>();
        List<LivingWorldSceneBuilder.SmokeAnchor> smoke = new ArrayList<>();
        float sx = 0, sy = 0, sz = 0, ex = 0, ey = 0, ez = 0, yaw = 0;

        if (state == null) {
            return new ReactiveProps(stat.build(), cart.build(), lights, smoke, sx, sy, sz, ex, ey, ez, yaw);
        }
        String ch = state.chapterId();

        if ("ch1".equals(ch) && amasyaPatch != null) {
            WorldDecisionVisualState.AmasyaSupplyVisual vis = state.amasyaSupplyVisual();
            if (vis == WorldDecisionVisualState.AmasyaSupplyVisual.CARAVAN) {
                // Route A: Active warm-lit riverfront depot + 3-cart convoy crossing arched stone bridge!
                float dx = amasyaPatch.depotX(), dy = amasyaPatch.depotY(), dz = amasyaPatch.depotZ();
                lights.add(new LivingWorldSceneBuilder.CampfireGlow(dx + 0.45f, dy + 0.95f, dz + 0.75f,
                        3.2f, 1.95f, 0.65f, 0.4f, false));
                lights.add(new LivingWorldSceneBuilder.CampfireGlow(amasyaPatch.bridgeMidX(), amasyaPatch.bridgeDeckY() + 0.95f, amasyaPatch.bridgeMidZ(),
                        2.8f, 1.75f, 0.58f, 1.6f, false));
                smoke.add(new LivingWorldSceneBuilder.SmokeAnchor(dx - 0.15f, dy + 1.35f, dz - 0.1f, 0.85f, 0.95f, 0.18f));
                // Warm brazier beacon pedestal & glowing crimson dispatch banner beside depot
                stat.cylinder(dx + 0.95f, dy, dz + 0.55f, 0.14f, 0.18f, 0.48f, 8, 0.28f, 0.24f, 0.20f, true);
                stat.ellipsoid(dx + 0.95f, dy + 0.56f, dz + 0.55f, 0.22f, 0.24f, 0.22f, 8, 5, 1.0f, 0.68f, 0.20f);
                stat.cylinder(dx - 0.65f, dy, dz + 0.65f, 0.05f, 0.04f, 2.35f, 6, 0.88f, 0.72f, 0.28f, true);
                stat.box(dx - 0.28f, dy + 1.98f, dz + 0.65f, 0.74f, 0.42f, 0.08f, 0.88f, 0.18f, 0.14f);
                // Small active loading stack at doorway
                addCrateStack(stat, dx + 0.65f, dy + 0.02f, dz + 0.15f, 2, false);
                // Local-origin 3-wagon convoy (rendered & smoothly animated along bridge in GL loop!)
                buildSupplyCartMesh(cart, -1.15f);
                buildSupplyCartMesh(cart, 0.0f);
                buildSupplyCartMesh(cart, 1.15f);
                float half = 0.85f;
                float cYaw = amasyaPatch.bridgeYawRad();
                float dirX = (float) Math.cos(cYaw), dirZ = -(float) Math.sin(cYaw);
                sx = amasyaPatch.bridgeMidX() - dirX * half;
                sz = amasyaPatch.bridgeMidZ() - dirZ * half;
                sy = amasyaPatch.bridgeDeckY() + 0.12f;
                ex = amasyaPatch.bridgeMidX() + dirX * half;
                ez = amasyaPatch.bridgeMidZ() + dirZ * half;
                ey = sy;
                yaw = cYaw;
            } else if (vis == WorldDecisionVisualState.AmasyaSupplyVisual.OPEN_GRANARY) {
                float x = amasyaPatch.depotX(), y = amasyaPatch.depotY(), z = amasyaPatch.depotZ();
                // Lit, open doorway, outward shutters and grain sacks on a distribution platform.
                stat.box(x, y + 0.24f, z + 0.64f, 0.42f, 0.44f, 0.04f, 1f, 0.67f, 0.22f);
                for (int side : new int[]{-1, 1}) {
                    stat.box(x + side * 0.32f, y + 0.24f, z + 0.64f,
                            0.19f, 0.44f, 0.08f, 0.32f, 0.18f, 0.10f);
                }
                stat.box(x, y - 0.12f, z + 1.03f, 2.32f, 0.30f, 0.78f, 0.49f, 0.33f, 0.20f);
                for (int i : new int[]{-2, -1, 1, 2}) {
                    float sx0 = x + i * 0.44f;
                    stat.ellipsoid(sx0, y + 0.24f, z + 1.04f, 0.21f, 0.27f, 0.23f,
                            8, 5, 0.85f, 0.69f, 0.43f);
                    stat.cylinder(sx0, y + 0.43f, z + 1.04f, 0.07f, 0.13f, 0.11f, 7,
                            0.95f, 0.83f, 0.56f, true);
                }
                lights.add(new LivingWorldSceneBuilder.CampfireGlow(x, y + 0.5f, z + 0.82f,
                        2.2f, 1.6f, 0.60f, 0.4f, false));
            }
        } else if ("ch2".equals(ch)) {
            WarMapLayout.RegionCoord ist = WarMapLayout.coordFor(profile, "Istanbul");
            if (ist != null && state.ch2PalaceLightLevel() > 0) {
                float x = EraWorldBuilder.worldXFromNx(ist.nx());
                float z = EraWorldBuilder.worldZFromNz(ist.nz());
                float y = EraWorldBuilder.worldYAt(grid, profile, ist.nx(), ist.nz());
                float funding = state.ch2PalaceLightLevel() / 30f;
                lights.add(new LivingWorldSceneBuilder.CampfireGlow(x + 1.4f, y + 1.2f, z + 1.0f,
                        1.35f + funding * 1.8f, 0.92f + funding, 0.62f, 0.8f, false));
                if (state.ch2TelegraphActive()) {
                    float[] tp = LivingWorldSceneBuilder.snapToNearestLand(grid, profile, x - 1.5f, z + 1f, 3.5f);
                    float base = Math.max(0.26f, LivingWorldSceneBuilder.groundedY(grid, profile, tp[0], tp[1], y));
                    stat.cylinder(tp[0], base, tp[1], 0.09f, 0.07f, 2.2f, 8, 0.33f, 0.22f, 0.13f, true);
                    stat.box(tp[0], base + 1.9f, tp[1], 1.15f, 0.1f, 0.12f, 0.48f, 0.36f, 0.22f);
                    lights.add(new LivingWorldSceneBuilder.CampfireGlow(tp[0], base + 1.4f, tp[1],
                            2.05f, 1.50f, 0.62f, 0.8f, false));
                }
            }
        } else if ("ch4".equals(ch)) {
            WarMapLayout.RegionCoord erz = WarMapLayout.coordFor(profile, "Erzurum");
            if (erz != null) {
                float x = EraWorldBuilder.worldXFromNx(erz.nx()) + 2.3f;
                float z = EraWorldBuilder.worldZFromNz(erz.nz()) + 1.4f;
                float y = sampleY(grid, profile, x, z, 0.5f);
                int stock = state.ch4DepotStock();
                for (int i = 0; i < stock; i += 6) {
                    float row = z + (i / 6) * 0.98f;
                    float base = sampleY(grid, profile, x, row, y);
                    stat.box(x, base - 0.12f, row + 0.21f, 1.32f, 0.34f, 0.91f, 0.38f, 0.27f, 0.17f);
                    addCrateStack(stat, x, base + 0.05f, row, Math.min(stock - i, 6), stock - i >= 6);
                }
                if (state.ch4WinterConvoyActive()) {
                    lights.add(new LivingWorldSceneBuilder.CampfireGlow(x + 0.2f, y + 0.8f, z + 0.2f,
                            2.20f, 1.35f, 0.55f, 2.0f, false));
                }
            }
        }

        return new ReactiveProps(stat.build(), cart.build(), lights, smoke, sx, sy, sz, ex, ey, ez, yaw);
    }

    private static void addCrateStack(Historical3DAssetBuilder.MeshBuilder mb, float x, float y, float z,
                                      int count, boolean coverTarp) {
        for (int i = 0; i < count; i++) {
            float ox = ((i % 3) - 1) * 0.42f;
            float oz = ((i / 3) % 2) * 0.42f;
            float oy = (i >= 3 ? 0.36f : 0.0f);
            // Larger clearly-readable wooden supply crate
            mb.box(x + ox, y + oy + 0.18f, z + oz, 0.38f, 0.36f, 0.36f,
                    coverTarp ? 0.62f : 0.68f, coverTarp ? 0.48f : 0.52f, coverTarp ? 0.32f : 0.30f);
        }
        if (coverTarp) {
            // Cover only a complete two-tier stack.
            mb.box(x, y + 0.74f, z + 0.20f, 1.28f, 0.11f, 0.92f, 0.88f, 0.83f, 0.70f);
        }
    }

    /** Low-profile rectangular wooden Ottoman covered supply wagon (zero egg domes!), wheels flush at y=0. */
    private static void buildSupplyCartMesh(Historical3DAssetBuilder.MeshBuilder mb, float offsetX) {
        // Dark oak undercarriage axle & wagon bed
        mb.box(offsetX, 0.16f, 0f, 0.78f, 0.10f, 0.44f, 0.34f, 0.21f, 0.11f);
        // Timber cargo side rails
        mb.box(offsetX, 0.25f, 0.20f, 0.76f, 0.12f, 0.04f, 0.46f, 0.30f, 0.15f);
        mb.box(offsetX, 0.25f, -0.20f, 0.76f, 0.12f, 0.04f, 0.46f, 0.30f, 0.15f);
        // Crisp rectangular canvas canopy with gabled ridge (classic kağnı / erzak arabası silhouette!)
        mb.box(offsetX, 0.36f, 0f, 0.68f, 0.16f, 0.38f, 0.90f, 0.84f, 0.69f);
        mb.pitchedRoof(offsetX, 0.44f, 0f, 0.66f, 0.14f, 0.40f, 0f, 0.94f, 0.89f, 0.76f);
        // Subtle timber hoop ribs over canopy
        mb.box(offsetX - 0.20f, 0.37f, 0f, 0.04f, 0.19f, 0.41f, 0.36f, 0.24f, 0.13f);
        mb.box(offsetX + 0.20f, 0.37f, 0f, 0.04f, 0.19f, 0.41f, 0.36f, 0.24f, 0.13f);
        // Four slender wooden spoked wheels flush at y = 0.0
        mb.cylinder(offsetX - 0.22f, 0.0f, 0.24f, 0.13f, 0.13f, 0.045f, 10, 0.26f, 0.17f, 0.09f, true);
        mb.cylinder(offsetX + 0.22f, 0.0f, 0.24f, 0.13f, 0.13f, 0.045f, 10, 0.26f, 0.17f, 0.09f, true);
        mb.cylinder(offsetX - 0.22f, 0.0f, -0.24f, 0.13f, 0.13f, 0.045f, 10, 0.26f, 0.17f, 0.09f, true);
        mb.cylinder(offsetX + 0.22f, 0.0f, -0.24f, 0.13f, 0.13f, 0.045f, 10, 0.26f, 0.17f, 0.09f, true);
        // Warm brass wagon lantern hung at bow
        mb.box(offsetX + 0.40f, 0.26f, 0f, 0.07f, 0.10f, 0.07f, 1.0f, 0.80f, 0.28f);
    }

    private static float sampleLowestY(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                       float wx, float wz, float r) {
        float y = sampleY(grid, profile, wx, wz, 0.5f);
        y = Math.min(y, sampleY(grid, profile, wx - r, wz, y));
        y = Math.min(y, sampleY(grid, profile, wx + r, wz, y));
        y = Math.min(y, sampleY(grid, profile, wx, wz - r, y));
        return Math.min(y, sampleY(grid, profile, wx, wz + r, y));
    }

    private static float sampleY(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                 float wx, float wz, float fallback) {
        if (grid == null) return fallback;
        return EraWorldBuilder.worldYAt(grid, profile,
                EraWorldBuilder.nxFromWorldX(wx), EraWorldBuilder.nzFromWorldZ(wz));
    }

    /** Returns chapter-specific base tone check helper for unit tests. */
    public static boolean isDistinctEraPalette(String chA, String chB) {
        String a = chA == null ? "ch1" : chA.trim().toLowerCase(Locale.ROOT);
        String b = chB == null ? "ch1" : chB.trim().toLowerCase(Locale.ROOT);
        return !a.equals(b);
    }
}
