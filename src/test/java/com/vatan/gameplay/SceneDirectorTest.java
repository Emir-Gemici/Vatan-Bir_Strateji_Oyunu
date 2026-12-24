package com.vatan.gameplay;

import com.vatan.ui.fx.CharacterPortraitCanvas;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SceneDirectorTest {

    @Test
    void ch1OpeningAndThreeCriticalDecisionsUseThreeBeatChoreography() {
        List<String> heroEvents = List.of(
                "ch1_01_amasya_nakil",
                "ch1_02_yeniceri_mektup",
                "ch1_06_sahte_muhur",
                "ch1_10_nahcivan_yol_ayrimi"
        );
        for (String id : heroEvents) {
            SceneDirectorEngine.DirectedScene sc = SceneDirectorEngine.directEvent(
                    "ch1", id, "Başlık", "Lala Cafer Paşa", "Karar metni",
                    1, 15, 0.45, 25, Set.of(), List.of("Önceki karar hatırlandı."));
            assertEquals(3, sc.beats().size(), id + " için 3 beat bekleniyor");
            assertNotNull(sc.actPhase());
            assertTrue(sc.backdropResource().endsWith("ch1_banner.jpg"));
            assertFalse(sc.callbackSummary().isBlank());
            for (SceneDirectorEngine.SceneBeat b : sc.beats()) {
                assertNotNull(b.cameraPreset());
                assertNotNull(b.mood());
                assertFalse(b.dialogueLine().isBlank());
                assertFalse(b.subtitleCue().isBlank());
            }
        }
    }

    @Test
    void fallbackEventsReceiveTwoBeatDirectionAndValidActProgression() {
        SceneDirectorEngine.DirectedScene sc = SceneDirectorEngine.directEvent(
                "ch2", "ch2_05_maarif_telgraf", "Maarif Hamlesi", "Maarif Nazırı", "Metin",
                6, 15, 0.30, 15, Set.of(), List.of());
        assertEquals(2, sc.beats().size());
        assertEquals(DramaticArcEngine.ActPhase.RISING_TENSION, sc.actPhase());
        assertEquals(DramaticArcEngine.ActPhase.OPENING, DramaticArcEngine.phaseForTurn(1, 15));
        assertEquals(DramaticArcEngine.ActPhase.EPILOGUE, DramaticArcEngine.phaseForTurn(15, 15));
    }

    @Test
    void postDecisionReactionBeatProducesMeaningfulMoodAndCue() {
        SceneDirectorEngine.SceneBeat triumph = SceneDirectorEngine.buildPostDecisionReactionBeat(
                "ch1", "ch1_01_amasya_nakil", "Lala Cafer Paşa", "ADALET", 12, 40, 0.20, Set.of());
        assertEquals(CharacterPortraitCanvas.Mood.TRIUMPH, triumph.mood());
        assertFalse(triumph.dialogueLine().isBlank());
        assertFalse(triumph.subtitleCue().isBlank());

        SceneDirectorEngine.SceneBeat crisis = SceneDirectorEngine.buildPostDecisionReactionBeat(
                "ch1", "ch1_02_yeniceri_mektup", "Ocak Çorbacısı", "ASKERI", -12, -10, 0.85, Set.of());
        assertEquals(CharacterPortraitCanvas.Mood.CRISIS, crisis.mood());
    }

    @Test
    void ch1BondingInterludesAndFailureRecoveryEchoWork() {
        assertTrue(DramaticArcEngine.bondingInterludeFor("ch1", 5).isPresent());
        assertTrue(DramaticArcEngine.bondingInterludeFor("ch1", 11).isPresent());
        assertFalse(DramaticArcEngine.failureRecoveryEcho("ch1", "Padişah Güveni", 0.15).isBlank());
        assertEquals("", DramaticArcEngine.failureRecoveryEcho("ch1", "Padişah Güveni", 0.70));
    }

    @Test
    void dramaticArcCoversAllSixActsAcrossFifteenTurnChapter() {
        assertEquals(DramaticArcEngine.ActPhase.OPENING, DramaticArcEngine.phaseForTurn(1, 15));
        assertEquals(DramaticArcEngine.ActPhase.BONDING, DramaticArcEngine.phaseForTurn(3, 15));
        assertEquals(DramaticArcEngine.ActPhase.RISING_TENSION, DramaticArcEngine.phaseForTurn(6, 15));
        assertEquals(DramaticArcEngine.ActPhase.TURNING_POINT, DramaticArcEngine.phaseForTurn(10, 15));
        assertEquals(DramaticArcEngine.ActPhase.CLIMAX, DramaticArcEngine.phaseForTurn(13, 15));
        assertEquals(DramaticArcEngine.ActPhase.EPILOGUE, DramaticArcEngine.phaseForTurn(15, 15));
    }

    @Test
    void allFiveChaptersExposeAtLeastOneBondingInterlude() {
        assertTrue(DramaticArcEngine.bondingInterludeFor("ch1", 5).isPresent());
        assertTrue(DramaticArcEngine.bondingInterludeFor("ch2", 6).isPresent());
        assertTrue(DramaticArcEngine.bondingInterludeFor("ch3", 8).isPresent());
        assertTrue(DramaticArcEngine.bondingInterludeFor("ch4", 5).isPresent());
        assertTrue(DramaticArcEngine.bondingInterludeFor("ch5", 6).isPresent());
    }

    @Test
    void sceneDirectorUsesEpistemicFlagForCh1ForgedSealDialogue() {
        SceneDirectorEngine.DirectedScene withSecret = SceneDirectorEngine.directEvent(
                "ch1", "ch1_06_sahte_muhur", "Sahte Mühür", "Sır Kâtibi", "Karar",
                8, 15, 0.65, -10, Set.of("gizli_ocak_agi"), List.of());
        SceneDirectorEngine.DirectedScene withoutSecret = SceneDirectorEngine.directEvent(
                "ch1", "ch1_06_sahte_muhur", "Sahte Mühür", "Sır Kâtibi", "Karar",
                8, 15, 0.65, -10, Set.of(), List.of());
        assertNotEquals(withSecret.beats().get(1).dialogueLine(), withoutSecret.beats().get(1).dialogueLine());
    }
}
