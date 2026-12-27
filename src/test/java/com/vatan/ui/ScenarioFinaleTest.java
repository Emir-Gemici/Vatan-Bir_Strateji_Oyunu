package com.vatan.ui;

import com.vatan.core.ChapterMetadataCatalog;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.gameplay.EndingEpilogueCatalog;
import com.vatan.gameplay.HistoricalComparison;
import org.junit.jupiter.api.Test;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class ScenarioFinaleTest {
    @Test void everyScenarioFinaleKeepsItsIdentityAfterTranslation() {
        String previous = UiI18n.getLanguage();
        try {
            for (String language : new String[]{"en", "tr"}) {
                UiI18n.setLanguage(language);
                var fates = new HashSet<String>();
                for (String id : new String[]{"ch1", "ch2", "ch4"}) {
                    var chapter = ScenarioRegistry.load(id);
                    assertEquals(id, chapter.getId());
                    for (var ending : chapter.getEndings()) {
                        var report = ScenarioFinale.from(chapter, ending, 25, 65);
                        assertEquals(EndingEpilogueCatalog.forEnding(id, ending.getId()), report.epilogue());
                        assertTrue(fates.add(report.epilogue().personalFate()), ending.getId());
                        assertEquals(ChapterMetadataCatalog.get(id).title(), report.chapterTitle());
                        assertFalse(report.tribute().isBlank());
                        if ("en".equals(language)) {
                            assertNotEquals(chapter.getClosingTribute(), report.tribute());
                            assertTrue(report.alignment().contains("38%"));
                            if (ending.getId().equals("islahat_sultani")) {
                                assertTrue(report.epilogue().personalFate().contains("reforming sultan"));
                                assertFalse(report.epilogue().personalFate().contains("imperial tent"));
                            }
                        } else {
                            assertEquals(chapter.getClosingTribute(), report.tribute());
                            assertEquals(ending.getTitle(), report.title());
                            assertTrue(report.alignment().contains("%38"));
                        }
                    }
                }
                assertEquals(18, fates.size());
                for (int n : new int[]{0, 44, 45, 74, 75, 100}) {
                    String label = HistoricalComparison.alignmentLabel(n, 100);
                    assertTrue(label.contains("en".equals(language) ? n+"%" : "%"+n));
                }
                assertTrue(HistoricalComparison.alignmentLabel(0, 0).endsWith("—"));
            }
        } finally {
            UiI18n.setLanguage(previous);
        }
    }
}
