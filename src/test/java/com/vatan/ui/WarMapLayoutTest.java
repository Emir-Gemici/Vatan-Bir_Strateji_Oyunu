package com.vatan.ui;

import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.RegionFocusDetector;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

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

    @Test
    void turkceNormalizasyonTumYerelAyarlardaAyniSonucuVerir() {
        Locale prev = Locale.getDefault();
        try {
            for (Locale locale : List.of(Locale.US, Locale.ROOT, Locale.forLanguageTag("tr-TR"))) {
                Locale.setDefault(locale);
                String ctx = "locale=" + locale;

                // Normalizer: büyük İ, küçük ı, büyük I, kombine NFD i + U+0307
                assertEquals("ikiyaka", WarMapLayout.normalize("İkiyaka"), ctx);
                assertEquals("istanbul", WarMapLayout.normalize("İSTANBUL"), ctx);
                assertEquals("istanbul", WarMapLayout.normalize("i\u0307stanbul"), ctx);
                assertEquals("igdir", WarMapLayout.normalize("Iğdır"), ctx);
                assertEquals("irak", WarMapLayout.normalize("Irak"), ctx);
                assertEquals("canakkale", WarMapLayout.normalize("Çanakkale"), ctx);
                assertEquals("kibris", WarMapLayout.normalize("Kıbrıs"), ctx);
                assertEquals("yuksekova", WarMapLayout.normalize("Yüksekova"), ctx);
                assertEquals("cukurca", WarMapLayout.normalize("Çukurca"), ctx);

                // Koordinat ve sözlük araması
                assertNotNull(WarMapLayout.coordFor(WarMapLayout.MapProfile.OTTOMAN_GRAND, "İSTANBUL"), ctx);
                assertNotNull(WarMapLayout.coordFor(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Çanakkale"), ctx);
                assertNotNull(WarMapLayout.coordFor(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Kıbrıs"), ctx);
                assertNotNull(WarMapLayout.coordFor(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, "İkiyaka Dağları"), ctx);
                assertNotNull(HistoricalGazetteer.find(WarMapLayout.MapProfile.OTTOMAN_GRAND, "İSTANBUL"), ctx);
                assertNotNull(HistoricalGazetteer.find(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, "İkiyaka Dağları"), ctx);

                // RegionFocusDetector (CI Linux en_US regresyonu dahil)
                assertEquals("Ikiyaka", RegionFocusDetector.detect("Operasyon", "İkiyaka Dağları'nda çatışma", null, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS), ctx);
                assertEquals("Istanbul", RegionFocusDetector.detect("Payitaht", "İSTANBUL sokakları", null, WarMapLayout.MapProfile.OTTOMAN_GRAND), ctx);
                assertEquals("Canakkale", RegionFocusDetector.detect("Boğaz", "Çanakkale cephesi", null, WarMapLayout.MapProfile.OTTOMAN_GRAND), ctx);
                assertEquals("Irak", RegionFocusDetector.detect("Zafer", "Irak hattında Kut zaferi", null, WarMapLayout.MapProfile.OTTOMAN_GRAND), ctx);
                assertEquals("Kibris", RegionFocusDetector.detect("Ada", "Kıbrıs sözleşmesi", null, WarMapLayout.MapProfile.OTTOMAN_GRAND), ctx);
                assertNull(RegionFocusDetector.detect("Karar", "İtilaf bize karşı cephe aldı.", null, WarMapLayout.MapProfile.OTTOMAN_GRAND), ctx);
            }
        } finally {
            Locale.setDefault(prev);
        }
    }
}
