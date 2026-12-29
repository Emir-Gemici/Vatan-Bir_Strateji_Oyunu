package com.vatan.ui;

import com.fasterxml.jackson.databind.JsonNode;
import com.vatan.engine.ScenarioEnding;
import com.vatan.engine.ScenarioLoader;
import com.vatan.gameplay.AdvisorCouncil;
import com.vatan.gameplay.EndingEpilogueCatalog;
import com.vatan.ui.model.HudSnapshot;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies N6 completeness across all 42 endings (18 JSON + 24 classic Ch3/Ch5 reports)
 * in both TR and EN, plus AdvisorCouncil / EN JSON / BitisEkrani text hygiene.
 */
class EndingAndLocalizationCompletenessTest {

    private static final Pattern BAD_ALL_CAPS_TR_I = Pattern.compile("[A-Z]{2,}İ|İ[A-Z]{2,}");

    @Test
    void all42EndingsHaveValidLocalizedTitlesAndEpiloguesInTrAndEn() {
        String prevLang = UiI18n.isEnglish() ? "en" : "tr";
        try {
            int jsonEndingCount = 0;
            String[][] jsonChapters = {
                    {"ch1", "scenarios/chapter1_mustafa.json"},
                    {"ch2", "scenarios/chapter2_abdulhamid.json"},
                    {"ch4", "scenarios/chapter4_karabekir.json"}
            };
            for (String[] ch : jsonChapters) {
                var chapter = new ScenarioLoader().loadFromResource(ch[1]);
                assertNotNull(chapter.getEndings(), ch[0] + " endings null");
                for (ScenarioEnding ending : chapter.getEndings()) {
                    jsonEndingCount++;
                    UiI18n.setLanguage("tr");
                    assertNotBlankClean(ending.getTitle(), ch[0] + " TR title " + ending.getId());
                    assertNotBlankClean(ending.getRank(), ch[0] + " TR rank " + ending.getId());
                    assertValidEpilogue(EndingEpilogueCatalog.forEnding(ch[0], ending.getId()),
                            ch[0] + " TR epilogue " + ending.getId());

                    UiI18n.setLanguage("en");
                    StoryLocalization.EventTranslation unused = null;
                    StoryLocalization.EndingTranslation enEnding = StoryLocalization.translateEndingForced(ch[0], ending.getId());
                    assertNotNull(enEnding, ch[0] + " missing EN ending for " + ending.getId());
                    assertNotBlankClean(enEnding.title(), ch[0] + " EN title " + ending.getId());
                    assertNotBlankClean(enEnding.rank(), ch[0] + " EN rank " + ending.getId());
                    assertNotBlankClean(enEnding.text(), ch[0] + " EN text " + ending.getId());
                    assertValidEpilogue(EndingEpilogueCatalog.forEnding(ch[0], ending.getId()),
                            ch[0] + " EN epilogue " + ending.getId());
                }
            }
            assertEquals(18, jsonEndingCount, "Expected exactly 18 JSON endings (6+6+6)");

            int classicReportCount = 0;
            for (String ch : new String[]{"ch3", "ch5"}) {
                JsonNode reports = StoryLocalization.loadPackForAudit("en_" + ch).path("report");
                assertTrue(reports.isObject() && reports.size() > 0, ch + " report catalog missing");
                Iterator<Map.Entry<String, JsonNode>> it = reports.fields();
                while (it.hasNext()) {
                    Map.Entry<String, JsonNode> entry = it.next();
                    classicReportCount++;
                    String key = entry.getKey();
                    JsonNode val = entry.getValue();

                    UiI18n.setLanguage("en");
                    assertNotBlankClean(val.path("title").asText(""), ch + " EN report title for " + key);
                    assertValidEpilogue(EndingEpilogueCatalog.forEnding(ch, key),
                            ch + " EN epilogue for " + key);

                    UiI18n.setLanguage("tr");
                    assertValidEpilogue(EndingEpilogueCatalog.forEnding(ch, key),
                            ch + " TR epilogue for " + key);
                }
            }
            assertEquals(24, classicReportCount, "Expected exactly 24 classic report endings (17+7)");
            assertEquals(42, jsonEndingCount + classicReportCount);
        } finally {
            UiI18n.setLanguage(prevLang);
        }
    }

    @Test
    void advisorCouncilAndEnJsonPacksHaveNoCorbaciOrDottedAllCapsLeaks() {
        String prevLang = UiI18n.isEnglish() ? "en" : "tr";
        try {
            UiI18n.setLanguage("en");
            HudSnapshot snap = new HudSnapshot(
                    "ch1", "Prince Mustafa", "1542", "", 2, 10,
                    com.vatan.ui.model.EraTheme.forChapter("ch1"),
                    com.vatan.ui.model.WarMapLayout.profileForChapter("ch1"),
                    "Amasya", 0.25, List.of(), Map.of());
            List<AdvisorCouncil.AdvisorOpinion> ops = AdvisorCouncil.consult(
                    snap, "Test", new String[]{"A", "B"}, List.of(), Map.of(), Set.of());
            assertTrue(ops.stream().anyMatch(o -> "Janissary Commander".equals(o.name())),
                    "EN Ch1 AdvisorCouncil must use 'Janissary Commander'");
            assertTrue(ops.stream().noneMatch(o -> o.name().contains("Çorbacı")),
                    "EN Ch1 AdvisorCouncil must not leak Turkish 'Çorbacı'");
        } finally {
            UiI18n.setLanguage(prevLang);
        }

        for (String packName : new String[]{"en_ch1", "en_ch2", "en_ch3", "en_ch4", "en_ch5"}) {
            JsonNode root = StoryLocalization.loadPackForAudit(packName);
            checkJsonStrings(packName, "", root);
        }
    }

    @Test
    void bitisEkraniCreditsHaveFixedSpelling() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/vatan/ui/BitisEkrani.java"), StandardCharsets.UTF_8);
        assertFalse(src.contains("Mustafa Kamal"), "Mustafa Kemal typo should be fixed");
        assertFalse(src.contains("Müşteşarlığı"), "Müsteşarlığı typo should be fixed");
        assertFalse(src.contains("Genel Kurmay Başkanı"), "Genelkurmay Başkanı typo should be fixed");
        assertFalse(src.contains("Maaliye Nazırı"), "Maliye Nazırı typo should be fixed");
        assertFalse(src.contains("Ahlak Zabıtı Reisi"), "Ahlak Zabıtası Reisi typo should be fixed");
        assertTrue(src.contains("Mustafa Kemal Atatürk"));
        assertTrue(src.contains("Kültür Bakanlığı Müsteşarlığı"));
        assertTrue(src.contains("Genelkurmay Başkanı"));
        assertTrue(src.contains("Maliye Nazırı"));
        assertTrue(src.contains("Ahlak Zabıtası Reisi"));
    }

    private static void checkJsonStrings(String pack, String path, JsonNode node) {
        if (node.isTextual()) {
            String s = node.asText();
            assertFalse(s.contains("Janissary Çorbacı"), pack + " " + path + " contains 'Janissary Çorbacı'");
            assertFalse(BAD_ALL_CAPS_TR_I.matcher(s).find(),
                    pack + " " + path + " contains ALL-CAPS Turkish dotted İ: " + s);
        } else if (node.isObject()) {
            node.fields().forEachRemaining(e -> checkJsonStrings(pack, path + "." + e.getKey(), e.getValue()));
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                checkJsonStrings(pack, path + "[" + i + "]", node.get(i));
            }
        }
    }

    private static void assertValidEpilogue(EndingEpilogueCatalog.EpilogueEntry e, String ctx) {
        assertNotNull(e, ctx + " null");
        assertNotBlankClean(e.personalFate(), ctx + ".personalFate");
        assertNotBlankClean(e.societalImpact(), ctx + ".societalImpact");
        assertNotBlankClean(e.historicalDistinction(), ctx + ".historicalDistinction");
    }

    private static void assertNotBlankClean(String s, String ctx) {
        assertNotNull(s, ctx + " null");
        assertFalse(s.isBlank(), ctx + " blank");
        assertFalse(s.contains("???"), ctx + " contains ???");
        assertFalse(s.contains("TODO"), ctx + " contains TODO");
    }
}
