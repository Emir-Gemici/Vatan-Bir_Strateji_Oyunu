package com.vatan.gameplay;

import com.vatan.ui.UiI18n;
import com.vatan.ui.fx.CharacterPortraitCanvas.Mood;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DirectorLanguageTest {
    private final String original = UiI18n.getLanguage();

    @AfterEach
    void resetLanguage() {
        UiI18n.setLanguage(original);
    }

    @Test
    void portraitLabelsFollowLanguageChangesEvenAfterEnumInitialization() {
        UiI18n.setLanguage("tr");
        assertEquals(List.of("Sükûnet", "Güvenilir", "Gergin", "Kriz", "Vakar", "Zafer"),
                Arrays.stream(Mood.values()).map(Mood::getLabel).toList());
        UiI18n.setLanguage("en");
        assertEquals(List.of("Calm", "Trusted", "Tense", "Crisis", "Solemn", "Triumphant"),
                Arrays.stream(Mood.values()).map(Mood::getLabel).toList());
    }

    @Test
    void directedEventsKeepTheirScriptAndUseTheActualDecisionInBothLanguages() {
        for (String id : List.of("ch1_01_amasya_nakil", "ch1_02_yeniceri_mektup",
                "ch1_06_sahte_muhur", "ch1_10_nahcivan_yol_ayrimi")) {
            var tr = direct(id, "tr", Set.of());
            var en = direct(id, "en", Set.of());
            assertEquals(tr.actPhase(), en.actPhase());
            assertEquals(3, en.beats().size());
            for (int i = 0; i < 3; i++) {
                var a = tr.beats().get(i);
                var b = en.beats().get(i);
                assertEquals(a.mood(), b.mood());
                assertEquals(a.cameraPreset(), b.cameraPreset());
                assertNotEquals(a.dialogueLine(), b.dialogueLine());
                assertNotEquals(a.subtitleCue(), b.subtitleCue());
            }
            assertEquals("Your choice", en.beats().getLast().dialogueLine());
            assertEquals("Kararınız", tr.beats().getLast().dialogueLine());
        }
    }

    @Test
    void theSecretCourierIsOnlyMentionedWhenKnown() {
        String id = "ch1_06_sahte_muhur";
        assertFalse(direct(id, "en", Set.of()).beats().get(1).dialogueLine().contains("secret couriers"));
        assertTrue(direct(id, "en", Set.of("gizli_ocak_agi")).beats().get(1).dialogueLine().contains("secret couriers"));
    }

    @Test
    void openingDoesNotRepeatTheTitleAcrossTheCardBodyAndSubtitles() {
        for (String lang : List.of("tr", "en")) {
            var beat = direct("ch1_m01_saruhan_berati", lang, Set.of()).beats().getFirst();
            assertFalse(beat.dialogueLine().isBlank());
            assertFalse(beat.dialogueLine().contains("SENTINEL"));
            assertFalse(beat.subtitleCue().contains("SENTINEL"));
        }
    }

    private static SceneDirectorEngine.DirectedScene direct(String id, String language, Set<String> flags) {
        UiI18n.setLanguage(language);
        return SceneDirectorEngine.directEvent("ch1", id, "SENTINEL", "Lala", UiI18n.t("Kararınız", "Your choice"),
                1, 65, 0.2, 15, flags, List.of());
    }
}
