package com.vatan.audit;

import com.vatan.core.GameUI;
import com.vatan.core.MuzikKutusu;
import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import com.vatan.ui.UiI18n;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Fast, deterministic JUnit 5 regression suite for VATAN v7 M2-B.
 * Tests real engine paths, visible-surface isolation, GUI slot-0 historical shift,
 * 42-ending inventory reachability/proofs, and Ch2's 4 contradiction pairs
 * without freezing known bugs as passing requirements.
 */
class M2BDecisionAndEndingRegressionTest {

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

    @Test
    void jsonSmallSampleDeterministicAndLocaleParity() {
        long seed = 20261226L;
        for (String chId : M2BJsonChapterSampler.JSON_CHAPTERS) {
            M2BJsonChapterSampler.ChapterReport r1 = M2BJsonChapterSampler.sampleChapter(chId, 200, seed, 20);
            M2BJsonChapterSampler.ChapterReport r2 = M2BJsonChapterSampler.sampleChapter(chId, 200, seed, 20);

            assertEquals(65, r1.eventsCount(), chId + " event count");
            assertEquals(6, r1.endingsCount(), chId + " ending count");
            assertTrue(r1.localeParity().allMatched(),
                    chId + " TR/EN parity failed: " + r1.localeParity().firstMismatchDetail());

            M2BJsonChapterSampler.PolicyResult rnd1 = r1.policies().get("random");
            M2BJsonChapterSampler.PolicyResult rnd2 = r2.policies().get("random");
            assertEquals(rnd1.goodCount(), rnd2.goodCount(), chId + " deterministic goodCount");
            assertEquals(rnd1.neutralCount(), rnd2.neutralCount(), chId + " deterministic neutralCount");
            assertEquals(rnd1.badCount(), rnd2.badCount(), chId + " deterministic badCount");
            assertEquals(rnd1.endingCounts(), rnd2.endingCounts(), chId + " deterministic endingCounts");
            assertEquals(rnd1.uniqueCanonicalPaths(), rnd2.uniqueCanonicalPaths(), chId + " unique paths");

            assertEquals(0, rnd1.invalidActions(), chId + " invalidActions");
            assertEquals(0, rnd1.undefinedEndings(), chId + " undefinedEndings");
            assertEquals(0, rnd1.softlocks(), chId + " softlocks");
            assertEquals(200, rnd1.goodCount() + rnd1.neutralCount() + rnd1.badCount());

            // Wilson 95% CI sanity
            assertTrue(rnd1.goodCi95().lowPct() <= rnd1.goodPct() + 1e-9);
            assertTrue(rnd1.goodPct() <= rnd1.goodCi95().highPct() + 1e-9);
            assertTrue(rnd1.badCi95().lowPct() <= rnd1.badPct() + 1e-9);
            assertTrue(rnd1.badPct() <= rnd1.badCi95().highPct() + 1e-9);
        }
    }

    @Test
    void policiesAndGuiFirstVisibleHistoricalAudit() {
        M2BJsonChapterSampler.ChapterReport ch1 = M2BJsonChapterSampler.sampleChapter("ch1", 200, 20261226L, 5);
        for (String pol : M2BJsonChapterSampler.POLICIES) {
            M2BJsonChapterSampler.PolicyResult pr = ch1.policies().get(pol);
            assertNotNull(pr, "Missing policy: " + pol);
            assertEquals(0, pr.invalidActions(), pol + " invalidActions");
            assertEquals(0, pr.undefinedEndings(), pol + " undefinedEndings");
            assertEquals(0, pr.softlocks(), pol + " softlocks");
            assertEquals(200, pr.goodCount() + pr.neutralCount() + pr.badCount(), pol + " sum");
        }

        // Verify deterministic multi-historical tie-break on ch1_04b_sivas_karsilama (raw #1 and #3 are both historical)
        ScenarioDefinition ch1Def = ScenarioRegistry.load("ch1");
        ScenarioEvent sivas = ch1Def.getEvents().stream()
                .filter(e -> "ch1_04b_sivas_karsilama".equals(e.getId()))
                .findFirst().orElseThrow();
        assertTrue(sivas.getChoices().get(0).isHistoricalChoice(), "raw #1 should be historical");
        assertTrue(sivas.getChoices().get(2).isHistoricalChoice(), "raw #3 should be historical");
        M2BJsonChapterSampler.PolicyResult hist = ch1.policies().get("historical_only");
        assertTrue(hist.multiHistoricalTurns() >= 200, "ch1_04b multi-historical should trigger every run");
        assertEquals(0, ch1.staticHistoricalAudit().eventsWithZeroHistorical(), "ch1 has 65/65 events with historicalChoice");
        assertEquals(0, hist.noHistoricalTurns(), "ch1 has zero turns without an unlocked historicalChoice under historical_only");

        // Static vs dynamic encounter denominator invariants
        M2BJsonChapterSampler.StaticHistoricalAudit st = ch1.staticHistoricalAudit();
        assertEquals(65, st.eventsTotal());
        assertEquals(st.eventsTotal(), st.eventsWithAtLeastOneHistorical() + st.eventsWithZeroHistorical());
        assertTrue(st.eventsWithMultiHistorical() >= 1);
        assertTrue(st.conditionalChoiceCount() > 0);

        M2BJsonChapterSampler.DynamicEncounterHistoricalAudit dy = ch1.dynamicEncounterAudit();
        assertTrue(dy.totalEncounters() > 0);
        assertTrue(dy.encountersWithUnlockedHistorical() <= dy.totalEncounters());
        assertTrue(dy.encountersGuiFirstVisibleIsHistorical() <= dy.encountersWithUnlockedHistorical());
        assertTrue(dy.encountersLockedSlot0ShiftedHistoricalToFirst() <= dy.encountersGuiFirstVisibleIsHistorical());
    }

    @Test
    void balancedVisibleIsolationAndScreenSignalAudit() {
        // 1. Exact KABUL.md §2 Step 3 example: treasury 6/30 (normal), unrest 4/20 (inverted) -> 0.80 - 0.20 = 0.60
        var sTreasury = new M2BVisibleSignalPolicy.VisibleStat("treasury", "Hazine", 6, 0, 30, false, true);
        var sUnrest = new M2BVisibleSignalPolicy.VisibleStat("unrest", "İç Huzursuzluk", 4, 0, 20, true, true);
        var cExample = new M2BVisibleSignalPolicy.VisibleChoice("ev#1", 1, "Demo", "ECONOMY", "", "treasury", "unrest");
        var cNeutral = new M2BVisibleSignalPolicy.VisibleChoice("ev#2", 2, "Wait", "", "", null, null);
        var surf = new M2BVisibleSignalPolicy.VisibleDecisionSurface("demo", "ev", List.of(sTreasury, sUnrest), List.of(cExample, cNeutral));

        M2BVisibleSignalPolicy.ChoiceScore scoreEx = M2BVisibleSignalPolicy.scoreChoice(surf, cExample);
        assertEquals(0.80, scoreEx.benefitWeight(), 1e-9);
        assertEquals(0.20, scoreEx.riskWeight(), 1e-9);
        assertEquals(0.60, scoreEx.score(), 1e-9);
        assertFalse(scoreEx.missingSignal());

        M2BVisibleSignalPolicy.ChoiceScore scoreNeutral = M2BVisibleSignalPolicy.scoreChoice(surf, cNeutral);
        assertEquals(0.0, scoreNeutral.score(), 1e-9);
        assertTrue(scoreNeutral.missingSignal());

        // 2. KABUL.md §2 Step 5 hidden-state isolation counter-example:
        // Two different ScenarioStates with different hidden flags/routes produce the exact same visible surface
        // and identical choice for the same tie-break seed.
        ScenarioDefinition ch1Def = ScenarioRegistry.load("ch1");
        ScenarioEvent firstEv = ch1Def.getEvents().get(0);
        ScenarioState stA = ScenarioState.baslat(ch1Def);
        stA.addFlag("hidden_secret_alpha");
        stA.setRoute("SADAKAT");
        ScenarioState stB = ScenarioState.baslat(ch1Def);
        stB.addFlag("hidden_secret_beta");
        stB.setRoute("DIPLOMASI");

        var surfA = M2BVisibleSignalPolicy.extractCurrentSurface("ch1", ch1Def, firstEv, stA, null);
        var surfB = M2BVisibleSignalPolicy.extractCurrentSurface("ch1", ch1Def, firstEv, stB, null);
        assertEquals(surfA, surfB, "Hidden flags/routes must NOT leak into visible surface");
        var traceA = M2BVisibleSignalPolicy.evaluate(surfA, 123456L);
        var traceB = M2BVisibleSignalPolicy.evaluate(surfB, 123456L);
        assertEquals(traceA.selectedChoiceId(), traceB.selectedChoiceId());
        assertFalse(traceA.missingSignal(), "M3 first event choices should carry visible signals");

        // 3. Post-M3 screen signal coverage across all 3 JSON chapters (< 5% missing, only pure epilogues empty)
        for (String chId : M2BJsonChapterSampler.JSON_CHAPTERS) {
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            var audit = M2BVisibleSignalPolicy.auditCurrentScreenSignals(chId, def);
            assertTrue(audit.choicesWithPrimaryBenefit() > 0, chId + " should expose primaryBenefitStat");
            assertTrue(audit.choicesWithPrimaryRisk() > 0, chId + " should expose primaryRiskStat");
            assertTrue(audit.missingSignalRatePct() < 5.0, chId + " missingSignalRatePct >= 5%: " + audit.missingSignalRatePct());
            assertEquals("OK", audit.status(), chId + " signal audit status");
        }
    }

    @Test
    void allEighteenJsonEndingsWalkedLegallyFromStart() {
        int totalVerified = 0;
        for (String chId : M2BJsonChapterSampler.JSON_CHAPTERS) {
            List<M2BEndingPathFinder.EndingEntry> entries = M2BEndingPathFinder.findJsonChapterEndings(chId, 20261226L);
            assertEquals(6, entries.size(), chId + " should have 6 endings");
            for (M2BEndingPathFinder.EndingEntry e : entries) {
                assertEquals("VERIFIED_LEGAL_PATH", e.status(),
                        chId + "/" + e.canonicalId() + " not verified legally: " + e.notes());
                assertEquals(1, e.hits());
                assertTrue(e.turns() > 0);
                assertFalse(e.choiceSequence().isEmpty());
                totalVerified++;
            }
        }
        assertEquals(18, totalVerified);
    }

    @Test
    void ch3CanonicalEndingsEarlyExitsAndTurn2Unreachability() {
        M2BEndingPathFinder.Full42InventoryReport r = M2BEndingPathFinder.findAll42(20261226L, 20, 400);
        assertEquals(42, r.totalCanonical());
        assertEquals(20, r.ch3M0RawTitlesCount());
        assertTrue(r.ch3TaxonomyNote().contains("17 canonical"));

        // Verify Turn 2 unreachability proof (padisah=20+2=22 > 8, subay=10-1=9 > 8, i=1<5 skips StatHesapla)
        var t2 = r.ch3Turn2Proof();
        assertEquals(20, t2.initialPadisah());
        assertEquals(22, t2.afterT1Padisah());
        assertEquals(9, t2.afterT1Subay());
        assertEquals(0, t2.worstCaseEventPadisahDelta());
        assertFalse(t2.callsStatHesaplaIfForced());
        assertTrue(t2.unreachableNormally());

        // All 17 canonical Ch3 endings should be verified legally (bounded live replays)
        List<M2BEndingPathFinder.EndingEntry> ch3 = r.endings42().stream()
                .filter(e -> "ch3".equals(e.chapterId())).toList();
        assertEquals(17, ch3.size());
        for (M2BEndingPathFinder.EndingEntry e : ch3) {
            assertEquals("VERIFIED_LEGAL_PATH", e.status(), "Ch3 ending missing: " + e.canonicalId() + " " + e.notes());
            assertTrue(e.hits() >= 0 && e.hits() <= e.trials(), "Ch3 honest hits range: " + e.canonicalId());
        }

        // All 5 early exit rows present (t02 mathematically unreachable; t23, t60_1, t60_2, t64 verified)
        assertEquals(5, r.ch3EarlyExits().size());
        for (M2BEndingPathFinder.Ch3EarlyExitEntry ex : r.ch3EarlyExits()) {
            if (ex.turn() == 2) {
                assertEquals("MATHEMATICALLY_UNREACHABLE", ex.status());
                assertFalse(ex.callsStatHesapla());
            } else {
                assertEquals("VERIFIED_LEGAL_PATH", ex.status(), ex.exitId() + " " + ex.proofNote());
                assertTrue(ex.callsStatHesapla());
            }
        }
    }

    @Test
    void ch5EndingPathsAndExhaustiveReachabilityBounds() {
        assertTrue(M2BEndingPathFinder.verifyCh5TransitionTableMatchesLive(),
                "Exact Ch5 transition table must match live Chapter5_01..17 classes on every choice.");

        M2BEndingPathFinder.Ch5AnalysisResult ch5 = M2BEndingPathFinder.runCh5AnalysisOnly(20261226L, 2000);
        assertEquals(3, ch5.trackBounds().size());
        assertEquals(7, ch5.reachability().size());

        // Assert invariants for the 4 baseline endings observed in M0 + exact verdict consistency for the 3 unobserved
        for (M2BEndingPathFinder.Ch5EndingReachability cr : ch5.reachability()) {
            if (!cr.reachableWithEventsEnvelope()) {
                assertFalse(cr.reachableNoEvents());
                assertFalse(cr.liveVerified());
                assertFalse(cr.blockingCondition().isBlank(), "Unreachable Ch5 ending must document blocker: " + cr.endingId());
            } else if (cr.reachableNoEvents()) {
                assertTrue(cr.liveVerified(), "No-event reachable Ch5 ending must verify live: " + cr.endingId());
            }
        }

        Map<String, M2BEndingPathFinder.Ch5TrackBounds> byTrack = Map.of(
                "1", ch5.trackBounds().get(0),
                "2", ch5.trackBounds().get(1),
                "3", ch5.trackBounds().get(2)
        );
        // Track 1 bolgeHakimiyeti is strictly 30 (20 + 10)
        assertEquals(30, byTrack.get("1").minStatsNoEvents().get("bolgeHakimiyeti"));
        assertEquals(30, byTrack.get("1").maxStatsNoEvents().get("bolgeHakimiyeti"));
    }

    @Test
    void ch2FourContradictionPairsRecallAudit() {
        M2BCh2RecallAudit.AuditReport report = M2BCh2RecallAudit.runAudit();
        assertEquals(4, report.totalPairs());
        assertEquals(4, report.defectPresentCount() + report.fixedCleanCount());

        // Right recalls MUST always trigger the expected flag/dialogue; clean controls (where defined) MUST stay clean.
        for (M2BCh2RecallAudit.PairAudit p : report.pairs()) {
            assertTrue(p.rightRecall().flagPresent(), p.pairId() + " right recall should set " + p.flagName());
            assertTrue(p.rightRecall().dialogueSnippetMatched(), p.pairId() + " right recall should match dialogue");
            if (p.cleanControl() != null) {
                assertFalse(p.cleanControl().flagPresent(), p.pairId() + " clean control should NOT set " + p.flagName());
                assertFalse(p.cleanControl().dialogueSnippetMatched(), p.pairId() + " clean control should NOT match dialogue");
                if (!p.cleanControl().targetChoiceId().isBlank()) {
                    assertFalse(p.cleanControl().targetChoiceUnlocked(), p.pairId() + " clean control choice should stay locked");
                }
            }
            // Detector sensitivity: status must strictly agree with wrong-recall probe result.
            boolean wrongTriggered = p.wrongRecall().flagPresent() || p.wrongRecall().dialogueSnippetMatched();
            assertEquals(wrongTriggered ? "DEFECT_PRESENT" : "FIXED_CLEAN", p.status(), p.pairId() + " status consistency");
        }

        // Gated behind -Dvatan.m3.strictRecall=true so M2 documents defects honestly without freezing bugs.
        M2BCh2RecallAudit.assertZeroCh2Contradictions(report);
    }
}
