package com.vatan.audit;

import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Live Turn-1 replay audit for the 4 Chapter 2 narrative/flag contradiction pairs
 * documented in {@code final/kanit/M1/ch2_narrative_contradiction_audit.md}.
 *
 * <p>Does NOT freeze known bugs as permanent passing requirements: reports
 * {@code DEFECT_PRESENT} vs {@code FIXED_CLEAN} honestly for every wrong-recall
 * counterexample, while gating hard zero-defect assertions behind
 * {@code -Dvatan.m3.strictRecall=true}.</p>
 */
public final class M2BCh2RecallAudit {

    public static final String STRICT_RECALL_PROPERTY = "vatan.m3.strictRecall";

    public record ProbeResult(
            String probeRole,
            String choicesApplied,
            String flagName,
            boolean flagPresent,
            boolean targetChoiceUnlocked,
            String targetChoiceId,
            boolean dialogueSnippetMatched,
            String matchedEventId,
            String matchedSnippet
    ) {
    }

    public record PairAudit(
            String pairId,
            String flagName,
            String sourceTurns,
            String targetTurns,
            String rootCauseCategory,
            String status,
            ProbeResult rightRecall,
            ProbeResult cleanControl,
            ProbeResult wrongRecall,
            List<ProbeResult> extraProbes
    ) {
        public PairAudit {
            extraProbes = extraProbes == null ? List.of() : List.copyOf(extraProbes);
        }
    }

    public record AuditReport(
            String chapterId,
            int totalPairs,
            int defectPresentCount,
            int fixedCleanCount,
            List<PairAudit> pairs
    ) {
        public AuditReport {
            pairs = pairs == null ? List.of() : List.copyOf(pairs);
        }
    }

    private M2BCh2RecallAudit() {
    }

    public static AuditReport runAudit() {
        ScenarioDefinition def = ScenarioRegistry.load("ch2");
        ScenarioEngine engine = new ScenarioEngine(false);

        List<PairAudit> pairs = List.of(
                auditPair1GucluMeclis(def, engine),
                auditPair2BerlinDengesi(def, engine),
                auditPair3RumeliGerilimi(def, engine),
                auditPair4SuikastSertlik(def, engine)
        );

        int defects = 0;
        int fixed = 0;
        for (PairAudit p : pairs) {
            if ("DEFECT_PRESENT".equals(p.status())) {
                defects++;
            } else {
                fixed++;
            }
        }
        return new AuditReport("ch2", pairs.size(), defects, fixed, pairs);
    }

    public static void assertZeroCh2Contradictions(AuditReport report) {
        if (!Boolean.getBoolean(STRICT_RECALL_PROPERTY)) {
            return;
        }
        List<String> failing = new ArrayList<>();
        for (PairAudit p : report.pairs()) {
            if (!"FIXED_CLEAN".equals(p.status())) {
                failing.add(p.pairId() + "(" + p.flagName() + "):" + p.status());
            }
        }
        if (!failing.isEmpty()) {
            throw new AssertionError("Strict recall check failed (-D" + STRICT_RECALL_PROPERTY + "=true): " + failing);
        }
    }

    private static PairAudit auditPair1GucluMeclis(ScenarioDefinition def, ScenarioEngine engine) {
        String snippet = "1876'da açtığınız geniş yetkili meclis";
        ProbeResult right = probeTurn(def, engine, Map.of(4, 1, 8, 2), 18, "guclu_meclis", "ch2_02f_meclis_tatili#2", snippet, "RIGHT_RECALL");
        ProbeResult clean = probeTurn(def, engine, Map.of(4, 2, 8, 2), 18, "guclu_meclis", "ch2_02f_meclis_tatili#2", snippet, "CLEAN_CONTROL");
        ProbeResult wrong = probeTurn(def, engine, Map.of(4, 2, 8, 1), 18, "guclu_meclis", "ch2_02f_meclis_tatili#2", snippet, "WRONG_RECALL");
        boolean defect = wrong.flagPresent() || wrong.dialogueSnippetMatched() || wrong.targetChoiceUnlocked()
                || !right.flagPresent() || !right.dialogueSnippetMatched() || !right.targetChoiceUnlocked();
        return new PairAudit(
                "pair1_t4_t8_to_t18",
                "guclu_meclis",
                "T4/T8",
                "T18",
                "FLAG_CONFLATION",
                defect ? "DEFECT_PRESENT" : "FIXED_CLEAN",
                right,
                clean,
                wrong,
                List.of()
        );
    }

    private static PairAudit auditPair2BerlinDengesi(ScenarioDefinition def, ScenarioEngine engine) {
        String snippet = "1878'de Kıbrıs'la kurduğunuz Akdeniz dengesi";
        ProbeResult right = probeTurn(def, engine, Map.of(21, 2, 22, 2), 43, "kibris_sozlesmesi", "", snippet, "RIGHT_RECALL");
        ProbeResult clean = probeTurn(def, engine, Map.of(21, 1, 22, 2), 43, "kibris_sozlesmesi", "", snippet, "CLEAN_CONTROL");
        ProbeResult wrong = probeTurn(def, engine, Map.of(21, 1, 22, 1), 43, "kibris_sozlesmesi", "", snippet, "WRONG_RECALL");
        boolean defect = wrong.flagPresent() || wrong.dialogueSnippetMatched() || !right.flagPresent() || !right.dialogueSnippetMatched();
        return new PairAudit(
                "pair2_t21_t22_to_t43",
                "berlin_dengesi/kibris_sozlesmesi",
                "T21/T22",
                "T43",
                "FLAG_CONFLATION",
                defect ? "DEFECT_PRESENT" : "FIXED_CLEAN",
                right,
                clean,
                wrong,
                List.of()
        );
    }

    private static PairAudit auditPair3RumeliGerilimi(ScenarioDefinition def, ScenarioEngine engine) {
        String snippet = "İlinden ve Mürzsteg sonrası yaşanan yabancı denetimi";
        ProbeResult right = probeTurn(def, engine, Map.of(50, 1, 51, 1), 57, "murzsteg_kabul", "ch2_06n_selanik_ittihat#1", snippet, "RIGHT_RECALL");
        ProbeResult wrong1 = probeTurn(def, engine, Map.of(50, 1, 51, 2), 57, "murzsteg_kabul", "ch2_06n_selanik_ittihat#1", snippet, "WRONG_RECALL");
        ProbeResult wrong2 = probeTurn(def, engine, Map.of(50, 2, 51, 2), 57, "murzsteg_kabul", "ch2_06n_selanik_ittihat#1", snippet, "EXTRA_T50_2_T51_2");
        boolean defect = wrong1.flagPresent() || wrong1.dialogueSnippetMatched() || wrong1.targetChoiceUnlocked()
                || wrong2.flagPresent() || wrong2.dialogueSnippetMatched() || wrong2.targetChoiceUnlocked()
                || !right.flagPresent() || !right.dialogueSnippetMatched() || !right.targetChoiceUnlocked();
        return new PairAudit(
                "pair3_t50_t51_to_t57",
                "rumeli_gerilimi/murzsteg_kabul",
                "T50/T51",
                "T57",
                "UNCONDITIONAL_FLAG_CONFLATION",
                defect ? "DEFECT_PRESENT" : "FIXED_CLEAN",
                right,
                null,
                wrong1,
                List.of(wrong2)
        );
    }

    private static PairAudit auditPair4SuikastSertlik(ScenarioDefinition def, ScenarioEngine engine) {
        String t60Snippet = "1905'ten sonra büyüyen sert hafiye baskısı";
        String t62Snippet = "Son üç yılın sert güvenlik politikaları";
        ProbeResult right = probeTurn(def, engine, Map.of(53, 1, 54, 2), 60, "suikast_sertlik", "ch2_11c_semsi_pasa_suikasti#1", t60Snippet, "RIGHT_RECALL");
        ProbeResult clean = probeTurn(def, engine, Map.of(53, 2, 54, 2), 60, "suikast_sertlik", "ch2_11c_semsi_pasa_suikasti#1", t60Snippet, "CLEAN_CONTROL");
        ProbeResult wrong = probeTurn(def, engine, Map.of(53, 2, 54, 1), 60, "suikast_sertlik", "ch2_11c_semsi_pasa_suikasti#1", t60Snippet, "WRONG_RECALL");
        ProbeResult extraT62Right = probeTurn(def, engine, Map.of(53, 1, 54, 2), 62, "suikast_sertlik", "", t62Snippet, "EXTRA_T62_RIGHT_RECALL");
        ProbeResult extraT62Clean = probeTurn(def, engine, Map.of(53, 2, 54, 2), 62, "suikast_sertlik", "", t62Snippet, "EXTRA_T62_CLEAN_CONTROL");
        ProbeResult extraT62Wrong = probeTurn(def, engine, Map.of(53, 2, 54, 1), 62, "suikast_sertlik", "", t62Snippet, "EXTRA_T62_WRONG_RECALL");
        boolean defect = wrong.flagPresent()
                || wrong.dialogueSnippetMatched()
                || wrong.targetChoiceUnlocked()
                || extraT62Wrong.dialogueSnippetMatched()
                || !right.flagPresent()
                || !right.dialogueSnippetMatched()
                || !right.targetChoiceUnlocked()
                || !extraT62Right.dialogueSnippetMatched();
        return new PairAudit(
                "pair4_t53_t54_to_t60_t62",
                "suikast_sertlik",
                "T53/T54",
                "T60/T62",
                "DIRECT_FLAG_ASSIGNMENT_BUG",
                defect ? "DEFECT_PRESENT" : "FIXED_CLEAN",
                right,
                clean,
                wrong,
                List.of(extraT62Right, extraT62Clean, extraT62Wrong)
        );
    }

    private static ProbeResult probeTurn(
            ScenarioDefinition def,
            ScenarioEngine engine,
            Map<Integer, Integer> raw1BasedOverrides,
            int targetTurn,
            String flagName,
            String targetChoiceId,
            String dialogueSnippet,
            String role
    ) {
        ScenarioState state = ScenarioState.baslat(def);
        List<ScenarioEvent> events = def.getEvents();
        StringBuilder desc = new StringBuilder();
        Map<Integer, Integer> sortedTurns = new java.util.TreeMap<>(raw1BasedOverrides);
        for (Map.Entry<Integer, Integer> e : sortedTurns.entrySet()) {
            if (!desc.isEmpty()) desc.append(",");
            desc.append("T").append(e.getKey()).append("[").append(e.getValue()).append("]");
        }

        String matchedEventId = "";
        boolean flagPresent = false;
        boolean targetChoiceUnlocked = false;
        boolean snippetMatched = false;
        String matchedSnippet = "";

        for (int turn = 1; turn <= targetTurn && turn <= events.size(); turn++) {
            if (state.isEnded()) {
                break;
            }
            ScenarioEvent ev = events.get(turn - 1);
            if (ev.getCondition() != null && !ev.getCondition().matches(state)) {
                continue;
            }
            engine.processDueConsequences(def, state, turn);
            if (turn == targetTurn) {
                matchedEventId = ev.getId();
                flagPresent = state.hasFlag(flagName);
                String resolvedText = engine.resolveEventText(ev, state);
                if (dialogueSnippet != null && !dialogueSnippet.isBlank() && resolvedText.contains(dialogueSnippet)) {
                    snippetMatched = true;
                    matchedSnippet = dialogueSnippet;
                }
                if (targetChoiceId != null && !targetChoiceId.isBlank()) {
                    List<ChoiceIdentity.PresentationSlot> avail = ChoiceIdentity.resolveCliAvailable(ev, state);
                    for (ChoiceIdentity.PresentationSlot slot : avail) {
                        if (targetChoiceId.equals(slot.choiceId())) {
                            targetChoiceUnlocked = true;
                            break;
                        }
                    }
                }
                break;
            }

            List<ScenarioChoice> rawChoices = ev.getChoices();
            ScenarioChoice picked;
            Integer override = raw1BasedOverrides.get(turn);
            if (override != null) {
                int idx = override - 1;
                if (idx < 0 || idx >= rawChoices.size()) {
                    throw new IllegalStateException("Override out of range at " + ev.getId() + ": " + override);
                }
                ScenarioChoice candidate = rawChoices.get(idx);
                if (candidate.getCondition() != null && !candidate.getCondition().matches(state)) {
                    throw new IllegalStateException("Override choice locked at " + ev.getId() + "#" + override);
                }
                picked = candidate;
            } else {
                List<ScenarioChoice> avail = engine.filterChoices(ev, state);
                if (avail.isEmpty()) {
                    continue;
                }
                picked = pickNeutralChoice(avail, flagName);
            }
            engine.applyChoice(def, state, picked, turn, true);
        }

        return new ProbeResult(
                role,
                desc.toString(),
                flagName,
                flagPresent,
                targetChoiceUnlocked,
                targetChoiceId == null ? "" : targetChoiceId,
                snippetMatched,
                matchedEventId,
                matchedSnippet
        );
    }

    /**
     * Picks the first unlocked choice that does NOT set the audited flag,
     * keeping non-target turns clean of unrelated triggers.
     */
    private static ScenarioChoice pickNeutralChoice(List<ScenarioChoice> avail, String auditedFlag) {
        for (ScenarioChoice c : avail) {
            List<String> sf = c.getSetFlags();
            if (sf == null || !sf.contains(auditedFlag)) {
                return c;
            }
        }
        return avail.get(0);
    }

    /**
     * Helper exposing all event-turn mappings for verification.
     */
    public static Map<String, Integer> eventTurnIndex() {
        ScenarioDefinition def = ScenarioRegistry.load("ch2");
        Map<String, Integer> map = new HashMap<>();
        List<ScenarioEvent> events = def.getEvents();
        for (int i = 0; i < events.size(); i++) {
            map.put(events.get(i).getId(), i + 1);
        }
        return map;
    }
}
