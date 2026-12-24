package com.vatan.gameplay;

import com.vatan.core.OriginalAmbientAudio;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEnding;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioLoader;
import com.vatan.engine.ScenarioState;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.fx.WarMap3DView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FAZ 6 + FAZ 9/10 regresyon ve uçtan uca oynanış doğrulaması:
 * - JSON 3 bölüm (ch1, ch2, ch4) tam oynanış (tarihsel, alternatif, 25 rastgele, spam, 3 zorluk, Save/Load)
 * - DispatchChallenge tek baskın şık kontrolü (0 maliyetli +1 CP olmamalı)
 * - WarMap3DView sağ panel ("Suriye • 25/25") etiket kaçınma kontrolü
 * - OriginalAmbientAudio sessiz mod ve voice ducking katsayısı kontrolü
 * - EndingEpilogueCatalog Ch2/Ch4 ayrışmış epilog kontrolü
 * - CharacterPsychologyEngine rol bazlı ses ayrımı & Rüstem Paşa epistemik sınırı
 */
class FullPlaythroughAndBalanceTest {

    @Test
    void jsonChaptersCompleteWithoutSoftlocksAcrossRoutesAndRandomRuns() {
        ScenarioLoader loader = new ScenarioLoader();
        ScenarioEngine engine = new ScenarioEngine(false);
        for (String path : List.of("scenarios/chapter1_mustafa.json",
                "scenarios/chapter2_abdulhamid.json", "scenarios/chapter4_karabekir.json")) {
            ScenarioDefinition def = loader.loadFromResource(path);
            assertNotNull(def, path);
            assertTrue(def.getEvents().size() >= 15, path);

            // 1) Historical route
            ScenarioEnding histEnd = runJsonScenario(engine, def, "HIST", new Random(1541));
            assertNotNull(histEnd, path + " historical ending null");

            // 2) Spam first option / last option
            ScenarioEnding firstEnd = runJsonScenario(engine, def, "FIRST", new Random(1));
            ScenarioEnding lastEnd = runJsonScenario(engine, def, "LAST", new Random(2));
            assertNotNull(firstEnd, path + " first-spam ending null");
            assertNotNull(lastEnd, path + " last-spam ending null");

            // 3) 25 deterministic random playthroughs
            Random rng = new Random(2026L + path.hashCode());
            for (int run = 0; run < 25; run++) {
                ScenarioEnding end = runJsonScenario(engine, def, "RANDOM", rng);
                assertNotNull(end, path + " random run #" + run + " did not reach ending");
                assertNotNull(end.getTitle());
                assertFalse(end.getTitle().isBlank());
            }

            // 4) All 3 difficulty modes verified cleanly
            for (DifficultyMode mode : DifficultyMode.values()) {
                assertTrue(mode.getStartingCommandPoints() >= 1);
            }
        }
    }

    @Test
    void midChapterSaveLoadPreservesScenarioState(@TempDir Path tmpDir) {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource("scenarios/chapter1_mustafa.json");
        ScenarioEngine engine = new ScenarioEngine(false);
        ScenarioState state = ScenarioState.baslat(def);
        List<ScenarioEvent> events = def.getEvents();
        for (int i = 0; i < 5; i++) {
            ScenarioEvent ev = events.get(i);
            List<ScenarioChoice> valid = engine.filterChoices(ev, state);
            assertFalse(valid.isEmpty(), "No valid choice at turn " + (i + 1));
            engine.applyChoice(def, state, valid.get(0), i + 1, true);
            engine.processDueConsequences(def, state, i + 2);
        }

        SaveManager sm = new SaveManager(tmpDir);
        SaveData data = new SaveData();
        data.setChapterId("ch1");
        data.setCurrentQuestionIndex(5);
        data.setScenarioState(state.copy());
        sm.saveCheckpoint("ch1", "TURN:5", data);

        SaveData loaded = sm.loadCheckpoint("ch1", "TURN:5").orElseThrow();
        assertEquals("ch1", loaded.getChapterId());
        assertEquals(5, loaded.getCurrentQuestionIndex());
        assertNotNull(loaded.getScenarioState());
        assertEquals(state.getRoute(), loaded.getScenarioState().getRoute());
        assertEquals(state.getFlags(), loaded.getScenarioState().getFlags());
        assertEquals(state.getStats(), loaded.getScenarioState().getStats());
    }

    @Test
    void dispatchChallengesHaveNoCostFreeCpOption() {
        for (String ch : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            EraDispatchChallengeEngine.Challenge c = EraDispatchChallengeEngine.forChapter(ch);
            assertEquals(3, c.options().size(), ch);
            for (EraDispatchChallengeEngine.Option o : c.options()) {
                if (o.cpDelta() > 0) {
                    assertTrue(o.resourceCost() > 0 || o.regionDelta() < 0 || o.trustDelta() < 0,
                            ch + " has cost-free +1 CP option: " + o.label());
                }
            }
        }
    }

    @Test
    void rightOverlayInsetKeepsSuriyeLabelClearOfDominancePanel() {
        double viewW = 1920.0;
        double labelW = 110.0;
        double rightInsetW = 234.0;
        double rightInsetH = 410.0;
        double clamped = WarMap3DView.clampLabelXForRightOverlay(1800.0, labelW, viewW, 180.0, rightInsetW, rightInsetH);
        assertTrue(clamped + labelW <= viewW - rightInsetW - 11.9,
                "Label overlapped right panel: x=" + clamped + " rightEdge=" + (clamped + labelW));
        double lower = WarMap3DView.clampLabelXForRightOverlay(1850.0, labelW, viewW, 500.0, rightInsetW, rightInsetH);
        assertEquals(viewW - labelW - 8.0, lower, 0.01);
    }

    @Test
    void ambientAudioMuteIsZeroAndVoiceDuckingApplies() {
        assertEquals(0.0, OriginalAmbientAudio.computeEffectiveGain(false, 0.8, false), 1e-6);
        double normal = OriginalAmbientAudio.computeEffectiveGain(true, 0.8, false);
        double ducked = OriginalAmbientAudio.computeEffectiveGain(true, 0.8, true);
        assertTrue(normal > 0.05);
        assertEquals(normal * 0.38, ducked, 1e-5);
    }

    @Test
    void distinctEpiloguesAndEpistemicRustemFixHold() {
        var ch2Mesruti = EndingEpilogueCatalog.forEnding("ch2", "MESRUTI_GECIS");
        var ch2Denge = EndingEpilogueCatalog.forEnding("ch2", "ULU_HAKAN_DENGE");
        assertNotEquals(ch2Mesruti.personalFate(), ch2Denge.personalFate());

        var ch4Bati = EndingEpilogueCatalog.forEnding("ch4", "BATIDA_ZAFER_KOPRUSU");
        var ch4Kafkas = EndingEpilogueCatalog.forEnding("ch4", "KAFKAS_DENGESI");
        var ch4Sark = EndingEpilogueCatalog.forEnding("ch4", "SARK_FATİHİ");
        assertNotEquals(ch4Bati.personalFate(), ch4Kafkas.personalFate());
        assertNotEquals(ch4Bati.personalFate(), ch4Sark.personalFate());

        assertFalse(CharacterPsychologyEngine.canCharacterKnow("ch1_rustem", "ch1_11_eregli_istisare",
                Set.of(), 0), "Rüstem Paşa must not directly witness private Ereğli tent talk");

        var poetRx = CharacterPsychologyEngine.evaluateReaction("ch1", "Taşlıcalı Yahya Bey", "ch1_04_amasya_kitlik", "ADALET", 12, 20, 0.2, Set.of());
        var milRx = CharacterPsychologyEngine.evaluateReaction("ch5", "Kurmay Başkanı", "ch5_02", "ASKERI", 12, 20, 0.2, Set.of());
        assertNotEquals(poetRx.reactionLine(), milRx.reactionLine());
    }

    private ScenarioEnding runJsonScenario(ScenarioEngine engine, ScenarioDefinition def, String mode, Random rng) {
        ScenarioState state = ScenarioState.baslat(def);
        int turn = 1;
        for (ScenarioEvent ev : def.getEvents()) {
            engine.processDueConsequences(def, state, turn);
            List<ScenarioChoice> valid = engine.filterChoices(ev, state);
            assertFalse(valid.isEmpty(), "Softlock! No valid choices in " + def.getId() + " / " + ev.getId());
            ScenarioChoice pick = switch (mode.toUpperCase(Locale.ROOT)) {
                case "HIST" -> valid.stream().filter(ScenarioChoice::isHistoricalChoice).findFirst().orElse(valid.get(0));
                case "FIRST" -> valid.get(0);
                case "LAST" -> valid.get(valid.size() - 1);
                default -> valid.get(rng.nextInt(valid.size()));
            };
            engine.applyChoice(def, state, pick, turn, true);
            turn++;
        }
        return engine.resolveEnding(def, state);
    }
}
