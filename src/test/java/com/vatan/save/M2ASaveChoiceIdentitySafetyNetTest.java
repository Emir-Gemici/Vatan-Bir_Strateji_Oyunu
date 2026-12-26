package com.vatan.save;

import com.vatan.core.KararKaydi;
import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ChoiceIdentity.PresentationSlot;
import com.vatan.engine.DelayedConsequence;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEnding;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class M2ASaveChoiceIdentitySafetyNetTest {

    private static final String FIXTURE_ROOT = "/fixtures/saves/m2a/";
    private static final String[] FIXTURE_FILES = {
            "legacy_v4_1_9422b92_ch3.json",
            "legacy_v4_2_56231cd_ch1_pre_t44.json",
            "legacy_v4_8_956f374_ch1_slot_only_unknown.json",
            "legacy_v5_0_1dd2aec_ch1_pending_echo.json"
    };

    @TempDir
    Path tempDir;

    private record RunResult(
            ScenarioState finalState,
            ScenarioEnding ending,
            List<KararKaydi> history,
            List<String> echoLog,
            Map<String, List<String>> seenGuiOrder
    ) {
    }

    private static String sha256(byte[] bytes) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(bytes);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format(Locale.ROOT, "%02x", b));
        }
        return sb.toString();
    }

    private static String sha256Resource(String resourcePath) throws Exception {
        try (InputStream is = M2ASaveChoiceIdentitySafetyNetTest.class.getResourceAsStream(resourcePath)) {
            assertNotNull(is, "Missing classpath resource: " + resourcePath);
            return sha256(is.readAllBytes());
        }
    }

    private static String sha256File(Path path) throws Exception {
        return sha256(Files.readAllBytes(path));
    }

    private static int findTurnIndex(ScenarioDefinition def, String eventId) {
        for (int i = 0; i < def.getEvents().size(); i++) {
            if (eventId.equals(def.getEvents().get(i).getId())) {
                return i;
            }
        }
        throw new AssertionError("Event not found: " + eventId);
    }

    private static PresentationSlot pickByCanonicalId(List<PresentationSlot> available, String canonicalId) {
        for (PresentationSlot slot : available) {
            if (canonicalId.equals(slot.choiceId())) {
                return slot;
            }
        }
        throw new AssertionError("Canonical choice not unlocked/found: " + canonicalId);
    }

    /**
     * Picks the deterministic Ch1 action for a turn given path choice at T44.
     * Both paths share identical choices on every turn except T44 (#3 vs #1)
     * and T60 (#2 unlocked on main path vs #5 fallback on counter path).
     */
    private static PresentationSlot chooseForCh1Path(
            ScenarioEvent ev,
            List<PresentationSlot> available,
            boolean mainPath
    ) {
        String id = ev.getId();
        if ("ch1_02_yeniceri_mektup".equals(id)) {
            return pickByCanonicalId(available, "ch1_02_yeniceri_mektup#2"); // sets ocak_sadakat_emri
        }
        if ("ch1_04b_sivas_karsilama".equals(id)) {
            return pickByCanonicalId(available, "ch1_04b_sivas_karsilama#1"); // conditional on ocak_sadakat_emri
        }
        if ("ch1_06_sahte_muhur".equals(id)) {
            return pickByCanonicalId(available, mainPath ? "ch1_06_sahte_muhur#3" : "ch1_06_sahte_muhur#1");
        }
        if ("ch1_09_cihangir_uyari".equals(id)) {
            return pickByCanonicalId(available, "ch1_09_cihangir_uyari#2");
        }
        if ("ch1_10_nahcivan_yol_ayrimi".equals(id)) {
            return pickByCanonicalId(available, "ch1_10_nahcivan_yol_ayrimi#1"); // route SADAKAT
        }
        if ("ch1_11_eregli_istisare".equals(id)) {
            return pickByCanonicalId(available, mainPath ? "ch1_11_eregli_istisare#2" : "ch1_11_eregli_istisare#5");
        }
        // Prefer historical choice if unlocked; otherwise highest kanuniGuveni/halkSevgisi and lowest fitneTehlikesi.
        PresentationSlot best = available.get(0);
        int bestScore = Integer.MIN_VALUE;
        for (PresentationSlot slot : available) {
            ScenarioChoice c = slot.choice();
            int score = 0;
            if (c.isHistoricalChoice()) score += 5;
            if (c.getStatChanges() != null) {
                score += c.getStatChanges().getOrDefault("kanuniGuveni", 0) * 3;
                score += c.getStatChanges().getOrDefault("halkSevgisi", 0) * 3;
                score -= c.getStatChanges().getOrDefault("fitneTehlikesi", 0) * 4;
            }
            if (score > bestScore || (score == bestScore && slot.rawIndex() < best.rawIndex())) {
                bestScore = score;
                best = slot;
            }
        }
        return best;
    }

    private RunResult runCh1Segment(
            ScenarioDefinition def,
            ScenarioEngine engine,
            ScenarioState state,
            int startIdx,
            int endIdxExclusive,
            List<KararKaydi> history,
            List<String> echoLog,
            Map<String, List<String>> seenGuiOrder,
            boolean mainPath
    ) {
        for (int i = startIdx; i < endIdxExclusive && !state.isEnded(); i++) {
            ScenarioEvent ev = def.getEvents().get(i);
            if (ev.getCondition() != null && !ev.getCondition().matches(state)) {
                continue;
            }
            int turn = i + 1;
            List<DelayedConsequence> fired = engine.processDueConsequences(def, state, turn);
            for (DelayedConsequence d : fired) {
                echoLog.add("T" + turn + ":" + d.getId());
            }
            StoryLocalization.EventTranslation evTr = StoryLocalization.translateEvent("ch1", ev.getId());
            List<PresentationSlot> guiSlots = ChoiceIdentity.resolveGuiSlots("ch1", ev, state, evTr);
            seenGuiOrder.put(ev.getId(), guiSlots.stream().map(PresentationSlot::choiceId).toList());
            List<PresentationSlot> available = ChoiceIdentity.resolveGuiAvailable("ch1", ev, state, evTr);
            if (available.isEmpty()) {
                continue;
            }
            PresentationSlot picked = chooseForCh1Path(ev, available, mainPath);
            engine.applyChoice(def, state, picked.choice(), turn, true);
            history.add(new KararKaydi(
                    turn,
                    ev.getTitle(),
                    picked.visibleIndex(),
                    picked.choice().getText(),
                    state.getRoute(),
                    ev.getId(),
                    picked.choiceId()
            ));
        }
        ScenarioEnding ending = (endIdxExclusive >= def.getEvents().size()) ? engine.resolveEnding(def, state) : null;
        return new RunResult(state, ending, history, echoLog, seenGuiOrder);
    }

    private void assertStatesIdentical(ScenarioState expected, ScenarioState actual) {
        assertEquals(expected.getStats(), actual.getStats(), "Final stats must match uninterrupted control");
        assertEquals(expected.getRegions(), actual.getRegions(), "Final regions must match uninterrupted control");
        assertEquals(expected.getRelationships(), actual.getRelationships(), "Final relationships must match");
        assertEquals(expected.getFlags(), actual.getFlags(), "Final flags must match");
        assertEquals(expected.getMemoryLog(), actual.getMemoryLog(), "Final memoryLog must match");
        assertEquals(expected.getRoute(), actual.getRoute(), "Final route must match");
        assertEquals(expected.isEnded(), actual.isEnded(), "Final ended flag must match");
        assertEquals(expected.getPendingConsequences().size(), actual.getPendingConsequences().size(),
                "Pending consequence count must match");
    }

    private SaveData snapshot(ScenarioDefinition def, ScenarioState state, int nextIndex, List<KararKaydi> history) {
        SaveData data = new SaveData();
        data.setChapterId("ch1");
        data.setChapterTitle(def.getTitle());
        data.setCurrentQuestionIndex(nextIndex);
        data.setScenarioState(state.copy());
        data.setKararGecmisi(new ArrayList<>(history));
        return data;
    }

    @Test
    void mainAndCounterPathsSurviveSaveLoadAndLanguageSwitchWithExactParity() {
        String prevLang = UiI18n.getLanguage();
        try {
            ScenarioDefinition def = ScenarioRegistry.load("ch1");
            ScenarioEngine engine = new ScenarioEngine(false);
            SaveManager sm = new SaveManager(tempDir.resolve("saves"));
            int t44Idx = findTurnIndex(def, "ch1_06_sahte_muhur");
            int t60Idx = findTurnIndex(def, "ch1_11_eregli_istisare");
            assertEquals(43, t44Idx, "ch1_06_sahte_muhur must be Turn 44 (idx 43)");
            assertEquals(59, t60Idx, "ch1_11_eregli_istisare must be Turn 60 (idx 59)");

            // Uninterrupted control runs (TR)
            UiI18n.setLanguage("tr");
            RunResult mainControl = runCh1Segment(def, engine, ScenarioState.baslat(def), 0, def.getEvents().size(),
                    new ArrayList<>(), new ArrayList<>(), new HashMap<>(), true);
            RunResult counterControl = runCh1Segment(def, engine, ScenarioState.baslat(def), 0, def.getEvents().size(),
                    new ArrayList<>(), new ArrayList<>(), new HashMap<>(), false);
            assertEquals("altin_cag", mainControl.ending().getId());
            assertEquals("akoyuk_sehzadesi", counterControl.ending().getId());
            assertEquals(1, mainControl.echoLog().stream().filter(s -> s.equals("T47:ch1_echo_muhur")).count());
            assertEquals(0, counterControl.echoLog().stream().filter(s -> s.contains("ch1_echo_muhur")).count());

            // Shared prefix T1..T43, then save before T44
            UiI18n.setLanguage("tr");
            ScenarioState prefixState = ScenarioState.baslat(def);
            List<KararKaydi> prefixHist = new ArrayList<>();
            List<String> prefixEcho = new ArrayList<>();
            Map<String, List<String>> prefixOrder = new HashMap<>();
            runCh1Segment(def, engine, prefixState, 0, t44Idx, prefixHist, prefixEcho, prefixOrder, true);
            assertTrue(prefixState.hasFlag("ocak_sadakat_emri"));
            assertTrue(prefixOrder.get("ch1_04b_sivas_karsilama").equals(List.of(
                    "ch1_04b_sivas_karsilama#3", "ch1_04b_sivas_karsilama#2", "ch1_04b_sivas_karsilama#1")));
            sm.kaydet("pre_t44", snapshot(def, prefixState, t44Idx, prefixHist));

            // Main path: reload pre-T44, switch TR->EN, pick #3, save while echo pending, reload, switch EN->TR, finish
            SaveData loadedPreMain = sm.yukle("pre_t44").orElseThrow();
            UiI18n.setLanguage("en");
            ScenarioState mainState = loadedPreMain.getScenarioState();
            List<KararKaydi> mainHist = new ArrayList<>(loadedPreMain.getKararGecmisi());
            List<String> mainEcho = new ArrayList<>(prefixEcho);
            Map<String, List<String>> mainOrder = new HashMap<>(prefixOrder);
            runCh1Segment(def, engine, mainState, loadedPreMain.getCurrentQuestionIndex(), t44Idx + 1,
                    mainHist, mainEcho, mainOrder, true);
            assertTrue(mainState.hasFlag("sahte_mektup_bozuldu"));
            assertTrue(mainState.getPendingConsequences().stream()
                    .anyMatch(d -> "ch1_echo_muhur".equals(d.getId()) && d.getTriggerTurn() == 47));
            assertEquals(mainControl.seenGuiOrder().get("ch1_06_sahte_muhur"), mainOrder.get("ch1_06_sahte_muhur"));

            sm.kaydet("echo_pending", snapshot(def, mainState, t44Idx + 1, mainHist));
            SaveData loadedEcho = sm.yukle("echo_pending").orElseThrow();
            UiI18n.setLanguage("tr");
            RunResult mainFinal = runCh1Segment(def, engine, loadedEcho.getScenarioState(),
                    loadedEcho.getCurrentQuestionIndex(), def.getEvents().size(),
                    new ArrayList<>(loadedEcho.getKararGecmisi()), mainEcho, mainOrder, true);

            assertEquals("altin_cag", mainFinal.ending().getId());
            assertEquals(1, mainFinal.echoLog().stream().filter(s -> s.equals("T47:ch1_echo_muhur")).count());
            assertEquals(1, mainFinal.echoLog().stream().filter(s -> s.contains("ch1_echo_muhur")).count());
            assertEquals(mainControl.seenGuiOrder().get("ch1_11_eregli_istisare"), mainFinal.seenGuiOrder().get("ch1_11_eregli_istisare"));
            assertEquals(mainControl.history().stream().map(KararKaydi::getChoiceId).toList(),
                    mainFinal.history().stream().map(KararKaydi::getChoiceId).toList());
            assertStatesIdentical(mainControl.finalState(), mainFinal.finalState());

            // Counter path: reload SAME pre-T44 save, switch TR->EN, pick #1, verify locked T60 #2 & akoyuk_sehzadesi
            SaveData loadedPreCounter = sm.yukle("pre_t44").orElseThrow();
            UiI18n.setLanguage("en");
            ScenarioState counterState = loadedPreCounter.getScenarioState();
            List<KararKaydi> counterHist = new ArrayList<>(loadedPreCounter.getKararGecmisi());
            List<String> counterEcho = new ArrayList<>(prefixEcho);
            Map<String, List<String>> counterOrder = new HashMap<>(prefixOrder);
            runCh1Segment(def, engine, counterState, loadedPreCounter.getCurrentQuestionIndex(), t60Idx,
                    counterHist, counterEcho, counterOrder, false);
            assertFalse(counterState.hasFlag("sahte_mektup_bozuldu"));
            ScenarioEvent t60 = def.getEvents().get(t60Idx);
            List<PresentationSlot> t60Slots = ChoiceIdentity.resolveGuiSlots(
                    "ch1", t60, counterState, StoryLocalization.translateEventForced("ch1", t60.getId()));
            assertTrue(t60Slots.stream().filter(s -> "ch1_11_eregli_istisare#2".equals(s.choiceId())).findFirst().orElseThrow().locked());

            RunResult counterFinal = runCh1Segment(def, engine, counterState, t60Idx, def.getEvents().size(),
                    counterHist, counterEcho, counterOrder, false);
            assertEquals("akoyuk_sehzadesi", counterFinal.ending().getId());
            assertEquals(0, counterFinal.echoLog().stream().filter(s -> s.contains("ch1_echo_muhur")).count());
            assertEquals(counterControl.history().stream().map(KararKaydi::getChoiceId).toList(),
                    counterFinal.history().stream().map(KararKaydi::getChoiceId).toList());
            assertStatesIdentical(counterControl.finalState(), counterFinal.finalState());
        } finally {
            UiI18n.setLanguage(prevLang);
        }
    }

    @Test
    void guiAndCliSlotsDivergeUnderShuffleAndUnlockShiftWhileCanonicalIdStaysConstant() {
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioEvent t26 = def.getEvents().get(findTurnIndex(def, "ch1_04b_sivas_karsilama"));
        StoryLocalization.EventTranslation t26En = StoryLocalization.translateEventForced("ch1", t26.getId());
        assertNotNull(t26En);

        // Without ocak_sadakat_emri: #1 is locked
        ScenarioState lockedState = ScenarioState.baslat(def);
        List<PresentationSlot> guiLockedTr = ChoiceIdentity.resolveGuiAvailable("ch1", t26, lockedState, null);
        List<PresentationSlot> guiLockedEn = ChoiceIdentity.resolveGuiAvailable("ch1", t26, lockedState, t26En);
        List<PresentationSlot> cliLocked = ChoiceIdentity.resolveCliAvailable(t26, lockedState);

        assertEquals(List.of("ch1_04b_sivas_karsilama#3", "ch1_04b_sivas_karsilama#2"),
                guiLockedTr.stream().map(PresentationSlot::choiceId).toList());
        assertEquals(guiLockedTr.stream().map(PresentationSlot::choiceId).toList(),
                guiLockedEn.stream().map(PresentationSlot::choiceId).toList());
        assertEquals(List.of("ch1_04b_sivas_karsilama#2", "ch1_04b_sivas_karsilama#3"),
                cliLocked.stream().map(PresentationSlot::choiceId).toList());
        assertNotEquals(guiLockedTr.get(0).choiceId(), cliLocked.get(0).choiceId(),
                "Visible slot [1] must diverge between GUI (shuffled) and CLI (raw)");
        assertNotEquals(guiLockedTr.get(0).displayText(), guiLockedEn.get(0).displayText());

        // With ocak_sadakat_emri: #1 unlocks, shifting CLI visible indices for #2 (1->2) and #3 (2->3)
        ScenarioState unlockedState = ScenarioState.baslat(def);
        unlockedState.addFlag("ocak_sadakat_emri");
        List<PresentationSlot> guiUnlocked = ChoiceIdentity.resolveGuiAvailable("ch1", t26, unlockedState, t26En);
        List<PresentationSlot> cliUnlocked = ChoiceIdentity.resolveCliAvailable(t26, unlockedState);
        assertEquals(List.of("ch1_04b_sivas_karsilama#3", "ch1_04b_sivas_karsilama#2", "ch1_04b_sivas_karsilama#1"),
                guiUnlocked.stream().map(PresentationSlot::choiceId).toList());
        assertEquals(List.of("ch1_04b_sivas_karsilama#1", "ch1_04b_sivas_karsilama#2", "ch1_04b_sivas_karsilama#3"),
                cliUnlocked.stream().map(PresentationSlot::choiceId).toList());
        assertEquals(1, pickByCanonicalId(cliLocked, "ch1_04b_sivas_karsilama#2").visibleIndex());
        assertEquals(2, pickByCanonicalId(cliUnlocked, "ch1_04b_sivas_karsilama#2").visibleIndex());
        assertEquals(3, pickByCanonicalId(guiUnlocked, "ch1_04b_sivas_karsilama#1").visibleIndex());

        // T60 shuffle check
        ScenarioEvent t60 = def.getEvents().get(findTurnIndex(def, "ch1_11_eregli_istisare"));
        List<PresentationSlot> guiT60All = ChoiceIdentity.resolveGuiSlots("ch1", t60, unlockedState,
                StoryLocalization.translateEventForced("ch1", t60.getId()));
        assertEquals(List.of(
                        "ch1_11_eregli_istisare#2", "ch1_11_eregli_istisare#4", "ch1_11_eregli_istisare#3",
                        "ch1_11_eregli_istisare#6", "ch1_11_eregli_istisare#1", "ch1_11_eregli_istisare#5"),
                guiT60All.stream().map(PresentationSlot::choiceId).toList());

        // Legacy resolver rules: canonical ID, unique TR text, unique EN text; never guess from secilenSik
        KararKaydi byId = new KararKaydi(26, t26.getTitle(), 99, "ignored", "SADAKAT", t26.getId(), "ch1_04b_sivas_karsilama#1");
        KararKaydi byTr = new KararKaydi(26, t26.getTitle(), 99, t26.getChoices().get(0).getText(), "SADAKAT");
        KararKaydi byEn = new KararKaydi(26, t26.getTitle(), 99, t26En.choices()[0], "SADAKAT");
        KararKaydi slotOnly = new KararKaydi(26, t26.getTitle(), 2, "", "SADAKAT");
        KararKaydi badId = new KararKaydi(26, t26.getTitle(), 1, t26.getChoices().get(0).getText(), "SADAKAT", t26.getId(), "ch1_04b_sivas_karsilama#9");
        KararKaydi leadingZero = new KararKaydi(26, t26.getTitle(), 1, "", "SADAKAT", t26.getId(), "ch1_04b_sivas_karsilama#01");
        KararKaydi wrongEv = new KararKaydi(26, t26.getTitle(), 1, t26.getChoices().get(0).getText(), "SADAKAT", "other_ev", "other_ev#1");
        assertEquals(Optional.of("ch1_04b_sivas_karsilama#1"), ChoiceIdentity.resolveLegacyChoiceId(t26, byId, t26En));
        assertEquals(Optional.of("ch1_04b_sivas_karsilama#1"), ChoiceIdentity.resolveLegacyChoiceId(t26, byTr, t26En));
        assertEquals(Optional.of("ch1_04b_sivas_karsilama#1"), ChoiceIdentity.resolveLegacyChoiceId(t26, byEn, t26En));
        assertTrue(ChoiceIdentity.resolveLegacyChoiceId(t26, slotOnly, t26En).isEmpty());
        assertTrue(ChoiceIdentity.resolveLegacyChoiceId(t26, badId, t26En).isEmpty());
        assertTrue(ChoiceIdentity.resolveLegacyChoiceId(t26, leadingZero, t26En).isEmpty());
        assertTrue(ChoiceIdentity.resolveLegacyChoiceId(t26, wrongEv, t26En).isEmpty());

        // Ambiguous duplicate text returns Optional.empty()
        ScenarioEvent ambig = new ScenarioEvent();
        ambig.setId("test_ambig");
        ScenarioChoice c1 = new ScenarioChoice();
        c1.setText("Aynı metin");
        ScenarioChoice c2 = new ScenarioChoice();
        c2.setText("Aynı metin");
        ambig.setChoices(List.of(c1, c2));
        assertTrue(ChoiceIdentity.resolveLegacyChoiceId(ambig, new KararKaydi(1, "Ambig", 1, "Aynı metin", "R"), null).isEmpty());
    }

    @Test
    void anonymousGitSchemaLegacyFixturesLoadImmutablyAndRewriteCleanly() throws Exception {
        SaveManager sm = new SaveManager(tempDir.resolve("legacy_saves"));
        Files.createDirectories(sm.getSaveDir());
        Map<String, String> sourceHashes = new HashMap<>();
        Map<String, Path> copiedPaths = new HashMap<>();
        for (String name : FIXTURE_FILES) {
            String res = FIXTURE_ROOT + name;
            sourceHashes.put(name, sha256Resource(res));
            Path copy = sm.getSaveDir().resolve(name);
            try (InputStream is = M2ASaveChoiceIdentitySafetyNetTest.class.getResourceAsStream(res)) {
                assertNotNull(is);
                Files.copy(is, copy);
            }
            copiedPaths.put(name, copy);
            assertEquals(sourceHashes.get(name), sha256File(copy));
        }

        ScenarioDefinition ch1Def = ScenarioRegistry.load("ch1");
        ScenarioEngine engine = new ScenarioEngine(false);

        // v4.1 ch3 fixture
        SaveData v41 = sm.yukle("legacy_v4_1_9422b92_ch3").orElseThrow();
        assertEquals("ch3", v41.getChapterId());
        assertNotNull(v41.getCh3State());
        assertEquals("UNLEYEN", v41.getCh3State().toIndikatorler().getOyunYolu());

        // v4.2 ch1 pre-T44 fixture -> resolves known T15 text and advances to altin_cag
        SaveData v42 = sm.yukle("legacy_v4_2_56231cd_ch1_pre_t44").orElseThrow();
        assertNotNull(v42.getScenarioState().getRelationships());
        assertNotNull(v42.getScenarioState().getMemoryLog());
        assertNotNull(v42.getScenarioState().getPendingConsequences());
        ScenarioEvent t15 = ch1Def.getEvents().get(findTurnIndex(ch1Def, "ch1_02_yeniceri_mektup"));
        assertEquals(Optional.of("ch1_02_yeniceri_mektup#2"),
                ChoiceIdentity.resolveLegacyChoiceId(t15, v42.getKararGecmisi().get(0),
                        StoryLocalization.translateEventForced("ch1", t15.getId())));
        RunResult v42Run = runCh1Segment(ch1Def, engine, v42.getScenarioState().copy(),
                v42.getCurrentQuestionIndex(), ch1Def.getEvents().size(),
                new ArrayList<>(v42.getKararGecmisi()), new ArrayList<>(), new HashMap<>(), true);
        assertEquals("altin_cag", v42Run.ending().getId());
        assertEquals(1, v42Run.echoLog().stream().filter(s -> s.equals("T47:ch1_echo_muhur")).count());

        // v4.8 ch1 slot-only / unknown text fixture -> NEVER guess from secilenSik
        SaveData v48 = sm.yukle("legacy_v4_8_956f374_ch1_slot_only_unknown").orElseThrow();
        ScenarioEvent t26 = ch1Def.getEvents().get(findTurnIndex(ch1Def, "ch1_04b_sivas_karsilama"));
        ScenarioEvent t44 = ch1Def.getEvents().get(findTurnIndex(ch1Def, "ch1_06_sahte_muhur"));
        assertTrue(ChoiceIdentity.resolveLegacyChoiceId(t26, v48.getKararGecmisi().get(0),
                StoryLocalization.translateEventForced("ch1", t26.getId())).isEmpty());
        assertTrue(ChoiceIdentity.resolveLegacyChoiceId(t44, v48.getKararGecmisi().get(1),
                StoryLocalization.translateEventForced("ch1", t44.getId())).isEmpty());

        // v5.0 ch1 pending echo fixture -> resolves known texts, fires ch1_echo_muhur once at T47, rewrites cleanly
        SaveData v50 = sm.yukle("legacy_v5_0_1dd2aec_ch1_pending_echo").orElseThrow();
        assertEquals(1, v50.getScenarioState().getPendingConsequences().size());
        assertEquals(47, v50.getScenarioState().getPendingConsequences().get(0).getTriggerTurn());
        assertEquals(Optional.of("ch1_06_sahte_muhur#3"),
                ChoiceIdentity.resolveLegacyChoiceId(t44, v50.getKararGecmisi().get(1),
                        StoryLocalization.translateEventForced("ch1", t44.getId())));
        RunResult v50Run = runCh1Segment(ch1Def, engine, v50.getScenarioState().copy(),
                v50.getCurrentQuestionIndex(), ch1Def.getEvents().size(),
                new ArrayList<>(v50.getKararGecmisi()), new ArrayList<>(), new HashMap<>(), true);
        assertEquals(1, v50Run.echoLog().stream().filter(s -> s.equals("T47:ch1_echo_muhur")).count());
        assertEquals("altin_cag", v50Run.ending().getId());

        // Rewrite v5.0 to a new slot and reload cleanly
        sm.kaydet("rewritten_v50", v50);
        SaveData reloaded = sm.yukle("rewritten_v50").orElseThrow();
        assertEquals(v50.getScenarioState().getFlags(), reloaded.getScenarioState().getFlags());
        assertEquals(v50.getScenarioState().getRelationships(), reloaded.getScenarioState().getRelationships());
        assertEquals(v50.getScenarioState().getMemoryLog(), reloaded.getScenarioState().getMemoryLog());
        assertEquals(1, reloaded.getScenarioState().getPendingConsequences().size());

        // Original fixture resources and temp copies must remain byte-identical
        for (String name : FIXTURE_FILES) {
            assertEquals(sourceHashes.get(name), sha256Resource(FIXTURE_ROOT + name), "Resource changed: " + name);
            assertEquals(sourceHashes.get(name), sha256File(copiedPaths.get(name)), "Copy mutated: " + name);
        }
    }

    @Test
    void corruptOrIncompleteSavesReturnEmptyWithoutMutatingDiskBytes() throws Exception {
        SaveManager sm = new SaveManager(tempDir.resolve("bad_saves"));
        Files.createDirectories(sm.getSaveDir());
        Map<String, String> cases = Map.of(
                "broken_json", "{ not valid json",
                "blank_chapter", "{\"chapterId\":\"   \",\"currentQuestionIndex\":0}",
                "neg_index", "{\"chapterId\":\"ch1\",\"currentQuestionIndex\":-1,\"scenarioState\":{}}",
                "ch1_null_state", "{\"chapterId\":\"ch1\",\"currentQuestionIndex\":0}",
                "ch2_null_state", "{\"chapterId\":\"ch2\",\"currentQuestionIndex\":0}",
                "ch4_null_state", "{\"chapterId\":\"ch4\",\"currentQuestionIndex\":0}",
                "ch3_null_state", "{\"chapterId\":\"ch3\",\"currentQuestionIndex\":0}",
                "ch5_null_state", "{\"chapterId\":\"ch5\",\"currentQuestionIndex\":0}"
        );
        for (Map.Entry<String, String> entry : cases.entrySet()) {
            Path p = sm.slotPath(entry.getKey());
            Files.writeString(p, entry.getValue(), StandardCharsets.UTF_8);
            byte[] before = Files.readAllBytes(p);
            String beforeHash = sha256(before);

            assertTrue(sm.yukle(entry.getKey()).isEmpty(), "Expected Optional.empty() for " + entry.getKey());
            assertArrayEquals(before, Files.readAllBytes(p), "Disk bytes mutated for " + entry.getKey());
            assertEquals(beforeHash, sha256File(p), "SHA-256 mutated for " + entry.getKey());
        }
    }

    @Test
    void validEndingBoundaryIndicesLoadCleanly() {
        SaveManager sm = new SaveManager(tempDir.resolve("boundary_ok_saves"));

        SaveData ch1 = new SaveData();
        ch1.setChapterId("ch1");
        ch1.setChapterTitle("Chapter 1 Boundary");
        ch1.setCurrentQuestionIndex(65);
        ch1.setScenarioState(new ScenarioState());
        sm.kaydet("ch1_end", ch1);

        SaveData ch3 = new SaveData();
        ch3.setChapterId("ch3");
        ch3.setChapterTitle("Chapter 3 Boundary");
        ch3.setCurrentQuestionIndex(65);
        ch3.setCh3State(new SaveData.Ch3State());
        sm.kaydet("ch3_end", ch3);

        SaveData ch5 = new SaveData();
        ch5.setChapterId("ch5");
        ch5.setChapterTitle("Chapter 5 Boundary");
        ch5.setCurrentQuestionIndex(17);
        ch5.setCh5State(new SaveData.Ch5State());
        sm.kaydet("ch5_end", ch5);

        assertEquals(65, sm.yukle("ch1_end").orElseThrow().getCurrentQuestionIndex());
        assertEquals(65, sm.yukle("ch3_end").orElseThrow().getCurrentQuestionIndex());
        assertEquals(17, sm.yukle("ch5_end").orElseThrow().getCurrentQuestionIndex());
        assertEquals(3, sm.slotlariListele().size());
    }

    @Test
    void outOfBoundsAndUnknownChapterSavesReturnEmptyWithoutMutatingDiskBytes() throws Exception {
        SaveManager sm = new SaveManager(tempDir.resolve("bounds_bad_saves"));
        Files.createDirectories(sm.getSaveDir());
        Map<String, String> cases = Map.ofEntries(
                Map.entry("ch1_66", "{\"chapterId\":\"ch1\",\"currentQuestionIndex\":66,\"scenarioState\":{}}"),
                Map.entry("ch1_9999", "{\"chapterId\":\"ch1\",\"currentQuestionIndex\":9999,\"scenarioState\":{}}"),
                Map.entry("ch2_66", "{\"chapterId\":\"ch2\",\"currentQuestionIndex\":66,\"scenarioState\":{}}"),
                Map.entry("ch4_66", "{\"chapterId\":\"ch4\",\"currentQuestionIndex\":66,\"scenarioState\":{}}"),
                Map.entry("ch3_66", "{\"chapterId\":\"ch3\",\"currentQuestionIndex\":66,\"ch3State\":{}}"),
                Map.entry("ch5_18", "{\"chapterId\":\"ch5\",\"currentQuestionIndex\":18,\"ch5State\":{}}"),
                Map.entry("ch5_999", "{\"chapterId\":\"ch5\",\"currentQuestionIndex\":999,\"ch5State\":{}}"),
                Map.entry("unknown_ch99", "{\"chapterId\":\"ch99\",\"currentQuestionIndex\":0,\"scenarioState\":{}}"),
                Map.entry("unknown_name", "{\"chapterId\":\"unknown\",\"currentQuestionIndex\":0,\"scenarioState\":{}}")
        );
        Map<String, byte[]> beforeBytes = new HashMap<>();
        Map<String, String> beforeHashes = new HashMap<>();
        for (Map.Entry<String, String> entry : cases.entrySet()) {
            Path p = sm.slotPath(entry.getKey());
            Files.writeString(p, entry.getValue(), StandardCharsets.UTF_8);
            byte[] before = Files.readAllBytes(p);
            beforeBytes.put(entry.getKey(), before);
            beforeHashes.put(entry.getKey(), sha256(before));
        }

        for (String key : cases.keySet()) {
            Path p = sm.slotPath(key);
            assertTrue(sm.yukle(key).isEmpty(), "Expected Optional.empty() for " + key);
            assertTrue(Files.exists(p), "File must not be deleted for " + key);
            assertArrayEquals(beforeBytes.get(key), Files.readAllBytes(p), "Disk bytes mutated for " + key);
            assertEquals(beforeHashes.get(key), sha256File(p), "SHA-256 mutated for " + key);
        }

        assertTrue(sm.slotlariListele().isEmpty(), "Invalid/unknown saves must be excluded from slotlariListele()");
        for (String key : cases.keySet()) {
            Path p = sm.slotPath(key);
            assertTrue(Files.exists(p), "File must not be deleted after slotlariListele() for " + key);
            assertArrayEquals(beforeBytes.get(key), Files.readAllBytes(p), "Disk bytes mutated after list for " + key);
            assertEquals(beforeHashes.get(key), sha256File(p), "SHA-256 mutated after list for " + key);
        }
    }
}
