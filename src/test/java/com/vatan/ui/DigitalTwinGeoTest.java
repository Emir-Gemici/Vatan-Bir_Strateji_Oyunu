package com.vatan.ui;

import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DigitalTwinGeoTest {

    @Test
    void gercekUyduDemDosyalariYuklenirVeRakimlarDogrudur() {
        TerrainGrid ottoman = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.OTTOMAN_GRAND);
        assertNotNull(ottoman, "ottoman_dem.bin.gz yüklenmeli");
        assertTrue(ottoman.isRealDem());
        assertEquals(180, ottoman.getCols());
        assertEquals(140, ottoman.getRows());

        // Gerçek deniz & kara rakım doğrulamaları
        assertTrue(ottoman.sampleElevationMeters(33.0, 43.2) <= 0.0, "Karadeniz deniz seviyesinde olmalı");
        assertTrue(ottoman.sampleElevationMeters(25.0, 34.0) <= 0.0, "Akdeniz deniz seviyesinde olmalı");
        assertTrue(ottoman.sampleElevationMeters(41.27, 39.90) > 1000.0, "Erzurum yüksek yayla olmalı");
        assertTrue(ottoman.sampleElevationMeters(28.98, 41.01) < 350.0, "İstanbul kıyı rakımında olmalı");

        TerrainGrid hakkari = DigitalTwinTerrainLoader.load(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        assertNotNull(hakkari, "hakkari_dem.bin.gz yüklenmeli");
        assertTrue(hakkari.isRealDem());
        assertTrue(hakkari.sampleElevationMeters(44.00, 37.49) > 2500.0, "Cilo/Uludoruk yüksek zirve olmalı");
    }

    @Test
    void tumKartografyaDokulariClasspathIcindeMevcuttur() {
        for (String id : new String[]{"ch1", "ch2", "ch3", "ch4", "ch5"}) {
            String path = DigitalTwinTerrainLoader.textureResourceFor(id);
            assertNotNull(DigitalTwinGeoTest.class.getResource(path), "Eksik harita dokusu: " + path);
        }
    }

    @Test
    void gazetteerTumBolgelerIcinGecerliWgs84VeTarihselNotIcerir() {
        for (WarMapLayout.MapProfile profile : WarMapLayout.MapProfile.values()) {
            var places = HistoricalGazetteer.placesFor(profile);
            assertFalse(places.isEmpty());
            for (HistoricalGazetteer.GeoPlace p : places.values()) {
                assertTrue(p.lat() >= 13.0 && p.lat() <= 47.0, "Geçersiz enlem: " + p.key());
                assertTrue(p.lon() >= 11.0 && p.lon() <= 51.0, "Geçersiz boylam: " + p.key());
                assertFalse(p.historicalNote().isBlank(), "Eksik tarihsel not: " + p.key());
                WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(profile, p.key());
                assertNotNull(rc);
                assertTrue(rc.nx() >= -1.0 && rc.nx() <= 1.0, "Harita dışı X: " + p.key());
                assertTrue(rc.nz() >= -1.0 && rc.nz() <= 1.0, "Harita dışı Z: " + p.key());
            }
        }
    }

    @Test
    void yalnizIstanbulOsmanliPayitahtiOlarakIsaretlidir() {
        var ottomanPlaces = HistoricalGazetteer.placesFor(WarMapLayout.MapProfile.OTTOMAN_GRAND);
        var imperialCapitals = ottomanPlaces.values().stream()
                .filter(p -> p.role() == HistoricalGazetteer.PlaceRole.IMPERIAL_CAPITAL)
                .toList();
        assertEquals(1, imperialCapitals.size(), "Osmanlı haritasında yalnızca 1 Payitaht olmalı");
        assertEquals("Istanbul", imperialCapitals.get(0).key());

        for (String hqKey : new String[]{"Amasya", "Erzurum", "Ankara"}) {
            HistoricalGazetteer.GeoPlace hq = ottomanPlaces.get(hqKey);
            assertNotNull(hq, "Eksik karargâh: " + hqKey);
            assertEquals(HistoricalGazetteer.PlaceRole.COMMAND_HQ, hq.role());
            assertFalse(hq.capital(), hqKey + " Payitaht olmamalı");
        }

        var hakkariPlaces = HistoricalGazetteer.placesFor(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
        assertEquals(0, hakkariPlaces.values().stream()
                .filter(p -> p.role() == HistoricalGazetteer.PlaceRole.IMPERIAL_CAPITAL)
                .count());
        assertEquals(HistoricalGazetteer.PlaceRole.COMMAND_HQ, hakkariPlaces.get("Hakkari").role());
        assertFalse(hakkariPlaces.get("Hakkari").capital());

        assertTrue(WarMapLayout.isChapterHq("ch1", "Amasya"));
        assertFalse(WarMapLayout.isChapterHq("ch2", "Amasya"));
        assertTrue(WarMapLayout.isChapterHq("ch4", "Erzurum"));
        assertTrue(WarMapLayout.isChapterHq("ch4", "Ankara"));
        assertTrue(WarMapLayout.isChapterHq("ch5", "Hakkari"));
    }

    @Test
    void tumJsonSenaryoOlaylariTarihVeArsivNotuIcerir() {
        for (String id : new String[]{"ch1", "ch2", "ch4"}) {
            ScenarioDefinition def = ScenarioRegistry.load(id);
            for (ScenarioEvent ev : def.getEvents()) {
                assertNotNull(ev.getHistoricalDate(), id + "/" + ev.getId() + " historicalDate eksik");
                assertFalse(ev.getHistoricalDate().isBlank());
                assertNotNull(ev.getHistoricalNote(), id + "/" + ev.getId() + " historicalNote eksik");
                assertFalse(ev.getHistoricalNote().isBlank());
            }
        }
    }

    @Test
    void regionFocusDetectorFalsePositivesAndEnglishAliasesHold() {
        var otto = WarMapLayout.MapProfile.OTTOMAN_GRAND;
        assertNull(com.vatan.ui.model.RegionFocusDetector.detect("Gümrük kapıları kapatıldı.", "", null, otto));
        assertNull(com.vatan.ui.model.RegionFocusDetector.detect("Düşman boğazına kadar dayandı.", "", null, otto));
        assertNull(com.vatan.ui.model.RegionFocusDetector.detect("Tüccarlar boğazlandı.", "", null, otto));
        assertEquals("Kars", com.vatan.ui.model.RegionFocusDetector.detect("Gümrü Antlaşması imzalandı.", "", null, otto));
        assertEquals("Istanbul", com.vatan.ui.model.RegionFocusDetector.detect("Boğaziçi'nde gemiler görüldü.", "", null, otto));
        assertEquals("Selanik", com.vatan.ui.model.RegionFocusDetector.detect("News from Salonika arrived.", "", null, otto));
        assertEquals("Kibris", com.vatan.ui.model.RegionFocusDetector.detect("Cyprus garrison alerted.", "", null, otto));
        assertEquals("Bagdat", com.vatan.ui.model.RegionFocusDetector.detect("Telegraph from Baghdad.", "", null, otto));
    }

    @Test
    void enCh5TerminalHasNoCaseInsensitiveDuplicateKeys() throws Exception {
        String raw = java.nio.file.Files.readString(
                java.nio.file.Path.of("src/main/resources/i18n/en_ch5.json"),
                java.nio.charset.StandardCharsets.UTF_8);
        var root = new com.fasterxml.jackson.databind.ObjectMapper().readTree(raw);
        var seen = new java.util.HashSet<String>();
        var it = root.path("terminal").fields();
        while (it.hasNext()) {
            String key = it.next().getKey();
            assertTrue(seen.add(key.toLowerCase(java.util.Locale.ROOT)),
                    "Case-insensitive duplicate key in en_ch5.json terminal: " + key);
        }
    }
}
