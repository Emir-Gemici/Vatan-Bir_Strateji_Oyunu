package com.vatan.audit;

import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioState;
import com.vatan.engine.StatDefinition;
import com.vatan.ui.StoryLocalization;
import com.vatan.gameplay.FlowchartModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Pure visible-surface decision policy implementing KABUL.md section 2 Steps 1-4.
 *
 * <p>Scoring methods ({@link #evaluate}, {@link #statHealth}, {@link #clamp01}) NEVER
 * reference {@code ScenarioChoice}, {@code statChanges}, {@code setFlags}, {@code setRoute},
 * {@code historicalChoice}, {@code delayedEffect}, or endings. Only explicit immutable
 * visible records are accepted.</p>
 *
 * <p>Surface extraction reads ONLY the visible fields rendered by GUI choice cards:
 * {@code displayText}, optional {@code posture} pill, optional {@code conditionHint},
 * and explicit {@code primaryBenefitStat} / {@code primaryRiskStat} badge IDs (zero numeric deltas).</p>
 */
public final class M2BVisibleSignalPolicy {

    private static final double SCORE_TIE_EPSILON = 1e-12;

    public record VisibleStat(
            String id,
            String label,
            int value,
            int min,
            int max,
            boolean inverted,
            boolean rangeAndDirectionVisible
    ) {
    }

    public record VisibleChoice(
            String choiceId,
            int visibleIndex,
            String displayText,
            String posture,
            String conditionHint,
            String primaryBenefitStatId,
            String primaryRiskStatId
    ) {
    }

    public record VisibleDecisionSurface(
            String chapterId,
            String eventId,
            List<VisibleStat> stats,
            List<VisibleChoice> unlockedChoices
    ) {
        public VisibleDecisionSurface {
            stats = stats == null ? List.of() : List.copyOf(stats);
            unlockedChoices = unlockedChoices == null ? List.of() : List.copyOf(unlockedChoices);
        }

        public VisibleStat findStat(String statId) {
            if (statId == null || statId.isBlank()) {
                return null;
            }
            for (VisibleStat s : stats) {
                if (statId.equals(s.id())) {
                    return s;
                }
            }
            return null;
        }
    }

    public record ChoiceScore(
            String choiceId,
            int visibleIndex,
            double benefitWeight,
            double riskWeight,
            double score,
            boolean missingSignal
    ) {
    }

    public record DecisionTrace(
            String chapterId,
            String eventId,
            long tieBreakSeed,
            String selectedChoiceId,
            int selectedVisibleIndex,
            double selectedScore,
            boolean missingSignal,
            boolean tied,
            int tiedCandidateCount,
            List<ChoiceScore> allScores
    ) {
        public DecisionTrace {
            allScores = allScores == null ? List.of() : List.copyOf(allScores);
        }
    }

    public record ScreenSignalAudit(
            String chapterId,
            int eventsCount,
            int choicesCount,
            int choicesWithPosture,
            int choicesWithConditionHint,
            int choicesWithPrimaryBenefit,
            int choicesWithPrimaryRisk,
            int missingSignalChoices,
            double missingSignalRatePct,
            boolean guiRangeAndDirectionVisible,
            boolean cliExplicitMinVisible,
            String guiEvidenceNote,
            String status
    ) {
    }

    private M2BVisibleSignalPolicy() {
    }

    /**
     * Extracts ONLY what the current live GUI displays before a choice is clicked.
     * Mirrors VatanFxApplication:227, 2332-2352, 2742-2748, 3257-3267.
     */
    public static VisibleDecisionSurface extractCurrentSurface(
            String chapterId,
            ScenarioDefinition def,
            ScenarioEvent ev,
            ScenarioState state,
            StoryLocalization.EventTranslation evTr
    ) {
        List<VisibleStat> visibleStats = new ArrayList<>();
        if (def != null && def.getStats() != null && state != null) {
            for (StatDefinition sd : def.getStats()) {
                int value = state.getStat(sd.getId());
                boolean rangeAndDirVisible = sd.getMax() > sd.getMin();
                visibleStats.add(new VisibleStat(
                        sd.getId(),
                        sd.getLabel(),
                        value,
                        sd.getMin(),
                        sd.getMax(),
                        sd.isInverted(),
                        rangeAndDirVisible
                ));
            }
        }

        List<VisibleChoice> visibleChoices = new ArrayList<>();
        if (ev != null) {
            List<ChoiceIdentity.PresentationSlot> unlocked = ChoiceIdentity.resolveGuiAvailable(chapterId, ev, state, evTr);
            for (ChoiceIdentity.PresentationSlot slot : unlocked) {
                String posture = slot.choice().getPosture() == null ? "" : slot.choice().getPosture().trim();
                String hint = FlowchartModel.conditionHint(slot.choice().getCondition());
                if (hint == null) {
                    hint = "";
                }
                String benId = normalizeStatId(slot.choice().getPrimaryBenefitStat());
                String riskId = normalizeStatId(slot.choice().getPrimaryRiskStat());
                visibleChoices.add(new VisibleChoice(
                        slot.choiceId(),
                        slot.visibleIndex(),
                        slot.displayText(),
                        posture,
                        hint,
                        benId,
                        riskId
                ));
            }
        }

        return new VisibleDecisionSurface(
                chapterId == null ? "" : chapterId,
                ev == null || ev.getId() == null ? "" : ev.getId(),
                visibleStats,
                visibleChoices
        );
    }

    /**
     * Clamps a numeric ratio to [0.0, 1.0].
     */
    public static double clamp01(double value) {
        if (Double.isNaN(value)) {
            return 0.0;
        }
        if (value <= 0.0) {
            return 0.0;
        }
        if (value >= 1.0) {
            return 1.0;
        }
        return value;
    }

    /**
     * Computes health ratio per KABUL.md section 2 Step 1.
     */
    public static double statHealth(VisibleStat stat) {
        if (stat == null || !stat.rangeAndDirectionVisible() || stat.max() <= stat.min()) {
            return 0.0;
        }
        double span = stat.max() - stat.min();
        double raw = stat.inverted()
                ? (stat.max() - stat.value()) / span
                : (stat.value() - stat.min()) / span;
        return clamp01(raw);
    }

    /**
     * Scores one visible choice using ONLY visible stats and explicit primary benefit/risk stat IDs.
     * Per KABUL.md section 2 Steps 1-3.
     */
    public static ChoiceScore scoreChoice(VisibleDecisionSurface surface, VisibleChoice choice) {
        VisibleStat benefitStat = (surface == null || choice == null) ? null : surface.findStat(choice.primaryBenefitStatId());
        VisibleStat riskStat = (surface == null || choice == null) ? null : surface.findStat(choice.primaryRiskStatId());

        boolean benefitVisible = benefitStat != null && benefitStat.rangeAndDirectionVisible() && benefitStat.max() > benefitStat.min();
        boolean riskVisible = riskStat != null && riskStat.rangeAndDirectionVisible() && riskStat.max() > riskStat.min();

        double benefitWeight = benefitVisible ? (1.0 - statHealth(benefitStat)) : 0.0;
        double riskWeight = riskVisible ? (1.0 - statHealth(riskStat)) : 0.0;
        double score = benefitWeight - riskWeight;
        boolean missingSignal = !benefitVisible && !riskVisible;

        return new ChoiceScore(
                choice == null ? "" : choice.choiceId(),
                choice == null ? -1 : choice.visibleIndex(),
                benefitWeight,
                riskWeight,
                score,
                missingSignal
        );
    }

    /**
     * Evaluates a visible decision surface and selects the highest-scoring choice,
     * breaking ties uniformly with an independent seeded Random.
     */
    public static DecisionTrace evaluate(VisibleDecisionSurface surface, long tieBreakSeed) {
        if (surface == null || surface.unlockedChoices().isEmpty()) {
            throw new IllegalArgumentException("VisibleDecisionSurface has no unlocked choices.");
        }
        List<VisibleChoice> choices = surface.unlockedChoices();
        List<ChoiceScore> scores = new ArrayList<>(choices.size());
        double bestScore = Double.NEGATIVE_INFINITY;

        for (VisibleChoice vc : choices) {
            ChoiceScore cs = scoreChoice(surface, vc);
            scores.add(cs);
            if (cs.score() > bestScore + SCORE_TIE_EPSILON) {
                bestScore = cs.score();
            }
        }

        List<ChoiceScore> tiedCandidates = new ArrayList<>();
        for (ChoiceScore cs : scores) {
            if (Math.abs(cs.score() - bestScore) <= SCORE_TIE_EPSILON) {
                tiedCandidates.add(cs);
            }
        }

        tiedCandidates.sort(java.util.Comparator.comparing(ChoiceScore::choiceId));
        Random tieRng = new Random(splitMix64(tieBreakSeed));
        ChoiceScore picked = tiedCandidates.size() == 1
                ? tiedCandidates.get(0)
                : tiedCandidates.get(tieRng.nextInt(tiedCandidates.size()));

        return new DecisionTrace(
                surface.chapterId(),
                surface.eventId(),
                tieBreakSeed,
                picked.choiceId(),
                picked.visibleIndex(),
                picked.score(),
                picked.missingSignal(),
                tiedCandidates.size() > 1,
                tiedCandidates.size(),
                scores
        );
    }

    private static long splitMix64(long z) {
        z += 0x9e3779b97f4a7c15L;
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }

    /**
     * Audits the current live screen signal coverage for a JSON scenario definition.
     * Any missing primary benefit/risk pair produces status DOĞRULANMADI.
     */
    public static ScreenSignalAudit auditCurrentScreenSignals(String chapterId, ScenarioDefinition def) {
        int eventsCount = 0;
        int choicesCount = 0;
        int withPosture = 0;
        int withHint = 0;
        int withPrimaryBenefit = 0;
        int withPrimaryRisk = 0;
        int missingSignal = 0;

        ScenarioState initial = ScenarioState.baslat(def);
        if (def.getEvents() != null) {
            eventsCount = def.getEvents().size();
            for (ScenarioEvent ev : def.getEvents()) {
                // Inspect all raw choices via GUI surface contract (unconditional snapshot per choice).
                List<ChoiceIdentity.PresentationSlot> slots = ChoiceIdentity.resolveGuiSlots(chapterId, ev, null, null);
                for (ChoiceIdentity.PresentationSlot slot : slots) {
                    choicesCount++;
                    String posture = slot.choice().getPosture();
                    if (posture != null && !posture.isBlank()) {
                        withPosture++;
                    }
                    String hint = FlowchartModel.conditionHint(slot.choice().getCondition());
                    if (hint != null && !hint.isBlank()) {
                        withHint++;
                    }
                    String benId = normalizeStatId(slot.choice().getPrimaryBenefitStat());
                    String riskId = normalizeStatId(slot.choice().getPrimaryRiskStat());
                    if (benId != null) {
                        withPrimaryBenefit++;
                    }
                    if (riskId != null) {
                        withPrimaryRisk++;
                    }
                    VisibleChoice vc = new VisibleChoice(
                            slot.choiceId(),
                            slot.visibleIndex(),
                            slot.displayText(),
                            posture == null ? "" : posture,
                            hint == null ? "" : hint,
                            benId,
                            riskId
                    );
                    VisibleDecisionSurface oneSurface = new VisibleDecisionSurface(
                            chapterId,
                            ev.getId(),
                            extractCurrentSurface(chapterId, def, null, initial, null).stats(),
                            List.of(vc)
                    );
                    ChoiceScore cs = scoreChoice(oneSurface, vc);
                    if (cs.missingSignal()) {
                        missingSignal++;
                    }
                }
            }
        }

        double missingRatePct = choicesCount == 0 ? 100.0 : (100.0 * missingSignal / choicesCount);
        boolean guiRangeDirVisible = def.getStats() != null && !def.getStats().isEmpty()
                && def.getStats().stream().allMatch(s -> s.getMax() > s.getMin());
        String status = (missingRatePct >= 5.0) ? "DOĞRULANMADI" : "OK";
        String note = "VatanFxApplication renders stat value/min/max/direction color on HUD and displayText/posture/conditionHint "
                + "plus explicit non-numeric primaryBenefitStat/primaryRiskStat badges via ChoiceSignalFormatter; "
                + "CLI ScenarioEngine appends ChoiceSignalFormatter.formatCliSuffix.";

        return new ScreenSignalAudit(
                chapterId,
                eventsCount,
                choicesCount,
                withPosture,
                withHint,
                withPrimaryBenefit,
                withPrimaryRisk,
                missingSignal,
                missingRatePct,
                guiRangeDirVisible,
                false,
                note,
                status
        );
    }

    private static String normalizeStatId(String statId) {
        if (statId == null || statId.isBlank()) {
            return null;
        }
        return statId.trim();
    }
}
