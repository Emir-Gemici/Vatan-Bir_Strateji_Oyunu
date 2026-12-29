package com.vatan.graphics;

import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.RandomAccess;

/**
 * Multi-part, grounded, era-accurate 3D architectural, maritime, encampment, bridge,
 * and botanical geometry builders for VATAN's LWJGL OpenGL 3.3 living world.
 *
 * <p>Pure CPU geometry builder (zero OpenGL dependency) so every asset can be unit-tested
 * for winding consistency, grounding, non-empty geometry, and era accuracy.</p>
 */
public final class Historical3DAssetBuilder {
    public static final float ISTANBUL_LIGHTHOUSE_OFFSET_X = 4.05f;
    public static final float ISTANBUL_LIGHTHOUSE_OFFSET_Z = 2.0f;

    public enum ShipKind {
        GALLEY,      // Ch1 Ottoman kadırga with curved hull, oars & triangular lateen sail
        IRONCLAD,    // Ch2/Ch3 steam ironclad / dreadnought (Yavuz/Midilli silhouette)
        SUPPLY_SHIP  // Ch4 coastal cargo steamer
    }

    public enum TreeSpecies {
        CYPRESS,     // Tall slender Mediterranean cypress (Istanbul/Aegean/Amasya)
        OAK,         // Broad rounded multi-lobe deciduous oak/olive
        PINE,        // Asymmetric 4-tier highland conifer
        SNOW_SPRUCE  // Dark alpine spruce with natural snow shelves ONLY on upper crowns
    }

    /** Primitive vertex storage with a List view for existing box and cone builders. */
    private static final class Attribute extends AbstractList<Float> implements RandomAccess {
        private float[] values = new float[64];
        private int size;

        @Override public int size() { return size; }
        @Override public Float get(int i) { return values[Objects.checkIndex(i, size)]; }

        void append(float value) {
            if (size == values.length) values = Arrays.copyOf(values, size * 2);
            values[size++] = value;
            modCount++;
        }

        @Override public boolean add(Float value) {
            append(value);
            return true;
        }

        @Override public void add(int i, Float value) {
            Objects.checkIndex(i, size + 1);
            append(value);
            System.arraycopy(values, i, values, i + 1, size - 1 - i);
            values[i] = value;
        }

        @Override public Float set(int i, Float value) {
            float old = values[Objects.checkIndex(i, size)];
            values[i] = value;
            return old;
        }

        @Override public Float remove(int i) {
            float old = values[Objects.checkIndex(i, size)];
            System.arraycopy(values, i + 1, values, i, size - i - 1);
            size--;
            modCount++;
            return old;
        }

        @Override public void clear() {
            size = 0;
            modCount++;
        }

        float[] snapshot() { return Arrays.copyOf(values, size); }
    }

    public static final class MeshBuilder {
        private final Attribute positions = new Attribute(), normals = new Attribute();
        private final Attribute texCoords = new Attribute(), colors = new Attribute();
        public final List<Float> p = positions, n = normals, u = texCoords, c = colors;
        public final List<Integer> idx = new ArrayList<>();

        public int vertexCount() {
            return p.size() / 3;
        }

        public EraWorldBuilder.MeshCpuData build() {
            return new EraWorldBuilder.MeshCpuData(positions.snapshot(), normals.snapshot(),
                    texCoords.snapshot(), colors.snapshot(), toI(idx));
        }

        public void quad(float x0, float y0, float z0,
                         float x1, float y1, float z1,
                         float x2, float y2, float z2,
                         float x3, float y3, float z3,
                         float r, float g, float b) {
            float ux = x1 - x0, uy = y1 - y0, uz = z1 - z0;
            float vx = x3 - x0, vy = y3 - y0, vz = z3 - z0;
            float nx = uy * vz - uz * vy;
            float ny = uz * vx - ux * vz;
            float nz = ux * vy - uy * vx;
            float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (len < 1e-6f) {
                nx = 0f; ny = 1f; nz = 0f;
            } else {
                nx /= len; ny /= len; nz /= len;
            }
            int base = p.size() / 3;
            addV(x0, y0, z0, nx, ny, nz, 0f, 0f, r, g, b);
            addV(x1, y1, z1, nx, ny, nz, 1f, 0f, r, g, b);
            addV(x2, y2, z2, nx, ny, nz, 1f, 1f, r, g, b);
            addV(x3, y3, z3, nx, ny, nz, 0f, 1f, r, g, b);
            idx.add(base); idx.add(base + 1); idx.add(base + 2);
            idx.add(base); idx.add(base + 2); idx.add(base + 3);
        }

        public void tri(float x0, float y0, float z0,
                        float x1, float y1, float z1,
                        float x2, float y2, float z2,
                        float r, float g, float b) {
            float ux = x1 - x0, uy = y1 - y0, uz = z1 - z0;
            float vx = x2 - x0, vy = y2 - y0, vz = z2 - z0;
            float nx = uy * vz - uz * vy;
            float ny = uz * vx - ux * vz;
            float nz = ux * vy - uy * vx;
            float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (len < 1e-6f) {
                nx = 0f; ny = 1f; nz = 0f;
            } else {
                nx /= len; ny /= len; nz /= len;
            }
            int base = p.size() / 3;
            addV(x0, y0, z0, nx, ny, nz, 0f, 0f, r, g, b);
            addV(x1, y1, z1, nx, ny, nz, 1f, 0f, r, g, b);
            addV(x2, y2, z2, nx, ny, nz, 0.5f, 1f, r, g, b);
            idx.add(base); idx.add(base + 1); idx.add(base + 2);
        }

        public void addV(float px, float py, float pz, float nx, float ny, float nz,
                         float uvx, float uvy, float r, float g, float b) {
            positions.append(px); positions.append(py); positions.append(pz);
            normals.append(nx); normals.append(ny); normals.append(nz);
            texCoords.append(uvx); texCoords.append(uvy);
            colors.append(clamp01(r)); colors.append(clamp01(g)); colors.append(clamp01(b));
        }

        public void box(float cx, float cy, float cz, float sx, float sy, float sz,
                        float r, float g, float b) {
            EraWorldBuilder.addBox(p, n, u, c, idx, cx, cy, cz, sx, sy, sz,
                    clamp01(r), clamp01(g), clamp01(b));
        }

        public void rotBox(float cx, float cy, float cz, float sx, float sy, float sz,
                           float yawRad, float r, float g, float b) {
            float hx = sx * 0.5f, hy = sy * 0.5f, hz = sz * 0.5f;
            float cs = (float) Math.cos(yawRad), sn = (float) Math.sin(yawRad);
            float[][][] faces = {
                    {{-hx, -hy, hz}, {hx, -hy, hz}, {hx, hy, hz}, {-hx, hy, hz}, {0, 0, 1}},
                    {{hx, -hy, -hz}, {-hx, -hy, -hz}, {-hx, hy, -hz}, {hx, hy, -hz}, {0, 0, -1}},
                    {{-hx, hy, hz}, {hx, hy, hz}, {hx, hy, -hz}, {-hx, hy, -hz}, {0, 1, 0}},
                    {{-hx, -hy, -hz}, {hx, -hy, -hz}, {hx, -hy, hz}, {-hx, -hy, hz}, {0, -1, 0}},
                    {{hx, -hy, hz}, {hx, -hy, -hz}, {hx, hy, -hz}, {hx, hy, hz}, {1, 0, 0}},
                    {{-hx, -hy, -hz}, {-hx, -hy, hz}, {-hx, hy, hz}, {-hx, hy, -hz}, {-1, 0, 0}}
            };
            for (float[][] f : faces) {
                int base = p.size() / 3;
                float nx = f[4][0] * cs + f[4][2] * sn;
                float ny = f[4][1];
                float nz = -f[4][0] * sn + f[4][2] * cs;
                for (int k = 0; k < 4; k++) {
                    float lx = f[k][0], ly = f[k][1], lz = f[k][2];
                    float wx = cx + lx * cs + lz * sn;
                    float wy = cy + ly;
                    float wz = cz - lx * sn + lz * cs;
                    addV(wx, wy, wz, nx, ny, nz, k == 1 || k == 2 ? 1f : 0f, k >= 2 ? 1f : 0f, r, g, b);
                }
                idx.add(base); idx.add(base + 1); idx.add(base + 2);
                idx.add(base); idx.add(base + 2); idx.add(base + 3);
            }
        }

        public void cone(float cx, float by, float cz, float rad, float h, int segs,
                         float r, float g, float b) {
            EraWorldBuilder.addCone(p, n, u, c, idx, cx, by, cz, rad, h, segs,
                    clamp01(r), clamp01(g), clamp01(b));
        }

        /** Closed smooth cylinder with optional taper (frustum). Outward CCW winding. */
        public void cylinder(float cx, float by, float cz, float rBot, float rTop, float h, int segs,
                             float r, float g, float b, boolean capTop) {
            int base = p.size() / 3;
            float slopeNy = (rBot - rTop) / Math.max(0.01f, h);
            for (int i = 0; i <= segs; i++) {
                double a = (i / (double) segs) * Math.PI * 2.0;
                float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                float nl = (float) Math.sqrt(1f + slopeNy * slopeNy);
                float nx = ca / nl, ny = slopeNy / nl, nz = sa / nl;
                float uvx = i / (float) segs;
                addV(cx + ca * rBot, by, cz + sa * rBot, nx, ny, nz, uvx, 0f, r * 0.90f, g * 0.90f, b * 0.90f);
                addV(cx + ca * rTop, by + h, cz + sa * rTop, nx, ny, nz, uvx, 1f, r, g, b);
            }
            for (int i = 0; i < segs; i++) {
                int a0 = base + i * 2;
                int a1 = a0 + 1;
                int b0 = a0 + 2;
                int b1 = a0 + 3;
                idx.add(a0); idx.add(a1); idx.add(b0);
                idx.add(a1); idx.add(b1); idx.add(b0);
            }
            if (capTop && rTop > 0.005f) {
                int cIdx = p.size() / 3;
                addV(cx, by + h, cz, 0f, 1f, 0f, 0.5f, 0.5f, r * 1.06f, g * 1.06f, b * 1.06f);
                for (int i = 0; i <= segs; i++) {
                    double a = (i / (double) segs) * Math.PI * 2.0;
                    float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                    addV(cx + ca * rTop, by + h, cz + sa * rTop, 0f, 1f, 0f,
                            0.5f + ca * 0.5f, 0.5f + sa * 0.5f, r * 1.02f, g * 1.02f, b * 1.02f);
                }
                for (int i = 0; i < segs; i++) {
                    // Outward +Y CCW: (center, next, cur)
                    idx.add(cIdx); idx.add(cIdx + 1 + i + 1); idx.add(cIdx + 1 + i);
                }
            }
        }

        /** True smooth multi-ring ribbed hemispherical dome (Ottoman lead domes, radomes). */
        public void trueDome(float cx, float by, float cz, float rad, float h, int segs, int rings,
                             float r, float g, float b, boolean ribs) {
            int base = p.size() / 3;
            for (int ri = 0; ri <= rings; ri++) {
                double phi = (ri / (double) rings) * (Math.PI * 0.5);
                float cp = (float) Math.cos(phi);
                float sp = (float) Math.sin(phi);
                float ringRad = rad * cp;
                float ry = by + h * sp;
                for (int si = 0; si <= segs; si++) {
                    double theta = (si / (double) segs) * Math.PI * 2.0;
                    float ct = (float) Math.cos(theta), st = (float) Math.sin(theta);
                    float rib = ribs ? (1.0f + 0.025f * (float) Math.cos(theta * 12.0) * cp) : 1.0f;
                    float shade = (0.86f + 0.22f * sp) * (ribs ? (0.95f + 0.07f * (float) Math.cos(theta * 12.0)) : 1.0f);
                    float nx = ct * cp, ny = sp * (rad / Math.max(0.05f, h)), nz = st * cp;
                    float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                    addV(cx + ct * ringRad * rib, ry, cz + st * ringRad * rib,
                            nx / nl, ny / nl, nz / nl,
                            si / (float) segs, ri / (float) rings,
                            r * shade, g * shade, b * shade);
                }
            }
            int stride = segs + 1;
            for (int ri = 0; ri < rings; ri++) {
                for (int si = 0; si < segs; si++) {
                    int p00 = base + ri * stride + si;
                    int p01 = p00 + 1;
                    int p10 = p00 + stride;
                    int p11 = p10 + 1;
                    // Outward CCW
                    idx.add(p00); idx.add(p10); idx.add(p01);
                    idx.add(p10); idx.add(p11); idx.add(p01);
                }
            }
        }

        /** Smooth ellipsoid lobe for broad oaks & organic foliage clusters. */
        public void ellipsoid(float cx, float cy, float cz, float rx, float ry, float rz,
                              int segs, int rings, float r, float g, float b) {
            int base = p.size() / 3;
            for (int ri = 0; ri <= rings; ri++) {
                double phi = -Math.PI * 0.5 + (ri / (double) rings) * Math.PI;
                float cp = (float) Math.cos(phi), sp = (float) Math.sin(phi);
                float shade = 0.72f + 0.38f * (sp * 0.5f + 0.5f);
                for (int si = 0; si <= segs; si++) {
                    double theta = (si / (double) segs) * Math.PI * 2.0;
                    float ct = (float) Math.cos(theta), st = (float) Math.sin(theta);
                    float nx = ct * cp, ny = sp, nz = st * cp;
                    addV(cx + nx * rx, cy + ny * ry, cz + nz * rz, nx, ny, nz,
                            si / (float) segs, ri / (float) rings,
                            r * shade, g * shade, b * shade);
                }
            }
            int stride = segs + 1;
            for (int ri = 0; ri < rings; ri++) {
                for (int si = 0; si < segs; si++) {
                    int p00 = base + ri * stride + si;
                    int p01 = p00 + 1;
                    int p10 = p00 + stride;
                    int p11 = p10 + 1;
                    idx.add(p00); idx.add(p10); idx.add(p01);
                    idx.add(p10); idx.add(p11); idx.add(p01);
                }
            }
        }

        /** Pitched gabled / hipped roof resting directly at baseY = by. */
        public void pitchedRoof(float cx, float by, float cz, float sx, float sy, float sz,
                                float yawRad, float r, float g, float b) {
            float hx = sx * 0.55f, hz = sz * 0.55f;
            float ridgeHalf = Math.max(0.05f, hx * 0.42f);
            float cs = (float) Math.cos(yawRad), sn = (float) Math.sin(yawRad);

            float[] bl = rotPt(cx, by, cz, -hx, 0f, -hz, cs, sn);
            float[] br = rotPt(cx, by, cz, hx, 0f, -hz, cs, sn);
            float[] fr = rotPt(cx, by, cz, hx, 0f, hz, cs, sn);
            float[] fl = rotPt(cx, by, cz, -hx, 0f, hz, cs, sn);
            float[] rl = rotPt(cx, by, cz, -ridgeHalf, sy, 0f, cs, sn);
            float[] rr = rotPt(cx, by, cz, ridgeHalf, sy, 0f, cs, sn);

            // Front (+Z), Back (-Z), Right (+X), Left (-X) — CCW outward
            quad(fl[0], fl[1], fl[2], fr[0], fr[1], fr[2], rr[0], rr[1], rr[2], rl[0], rl[1], rl[2], r, g, b);
            quad(br[0], br[1], br[2], bl[0], bl[1], bl[2], rl[0], rl[1], rl[2], rr[0], rr[1], rr[2], r * 0.92f, g * 0.92f, b * 0.92f);
            tri(fr[0], fr[1], fr[2], br[0], br[1], br[2], rr[0], rr[1], rr[2], r * 0.96f, g * 0.96f, b * 0.96f);
            tri(bl[0], bl[1], bl[2], fl[0], fl[1], fl[2], rl[0], rl[1], rl[2], r * 0.90f, g * 0.90f, b * 0.90f);
        }

        private static float[] rotPt(float cx, float cy, float cz, float lx, float ly, float lz, float cs, float sn) {
            return new float[]{cx + lx * cs + lz * sn, cy + ly, cz - lx * sn + lz * cs};
        }
    }

    private Historical3DAssetBuilder() {
    }

    /** Slender classical Ottoman minaret with square pedestal, şerefe balcony rings & conical lead külah. */
    public static void addMinaret(MeshBuilder mb, float x, float baseY, float z,
                                  float height, float radius, int balconies,
                                  float stoneR, float stoneG, float stoneB) {
        // Deep square stone pedestal buried slightly into roof/terrace
        float pedH = height * 0.20f;
        mb.box(x, baseY + pedH * 0.35f, z, radius * 2.55f, pedH * 1.15f, radius * 2.55f,
                stoneR * 0.88f, stoneG * 0.88f, stoneB * 0.88f);
        // Chamfered transition ("küp")
        mb.cylinder(x, baseY + pedH * 0.9f, z, radius * 1.48f, radius * 1.05f, height * 0.08f, 8,
                stoneR * 0.94f, stoneG * 0.94f, stoneB * 0.94f, false);
        // Slender cylindrical shaft
        float shaftBy = baseY + pedH * 0.9f + height * 0.08f;
        float shaftH = height * 0.50f;
        mb.cylinder(x, shaftBy, z, radius * 1.02f, radius * 0.86f, shaftH, 10,
                stoneR, stoneG, stoneB, true);
        // Şerefe balconies
        for (int i = 0; i < balconies; i++) {
            float t = balconies == 1 ? 0.78f : (0.48f + i * 0.36f);
            float sy = shaftBy + shaftH * t;
            mb.cylinder(x, sy - height * 0.025f, z, radius * 0.96f, radius * 1.56f, height * 0.032f, 10,
                    stoneR * 0.82f, stoneG * 0.80f, stoneB * 0.74f, false);
            mb.cylinder(x, sy + height * 0.007f, z, radius * 1.56f, radius * 1.58f, height * 0.042f, 10,
                    stoneR * 0.96f, stoneG * 0.95f, stoneB * 0.90f, true);
        }
        // Lead conical külah spire + golden alem finial
        float capBy = shaftBy + shaftH;
        float capH = height * 0.24f;
        mb.cone(x, capBy, z, radius * 0.92f, capH, 10, 0.24f, 0.29f, 0.35f);
        mb.cylinder(x, capBy + capH - 0.05f, z, radius * 0.14f, radius * 0.08f, height * 0.08f, 6,
                0.96f, 0.78f, 0.28f, true);
    }

    /** Grounded Anatolian/Ottoman house with deep stone plinth, timber hatıl beam, recessed windows, eaves & regional roof. */
    public static void addOttomanHouse(MeshBuilder mb, float x, float y, float z,
                                       float w, float h, float d, float yawRad,
                                       float wallR, float wallG, float wallB,
                                       float roofR, float roofG, float roofB) {
        // Deep foundation skirt buried into terrain so zero floating on slopes
        mb.rotBox(x, y - 0.65f, z, w * 1.08f, 1.55f, d * 1.08f, yawRad, 0.40f, 0.36f, 0.30f);
        // Stone ground floor
        mb.rotBox(x, y + h * 0.24f, z, w, h * 0.48f, d, yawRad, wallR * 0.80f, wallG * 0.77f, wallB * 0.72f);
        // Horizontal dark timber tie-beam (hatıl) framing the cumba overhang
        mb.rotBox(x, y + h * 0.48f, z, w * 1.11f, h * 0.06f, d * 1.11f, yawRad, 0.24f, 0.17f, 0.11f);
        // Slightly overhanging plastered cumba upper story
        mb.rotBox(x, y + h * 0.72f, z, w * 1.09f, h * 0.48f, d * 1.09f, yawRad, wallR, wallG, wallB);
        // Dark recessed window band on upper facades
        mb.rotBox(x, y + h * 0.74f, z, w * 1.11f, h * 0.11f, d * 0.62f, yawRad, 0.15f, 0.13f, 0.11f);
        mb.rotBox(x, y + h * 0.74f, z, w * 0.62f, h * 0.11f, d * 1.11f, yawRad, 0.15f, 0.13f, 0.11f);
        // Projecting dark timber eaves + weathered regional hipped roof
        mb.rotBox(x, y + h * 0.96f, z, w * 1.24f, h * 0.05f, d * 1.24f, yawRad, 0.22f, 0.15f, 0.10f);
        mb.pitchedRoof(x, y + h * 0.99f, z, w * 1.20f, h * 0.54f, d * 1.20f, yawRad, roofR * 0.86f, roofG * 0.86f, roofB * 0.86f);
    }

    /** Crenellated stone curtain wall segment with merlons between two ground-anchored points. */
    public static void addCurtainWall(MeshBuilder mb, float x0, float y0, float z0,
                                      float x1, float y1, float z1,
                                      float height, float thick,
                                      float r, float g, float b, boolean snowCap) {
        float dx = x1 - x0, dz = z1 - z0;
        float len = (float) Math.sqrt(dx * dx + dz * dz);
        if (len < 0.2f) return;
        float mx = (x0 + x1) * 0.5f, mz = (z0 + z1) * 0.5f;
        float minY = Math.min(y0, y1);
        float maxY = Math.max(y0, y1);
        float topY = maxY + height;
        float bodyH = (topY - (minY - 0.9f));
        float yaw = (float) Math.atan2(-dz, dx);
        mb.rotBox(mx, (minY - 0.9f) + bodyH * 0.5f, mz, len + thick * 0.3f, bodyH, thick, yaw, r, g, b);
        // Battlement merlons along crest
        int merlons = Math.max(2, Math.round(len / 0.52f));
        float stepX = dx / merlons, stepZ = dz / merlons;
        for (int i = 0; i <= merlons; i++) {
            float bx = x0 + stepX * i, bz = z0 + stepZ * i;
            mb.rotBox(bx, topY + 0.14f, bz, 0.26f, 0.28f, thick * 1.15f, yaw,
                    snowCap ? 0.86f : r * 1.04f, snowCap ? 0.90f : g * 1.04f, snowCap ? 0.95f : b * 1.04f);
        }
    }

    /** Round masonry watchtower with deep plinth, crenel ring & conical roof. */
    public static void addRoundTower(MeshBuilder mb, float x, float y, float z,
                                     float rad, float height,
                                     float stoneR, float stoneG, float stoneB,
                                     float roofR, float roofG, float roofB, boolean snowCap) {
        // Foundation buried deep into slope
        mb.cylinder(x, y - 0.95f, z, rad * 1.14f, rad * 1.04f, 1.2f, 10,
                stoneR * 0.72f, stoneG * 0.72f, stoneB * 0.72f, false);
        mb.cylinder(x, y + 0.10f, z, rad, rad * 0.94f, height, 10, stoneR, stoneG, stoneB, true);
        // Corbelled parapet rim
        mb.cylinder(x, y + height - 0.04f, z, rad * 1.12f, rad * 1.14f, 0.26f, 10,
                snowCap ? 0.86f : stoneR * 0.88f, snowCap ? 0.90f : stoneG * 0.88f, snowCap ? 0.95f : stoneB * 0.88f, true);
        mb.cone(x, y + height + 0.20f, z, rad * 1.18f, height * 0.56f, 10, roofR, roofG, roofB);
    }

    /**
     * Imperial Capital (Istanbul / Payitaht): grand Süleymaniye multi-dome mosque complex,
     * Topkapı/Yıldız palace halls + spire tower, coastal sea walls, harbor lighthouse,
     * stone piers, and terraced Ottoman town houses.
     */
    public static void buildImperialCapital(MeshBuilder mb, float x, float y, float z, String ch,
                                            TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float stoneR = 0.72f, stoneG = 0.66f, stoneB = 0.55f;
        float leadR = 0.32f, leadG = 0.38f, leadB = 0.44f;
        float terraR = 0.45f, terraG = 0.27f, terraB = 0.20f;

        // Wide stepped marble-stone acropolis plinth buried deeply into hillside
        mb.box(x, y - 0.75f, z, 6.4f, 2.0f, 5.8f, 0.42f, 0.37f, 0.30f);
        mb.box(x, y + 0.30f, z, 5.8f, 0.62f, 5.2f, 0.62f, 0.55f, 0.45f);

        // Grand Süleymaniye Mosque Complex (slightly heroic scale for crisp silhouette!)
        float mx = x - 0.42f, mz = z + 0.16f, my = y + 0.60f;
        // Main prayer hall masonry cube + buttress piers
        mb.box(mx, my + 0.78f, mz, 3.30f, 1.56f, 3.30f, stoneR, stoneG, stoneB);
        for (float bx : new float[]{-1.66f, 1.66f}) {
            mb.box(mx + bx, my + 0.66f, mz - 0.60f, 0.40f, 1.38f, 0.46f, stoneR * 0.88f, stoneG * 0.86f, stoneB * 0.80f);
            mb.box(mx + bx, my + 0.66f, mz + 0.60f, 0.40f, 1.38f, 0.46f, stoneR * 0.88f, stoneG * 0.86f, stoneB * 0.80f);
        }
        // Drum collar (kasnak) + central grand ribbed dome + golden alem
        mb.cylinder(mx, my + 1.54f, mz, 1.38f, 1.32f, 0.46f, 16, stoneR * 0.94f, stoneG * 0.92f, stoneB * 0.88f, true);
        mb.trueDome(mx, my + 1.98f, mz, 1.34f, 1.40f, 18, 8, leadR, leadG, leadB, true);
        mb.cylinder(mx, my + 3.34f, mz, 0.10f, 0.04f, 0.58f, 6, 0.98f, 0.80f, 0.28f, true);
        // 4 cascading semi-domes
        for (float[] o : new float[][]{{-1.10f, 0f}, {1.10f, 0f}, {0f, -1.10f}, {0f, 1.10f}}) {
            mb.trueDome(mx + o[0], my + 1.38f, mz + o[1], 0.78f, 0.74f, 12, 5,
                    leadR * 0.96f, leadG * 0.96f, leadB * 0.96f, true);
        }
        // 4 courtyard corner cupolas
        for (float[] c : new float[][]{{-1.22f, -1.22f}, {1.22f, -1.22f}, {-1.22f, 1.22f}, {1.22f, 1.22f}}) {
            mb.trueDome(mx + c[0], my + 1.44f, mz + c[1], 0.40f, 0.34f, 8, 3, leadR * 1.06f, leadG * 1.06f, leadB * 1.06f, false);
        }
        // 4 slender Ottoman minarets (front pair taller with 2 şerefe rings!)
        addMinaret(mb, mx - 1.62f, my, mz - 1.62f, 4.15f, 0.17f, 2, stoneR, stoneG, stoneB);
        addMinaret(mb, mx + 1.62f, my, mz - 1.62f, 4.15f, 0.17f, 2, stoneR, stoneG, stoneB);
        addMinaret(mb, mx - 1.62f, my, mz + 1.62f, 3.30f, 0.15f, 1, stoneR, stoneG, stoneB);
        addMinaret(mb, mx + 1.62f, my, mz + 1.62f, 3.30f, 0.15f, 1, stoneR, stoneG, stoneB);

        // Topkapı / Yıldız Palace pavilion complex & tall Adalet/Clock spire
        float px = x + 1.95f, pz = z - 0.68f, py = y + 0.60f;
        mb.box(px, py + 0.45f, pz, 1.90f, 0.95f, 2.30f, 0.76f, 0.69f, 0.56f);
        mb.pitchedRoof(px, py + 0.90f, pz, 2.00f, 0.56f, 2.40f, 0f, terraR, terraG, terraB);
        float towerH = "ch2".equals(ch) ? 3.5f : 2.95f;
        mb.box(px + 0.45f, py + towerH * 0.5f, pz - 0.95f, 0.56f, towerH, 0.56f, 0.80f, 0.74f, 0.63f);
        mb.cone(px + 0.45f, py + towerH, pz - 0.95f, 0.42f, 1.05f, 8, 0.22f, 0.27f, 0.34f);

        // Crenellated coastal sea walls & corner bastions framing the peninsula
        float wy = y + 0.22f;
        float[][] corners = {{-3.45f, -2.95f}, {3.45f, -2.95f}, {3.45f, 2.95f}, {-3.45f, 2.95f}};
        for (int i = 0; i < 4; i++) {
            float[] a = corners[i], b = corners[(i + 1) % 4];
            addCurtainWall(mb, x + a[0], wy, z + a[1], x + b[0], wy, z + b[1], 0.95f, 0.34f, 0.56f, 0.49f, 0.39f, false);
            addRoundTower(mb, x + a[0], wy - 0.1f, z + a[1], 0.46f, 1.42f, 0.58f, 0.51f, 0.41f, terraR, terraG, terraB, false);
        }

        // Bosphorus / Golden Horn harbor stone pier & lighthouse (Kız Kulesi silhouette!)
        float lx = x + ISTANBUL_LIGHTHOUSE_OFFSET_X, lz = z + ISTANBUL_LIGHTHOUSE_OFFSET_Z, ly = sampleY(grid, profile, lx, lz, 0.12f);
        float pierY = Math.max(0.18f, ly);
        mb.box(x + 3.55f, pierY - 0.08f, lz, 1.35f, 0.32f, 0.68f, 0.48f, 0.43f, 0.36f);
        mb.cylinder(lx, pierY - 0.45f, lz, 0.40f, 0.27f, 1.95f, 10, 0.86f, 0.83f, 0.76f, true);
        mb.cylinder(lx, pierY + 1.50f, lz, 0.26f, 0.26f, 0.36f, 10, 0.99f, 0.78f, 0.28f, true);
        mb.cone(lx, pierY + 1.85f, lz, 0.32f, 0.44f, 10, 0.52f, 0.20f, 0.15f);

        // Surrounding Ottoman terracotta neighborhoods (cleanly breathing around walls!)
        float[][] houses = {
                {-4.3f, -1.5f, 0.2f}, {-4.4f, 0.5f, 0.8f}, {-4.1f, 1.9f, -0.3f},
                {-2.2f, 3.85f, 0.1f}, {-0.5f, 4.0f, 0.5f}, {1.3f, 3.85f, -0.4f},
                {4.25f, -1.2f, 1.1f}, {4.2f, 0.6f, 0.2f},
                {-1.9f, -3.9f, -0.2f}, {0.4f, -4.0f, 0.6f}, {2.4f, -3.85f, -0.5f}
        };
        for (int i = 0; i < houses.length; i++) {
            float hx = x + houses[i][0], hz = z + houses[i][1];
            float hy = sampleY(grid, profile, hx, hz, y);
            if (hy < 0.09f) continue;
            float w = 0.68f + (i % 3) * 0.11f;
            float hh = 0.66f + ((i + 1) % 3) * 0.12f;
            addOttomanHouse(mb, hx, hy, hz, w, hh, 0.58f, houses[i][2],
                    0.74f - (i % 2) * 0.05f, 0.67f - (i % 2) * 0.04f, 0.54f,
                    terraR, terraG + (i % 3) * 0.025f, terraB);
        }
    }

    /** Classical Ottoman Sancak / Fortress city (Amasya, Manisa, Konya, Edirne, Selanik, etc.). */
    public static void buildClassicalOttomanCitadel(MeshBuilder mb, float x, float y, float z,
                                                    boolean isHq, String key, Random rnd,
                                                    TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? 1.05f : 0.80f;
        float stoneR = 0.64f, stoneG = 0.55f, stoneB = 0.42f;
        float terraR = 0.52f, terraG = 0.22f, terraB = 0.15f;
        float leadR = 0.32f, leadG = 0.39f, leadB = 0.46f;

        // Grounded foundation terrace
        mb.box(x, y - 0.65f, z, 4.1f * s, 1.55f, 4.1f * s, 0.44f, 0.38f, 0.30f);

        // Crenellated curtain walls + 4 round corner watchtowers
        float hw = 1.95f * s;
        float[][] wc = {{-hw, -hw}, {hw, -hw}, {hw, hw}, {-hw, hw}};
        for (int i = 0; i < 4; i++) {
            float[] a = wc[i], b = wc[(i + 1) % 4];
            addCurtainWall(mb, x + a[0], y, z + a[1], x + b[0], y, z + b[1], 1.05f * s, 0.34f * s,
                    stoneR, stoneG, stoneB, false);
            addRoundTower(mb, x + a[0], y, z + a[1], 0.44f * s, 1.65f * s,
                    stoneR * 0.94f, stoneG * 0.94f, stoneB * 0.94f, terraR, terraG, terraB, false);
        }

        // Fortified inner citadel keep + domed regional mosque + slender minaret!
        mb.box(x - 0.55f * s, y + 0.95f * s, z - 0.45f * s, 1.55f * s, 1.9f * s, 1.35f * s, 0.80f, 0.71f, 0.56f);
        mb.pitchedRoof(x - 0.55f * s, y + 1.90f * s, z - 0.45f * s, 1.65f * s, 0.55f * s, 1.45f * s, 0f, terraR, terraG, terraB);
        float mx = x + 0.68f * s, mz = z + 0.55f * s;
        mb.box(mx, y + 0.60f * s, mz, 1.25f * s, 1.20f * s, 1.25f * s, 0.87f, 0.81f, 0.68f);
        mb.trueDome(mx, y + 1.20f * s, mz, 0.58f * s, 0.62f * s, 12, 5, leadR, leadG, leadB, true);
        addMinaret(mb, mx + 0.68f * s, y + 0.08f, mz - 0.58f * s, 2.75f * s, 0.13f * s, 1, 0.88f, 0.82f, 0.70f);

        // Surrounding pitched-roof houses stepping cleanly down the hillside
        int houses = isHq ? 8 : 5;
        for (int i = 0; i < houses; i++) {
            double ang = (i / (double) houses) * Math.PI * 2.0 + rnd.nextDouble() * 0.35;
            float dist = (2.75f + rnd.nextFloat() * 1.15f) * s;
            float hx = x + (float) Math.cos(ang) * dist;
            float hz = z + (float) Math.sin(ang) * dist;
            float hy = sampleY(grid, profile, hx, hz, y);
            if (hy < 0.09f) continue;
            addOttomanHouse(mb, hx, hy, hz, 0.76f, 0.72f + rnd.nextFloat() * 0.20f, 0.64f,
                    (float) ang, 0.83f, 0.76f, 0.62f, terraR, terraG, terraB);
        }

        // Coastal harbor pier on sea-side hubs — only place where a real low shoreline meets water!
        if (isCoastalHub(key)) {
            float[] pier = findCoastalPierPlacement(grid, profile, x, z, s);
            if (pier != null) {
                float px = pier[0], pz = pier[1], py = pier[2], yaw = pier[3];
                mb.rotBox(px, py - 0.05f, pz, 1.45f, 0.30f, 0.68f, yaw, 0.52f, 0.47f, 0.39f);
            }
        }
    }

    static float[] findCoastalPierPlacement(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                            float x, float z, float s) {
        if (grid == null || profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS) return null;
        int rows = grid.getRows(), cols = grid.getCols();
        float[] best = null;
        double bestScore = Double.MAX_VALUE;
        for (float rMult : new float[]{2.0f, 2.5f, 3.0f, 3.6f, 4.2f, 4.8f}) {
            float r = rMult * s;
            for (int i = 0; i < 16; i++) {
                double ang = (i / 16.0) * Math.PI * 2.0;
                float ca = (float) Math.cos(ang), sa = (float) Math.sin(ang);
                float px = x + ca * r, pz = z + sa * r;
                float inX = x + ca * (r - 0.9f), inZ = z + sa * (r - 0.9f);
                float outX = x + ca * (r + 1.0f), outZ = z + sa * (r + 1.0f);
                double nxP = EraWorldBuilder.nxFromWorldX(px), nzP = EraWorldBuilder.nzFromWorldZ(pz);
                double nxIn = EraWorldBuilder.nxFromWorldX(inX), nzIn = EraWorldBuilder.nzFromWorldZ(inZ);
                double nxOut = EraWorldBuilder.nxFromWorldX(outX), nzOut = EraWorldBuilder.nzFromWorldZ(outZ);
                if (Math.abs(nxP) > 0.98 || Math.abs(nzP) > 0.98) continue;
                int grIn = clampIdx((int) Math.round((nzIn + 1.0) * 0.5 * (rows - 1)), rows);
                int gcIn = clampIdx((int) Math.round((nxIn + 1.0) * 0.5 * (cols - 1)), cols);
                int grOut = clampIdx((int) Math.round((nzOut + 1.0) * 0.5 * (rows - 1)), rows);
                int gcOut = clampIdx((int) Math.round((nxOut + 1.0) * 0.5 * (cols - 1)), cols);
                boolean innerLand = grid.isLand(grIn, gcIn);
                boolean outerWater = !grid.isLand(grOut, gcOut) || grid.sampleHeightNormalized(nxOut, nzOut) < 0.025;
                if (!innerLand || !outerWater) continue;
                double elevM = grid.sampleElevationMeters(nxP, nzP);
                if (elevM > 220.0 || elevM < -120.0) continue;
                double score = Math.abs(elevM) + rMult * 15.0;
                if (score < bestScore) {
                    bestScore = score;
                    float py = Math.max(0.18f, sampleY(grid, profile, px, pz, 0.18f));
                    best = new float[]{px, pz, py, (float) Math.atan2(-sa, ca)};
                }
            }
        }
        return best;
    }

    private static int clampIdx(int i, int n) {
        return Math.max(0, Math.min(n - 1, i));
    }

    /** Ch2 Late Ottoman konak + clock tower + walled town square + mosque. */
    public static void buildLateOttomanKonak(MeshBuilder mb, float x, float y, float z,
                                             boolean isHq, String key, Random rnd,
                                             TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? 1.02f : 0.78f;
        mb.box(x, y - 0.65f, z, 4.0f * s, 1.50f, 3.6f * s, 0.46f, 0.43f, 0.38f);
        // Main neoclassical stone konak hall
        mb.box(x - 0.4f * s, y + 0.82f * s, z, 2.35f * s, 1.65f * s, 1.75f * s, 0.88f, 0.83f, 0.72f);
        mb.pitchedRoof(x - 0.4f * s, y + 1.64f * s, z, 2.45f * s, 0.62f * s, 1.85f * s, 0f, 0.54f, 0.27f, 0.22f);
        // Tall clock / telegraph tower
        mb.box(x + 1.25f * s, y + 1.55f * s, z - 0.65f * s, 0.56f * s, 3.1f * s, 0.56f * s, 0.86f, 0.82f, 0.74f);
        mb.cone(x + 1.25f * s, y + 3.10f * s, z - 0.65f * s, 0.42f * s, 0.78f * s, 8, 0.30f, 0.34f, 0.38f);
        // Neighborhood mosque + houses
        float mx = x + 0.85f * s, mz = z + 0.92f * s;
        mb.box(mx, y + 0.55f * s, mz, 1.05f * s, 1.10f * s, 1.05f * s, 0.84f, 0.78f, 0.67f);
        mb.trueDome(mx, y + 1.10f * s, mz, 0.48f * s, 0.50f * s, 10, 4, 0.37f, 0.43f, 0.48f, true);
        addMinaret(mb, mx + 0.55f * s, y + 0.05f, mz - 0.45f * s, 2.35f * s, 0.11f * s, 1, 0.86f, 0.82f, 0.74f);

        int houses = isHq ? 7 : 5;
        for (int i = 0; i < houses; i++) {
            double ang = (i / (double) houses) * Math.PI * 2.0 + 0.4;
            float hx = x + (float) Math.cos(ang) * 2.75f * s;
            float hz = z + (float) Math.sin(ang) * 2.55f * s;
            float hy = sampleY(grid, profile, hx, hz, y);
            if (hy < 0.09f) continue;
            addOttomanHouse(mb, hx, hy, hz, 0.78f, 0.78f, 0.66f, (float) ang,
                    0.82f, 0.77f, 0.68f, 0.56f, 0.28f, 0.22f);
        }
    }

    /** Ch3 Great War stone-and-earth bastion tabya + artillery casemates + walled town quarter. */
    public static void buildWarfrontTabya(MeshBuilder mb, float x, float y, float z,
                                          boolean isHq, String key, Random rnd,
                                          TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? 1.04f : 0.80f;
        mb.box(x, y - 0.65f, z, 4.3f * s, 1.55f, 3.9f * s, 0.33f, 0.29f, 0.23f);
        // Perimeter earth-stone bastion ramparts with 4 low corner artillery forts
        float hw = 2.0f * s;
        float[][] wc = {{-hw, -hw}, {hw, -hw}, {hw, hw}, {-hw, hw}};
        for (int i = 0; i < 4; i++) {
            float[] a = wc[i], b = wc[(i + 1) % 4];
            addCurtainWall(mb, x + a[0], y, z + a[1], x + b[0], y, z + b[1], 0.85f * s, 0.46f * s,
                    0.50f, 0.44f, 0.36f, false);
            mb.cylinder(x + a[0], y - 0.25f, z + a[1], 0.62f * s, 0.54f * s, 1.25f * s, 10,
                    0.46f, 0.40f, 0.32f, true);
        }
        // Central stone command barracks + small mosque dome so cities remain unmistakably Turkish/historic
        mb.box(x - 0.45f * s, y + 0.72f * s, z - 0.3f * s, 1.95f * s, 1.45f * s, 1.35f * s, 0.69f, 0.62f, 0.51f);
        mb.pitchedRoof(x - 0.45f * s, y + 1.44f * s, z - 0.3f * s, 2.05f * s, 0.48f * s, 1.45f * s, 0f, 0.46f, 0.26f, 0.20f);
        float mx = x + 0.85f * s, mz = z + 0.65f * s;
        mb.box(mx, y + 0.52f * s, mz, 1.0f * s, 1.04f * s, 1.0f * s, 0.76f, 0.70f, 0.58f);
        mb.trueDome(mx, y + 1.04f * s, mz, 0.46f * s, 0.46f * s, 10, 4, 0.35f, 0.39f, 0.43f, true);
        addMinaret(mb, mx + 0.54f * s, y + 0.06f, mz - 0.42f * s, 2.25f * s, 0.11f * s, 1, 0.78f, 0.72f, 0.60f);

        // Twin artillery gun barrel silhouettes atop rampart
        mb.rotBox(x, y + 1.05f * s, z + hw, 0.18f * s, 0.18f * s, 1.15f * s, 0.2f, 0.19f, 0.20f, 0.22f);
        mb.rotBox(x + 0.9f * s, y + 1.05f * s, z + hw, 0.18f * s, 0.18f * s, 1.15f * s, -0.15f, 0.19f, 0.20f, 0.22f);

        int houses = isHq ? 7 : 5;
        for (int i = 0; i < houses; i++) {
            double ang = (i / (double) houses) * Math.PI * 2.0 + 0.25;
            float hx = x + (float) Math.cos(ang) * 2.85f * s;
            float hz = z + (float) Math.sin(ang) * 2.75f * s;
            float hy = sampleY(grid, profile, hx, hz, y);
            if (hy < 0.09f) continue;
            addOttomanHouse(mb, hx, hy, hz, 0.74f, 0.68f, 0.62f, (float) ang,
                    0.73f, 0.66f, 0.55f, 0.52f, 0.27f, 0.21f);
        }
    }

    /** Eastern Anatolian basalt fortress. The surface shader adds snow for the current date. */
    public static void buildEasternBasaltFortress(MeshBuilder mb, float x, float y, float z,
                                                  boolean isHq, String key, Random rnd,
                                                  TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? 1.06f : 0.82f;
        float basaltR = 0.26f, basaltG = 0.28f, basaltB = 0.33f;
        float roofR = 0.39f, roofG = 0.34f, roofB = 0.30f;

        mb.box(x, y - 0.72f, z, 4.4f * s, 1.65f, 3.9f * s, 0.21f, 0.23f, 0.27f);
        float hw = 2.02f * s, hd = 1.78f * s;
        float[][] wc = {{-hw, -hd}, {hw, -hd}, {hw, hd}, {-hw, hd}};
        for (int i = 0; i < 4; i++) {
            float[] a = wc[i], b = wc[(i + 1) % 4];
            addCurtainWall(mb, x + a[0], y, z + a[1], x + b[0], y, z + b[1], 1.18f * s, 0.42f * s,
                    basaltR, basaltG, basaltB, false);
            addRoundTower(mb, x + a[0], y, z + a[1], 0.50f * s, 1.85f * s,
                    basaltR * 1.05f, basaltG * 1.05f, basaltB * 1.05f, roofR, roofG, roofB, false);
        }
        // Central stone citadel and barracks
        mb.box(x - 0.4f * s, y + 0.98f * s, z - 0.2f * s, 1.75f * s, 1.95f * s, 1.45f * s, 0.36f, 0.38f, 0.42f);
        mb.pitchedRoof(x - 0.4f * s, y + 1.94f * s, z - 0.2f * s, 1.85f * s, 0.62f * s, 1.55f * s, 0f, roofR, roofG, roofB);
        // Minaret and lead dome
        float mx = x + 0.85f * s, mz = z + 0.55f * s;
        mb.box(mx, y + 0.58f * s, mz, 1.05f * s, 1.16f * s, 1.05f * s, 0.58f, 0.52f, 0.44f);
        mb.trueDome(mx, y + 1.16f * s, mz, 0.50f * s, 0.52f * s, 10, 4, 0.35f, 0.39f, 0.43f, true);
        addMinaret(mb, mx + 0.56f * s, y + 0.08f, mz - 0.46f * s, 2.55f * s, 0.12f * s, 1, 0.68f, 0.56f, 0.43f);

        int houses = isHq ? 7 : 5;
        for (int i = 0; i < houses; i++) {
            double ang = (i / (double) houses) * Math.PI * 2.0 + 0.3;
            float hx = x + (float) Math.cos(ang) * 2.85f * s;
            float hz = z + (float) Math.sin(ang) * 2.65f * s;
            float hy = sampleY(grid, profile, hx, hz, y);
            if (hy < 0.09f) continue;
            addOttomanHouse(mb, hx, hy, hz, 0.78f, 0.74f, 0.66f, (float) ang,
                    0.56f, 0.54f, 0.52f, roofR, roofG, roofB);
        }
    }

    private static final float OUTPOST_HQ_SCALE = 0.98f;
    private static final float OUTPOST_STD_SCALE = 0.82f;
    private static final float WATCHTOWER_OFFSET_X = 2.25f;
    private static final float WATCHTOWER_OFFSET_Z = 1.85f;

    static float watchtowerTopY(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                float tx, float tz, float fallbackBaseY, float scale) {
        float localGround = sampleY(grid, profile, tx, tz, fallbackBaseY);
        return Math.max(fallbackBaseY, localGround) + 2.25f * scale;
    }

    /** Returns world (x, y, z) of the primary Ch5 corner watchtower turret where its searchlight is mounted. */
    public static float[] primaryWatchtowerMount(float x, float y, float z, boolean isHq,
                                                 TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? OUTPOST_HQ_SCALE : OUTPOST_STD_SCALE;
        float tx = x + WATCHTOWER_OFFSET_X * s;
        float tz = z + WATCHTOWER_OFFSET_Z * s;
        float towerTop = watchtowerTopY(grid, profile, tx, tz, y, s);
        return new float[]{tx, towerTop, tz};
    }

    /**
     * 1993–1995 Modern Hakkari Fortified Karakol Outpost — ZERO Ottoman domes!
     * Concrete bunkers with firing slits, Hesco/sandbag perimeter ring, true H-marked helipad
     * with warning beacons, tall steel lattice radar mast, twin watchtowers, parked armored truck.
     */
    public static void buildHakkariOutpost(MeshBuilder mb, float x, float y, float z,
                                           boolean isHq, String key, Random rnd,
                                           TerrainGrid grid, WarMapLayout.MapProfile profile) {
        float s = isHq ? OUTPOST_HQ_SCALE : OUTPOST_STD_SCALE;
        float concR = 0.56f, concG = 0.59f, concB = 0.57f;
        float darkR = 0.26f, darkG = 0.29f, darkB = 0.28f;
        float sandR = 0.48f, sandG = 0.44f, sandB = 0.34f;

        // Deep reinforced retaining foundation slab buried deep into steep Cilo/Zap mountainside (ZERO floating!)
        mb.box(x, y - 1.75f, z, 5.4f * s, 3.85f, 4.6f * s, 0.30f, 0.33f, 0.33f);
        mb.box(x, y + 0.14f, z, 5.1f * s, 0.32f, 4.3f * s, 0.46f, 0.49f, 0.48f);

        // Perimeter Hesco / sandbag defensive wall ring with corner bastions
        float hw = WATCHTOWER_OFFSET_X * s, hd = WATCHTOWER_OFFSET_Z * s;
        float[][] wc = {{-hw, -hd}, {hw, -hd}, {hw, hd}, {-hw, hd}};
        for (int i = 0; i < 4; i++) {
            float[] a = wc[i], b = wc[(i + 1) % 4];
            addCurtainWall(mb, x + a[0], y + 0.18f, z + a[1], x + b[0], y + 0.18f, z + b[1],
                    0.56f * s, 0.34f * s, sandR, sandG, sandB, false);
        }

        // Reinforced concrete main karakol bunker + roof parapet + dark steel embrasure slits
        mb.box(x - 0.35f * s, y + 0.80f * s, z - 0.28f * s, 2.55f * s, 1.22f * s, 1.95f * s, concR, concG, concB);
        mb.box(x - 0.35f * s, y + 1.44f * s, z - 0.28f * s, 2.70f * s, 0.24f * s, 2.10f * s, darkR, darkG, darkB);
        // Warm glowing command-post slit windows for dramatic night contrast!
        mb.box(x - 0.35f * s, y + 0.96f * s, z - 0.28f * s, 2.60f * s, 0.14f * s, 2.00f * s, 0.98f, 0.72f, 0.26f);
        // Secondary munitions bunker
        mb.box(x - 1.15f * s, y + 0.56f * s, z + 0.95f * s, 1.15f * s, 0.78f * s, 0.85f * s, concR * 0.90f, concG * 0.90f, concB * 0.90f);

        // White weather/military radar radome atop bunker corner
        mb.cylinder(x + 0.55f * s, y + 1.50f * s, z - 0.65f * s, 0.42f * s, 0.42f * s, 0.42f * s, 10, darkR, darkG, darkB, true);
        mb.trueDome(x + 0.55f * s, y + 1.88f * s, z - 0.65f * s, 0.52f * s, 0.58f * s, 12, 6, 0.92f, 0.94f, 0.96f, false);

        // Tall steel lattice radio/radar mast (4 angled legs + cross tiers + aviation red tip!)
        float mx = x + 1.45f * s, mz = z - 1.05f * s;
        float mh = (isHq ? 4.8f : 3.8f) * s;
        for (float[] leg : new float[][]{{-0.28f, -0.28f}, {0.28f, -0.28f}, {-0.28f, 0.28f}, {0.28f, 0.28f}}) {
            mb.box(mx + leg[0] * s, y + 0.25f + mh * 0.5f, mz + leg[1] * s, 0.08f * s, mh, 0.08f * s, 0.66f, 0.70f, 0.72f);
        }
        for (int ti = 1; ti <= 4; ti++) {
            float ty = y + 0.25f + mh * (ti / 4.5f);
            float barR = (0.58f - ti * 0.05f) * s;
            mb.box(mx, ty, mz - barR * 0.5f, barR, 0.07f * s, 0.07f * s, 0.72f, 0.76f, 0.78f);
            mb.box(mx, ty, mz + barR * 0.5f, barR, 0.07f * s, 0.07f * s, 0.72f, 0.76f, 0.78f);
            mb.box(mx - barR * 0.5f, ty, mz, 0.07f * s, 0.07f * s, barR, 0.72f, 0.76f, 0.78f);
            mb.box(mx + barR * 0.5f, ty, mz, 0.07f * s, 0.07f * s, barR, 0.72f, 0.76f, 0.78f);
        }
        mb.box(mx, y + 0.25f + mh + 0.35f * s, mz, 0.14f * s, 0.75f * s, 0.14f * s, 0.96f, 0.26f, 0.20f);
        mb.ellipsoid(mx, y + 0.25f + mh + 0.76f * s, mz, 0.18f * s, 0.18f * s, 0.18f * s, 8, 4, 1.0f, 0.28f, 0.20f);

        // Two corner elevated concrete watchtowers (deeply anchored retaining bases above local ground!)
        for (float[] wt : new float[][]{{hw, hd}, {-hw, -hd}}) {
            float tx = x + wt[0], tz = z + wt[1];
            float ty = Math.min(y, sampleY(grid, profile, tx, tz, y));
            float towerTop = watchtowerTopY(grid, profile, tx, tz, y, s);
            float legBot = ty - 2.2f;
            float legH = Math.max(2.0f, towerTop - legBot);
            mb.box(tx, legBot + legH * 0.5f, tz, 0.56f * s, legH, 0.56f * s, concR * 0.85f, concG * 0.85f, concB * 0.85f);
            mb.box(tx, towerTop, tz, 0.88f * s, 0.62f * s, 0.88f * s, concR, concG, concB);
            mb.box(tx, towerTop + 0.37f * s, tz, 0.98f * s, 0.14f * s, 0.98f * s, darkR, darkG, darkB);
        }

        // Distinct Helipad grounded cleanly onto ridge plateau with deep retaining concrete plinth!
        float hpx = x - 2.35f * s, hpz = z + 0.35f * s;
        float hpyC = sampleY(grid, profile, hpx, hpz, y);
        float hpy = Math.min(hpyC, Math.min(
                Math.min(sampleY(grid, profile, hpx - 1.1f * s, hpz, hpyC),
                         sampleY(grid, profile, hpx + 1.1f * s, hpz, hpyC)),
                Math.min(sampleY(grid, profile, hpx, hpz - 1.1f * s, hpyC),
                         sampleY(grid, profile, hpx, hpz + 1.1f * s, hpyC))));
        float padTopY = Math.max(hpy + 0.25f, y - 0.12f);
        float plinthBotY = hpy - 2.9f;
        float plinthH = Math.max(1.6f, padTopY - plinthBotY);
        mb.box(hpx, plinthBotY + plinthH * 0.5f, hpz, 2.35f * s, plinthH, 2.35f * s, 0.26f, 0.29f, 0.31f);
        mb.cylinder(hpx, padTopY - 0.06f, hpz, 1.15f * s, 1.15f * s, 0.22f, 16, 0.24f, 0.27f, 0.29f, true);
        // Painted yellow H marking
        float hyTop = padTopY + 0.18f;
        mb.box(hpx - 0.34f * s, hyTop, hpz, 0.14f * s, 0.05f, 0.95f * s, 0.98f, 0.82f, 0.18f);
        mb.box(hpx + 0.34f * s, hyTop, hpz, 0.14f * s, 0.05f, 0.95f * s, 0.98f, 0.82f, 0.18f);
        mb.box(hpx, hyTop, hpz, 0.72f * s, 0.05f, 0.16f * s, 0.98f, 0.82f, 0.18f);
        // 4 corner amber perimeter lights
        for (float[] bl : new float[][]{{-0.92f, -0.92f}, {0.92f, -0.92f}, {-0.92f, 0.92f}, {0.92f, 0.92f}}) {
            mb.ellipsoid(hpx + bl[0] * s, hyTop + 0.12f, hpz + bl[1] * s, 0.11f * s, 0.11f * s, 0.11f * s,
                    6, 4, 1.0f, 0.72f, 0.18f);
        }

        // Parked olive-drab armored vehicle / utility truck silhouette near gate
        float vx = x + 1.1f * s, vz = z + 1.05f * s;
        mb.box(vx, y + 0.50f * s, vz, 0.85f * s, 0.38f * s, 0.42f * s, 0.31f, 0.36f, 0.26f);
        mb.box(vx - 0.10f * s, y + 0.74f * s, vz, 0.48f * s, 0.24f * s, 0.38f * s, 0.28f, 0.32f, 0.23f);

        // HQ UH-1/Skorsky parked helicopter silhouette on helipad edge!
        if (isHq) {
            float chx = hpx, chz = hpz, chy = hyTop + 0.34f;
            mb.box(chx, chy, chz, 0.92f * s, 0.34f * s, 0.38f * s, 0.26f, 0.31f, 0.25f);
            mb.box(chx - 0.72f * s, chy + 0.06f, chz, 0.78f * s, 0.12f * s, 0.12f * s, 0.26f, 0.31f, 0.25f);
            mb.box(chx, chy + 0.28f * s, chz, 1.55f * s, 0.04f, 0.09f * s, 0.16f, 0.17f, 0.18f);
            mb.box(chx, chy + 0.28f * s, chz, 0.09f * s, 0.04f, 1.55f * s, 0.16f, 0.17f, 0.18f);
        }
    }

    /** Multi-part arched stone viaduct bridge crossing a river, bay or ravine. */
    public static void addArchedBridge(MeshBuilder mb, float x0, float y0, float z0,
                                       float x1, float y1, float z1, float width,
                                       float stoneR, float stoneG, float stoneB) {
        float dx = x1 - x0, dz = z1 - z0;
        float len = (float) Math.sqrt(dx * dx + dz * dz);
        if (len < 0.8f) return;
        float yaw = (float) Math.atan2(-dz, dx);
        float deckY = Math.max(y0, y1) + 0.65f;
        int spans = Math.max(2, Math.min(6, Math.round(len / 1.8f)));

        // Roadway deck + low stone parapets
        float mx = (x0 + x1) * 0.5f, mz = (z0 + z1) * 0.5f;
        mb.rotBox(mx, deckY, mz, len + 0.3f, 0.22f, width, yaw, stoneR * 1.05f, stoneG * 1.02f, stoneB * 0.96f);
        float nx = -dz / len * (width * 0.44f), nz = dx / len * (width * 0.44f);
        mb.rotBox(mx + nx, deckY + 0.19f, mz + nz, len + 0.2f, 0.18f, 0.12f, yaw, stoneR * 0.92f, stoneG * 0.90f, stoneB * 0.84f);
        mb.rotBox(mx - nx, deckY + 0.19f, mz - nz, len + 0.2f, 0.18f, 0.12f, yaw, stoneR * 0.92f, stoneG * 0.90f, stoneB * 0.84f);

        // Masonry piers sunk deep below water/ravine bed
        for (int i = 0; i <= spans; i++) {
            float t = i / (float) spans;
            float px = x0 + dx * t, pz = z0 + dz * t;
            mb.rotBox(px, deckY - 0.85f, pz, 0.34f, 1.75f, width * 1.08f, yaw, stoneR * 0.78f, stoneG * 0.76f, stoneB * 0.72f);
        }
        // Subtle arched spandrel haunches between piers
        for (int i = 0; i < spans; i++) {
            float t0 = (i + 0.18f) / spans, t1 = (i + 0.82f) / spans;
            mb.rotBox(x0 + dx * t0, deckY - 0.26f, z0 + dz * t0, 0.38f, 0.38f, width * 0.96f, yaw, stoneR * 0.86f, stoneG * 0.84f, stoneB * 0.78f);
            mb.rotBox(x0 + dx * t1, deckY - 0.26f, z0 + dz * t1, 0.38f, 0.38f, width * 0.96f, yaw, stoneR * 0.86f, stoneG * 0.84f, stoneB * 0.78f);
        }
    }

    /** Multi-part animated naval vessel centered at local origin facing +X. */
    public static EraWorldBuilder.MeshCpuData buildShipMesh(ShipKind kind) {
        MeshBuilder mb = new MeshBuilder();
        switch (kind) {
            case GALLEY -> {
                // Curved tapered Ottoman kadırga wooden hull + raised stern poop deck + bow ram
                mb.box(0f, 0.22f, 0f, 2.35f, 0.42f, 0.74f, 0.38f, 0.23f, 0.12f);
                mb.box(1.38f, 0.30f, 0f, 0.65f, 0.30f, 0.42f, 0.34f, 0.20f, 0.10f);
                mb.cone(1.68f, 0.24f, 0f, 0.14f, 0.55f, 6, 0.78f, 0.62f, 0.25f); // Brass ram tip (verticalized look)
                mb.box(-1.05f, 0.58f, 0f, 0.76f, 0.46f, 0.72f, 0.48f, 0.26f, 0.14f); // Raised stern deck
                mb.box(-1.35f, 0.95f, 0f, 0.18f, 0.26f, 0.18f, 0.98f, 0.78f, 0.28f); // Golden stern lantern
                // Oar banks along port & starboard
                for (float ox : new float[]{-0.65f, -0.30f, 0.05f, 0.40f, 0.75f}) {
                    mb.rotBox(ox, 0.16f, 0.52f, 0.05f, 0.05f, 0.52f, 0.12f, 0.56f, 0.42f, 0.24f);
                    mb.rotBox(ox, 0.16f, -0.52f, 0.05f, 0.05f, 0.52f, -0.12f, 0.56f, 0.42f, 0.24f);
                }
                // Main mast + lateen yardarm + billowing cream triangular sail
                mb.cylinder(0.15f, 0.40f, 0f, 0.07f, 0.05f, 2.05f, 6, 0.36f, 0.24f, 0.12f, true);
                mb.tri(0.95f, 0.72f, 0.04f, -0.78f, 1.05f, 0.22f, 0.18f, 2.32f, 0.02f, 0.96f, 0.91f, 0.78f);
                mb.tri(-0.78f, 1.05f, 0.22f, 0.95f, 0.72f, 0.04f, 0.18f, 2.32f, 0.02f, 0.92f, 0.87f, 0.73f);
                // Crimson Ottoman pennant
                mb.box(-0.08f, 2.38f, 0f, 0.55f, 0.22f, 0.04f, 0.78f, 0.14f, 0.14f);
            }
            case IRONCLAD -> {
                // Yavuz/Midilli inspired dreadnought / armored frigate
                mb.box(0f, 0.26f, 0f, 3.20f, 0.50f, 0.86f, 0.30f, 0.34f, 0.38f);
                mb.box(1.72f, 0.32f, 0f, 0.72f, 0.42f, 0.48f, 0.32f, 0.36f, 0.40f);
                mb.box(-1.62f, 0.30f, 0f, 0.58f, 0.38f, 0.52f, 0.28f, 0.32f, 0.36f);
                // Red waterline armor boot
                mb.box(0f, 0.06f, 0f, 3.26f, 0.12f, 0.89f, 0.54f, 0.18f, 0.16f);
                // Bridge superstructure + twin fighting masts
                mb.box(0.25f, 0.78f, 0f, 1.05f, 0.58f, 0.56f, 0.44f, 0.48f, 0.52f);
                mb.box(0.45f, 1.18f, 0f, 0.44f, 0.36f, 0.42f, 0.50f, 0.54f, 0.58f);
                mb.cylinder(0.55f, 1.32f, 0f, 0.05f, 0.04f, 1.15f, 6, 0.26f, 0.28f, 0.31f, true);
                mb.cylinder(-0.82f, 0.52f, 0f, 0.04f, 0.03f, 1.35f, 6, 0.26f, 0.28f, 0.31f, true);
                // Twin armored smokestack funnels (emit animated smoke wisps!)
                mb.cylinder(-0.08f, 0.96f, 0f, 0.16f, 0.14f, 0.92f, 8, 0.20f, 0.21f, 0.23f, true);
                mb.cylinder(-0.52f, 0.96f, 0f, 0.16f, 0.14f, 0.88f, 8, 0.20f, 0.21f, 0.23f, true);
                // Fore & aft gun turrets with twin barrels
                mb.cylinder(1.12f, 0.52f, 0f, 0.24f, 0.20f, 0.24f, 8, 0.38f, 0.42f, 0.45f, true);
                mb.box(1.42f, 0.65f, 0.07f, 0.58f, 0.06f, 0.06f, 0.18f, 0.20f, 0.22f);
                mb.box(1.42f, 0.65f, -0.07f, 0.58f, 0.06f, 0.06f, 0.18f, 0.20f, 0.22f);
                mb.cylinder(-1.18f, 0.50f, 0f, 0.22f, 0.19f, 0.22f, 8, 0.38f, 0.42f, 0.45f, true);
                mb.box(-1.46f, 0.62f, 0.06f, 0.52f, 0.05f, 0.05f, 0.18f, 0.20f, 0.22f);
                mb.box(-1.46f, 0.62f, -0.06f, 0.52f, 0.05f, 0.05f, 0.18f, 0.20f, 0.22f);
                // Ottoman naval ensign
                mb.box(-1.02f, 1.72f, 0f, 0.46f, 0.22f, 0.04f, 0.80f, 0.15f, 0.15f);
            }
            case SUPPLY_SHIP -> {
                mb.box(0f, 0.22f, 0f, 2.35f, 0.44f, 0.72f, 0.28f, 0.30f, 0.33f);
                mb.box(0.55f, 0.50f, 0f, 0.78f, 0.22f, 0.52f, 0.52f, 0.43f, 0.32f); // Cargo crates
                mb.box(-0.35f, 0.68f, 0f, 0.72f, 0.54f, 0.56f, 0.72f, 0.70f, 0.66f); // Deckhouse
                mb.cylinder(-0.35f, 0.94f, 0f, 0.14f, 0.13f, 0.78f, 8, 0.22f, 0.22f, 0.24f, true);
                mb.cylinder(0.88f, 0.44f, 0f, 0.05f, 0.04f, 1.15f, 6, 0.44f, 0.40f, 0.36f, true);
            }
        }
        return mb.build();
    }

    /** Multi-tier varied tree meshes (cypress, broad oak, highland pine, snow-dusted spruce). */
    public static EraWorldBuilder.MeshCpuData buildTreeSpeciesMesh(TreeSpecies species, float[] baseCol, float[] tipCol) {
        MeshBuilder mb = new MeshBuilder();
        switch (species) {
            case CYPRESS -> {
                mb.cylinder(0f, -0.35f, 0f, 0.09f, 0.07f, 0.78f, 6, 0.27f, 0.18f, 0.11f, false);
                mb.ellipsoid(0f, 1.15f, 0f, 0.27f, 0.95f, 0.27f, 7, 5, baseCol[0] * 0.82f, baseCol[1] * 0.92f, baseCol[2] * 0.80f);
                mb.ellipsoid(0.06f, 1.72f, -0.04f, 0.19f, 0.55f, 0.19f, 6, 4, tipCol[0] * 0.90f, tipCol[1] * 0.96f, tipCol[2] * 0.84f);
            }
            case OAK -> {
                mb.cylinder(0f, -0.35f, 0f, 0.13f, 0.09f, 0.95f, 6, 0.29f, 0.20f, 0.12f, false);
                mb.ellipsoid(0f, 0.96f, 0f, 0.56f, 0.42f, 0.52f, 8, 5, baseCol[0] * 1.10f, baseCol[1] * 1.06f, baseCol[2] * 0.88f);
                mb.ellipsoid(0.30f, 0.86f, 0.18f, 0.40f, 0.34f, 0.38f, 7, 4, tipCol[0] * 1.04f, tipCol[1] * 1.02f, tipCol[2] * 0.84f);
                mb.ellipsoid(-0.28f, 0.90f, -0.20f, 0.38f, 0.31f, 0.38f, 7, 4, baseCol[0] * 0.94f, baseCol[1] * 0.96f, baseCol[2] * 0.84f);
                mb.ellipsoid(-0.04f, 1.24f, 0.08f, 0.34f, 0.25f, 0.34f, 6, 4, tipCol[0] * 1.08f, tipCol[1] * 1.06f, tipCol[2] * 0.88f);
            }
            case PINE -> {
                mb.cylinder(0f, -0.30f, 0f, 0.10f, 0.06f, 0.80f, 6, 0.27f, 0.20f, 0.13f, false);
                mb.ellipsoid(0f, 0.66f, 0f, 0.52f, 0.34f, 0.48f, 7, 4, baseCol[0] * 0.90f, baseCol[1] * 0.95f, baseCol[2] * 0.88f);
                mb.ellipsoid(0.16f, 0.92f, -0.10f, 0.40f, 0.28f, 0.38f, 7, 4,
                        baseCol[0] * 0.55f + tipCol[0] * 0.45f, baseCol[1] * 0.55f + tipCol[1] * 0.45f, baseCol[2] * 0.55f + tipCol[2] * 0.45f);
                mb.ellipsoid(-0.14f, 1.18f, 0.10f, 0.30f, 0.24f, 0.28f, 6, 4, tipCol[0] * 0.95f, tipCol[1] * 0.98f, tipCol[2] * 0.92f);
                mb.cone(0f, 1.30f, 0f, 0.22f, 0.42f, 6, tipCol[0] * 0.98f, tipCol[1] * 1.00f, tipCol[2] * 0.94f);
            }
            case SNOW_SPRUCE -> {
                mb.cylinder(0f, -0.38f, 0f, 0.10f, 0.06f, 0.86f, 6, 0.22f, 0.18f, 0.14f, false);
                mb.ellipsoid(0f, 0.62f, 0f, 0.52f, 0.32f, 0.48f, 7, 4, 0.13f, 0.20f, 0.18f);
                mb.ellipsoid(0.10f, 0.90f, -0.06f, 0.40f, 0.26f, 0.38f, 7, 4, 0.16f, 0.23f, 0.21f);
                mb.ellipsoid(-0.08f, 1.18f, 0.06f, 0.29f, 0.22f, 0.28f, 6, 4, 0.42f, 0.49f, 0.54f);
                mb.cone(0f, 1.28f, 0f, 0.20f, 0.38f, 6, 0.62f, 0.68f, 0.74f);
            }
        }
        return mb.build();
    }

    static float[] computeFobTentGrounding(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                           float tx, float tz, float fallbackY) {
        float ty = sampleY(grid, profile, tx, tz, fallbackY);
        float c1 = sampleY(grid, profile, tx - 0.44f, tz - 0.34f, ty);
        float c2 = sampleY(grid, profile, tx + 0.44f, tz - 0.34f, ty);
        float c3 = sampleY(grid, profile, tx - 0.44f, tz + 0.34f, ty);
        float c4 = sampleY(grid, profile, tx + 0.44f, tz + 0.34f, ty);
        float minY = Math.min(ty, Math.min(Math.min(c1, c2), Math.min(c3, c4)));
        float maxY = Math.max(ty, Math.max(Math.max(c1, c2), Math.max(c3, c4)));
        float padBottom = Math.min(minY - 0.25f, ty - 0.14f);
        float padTop = Math.max(ty, maxY - 0.04f) + 0.02f;
        float wallBottom = padTop - 0.04f;
        float wallTop = padTop + 0.38f;
        return new float[]{padBottom, padTop, wallBottom, wallTop, minY, maxY};
    }

    /** Adds an imperial Otağ-ı Hümayun pavilion + soldier tent cluster + campfire ring + artillery/crates. */
    public static void addArmyCamp(MeshBuilder mb, float x, float y, float z, boolean modernFob,
                                   boolean imperialOtag, Random rnd,
                                   TerrainGrid grid, WarMapLayout.MapProfile profile) {
        if (modernFob) {
            // 1993 modern mountain FOB: olive canvas command tent, sandbag pit, mortar tube, supply crates
            mb.box(x, y - 0.35f, z, 2.2f, 0.85f, 1.8f, 0.42f, 0.40f, 0.34f);
            mb.box(x, y + 0.32f, z, 1.55f, 0.55f, 1.05f, 0.32f, 0.38f, 0.27f);
            mb.pitchedRoof(x, y + 0.59f, z, 1.60f, 0.36f, 1.10f, 0.2f, 0.29f, 0.35f, 0.24f);
            for (int i = 0; i < 3; i++) {
                float tx = x + (float) Math.cos(i * 2.1) * 1.45f;
                float tz = z + (float) Math.sin(i * 2.1) * 1.35f;
                float[] g = computeFobTentGrounding(grid, profile, tx, tz, y);
                float padH = g[1] - g[0];
                mb.box(tx, g[0] + padH * 0.5f, tz, 0.98f, padH, 0.78f, 0.42f, 0.40f, 0.34f);
                float wallH = g[3] - g[2];
                mb.box(tx, g[2] + wallH * 0.5f, tz, 0.82f, wallH, 0.62f, 0.36f, 0.40f, 0.29f);
                mb.pitchedRoof(tx, g[3] - 0.01f, tz, 0.85f, 0.26f, 0.66f, i * 0.6f, 0.31f, 0.36f, 0.26f);
            }
            // Supply crates & communication dish
            mb.box(x + 1.05f, y + 0.22f, z - 0.85f, 0.45f, 0.34f, 0.38f, 0.56f, 0.46f, 0.28f);
            mb.cylinder(x - 1.15f, y + 0.15f, z - 0.85f, 0.10f, 0.08f, 1.25f, 6, 0.68f, 0.72f, 0.74f, true);
            return;
        }

        // Imperial Otağ-ı Hümayun pavilion (octagonal crimson/gold royal command tent, deeply grounded!)
        if (imperialOtag) {
            mb.cylinder(x, y - 1.35f, z, 0.96f, 0.92f, 1.98f, 8, 0.76f, 0.16f, 0.15f, true);
            mb.cone(x, y + 0.62f, z, 1.08f, 0.88f, 8, 0.82f, 0.19f, 0.17f);
            mb.cylinder(x, y + 1.48f, z, 0.08f, 0.04f, 0.36f, 6, 0.98f, 0.80f, 0.28f, true);
        }
        // Clustered conical cream/canvas soldier tents deeply grounded into slopes (zero floating!)
        int tents = imperialOtag ? 6 : 4;
        for (int i = 0; i < tents; i++) {
            double ang = (i / (double) tents) * Math.PI * 2.0 + rnd.nextDouble() * 0.3;
            float dist = (imperialOtag ? 1.65f : 1.05f) + rnd.nextFloat() * 0.65f;
            float tx = x + (float) Math.cos(ang) * dist;
            float tz = z + (float) Math.sin(ang) * dist;
            float ty = sampleY(grid, profile, tx, tz, y);
            if (ty < 0.08f) continue;
            float skirtLow = ty - 0.85f;
            float wallTop = ty + 0.16f;
            mb.cylinder(tx, skirtLow, tz, 0.36f, 0.33f, wallTop - skirtLow, 7, 0.90f, 0.85f, 0.72f, false);
            mb.cone(tx, wallTop, tz, 0.39f, 0.46f, 7, 0.94f, 0.88f, 0.74f);
            mb.cylinder(tx, wallTop + 0.44f, tz, 0.04f, 0.025f, 0.16f, 4, 0.92f, 0.74f, 0.28f, true);
        }
        // Stone campfire ring + warm ember core
        mb.cylinder(x + 0.95f, y - 0.05f, z + 0.85f, 0.34f, 0.30f, 0.16f, 8, 0.34f, 0.32f, 0.30f, true);
        mb.ellipsoid(x + 0.95f, y + 0.12f, z + 0.85f, 0.18f, 0.14f, 0.18f, 6, 4, 1.0f, 0.56f, 0.14f);
        // Period brass cannon silhouette pointing outward
        mb.rotBox(x - 0.95f, y + 0.24f, z + 1.1f, 0.16f, 0.16f, 0.85f, 0.35f, 0.26f, 0.24f, 0.20f);
        mb.cylinder(x - 0.95f, y + 0.12f, z + 1.1f, 0.20f, 0.20f, 0.10f, 8, 0.38f, 0.26f, 0.15f, true);
    }

    /** Multi-segment cloth banner mesh (vertices carry u in [0..1] along flag length for shader waving). */
    public static EraWorldBuilder.MeshCpuData buildBannerClothMesh(float width, float height, int segs,
                                                                   float r, float g, float b) {
        MeshBuilder mb = new MeshBuilder();
        for (int i = 0; i < segs; i++) {
            float u0 = i / (float) segs;
            float u1 = (i + 1) / (float) segs;
            float x0 = u0 * width, x1 = u1 * width;
            float yBot0 = 0f, yTop0 = height * (1f - u0 * 0.10f);
            float yBot1 = height * (u1 * 0.10f), yTop1 = height * (1f - u1 * 0.10f);
            int base = mb.vertexCount();
            mb.addV(x0, yBot0, 0f, 0f, 0f, 1f, u0, 0f, r, g, b);
            mb.addV(x1, yBot1, 0f, 0f, 0f, 1f, u1, 0f, r * 0.96f, g * 0.96f, b * 0.96f);
            mb.addV(x1, yTop1, 0f, 0f, 0f, 1f, u1, 1f, r * 1.06f, g * 1.06f, b * 1.06f);
            mb.addV(x0, yTop0, 0f, 0f, 0f, 1f, u0, 1f, r * 1.04f, g * 1.04f, b * 1.04f);
            mb.idx.add(base); mb.idx.add(base + 1); mb.idx.add(base + 2);
            mb.idx.add(base); mb.idx.add(base + 2); mb.idx.add(base + 3);
        }
        return mb.build();
    }

    private static boolean isCoastalHub(String key) {
        if (key == null) return false;
        String k = key.toLowerCase(Locale.ROOT);
        return k.equals("istanbul") || k.equals("selanik") || k.equals("canakkale")
                || k.equals("trabzon") || k.equals("batum") || k.equals("trablusgarp")
                || k.equals("kibris");
    }

    private static float sampleY(TerrainGrid grid, WarMapLayout.MapProfile profile,
                                 float wx, float wz, float fallbackY) {
        if (grid == null) return fallbackY;
        return EraWorldBuilder.worldYAt(grid, profile,
                EraWorldBuilder.nxFromWorldX(wx), EraWorldBuilder.nzFromWorldZ(wz));
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    private static int[] toI(List<Integer> l) {
        int[] a = new int[l.size()];
        for (int i = 0; i < l.size(); i++) a[i] = l.get(i);
        return a;
    }
}
