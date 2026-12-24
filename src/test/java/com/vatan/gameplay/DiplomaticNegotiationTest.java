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

    @Test
    void consecutiveRepeatTriggersAdaptiveCounter() {
        DiplomaticNegotiationEngine.Session first = DiplomaticNegotiationEngine.startSession("ch3");
        first.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        int levAfter1 = first.getLeverage();
        int tenAfter1 = first.getTension();
        first.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        int levDelta2 = first.getLeverage() - levAfter1;
        assertTrue(levDelta2 < 11, "Aynı hamlenin tekrarı etkiyi yarıya indirmeli");
        assertTrue(first.getTension() >= tenAfter1, "Aynı hamlenin tekrarı gerilimi artırmalı");
        assertTrue(first.getLastFeedback().contains("karşı hamle"));
    }

    @Test
    void trustAndPreparedFrontShiftInitialLeverage() {
        DiplomaticNegotiationEngine.Session base = DiplomaticNegotiationEngine.startSession("ch4", 0, 1, 0.5, false);
        DiplomaticNegotiationEngine.Session strong = DiplomaticNegotiationEngine.startSession("ch4", 50, 2, 0.8, true);
        DiplomaticNegotiationEngine.Session weak = DiplomaticNegotiationEngine.startSession("ch4", -40, 0, 0.2, false);
        assertTrue(strong.getLeverage() > base.getLeverage());
        assertTrue(strong.getTension() < base.getTension());
        assertTrue(weak.getLeverage() < base.getLeverage());
        assertTrue(strong.isPreparedFrontBonus());
    }

    @Test
    void concessionOfferLeadsToStrategicConcessionOutcome() {
        DiplomaticNegotiationEngine.Session s = DiplomaticNegotiationEngine.startSession("ch1", 25, 2, 0.7, true);
        s.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        s.playStance(DiplomaticNegotiationEngine.Stance.CONCESSION_OFFER);
        s.playStance(DiplomaticNegotiationEngine.Stance.FIRM);
        assertTrue(s.isFinished());
        assertTrue(s.isConcessionUsed());
        assertEquals(DiplomaticNegotiationEngine.Outcome.STRATEGIC_CONCESSION, s.getOutcome());
    }

    @Test
    void allChaptersDeclareDistinctPersonalityAndAgenda() {
        for (String ch : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            DiplomaticNegotiationEngine.NegotiationDef def = DiplomaticNegotiationEngine.forChapter(ch);
            assertNotNull(def.personality());
            assertFalse(def.counterpartAgenda().isBlank());
        }
    }
}
