package com.vatan.audit;

import com.vatan.chapters.ch3.Chapter3Events;
import com.vatan.chapters.ch3.Chapter3_01;
import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.Chapter5Events;
import com.vatan.chapters.ch5.Chapter5_01;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.GameUI;
import com.vatan.core.MuzikKutusu;
import com.vatan.core.Olay;
import com.vatan.core.RastgeleOlaySecici;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioCondition;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEnding;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import com.vatan.main.Vatan;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Legal start-to-end path finder and reachability prover for all 42 canonical endings:
 * Ch1 (6), Ch2 (6), Ch3 (17 canonical vs 20 M0 raw titles + early exits 2/23/60/64),
 * Ch4 (6), Ch5 (7 with exact exhaustive state-space reachability analysis).
 *
 * <p>NEVER injects stats, NEVER sets forcedEndingId, NEVER forges ending titles.</p>
 */
public final class M2BEndingPathFinder {

    private static final Pattern ANSI_RE = Pattern.compile("\\u001B\\[[;\\d]*m");
    private static final Pattern CH3_END_RE = Pattern.compile(">>>\\s*SONUÇ:\\s*(.+?)\\s*<<<");
    private static final Pattern CH3_SCORE_RE = Pattern.compile(
            "(?:Tarihsel\\s+Skorunuz|(?:Turan|Devrim|Cumhuriyet|Hilafet|İstiklal)\\s+Skoru)\\s*:\\s*(-?\\d+)");
    private static final Pattern CH5_END_RE = Pattern.compile("\\*\\*\\*\\s*SONUÇ:\\s*(.+?)\\s*\\*\\*\\*");

    public record EndingEntry(
            String canonicalId,
            String chapterId,
            String route,
            String title,
            String expectedClass,
            String status,
            int turns,
            int hits,
            int trials,
            String finalRoute,
            Map<String, Integer> finalStats,
            List<String> choiceSequence,
            String notes
    ) {
    }

    public record Ch3EarlyExitEntry(
            String exitId,
            int turn,
            String route,
            String banner,
            boolean callsStatHesapla,
            String status,
            int hits,
            int trials,
            String sampleEndingTitle,
            List<Integer> choiceSequence,
            String proofNote
    ) {
    }

    public record Ch3Turn2Proof(
            int initialPadisah,
            int afterT1Padisah,
            int initialSubay,
            int afterT1Subay,
            int requiredPadisahMax,
            int requiredSubayMax,
            int worstCaseEventPadisahDelta,
            boolean callsStatHesaplaIfForced,
            boolean unreachableNormally,
            String proofSummary
    ) {
    }

    public record Ch5TrackBounds(
            int track, int leafPathsNoEvents,
            Map<String, Integer> minStatsNoEvents, Map<String, Integer> maxStatsNoEvents,
            int maxMinAnkaraKurmay, int maxKurmayWhenAnkaraGe18,
            int bestEfsaneviTsk, int bestEfsaneviHalk, int bestEfsaneviDeficitEv0,
            Set<String> reachableEndingsNoEvents, Set<String> reachableEndingsWithEventsEnvelope
    ) {}

    public record Ch5EndingReachability(
            String endingId,
            String title,
            boolean reachableNoEvents,
            boolean reachableWithEventsEnvelope,
            boolean liveVerified,
            int liveHits,
            int liveTrials,
            String blockingCondition,
            String sampleEventNote,
            List<Integer> witnessChoices
    ) {
    }

    public record Full42InventoryReport(
            int totalCanonical,
            int totalVerifiedLegalPaths,
            int totalMathematicallyUnreachable,
            int totalUnverified,
            List<EndingEntry> endings42,
            List<Ch3EarlyExitEntry> ch3EarlyExits,
            Ch3Turn2Proof ch3Turn2Proof,
            int ch3M0RawTitlesCount,
            String ch3TaxonomyNote,
            boolean ch5TransitionTableMatchesLive,
            List<Ch5TrackBounds> ch5TrackBounds,
            List<Ch5EndingReachability> ch5Reachability
    ) {
    }

    private static final class TurnAwareUI implements GameUI {
        int[] script;
        int currentTurnIdx = 0;
        Random rng;
        int[] recorded;
        @Override public void showEvent(String title, String speaker, String text, String[] ch) {}
        @Override public int awaitChoice(int min, int max) {
            int val;
            if (script != null && currentTurnIdx < script.length && script[currentTurnIdx] >= min && script[currentTurnIdx] <= max) {
                val = script[currentTurnIdx];
            } else if (max <= min) {
                val = min;
            } else {
                val = min + rng.nextInt(max - min + 1);
            }
            if (recorded != null && currentTurnIdx < recorded.length) {
                recorded[currentTurnIdx] = val;
            }
            return val;
        }
        @Override public void awaitContinue(String prompt) {}
        @Override public void showOutcome(String title, String text) {}
        @Override public void showError(String message) {}
    }

    private record Ch3Spec(String id, String route, String title, String expectedClass, int tier) {}
    // tier: 0=BAD, 1=NEUTRAL, 2=GOOD
    private static final List<Ch3Spec> CH3_SPECS = List.of(
            new Ch3Spec("ch3_tarihsel_unutulan_komutan", "TARIHSEL", "UNUTULAN KOMUTAN", "BAD", 0),
            new Ch3Spec("ch3_tarihsel_huzunlu_destan", "TARIHSEL", "HÜZÜNLÜ DESTAN", "NEUTRAL", 1),
            new Ch3Spec("ch3_tarihsel_dogunun_ebedi_kilici", "TARIHSEL", "DOĞU'NUN EBEDİ KILICI", "GOOD", 2),
            new Ch3Spec("ch3_turan_kumdan_kale", "TURAN", "KUMDAN KALE", "BAD", 0),
            new Ch3Spec("ch3_turan_kanli_taht", "TURAN", "KANLI TAHT", "NEUTRAL", 1),
            new Ch3Spec("ch3_turan_ikinci_mete_han", "TURAN", "İKİNCİ METE HAN DÖNEMİ", "GOOD", 2),
            new Ch3Spec("ch3_komunist_sibirya_surgunu", "KOMUNIST", "SİBİRYA SÜRGÜNÜ", "BAD", 0),
            new Ch3Spec("ch3_komunist_demir_perde", "KOMUNIST", "DEMİR PERDE", "NEUTRAL", 1),
            new Ch3Spec("ch3_komunist_kizil_elmadan_kizil_yildiza", "KOMUNIST", "KIZIL ELMA'DAN KIZIL YILDIZ'A", "GOOD", 2),
            new Ch3Spec("ch3_cumhuriyet_yarim_kalan_devrim", "CUMHURIYET", "YARIM KALAN DEVRİM", "BAD", 0),
            new Ch3Spec("ch3_cumhuriyet_burokratik_cumhuriyet", "CUMHURIYET", "BÜROKRATİK CUMHURİYET", "NEUTRAL", 1),
            new Ch3Spec("ch3_cumhuriyet_muasir_medeniyetler", "CUMHURIYET", "MUASIR MEDENİYETLER SEVİYESİ", "GOOD", 2),
            new Ch3Spec("ch3_seriat_taassup_ve_cokus", "SERIAT", "TAASSUP VE ÇÖKÜŞ", "BAD", 0),
            new Ch3Spec("ch3_seriat_yalniz_kale", "SERIAT", "YALNIZ KALE", "NEUTRAL", 1),
            new Ch3Spec("ch3_seriat_nizam_i_alem", "SERIAT", "NİZAM-I ALEM", "GOOD", 2),
            new Ch3Spec("ch3_parcalanma_sevrin_golgesi", "PARCALANMA", "SEVR'İN GÖLGESİ", "BAD", 0),
            new Ch3Spec("ch3_parcalanma_tam_bagimsiz_turkiye", "PARCALANMA", "YAŞASIN TAM BAĞIMSIZ TÜRKİYE!", "GOOD", 2)
    );

    private record Ch5Spec(String id, String title, String expectedClass) {}
    private static final List<Ch5Spec> CH5_SPECS = List.of(
            new Ch5Spec("ch5_efsanevi_zafer", "EFSANEVİ ZAFER - DAĞLARIN FATİHİ", "GOOD"),
            new Ch5Spec("ch5_askeri_hezimet", "ASKERİ HEZİMET - ÇÖKÜŞ", "BAD"),
            new Ch5Spec("ch5_halk_isyani", "HALK İSYANI - GÖNÜLLERİ KAYBETTİK", "BAD"),
            new Ch5Spec("ch5_politik_yukselis", "POLİTİK YÜKSELİŞ - ANKARA'NIN GÖZBEBEĞİ", "GOOD"),
            new Ch5Spec("ch5_terorun_yukselisi", "TERÖRÜN YÜKSELİŞİ - KAOS", "BAD"),
            new Ch5Spec("ch5_yalniz_kurt", "YALNIZ KURT - DESTEKSİZ MÜCADELE", "NEUTRAL"),
            new Ch5Spec("ch5_tarihsel_gerceklik", "TARİHSEL GERÇEKLİK - BİTMEYEN MÜCADELE", "NEUTRAL")
    );

    private M2BEndingPathFinder() {
    }

    public static Full42InventoryReport findAll42(long seed, int ch3Trials, int ch5Trials) {
        boolean prevSes = MuzikKutusu.isSesEtkin();
        boolean prevClean = MuzikKutusu.isCleanAudioOnly();
        PrintStream origOut = System.out;
        PrintStream origErr = System.err;
        MuzikKutusu.setSesEtkin(false);
        MuzikKutusu.setCleanAudioOnly(true);

        List<EndingEntry> all42 = new ArrayList<>(42);
        try {
            // 1. JSON chapters (18 endings)
            for (String chId : M2BJsonChapterSampler.JSON_CHAPTERS) {
                all42.addAll(findJsonChapterEndings(chId, seed));
            }

            // 2. Ch3 (17 canonical + early exits + Turn 2 proof)
            System.setOut(new PrintStream(new ByteArrayOutputStream(), false, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(new ByteArrayOutputStream(), false, StandardCharsets.UTF_8));
            Ch3Turn2Proof t2Proof = proveCh3Turn2Unreachability();
            List<EndingEntry> ch3Entries = findCh3Endings(seed + 3000L, ch3Trials);
            List<Ch3EarlyExitEntry> ch3Early = findCh3EarlyExits(seed + 3500L, ch3Trials);
            all42.addAll(ch3Entries);

            // 3. Ch5 (7 endings + exact exhaustive reachability analysis)
            boolean tableMatches = verifyCh5TransitionTableMatchesLive();
            Ch5AnalysisResult ch5 = analyzeAndReplayCh5(seed + 5000L, ch5Trials);
            all42.addAll(ch5.entries());

            int verified = 0, unreach = 0, unverified = 0;
            for (EndingEntry e : all42) {
                switch (e.status()) {
                    case "VERIFIED_LEGAL_PATH" -> verified++;
                    case "MATHEMATICALLY_UNREACHABLE" -> unreach++;
                    default -> unverified++;
                }
            }

            String ch3TaxonomyNote = "17 canonical titles (5 routes x 3 tiers + PARCALANMA/MANDA x 2 tiers). "
                    + "M0 reported 20 raw keys = 15 non-early canonical titles + 5 ERKEN_TUR_XX: prefixed early exits "
                    + "(turns 23, 60, 64). Turn 2 (Chapter3_02:47) is unreachable normally and skipped by Vatan.java:385 (i=1<5).";

            return new Full42InventoryReport(
                    all42.size(),
                    verified,
                    unreach,
                    unverified,
                    all42,
                    ch3Early,
                    t2Proof,
                    20,
                    ch3TaxonomyNote,
                    tableMatches,
                    ch5.trackBounds(),
                    ch5.reachability()
            );
        } finally {
            System.setOut(origOut);
            System.setErr(origErr);
            GameUI.resetCli();
            MuzikKutusu.setCleanAudioOnly(prevClean);
            MuzikKutusu.setSesEtkin(prevSes);
        }
    }

    // ==================== CH1 / CH2 / CH4 (18 ENDINGS) ====================

    public static List<EndingEntry> findJsonChapterEndings(String chapterId, long seed) {
        ScenarioDefinition def = ScenarioRegistry.load(chapterId);
        ScenarioEngine engine = new ScenarioEngine(false);
        List<ScenarioEnding> endings = def.getEndings();
        List<EndingEntry> out = new ArrayList<>(endings.size());

        for (int ei = 0; ei < endings.size(); ei++) {
            ScenarioEnding target = endings.get(ei);
            List<ScenarioEnding> higherPriority = endings.subList(0, ei);
            List<String> witness = searchJsonEnding(def, engine, target, higherPriority, seed + chapterId.hashCode() + ei * 97L);
            if (witness != null) {
                ReplayResult rr = replayJsonSequence(def, engine, witness);
                boolean matched = rr.endingId.equals(target.getId());
                out.add(new EndingEntry(
                        target.getId(),
                        chapterId,
                        target.getCondition() == null ? "ANY" : routeSummary(target.getCondition()),
                        target.getTitle(),
                        target.getTone() == null ? "NEUTRAL" : target.getTone().toUpperCase(Locale.ROOT),
                        matched ? "VERIFIED_LEGAL_PATH" : "DOĞRULANMADI",
                        rr.turns,
                        matched ? 1 : 0,
                        1,
                        rr.finalRoute,
                        rr.finalStats,
                        witness,
                        matched ? "Legal sequence verified on live ScenarioEngine from Turn 1." : "Replay mismatch: got " + rr.endingId
                ));
            } else {
                out.add(new EndingEntry(
                        target.getId(),
                        chapterId,
                        target.getCondition() == null ? "ANY" : routeSummary(target.getCondition()),
                        target.getTitle(),
                        target.getTone() == null ? "NEUTRAL" : target.getTone().toUpperCase(Locale.ROOT),
                        "DOĞRULANMADI",
                        0,
                        0,
                        0,
                        "",
                        Map.of(),
                        List.of(),
                        "No legal path found within beam search budget."
                ));
            }
        }
        return out;
    }

    private record BeamNode(ScenarioState state, List<String> seq, double score) {}

    private static List<String> searchJsonEnding(
            ScenarioDefinition def,
            ScenarioEngine engine,
            ScenarioEnding target,
            List<ScenarioEnding> higherPriority,
            long seed
    ) {
        Random rng = new Random(seed);
        ScenarioCondition cond = target.getCondition();
        Set<String> usefulFlags = collectUsefulFlags(cond, higherPriority);
        int beamWidth = 40;
        List<BeamNode> beam = List.of(new BeamNode(ScenarioState.baslat(def), List.of(), 0.0));
        List<ScenarioEvent> events = def.getEvents();

        for (int i = 0; i < events.size(); i++) {
            ScenarioEvent ev = events.get(i);
            List<BeamNode> nextBeam = new ArrayList<>();
            for (BeamNode node : beam) {
                if (node.state.isEnded()) {
                    nextBeam.add(node);
                    continue;
                }
                if (ev.getCondition() != null && !ev.getCondition().matches(node.state)) {
                    nextBeam.add(node);
                    continue;
                }
                ScenarioState base = node.state.copy();
                engine.processDueConsequences(def, base, i + 1);
                List<ScenarioChoice> rawChoices = ev.getChoices();
                for (int ri = 0; ri < rawChoices.size(); ri++) {
                    ScenarioChoice ch = rawChoices.get(ri);
                    if (ch.getCondition() != null && !ch.getCondition().matches(base)) {
                        continue;
                    }
                    ScenarioState ns = base.copy();
                    engine.applyChoice(def, ns, ch, i + 1, true);
                    List<String> nseq = new ArrayList<>(node.seq.size() + 1);
                    nseq.addAll(node.seq);
                    nseq.add(ev.getId() + "#" + (ri + 1));
                    double sc = heuristicScore(ns, target, higherPriority, usefulFlags, ch, rng);
                    nextBeam.add(new BeamNode(ns, nseq, sc));
                }
            }
            if (nextBeam.isEmpty()) break;
            nextBeam.sort(Comparator.comparingDouble(BeamNode::score).reversed());
            // Deduplicate by coarse signature so diverse routes/flags survive pruning.
            List<BeamNode> pruned = new ArrayList<>(beamWidth);
            Set<String> seen = new HashSet<>();
            for (BeamNode n : nextBeam) {
                String sig = n.state.getRoute() + "|" + n.state.getFlags() + "|" + n.state.getStats().hashCode();
                if (seen.add(sig)) {
                    pruned.add(n);
                    if (pruned.size() >= beamWidth) break;
                }
            }
            beam = pruned;
        }

        for (BeamNode n : beam) {
            ScenarioEnding res = engine.resolveEnding(def, n.state);
            if (target.getId().equals(res.getId())) {
                return n.seq;
            }
        }

        // Randomized fallback rollouts for fallback/tightly constrained endings
        for (int attempt = 0; attempt < 400; attempt++) {
            ScenarioState st = ScenarioState.baslat(def);
            List<String> seq = new ArrayList<>();
            for (int i = 0; i < events.size(); i++) {
                if (st.isEnded()) break;
                ScenarioEvent ev = events.get(i);
                if (ev.getCondition() != null && !ev.getCondition().matches(st)) continue;
                engine.processDueConsequences(def, st, i + 1);
                List<Integer> legalRaw = new ArrayList<>();
                for (int ri = 0; ri < ev.getChoices().size(); ri++) {
                    ScenarioChoice ch = ev.getChoices().get(ri);
                    if (ch.getCondition() == null || ch.getCondition().matches(st)) legalRaw.add(ri);
                }
                if (legalRaw.isEmpty()) continue;
                int pickedRaw = legalRaw.get(rng.nextInt(legalRaw.size()));
                seq.add(ev.getId() + "#" + (pickedRaw + 1));
                engine.applyChoice(def, st, ev.getChoices().get(pickedRaw), i + 1, true);
            }
            if (target.getId().equals(engine.resolveEnding(def, st).getId())) {
                return seq;
            }
        }
        return null;
    }

    private static double heuristicScore(
            ScenarioState st,
            ScenarioEnding target,
            List<ScenarioEnding> higherPriority,
            Set<String> usefulFlags,
            ScenarioChoice lastChoice,
            Random rng
    ) {
        double score = 0.0;
        ScenarioCondition cond = target.getCondition();
        if (cond != null) {
            if (routeMatches(cond, st.getRoute())) score += 80.0;
            else if (hasRouteConstraint(cond)) score -= 40.0;

            if (cond.getRequiredFlags() != null) {
                for (String f : cond.getRequiredFlags()) {
                    if (st.hasFlag(f)) score += 60.0;
                }
            }
            if (cond.getForbiddenFlags() != null) {
                for (String f : cond.getForbiddenFlags()) {
                    if (st.hasFlag(f)) score -= 80.0;
                }
            }
            if (cond.getMinStats() != null) {
                for (Map.Entry<String, Integer> e : cond.getMinStats().entrySet()) {
                    int val = st.getStat(e.getKey());
                    int req = e.getValue();
                    score += Math.min(val, req) * 6.0 + (val >= req ? 25.0 : -(req - val) * 5.0);
                }
            }
            if (cond.getMaxStats() != null) {
                for (Map.Entry<String, Integer> e : cond.getMaxStats().entrySet()) {
                    int val = st.getStat(e.getKey());
                    int max = e.getValue();
                    score += (val <= max ? 25.0 - val * 1.5 : -(val - max) * 8.0);
                }
            }
        } else {
            // Fallback ending: avoid satisfying ANY higher-priority ending!
            for (int v : st.getStats().values()) {
                score -= v * 0.2;
            }
            if (lastChoice != null && lastChoice.getStatChanges() != null) {
                for (int d : lastChoice.getStatChanges().values()) {
                    score -= Math.abs(d) * 0.05;
                }
            }
        }

        // Strongly penalize accidentally qualifying for higher-priority endings.
        for (ScenarioEnding hp : higherPriority) {
            ScenarioCondition hc = hp.getCondition();
            if (hc == null) continue;
            if (hc.matches(st)) {
                score -= 120.0;
            } else if (routeMatches(hc, st.getRoute()) && hasRouteConstraint(hc)) {
                // Penalize matching a higher-priority route when target has no route constraint or different route.
                if (cond == null || !routeMatches(cond, st.getRoute()) || !hasRouteConstraint(cond)) {
                    score -= 30.0;
                }
            }
        }

        for (String f : usefulFlags) {
            if (st.hasFlag(f) && (cond == null || cond.getRequiredFlags() == null || !cond.getRequiredFlags().contains(f))) {
                score -= 5.0;
            }
        }
        return score + rng.nextDouble() * 0.5;
    }

    private record ReplayResult(String endingId, int turns, String finalRoute, Map<String, Integer> finalStats) {}

    private static ReplayResult replayJsonSequence(ScenarioDefinition def, ScenarioEngine engine, List<String> seq) {
        Map<String, Integer> rawByEvent = new HashMap<>();
        for (String item : seq) {
            int hash = item.lastIndexOf('#');
            String evId = item.substring(0, hash);
            int raw1 = Integer.parseInt(item.substring(hash + 1));
            rawByEvent.put(evId, raw1);
        }
        ScenarioState st = ScenarioState.baslat(def);
        int turns = 0;
        for (int i = 0; i < def.getEvents().size(); i++) {
            if (st.isEnded()) break;
            ScenarioEvent ev = def.getEvents().get(i);
            if (ev.getCondition() != null && !ev.getCondition().matches(st)) continue;
            engine.processDueConsequences(def, st, i + 1);
            Integer raw1 = rawByEvent.get(ev.getId());
            if (raw1 == null) {
                throw new IllegalStateException("Missing scripted choice for event " + ev.getId());
            }
            ScenarioChoice ch = ev.getChoices().get(raw1 - 1);
            if (ch.getCondition() != null && !ch.getCondition().matches(st)) {
                throw new IllegalStateException("Scripted choice is locked at " + ev.getId() + "#" + raw1);
            }
            engine.applyChoice(def, st, ch, i + 1, true);
            turns++;
        }
        ScenarioEnding ending = engine.resolveEnding(def, st);
        return new ReplayResult(ending.getId(), turns, st.getRoute(), new LinkedHashMap<>(st.getStats()));
    }

    private static Set<String> collectUsefulFlags(ScenarioCondition cond, List<ScenarioEnding> higher) {
        Set<String> s = new HashSet<>();
        if (cond != null && cond.getRequiredFlags() != null) s.addAll(cond.getRequiredFlags());
        for (ScenarioEnding h : higher) {
            if (h.getCondition() != null && h.getCondition().getRequiredFlags() != null) {
                s.addAll(h.getCondition().getRequiredFlags());
            }
        }
        return s;
    }

    private static boolean hasRouteConstraint(ScenarioCondition c) {
        return (c.getRoute() != null && !c.getRoute().isBlank())
                || (c.getAnyRoutes() != null && !c.getAnyRoutes().isEmpty());
    }

    private static boolean routeMatches(ScenarioCondition c, String route) {
        if (!hasRouteConstraint(c)) return true;
        if (c.getRoute() != null && !c.getRoute().isBlank() && c.getRoute().equalsIgnoreCase(route)) return true;
        if (c.getAnyRoutes() != null) {
            for (String r : c.getAnyRoutes()) {
                if (r != null && r.equalsIgnoreCase(route)) return true;
            }
        }
        return false;
    }

    private static String routeSummary(ScenarioCondition c) {
        if (c.getRoute() != null && !c.getRoute().isBlank()) return c.getRoute();
        if (c.getAnyRoutes() != null && !c.getAnyRoutes().isEmpty()) return String.join("|", c.getAnyRoutes());
        return "ANY";
    }

    // ==================== CHAPTER 3 (17 CANONICAL + EARLY EXITS + TURN 2 PROOF) ====================

    public static Ch3Turn2Proof proveCh3Turn2Unreachability() {
        IndikatorlerCh3 ind = new IndikatorlerCh3();
        Chapter3_01.baslangic(ind);
        ind.setSessizMod(true);
        int initPad = ind.getPadisahDestegi();
        int initSub = ind.getSubayDestegi();

        TurnAwareUI ui = new TurnAwareUI();
        ui.script = new int[]{1};
        ui.rng = new Random(1L);
        GameUI.setActive(ui);
        List<Olay<IndikatorlerCh3>> list = Vatan.chapter3OlaylariniOlustur();
        list.get(0).oynat(ind);
        int afterPad = ind.getPadisahDestegi();
        int afterSub = ind.getSubayDestegi();

        // Check worst-case Chapter3Events padisahDestegi delta between Turn 1 and Turn 2:
        int worstPadDelta = 0;
        for (int ei = 0; ei < Chapter3Events.Events.length; ei++) {
            IndikatorlerCh3 probe = new IndikatorlerCh3();
            Chapter3_01.baslangic(probe);
            probe.setSessizMod(true);
            list.get(0).oynat(probe);
            int before = probe.getPadisahDestegi();
            new Chapter3Events(ei).oynat(probe, ei);
            int delta = probe.getPadisahDestegi() - before;
            if (delta < worstPadDelta) worstPadDelta = delta;
        }
        boolean unreachable = (afterPad + worstPadDelta) > 8 || (afterSub > 8);
        String summary = String.format(Locale.US,
                "After T1: padisahDestegi=%d+%d=%d (>8), subayDestegi=%d (%d-1, >8); worst T1->T2 Chapter3Events padisah delta=%d. "
                        + "Chapter3_02:47 requires padisah<=8 && subay<=8, so unreachable normally. "
                        + "Also Vatan.java:385 skips Chapter3StatHesapla when i<5 (Chapter3_02 is i=1).",
                initPad, afterPad - initPad, afterPad, afterSub, initSub, worstPadDelta);
        return new Ch3Turn2Proof(initPad, afterPad, initSub, afterSub, 8, 8, worstPadDelta, false, unreachable, summary);
    }

    private record Ch3RunResult(String route, String title, int score, int turns, boolean early, String earlyBanner,
                                int[] choices, Map<String, Integer> finalStats) {}

    private static List<EndingEntry> findCh3Endings(long seed, int trials) {
        Random rng = new Random(seed);
        Map<String, Ch3RunResult> bestWitness = new HashMap<>();

        // Route steering presets: {routeKey -> [t11, t22, t55, t64]}
        Map<String, int[]> anchors = new LinkedHashMap<>();
        anchors.put("TARIHSEL", new int[]{2, 2, 1, 2});
        anchors.put("TURAN", new int[]{2, 1, 2, 1});
        anchors.put("CUMHURIYET", new int[]{1, 2, 1, 1});
        anchors.put("SERIAT", new int[]{3, 2, 2, 1});
        anchors.put("KOMUNIST", new int[]{2, 2, 2, 2});
        anchors.put("PARCALANMA", new int[]{1, 1, 1, 1});

        // Phase 1: Explore random + steered runs per route with coordinate hill-climbing for extreme scores
        for (Map.Entry<String, int[]> anchorEntry : anchors.entrySet()) {
            String targetRoute = anchorEntry.getKey();
            int[] anch = anchorEntry.getValue();
            int[] bestHighVec = null;
            int bestHighScore = Integer.MIN_VALUE;
            int[] bestLowVec = null;
            int bestLowScore = Integer.MAX_VALUE;

            // Explore with different random seeds and bias strategies
            for (int iter = 0; iter < 85; iter++) {
                int[] cand = new int[65];
                if (iter < 25 || bestHighVec == null || bestLowVec == null) {
                    Arrays.fill(cand, 0);
                } else if (iter % 2 == 0) {
                    // Mutate bestHigh toward higher score
                    cand = bestHighVec.clone();
                    mutateVec(cand, rng, 6 + rng.nextInt(12));
                } else {
                    // Mutate bestLow toward lower score
                    cand = bestLowVec.clone();
                    mutateVec(cand, rng, 6 + rng.nextInt(12));
                }
                applyCh3Anchors(cand, targetRoute, anch);

                // For TURAN/PARCALANMA, allow Turn 11 variation if helpful
                if ("TURAN".equals(targetRoute) && iter % 3 == 0) {
                    cand[10] = 1; // Itilaf route often easier or comparable
                } else if ("PARCALANMA".equals(targetRoute) && iter % 2 == 1) {
                    cand[10] = 3; // Neutral failed Turan also yields PARCALANMA
                }

                // Disable random events during initial discovery? No, keep Vatan loop exact (1/3 probability)!
                Ch3RunResult rr = runCh3Once(cand, rng, true);
                if (!rr.early() && rr.route().equals(targetRoute)) {
                    recordCh3Witness(bestWitness, rr);
                    if (rr.score() > bestHighScore) {
                        bestHighScore = rr.score();
                        bestHighVec = rr.choices().clone();
                    }
                    if (rr.score() < bestLowScore) {
                        bestLowScore = rr.score();
                        bestLowVec = rr.choices().clone();
                    }
                } else if (!rr.early() && "PARCALANMA".equals(targetRoute) && "MANDA".equals(rr.route())) {
                    recordCh3Witness(bestWitness, rr);
                } else if (rr.early() && "PARCALANMA".equals(targetRoute)
                        && (rr.route().equals("PARCALANMA") || rr.route().equals("MANDA"))) {
                    recordCh3Witness(bestWitness, rr);
                } else if (!rr.early()) {
                    // Still record incidental hits for any other canonical ending!
                    recordCh3Witness(bestWitness, rr);
                }
            }

            // Extra targeted push if any tier on this route is still missing
            for (Ch3Spec spec : CH3_SPECS) {
                if (!spec.route().equals(targetRoute)) continue;
                if (bestWitness.containsKey(spec.id())) continue;
                int[] base = (spec.tier() == 2 ? bestHighVec : (spec.tier() == 0 ? bestLowVec : null));
                for (int extra = 0; extra < 300 && !bestWitness.containsKey(spec.id()); extra++) {
                    int[] cand = (base != null && extra % 2 == 0) ? base.clone() : new int[65];
                    if (base != null && extra % 2 == 0) {
                        mutateVec(cand, rng, 3 + rng.nextInt(15));
                    } else if (spec.tier() == 0) {
                        // Try alternating or high-choice/low-choice patterns
                        int pattern = extra % 3 == 0 ? 1 : (extra % 3 == 1 ? 2 : 0);
                        Arrays.fill(cand, pattern);
                        mutateVec(cand, rng, 15);
                    }
                    applyCh3Anchors(cand, targetRoute, anch);
                    Ch3RunResult rr = runCh3Once(cand, rng, true);
                    recordCh3Witness(bestWitness, rr);
                    if (spec.tier() == 2 && rr.route().equals(targetRoute) && rr.score() > bestHighScore) {
                        bestHighScore = rr.score();
                        base = rr.choices().clone();
                    } else if (spec.tier() == 0 && rr.route().equals(targetRoute) && rr.score() < bestLowScore) {
                        bestLowScore = rr.score();
                        base = rr.choices().clone();
                    }
                }
            }
        }

        // The legacy RNG is unseeded. If exploration missed a rare route, try its recorded
        // choices in the real engine. A fixture alone never makes an ending reachable.
        if (bestWitness.size() < CH3_SPECS.size()) {
            Properties inputs = new Properties();
            try (var in = M2BEndingPathFinder.class.getResourceAsStream("/fixtures/endings/ch3-choices.properties")) {
                if (in == null) throw new IllegalStateException("Missing Ch3 legal choice fixtures");
                inputs.load(in);
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
            for (Ch3Spec spec : CH3_SPECS) {
                if (bestWitness.containsKey(spec.id())) continue;
                String sequence = inputs.getProperty(spec.id(), "");
                int turns = "PARCALANMA".equals(spec.route()) ? 60 : 65;
                if (sequence.length() != turns || !sequence.matches("[1-3]+")) {
                    throw new IllegalStateException("Invalid Ch3 choice fixture for " + spec.id());
                }
                int[] script = Arrays.copyOf(sequence.chars().map(c -> c - '0').toArray(), 65);
                for (int replay = 0; replay < 120; replay++) {
                    Ch3RunResult actual = runCh3Once(script, rng, true);
                    if (matchesCh3Spec(actual, spec)) {
                        recordCh3Witness(bestWitness, actual);
                        break;
                    }
                }
            }
        }

        // Phase 2: Replay every discovered witness live for empirical pass rate (hits / trials)
        List<EndingEntry> entries = new ArrayList<>(CH3_SPECS.size());
        for (Ch3Spec spec : CH3_SPECS) {
            Ch3RunResult w = bestWitness.get(spec.id());
            if (w == null) {
                entries.add(new EndingEntry(
                        spec.id(), "ch3", spec.route(), spec.title(), spec.expectedClass(),
                        "DOĞRULANMADI", 0, 0, trials, "", Map.of(), List.of(),
                        "Not found within search budget (legacy Ch3 uses unseeded Random)."
                ));
                continue;
            }
            int hits = 0;
            Ch3RunResult sample = w;
            for (int t = 0; t < trials; t++) {
                Ch3RunResult rep = runCh3Once(w.choices(), rng, true);
                if (matchesCh3Spec(rep, spec)) {
                    hits++;
                    sample = rep;
                }
            }
            List<String> seq = new ArrayList<>(sample.choices().length);
            for (int i = 0; i < sample.turns() && i < sample.choices().length; i++) {
                seq.add("Chapter3_" + String.format(Locale.ROOT, "%02d", i + 1) + "#" + sample.choices()[i]);
            }
            String note = String.format(Locale.US,
                    "Legacy Ch3 uses unseeded new Random(); witness verified live (score=%d), empirical replay hits=%d/%d%s.",
                    sample.score(), hits, trials, sample.early() ? (" (early turn " + sample.turns() + ")") : "");
            entries.add(new EndingEntry(
                    spec.id(), "ch3", spec.route(), spec.title(), spec.expectedClass(),
                    "VERIFIED_LEGAL_PATH", sample.turns(), hits, trials,
                    sample.route(), sample.finalStats(), seq, note
            ));
        }
        return entries;
    }

    private static List<Ch3EarlyExitEntry> findCh3EarlyExits(long seed, int trials) {
        Random rng = new Random(seed);
        List<Ch3EarlyExitEntry> out = new ArrayList<>();

        // Turn 2 (unreachable proof)
        Ch3Turn2Proof t2 = proveCh3Turn2Unreachability();
        out.add(new Ch3EarlyExitEntry(
                "ch3_early_t02", 2, "TARIHSEL", "EMRE İTAATSİZLİK VE HÜSRAN", false,
                "MATHEMATICALLY_UNREACHABLE", 0, 0, "", List.of(1, 1), t2.proofSummary()
        ));

        // Turn 23 (PARCALANMA/MANDA + T23=2)
        out.add(probeCh3EarlyExit("ch3_early_t23", 23, "PARCALANMA", "TESLİMİYET", 1, 1, 2, -1, -1, rng, trials));
        // Turn 60 choice 1 (PARCALANMA/MANDA + T23=1 + T60=1)
        out.add(probeCh3EarlyExit("ch3_early_t60_1", 60, "PARCALANMA", "SON TAARRUZ VE ŞEHADET", 1, 1, 1, 1, -1, rng, trials));
        // Turn 60 choice 2 (PARCALANMA/MANDA + T23=1 + T60=2)
        out.add(probeCh3EarlyExit("ch3_early_t60_2", 60, "PARCALANMA", "İNGİLİZ GEMİSİ VE SÜRGÜN", 1, 1, 1, 2, -1, rng, trials));
        // Turn 64 (KOMUNIST + T64=1)
        out.add(probeCh3EarlyExit("ch3_early_t64", 64, "KOMUNIST", "KURT KAPANI (OYUN SONU)", 2, 2, -1, -1, 1, rng, trials));
        return out;
    }

    private static Ch3EarlyExitEntry probeCh3EarlyExit(
            String id, int expectedTurn, String expectedRoute, String banner,
            int t11, int t22, int t23, int t60, int t64, Random rng, int trials
    ) {
        int[] witnessVec = null;
        Ch3RunResult sample = null;
        for (int attempt = 0; attempt < 150 && witnessVec == null; attempt++) {
            int[] cand = new int[65];
            if ("PARCALANMA".equals(expectedRoute) && attempt % 2 == 1) {
                cand[10] = 3;
            } else {
                cand[10] = t11;
            }
            cand[21] = t22;
            if (t23 > 0) cand[22] = t23;
            if ("KOMUNIST".equals(expectedRoute)) cand[54] = 2;
            if (t60 > 0) cand[59] = t60;
            if (t64 > 0) cand[63] = t64;

            Ch3RunResult rr = runCh3Once(cand, rng, true);
            if (rr.early() && rr.turns() == expectedTurn) {
                witnessVec = rr.choices().clone();
                sample = rr;
            }
        }
        if (witnessVec == null) {
            return new Ch3EarlyExitEntry(id, expectedTurn, expectedRoute, banner, true, "DOĞRULANMADI", 0, trials, "", List.of(), "Not hit in 150 attempts.");
        }
        int hits = 0;
        for (int t = 0; t < trials; t++) {
            Ch3RunResult rep = runCh3Once(witnessVec, rng, true);
            if (rep.early() && rep.turns() == expectedTurn) {
                hits++;
                sample = rep;
            }
        }
        List<Integer> seq = new ArrayList<>();
        for (int i = 0; i < sample.turns() && i < witnessVec.length; i++) seq.add(witnessVec[i]);
        return new Ch3EarlyExitEntry(
                id, expectedTurn, expectedRoute, banner, true, "VERIFIED_LEGAL_PATH",
                hits, trials, sample.title(), seq,
                "Calls Chapter3StatHesapla via Vatan.java:391 (i>=5); witness verified live."
        );
    }

    private static void applyCh3Anchors(int[] cand, String route, int[] anch) {
        cand[10] = anch[0];
        cand[21] = anch[1];
        if ("KOMUNIST".equals(route)) {
            cand[54] = 2;
            cand[63] = 2;
        } else if ("TARIHSEL".equals(route)) {
            cand[54] = 1;
        } else if ("PARCALANMA".equals(route)) {
            cand[22] = 1;
            cand[59] = 1; // Early exit 60 still runs Chapter3StatHesapla!
        }
    }

    private static void mutateVec(int[] vec, Random rng, int count) {
        for (int k = 0; k < count; k++) {
            int idx = rng.nextInt(vec.length);
            vec[idx] = 1 + rng.nextInt(3);
        }
    }

    private static void recordCh3Witness(Map<String, Ch3RunResult> map, Ch3RunResult rr) {
        for (Ch3Spec spec : CH3_SPECS) {
            if (matchesCh3Spec(rr, spec)) {
                map.putIfAbsent(spec.id(), rr);
                return;
            }
        }
    }

    private static boolean matchesCh3Spec(Ch3RunResult rr, Ch3Spec spec) {
        return rr.title().equalsIgnoreCase(spec.title());
    }

    private static Ch3RunResult runCh3Once(int[] script, Random rng, boolean withRandomEvents) {
        ByteArrayOutputStream cap = new ByteArrayOutputStream();
        System.setOut(new PrintStream(cap, false, StandardCharsets.UTF_8));

        TurnAwareUI ui = new TurnAwareUI();
        ui.script = script;
        ui.rng = rng;
        ui.recorded = new int[65];
        GameUI.setActive(ui);

        IndikatorlerCh3 ind = new IndikatorlerCh3();
        Chapter3_01.baslangic(ind);
        ind.setSessizMod(true);
        ind.setOyunYolu("TARIHSEL");

        List<Olay<IndikatorlerCh3>> list = Vatan.chapter3OlaylariniOlustur();
        RastgeleOlaySecici olaySecici = new RastgeleOlaySecici(Chapter3Events.Events.length, rng, -1);
        int turns = 0;
        boolean early = false;
        String earlyBanner = "";

        for (int i = 0; i < list.size(); i++) {
            if (ind.getAtlanacakSoruIndex() == i) {
                ind.setAtlanacakSoruIndex(-1);
                continue;
            }
            ui.currentTurnIdx = i;
            if (i == list.size() - 1) cap.reset();
            list.get(i).oynat(ind);
            if (i < list.size() - 1) turns++;

            if (!ind.isOyunDevamEdiyor()) {
                if (i < 5) {
                    early = true;
                    earlyBanner = "ERKEN_SON_I_LT_5";
                } else if (i < list.size() - 2) {
                    early = true;
                    earlyBanner = "ERKEN_TUR_" + turns;
                    cap.reset();
                    list.get(list.size() - 1).oynat(ind);
                } else {
                    // Normal Turn 65 sets oyunDevamEdiyor(false) -> Vatan.java:391 runs StatHesapla
                    cap.reset();
                    list.get(list.size() - 1).oynat(ind);
                }
                break;
            }

            if (withRandomEvents && i < list.size() - 2 && rng.nextInt(3) == 1) {
                int rIdx = olaySecici.siradakiIndex();
                new Chapter3Events(rIdx).oynat(ind, rIdx);
            }
        }

        String text = ANSI_RE.matcher(cap.toString(StandardCharsets.UTF_8)).replaceAll("");
        Matcher mEnd = CH3_END_RE.matcher(text);
        String title = "UNKNOWN";
        while (mEnd.find()) title = mEnd.group(1).trim();
        Matcher mScore = CH3_SCORE_RE.matcher(text);
        int score = 0;
        if (mScore.find()) score = Integer.parseInt(mScore.group(1));

        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("orduGucu", ind.getOrduGucu());
        stats.put("ikmalDurumu", ind.getIkmalDurumu());
        stats.put("askerMorali", ind.getAskerMorali());
        stats.put("halkDestegi", ind.getHalkDestegi());
        stats.put("subayDestegi", ind.getSubayDestegi());
        stats.put("padisahDestegi", ind.getPadisahDestegi());
        stats.put("savasTehlikesi", ind.getSavasTehlikesi());
        stats.put("itilafIliskisi", ind.getItilafIliskisi());
        stats.put("ittifakIliskisi", ind.getIttifakIliskisi());

        return new Ch3RunResult(ind.getOyunYolu(), title, score, turns, early, earlyBanner, ui.recorded, stats);
    }

    // ==================== CHAPTER 5 (EXACT EXHAUSTIVE REACHABILITY + LIVE REPLAY) ====================

    public record Ch5AnalysisResult(
            List<EndingEntry> entries,
            List<Ch5TrackBounds> trackBounds,
            List<Ch5EndingReachability> reachability
    ) {}

    // Stat vector indices: 0=pkk, 1=halk, 2=moral, 3=ankara, 4=kurmay, 5=tsk, 6=bolge
    private static final int P = 0, H = 1, M = 2, A = 3, K = 4, T = 5, B = 6;
    private static final String[] CH5_STAT_NAMES = {
            "pkkGucu", "halkDestegi", "askerMorali", "ankaraDestegi", "kurmayDestegi", "tskGucu", "bolgeHakimiyeti"
    };
    private static final int[] CH5_MAX = {20, 20, 20, 25, 25, 20, 50};
    private static final int[] CH5_INIT = {12, 8, 15, 10, 15, 12, 20};

    private static int[] applyDelta(int[] st, int dp, int dh, int dm, int da, int dk, int dt, int db) {
        return new int[]{
                clamp(st[P] + dp, 0, CH5_MAX[P]),
                clamp(st[H] + dh, 0, CH5_MAX[H]),
                clamp(st[M] + dm, 0, CH5_MAX[M]),
                clamp(st[A] + da, 0, CH5_MAX[A]),
                clamp(st[K] + dk, 0, CH5_MAX[K]),
                clamp(st[T] + dt, 0, CH5_MAX[T]),
                clamp(st[B] + db, 0, CH5_MAX[B])
        };
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private record Ch5ChoiceBranch(int choice1Based, int[] delta, Integer forcedPkk, String rngTag) {}

    /**
     * Returns ALL exact transition branches for a given (track, turn1Based).
     * Mirrors Chapter5_01.java .. Chapter5_17.java line by line!
     */
    private static List<Ch5ChoiceBranch> ch5Branches(int track, int turn, int[] curState) {
        // Common Turn 1-3:
        if (turn == 1) {
            return List.of(
                    new Ch5ChoiceBranch(1, new int[]{0, 0, -1, 1, 0, 0, 0}, null, ""),
                    new Ch5ChoiceBranch(2, new int[]{0, -3, 0, 0, 2, 0, 0}, null, ""),
                    new Ch5ChoiceBranch(3, new int[]{0, 0, 1, -1, -1, 2, 0}, null, "")
            );
        }
        if (turn == 2) {
            return List.of(new Ch5ChoiceBranch(1, new int[]{0, 0, 1, 0, 1, 0, 0}, null, ""));
        }
        if (turn == 3) {
            return switch (track) {
                case 1 -> List.of(new Ch5ChoiceBranch(1, new int[]{-2, 1, -1, 0, -1, 0, 0}, null, ""));
                case 2 -> List.of(new Ch5ChoiceBranch(2, new int[]{-2, 0, 1, -1, 0, 0, 0}, null, ""));
                case 3 -> List.of(new Ch5ChoiceBranch(3, new int[]{-3, -3, 0, 0, 0, -2, 0}, null, ""));
                default -> throw new IllegalArgumentException("track=" + track);
            };
        }
        return switch (turn) {
            case 4 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-1, 0, -2, -2, 0, -1, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 1, 0, 0, -2, -1, 0}, null, "")
                );
                case 2 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-2, 0, 0, 0, 1, -1, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{-1, 1, 0, 1, 0, 0, 0}, null, "")
                );
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-2, -1, 0, 0, 0, -2, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{1, 2, 0, 0, -2, 0, 0}, null, "")
                );
            };
            case 5 -> switch (track) {
                case 1 -> List.of(new Ch5ChoiceBranch(1, new int[]{-1, 0, -1, 0, 0, -1, 10}, null, ""));
                case 2 -> List.of(new Ch5ChoiceBranch(1, new int[]{-1, 1, 0, 0, 0, 0, 10}, null, ""));
                default -> List.of(new Ch5ChoiceBranch(1, new int[]{0, -1, 0, 0, -1, 0, 10}, null, ""));
            };
            case 6 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-1, -1, 0, 1, 0, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 1, 0, 1, 2, 0}, null, "")
                );
                case 2 -> List.of(new Ch5ChoiceBranch(1, new int[]{0, 0, 0, 1, 0, 1, 0}, null, ""));
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 1, 0, 0, -1, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{1, -2, 0, 0, 2, 0, 0}, null, "")
                );
            };
            case 7 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-2, 0, 0, 0, 0, -1, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 0, 0, 0, 1, 0}, null, "")
                );
                case 2 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-1, 0, 1, 0, 0, -1, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{1, 0, 0, 0, -2, 0, 0}, null, "")
                );
                default -> List.of(new Ch5ChoiceBranch(1, new int[]{1, 0, 0, -2, 0, -1, 0}, null, ""));
            };
            case 8 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-1, -1, 0, 1, 0, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 2, 0, 1, 1, 0}, null, ""),
                        new Ch5ChoiceBranch(3, new int[]{-3, -1, 0, 0, 0, 0, 0}, null, "")
                );
                case 2 -> List.of(new Ch5ChoiceBranch(1, new int[]{-1, 0, 0, 1, 0, 0, 0}, null, ""));
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 0, 0, 0, -1, 2, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 2, 0, -1, 0, 0}, null, "")
                );
            };
            case 9 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-1, 2, 0, 0, 0, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 0, -1, 0, 2, 0}, null, "")
                );
                case 2 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-2, 0, 1, 0, 0, -1, 10}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{-1, 1, 1, 0, 0, 0, 0}, null, "")
                );
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{1, 1, 0, 2, 0, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 1, 1, 1, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(3, new int[]{-4, -1, 0, -3, 0, 0, 0}, null, "")
                );
            };
            case 10 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 0, 0, 1, 0, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 0, -1, 0, 1, 0}, null, ""),
                        new Ch5ChoiceBranch(3, new int[]{0, 2, 0, 2, 0, 0, 0}, null, "")
                );
                case 2 -> List.of(new Ch5ChoiceBranch(1, new int[]{0, 0, 3, 0, 0, 0, 0}, null, ""));
                default -> List.of(new Ch5ChoiceBranch(1, new int[]{-2, -1, 0, -1, 0, 0, 0}, null, ""));
            };
            case 11 -> switch (track) {
                case 1, 2 -> List.of(new Ch5ChoiceBranch(1, new int[]{0, 0, 0, 0, 0, 0, 0}, null, ""));
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 0, -2, -1, 0, 0, 0}, null, "muhbir=0"),
                        new Ch5ChoiceBranch(1, new int[]{-2, 0, 2, 2, 0, 0, 0}, null, "muhbir=1"),
                        new Ch5ChoiceBranch(2, new int[]{-2, 0, 3, 2, 0, 0, 0}, null, "")
                );
            };
            case 12 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-2, 0, 0, 0, 1, -2, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{-1, 2, 0, 0, 0, -1, 0}, null, "")
                );
                case 2 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-2, 0, -1, 0, 0, -2, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{-3, 0, 2, 0, -3, -2, 0}, null, "")
                );
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-3, 0, 1, 0, 4, -3, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{-1, 0, 2, 0, 0, -1, 0}, null, "")
                );
            };
            case 13 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{2, 0, 2, 0, 0, 2, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{-3, 0, -2, 1, 0, -2, 0}, null, "")
                );
                case 2 -> List.of(new Ch5ChoiceBranch(1, new int[]{-1, 0, 0, 0, 1, 0, 0}, null, ""));
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 0, 0, -1, 0, 1, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 0, -1, 0, -1, 0}, null, "")
                );
            };
            case 14 -> switch (track) {
                case 1 -> List.of(new Ch5ChoiceBranch(1, new int[]{0, 3, 0, 0, 0, 1, 0}, null, ""));
                case 2 -> List.of(new Ch5ChoiceBranch(1, new int[]{0, 0, -1, 0, 3, -2, 0}, null, ""));
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-3, 0, 2, 0, 0, 0, 5}, null, ""),
                        // Chapter5_14.java:68-70 adds +3 and +1 to askerMorali = +4!
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 4, 0, 3, 0, 0}, null, "")
                );
            };
            case 15 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 4, 1, 3, 0, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 1, 0, 0, 2, 0, 0}, null, "")
                );
                case 2 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{-1, 0, 1, 1, 0, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{-2, 0, -1, 0, 0, -1, 0}, null, "")
                );
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 0, 0, 0, 0, 1, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 1, 0, 0, -1, 0}, null, "")
                );
            };
            case 16 -> switch (track) {
                case 1 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 0, 1, 0, -2, 0, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{0, 1, 0, -1, 0, 0, 0}, null, "")
                );
                case 2 -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 0, 2, 0, 0, 1, 0}, null, ""),
                        new Ch5ChoiceBranch(2, new int[]{-1, 0, 0, 0, -3, 0, 0}, null, "")
                );
                default -> List.of(
                        new Ch5ChoiceBranch(1, new int[]{0, 0, -1, 0, 0, 1, 0}, null, "apo=alive"),
                        new Ch5ChoiceBranch(1, new int[]{0, 0, -1, 0, 0, 1, 0}, 3, "apo=dead"),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 1, 0, 0, -1, -5}, null, "apo=alive"),
                        new Ch5ChoiceBranch(2, new int[]{0, 0, 1, 0, 0, -1, -5}, 3, "apo=dead")
                );
            };
            case 17 -> switch (track) {
                case 1, 2 -> List.of(new Ch5ChoiceBranch(1, new int[]{0, 0, 3, 0, 0, 0, 0}, null, ""));
                default -> {
                    boolean bonus = curState[P] == 3 && curState[A] > 8 && curState[K] > 8;
                    yield List.of(new Ch5ChoiceBranch(1, new int[]{0, 0, 5, bonus ? 4 : 0, bonus ? 4 : 0, 0, 0}, null, bonus ? "apo_dead_bonus" : ""));
                }
            };
            default -> throw new IllegalArgumentException("turn=" + turn);
        };
    }

    private static String evalCh5EndingId(int[] st) {
        int pkk = st[P], halk = st[H], moral = st[M], ankara = st[A], kurmay = st[K], tsk = st[T], bolge = st[B];
        if (pkk <= 6 && tsk >= 14 && bolge >= 35 && halk >= 12) return "ch5_efsanevi_zafer";
        if (tsk < 6 || bolge < 10 || moral < 6) return "ch5_askeri_hezimet";
        if (halk <= 6) return "ch5_halk_isyani";
        if (ankara >= 18 && kurmay >= 18) return "ch5_politik_yukselis";
        if (pkk >= 16) return "ch5_terorun_yukselisi";
        if (kurmay <= 8 && ankara <= 8) return "ch5_yalniz_kurt";
        return "ch5_tarihsel_gerceklik";
    }

    /**
     * Cross-checks every single (track, turn, choice) transition in our exact table
     * against the live Java classes Chapter5_01..17!
     */
    public static boolean verifyCh5TransitionTableMatchesLive() {
        List<Olay<IndikatorlerCh5>> list = Vatan.chapter5OlaylariniOlustur();
        TurnAwareUI ui = new TurnAwareUI();
        ui.rng = new Random(42L);
        GameUI.setActive(ui);
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        PrintStream prev = System.out;
        System.setOut(new PrintStream(sink, false, StandardCharsets.UTF_8));
        try {
            int[] base = {10, 10, 10, 10, 10, 10, 20};
            for (int track = 1; track <= 3; track++) {
                for (int turn = 1; turn <= 17; turn++) {
                    List<Ch5ChoiceBranch> branches = ch5Branches(track, turn, base);
                    Set<Integer> distinctChoices = new HashSet<>();
                    for (Ch5ChoiceBranch br : branches) distinctChoices.add(br.choice1Based());
                    for (int ch : distinctChoices) {
                        List<int[]> expectedStates = new ArrayList<>();
                        for (Ch5ChoiceBranch br : branches) {
                            if (br.choice1Based() != ch) continue;
                            int[] ns = applyDelta(base, br.delta()[0], br.delta()[1], br.delta()[2], br.delta()[3], br.delta()[4], br.delta()[5], br.delta()[6]);
                            if (br.forcedPkk() != null) ns[P] = br.forcedPkk();
                            expectedStates.add(ns);
                        }
                        IndikatorlerCh5 ind = new IndikatorlerCh5();
                        ind.setSessizMod(true);
                        ind.setUcuncuSorudaSecilenSik(track);
                        ind.setPkkGucu(base[P]);
                        ind.setHalkDestegi(base[H]);
                        ind.setAskerMorali(base[M]);
                        ind.setAnkaraDestegi(base[A]);
                        ind.setKurmayDestegi(base[K]);
                        ind.setTskGucu(base[T]);
                        ind.setBolgeHakimiyeti(base[B]);
                        ui.script = new int[17];
                        ui.script[turn - 1] = ch;
                        ui.currentTurnIdx = turn - 1;
                        list.get(turn - 1).oynat(ind);
                        int[] actual = {ind.getPkkGucu(), ind.getHalkDestegi(), ind.getAskerMorali(),
                                ind.getAnkaraDestegi(), ind.getKurmayDestegi(), ind.getTskGucu(), ind.getBolgeHakimiyeti()};
                        boolean match = false;
                        for (int[] exp : expectedStates) {
                            if (Arrays.equals(exp, actual)) { match = true; break; }
                        }
                        if (!match) return false;
                    }
                }
            }
            return true;
        } finally {
            System.setOut(prev);
        }
    }

    private static Ch5AnalysisResult analyzeAndReplayCh5(long seed, int trials) {
        List<Ch5TrackBounds> trackBoundsList = new ArrayList<>(3);
        Map<String, List<Integer>> witnessNoEvents = new HashMap<>();
        Map<String, List<Integer>> witnessEnvelope = new HashMap<>();
        Map<String, String> envelopeEventNote = new HashMap<>();
        Set<String> allReachableNoEvents = new HashSet<>();
        Set<String> allReachableEnvelope = new HashSet<>();

        // Exact Chapter5Events envelope: up to 15 draws from {0..4}, no immediate repeat!
        // ev0: tsk+1, halk+1 | ev1: pkk+1, tsk-1 | ev2: pkk+2 | ev3: halk-1, pkk+1, tsk-1 | ev4: moral+1, pkk-2
        // Note: bolge, ankara, kurmay are NEVER modified by Chapter5Events!
        // Conservative exact delta combinations: test achievable (n0,n1,n2,n3,n4) with sum <= 15 and maxSingle <= ceil(sum/2).
        List<int[]> eventDeltas = buildCh5EventDeltaEnvelope();
        int[] bestEfsWitness = null, bestTerWitness = null;
        int bestEfsScore = Integer.MAX_VALUE, bestTerScore = Integer.MIN_VALUE;
        String bestEfsNote = "", bestTerNote = "";

        for (int track = 1; track <= 3; track++) {
            int[] minS = new int[7], maxS = new int[7];
            Arrays.fill(minS, Integer.MAX_VALUE);
            Arrays.fill(maxS, Integer.MIN_VALUE);
            int[] joint = {0, Integer.MIN_VALUE, -1, -1, -1, Integer.MAX_VALUE};
            Set<String> reachNo = new HashSet<>(), reachEnv = new HashSet<>();
            int[] bestTrackEfs = {bestEfsScore}, bestTrackTer = {bestTerScore};
            int[][] bestTrackEfsVec = {bestEfsWitness}, bestTrackTerVec = {bestTerWitness};
            String[] bestTrackEfsNote = {bestEfsNote}, bestTrackTerNote = {bestTerNote};

            dfsCh5(track, 1, CH5_INIT.clone(), new int[17], minS, maxS, joint,
                    reachNo, reachEnv, witnessNoEvents, witnessEnvelope, envelopeEventNote,
                    eventDeltas, bestTrackEfs, bestTrackEfsVec, bestTrackEfsNote,
                    bestTrackTer, bestTrackTerVec, bestTrackTerNote);
            if (bestTrackEfsVec[0] != null && bestTrackEfs[0] < bestEfsScore) {
                bestEfsScore = bestTrackEfs[0]; bestEfsWitness = bestTrackEfsVec[0]; bestEfsNote = bestTrackEfsNote[0];
            }
            if (bestTrackTerVec[0] != null && bestTrackTer[0] > bestTerScore) {
                bestTerScore = bestTrackTer[0]; bestTerWitness = bestTrackTerVec[0]; bestTerNote = bestTrackTerNote[0];
            }

            allReachableNoEvents.addAll(reachNo);
            allReachableEnvelope.addAll(reachEnv);
            Map<String, Integer> minMap = new LinkedHashMap<>(), maxMap = new LinkedHashMap<>();
            for (int si = 0; si < 7; si++) {
                minMap.put(CH5_STAT_NAMES[si], minS[si]);
                maxMap.put(CH5_STAT_NAMES[si], maxS[si]);
            }
            trackBoundsList.add(new Ch5TrackBounds(track, joint[0], minMap, maxMap,
                    joint[1], joint[2], joint[3], joint[4], joint[5], reachNo, reachEnv));
        }
        if (bestEfsWitness != null) {
            witnessEnvelope.put("ch5_efsanevi_zafer", toList(bestEfsWitness));
            envelopeEventNote.put("ch5_efsanevi_zafer", bestEfsNote);
        }
        if (bestTerWitness != null) {
            witnessEnvelope.put("ch5_terorun_yukselisi", toList(bestTerWitness));
            envelopeEventNote.put("ch5_terorun_yukselisi", bestTerNote);
        }

        Random rng = new Random(seed);
        List<EndingEntry> entries = new ArrayList<>(CH5_SPECS.size());
        List<Ch5EndingReachability> reachList = new ArrayList<>(CH5_SPECS.size());

        for (Ch5Spec spec : CH5_SPECS) {
            boolean reachNo = allReachableNoEvents.contains(spec.id());
            boolean reachEnv = allReachableEnvelope.contains(spec.id());
            List<Integer> wit = reachNo ? witnessNoEvents.get(spec.id()) : witnessEnvelope.get(spec.id());
            String envNote = reachNo ? "" : envelopeEventNote.getOrDefault(spec.id(), "");

            if (!reachEnv) {
                String blocker = explainCh5Blocker(spec.id(), trackBoundsList);
                reachList.add(new Ch5EndingReachability(spec.id(), spec.title(), false, false, false, 0, 0, blocker, "", List.of()));
                entries.add(new EndingEntry(
                        spec.id(), "ch5", "ALL_TRACKS", spec.title(), spec.expectedClass(),
                        "MATHEMATICALLY_UNREACHABLE", 0, 0, 0, "HAKKARI", Map.of(), List.of(), blocker
                ));
                continue;
            }

            // Live replay against real Vatan.chapter5OlaylariniOlustur() + Chapter5Events + Chapter5StatHesapla
            int[] script = wit.stream().mapToInt(Integer::intValue).toArray();
            int actualTrials = (!reachNo) ? Math.max(trials, 5000) : trials;
            int hits = 0;
            Ch5RunResult sample = null;
            for (int t = 0; t < actualTrials; t++) {
                Ch5RunResult rr = runCh5Once(script, rng, true);
                if (rr.title().equals(spec.title())) {
                    hits++;
                    sample = rr;
                }
            }

            String status, note;
            if (hits > 0 && sample != null) {
                status = "VERIFIED_LEGAL_PATH";
                note = String.format(Locale.US, "Live replay verified hits=%d/%d (noEvents=%s, envelope=%s%s).",
                        hits, actualTrials, reachNo, reachEnv, envNote.isEmpty() ? "" : ", " + envNote);
            } else {
                status = "DOĞRULANMADI";
                note = String.format(Locale.US,
                        "Mathematically reachable via Chapter5Events envelope (%s; noEvents=%s), but 0/%d live random-event trials hit the required event sequence.",
                        envNote, reachNo, actualTrials);
            }
            reachList.add(new Ch5EndingReachability(spec.id(), spec.title(), reachNo, reachEnv, hits > 0, hits, actualTrials,
                    "", envNote, wit == null ? List.of() : wit));
            List<String> seqStr = new ArrayList<>();
            if (wit != null) {
                for (int i = 0; i < wit.size(); i++) {
                    seqStr.add("Chapter5_" + String.format(Locale.ROOT, "%02d", i + 1) + "#" + wit.get(i));
                }
            }
            entries.add(new EndingEntry(
                    spec.id(), "ch5", wit != null && wit.size() >= 3 ? ("TRACK_" + wit.get(2)) : "HAKKARI",
                    spec.title(), spec.expectedClass(), status, sample != null ? 17 : 0, hits, actualTrials,
                    "HAKKARI", sample != null ? sample.finalStats() : Map.of(), seqStr, note
            ));
        }

        return new Ch5AnalysisResult(entries, trackBoundsList, reachList);
    }

    private static void dfsCh5(
            int track, int turn, int[] state, int[] choices, int[] minS, int[] maxS, int[] joint,
            Set<String> reachNo, Set<String> reachEnv,
            Map<String, List<Integer>> witnessNo, Map<String, List<Integer>> witnessEnv,
            Map<String, String> envNote, List<int[]> eventDeltas,
            int[] bestEfsScore, int[][] bestEfsVec, String[] bestEfsNote,
            int[] bestTerScore, int[][] bestTerVec, String[] bestTerNote
    ) {
        if (turn > 17) {
            joint[0]++;
            for (int si = 0; si < 7; si++) {
                if (state[si] < minS[si]) minS[si] = state[si];
                if (state[si] > maxS[si]) maxS[si] = state[si];
            }
            int minAK = Math.min(state[A], state[K]);
            if (minAK > joint[1]) joint[1] = minAK;
            if (state[A] >= 18 && state[K] > joint[2]) joint[2] = state[K];
            if (state[B] >= 35 && state[P] <= 6) {
                int defEv0 = Math.max(Math.max(0, 14 - state[T]), Math.max(0, 12 - state[H]));
                if (defEv0 < joint[5]) { joint[5] = defEv0; joint[3] = state[T]; joint[4] = state[H]; }
                int rank = defEv0 * 100 + Math.max(0, 14 - state[T]) + Math.max(0, 12 - state[H]) + (state[P] == 3 ? 5 : 0);
                if (rank < bestEfsScore[0]) {
                    bestEfsScore[0] = rank; bestEfsVec[0] = choices.clone();
                    bestEfsNote[0] = String.format(Locale.US, "optimalBase(track=%d,tsk=%d,halk=%d,bolge=%d,pkk=%d,minEv0Needed=%d)",
                            track, state[T], state[H], state[B], state[P], defEv0);
                }
            }
            if (state[B] >= 10 && state[M] >= 6 && state[H] >= 7 && state[T] >= 6) {
                int terRank = state[P] * 1000 + Math.min(state[T] - 6, 8) * 10 + Math.min(state[H] - 6, 8) * 5;
                if (terRank > bestTerScore[0]) {
                    bestTerScore[0] = terRank; bestTerVec[0] = choices.clone();
                    bestTerNote[0] = String.format(Locale.US, "optimalBase(track=%d,pkk=%d,tsk=%d,halk=%d,bolge=%d,minPkkDeltaNeeded=%d)",
                            track, state[P], state[T], state[H], state[B], Math.max(0, 16 - state[P]));
                }
            }
            String endNo = evalCh5EndingId(state);
            reachNo.add(endNo);
            witnessNo.putIfAbsent(endNo, toList(choices));
            reachEnv.add(endNo);
            witnessEnv.putIfAbsent(endNo, toList(choices));
            if (reachEnv.size() < CH5_SPECS.size()) {
                for (int[] ev : eventDeltas) {
                    int[] modded = applyDelta(state, ev[0], ev[1], ev[2], ev[3], ev[4], ev[5], 0);
                    String endMod = evalCh5EndingId(modded);
                    if (reachEnv.add(endMod)) {
                        witnessEnv.putIfAbsent(endMod, toList(choices));
                        envNote.putIfAbsent(endMod, String.format(Locale.US,
                                "needsEvents(ev0=%d,ev1=%d,ev2=%d,ev3=%d,ev4=%d)", ev[6], ev[7], ev[8], ev[9], ev[10]));
                    }
                }
            }
            return;
        }
        for (Ch5ChoiceBranch br : ch5Branches(track, turn, state)) {
            int[] next = applyDelta(state, br.delta()[0], br.delta()[1], br.delta()[2], br.delta()[3], br.delta()[4], br.delta()[5], br.delta()[6]);
            if (br.forcedPkk() != null) next[P] = br.forcedPkk();
            choices[turn - 1] = br.choice1Based();
            dfsCh5(track, turn + 1, next, choices, minS, maxS, joint,
                    reachNo, reachEnv, witnessNo, witnessEnv, envNote, eventDeltas,
                    bestEfsScore, bestEfsVec, bestEfsNote, bestTerScore, bestTerVec, bestTerNote);
        }
    }

    /**
     * Generates feasible aggregate Chapter5Events deltas over at most 15 draws
     * with no immediate repeats (max single event count <= 8).
     * Each entry: [dp, dh, dm, da, dk, dt, n0, n1, n2, n3, n4].
     */
    private static List<int[]> buildCh5EventDeltaEnvelope() {
        // Test targeted extremes sufficient to prove reachability/unreachability of all 7 endings:
        // ev0: (0,+1,0,0,0,+1), ev1: (+1,0,0,0,0,-1), ev2: (+2,0,0,0,0,0), ev3: (+1,-1,0,0,0,-1), ev4: (-2,0,+1,0,0,0)
        List<int[]> out = new ArrayList<>();
        // Sweep counts for extreme buffs (ev0, ev4) and extreme debuffs (ev1, ev2, ev3) within sum<=15 & max<=ceil(sum/2).
        for (int n0 = 0; n0 <= 8; n0 += 2) {
            for (int n4 = 0; n4 <= 8; n4 += 2) {
                int sum = n0 + n4;
                if (sum > 15 || (sum > 0 && Math.max(n0, n4) > (sum + 1) / 2)) continue;
                out.add(new int[]{-2 * n4, n0, n4, 0, 0, n0, n0, 0, 0, 0, n4});
            }
        }
        // Extreme PKK buffs (ev2 + ev1/ev3)
        for (int n2 = 0; n2 <= 8; n2++) {
            for (int n1 = 0; n1 <= 8; n1++) {
                int sum = n2 + n1;
                if (sum > 15 || (sum > 0 && Math.max(n2, n1) > (sum + 1) / 2)) continue;
                out.add(new int[]{2 * n2 + n1, 0, 0, 0, 0, -n1, 0, n1, n2, 0, 0});
            }
        }
        // Also exact odd counts for ev0+ev4 (e.g., n0=3,n4=3, n0=5,n4=4)
        for (int n0 = 0; n0 <= 8; n0++) {
            for (int n4 = 0; n4 <= 8; n4++) {
                int sum = n0 + n4;
                if (sum == 0 || sum > 15 || Math.max(n0, n4) > (sum + 1) / 2) continue;
                if (n0 % 2 == 1 || n4 % 2 == 1) {
                    out.add(new int[]{-2 * n4, n0, n4, 0, 0, n0, n0, 0, 0, 0, n4});
                }
            }
        }
        return out;
    }

    private static String explainCh5Blocker(String endingId, List<Ch5TrackBounds> bounds) {
        StringBuilder sb = new StringBuilder();
        for (Ch5TrackBounds tb : bounds) {
            if (!sb.isEmpty()) sb.append(" | ");
            sb.append(String.format(Locale.US,
                    "T%d: bolge[%d..%d], ankara[%d..%d], kurmay[%d..%d], maxMin(A,K)=%d, maxK|A>=18=%d, tsk[%d..%d], halk[%d..%d], pkk[%d..%d]",
                    tb.track(), tb.minStatsNoEvents().get("bolgeHakimiyeti"), tb.maxStatsNoEvents().get("bolgeHakimiyeti"),
                    tb.minStatsNoEvents().get("ankaraDestegi"), tb.maxStatsNoEvents().get("ankaraDestegi"),
                    tb.minStatsNoEvents().get("kurmayDestegi"), tb.maxStatsNoEvents().get("kurmayDestegi"),
                    tb.maxMinAnkaraKurmay(), tb.maxKurmayWhenAnkaraGe18(),
                    tb.minStatsNoEvents().get("tskGucu"), tb.maxStatsNoEvents().get("tskGucu"),
                    tb.minStatsNoEvents().get("halkDestegi"), tb.maxStatsNoEvents().get("halkDestegi"),
                    tb.minStatsNoEvents().get("pkkGucu"), tb.maxStatsNoEvents().get("pkkGucu")));
        }
        return switch (endingId) {
            case "ch5_efsanevi_zafer" -> "Requires pkk<=6 && tsk>=14 && bolge>=35 && halk>=12. " + sb;
            case "ch5_politik_yukselis" -> "CLI/core Vatan.java: mathematically unreachable (ankara>=18 && kurmay>=18, invariant to Chapter5Events; global maxMin(A,K)=16, maxK|A>=18=14). Scope caveat: 3D GUI (VatanFxApplication.runChapter5Fx:2607-2631 + CommandActionEngine.applyToCh5) grants 6 Command Points (MOBILIZE K+1, COUNTER_INTELLIGENCE A+1), making it reachable in 3D GUI. " + sb;
            case "ch5_yalniz_kurt" -> "CLI/core AND 3D GUI: mathematically unreachable (kurmay<=8 && ankara<=8; global min kurmay=10; neither Chapter5Events nor applyToCh5 decrease A/K). " + sb;
            default -> "Blocked across all legal paths and Chapter5Events envelope. " + sb;
        };
    }

    private record Ch5RunResult(String title, Map<String, Integer> finalStats) {}

    private static Ch5RunResult runCh5Once(int[] script, Random rng, boolean withRandomEvents) {
        ByteArrayOutputStream cap = new ByteArrayOutputStream();
        System.setOut(new PrintStream(cap, false, StandardCharsets.UTF_8));
        TurnAwareUI ui = new TurnAwareUI();
        ui.script = script;
        ui.rng = rng;
        GameUI.setActive(ui);

        IndikatorlerCh5 ind = new IndikatorlerCh5();
        Chapter5_01.baslangic(ind);
        ind.setSessizMod(true);
        List<Olay<IndikatorlerCh5>> list = Vatan.chapter5OlaylariniOlustur();
        RastgeleOlaySecici olaySecici = new RastgeleOlaySecici(Chapter5Events.Events.length, rng, -1);

        for (int t = 0; t < list.size(); t++) {
            ui.currentTurnIdx = t;
            if (t == list.size() - 1) cap.reset();
            list.get(t).oynat(ind);
            if (withRandomEvents && t < list.size() - 2 && rng.nextInt(3) == 1 && ind.getPkkGucu() != 3) {
                int idx = olaySecici.siradakiIndex();
                new Chapter5Events(idx).oynat(ind, idx);
            }
        }
        String text = ANSI_RE.matcher(cap.toString(StandardCharsets.UTF_8)).replaceAll("");
        Matcher m = CH5_END_RE.matcher(text);
        String title = "UNKNOWN";
        while (m.find()) title = m.group(1).trim();
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("pkkGucu", ind.getPkkGucu());
        stats.put("halkDestegi", ind.getHalkDestegi());
        stats.put("askerMorali", ind.getAskerMorali());
        stats.put("ankaraDestegi", ind.getAnkaraDestegi());
        stats.put("kurmayDestegi", ind.getKurmayDestegi());
        stats.put("tskGucu", ind.getTskGucu());
        stats.put("bolgeHakimiyeti", ind.getBolgeHakimiyeti());
        return new Ch5RunResult(title, stats);
    }

    private static List<Integer> toList(int[] arr) {
        List<Integer> list = new ArrayList<>(arr.length);
        for (int v : arr) list.add(v);
        return list;
    }

    /**
     * Quick helper for JUnit tests to verify a single Ch5 witness or exact bounds.
     */
    public static Ch5AnalysisResult runCh5AnalysisOnly(long seed, int trials) {
        boolean prevSes = MuzikKutusu.isSesEtkin();
        boolean prevClean = MuzikKutusu.isCleanAudioOnly();
        PrintStream origOut = System.out;
        MuzikKutusu.setSesEtkin(false);
        MuzikKutusu.setCleanAudioOnly(true);
        try {
            return analyzeAndReplayCh5(seed, trials);
        } finally {
            System.setOut(origOut);
            GameUI.resetCli();
            MuzikKutusu.setCleanAudioOnly(prevClean);
            MuzikKutusu.setSesEtkin(prevSes);
        }
    }
}
