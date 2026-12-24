package com.vatan.gameplay;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CharacterAutonomyAndDirectorV6Test {

    @Test
    void rosterExpandedToTwentyProfilesAcrossAllFiveChapters() {
        assertEquals(20, CharacterPsychologyEngine.totalProfileCount());
        assertEquals(6, CharacterPsychologyEngine.profilesForChapter("ch1").size());
        assertEquals(4, CharacterPsychologyEngine.profilesForChapter("ch2").size());
        assertEquals(3, CharacterPsychologyEngine.profilesForChapter("ch3").size());
        assertEquals(4, CharacterPsychologyEngine.profilesForChapter("ch4").size());
        assertEquals(3, CharacterPsychologyEngine.profilesForChapter("ch5").size());
    }

    @Test
    void charactersAutonomouslyPushBackWhenMoralBoundaryCrossed() {
        CharacterProfile yahya = CharacterPsychologyEngine.findById("ch1_yahya_bey").orElseThrow();
        var covert = CharacterPsychologyEngine.evaluateAutonomyPushback(yahya, "ISTIHBARAT", 30, 75, 0.30);
        assertTrue(covert.pushedBack(), "Yahya Bey must dissent on covert intrigue");
        assertTrue(covert.loyaltyDelta() < 0);

        CharacterProfile mk = CharacterPsychologyEngine.findById("ch3_mustafa_kemal").orElseThrow();
        var rush = CharacterPsychologyEngine.evaluateAutonomyPushback(mk, "ASKERI", 0, 50, 0.65);
        assertTrue(rush.pushedBack(), "Mustafa Kemal Bey must warn against reckless high-crisis offensive");

        var peaceful = CharacterPsychologyEngine.evaluateAutonomyPushback(yahya, "ADALET", 30, 75, 0.25);
        assertFalse(peaceful.pushedBack());
    }

    @Test
    void multiAxisCharacterStateSeparatesTrustLoyaltyReputation() {
        CharacterProfile rustem = CharacterPsychologyEngine.findById("ch1_rustem").orElseThrow();
        var state = CharacterPsychologyEngine.buildLiveState(rustem, 15, 0.2, List.of("Amasya fermanı okundu."));
        assertEquals(15, state.trust());
        assertNotEquals(state.trust(), state.loyalty());
        assertNotEquals(state.loyalty(), state.reputation());
        assertEquals(1, state.memories().size());
    }

    @Test
    void sceneDirectorProvidesThreeBeatOpeningForAllFiveChapters() {
        for (String ch : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            String evId = "ch1".equals(ch) ? "ch1_01_amasya_nakil" : ch + "_01";
            var scene = SceneDirectorEngine.directEvent(ch, evId, "Açılış", "Baş Müşavir",
                    "Karar metni", 1, 15, 0.35, 10, Set.of(), List.of("İlk anı"));
            assertEquals(3, scene.beats().size(), "Opening scene for " + ch + " must have 3 directed beats");
            assertTrue(scene.lightingTintHex().startsWith("#"));
        }
    }
}
