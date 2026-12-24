package com.vatan.engine;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ScenarioLoaderTest {

    @Test
    void tumEksikBolumSenaryolariSemaDogrulamasindanGecer() {
        String[] chapterIds = {"ch1", "ch2", "ch4"};
        for (String id : chapterIds) {
            ScenarioDefinition def = ScenarioRegistry.load(id);
            assertNotNull(def);
            assertEquals(id, def.getId());
            assertEquals(15, def.getEvents().size(), id + " için 15 olay bekleniyor");
            assertEquals(4, def.getEndings().size(), id + " için 4 son bekleniyor");
            assertNotNull(def.getRealHistorySummary(), id + " realHistorySummary eksik");
            assertFalse(def.getRealHistorySummary().isBlank());
            assertFalse(def.getStats().isEmpty());
            assertFalse(def.getInitialRegions().isEmpty());
        }
    }

    @Test
    void tanimsizStatDegisikligiOlanJsonReddedilir() {
        String badJson = """
                {
                  "id": "bad",
                  "title": "Hatalı",
                  "stats": [{"id": "s1", "label": "Stat 1", "initial": 5, "min": 0, "max": 10}],
                  "events": [{
                    "id": "e1",
                    "title": "Olay 1",
                    "text": "Metin",
                    "choices": [{
                      "text": "Seçim",
                      "statChanges": {"bilinmeyenStat": 2}
                    }]
                  }],
                  "endings": [{"id": "end1", "title": "Son"}]
                }
                """;
        ScenarioLoader loader = new ScenarioLoader();
        assertThrows(IllegalArgumentException.class,
                () -> loader.load(new ByteArrayInputStream(badJson.getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void tanimsizEndingIdOlanJsonReddedilir() {
        String badJson = """
                {
                  "id": "bad2",
                  "title": "Hatalı 2",
                  "stats": [{"id": "s1", "label": "Stat 1", "initial": 5, "min": 0, "max": 10}],
                  "events": [{
                    "id": "e1",
                    "title": "Olay 1",
                    "text": "Metin",
                    "choices": [{
                      "text": "Seçim",
                      "endingId": "olmayan_son"
                    }]
                  }],
                  "endings": [{"id": "end1", "title": "Son"}]
                }
                """;
        ScenarioLoader loader = new ScenarioLoader();
        assertThrows(IllegalArgumentException.class,
                () -> loader.load(new ByteArrayInputStream(badJson.getBytes(StandardCharsets.UTF_8))));
    }
}
