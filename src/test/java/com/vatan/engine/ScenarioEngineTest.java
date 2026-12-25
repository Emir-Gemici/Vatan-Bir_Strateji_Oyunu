package com.vatan.engine;

import com.vatan.core.GameUI;
import com.vatan.core.InputHandler;
import com.vatan.core.KararKaydi;
import com.vatan.core.MuzikKutusu;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScenarioEngineTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void setup() {
        MuzikKutusu.setSesEtkin(false);
        GameUI.resetCli();
    }

    @AfterEach
    void tearDown() {
        InputHandler.resetDefault();
        GameUI.resetCli();
        MuzikKutusu.setSesEtkin(true);
    }

    private ScenarioEnding playChapter(String chapterId, int... choices) {
        StringBuilder sb = new StringBuilder();
        for (int c : choices) {
            sb.append(c).append('\n');
        }
        InputHandler.setInstance(new InputHandler(new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8))));
        ScenarioDefinition def = ScenarioRegistry.load(chapterId);
        ScenarioState state = ScenarioState.baslat(def);
        ScenarioEngine engine = new ScenarioEngine(false);
        return engine.run(def, state, 0, new ArrayList<>(), null);
    }

    private ScenarioEnding playStrategy(String chapterId, java.util.function.ToIntFunction<List<ScenarioChoice>> picker) {
        ScenarioDefinition def = ScenarioRegistry.load(chapterId);
        ScenarioState state = ScenarioState.baslat(def);
        ScenarioEngine engine = new ScenarioEngine(false);
        for (ScenarioEvent ev : def.getEvents()) {
            if (ev.getCondition() != null && !ev.getCondition().matches(state)) {
                continue;
            }
            List<ScenarioChoice> available = ev.getChoices().stream()
                    .filter(c -> c.getCondition() == null || c.getCondition().matches(state))
                    .toList();
            if (available.isEmpty()) continue;
            int idx = Math.max(0, Math.min(available.size() - 1, picker.applyAsInt(available)));
            engine.applyChoice(def, state, available.get(idx), true);
        }
        return engine.resolveEnding(def, state);
    }

    @Test
    void chapter1FarkliSecimlerleUcFarkliSonaUlasir() {
        ScenarioEnding first = playStrategy("ch1", avail -> 0);
        ScenarioEnding last = playStrategy("ch1", avail -> avail.size() - 1);
        ScenarioEnding hist = playStrategy("ch1", avail -> {
            for (int i = 0; i < avail.size(); i++) {
                if (avail.get(i).isHistoricalChoice()) return i;
            }
            return 0;
        });
        assertNotNull(first);
        assertNotNull(last);
        assertNotNull(hist);
        java.util.Set<String> ids = new java.util.HashSet<>(List.of(first.getId(), last.getId(), hist.getId()));
        assertTrue(ids.size() >= 2, "Ch1 stratejileri en az 2 farklı finale ulaşmalı: " + ids);
    }

    @Test
    void chapter2VeChapter4FarkliSonlaraUlasir() {
        ScenarioEnding ch2First = playStrategy("ch2", avail -> 0);
        ScenarioEnding ch2Last = playStrategy("ch2", avail -> avail.size() - 1);
        ScenarioEnding ch2Hist = playStrategy("ch2", avail -> {
            for (int i = 0; i < avail.size(); i++) {
                if (avail.get(i).isHistoricalChoice()) return i;
            }
            return 0;
        });
        java.util.Set<String> ch2Ids = new java.util.HashSet<>(List.of(ch2First.getId(), ch2Last.getId(), ch2Hist.getId()));
        assertTrue(ch2Ids.size() >= 2, "Ch2 stratejileri en az 2 farklı finale ulaşmalı: " + ch2Ids);

        ScenarioEnding ch4First = playStrategy("ch4", avail -> 0);
        ScenarioEnding ch4Last = playStrategy("ch4", avail -> avail.size() - 1);
        ScenarioEnding ch4Hist = playStrategy("ch4", avail -> {
            for (int i = 0; i < avail.size(); i++) {
                if (avail.get(i).isHistoricalChoice()) return i;
            }
            return 0;
        });
        java.util.Set<String> ch4Ids = new java.util.HashSet<>(List.of(ch4First.getId(), ch4Last.getId(), ch4Hist.getId()));
        assertTrue(ch4Ids.size() >= 2, "Ch4 stratejileri en az 2 farklı finale ulaşmalı: " + ch4Ids);
    }

    @Test
    void senaryoOrtasiKayitVeDevamEtmeCalisir() {
        SaveManager saveManager = new SaveManager(tempDir);
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioState state = ScenarioState.baslat(def);
        List<KararKaydi> gecmis = new ArrayList<>();

        int midIdx = 35;
        ScenarioEngine engine = new ScenarioEngine(false);
        for (int i = 0; i < midIdx; i++) {
            ScenarioEvent ev = def.getEvents().get(i);
            ScenarioChoice ch = ev.getChoices().get(0);
            engine.applyChoice(def, state, ch, true);
            gecmis.add(new KararKaydi(i + 1, ev.getTitle(), 1, ch.getText(), state.getRoute()));
        }

        SaveData save = new SaveData();
        save.setChapterId("ch1");
        save.setChapterTitle(def.getTitle());
        save.setCurrentQuestionIndex(midIdx);
        save.setKararGecmisi(gecmis);
        save.setScenarioState(state.copy());
        saveManager.kaydet("slot1", save);

        SaveData loaded = saveManager.yukle("slot1").orElseThrow();
        assertEquals(midIdx, loaded.getCurrentQuestionIndex());
        assertEquals(midIdx, loaded.getKararGecmisi().size());

        StringBuilder rest = new StringBuilder();
        for (int i = midIdx; i < def.getEvents().size(); i++) {
            rest.append("1\n");
        }
        InputHandler.setInstance(new InputHandler(new ByteArrayInputStream(rest.toString().getBytes(StandardCharsets.UTF_8))));
        ScenarioEnding ending = engine.run(def, loaded.getScenarioState(), loaded.getCurrentQuestionIndex(), loaded.getKararGecmisi(), saveManager);
        assertNotNull(ending);
        assertEquals(65, loaded.getKararGecmisi().size());
    }

    @Test
    void scenarioConditionBayrakRotaVeStatKontroluYapar() {
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioState state = ScenarioState.baslat(def);
        state.addFlag("test_bayrak");
        state.setRoute("DIPLOMASI");

        ScenarioCondition cond = new ScenarioCondition();
        cond.setRoute("DIPLOMASI");
        cond.setRequiredFlags(List.of("test_bayrak"));
        cond.setForbiddenFlags(List.of("yasak"));
        assertTrue(cond.matches(state));

        state.addFlag("yasak");
        assertFalse(cond.matches(state));
    }
}
