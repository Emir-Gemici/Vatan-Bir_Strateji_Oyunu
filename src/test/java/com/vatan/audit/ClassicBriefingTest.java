package com.vatan.audit;

import com.vatan.core.KararKaydi;
import com.vatan.gameplay.ClassicNarrativeOverlay;
import com.vatan.gameplay.EndingDecisionSummary;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassicBriefingTest {
    private final boolean wasEnglish = UiI18n.isEnglish();
    @BeforeEach void english() { UiI18n.setLanguage("en"); }
    @AfterEach void restore() { UiI18n.setLanguage(wasEnglish ? "en" : "tr"); }

    @Test void turanAndHistoricalFinalsShareTurnButNotDateOrText() {
        String turan = "Vatan sağ olsun! Gözüm arkada değil... (Şehadet ile Veda)";
        var prompt = StoryLocalization.localizeClassicEventPrompt("Chapter3_65", "", new String[]{turan});
        assertEquals("In sight of the Great Wall", prompt.title());
        assertEquals("1928", StoryLocalization.classicDate("ch3", 65, prompt.title()));
        var historical = StoryLocalization.translateClassicEvent("ch3", 65);
        assertEquals("4 August 1922", StoryLocalization.classicDate("ch3", 65, historical.title()));
        assertNotEquals(historical.text(), prompt.text());
        var history = List.of(new KararKaydi(65, "TARİH: 1928", 1, turan, "TURAN"));
        var choice = EndingDecisionSummary.build("ch3", null, history, true).decisiveChoices().getFirst();
        assertTrue(choice.contains(prompt.choices()[0]));
        assertEquals(turan, history.getFirst().getSecilenCevap());
        UiI18n.setLanguage("tr");
        assertEquals(turan, StoryLocalization.localizeClassicEventPrompt(
                "Chapter3_65", "", new String[]{turan}).choices()[0]);
    }

    @Test void everyVariantMatchesAnOriginalChoiceAndHasABriefing() {
        int count = 0;
        for (String chapter : List.of("ch3", "ch5")) {
            var pack = StoryLocalization.loadPackForAudit("en_" + chapter);
            var events = pack.path("dispatches").fields();
            while (events.hasNext()) {
                var event = events.next();
                assertTrue(pack.path("events").has(event.getKey()), event.getKey());
                var choices = event.getValue().fields();
                while (choices.hasNext()) {
                    var entry = choices.next();
                    String key = entry.getKey();
                    assertTrue(pack.path("choiceTexts").has(key), key);
                    String type = event.getKey().replace("ch", "Chapter");
                    var prompt = StoryLocalization.localizeClassicEventPrompt(type, "", new String[]{key});
                    assertEquals(entry.getValue().path("text").asText(), prompt.text(), type);
                    assertFalse(prompt.text().isBlank() || prompt.speaker().isBlank() || prompt.title().isBlank());
                    assertNotEquals(key, prompt.choices()[0], key);
                    count++;
                }
            }
        }
        assertEquals(243, count);
    }

    @Test void terminalBriefingsAndRegionNamesRespectTheSelectedLanguage() {
        var original = com.vatan.core.GameUI.getActive();
        try {
            com.vatan.core.GameUI.resetCli();
            for (String type : List.of("Chapter3Events", "Chapter5Events")) {
                var prompt = StoryLocalization.localizeClassicEventPrompt(type, "Yeni Olay!   :\n*** BIR KARISIKLILIK ***",
                        new String[]{"Onaylamak için enter a basın"});
                assertEquals("Press Enter to acknowledge", prompt.choices()[0]);
            }
            assertEquals("Anatolia", StoryLocalization.translateDisplayTerm("Anadolu"));
            UiI18n.setLanguage("tr");
            assertEquals("Anadolu", StoryLocalization.translateDisplayTerm("Anadolu"));
        } finally {
            com.vatan.core.GameUI.setActive(original);
        }
    }

    @Test void outcomeAndReminderUseTheActualResult() {
        var result = StoryLocalization.classicReport("ch3", "SONUÇ: İKİNCİ METE HAN DÖNEMİ", "TURAN");
        assertEquals("The Second Mete Khan", result.rank());
        assertTrue(StoryLocalization.withClassicScore(result.text(), "Turan Skoru: 1401").endsWith("1401"));
        assertEquals("Early Ending", StoryLocalization.classicReport("ch3", "Erken Son", "ERKEN").title());
        for (var chapter : List.of("ch3", "ch5")) {
            var pack = StoryLocalization.loadPackForAudit("en_" + chapter);
            var all = pack.path("report");
            assertEquals(chapter.equals("ch3") ? 17 : 7, all.size());
            all.fields().forEachRemaining(e -> {
                var finale = StoryLocalization.classicReport(chapter, "SONUÇ: " + e.getKey(), null);
                assertNotNull(finale);
                assertFalse(finale.text().isBlank());
                if (e.getValue().has("originalAnswer")) {
                    var prompt = StoryLocalization.localizeClassicEventPrompt("Chapter5StatHesapla", "",
                            new String[]{e.getValue().get("originalAnswer").asText()});
                    assertEquals(finale.title(), prompt.title());
                    assertEquals(finale.text(), prompt.text());
                }
            });
            for (var echo : ClassicNarrativeOverlay.allEchoesFor(chapter)) {
                assertNotEquals(echo.text(), ClassicNarrativeOverlay.localized(chapter, echo).text());
            }
        }
    }
}
