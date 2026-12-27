package com.vatan.ui;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vatan.core.DecisionImpact;
import com.vatan.core.KararKaydi;
import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioLoader;
import com.vatan.engine.ScenarioState;
import com.vatan.ui.model.DecisionJournal;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DecisionJournalTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    private static HudSnapshot snapshot(String chapter, int turn, int morale, int control) {
        return new HudSnapshot(chapter, "", "", "", turn, 65, EraTheme.forChapter(chapter),
                WarMapLayout.profileForChapter(chapter), "Hakkari", .2,
                List.of(new HudSnapshot.StatSnapshot("moral", "Morale", morale, 0, 20, false)),
                Map.of("Hakkari", new HudSnapshot.RegionSnapshot("Hakkari", control, 25)));
    }

    @Test
    void classicTurnRetainsOnlyActualChangesAfterJsonReload() throws Exception {
        var before = snapshot("ch5", 4, 19, 6);
        var after = snapshot("ch5", 4, 20, 4);
        var item = new KararKaydi(4, "Briefing", 1, "Proceed", "");
        item.setImpact(after.changesSince(before));
        var restored = JSON.readValue(JSON.writeValueAsBytes(item), KararKaydi.class);
        assertEquals(item.getImpact(), restored.getImpact());
        assertEquals(Map.of("moral", 1), restored.getImpact().stats());
        assertEquals(Map.of("Hakkari", -2), restored.getImpact().regions());
        assertThrows(UnsupportedOperationException.class, () -> restored.getImpact().stats().clear());
        assertTrue(DecisionJournal.page("ch5", null, restored, after).change().contains("Morale +1"));
        assertThrows(IllegalArgumentException.class, () -> after.changesSince(snapshot("ch3", 4, 19, 6)));
        assertThrows(IllegalArgumentException.class, () -> after.changesSince(snapshot("ch5", 3, 19, 6)));
    }

    @Test
    void cappedStatUsesObservedValueAndLegacyHistoryDoesNotClaimAChange() throws Exception {
        var def = new ScenarioLoader().loadFromResource("/scenarios/chapter1_mustafa.json");
        var state = ScenarioState.baslat(def, 15);
        var stat = def.findStat("halkSevgisi");
        state.setStat(stat, stat.getMax() - 1);
        var old = state.copy();
        var event = def.getEvents().getFirst();
        var choice = event.getChoices().getFirst();
        assertEquals(2, choice.getStatChanges().get(stat.getId()));
        new ScenarioEngine(false).applyChoice(def, state, choice, 1, true);
        var impact = DecisionImpact.between(event.getFocusRegion(), old.getStats(), state.getStats(),
                old.getRegions(), state.getRegions());
        assertEquals(1, impact.stats().get(stat.getId()));
        var legacy = JSON.readValue("{\"tur\":1,\"secilenSik\":1,\"secilenCevap\":\"no match\"}", KararKaydi.class);
        var page = DecisionJournal.page("ch1", def, legacy, null);
        assertNull(legacy.getImpact());
        assertFalse(JSON.writeValueAsString(legacy).contains("impact"));
        assertTrue(page.change().isBlank());
        assertTrue(page.result().isBlank());
        assertEquals("no match", page.choice());
    }

    @Test
    void localizedPageUsesRawChoiceIdAndNeverReplaysOrRevealsTheDelayedEvent() throws Exception {
        var def = new ScenarioLoader().loadFromResource("/scenarios/chapter1_mustafa.json");
        var event = def.getEvents().get(43);
        int index = java.util.stream.IntStream.range(0, event.getChoices().size())
                .filter(i -> event.getChoices().get(i).getDelayedEffect() != null).findFirst().orElseThrow();
        var chosen = event.getChoices().get(index);
        var decision = new KararKaydi(44, event.getTitle(), index == 0 ? 2 : 1, chosen.getText(), "",
                event.getId(), ChoiceIdentity.canonicalId(event.getId(), index));
        var original = JSON.writeValueAsBytes(decision);
        var en = StoryLocalization.translateEventForced("ch1", event.getId());
        String language = UiI18n.getLanguage();
        try {
            for (String lang : List.of("tr", "en")) {
                UiI18n.setLanguage(lang);
                var page = DecisionJournal.page("ch1", def, decision, null);
                assertEquals(lang.equals("en") ? en.choices()[index].strip() : chosen.getText().strip(), page.choice());
                assertTrue(page.result().contains(lang.equals("en") ? en.resultTexts()[index].strip() : chosen.getResultText().strip()));
                assertFalse(page.content().contains(chosen.getDelayedEffect().getTitle()));
                assertEquals(page, DecisionJournal.page("ch1", def, decision, null));
                assertArrayEquals(original, JSON.writeValueAsBytes(decision));
            }
        } finally {
            UiI18n.setLanguage(language);
        }
    }
}
