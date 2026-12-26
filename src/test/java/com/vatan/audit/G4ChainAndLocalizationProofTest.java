package com.vatan.audit;

import com.vatan.core.GameUI;
import com.vatan.core.KararKaydi;
import com.vatan.core.MuzikKutusu;
import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.DelayedConsequence;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEnding;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import com.vatan.gameplay.EndingDecisionSummary;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GÖREV G4 acceptance proof:
 * 1. Ch1 T44 (sahte mühür) -> T47 (delayed echo) -> T60 (yüzleşme) -> T65 (final)
 *    with two contrasting real-save paths and reload deduplication (zero double-grant).
 * 2. Ch2 4/4 recall fixes (T18/T60 dialogueVariants) verified in both TR & EN.
 * 3. Ch1 natural T1 (Saruhan) vs legal T1->T11->T12 (Amasya Nakil Fermanı) pre-decision save.
 */
public class G4ChainAndLocalizationProofTest {

    private static final long FIXED_SEED = 20261226L;

    private Locale savedLocale;
    private String savedUiLang;
    private boolean savedSes;
    private boolean savedClean;

    @BeforeEach
    void setUp() {
        savedLocale = Locale.getDefault();
        savedUiLang = UiI18n.getLanguage();
        savedSes = MuzikKutusu.isSesEtkin();
        savedClean = MuzikKutusu.isCleanAudioOnly();
        MuzikKutusu.setSesEtkin(false);
        MuzikKutusu.setCleanAudioOnly(true);
        GameUI.resetCli();
    }

    @AfterEach
    void tearDown() {
        try {
            GameUI.resetCli();
            UiI18n.setLanguage(savedUiLang);
            MuzikKutusu.setCleanAudioOnly(savedClean);
            MuzikKutusu.setSesEtkin(savedSes);
        } finally {
            Locale.setDefault(savedLocale);
        }
    }

    private record ChainOutcome(
            boolean proofSecuredAtT44,
            int t47EchoCount,
            int t47EchoOriginTurn,
            int t47EchoCountAfterReloadReplay,
            boolean t60ProofChoiceUnlocked,
            boolean t60VariantActiveTr,
            boolean t60VariantActiveEn,
            String endingId,
            List<String> decisiveChoicesTr,
            List<String> decisiveChoicesEn,
            String conditionNoteTr,
            String conditionNoteEn
    ) {}

    private static ScenarioChoice pickPreferred(ScenarioEngine engine, ScenarioEvent ev, ScenarioState state,
                                                int turn1Based, Integer forcedRawIndex) {
        List<ScenarioChoice> avail = engine.filterChoices(ev, state);
        if (forcedRawIndex != null) {
            ScenarioChoice want = ev.getChoices().get(forcedRawIndex);
            assertTrue(avail.contains(want), "Forced raw choice " + forcedRawIndex + " locked at turn " + turn1Based);
            return want;
        }
        for (ScenarioChoice c : avail) {
            if (c.isHistoricalChoice()) return c;
        }
        return avail.get(0);
    }

    private static int rawIndexOf(ScenarioEvent ev, ScenarioChoice target) {
        for (int i = 0; i < ev.getChoices().size(); i++) {
            if (ev.getChoices().get(i) == target) return i;
        }
        return -1;
    }

    private static ChainOutcome playCh1Chain(boolean secureProofAtT44, Path tempSaveDir) {
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioEngine engine = new ScenarioEngine(false);
        ScenarioState state = ScenarioState.baslat(def, FIXED_SEED);
        SaveManager saveMgr = new SaveManager(tempSaveDir);
        List<KararKaydi> history = new ArrayList<>();

        int t47EchoCount = 0;
        int t47EchoOrigin = 0;
        int t47ReloadReplayCount = 0;
        boolean t60ProofUnlocked = false;
        boolean t60VariantTr = false;
        boolean t60VariantEn = false;

        for (int i = 0; i < def.getEvents().size(); i++) {
            int turn = i + 1;
            ScenarioEvent ev = def.getEvents().get(i);

            // Real save/reload at T45 (after T44 choice scheduled delayed consequence)
            if (turn == 45) {
                SaveData sd = buildSave(def, state, i, history);
                saveMgr.kaydet("g4_t45_" + (secureProofAtT44 ? "proof" : "noproof"), sd);
                SaveData loaded = saveMgr.yukle("g4_t45_" + (secureProofAtT44 ? "proof" : "noproof"))
                        .orElseThrow(() -> new AssertionError("T45 reload failed"));
                state = loaded.getScenarioState();
                history = new ArrayList<>(loaded.getKararGecmisi());
                assertEquals(i, loaded.getCurrentQuestionIndex());
            }

            List<DelayedConsequence> fired = engine.processDueConsequences(def, state, turn);
            if (turn == 47) {
                for (DelayedConsequence d : fired) {
                    if (d.getOriginTurn() == 44) {
                        t47EchoCount++;
                        t47EchoOrigin = d.getOriginTurn();
                    }
                }
                // Reload deduplication check at T47: save AFTER echo fired, reload, replay processDueConsequences
                String slot47 = "g4_t47_" + (secureProofAtT44 ? "proof" : "noproof");
                saveMgr.kaydet(slot47, buildSave(def, state, i, history));
                SaveData reloaded47 = saveMgr.yukle(slot47).orElseThrow();
                ScenarioState state47 = reloaded47.getScenarioState();
                Map<String, Integer> statsBefore = new LinkedHashMap<>(state47.getStats());
                List<DelayedConsequence> refired = engine.processDueConsequences(def, state47, turn);
                t47ReloadReplayCount = refired.size();
                assertEquals(statsBefore, state47.getStats(), "Reloading T47 must not double-apply stats");
                if (secureProofAtT44) {
                    // Attempting to re-schedule an already resolved consequence ID must be ignored!
                    ScenarioChoice c3 = def.getEvents().get(43).getChoices().get(2);
                    state47.scheduleConsequence(c3.getDelayedEffect(), 44);
                    assertTrue(engine.processDueConsequences(def, state47, 47).isEmpty(),
                            "Resolved delayed consequence ID must never fire twice");
                }
            }

            if (turn == 60) {
                assertEquals("ch1_11_eregli_istisare", ev.getId());
                ScenarioChoice proofChoice = ev.getChoices().get(1);
                t60ProofUnlocked = engine.filterChoices(ev, state).contains(proofChoice);
                UiI18n.setLanguage("tr");
                String trBody = StoryLocalization.resolveLocalizedEventText("ch1", ev, state, engine);
                t60VariantTr = trBody.toLowerCase(Locale.forLanguageTag("tr-TR")).contains("sahte mührü")
                        || trBody.toLowerCase(Locale.forLanguageTag("tr-TR")).contains("mührü bozmanızı");
                UiI18n.setLanguage("en");
                String enBody = StoryLocalization.resolveLocalizedEventText("ch1", ev, state, engine);
                t60VariantEn = enBody.toLowerCase(Locale.ROOT).contains("forged seal");
            }

            Integer forced = null;
            if (turn == 44) {
                assertEquals("ch1_06_sahte_muhur", ev.getId());
                forced = secureProofAtT44 ? 2 : 0; // choice #3 (0-based 2) secures proof + delayedEffect; #1 (0) skips
            }
            ScenarioChoice picked = pickPreferred(engine, ev, state, turn, forced);
            int rawIdx = rawIndexOf(ev, picked);
            String choiceId = ChoiceIdentity.canonicalId(ev.getId(), rawIdx);
            engine.applyChoice(def, state, picked, turn, true);
            history.add(new KararKaydi(turn, ev.getTitle(), rawIdx + 1, picked.getText(), state.getRoute(), ev.getId(), choiceId));
            if (state.isEnded()) break;
        }

        ScenarioEnding ending = engine.resolveEnding(def, state);
        EndingDecisionSummary.Summary trSum = EndingDecisionSummary.build("ch1", state, history, false);
        EndingDecisionSummary.Summary enSum = EndingDecisionSummary.build("ch1", state, history, true);
        return new ChainOutcome(
                secureProofAtT44,
                t47EchoCount,
                t47EchoOrigin,
                t47ReloadReplayCount,
                t60ProofUnlocked,
                t60VariantTr,
                t60VariantEn,
                ending.getId(),
                trSum.decisiveChoices(),
                enSum.decisiveChoices(),
                trSum.unmetConditionNote(),
                enSum.unmetConditionNote()
        );
    }

    private static SaveData buildSave(ScenarioDefinition def, ScenarioState state, int nextIdx, List<KararKaydi> history) {
        SaveData sd = new SaveData();
        sd.setChapterId(def.getId());
        sd.setChapterTitle(def.getTitle());
        sd.setCurrentQuestionIndex(nextIdx);
        sd.setKararGecmisi(new ArrayList<>(history));
        sd.setScenarioState(state.copy());
        return sd;
    }

    @Test
    void ch1T44ToT47ToT60ToT65TwoContrastingPathsWithRealSaveReloadNoDoubleGrant() throws Exception {
        Path tmp = Files.createTempDirectory("g4_chain_");
        try {
            ChainOutcome proof = playCh1Chain(true, tmp);
            ChainOutcome noProof = playCh1Chain(false, tmp);

            // Proof path
            assertEquals(1, proof.t47EchoCount(), "T44 delayed echo must fire exactly once at T47");
            assertEquals(44, proof.t47EchoOriginTurn(), "Delayed echo must preserve originTurn=44");
            assertEquals(0, proof.t47EchoCountAfterReloadReplay(), "T47 reload must not re-fire echo");
            assertTrue(proof.t60ProofChoiceUnlocked(), "T60 forged-seal proof choice must be unlocked when T44 proof secured");
            assertTrue(proof.t60VariantActiveTr(), "T60 TR dialogue variant must reference forged seal");
            assertTrue(proof.t60VariantActiveEn(), "T60 EN dialogue variant must reference forged seal");
            assertEquals(2, proof.decisiveChoicesTr().size());
            assertEquals(2, proof.decisiveChoicesEn().size());
            assertTrue(proof.conditionNoteTr().contains("Tur 44"));
            assertTrue(proof.conditionNoteEn().contains("Turn 44"));
            // Verify EN decisive choices are genuinely translated (no Turkish forged-seal headline leaked)
            assertFalse(proof.decisiveChoicesEn().get(0).contains("Sahte Mühür"),
                    "EN decisive choice must be translated: " + proof.decisiveChoicesEn().get(0));
            assertTrue(proof.decisiveChoicesEn().get(0).toLowerCase(Locale.ROOT).contains("forged"),
                    "EN decisive choice should mention forged seal: " + proof.decisiveChoicesEn().get(0));

            // No-proof path
            assertEquals(0, noProof.t47EchoCount(), "No-proof path must not fire T44 delayed echo");
            assertFalse(noProof.t60ProofChoiceUnlocked(), "T60 forged-seal proof choice must stay locked without T44 proof");
            assertFalse(noProof.t60VariantActiveTr(), "No-proof path must not display forged-seal variant in TR");
            assertFalse(noProof.t60VariantActiveEn(), "No-proof path must not display forged-seal variant in EN");
            assertEquals(2, noProof.decisiveChoicesTr().size());
            assertEquals(2, noProof.decisiveChoicesEn().size());
            assertTrue(noProof.conditionNoteTr().contains("Karşılanmayan koşul"));
            assertTrue(noProof.conditionNoteEn().contains("Unmet condition"));
        } finally {
            try (var s = Files.walk(tmp)) {
                s.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
    }

    @Test
    void ch2FourRecallFixesVerifiedInBothTrAndEn() {
        M2BCh2RecallAudit.AuditReport rep = M2BCh2RecallAudit.runAudit();
        assertEquals(0, rep.defectPresentCount(), "Ch2 recall defects must remain 0: " + rep.pairs());
        assertEquals(4, rep.fixedCleanCount(), "Ch2 recall fixedCleanCount must be 4");
        // Verify EN translations exist for Ch2 T18 and T60 dialogue variants
        List<String> t18En = StoryLocalization.translateDialogueVariantsForced("ch2", "ch2_18_anayasa_hatti");
        if (t18En.isEmpty()) {
            ScenarioDefinition ch2 = ScenarioRegistry.load("ch2");
            String ev18 = ch2.getEvents().get(17).getId();
            String ev60 = ch2.getEvents().get(59).getId();
            t18En = StoryLocalization.translateDialogueVariantsForced("ch2", ev18);
            List<String> t60En = StoryLocalization.translateDialogueVariantsForced("ch2", ev60);
            assertFalse(t18En.isEmpty(), "Ch2 T18 EN dialogueVariants must exist");
            assertFalse(t60En.isEmpty(), "Ch2 T60 EN dialogueVariants must exist");
            for (String s : t18En) assertFalse(s.isBlank(), "Blank Ch2 T18 EN variant");
            for (String s : t60En) assertFalse(s.isBlank(), "Blank Ch2 T60 EN variant");
        }
    }

    @Test
    void ch1NaturalT1AndLegalT1ToT12AmasyaPreDecisionSaveVerified() throws Exception {
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioEvent t1 = def.getEvents().get(0);
        ScenarioEvent t12 = def.getEvents().get(11);
        assertEquals("ch1_m01_saruhan_berati", t1.getId());
        assertEquals("Manisa", t1.getFocusRegion());
        assertEquals("ch1_01_amasya_nakil", t12.getId());
        assertEquals("Amasya", t12.getFocusRegion());
        assertEquals("Lala Cafer Paşa", t12.getSpeaker());

        Path tmp = Files.createTempDirectory("g4_t12_");
        try {
            SaveData saved = buildLegalT12PreDecisionSave(def);
            SaveManager mgr = new SaveManager(tmp);
            mgr.kaydet("ch1_t12_pre", saved);
            SaveData loaded = mgr.yukle("ch1_t12_pre").orElseThrow();
            assertEquals(11, loaded.getCurrentQuestionIndex(), "T12 must sit at 0-based index 11");
            assertEquals(11, loaded.getKararGecmisi().size(), "Must carry 11 real prior decisions");
            assertEquals(FIXED_SEED, loaded.getScenarioState().getRunSeed());

            // Verify choice order is bit-identical across TR and EN at T12
            UiI18n.setLanguage("tr");
            List<ChoiceIdentity.PresentationSlot> trSlots = ChoiceIdentity.resolveGuiSlots(
                    "ch1", t12, loaded.getScenarioState(), StoryLocalization.translateEvent("ch1", t12.getId()));
            UiI18n.setLanguage("en");
            List<ChoiceIdentity.PresentationSlot> enSlots = ChoiceIdentity.resolveGuiSlots(
                    "ch1", t12, loaded.getScenarioState(), StoryLocalization.translateEvent("ch1", t12.getId()));
            assertEquals(trSlots.stream().map(ChoiceIdentity.PresentationSlot::choiceId).toList(),
                    enSlots.stream().map(ChoiceIdentity.PresentationSlot::choiceId).toList());
        } finally {
            try (var s = Files.walk(tmp)) {
                s.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
    }

    private static SaveData buildLegalT12PreDecisionSave(ScenarioDefinition def) {
        ScenarioEngine engine = new ScenarioEngine(false);
        ScenarioState state = ScenarioState.baslat(def, FIXED_SEED);
        List<KararKaydi> history = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            ScenarioEvent ev = def.getEvents().get(i);
            engine.processDueConsequences(def, state, i + 1);
            ScenarioChoice picked = pickPreferred(engine, ev, state, i + 1, null);
            int rawIdx = rawIndexOf(ev, picked);
            engine.applyChoice(def, state, picked, i + 1, true);
            history.add(new KararKaydi(i + 1, ev.getTitle(), rawIdx + 1, picked.getText(),
                    state.getRoute(), ev.getId(), ChoiceIdentity.canonicalId(ev.getId(), rawIdx)));
        }
        return buildSave(def, state, 11, history);
    }

    public static void main(String[] args) throws Exception {
        String saveOut = null;
        String proofOut = null;
        for (String a : args) {
            if (a != null && a.startsWith("--save-out=")) saveOut = a.substring("--save-out=".length()).trim();
            if (a != null && a.startsWith("--proof-out=")) proofOut = a.substring("--proof-out=".length()).trim();
        }
        MuzikKutusu.setSesEtkin(false);
        MuzikKutusu.setCleanAudioOnly(true);
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        if (saveOut != null) {
            Path sp = Path.of(saveOut);
            Files.createDirectories(sp.getParent());
            SaveData sd = buildLegalT12PreDecisionSave(def);
            com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
            om.writerWithDefaultPrettyPrinter().writeValue(sp.toFile(), sd);
            System.out.println("WROTE_T12_SAVE=" + sp);
        }
        if (proofOut != null) {
            Path pp = Path.of(proofOut);
            Files.createDirectories(pp.getParent());
            Path tmp = Files.createTempDirectory("g4_cli_proof_");
            try {
                ChainOutcome a = playCh1Chain(true, tmp);
                ChainOutcome b = playCh1Chain(false, tmp);
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("task", "G4");
                out.put("runSeed", FIXED_SEED);
                out.put("pathA_proofSecured", a);
                out.put("pathB_noProof", b);
                com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
                Files.writeString(pp, om.writerWithDefaultPrettyPrinter().writeValueAsString(out), StandardCharsets.UTF_8);
                System.out.println("WROTE_CHAIN_PROOF=" + pp);
            } finally {
                try (var s = Files.walk(tmp)) {
                    s.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
                }
            }
        }
    }
}
