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

    @Test
    void chapter1FarkliSecimlerleUcFarkliSonaUlasir() {
        // Altın çağ (sadakat + sahte mühür bozuldu) — 15 olay
        ScenarioEnding golden = playChapter("ch1", 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        assertEquals("altin_cag", golden.getId());

        // Yeniçeri ihtilali (taht yürüyüşü) — 15 olay
        ScenarioEnding revolt = playChapter("ch1", 3, 3, 2, 2, 2, 2, 3, 2, 2, 2, 2, 2, 3, 1, 1);
        assertEquals("yeniceri_ihtilali", revolt.getId());

        // Aköyük tarihsel son (sadakat ama sahte mektup bozulmadı -> fitne yüksek, kılıçsız yürüyüş) — 15 olay
        ScenarioEnding historical = playChapter("ch1", 1, 2, 1, 3, 2, 2, 3, 3, 1, 1, 1, 1, 2, 2, 1);
        assertEquals("akoyuk_sehzadesi", historical.getId());
    }

    @Test
    void chapter2VeChapter4FarkliSonlaraUlasir() {
        ScenarioEnding ch2Good = playChapter("ch2", 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3, 1, 1);
        assertEquals("ulu_hakan_denge", ch2Good.getId());

        ScenarioEnding ch2Reform = playChapter("ch2", 2, 1, 1, 1, 1, 1, 1, 2, 1, 1, 1, 1, 2, 1, 1);
        assertEquals("mesruti_sultan", ch2Reform.getId());

        ScenarioEnding ch4West = playChapter("ch4", 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 1, 1, 1);
        assertEquals("batida_zafer_koprusu", ch4West.getId());

        ScenarioEnding ch4East = playChapter("ch4", 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        assertEquals("sark_fatihi", ch4East.getId());
    }

    @Test
    void senaryoOrtasiKayitVeDevamEtmeCalisir() {
        SaveManager saveManager = new SaveManager(tempDir);
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioState state = ScenarioState.baslat(def);
        List<KararKaydi> gecmis = new ArrayList<>();

        // İlk 8 olayı simüle et ve kaydet (15 olaylık ch1'de sahte mühür index 7'de)
        ScenarioEngine engine = new ScenarioEngine(false);
        for (int i = 0; i < 8; i++) {
            ScenarioEvent ev = def.getEvents().get(i);
            ScenarioChoice ch = ev.getChoices().get(0);
            engine.applyChoice(def, state, ch, true);
            gecmis.add(new KararKaydi(i + 1, ev.getTitle(), 1, ch.getText(), state.getRoute()));
        }

        SaveData save = new SaveData();
        save.setChapterId("ch1");
        save.setChapterTitle(def.getTitle());
        save.setCurrentQuestionIndex(8);
        save.setKararGecmisi(gecmis);
        save.setScenarioState(state.copy());
        saveManager.kaydet("slot1", save);

        SaveData loaded = saveManager.yukle("slot1").orElseThrow();
        assertTrue(loaded.getScenarioState().hasFlag("sahte_mektup_bozuldu"));

        InputHandler.setInstance(new InputHandler(new ByteArrayInputStream("1\n1\n1\n1\n1\n1\n1\n".getBytes(StandardCharsets.UTF_8))));
        ScenarioEnding ending = engine.run(def, loaded.getScenarioState(), loaded.getCurrentQuestionIndex(), loaded.getKararGecmisi(), saveManager);
        assertNotNull(ending);
        assertEquals("altin_cag", ending.getId());
        assertEquals(15, loaded.getKararGecmisi().size());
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
