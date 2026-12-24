package com.vatan.audit;

import com.fasterxml.jackson.databind.JsonNode;
import com.vatan.core.LocalPlaytestMetrics;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEnding;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioLoader;
import com.vatan.ui.StoryLocalization;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StoryLocalizationAuditTest {

    private static void verifyChapterPack(String chapterId, String scenarioPath) {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource(scenarioPath);
        for (ScenarioEvent ev : def.getEvents()) {
            StoryLocalization.EventTranslation tr = StoryLocalization.translateEventForced(chapterId, ev.getId());
            assertNotNull(tr, "Eksik EN çevirisi: " + chapterId + "/" + ev.getId());
            assertFalse(tr.title().isBlank(), "Boş EN başlık: " + ev.getId());
            assertFalse(tr.text().isBlank(), "Boş EN olay metni: " + ev.getId());
            assertEquals(ev.getChoices().size(), tr.choices().length,
                    "Seçenek sayısı uyuşmuyor: " + chapterId + "/" + ev.getId());
            for (int i = 0; i < tr.choices().length; i++) {
                assertFalse(tr.choices()[i].isBlank(), "Boş EN seçenek: " + ev.getId() + "#" + i);
                assertFalse(tr.resultTitles()[i].isBlank(), "Boş EN sonuç başlığı: " + ev.getId() + "#" + i);
                assertFalse(tr.resultTexts()[i].isBlank(), "Boş EN sonuç metni: " + ev.getId() + "#" + i);
            }
        }
        for (ScenarioEnding en : def.getEndings()) {
            StoryLocalization.EndingTranslation tr = StoryLocalization.translateEndingForced(chapterId, en.getId());
            assertNotNull(tr, "Eksik EN final çevirisi: " + chapterId + "/" + en.getId());
            assertFalse(tr.title().isBlank());
            assertFalse(tr.text().isBlank());
        }
    }

    @Test
    void ch1EnglishPackCoversEveryEventChoiceAndEnding() {
        verifyChapterPack("ch1", "/scenarios/chapter1_mustafa.json");
    }

    @Test
    void ch2EnglishPackCoversEveryEventChoiceAndEnding() {
        verifyChapterPack("ch2", "/scenarios/chapter2_abdulhamid.json");
    }

    @Test
    void ch4EnglishPackCoversEveryEventChoiceAndEnding() {
        verifyChapterPack("ch4", "/scenarios/chapter4_karabekir.json");
    }

    @Test
    void overlaysPackProvidesAllChapterSummaries() {
        JsonNode ov = StoryLocalization.loadPackForAudit("en_overlays");
        for (String ch : new String[]{"ch1", "ch2", "ch3", "ch4", "ch5"}) {
            assertFalse(ov.path("historicalSummaries").path(ch).asText("").isBlank());
            assertFalse(ov.path("negotiation").path(ch + "_title").asText("").isBlank());
        }
    }

    @Test
    void thirdPartyNoticesResourceExistsAndMentionsLicenses() throws IOException {
        try (InputStream is = getClass().getResourceAsStream("/META-INF/THIRD_PARTY_NOTICES.txt")) {
            assertNotNull(is, "META-INF/THIRD_PARTY_NOTICES.txt bulunamadı");
            String text = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(text.contains("GPLv2"));
            assertTrue(text.contains("Apache License 2.0"));
            assertTrue(text.contains("LGPL-2.1"));
            assertTrue(text.contains("NASA SRTM"));
            assertTrue(text.contains("AI-generated content disclosure"));
        }
    }

    @Test
    void localPlaytestMetricsRespectsOptInAndContainsZeroPii(@TempDir Path tempDir) throws IOException {
        LocalPlaytestMetrics.SessionMetrics m = new LocalPlaytestMetrics.SessionMetrics(
                "5.2.0", "2026-12-25T00:00:00Z", "ch1", "BALANCED", true, true, 15, 4, 1, "altin_cag", Map.of(1, 22L));
        assertNull(LocalPlaytestMetrics.writeSession(m, false, tempDir), "Opt-in kapalıyken dosya yazılmamalı");

        Path out = LocalPlaytestMetrics.writeSession(m, true, tempDir);
        assertNotNull(out);
        String json = Files.readString(out, StandardCharsets.UTF_8);
        assertTrue(json.contains("\"completedFirst30Min\" : true"));
        assertTrue(json.contains("\"cinematicModeOpens\" : 4"));
        assertFalse(json.contains(System.getProperty("user.home")), "Kişisel kullanıcı yolu yazılmamalı");
        assertFalse(json.contains(System.getProperty("user.name")), "Kullanıcı adı yazılmamalı");
    }
}
