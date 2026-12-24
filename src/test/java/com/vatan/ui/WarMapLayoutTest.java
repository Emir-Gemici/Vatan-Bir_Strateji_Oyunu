package com.vatan.ui;

import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.ui.model.RegionFocusDetector;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WarMapLayoutTest {

    @Test
    void tumBesBolumunBolgeleriHaritaKoordinatinaSahiptir() {
        // Chapter 1, 2, 4
        for (String id : new String[]{"ch1", "ch2", "ch4"}) {
            ScenarioDefinition def = ScenarioRegistry.load(id);
            WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(id);
            for (String region : def.getInitialRegions().keySet()) {
                assertNotNull(WarMapLayout.coordFor(profile, region), id + " eksik bölge koordinatı: " + region);
            }
        }
        // Chapter 3
        IndikatorlerCh3 ch3 = new IndikatorlerCh3();
        IndikatorlerCh3.baslangic(ch3);
        for (String region : ch3.getBolgeler().keySet()) {
            assertNotNull(WarMapLayout.coordFor(WarMapLayout.MapProfile.OTTOMAN_GRAND, region), "ch3 eksik bölge: " + region);
        }
        // Chapter 5
        assertEquals(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, WarMapLayout.profileForChapter("ch5"));
        assertNotNull(WarMapLayout.coordFor(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, "Ikiyaka"));
    }

    @Test
    void regionFocusDetectorAnahtarKelimeleriDogruBulur() {
        assertEquals("Balkanlar", RegionFocusDetector.detect("93 Harbi", "Plevne savunması sürüyor", null, WarMapLayout.MapProfile.OTTOMAN_GRAND));
        assertEquals("Kafkas", RegionFocusDetector.detect("Çegan Tepesi", "Pamir yaylaları", null, WarMapLayout.MapProfile.OTTOMAN_GRAND));
        assertEquals("Konya", RegionFocusDetector.detect("Final", "Aköyük ovası", null, WarMapLayout.MapProfile.OTTOMAN_GRAND));
        assertEquals("Ikiyaka", RegionFocusDetector.detect("Operasyon", "İkiyaka Dağları'nda çatışma", null, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS));
    }
}
