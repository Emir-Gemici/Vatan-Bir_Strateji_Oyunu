package com.vatan.gameplay;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DiplomaticNegotiationTest {

    @Test
    void allFiveChaptersProvideThreeRoundNegotiation() {
        for (String ch : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            DiplomaticNegotiationEngine.NegotiationDef def = DiplomaticNegotiationEngine.forChapter(ch);
            assertEquals(ch, def.chapterId());
            assertEquals(3, def.rounds().size());
            assertFalse(def.title().isBlank());
            assertFalse(def.counterpartName().isBlank());
        }
    }

    @Test
    void matchingPreferredStancesAchievesTriumph() {
        DiplomaticNegotiationEngine.Session s = DiplomaticNegotiationEngine.startSession("ch1");
        s.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        s.playStance(DiplomaticNegotiationEngine.Stance.COVERT);
        s.playStance(DiplomaticNegotiationEngine.Stance.FIRM);
        assertTrue(s.isFinished());
        assertEquals(DiplomaticNegotiationEngine.Outcome.TRIUMPH, s.getOutcome());
        assertTrue(s.getLeverage() >= 84);
    }

    @Test
    void blindDiplomaticSpamDoesNotGuaranteeTriumph() {
        DiplomaticNegotiationEngine.Session s = DiplomaticNegotiationEngine.startSession("ch1");
        s.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        s.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        s.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        assertTrue(s.isFinished());
        assertNotEquals(DiplomaticNegotiationEngine.Outcome.TRIUMPH, s.getOutcome(),
                "Tek tip körü körüne DIPLOMATIC spam garantili zafer vermemeli");
    }

    @Test
    void excessiveTensionTriggersBreakdown() {
        DiplomaticNegotiationEngine.Session s = DiplomaticNegotiationEngine.startSession("ch2");
        s.playStance(DiplomaticNegotiationEngine.Stance.FIRM);
        s.playStance(DiplomaticNegotiationEngine.Stance.FIRM);
        s.playStance(DiplomaticNegotiationEngine.Stance.FIRM);
        assertTrue(s.isFinished());
        assertEquals(DiplomaticNegotiationEngine.Outcome.BREAKDOWN, s.getOutcome());
    }
}
