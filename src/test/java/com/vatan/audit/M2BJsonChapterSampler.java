package com.vatan.audit;

import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ChoiceOrderer;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEnding;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import com.vatan.ui.StoryLocalization;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Reproducible sampler for JSON chapters (ch1, ch2, ch4) using real
 * {@link ScenarioRegistry}, {@link ScenarioEngine}, {@link ChoiceIdentity},
 * and {@link StoryLocalization#translateEventForced}.
 *
 * <p>Implements all KABUL.md section 2 policy comparisons, 95% Wilson CIs,
 * canonical path diversity ({@code 1 / Σp²}), static-event vs dynamic-encounter
 * GUI first-visible historical audits, and TR/EN locale parity checks.</p>
 */
public final class M2BJsonChapterSampler {

    public static final double WILSON_Z_95 = 1.959963984540054;
    public static final String[] JSON_CHAPTERS = {"ch1", "ch2", "ch4"};
    public static final String[] POLICIES = {
            "random",
            "always_first_gui",
            "always_last_gui",
            "always_first_raw",
            "always_last_raw",
            "historical_only",
            "balanced_visible"
    };

    public record WilsonInterval(double lowPct, double highPct) {
    }

    public record PolicyResult(
            String policy,
            long seed,
            long tieBreakSeedBase,
            int n,
            boolean deterministicSinglePath,
            int goodCount,
            int neutralCount,
            int badCount,
            double goodPct,
            double neutralPct,
            double badPct,
            WilsonInterval goodCi95,
            WilsonInterval neutralCi95,
            WilsonInterval badCi95,
            int uniqueCanonicalPaths,
            int dominantPathCount,
            double dominantPathSharePct,
            double effectivePaths,
            double avgTurns,
            int totalDecisions,
            int missingSignalDecisions,
            double missingSignalRatePct,
            int tiedDecisions,
            int noHistoricalTurns,
            int multiHistoricalTurns,
            int invalidActions,
            int undefinedEndings,
            int softlocks,
            Map<String, Integer> endingCounts,
            String status
    ) {
    }

    public record StaticHistoricalAudit(
            int eventsTotal,
            int eventsWithAtLeastOneHistorical,
            int eventsWithMultiHistorical,
            int eventsWithZeroHistorical,
            int rawSlot0IsHistorical,
            int shuffledAllSlotsSlot0IsHistorical,
            int initialUnlockedGuiSlot0IsHistorical,
            int conditionalChoiceCount,
            double rawSlot0PctOfHistEvents,
            double rawSlot0PctOfAllEvents,
            double shuffledAllSlotsSlot0PctOfHistEvents,
            double shuffledAllSlotsSlot0PctOfAllEvents,
            double initialUnlockedGuiSlot0PctOfHistEvents,
            double initialUnlockedGuiSlot0PctOfAllEvents
    ) {
    }

    public record DynamicEncounterHistoricalAudit(
            long totalEncounters,
            long encountersWithUnlockedHistorical,
            long encountersWithMultiUnlockedHistorical,
            long encountersGuiFirstVisibleIsHistorical,
            long encountersLockedSlot0ShiftedHistoricalToFirst,
            double guiFirstVisiblePctOfHistEncounters,
            double guiFirstVisiblePctOfAllEncounters,
            double lockedSlot0ShiftPctOfHistEncounters,
            double lockedSlot0ShiftPctOfAllEncounters
    ) {
    }

    public record LocaleParityResult(
            String chapterId,
            int runsChecked,
            boolean allMatched,
            int mismatches,
            String firstMismatchDetail
    ) {
    }

    public record ChapterReport(
            String chapterId,
            int eventsCount,
            int endingsCount,
            M2BVisibleSignalPolicy.ScreenSignalAudit screenSignalAudit,
            StaticHistoricalAudit staticHistoricalAudit,
            DynamicEncounterHistoricalAudit dynamicEncounterAudit,
            Map<String, PolicyResult> policies,
            LocaleParityResult localeParity
    ) {
    }

    private M2BJsonChapterSampler() {
    }

    public static WilsonInterval wilson95(int successes, int total) {
        if (total <= 0) {
            return new WilsonInterval(0.0, 0.0);
        }
        double n = total;
        double p = successes / n;
        double z = WILSON_Z_95;
        double z2 = z * z;
        double denom = 1.0 + z2 / n;
        double center = (p + z2 / (2.0 * n)) / denom;
        double margin = (z / denom) * Math.sqrt((p * (1.0 - p) / n) + (z2 / (4.0 * n * n)));
        double lo = Math.max(0.0, (center - margin) * 100.0);
        double hi = Math.min(100.0, (center + margin) * 100.0);
        if (lo < 1e-12) lo = 0.0;
        if (hi > 100.0 - 1e-12) hi = 100.0;
        return new WilsonInterval(lo, hi);
    }

    public static StaticHistoricalAudit computeStaticHistoricalAudit(String chapterId, ScenarioDefinition def) {
        int eventsTotal = def.getEvents().size();
        int withHist = 0;
        int multiHist = 0;
        int zeroHist = 0;
        int rawSlot0Hist = 0;
        int shufAllSlot0Hist = 0;
        int initUnlockedGuiSlot0Hist = 0;
        int conditionalChoices = 0;

        ScenarioState initState = ScenarioState.baslat(def);
        for (ScenarioEvent ev : def.getEvents()) {
            List<ScenarioChoice> raw = ev.getChoices();
            int histCount = 0;
            for (ScenarioChoice c : raw) {
                if (c.isHistoricalChoice()) histCount++;
                if (c.getCondition() != null) conditionalChoices++;
            }
            if (histCount == 0) {
                zeroHist++;
            } else {
                withHist++;
                if (histCount >= 2) multiHist++;
                if (raw.get(0).isHistoricalChoice()) rawSlot0Hist++;
            }

            List<ScenarioChoice> shufAll = ChoiceOrderer.orderDeterministically(chapterId, ev.getId(), raw);
            if (!shufAll.isEmpty() && shufAll.get(0).isHistoricalChoice()) {
                shufAllSlot0Hist++;
            }

            List<ChoiceIdentity.PresentationSlot> unlocked = ChoiceIdentity.resolveGuiAvailable(chapterId, ev, initState, null);
            if (!unlocked.isEmpty() && unlocked.get(0).choice().isHistoricalChoice()) {
                initUnlockedGuiSlot0Hist++;
            }
        }

        return new StaticHistoricalAudit(
                eventsTotal,
                withHist,
                multiHist,
                zeroHist,
                rawSlot0Hist,
                shufAllSlot0Hist,
                initUnlockedGuiSlot0Hist,
                conditionalChoices,
                pct(rawSlot0Hist, withHist),
                pct(rawSlot0Hist, eventsTotal),
                pct(shufAllSlot0Hist, withHist),
                pct(shufAllSlot0Hist, eventsTotal),
                pct(initUnlockedGuiSlot0Hist, withHist),
                pct(initUnlockedGuiSlot0Hist, eventsTotal)
        );
    }

    public static ChapterReport sampleChapter(String chapterId, int jsonRuns, long baseSeed, int parityRuns) {
        ScenarioDefinition def = ScenarioRegistry.load(chapterId);
        ScenarioEngine engine = new ScenarioEngine(false);
        Set<String> definedEndingIds = new HashSet<>();
        for (ScenarioEnding e : def.getEndings()) {
            definedEndingIds.add(e.getId());
        }

        M2BVisibleSignalPolicy.ScreenSignalAudit signalAudit = M2BVisibleSignalPolicy.auditCurrentScreenSignals(chapterId, def);
        StaticHistoricalAudit staticAudit = computeStaticHistoricalAudit(chapterId, def);

        Map<String, PolicyResult> policyResults = new LinkedHashMap<>();
        long[] dynamicCounters = new long[5]; // total, withHist, multiHist, guiFirstHist, lockedSlot0ShiftedToHist

        int chIndex = chapterOrdinal(chapterId);
        for (int pi = 0; pi < POLICIES.length; pi++) {
            String pol = POLICIES[pi];
            long seed = baseSeed + (chIndex + 1L) * 100_000L + pi * 10_000L;
            long tieBase = baseSeed + 9_000_000L + (chIndex + 1L) * 100_000L + pi * 10_000L;
            boolean isRandom = "random".equals(pol);
            boolean isBalanced = "balanced_visible".equals(pol);
            int runs = (isRandom || isBalanced) ? jsonRuns : jsonRuns;
            PolicyResult pr = runPolicy(
                    chapterId,
                    def,
                    engine,
                    definedEndingIds,
                    pol,
                    runs,
                    seed,
                    tieBase,
                    isRandom ? dynamicCounters : null
            );
            policyResults.put(pol, pr);
        }

        DynamicEncounterHistoricalAudit dynamicAudit = new DynamicEncounterHistoricalAudit(
                dynamicCounters[0],
                dynamicCounters[1],
                dynamicCounters[2],
                dynamicCounters[3],
                dynamicCounters[4],
                pct(dynamicCounters[3], dynamicCounters[1]),
                pct(dynamicCounters[3], dynamicCounters[0]),
                pct(dynamicCounters[4], dynamicCounters[1]),
                pct(dynamicCounters[4], dynamicCounters[0])
        );

        LocaleParityResult parity = checkLocaleParity(chapterId, def, engine, parityRuns, baseSeed + 77_000L + chIndex * 1000L);

        return new ChapterReport(
                chapterId,
                def.getEvents().size(),
                def.getEndings().size(),
                signalAudit,
                staticAudit,
                dynamicAudit,
                policyResults,
                parity
        );
    }

    private static PolicyResult runPolicy(
            String chapterId,
            ScenarioDefinition def,
            ScenarioEngine engine,
            Set<String> definedEndingIds,
            String policy,
            int runs,
            long seed,
            long tieBase,
            long[] dynamicCounters
    ) {
        Map<String, Integer> endingCounts = new LinkedHashMap<>();
        for (ScenarioEnding e : def.getEndings()) {
            endingCounts.put(e.getId(), 0);
        }
        int good = 0, neutral = 0, bad = 0;
        int invalidActions = 0, undefinedEndings = 0, softlocks = 0;
        int totalDecisions = 0, missingSignalDecisions = 0, tiedDecisions = 0;
        int noHistoricalTurns = 0, multiHistoricalTurns = 0;
        long totalTurns = 0;

        Map<String, Integer> pathCounts = new HashMap<>();
        boolean deterministicSinglePath = "always_first_raw".equals(policy)
                || "always_last_raw".equals(policy)
                || "historical_only".equals(policy);

        for (int r = 0; r < runs; r++) {
            Random gameRng = new Random(seed + r);
            long runSeed = splitMix64(seed + r * 31L + 1L);
            if (runSeed == 0L) {
                runSeed = 1L;
            }
            ScenarioState state = ScenarioState.baslat(def, runSeed);
            StringBuilder path = new StringBuilder(1024);
            List<ScenarioEvent> events = def.getEvents();
            int turns = 0;

            for (int i = 0; i < events.size(); i++) {
                if (state.isEnded()) {
                    break;
                }
                ScenarioEvent ev = events.get(i);
                if (ev.getCondition() != null && !ev.getCondition().matches(state)) {
                    continue;
                }
                engine.processDueConsequences(def, state, i + 1);

                List<ChoiceIdentity.PresentationSlot> allSlots = ChoiceIdentity.resolveGuiSlots(chapterId, ev, state, null);
                List<ChoiceIdentity.PresentationSlot> guiAvail = allSlots.stream().filter(s -> !s.locked()).toList();
                if (guiAvail.isEmpty()) {
                    softlocks++;
                    continue;
                }

                if (dynamicCounters != null) {
                    dynamicCounters[0]++;
                    long histUnlocked = guiAvail.stream().filter(s -> s.choice().isHistoricalChoice()).count();
                    if (histUnlocked >= 1) {
                        dynamicCounters[1]++;
                        if (histUnlocked >= 2) dynamicCounters[2]++;
                    }
                    boolean firstVisibleIsHist = guiAvail.get(0).choice().isHistoricalChoice();
                    if (firstVisibleIsHist) {
                        dynamicCounters[3]++;
                        if (!allSlots.isEmpty() && allSlots.get(0).locked()) {
                            dynamicCounters[4]++;
                        }
                    }
                }

                ChoiceIdentity.PresentationSlot picked;
                switch (policy) {
                    case "random" -> picked = guiAvail.get(gameRng.nextInt(guiAvail.size()));
                    case "always_first_gui" -> picked = guiAvail.get(0);
                    case "always_last_gui" -> picked = guiAvail.get(guiAvail.size() - 1);
                    case "always_first_raw" -> {
                        List<ChoiceIdentity.PresentationSlot> cliAvail = ChoiceIdentity.resolveCliAvailable(ev, state);
                        picked = cliAvail.get(0);
                    }
                    case "always_last_raw" -> {
                        List<ChoiceIdentity.PresentationSlot> cliAvail = ChoiceIdentity.resolveCliAvailable(ev, state);
                        picked = cliAvail.get(cliAvail.size() - 1);
                    }
                    case "historical_only" -> {
                        List<ChoiceIdentity.PresentationSlot> histSlots = guiAvail.stream()
                                .filter(s -> s.choice().isHistoricalChoice())
                                .sorted(Comparator.comparingInt(ChoiceIdentity.PresentationSlot::rawIndex))
                                .toList();
                        if (histSlots.isEmpty()) {
                            noHistoricalTurns++;
                            picked = guiAvail.stream()
                                    .min(Comparator.comparingInt(ChoiceIdentity.PresentationSlot::rawIndex))
                                    .orElseThrow();
                        } else {
                            if (histSlots.size() >= 2) {
                                multiHistoricalTurns++;
                            }
                            picked = histSlots.get(0);
                        }
                    }
                    case "balanced_visible" -> {
                        M2BVisibleSignalPolicy.VisibleDecisionSurface surface =
                                M2BVisibleSignalPolicy.extractCurrentSurface(chapterId, def, ev, state, null);
                        long tieSeed = tieBase + r * 1_000L + (i + 1L);
                        M2BVisibleSignalPolicy.DecisionTrace trace = M2BVisibleSignalPolicy.evaluate(surface, tieSeed);
                        if (trace.missingSignal()) missingSignalDecisions++;
                        if (trace.tied()) tiedDecisions++;
                        picked = guiAvail.get(trace.selectedVisibleIndex() - 1);
                        if (!Objects.equals(picked.choiceId(), trace.selectedChoiceId())) {
                            invalidActions++;
                        }
                    }
                    default -> throw new IllegalArgumentException("Unknown policy: " + policy);
                }

                if (picked.locked() || picked.choiceId() == null || picked.choiceId().isBlank()) {
                    invalidActions++;
                }

                if (path.length() > 0) path.append('|');
                path.append(ev.getId()).append('=').append(picked.choiceId());

                engine.applyChoice(def, state, picked.choice(), i + 1, true);
                turns++;
                totalDecisions++;
            }

            ScenarioEnding ending = engine.resolveEnding(def, state);
            if (ending == null || !definedEndingIds.contains(ending.getId())) {
                undefinedEndings++;
            } else {
                endingCounts.merge(ending.getId(), 1, Integer::sum);
                String tone = ending.getTone() == null ? "NEUTRAL" : ending.getTone().toUpperCase(Locale.ROOT);
                switch (tone) {
                    case "GOOD" -> good++;
                    case "BAD" -> bad++;
                    default -> neutral++;
                }
            }
            pathCounts.merge(path.toString(), 1, Integer::sum);
            totalTurns += turns;
        }

        int dominantCount = 0;
        double sumP2 = 0.0;
        for (int c : pathCounts.values()) {
            if (c > dominantCount) dominantCount = c;
            double p = (double) c / runs;
            sumP2 += p * p;
        }
        double effectivePaths = sumP2 > 0.0 ? (1.0 / sumP2) : 0.0;
        double missingRatePct = totalDecisions == 0 ? 0.0 : (100.0 * missingSignalDecisions / totalDecisions);

        String status;
        if ("balanced_visible".equals(policy)) {
            status = (pct(good, runs) >= 70.0 && effectivePaths >= 100.0 && missingRatePct < 5.0
                    && invalidActions == 0 && undefinedEndings == 0 && softlocks == 0)
                    ? "VERIFIED" : "DOĞRULANMADI";
        } else if ("random".equals(policy)) {
            WilsonInterval gci = wilson95(good, runs);
            WilsonInterval bci = wilson95(bad, runs);
            status = (gci.highPct() <= 35.0 && bci.lowPct() >= 15.0
                    && invalidActions == 0 && undefinedEndings == 0 && softlocks == 0)
                    ? "VERIFIED" : "FAIL_OR_UNCERTAIN";
        } else {
            status = "COMPARISON";
        }

        return new PolicyResult(
                policy,
                seed,
                tieBase,
                runs,
                deterministicSinglePath,
                good,
                neutral,
                bad,
                pct(good, runs),
                pct(neutral, runs),
                pct(bad, runs),
                wilson95(good, runs),
                wilson95(neutral, runs),
                wilson95(bad, runs),
                pathCounts.size(),
                dominantCount,
                pct(dominantCount, runs),
                effectivePaths,
                runs == 0 ? 0.0 : ((double) totalTurns / runs),
                totalDecisions,
                missingSignalDecisions,
                missingRatePct,
                tiedDecisions,
                noHistoricalTurns,
                multiHistoricalTurns,
                invalidActions,
                undefinedEndings,
                softlocks,
                endingCounts,
                status
        );
    }

    public static LocaleParityResult checkLocaleParity(
            String chapterId,
            ScenarioDefinition def,
            ScenarioEngine engine,
            int runs,
            long seedBase
    ) {
        int mismatches = 0;
        String firstDetail = "";
        List<ScenarioEvent> events = def.getEvents();

        for (int r = 0; r < runs; r++) {
            Random rngTr = new Random(seedBase + r);
            Random rngEn = new Random(seedBase + r);
            long runSeed = splitMix64(seedBase + r * 17L + 1L);
            if (runSeed == 0L) {
                runSeed = 1L;
            }
            ScenarioState stTr = ScenarioState.baslat(def, runSeed);
            ScenarioState stEn = ScenarioState.baslat(def, runSeed);
            StringBuilder pathTr = new StringBuilder();
            StringBuilder pathEn = new StringBuilder();

            for (int i = 0; i < events.size(); i++) {
                if (stTr.isEnded() || stEn.isEnded()) {
                    if (stTr.isEnded() != stEn.isEnded()) {
                        mismatches++;
                        if (firstDetail.isEmpty()) firstDetail = "run=" + r + " ended mismatch at turn " + (i + 1);
                    }
                    break;
                }
                ScenarioEvent ev = events.get(i);
                boolean condTr = ev.getCondition() == null || ev.getCondition().matches(stTr);
                boolean condEn = ev.getCondition() == null || ev.getCondition().matches(stEn);
                if (condTr != condEn) {
                    mismatches++;
                    if (firstDetail.isEmpty()) firstDetail = "run=" + r + " cond mismatch at " + ev.getId();
                    break;
                }
                if (!condTr) continue;

                engine.processDueConsequences(def, stTr, i + 1);
                engine.processDueConsequences(def, stEn, i + 1);

                StoryLocalization.EventTranslation evTr = StoryLocalization.translateEventForced(chapterId, ev.getId());
                List<ChoiceIdentity.PresentationSlot> slotsTr = ChoiceIdentity.resolveGuiAvailable(chapterId, ev, stTr, null);
                List<ChoiceIdentity.PresentationSlot> slotsEn = ChoiceIdentity.resolveGuiAvailable(chapterId, ev, stEn, evTr);

                if (slotsTr.size() != slotsEn.size()) {
                    mismatches++;
                    if (firstDetail.isEmpty()) firstDetail = "run=" + r + " slot count mismatch at " + ev.getId();
                    break;
                }
                if (slotsTr.isEmpty()) continue;

                int pickIdxTr = rngTr.nextInt(slotsTr.size());
                int pickIdxEn = rngEn.nextInt(slotsEn.size());
                ChoiceIdentity.PresentationSlot sTr = slotsTr.get(pickIdxTr);
                ChoiceIdentity.PresentationSlot sEn = slotsEn.get(pickIdxEn);

                if (!Objects.equals(sTr.choiceId(), sEn.choiceId()) || sTr.visibleIndex() != sEn.visibleIndex()) {
                    mismatches++;
                    if (firstDetail.isEmpty()) {
                        firstDetail = "run=" + r + " choice mismatch at " + ev.getId() + ": " + sTr.choiceId() + " vs " + sEn.choiceId();
                    }
                    break;
                }
                if (pathTr.length() > 0) {
                    pathTr.append('|');
                    pathEn.append('|');
                }
                pathTr.append(ev.getId()).append('=').append(sTr.choiceId());
                pathEn.append(ev.getId()).append('=').append(sEn.choiceId());

                engine.applyChoice(def, stTr, sTr.choice(), i + 1, true);
                engine.applyChoice(def, stEn, sEn.choice(), i + 1, true);
            }

            ScenarioEnding endTr = engine.resolveEnding(def, stTr);
            ScenarioEnding endEn = engine.resolveEnding(def, stEn);
            boolean eq = Objects.equals(pathTr.toString(), pathEn.toString())
                    && Objects.equals(stTr.getStats(), stEn.getStats())
                    && Objects.equals(stTr.getRoute(), stEn.getRoute())
                    && Objects.equals(endTr.getId(), endEn.getId());
            if (!eq) {
                mismatches++;
                if (firstDetail.isEmpty()) {
                    firstDetail = "run=" + r + " final mismatch: ending " + endTr.getId() + " vs " + endEn.getId();
                }
            }
        }

        return new LocaleParityResult(chapterId, runs, mismatches == 0, mismatches, firstDetail);
    }

    private static int chapterOrdinal(String chapterId) {
        for (int i = 0; i < JSON_CHAPTERS.length; i++) {
            if (JSON_CHAPTERS[i].equals(chapterId)) return i;
        }
        return 9;
    }

    private static double pct(long part, long total) {
        return total == 0 ? 0.0 : (100.0 * part / total);
    }

    private static long splitMix64(long z) {
        z += 0x9e3779b97f4a7c15L;
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }
}
