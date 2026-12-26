package com.vatan.ui;

import com.vatan.engine.ChoiceOrderer;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioLoader;
import com.vatan.gameplay.HistoricalTicker;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ChoiceOrdererAndTickerTest {

    @Test
    void choiceOrdererIsDeterministicAndEliminatesFirstSlotBias() {
        ScenarioLoader loader = new ScenarioLoader();
        int total = 0;
        int firstSlot = 0;
        for (String[] ch : new String[][]{
                {"ch1", "/scenarios/chapter1_mustafa.json"},
                {"ch2", "/scenarios/chapter2_abdulhamid.json"},
                {"ch4", "/scenarios/chapter4_karabekir.json"}
        }) {
            ScenarioDefinition def = loader.loadFromResource(ch[1]);
            for (ScenarioEvent ev : def.getEvents()) {
                List<ScenarioChoice> ord1 = ChoiceOrderer.orderDeterministically(ch[0], ev.getId(), ev.getChoices());
                List<ScenarioChoice> ord2 = ChoiceOrderer.orderDeterministically(ch[0], ev.getId(), ev.getChoices());
                assertEquals(ord1, ord2, "Aynı olay için sıra deterministik olmalı");
                assertEquals(ev.getChoices().size(), ord1.size());
                if (!ord1.isEmpty() && ev.getChoices().stream().anyMatch(ScenarioChoice::isHistoricalChoice)) {
                    total++;
                    if (ord1.get(0).isHistoricalChoice()) {
                        firstSlot++;
                    }
                }
            }
        }
        assertEquals(195, total);
        assertTrue(firstSlot < 110, "Tarihî şık [1] sırasında çok baskın kalmamalı: " + firstSlot + "/" + total);
        assertTrue(firstSlot > 20, "Tarihî şık tamamen [1] dışına itilmemeli: " + firstSlot + "/" + total);
    }

    @Test
    void historicalTickerSwitchesCleanlyBetweenTurkishAndEnglish() {
        String prev = UiI18n.getLanguage();
        try {
            HudSnapshot snap = new HudSnapshot("ch1", "Chapter 1", "1541–1553", "SADAKAT",
                    1, 15, EraTheme.OTTOMAN_GOLDEN, WarMapLayout.MapProfile.OTTOMAN_GRAND, "Amasya",
                    0.8, List.of(), Map.of());
            UiI18n.setLanguage("tr");
            String tr = HistoricalTicker.buildLine(snap, "");
            assertTrue(tr.contains("DİVAN ÇAVUŞU"));
            assertTrue(tr.contains("KRİTİK ALARM"));
            assertTrue(tr.contains("Rota: Sadakat"));

            UiI18n.setLanguage("en");
            String en = HistoricalTicker.buildLine(snap, "Council Decree");
            assertTrue(en.contains("DIVAN HERALD"));
            assertTrue(en.contains("CRITICAL ALERT"));
            assertTrue(en.contains("Latest: Council Decree"));
            assertTrue(en.contains("Route: Loyalty"));
            assertFalse(en.contains("SADAKAT"), "Raw route code must not leak in EN ticker");
            assertFalse(en.contains("Son gelişme"));
            assertFalse(en.contains("DİVAN"));
        } finally {
            UiI18n.setLanguage(prev);
        }
    }
}
