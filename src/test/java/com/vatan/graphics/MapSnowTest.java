package com.vatan.graphics;

import com.vatan.ui.StoryLocalization;
import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;
import com.vatan.graphics.VisualEnvironmentState.WeatherMode;

import static org.junit.jupiter.api.Assertions.*;

class MapSnowTest {
    private static VisualEnvironmentState scene(String chapter, String date, WeatherMode weather) {
        return VisualEnvironmentState.compute(chapter, 0, MapSnow.season(date), 0.25f, weather,
                1, 1, 0, 0.1f, RenderDebugMode.FINAL, 0.5f, 8, 8);
    }

    private static double coverage(TerrainGrid grid, double lon, double lat, boolean highOnly) {
        double x = 2 * (lon - grid.getMinLon()) / (grid.getMaxLon() - grid.getMinLon()) - 1;
        double z = 2 * (grid.getMaxLat() - lat) / (grid.getMaxLat() - grid.getMinLat()) - 1;
        return MapSnow.coverage(x, z, grid.sampleHeightNormalized(x, z),
                grid.getProfile() == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, highOnly);
    }

    @Test
    void marchInErzurumDoesNotSnowOnTheEntireMap() {
        TerrainGrid map = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.OTTOMAN_GRAND);
        assertNotNull(map);
        assertEquals("HIGHLANDS", scene("ch4", "12 Mart 1918", WeatherMode.DEFAULT).season());
        assertTrue(coverage(map, 41.27, 39.91, true) > 0.85);
        for (boolean highOnly : new boolean[]{true, false}) {
            assertEquals(0, coverage(map, 16.5, 25.5, highOnly));
            assertEquals(0, coverage(map, 29.9, 31.2, highOnly));
            for (int row = 0; row < map.getRows(); row++) {
                double nz = 2.0 * row / (map.getRows() - 1) - 1;
                for (int col = 0; col < map.getCols(); col++) {
                    double nx = 2.0 * col / (map.getCols() - 1) - 1;
                    if (nz >= -0.25 || !map.isLand(row, col)) {
                        assertEquals(0, MapSnow.coverage(nx, nz, map.getHeight(row, col), false, highOnly));
                    }
                }
            }
        }
    }

    @Test
    void summerAndUndatedScenesDoNotInheritSnowInAnyChapter() {
        for (int i = 1; i <= 5; i++) {
            String chapter = "ch" + i;
            for (String date : new String[]{"12 Temmuz 1918", "May 1918", "1534", null}) {
                assertEquals(0f, scene(chapter, date, WeatherMode.DEFAULT).snowIntensity());
            }
            assertTrue(scene(chapter, "12 Şubat 1994", WeatherMode.DEFAULT).snowIntensity() > 0);
            assertEquals(0f, scene(chapter, "Ocak", WeatherMode.CLEAR).snowIntensity());
            assertEquals(0f, scene(chapter, "Ocak", WeatherMode.RAIN).snowIntensity());
            assertTrue(scene(chapter, "Haziran", WeatherMode.SNOW).snowIntensity() > 0);
        }
    }

    @Test
    void calendarIsIndependentOfDisplayLanguage() {
        assertEquals(MapSnow.season("12 Mart 1918"), MapSnow.season("March 12, 1918"));
        assertEquals(MapSnow.season("1914 Kışı"), MapSnow.season("Winter 1914"));
        assertEquals("HIGHLANDS", MapSnow.season("Kasım 1918"));
        assertNull(MapSnow.season("Kısa bir süre sonra"));
        assertEquals("WINTER", MapSnow.season(StoryLocalization.translateEventForced("ch3", "ch3_03").historicalDate()));
        assertEquals("WINTER", MapSnow.season(StoryLocalization.translateEventForced("ch2", "ch2_01b_tersane_hazirlik").historicalDate()));
        var igdir = StoryLocalization.translateEventForced("ch4", "ch4_09b_igdir_nahcivan");
        assertEquals("14 November 1920", igdir.historicalDate());
        assertEquals("HIGHLANDS", MapSnow.season(igdir.historicalDate()));
    }

    @Test
    void calendarAndOverridesAgreeAcrossRenderersWhenDatesChange() {
        for (var mode : WeatherMode.values()) {
            for (String date : new String[]{"12 Mart 1918", "Haziran 1918", "Winter 1919", null}) {
                String fx = mode.snowSeason(MapSnow.season(date));
                for (int i = 1; i <= 5; i++) {
                    var gl = scene("ch" + i, date, mode);
                    assertEquals(fx != null, gl.snowIntensity() > 0);
                    if (fx != null) assertEquals(fx, gl.season());
                }
            }
        }
        assertNull(WeatherMode.CLEAR.snowSeason("HIGHLANDS"));
        assertNull(WeatherMode.RAIN.snowSeason("WINTER"));
        assertEquals("WINTER", WeatherMode.SNOW.snowSeason(null));
    }

    @Test
    void basaltFortressDoesNotBakeSnowIntoTheSummerMesh() {
        var builder = new Historical3DAssetBuilder.MeshBuilder();
        Historical3DAssetBuilder.buildEasternBasaltFortress(builder, 0, 2, 0, true, "Erzurum",
                new java.util.Random(42), null, WarMapLayout.MapProfile.OTTOMAN_GRAND);
        float[] colors = builder.build().col();
        assertTrue(colors.length > 0);
        for (int i = 0; i < colors.length; i += 3) {
            assertFalse(colors[i] > 0.70f && colors[i + 1] > 0.75f && colors[i + 2] > 0.80f,
                    "Snow should follow the date and the DEM");
        }
    }

    @Test
    void regionalHakkariAndGrandMapUseDifferentElevationRanges() {
        assertEquals(0, MapSnow.coverage(0.5, 0.55, 1, false, false));
        assertEquals(1, MapSnow.coverage(0.5, 0.55, 0.75, true, true));
        assertEquals(0, MapSnow.coverage(0.2, -0.7, 0.1, true, false));
        assertEquals(0, MapSnow.coverage(1.01, -0.8, 1, true, false));
        assertTrue(MapSnow.coverage(0.3, -0.7, 0.3, false, false) > 0.9);
        assertEquals(0, MapSnow.coverage(0.3, -0.7, 0.3, false, true));
    }

    @Test
    void surfaceAndMovingSnowShareTheSameTerrainMask() {
        assertTrue(LivingWorldShaders.PBR_FS.contains(MapSnow.GLSL));
        assertTrue(LivingWorldShaders.PBR_FS.contains("snowGate *= uSnowIntensity > 0.0 ? snowCoverage("));
        assertTrue(LivingWorldShaders.PBR_FS.contains("float cover = snowCoverage(uv, texture(uHeightMap, uv)"));
        assertTrue(LivingWorldShaders.PBR_INST_VS.contains(MapSnow.GLSL));
        assertTrue(LivingWorldShaders.PBR_INST_VS.contains("snowCoverage(ground, textureLod("));
        assertTrue(LivingWorldShaders.PARTICLE_VS.contains(MapSnow.GLSL));
        assertTrue(LivingWorldShaders.PARTICLE_VS.contains("textureLod(uHeightMap, ground"));
        assertTrue(LivingWorldShaders.PARTICLE_VS.contains("snowCoverage(ground, dem.r"));
    }
}
