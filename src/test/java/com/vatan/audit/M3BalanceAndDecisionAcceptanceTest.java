package com.vatan.audit;

import com.vatan.core.GameUI;
import com.vatan.core.MuzikKutusu;
import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ChoiceOrderer;
import com.vatan.engine.ChoiceSignalFormatter;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import com.vatan.engine.StatDefinition;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.StoryLocalization;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M3 acceptance & regression suite covering G1, G2, G3, G6, G7:
 *  - Per-save {@code runSeed} invariance across GUI TR, GUI EN, CLI, unlock shifts, and Save/Load.
 *  - Truth-alignment of {@code primaryBenefitStat}/{@code primaryRiskStat} vs {@code statChanges}.
 *  - Zero numeric digits in visible TR/EN benefit/risk badges, tooltips, and CLI suffixes.
 *  - {@code M2BVisibleSignalPolicy} hidden-state and {@code runSeed}-order isolation.
 *  - Unconditional Ch2 4-pair contradiction gate ({@code defectPresentCount == 0}).
 *  - Fast held-out balance & reachability sanity check ({@code n=400, seed=20270315}).
 */
class M3BalanceAndDecisionAcceptanceTest {

    private static final Pattern DIGIT_RE = Pattern.compile("[0-9]");

    @TempDir
    Path tempDir;

    private boolean savedSes;
    private boolean savedClean;

    @BeforeEach
    void setUp() {
        savedSes = MuzikKutusu.isSesEtkin();
        savedClean = MuzikKutusu.isCleanAudioOnly();
        MuzikKutusu.setSesEtkin(false);
        MuzikKutusu.setCleanAudioOnly(true);
        GameUI.resetCli();
    }

    @AfterEach
    void tearDown() {
        GameUI.resetCli();
        MuzikKutusu.setCleanAudioOnly(savedClean);
        MuzikKutusu.setSesEtkin(savedSes);
    }

    @Test
    void perSaveRunSeedInvariantAcrossGuiTrEnCliUnlockAndSaveLoad() throws Exception {
        ScenarioDefinition ch1 = ScenarioRegistry.load("ch1");
        ScenarioEvent sivas = ch1.getEvents().stream()
                .filter(e -> "ch1_04b_sivas_karsilama".equals(e.getId()))
                .findFirst().orElseThrow();
        StoryLocalization.EventTranslation sivasEn = StoryLocalization.translateEventForced("ch1", sivas.getId());
        assertNotNull(sivasEn);

        long seedA = 918273645546372819L;
        long seedB = 123456789987654321L;

        ScenarioState stA = ScenarioState.baslat(ch1, seedA);
        stA.addFlag("ocak_sadakat_emri");

        List<String> guiTr = ChoiceIdentity.resolveGuiAvailable("ch1", sivas, stA, null)
                .stream().map(ChoiceIdentity.PresentationSlot::choiceId).toList();
        List<String> guiEn = ChoiceIdentity.resolveGuiAvailable("ch1", sivas, stA, sivasEn)
                .stream().map(ChoiceIdentity.PresentationSlot::choiceId).toList();
        List<String> cliA = ChoiceIdentity.resolveCliAvailable("ch1", sivas, stA)
                .stream().map(ChoiceIdentity.PresentationSlot::choiceId).toList();

        assertEquals(guiTr, guiEn, "Same runSeed must yield identical order in GUI TR and GUI EN");
        assertEquals(guiTr, cliA, "Same runSeed must yield identical order in GUI and 3-arg CLI");

        // Unlocking #1 preserves relative order of #2 and #3 for any runSeed
        for (long seed : new long[]{seedA, seedB, 42L, 777777L}) {
            ScenarioState locked = ScenarioState.baslat(ch1, seed);
            ScenarioState unlocked = ScenarioState.baslat(ch1, seed);
            unlocked.addFlag("ocak_sadakat_emri");
            List<String> lockedIds = ChoiceIdentity.resolveGuiAvailable("ch1", sivas, locked, null)
                    .stream().map(ChoiceIdentity.PresentationSlot::choiceId).toList();
            List<String> unlockedFiltered = ChoiceIdentity.resolveGuiAvailable("ch1", sivas, unlocked, null)
                    .stream().map(ChoiceIdentity.PresentationSlot::choiceId)
                    .filter(lockedIds::contains).toList();
            assertEquals(lockedIds, unlockedFiltered, "Unlocking a choice must preserve relative order for seed=" + seed);
        }

        // Different runSeeds produce distinct orders across events (eliminating fixed slot-1 exploitation)
        Set<List<String>> distinctFullOrders = new HashSet<>();
        for (int s = 1; s <= 12; s++) {
            long seed = 10_000L + s * 997L;
            List<String> firstEventSlots = ch1.getEvents().stream()
                    .limit(12)
                    .map(ev -> ChoiceOrderer.orderDeterministically("ch1", ev.getId(), seed, ev.getChoices()).get(0).getText())
                    .toList();
            distinctFullOrders.add(firstEventSlots);
        }
        assertTrue(distinctFullOrders.size() >= 10, "Different runSeeds should yield distinct choice orders");

        // Save/Load preserves runSeed; legacy save without runSeed defaults to 0L (legacy order)
        SaveManager sm = new SaveManager(tempDir.resolve("seed_saves"));
        SaveData data = new SaveData();
        data.setChapterId("ch1");
        data.setChapterTitle(ch1.getTitle());
        data.setCurrentQuestionIndex(0);
        data.setScenarioState(stA.copy());
        sm.kaydet("with_seed", data);
        SaveData reloaded = sm.yukle("with_seed").orElseThrow();
        assertEquals(seedA, reloaded.getScenarioState().getRunSeed());
        assertEquals(guiTr, ChoiceIdentity.resolveGuiAvailable("ch1", sivas, reloaded.getScenarioState(), null)
                .stream().map(ChoiceIdentity.PresentationSlot::choiceId).toList());

        Files.writeString(sm.slotPath("legacy_no_seed"),
                "{\"chapterId\":\"ch1\",\"currentQuestionIndex\":0,\"scenarioState\":{}}");
        SaveData legacy = sm.yukle("legacy_no_seed").orElseThrow();
        assertEquals(0L, legacy.getScenarioState().getRunSeed());
        assertEquals(
                ChoiceOrderer.orderDeterministically("ch1", sivas.getId(), sivas.getChoices())
                        .stream().map(ScenarioChoice::getText).toList(),
                ChoiceIdentity.resolveGuiSlots("ch1", sivas, legacy.getScenarioState(), null)
                        .stream().map(slot -> slot.choice().getText()).toList()
        );

        assertNotEquals(0L, ScenarioState.generateRunSeed());
    }

    @Test
    void visibleSignalsAreTruthAlignedNumericFreeAndPresentationOrderInvariant() {
        for (String chId : M2BJsonChapterSampler.JSON_CHAPTERS) {
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            List<StatDefinition> stats = def.getStats();
            int total = 0;
            int missing = 0;

            for (ScenarioEvent ev : def.getEvents()) {
                for (ScenarioChoice c : ev.getChoices()) {
                    total++;
                    String[] expected = computeExpectedSignals(stats, c.getStatChanges());
                    assertEquals(expected[0], c.getPrimaryBenefitStat(),
                            chId + "/" + ev.getId() + " primaryBenefitStat mismatch");
                    assertEquals(expected[1], c.getPrimaryRiskStat(),
                            chId + "/" + ev.getId() + " primaryRiskStat mismatch");
                    if (expected[0] == null && expected[1] == null) {
                        missing++;
                    }

                    for (boolean en : new boolean[]{false, true}) {
                        String ben = ChoiceSignalFormatter.formatBenefitBadge(def, c, en);
                        String rsk = ChoiceSignalFormatter.formatRiskBadge(def, c, en);
                        String tip = ChoiceSignalFormatter.formatTooltip(def, c, en);
                        assertFalse(DIGIT_RE.matcher(ben).find(), "Digit leaked in benefit badge: " + ben);
                        assertFalse(DIGIT_RE.matcher(rsk).find(), "Digit leaked in risk badge: " + rsk);
                        assertFalse(DIGIT_RE.matcher(tip).find(), "Digit leaked in tooltip: " + tip);
                    }
                    String cli = ChoiceSignalFormatter.formatCliSuffix(def, c);
                    assertFalse(DIGIT_RE.matcher(cli).find(), "Digit leaked in CLI suffix: " + cli);
                }
            }
            assertTrue(100.0 * missing / total < 5.0, chId + " missing signal >= 5%");
        }

        // Hidden-state isolation AND runSeed-order invariance for M2BVisibleSignalPolicy
        ScenarioDefinition ch1 = ScenarioRegistry.load("ch1");
        ScenarioEvent firstEv = ch1.getEvents().get(0);
        ScenarioState stA = ScenarioState.baslat(ch1, 111111L);
        stA.addFlag("secret_alpha");
        stA.setRoute("SADAKAT");
        stA.recordMemory("hidden memory A");

        ScenarioState stB = ScenarioState.baslat(ch1, 999999L);
        stB.addFlag("secret_beta");
        stB.setRoute("DIPLOMASI");
        stB.recordMemory("hidden memory B");

        var surfA = M2BVisibleSignalPolicy.extractCurrentSurface("ch1", ch1, firstEv, stA, null);
        var surfB = M2BVisibleSignalPolicy.extractCurrentSurface("ch1", ch1, firstEv, stB, null);
        var traceA = M2BVisibleSignalPolicy.evaluate(surfA, 424242L);
        var traceB = M2BVisibleSignalPolicy.evaluate(surfB, 424242L);
        assertEquals(traceA.selectedChoiceId(), traceB.selectedChoiceId(),
                "balanced_visible must be invariant to hidden state and runSeed presentation order");
        assertEquals(traceA.selectedScore(), traceB.selectedScore(), 1e-12);
    }

    @Test
    void ch2FourContradictionPairsAreUnconditionallyFixed() {
        M2BCh2RecallAudit.AuditReport report = M2BCh2RecallAudit.runAudit();
        assertEquals(4, report.totalPairs());
        assertEquals(0, report.defectPresentCount(), "Ch2 contradiction defects remain: " + report.pairs());
        assertEquals(4, report.fixedCleanCount());
    }

    @Test
    void fastHeldOutBalanceAndAll18JsonEndingsSanity() {
        for (String chId : M2BJsonChapterSampler.JSON_CHAPTERS) {
            M2BJsonChapterSampler.ChapterReport r = M2BJsonChapterSampler.sampleChapter(chId, 400, 20270315L, 10);
            var rnd = r.policies().get("random");
            var bv = r.policies().get("balanced_visible");
            assertEquals(0, rnd.invalidActions(), chId + " random invalidActions");
            assertEquals(0, rnd.undefinedEndings(), chId + " random undefinedEndings");
            assertEquals(0, rnd.softlocks(), chId + " random softlocks");
            assertEquals(0, bv.invalidActions(), chId + " bv invalidActions");
            assertEquals(0, bv.undefinedEndings(), chId + " bv undefinedEndings");
            assertEquals(0, bv.softlocks(), chId + " bv softlocks");
            assertTrue(bv.goodPct() <= 75.0, chId + " bv goodPct exceeded 75% cap: " + bv.goodPct());
            assertTrue(bv.goodPct() >= 45.0, chId + " bv goodPct sanity failed: " + bv.goodPct());
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            long maxSingleGood = bv.endingCounts().entrySet().stream()
                    .filter(e -> def.getEndings().stream()
                            .anyMatch(x -> x.getId().equals(e.getKey()) && "GOOD".equalsIgnoreCase(x.getTone())))
                    .mapToLong(Map.Entry::getValue).max().orElse(0L);
            assertTrue(100.0 * maxSingleGood / 400.0 <= 70.0, chId + " single GOOD ending exceeded 70% cap: " + maxSingleGood);
            assertTrue(rnd.goodPct() >= 10.0 && rnd.goodPct() <= 35.0, chId + " random goodPct out of [10,35]: " + rnd.goodPct());
            assertTrue(rnd.badPct() >= 15.0, chId + " random badPct below 15%: " + rnd.badPct());
            assertTrue(bv.missingSignalRatePct() < 5.0, chId + " bv missingSignal >= 5%");
            assertTrue(r.localeParity().allMatched(), chId + " locale parity failed");

            List<M2BEndingPathFinder.EndingEntry> endings = M2BEndingPathFinder.findJsonChapterEndings(chId, 20270315L);
            assertEquals(6, endings.size());
            for (M2BEndingPathFinder.EndingEntry e : endings) {
                assertEquals("VERIFIED_LEGAL_PATH", e.status(), chId + "/" + e.canonicalId() + " unreachable");
            }
        }
    }

    private static String[] computeExpectedSignals(List<StatDefinition> stats, Map<String, Integer> statChanges) {
        if (statChanges == null || statChanges.isEmpty()) {
            return new String[]{null, null};
        }
        String bestBen = null;
        double bestBenH = -1.0;
        int bestBenAbs = -1;
        int bestBenIdx = Integer.MAX_VALUE;

        String bestRisk = null;
        double bestRiskH = -1.0;
        int bestRiskAbs = -1;
        int bestRiskIdx = Integer.MAX_VALUE;

        for (int idx = 0; idx < stats.size(); idx++) {
            StatDefinition sd = stats.get(idx);
            Integer deltaObj = statChanges.get(sd.getId());
            if (deltaObj == null || deltaObj == 0) {
                continue;
            }
            int span = sd.getMax() - sd.getMin();
            if (span <= 0) {
                continue;
            }
            int delta = deltaObj;
            double hDelta = (sd.isInverted() ? -delta : delta) / (double) span;
            int absD = Math.abs(delta);
            if (hDelta > 0.0) {
                if (bestBen == null
                        || hDelta > bestBenH + 1e-12
                        || (Math.abs(hDelta - bestBenH) <= 1e-12 && (absD > bestBenAbs || (absD == bestBenAbs && idx < bestBenIdx)))) {
                    bestBen = sd.getId();
                    bestBenH = hDelta;
                    bestBenAbs = absD;
                    bestBenIdx = idx;
                }
            } else if (hDelta < 0.0) {
                double mag = -hDelta;
                if (bestRisk == null
                        || mag > bestRiskH + 1e-12
                        || (Math.abs(mag - bestRiskH) <= 1e-12 && (absD > bestRiskAbs || (absD == bestRiskAbs && idx < bestRiskIdx)))) {
                    bestRisk = sd.getId();
                    bestRiskH = mag;
                    bestRiskAbs = absD;
                    bestRiskIdx = idx;
                }
            }
        }
        return new String[]{bestBen, bestRisk};
    }
}
