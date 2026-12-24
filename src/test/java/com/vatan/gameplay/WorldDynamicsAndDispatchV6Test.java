package com.vatan.gameplay;

import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioLoader;
import com.vatan.engine.ScenarioState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorldDynamicsAndDispatchV6Test {

    @Test
    void worldPulseComputesNinthSocialTensionAxisAndDisclosure() throws Exception {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource("/scenarios/chapter1_mustafa.json");
        ScenarioState state = ScenarioState.baslat(def);
        var pulse = WorldDynamicsEngine.computePulse(def, state, "Haziran 1541");
        assertTrue(pulse.socialTensionRatio() >= 0.0 && pulse.socialTensionRatio() <= 1.0);
        assertEquals("Yaz", pulse.seasonLabel());
        assertFalse(WorldDynamicsEngine.abstractionDisclosure().isBlank());
    }

    @Test
    void allFiveErasHaveUniqueEpiloguesAndDispatchChallenges() {
        for (String ch : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            var chg = EraDispatchChallengeEngine.forChapter(ch);
            assertEquals(ch, chg.chapterId());
            assertFalse(chg.title().isBlank());
            assertEquals(3, chg.options().size());
            for (var opt : chg.options()) {
                assertFalse(opt.label().isBlank());
                assertFalse(opt.resultText().isBlank());
            }

            var epi = EndingEpilogueCatalog.forEnding(ch, "TARIHSEL");
            assertFalse(epi.personalFate().isBlank());
            assertFalse(epi.societalImpact().isBlank());
            assertFalse(epi.historicalDistinction().isBlank());
        }
    }

    @Test
    void ch3EndingEpiloguesDifferByRoute() {
        var turan = EndingEpilogueCatalog.forEnding("ch3", "TURAN");
        var cumhuriyet = EndingEpilogueCatalog.forEnding("ch3", "CUMHURIYET");
        assertNotEquals(turan.personalFate(), cumhuriyet.personalFate());
        assertNotEquals(turan.societalImpact(), cumhuriyet.societalImpact());
    }
}
