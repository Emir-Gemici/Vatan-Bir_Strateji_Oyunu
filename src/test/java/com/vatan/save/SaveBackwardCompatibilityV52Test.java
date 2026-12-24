package com.vatan.save;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vatan.gameplay.DifficultyMode;
import com.vatan.profile.PlayerProfile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SaveBackwardCompatibilityV52Test {

    @Test
    void legacyV48ProfileLoadsWithSafeV52Defaults() throws Exception {
        String legacyJson = """
                {
                  "completedChapters": ["ch3"],
                  "unlockedAchievements": [],
                  "graphicsQuality": "HIGH",
                  "musicVolume": 0.65
                }
                """;
        ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        PlayerProfile p = mapper.readValue(legacyJson, PlayerProfile.class);

        assertEquals("BALANCED", p.getDifficultyMode());
        assertFalse(p.isLocalMetricsOptIn());
        assertTrue(p.isExtendedStoryMode());
        assertEquals("AUTO", p.getDisplayResolution());
        assertEquals("WINDOWED", p.getWindowMode());
        assertEquals("AUTO", p.getUiScaleMode());
        assertEquals(DifficultyMode.BALANCED, DifficultyMode.fromString(p.getDifficultyMode()));
    }

    @Test
    void legacyV50SaveDataLoadsCleanlyWithoutCrash() throws Exception {
        String oldSave = """
                {
                  "version": "5.0.0",
                  "chapterId": "ch1",
                  "chapterTitle": "Chapter 1: Şehzade Mustafa",
                  "currentQuestionIndex": 4,
                  "unknownFutureField": "ignored"
                }
                """;
        ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        SaveData sd = mapper.readValue(oldSave, SaveData.class);
        assertEquals("ch1", sd.getChapterId());
        assertEquals(4, sd.getCurrentQuestionIndex());
        assertNotNull(sd.getKararGecmisi());
    }

    @Test
    void playerProfileSanitizesBlankDifficultyAndPreservesOptIn() {
        PlayerProfile p = new PlayerProfile();
        p.setDifficultyMode("   ");
        assertEquals("BALANCED", p.getDifficultyMode());
        p.setDifficultyMode("HARDCORE_STRATEGY");
        assertEquals("HARDCORE_STRATEGY", p.getDifficultyMode());
        p.setLocalMetricsOptIn(true);
        assertTrue(p.isLocalMetricsOptIn());
    }

    @Test
    void storyLocalizationReturnsFallbackForUnknownKeys() {
        assertNull(com.vatan.ui.StoryLocalization.translateEventForced("ch1", "nonexistent_event"));
        assertNull(com.vatan.ui.StoryLocalization.translateEndingForced("ch2", "nonexistent_ending"));
        assertEquals("Yedek", com.vatan.ui.StoryLocalization.translateOverlayText("historicalSummaries", "missing", "Yedek"));
    }

    @Test
    void ch1Ch2Ch4HaveMultipleReachableEndingsDefined() {
        com.vatan.engine.ScenarioLoader loader = new com.vatan.engine.ScenarioLoader();
        for (String path : new String[]{
                "/scenarios/chapter1_mustafa.json",
                "/scenarios/chapter2_abdulhamid.json",
                "/scenarios/chapter4_karabekir.json"}) {
            com.vatan.engine.ScenarioDefinition def = loader.loadFromResource(path);
            assertTrue(def.getEndings().size() >= 4, path + " en az 4 final tanımlamalı");
        }
    }

    @Test
    void classicChaptersPreserveOriginalEventCounts() {
        // Ch3: 65 olay + Chapter3StatHesapla = 66; Ch5: 17 olay + Chapter5StatHesapla = 18
        assertEquals(66, com.vatan.main.Vatan.chapter3OlaylariniOlustur().size());
        assertEquals(18, com.vatan.main.Vatan.chapter5OlaylariniOlustur().size());
    }
}
