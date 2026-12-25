package com.vatan.audit;

import com.fasterxml.jackson.databind.JsonNode;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FullFiveChapterLocalizationTest {

    @Test
    void allFiveChaptersHaveCompleteEnglishPacksCovering277Events() {
        assertPackCount("en_ch1", 65, 6);
        assertPackCount("en_ch2", 65, 6);
        assertPackCount("en_ch3", 65, 9);
        assertPackCount("en_ch4", 65, 6);
        assertPackCount("en_ch5", 17, 7);

        int total = 65 + 65 + 65 + 65 + 17;
        assertEquals(277, total);
    }

    @Test
    void translateClassicEventWorksForCh3AndCh5WhenEnglishActive() {
        String prev = UiI18n.getLanguage();
        try {
            UiI18n.setLanguage("en");
            var ch3t1 = StoryLocalization.translateClassicEvent("ch3", 1);
            assertNotNull(ch3t1);
            assertFalse(ch3t1.title().isBlank());
            assertFalse(ch3t1.text().isBlank());

            var ch3t65 = StoryLocalization.translateClassicEvent("ch3", 65);
            assertNotNull(ch3t65);
            assertTrue(ch3t65.historicalDate().contains("1922"));

            var ch5t1 = StoryLocalization.translateClassicEvent("ch5", 1);
            assertNotNull(ch5t1);
            assertFalse(ch5t1.text().isBlank());

            var ch5t17 = StoryLocalization.translateClassicEvent("ch5", 17);
            assertNotNull(ch5t17);
            assertTrue(ch5t17.historicalDate().contains("1995"));

            UiI18n.setLanguage("tr");
            assertNull(StoryLocalization.translateClassicEvent("ch3", 1), "Turkish mode must return null (zero overhead)");
        } finally {
            UiI18n.setLanguage(prev);
        }
    }

    private static void assertPackCount(String packName, int expectedEvents, int expectedEndings) {
        JsonNode root = StoryLocalization.loadPackForAudit(packName);
        JsonNode events = root.path("events");
        JsonNode endings = root.path("endings");
        assertEquals(expectedEvents, events.size(), packName + " event count mismatch");
        assertEquals(expectedEndings, endings.size(), packName + " ending count mismatch");
        events.fields().forEachRemaining(e -> {
            assertFalse(e.getValue().path("title").asText("").isBlank(), packName + "." + e.getKey() + " blank title");
            assertFalse(e.getValue().path("text").asText("").isBlank(), packName + "." + e.getKey() + " blank text");
        });
        endings.fields().forEachRemaining(e -> {
            assertFalse(e.getValue().path("title").asText("").isBlank(), packName + ".endings." + e.getKey() + " blank title");
        });
    }
}
