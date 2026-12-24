package com.vatan.ui;

import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.TerrainMeshBuilder;
import com.vatan.ui.model.WarMapLayout;
import javafx.scene.shape.TriangleMesh;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerrainMeshBuilderTest {

    @Test
    void ottomanGrandYukseklikHaritasiKaraVeDenizIcerir() {
        TerrainGrid grid = TerrainMeshBuilder.buildHeightmap(WarMapLayout.MapProfile.OTTOMAN_GRAND, 72, 48);
        assertTrue(grid.landCount() > 500, "Anadolu/Balkanlar kara hücresi içermeli");
        assertTrue(grid.waterCount() > 300, "Karadeniz/Akdeniz su hücresi içermeli");

        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                double h = grid.getHeight(r, c);
                assertTrue(Double.isFinite(h), "Yükseklik NaN/Inf olamaz");
                assertTrue(h >= 0.0 && h <= 1.0, "Yükseklik [0,1] aralığında olmalı: " + h);
            }
        }
    }

    @Test
    void hakkariDagHaritasiYuksekRakimliUretilir() {
        TerrainGrid grid = TerrainMeshBuilder.buildHeightmap(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, 48, 36);
        assertTrue(grid.landCount() > grid.waterCount(), "Hakkari haritası ağırlıklı dağlık kara olmalı");
        assertTrue(grid.sampleHeightNormalized(0.22, -0.14) > 0.45, "Cilo dağı belirgin yükseltiye sahip olmalı");
    }

    @Test
    void triangleMeshKoseVeYuzeySayilariTutarlidir() {
        TerrainGrid grid = TerrainMeshBuilder.buildHeightmap(WarMapLayout.MapProfile.OTTOMAN_GRAND, 20, 16);
        TriangleMesh mesh = TerrainMeshBuilder.toTriangleMesh(grid, 900, 600, 90);
        assertEquals(20 * 16 * 3, mesh.getPoints().size());
        assertEquals(20 * 16 * 2, mesh.getTexCoords().size());
        assertEquals((20 - 1) * (16 - 1) * 2 * 6, mesh.getFaces().size());
    }

    @Test
    void downsampleSinirlariKorurVeUcgenSayisiniAzaltir() {
        TerrainGrid base = TerrainMeshBuilder.buildHeightmap(WarMapLayout.MapProfile.OTTOMAN_GRAND, 72, 48);
        assertSame(base, TerrainMeshBuilder.downsample(base, 1));

        TerrainGrid med = TerrainMeshBuilder.downsample(base, 2);
        TerrainGrid low = TerrainMeshBuilder.downsample(base, 3);
        assertTrue(med.getCols() < base.getCols() && med.getRows() < base.getRows());
        assertTrue(low.getCols() < med.getCols() && low.getRows() < med.getRows());

        // Sınır köşe yükseklikleri birebir korunmalı
        assertEquals(base.getHeight(0, 0), med.getHeight(0, 0));
        assertEquals(base.getHeight(47, 71), med.getHeight(med.getRows() - 1, med.getCols() - 1));
        assertEquals(base.getHeight(47, 71), low.getHeight(low.getRows() - 1, low.getCols() - 1));
    }
}
