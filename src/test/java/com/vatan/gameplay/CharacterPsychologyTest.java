package com.vatan.gameplay;

import com.vatan.ui.fx.CharacterPortraitCanvas;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CharacterPsychologyTest {

    @Test
    void allFiveChaptersHaveDeepCharacterProfiles() {
        assertTrue(CharacterPsychologyEngine.totalProfileCount() >= 15);
        for (String ch : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            List<CharacterProfile> profiles = CharacterPsychologyEngine.profilesForChapter(ch);
            assertTrue(profiles.size() >= 2, ch + " en az 2 derin karakter içermeli");
            for (CharacterProfile p : profiles) {
                assertFalse(p.personality().isBlank());
                assertFalse(p.ideals().isBlank());
                assertFalse(p.personalGoal().isBlank());
                assertFalse(p.coreFear().isBlank());
                assertFalse(p.innerContradiction().isBlank());
            }
        }
    }

    @Test
    void epistemicBoundariesBlockSecretFlagsFromUnauthorizedCharacters() {
        Set<String> active = Set.of("gizli_ocak_agi");
        // Taşlıcalı Yahya Bey ve Sultan Süleyman gizli ocak ağını düşük sızıntıda BİLEMEZ!
        assertFalse(CharacterPsychologyEngine.canCharacterKnow("ch1_yahya_bey", "gizli_ocak_agi", active, 30));
        assertFalse(CharacterPsychologyEngine.canCharacterKnow("ch1_suleyman", "gizli_ocak_agi", active, 50));
        // Ocak Çorbacısı ve Lala Cafer Paşa doğrudan bilgi sahibidir
        assertTrue(CharacterPsychologyEngine.canCharacterKnow("ch1_corbaci", "gizli_ocak_agi", active, 10));
        assertTrue(CharacterPsychologyEngine.canCharacterKnow("ch1_lala_cafer", "gizli_ocak_agi", active, 10));
        // Sızıntı eşiği (>= 75) aşılırsa gizli bilgi artık bilinir hâle gelir
        assertTrue(CharacterPsychologyEngine.canCharacterKnow("ch1_suleyman", "gizli_ocak_agi", active, 80));
    }

    @Test
    void computeMoodReachesAllSixEmotionalStates() {
        EnumSet<CharacterPortraitCanvas.Mood> seen = EnumSet.noneOf(CharacterPortraitCanvas.Mood.class);
        seen.add(CharacterPsychologyEngine.computeMood(0.20, 10, false, false)); // CALM
        seen.add(CharacterPsychologyEngine.computeMood(0.20, 48, false, false)); // TRUSTED
        seen.add(CharacterPsychologyEngine.computeMood(0.52, 0, false, false));  // TENSE
        seen.add(CharacterPsychologyEngine.computeMood(0.85, 0, false, false));  // CRISIS
        seen.add(CharacterPsychologyEngine.computeMood(0.30, 10, true, false));  // SOLEMN
        seen.add(CharacterPsychologyEngine.computeMood(0.20, 25, false, true));  // TRIUMPH
        assertEquals(EnumSet.allOf(CharacterPortraitCanvas.Mood.class), seen);
    }

    @Test
    void reactionReflectsPositiveAndNegativeTrustShifts() {
        CharacterPsychologyEngine.CharacterReaction pos = CharacterPsychologyEngine.evaluateReaction(
                "ch1", "Lala Cafer Paşa", "ch1_01_amasya_nakil", "ADALET", 12, 42, 0.2, Set.of());
        CharacterPsychologyEngine.CharacterReaction neg = CharacterPsychologyEngine.evaluateReaction(
                "ch1", "Ocak Çorbacısı", "ch1_02_yeniceri_mektup", "ASKERI", -12, -20, 0.78, Set.of("gizli_ocak_agi"));
        assertTrue(pos.emotionalShiftNote().contains("+12"));
        assertTrue(neg.emotionalShiftNote().contains("-12"));
        assertEquals(CharacterPortraitCanvas.Mood.CRISIS, neg.mood());
    }
}
