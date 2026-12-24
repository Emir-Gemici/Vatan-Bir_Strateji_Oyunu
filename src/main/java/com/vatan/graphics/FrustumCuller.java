package com.vatan.graphics;

/**
 * Gribb-Hartmann 6 düzlemli görüş piramidi (view frustum) çıkarma ve AABB kesişim testi.
 * Arazi parçalarının (chunk) ekran dışı çizimini sıfır maliyetle engellemek için kullanılır.
 */
public final class FrustumCuller {
    // Her satır (nx, ny, nz, d) olmak üzere 6 düzlem
    private final float[][] planes = new float[6][4];

    /**
     * Sütun-öncelikli (column-major, OpenGL düzeni) 4x4 View-Projection matrisinden düzlemleri çıkarır.
     */
    public void extractFromColumnMajorVp(float[] vp) {
        if (vp == null || vp.length < 16) return;
        // Row 0..3
        float r00 = vp[0], r01 = vp[4], r02 = vp[8], r03 = vp[12];
        float r10 = vp[1], r11 = vp[5], r12 = vp[9], r13 = vp[13];
        float r20 = vp[2], r21 = vp[6], r22 = vp[10], r23 = vp[14];
        float r30 = vp[3], r31 = vp[7], r32 = vp[11], r33 = vp[15];

        setPlane(0, r30 + r00, r31 + r01, r32 + r02, r33 + r03); // Left
        setPlane(1, r30 - r00, r31 - r01, r32 - r02, r33 - r03); // Right
        setPlane(2, r30 + r10, r31 + r11, r32 + r12, r33 + r13); // Bottom
        setPlane(3, r30 - r10, r31 - r11, r32 - r12, r33 - r13); // Top
        setPlane(4, r30 + r20, r31 + r21, r32 + r22, r33 + r23); // Near
        setPlane(5, r30 - r20, r31 - r21, r32 - r22, r33 - r23); // Far
    }

    private void setPlane(int idx, float nx, float ny, float nz, float d) {
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1e-6f) {
            planes[idx][0] = 0; planes[idx][1] = 0; planes[idx][2] = 0; planes[idx][3] = 1;
            return;
        }
        planes[idx][0] = nx / len;
        planes[idx][1] = ny / len;
        planes[idx][2] = nz / len;
        planes[idx][3] = d / len;
    }

    /**
     * Eksen hizalı sınırlayıcı kutunun (AABB) görüş piramidi içinde veya kesişimde olup olmadığını test eder.
     */
    public boolean intersectsAabb(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        for (int i = 0; i < 6; i++) {
            float[] p = planes[i];
            float px = p[0] >= 0 ? maxX : minX;
            float py = p[1] >= 0 ? maxY : minY;
            float pz = p[2] >= 0 ? maxZ : minZ;
            if (p[0] * px + p[1] * py + p[2] * pz + p[3] < 0f) {
                return false;
            }
        }
        return true;
    }
}
