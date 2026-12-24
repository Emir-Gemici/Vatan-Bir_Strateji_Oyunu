package com.vatan.gameplay;

import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ClassicNarrativeOverlayTest {

    @Test
    void ch3AndCh5ProvideNonEmptyAgendasAndEchoes() {
        List<ClassicNarrativeOverlay.CharacterAgenda> ch3Ag = ClassicNarrativeOverlay.agendasFor("ch3");
        List<ClassicNarrativeOverlay.CharacterAgenda> ch5Ag = ClassicNarrativeOverlay.agendasFor("ch5");
        assertEquals(3, ch3Ag.size());
        assertEquals(3, ch5Ag.size());

        assertFalse(ClassicNarrativeOverlay.allEchoesFor("ch3").isEmpty());
        assertFalse(ClassicNarrativeOverlay.allEchoesFor("ch5").isEmpty());
        assertTrue(ClassicNarrativeOverlay.echoForTurn("ch3", 14).isPresent());
        assertTrue(ClassicNarrativeOverlay.echoForTurn("ch5", 7).isPresent());
    }

    @Test
    void nonClassicChaptersAndUnknownTurnsReturnEmpty() {
        assertTrue(ClassicNarrativeOverlay.agendasFor("ch1").isEmpty());
        assertTrue(ClassicNarrativeOverlay.agendasFor("ch2").isEmpty());
        assertTrue(ClassicNarrativeOverlay.agendasFor("ch4").isEmpty());
        assertTrue(ClassicNarrativeOverlay.agendasFor(null).isEmpty());
        assertEquals(Optional.empty(), ClassicNarrativeOverlay.echoForTurn("ch3", 999));
        assertEquals("", ClassicNarrativeOverlay.epilogueFor("ch1", Map.of()));
    }

    @Test
    void overlayProducesDistinctEpiloguesWithoutMutatingClassicStats() {
        IndikatorlerCh3 ind3 = new IndikatorlerCh3();
        IndikatorlerCh5 ind5 = new IndikatorlerCh5();
        int preAsker = ind3.getAskerMorali();
        int preHakimiyet = ind5.getBolgeHakimiyeti();

        String hi3 = ClassicNarrativeOverlay.epilogueFor("ch3", Map.of("Ordu & Subaylar", 25, "Halk Desteği", 15));
        String lo3 = ClassicNarrativeOverlay.epilogueFor("ch3", Map.of("Ordu & Subaylar", -10, "Halk Desteği", -5));
        String hi5 = ClassicNarrativeOverlay.epilogueFor("ch5", Map.of("Bölge Halkı", 15, "Kurmay Heyeti", 15));
        String lo5 = ClassicNarrativeOverlay.epilogueFor("ch5", Map.of("Bölge Halkı", 0, "Kurmay Heyeti", 0));

        assertNotEquals(hi3, lo3);
        assertNotEquals(hi5, lo5);
        assertFalse(hi3.isBlank());
        assertFalse(hi5.isBlank());
        assertEquals(preAsker, ind3.getAskerMorali());
        assertEquals(preHakimiyet, ind5.getBolgeHakimiyeti());
    }
}
