package com.vatan.audit;

import com.vatan.chapters.ch5.Chapter5Events;
import com.vatan.chapters.ch5.Chapter5_01;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.GameUI;
import com.vatan.core.MuzikKutusu;
import com.vatan.core.Olay;
import com.vatan.core.RastgeleOlaySecici;
import com.vatan.gameplay.CommandActionEngine;
import com.vatan.gameplay.DifficultyMode;
import com.vatan.main.Vatan;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GÖREV M2-B-D1 — Chapter 5 two disputed endings (POLİTİK YÜKSELİŞ & YALNIZ KURT):
 * compares CLI (Vatan.chapter5Oynat) vs 3D GUI production rules
 * (VatanFxApplication.runChapter5Fx:2651-2745 + CommandActionEngine.applyToCh5)
 * from a fresh IndikatorlerCh5 starting state without injecting stats or RNG.
 */
public class M2BCh5GuiReachabilityTest {

    private static final Pattern ANSI_RE = Pattern.compile("\\u001B\\[[;\\d]*m");
    private static final Pattern CH5_END_RE = Pattern.compile("\\*\\*\\*\\s*SONUÇ:\\s*(.+?)\\s*\\*\\*\\*");

    private static final String TITLE_POLITIK_YUKSELIS = "POLİTİK YÜKSELİŞ - ANKARA'NIN GÖZBEBEĞİ";
    private static final String TITLE_TARIHSEL_GERCEKLIK = "TARİHSEL GERÇEKLİK - BİTMEYEN MÜCADELE";

    // Primary Track 1 robust witness (zero internal event RNG, zero negotiation/dispatch).
    private static final int[] TRACK1_POLITIK_CHOICES = {
            1, 1, 1, 2, 1, 1, 2, 1, 1, 3, 1, 1, 1, 1, 1, 2, 1
    };

    // Minimal 3-EP witness (Track 1, tsk=6 fragile to Chapter5Events — documented for lower-bound EP clarity).
    private static final int[] TRACK1_MIN3_CHOICES = {
            2, 1, 1, 1, 1, 1, 1, 1, 1, 3, 1, 1, 2, 1, 1, 2, 1
    };

    // Kurmay-minimizing witnesses across Tracks 1, 2, 3 (verified against exhaustive DP).
    private static final int[] TRACK1_MIN_KURMAY_CHOICES = {
            3, 1, 1, 2, 1, 1, 1, 3, 2, 2, 1, 2, 1, 1, 1, 1, 1
    };
    private static final int[] TRACK2_MIN_KURMAY_CHOICES = {
            3, 1, 2, 2, 1, 1, 2, 1, 1, 1, 1, 2, 1, 1, 2, 2, 1
    };
    // T3 choice 2 on T11 + choice 3 on T9 guarantees A=4<=8 & K=10 regardless of T16 apo RNG (blocks T17 +4/+4 bonus).
    private static final int[] TRACK3_MIN_KURMAY_CHOICES = {
            3, 1, 3, 2, 1, 1, 1, 1, 3, 1, 2, 2, 1, 1, 1, 1, 1
    };
    // Track 1 non-masked witness (zero internal RNG): reaches TAR with A=8<=8 and K=12.
    private static final int[] TRACK1_NONMASKED_A8_CHOICES = {
            3, 1, 1, 2, 1, 1, 1, 3, 2, 2, 1, 2, 1, 1, 2, 1, 1
    };

    private static final int[] GRANT_INDICES = {0, 3, 6, 9, 12, 15};

    private record RunStep(
            int turnIndex0,
            int turn1Based,
            int epBefore,
            int epGrantedThisTurn,
            String commandExecuted,
            int epAfterCommand,
            int choice1Based,
            String randomEventFired,
            int pkk, int halk, int moral, int ankara, int kurmay, int tsk, int bolge
    ) {}

    private record SimResult(
            String endingTitle,
            int pkk, int halk, int moral, int ankara, int kurmay, int tsk, int bolge,
            int epSpentTotal,
            int epRemaining,
            int randomEventsFired,
            List<RunStep> trace
    ) {}

    private static final class ScriptedGui implements GameUI {
        int[] choices;
        int idx;

        @Override public void showEvent(String title, String speaker, String text, String[] options) {}
        @Override public int awaitChoice(int min, int max) {
            int c = choices[idx];
            if (c < min || c > max) {
                throw new IllegalStateException("Choice " + c + " out of [" + min + "," + max + "] at index " + idx);
            }
            return c;
        }
        @Override public void awaitContinue(String prompt) {}
        @Override public void showOutcome(String title, String text) {}
        @Override public void showError(String message) {}
    }

    private Locale savedLocale;
    private boolean savedSes;
    private boolean savedClean;
    private PrintStream savedOut;

    @BeforeEach
    void setUp() {
        savedLocale = Locale.getDefault();
        savedSes = MuzikKutusu.isSesEtkin();
        savedClean = MuzikKutusu.isCleanAudioOnly();
        savedOut = System.out;
        MuzikKutusu.setSesEtkin(false);
        MuzikKutusu.setCleanAudioOnly(true);
        GameUI.resetCli();
    }

    @AfterEach
    void tearDown() {
        try {
            System.setOut(savedOut);
            GameUI.resetCli();
            MuzikKutusu.setCleanAudioOnly(savedClean);
            MuzikKutusu.setSesEtkin(savedSes);
        } finally {
            Locale.setDefault(savedLocale);
        }
    }

    private static Map<Integer, CommandActionEngine.ActionType> buildSchedule5Ep() {
        Map<Integer, CommandActionEngine.ActionType> map = new LinkedHashMap<>();
        map.put(0, CommandActionEngine.ActionType.COUNTER_INTELLIGENCE);
        map.put(3, CommandActionEngine.ActionType.MOBILIZE);
        map.put(6, CommandActionEngine.ActionType.MOBILIZE);
        map.put(9, CommandActionEngine.ActionType.MOBILIZE);
        map.put(12, CommandActionEngine.ActionType.MOBILIZE);
        return map;
    }

    private static Map<Integer, CommandActionEngine.ActionType> buildSchedule6Ep() {
        Map<Integer, CommandActionEngine.ActionType> map = buildSchedule5Ep();
        map.put(15, CommandActionEngine.ActionType.MOBILIZE);
        return map;
    }

    private static Map<Integer, CommandActionEngine.ActionType> buildScheduleMin3Ep() {
        Map<Integer, CommandActionEngine.ActionType> map = new LinkedHashMap<>();
        map.put(0, CommandActionEngine.ActionType.COUNTER_INTELLIGENCE);
        map.put(3, CommandActionEngine.ActionType.COUNTER_INTELLIGENCE);
        map.put(6, CommandActionEngine.ActionType.COUNTER_INTELLIGENCE);
        return map;
    }

    /**
     * Replays Chapter 5 from a fresh IndikatorlerCh5 obeying the exact rules in
     * VatanFxApplication.runChapter5Fx (L2145, L2651-2745) and Vatan.chapter5Oynat.
     */
    private static SimResult runChapter5(
            int[] choices,
            DifficultyMode difficulty,
            Map<Integer, CommandActionEngine.ActionType> commandsByIndex,
            Random randomEventsRng,
            boolean recordTrace
    ) {
        ByteArrayOutputStream cap = new ByteArrayOutputStream();
        PrintStream sink = new PrintStream(cap, false, StandardCharsets.UTF_8);
        PrintStream prevOut = System.out;
        System.setOut(sink);
        try {
            ScriptedGui ui = new ScriptedGui();
            ui.choices = choices;
            GameUI.setActive(ui);

            List<Olay<IndikatorlerCh5>> events = Vatan.chapter5OlaylariniOlustur();
            int storyTotal = events.size() - 1; // 17
            IndikatorlerCh5 ind = new IndikatorlerCh5();
            Chapter5_01.baslangic(ind);
            ind.setSessizMod(true);

            // Mirror VatanFxApplication.java:2145 (startChapter)
            int cp = commandsByIndex.isEmpty() ? 0 : difficulty.getStartingCommandPoints();
            int epSpent = 0;
            int randomFired = 0;
            RastgeleOlaySecici secici = randomEventsRng == null
                    ? null
                    : new RastgeleOlaySecici(Chapter5Events.Events.length, randomEventsRng, -1);
            List<RunStep> trace = recordTrace ? new ArrayList<>(events.size()) : Collections.emptyList();

            for (int i = 0; i < events.size(); i++) {
                // Mirror VatanFxApplication.java:2684-2686 (never triggered in Ch5, kept verbatim)
                if (ind.getAtlanacakSoruIndex() == i) {
                    ind.setAtlanacakSoruIndex(-1);
                    continue;
                }
                int epGranted = 0;
                // Mirror VatanFxApplication.java:2687-2690: i > startIndex && i < storyTotal && i % 3 == 0
                if (!commandsByIndex.isEmpty() && i > 0 && i < storyTotal && i % 3 == 0) {
                    int beforeGrant = cp;
                    cp = Math.min(2, cp + 1);
                    epGranted = cp - beforeGrant;
                }
                int epBefore = cp;
                String cmdName = "NONE";
                CommandActionEngine.ActionType cmd = commandsByIndex.get(i);
                if (cmd != null) {
                    if (i >= storyTotal) {
                        throw new IllegalStateException("Command not allowed at Chapter5StatHesapla (i=" + i + ")");
                    }
                    if (cp < cmd.getCost()) {
                        throw new IllegalStateException("Insufficient EP at i=" + i + ": have " + cp + ", need " + cmd.getCost());
                    }
                    CommandActionEngine.ActionResult res = CommandActionEngine.applyToCh5(cmd, ind, "Hakkari");
                    if (!res.applied()) {
                        throw new IllegalStateException("Command " + cmd + " returned applied=false at i=" + i);
                    }
                    cp = Math.max(0, cp - cmd.getCost());
                    epSpent += cmd.getCost();
                    cmdName = cmd.name();
                }

                ui.idx = i;
                if (i == storyTotal) {
                    cap.reset();
                }
                events.get(i).oynat(ind);

                String evTag = "";
                // Mirror VatanFxApplication.java:2727: i < events.size() - 2 && rnd.nextInt(3) == 1 && ind.getPkkGucu() != 3
                if (secici != null && i < events.size() - 2 && randomEventsRng.nextInt(3) == 1 && ind.getPkkGucu() != 3) {
                    int rIdx = secici.siradakiIndex();
                    new Chapter5Events(rIdx).oynat(ind, rIdx);
                    evTag = "ev" + rIdx;
                    randomFired++;
                }

                if (recordTrace) {
                    trace.add(new RunStep(
                            i,
                            i < storyTotal ? (i + 1) : storyTotal,
                            epBefore, epGranted, cmdName, cp,
                            i < storyTotal ? choices[i] : 0,
                            evTag,
                            ind.getPkkGucu(), ind.getHalkDestegi(), ind.getAskerMorali(),
                            ind.getAnkaraDestegi(), ind.getKurmayDestegi(),
                            ind.getTskGucu(), ind.getBolgeHakimiyeti()
                    ));
                }
            }

            String text = ANSI_RE.matcher(cap.toString(StandardCharsets.UTF_8)).replaceAll("");
            Matcher m = CH5_END_RE.matcher(text);
            String title = "UNKNOWN";
            while (m.find()) {
                title = m.group(1).trim();
            }
            return new SimResult(
                    title,
                    ind.getPkkGucu(), ind.getHalkDestegi(), ind.getAskerMorali(),
                    ind.getAnkaraDestegi(), ind.getKurmayDestegi(),
                    ind.getTskGucu(), ind.getBolgeHakimiyeti(),
                    epSpent, cp, randomFired, trace
            );
        } finally {
            System.setOut(prevOut);
            GameUI.resetCli();
        }
    }

    private static Map<String, Integer> trialStats(
            int[] choices,
            DifficultyMode diff,
            Map<Integer, CommandActionEngine.ActionType> schedule,
            long seed,
            int trials
    ) {
        Random rng = new Random(seed);
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (int t = 0; t < trials; t++) {
            SimResult r = runChapter5(choices, diff, schedule, rng, false);
            counts.merge(r.endingTitle(), 1, Integer::sum);
        }
        return counts;
    }

    @Test
    void ch5PolitikYukselisReachableViaRealGuiCommandRulesDeterministicAndWithRandomEvents() {
        // 1. CLI / core rule (0 commands): same 17 choices MUST NOT hit POLİTİK YÜKSELİŞ.
        SimResult cli = runChapter5(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, Map.of(), null, false);
        assertEquals(TITLE_TARIHSEL_GERCEKLIK, cli.endingTitle());
        assertEquals(17, cli.ankara());
        assertEquals(14, cli.kurmay());

        // 2. 3D GUI BALANCED 5-EP schedule (1 start + 4 periodic grants, 1 unused grant left at i=15).
        SimResult gui5 = runChapter5(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule5Ep(), null, true);
        assertEquals(TITLE_POLITIK_YUKSELIS, gui5.endingTitle());
        assertEquals(18, gui5.ankara());
        assertEquals(18, gui5.kurmay());
        assertEquals(30, gui5.bolge(), "bolge=30<35 guarantees EFSANEVİ ZAFER cannot preempt");
        assertEquals(5, gui5.epSpentTotal());
        assertEquals(1, gui5.epRemaining(), "1 unused periodic grant remains from i=15 under BALANCED (6 total - 5 spent)");

        // 3. 3D GUI BALANCED 6-EP schedule (1 start + 5 periodic grants at i=3,6,9,12,15).
        SimResult gui6 = runChapter5(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule6Ep(), null, true);
        assertEquals(TITLE_POLITIK_YUKSELIS, gui6.endingTitle());
        assertEquals(18, gui6.ankara());
        assertEquals(19, gui6.kurmay());
        assertEquals(20, gui6.tsk());
        assertEquals(20, gui6.halk());
        assertEquals(19, gui6.moral());
        assertEquals(30, gui6.bolge());
        assertEquals(6, gui6.epSpentTotal());
        assertEquals(0, gui6.epRemaining());

        // 4. Minimal 3-EP witness (no-event proof only; documented as fragile under Chapter5Events).
        SimResult gui3 = runChapter5(TRACK1_MIN3_CHOICES, DifficultyMode.BALANCED, buildScheduleMin3Ep(), null, false);
        assertEquals(TITLE_POLITIK_YUKSELIS, gui3.endingTitle());
        assertEquals(18, gui3.ankara());
        assertEquals(18, gui3.kurmay());
        assertEquals(3, gui3.epSpentTotal());

        // 5. Real stochastic Chapter5Events repeatability + high success rate on 6-EP witness.
        Map<String, Integer> c1 = trialStats(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule6Ep(), 20261226L, 500);
        Map<String, Integer> c2 = trialStats(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule6Ep(), 20261226L, 500);
        assertEquals(c1, c2, "Seeded Chapter5Events trials must be bit-reproducible");
        int hits = c1.getOrDefault(TITLE_POLITIK_YUKSELIS, 0);
        assertTrue(hits >= 475, "Expected >=95% hit rate on robust 6-EP Track 1 witness, got " + hits + "/500: " + c1);
    }

    @Test
    void ch5YalnizKurtIrreducibleLowerBoundHoldsAcrossAllTracksEventsAndGuiCommands() {
        // 1. No CommandActionEngine.applyToCh5 action can decrease kurmayDestegi or ankaraDestegi.
        for (CommandActionEngine.ActionType act : CommandActionEngine.ActionType.values()) {
            IndikatorlerCh5 ind = new IndikatorlerCh5();
            ind.setSessizMod(true);
            ind.setPkkGucu(10); ind.setHalkDestegi(10); ind.setAskerMorali(10);
            ind.setAnkaraDestegi(10); ind.setKurmayDestegi(15); ind.setTskGucu(10); ind.setBolgeHakimiyeti(20);
            CommandActionEngine.applyToCh5(act, ind, "Hakkari");
            assertTrue(ind.getKurmayDestegi() >= 15, act + " decreased kurmayDestegi");
            assertTrue(ind.getAnkaraDestegi() >= 10, act + " decreased ankaraDestegi");
        }

        // 2. No Chapter5Events outcome (0..4) modifies kurmayDestegi, ankaraDestegi, or bolgeHakimiyeti.
        PrintStream sink = new PrintStream(new ByteArrayOutputStream(), false, StandardCharsets.UTF_8);
        PrintStream prev = System.out;
        try {
            GameUI.setActive(new ScriptedGui());
            for (int e = 0; e < Chapter5Events.Events.length; e++) {
                System.setOut(sink);
                IndikatorlerCh5 ind = new IndikatorlerCh5();
                ind.setSessizMod(true);
                ind.setPkkGucu(10); ind.setHalkDestegi(10); ind.setAskerMorali(10);
                ind.setAnkaraDestegi(10); ind.setKurmayDestegi(15); ind.setTskGucu(10); ind.setBolgeHakimiyeti(20);
                new Chapter5Events(e).oynat(ind, e);
                assertEquals(15, ind.getKurmayDestegi(), "ev" + e + " changed kurmayDestegi");
                assertEquals(10, ind.getAnkaraDestegi(), "ev" + e + " changed ankaraDestegi");
                assertEquals(20, ind.getBolgeHakimiyeti(), "ev" + e + " changed bolgeHakimiyeti");
            }
        } finally {
            System.setOut(prev);
            GameUI.resetCli();
        }

        // 3. Live minimizing witnesses hit exact lower bounds: T1=10, T2=11, T3=10 (all > 8).
        SimResult m1 = runChapter5(TRACK1_MIN_KURMAY_CHOICES, DifficultyMode.BALANCED, Map.of(), null, false);
        SimResult m2 = runChapter5(TRACK2_MIN_KURMAY_CHOICES, DifficultyMode.BALANCED, Map.of(), null, false);
        SimResult m3 = runChapter5(TRACK3_MIN_KURMAY_CHOICES, DifficultyMode.BALANCED, Map.of(), null, false);
        SimResult nm = runChapter5(TRACK1_NONMASKED_A8_CHOICES, DifficultyMode.BALANCED, Map.of(), null, false);
        assertEquals(10, m1.kurmay(), "Track 1 min kurmay");
        assertEquals(11, m2.kurmay(), "Track 2 min kurmay");
        assertEquals(10, m3.kurmay(), "Track 3 min kurmay (RNG-invariant: A=4<=8 blocks T17 bonus)");
        assertTrue(m3.ankara() <= 8, "Track 3 ankara<=8 is reachable simultaneously with kurmay=10: A=" + m3.ankara());
        assertEquals(TITLE_TARIHSEL_GERCEKLIK, m1.endingTitle(), "Track 1 kurmay=10 reaches TAR");
        assertTrue(nm.ankara() <= 8 && nm.kurmay() == 12 && TITLE_TARIHSEL_GERCEKLIK.equals(nm.endingTitle()),
                "Track 1 non-masked witness proves A<=8 reaches TAR without higher-priority masking");

        // 4. Exhaustive cross-check via M2BEndingPathFinder across all 20,928 leaf paths.
        M2BEndingPathFinder.Ch5AnalysisResult res = M2BEndingPathFinder.runCh5AnalysisOnly(20261226L, 200);
        assertEquals(3, res.trackBounds().size());
        int globalMinK = Integer.MAX_VALUE;
        for (M2BEndingPathFinder.Ch5TrackBounds tb : res.trackBounds()) {
            globalMinK = Math.min(globalMinK, tb.minStatsNoEvents().get("kurmayDestegi"));
        }
        assertEquals(10, globalMinK, "Global minimum kurmayDestegi across all 20,928 leaf paths must be 10 (> 8)");
        M2BEndingPathFinder.EndingEntry yalniz = res.entries().stream()
                .filter(e -> "ch5_yalniz_kurt".equals(e.canonicalId()))
                .findFirst().orElseThrow();
        assertEquals("MATHEMATICALLY_UNREACHABLE", yalniz.status());
    }

    /** Proof artifact generator (zero PII): emits witness CSV + JSON summary. */
    public static void main(String[] args) throws Exception {
        String outDirStr = null;
        for (String a : args) {
            if (a != null && a.startsWith("--out=")) {
                outDirStr = a.substring("--out=".length()).trim();
            }
        }
        if (outDirStr == null || outDirStr.isEmpty()) {
            throw new IllegalArgumentException("Usage: --out=<directory>");
        }
        Path outDir = Path.of(outDirStr);
        Files.createDirectories(outDir);
        MuzikKutusu.setSesEtkin(false);
        MuzikKutusu.setCleanAudioOnly(true);

        SimResult cli = runChapter5(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, Map.of(), null, false);
        SimResult gui5 = runChapter5(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule5Ep(), null, true);
        SimResult gui6 = runChapter5(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule6Ep(), null, true);
        SimResult gui3 = runChapter5(TRACK1_MIN3_CHOICES, DifficultyMode.BALANCED, buildScheduleMin3Ep(), null, false);

        Map<String, Integer> s6a = trialStats(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule6Ep(), 20261226L, 5000);
        Map<String, Integer> s6b = trialStats(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule6Ep(), 20280909L, 5000);
        Map<String, Integer> s5a = trialStats(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule5Ep(), 20261226L, 5000);
        Map<String, Integer> s5b = trialStats(TRACK1_POLITIK_CHOICES, DifficultyMode.BALANCED, buildSchedule5Ep(), 20280909L, 5000);
        Map<String, Integer> s3a = trialStats(TRACK1_MIN3_CHOICES, DifficultyMode.BALANCED, buildScheduleMin3Ep(), 20261226L, 5000);
        Map<String, Integer> s3b = trialStats(TRACK1_MIN3_CHOICES, DifficultyMode.BALANCED, buildScheduleMin3Ep(), 20280909L, 5000);

        SimResult m1 = runChapter5(TRACK1_MIN_KURMAY_CHOICES, DifficultyMode.BALANCED, Map.of(), null, false);
        SimResult m2 = runChapter5(TRACK2_MIN_KURMAY_CHOICES, DifficultyMode.BALANCED, Map.of(), null, false);
        SimResult m3 = runChapter5(TRACK3_MIN_KURMAY_CHOICES, DifficultyMode.BALANCED, Map.of(), null, false);

        StringBuilder csv = new StringBuilder();
        csv.append("turnIndex0,turn1Based,epBefore,epGranted,commandExecuted,epAfterCommand,choice1Based,randomEvent,pkk,halk,moral,ankara,kurmay,tsk,bolge\n");
        for (RunStep s : gui6.trace()) {
            csv.append(s.turnIndex0()).append(',').append(s.turn1Based()).append(',')
                    .append(s.epBefore()).append(',').append(s.epGrantedThisTurn()).append(',')
                    .append(s.commandExecuted()).append(',').append(s.epAfterCommand()).append(',')
                    .append(s.choice1Based()).append(',').append(s.randomEventFired()).append(',')
                    .append(s.pkk()).append(',').append(s.halk()).append(',').append(s.moral()).append(',')
                    .append(s.ankara()).append(',').append(s.kurmay()).append(',')
                    .append(s.tsk()).append(',').append(s.bolge()).append('\n');
        }
        Files.writeString(outDir.resolve("ch5_politik_yukselis_witness_trace.csv"), csv.toString(), StandardCharsets.UTF_8);

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"task\": \"M2-B-D1\",\n");
        json.append("  \"guiEpGrantIndices\": ").append(Arrays.toString(GRANT_INDICES)).append(",\n");
        json.append("  \"cliEndingsReachableOutOf42\": 40,\n");
        json.append("  \"guiProductionLogicEndingsReachableOutOf42\": 41,\n");
        json.append("  \"interactiveJavaFxClickThrough\": \"DOĞRULANMADI\",\n");
        json.append("  \"politikYukselis\": {\n");
        json.append("    \"choicesTrack1Robust\": ").append(Arrays.toString(TRACK1_POLITIK_CHOICES)).append(",\n");
        json.append("    \"choicesTrack1Min3Ep\": ").append(Arrays.toString(TRACK1_MIN3_CHOICES)).append(",\n");
        json.append("    \"cliSameChoicesEnding\": \"").append(cli.endingTitle()).append("\",\n");
        json.append("    \"cliSameChoicesStats\": ").append(statsJson(cli)).append(",\n");
        json.append("    \"gui6EpNoEventEnding\": \"").append(gui6.endingTitle()).append("\",\n");
        json.append("    \"gui6EpNoEventStats\": ").append(statsJson(gui6)).append(",\n");
        json.append("    \"gui6EpSeed20261226Hits\": ").append(s6a.getOrDefault(TITLE_POLITIK_YUKSELIS, 0)).append(",\n");
        json.append("    \"gui6EpSeed20280909Hits\": ").append(s6b.getOrDefault(TITLE_POLITIK_YUKSELIS, 0)).append(",\n");
        json.append("    \"gui5EpNoEventEnding\": \"").append(gui5.endingTitle()).append("\",\n");
        json.append("    \"gui5EpSeed20261226Hits\": ").append(s5a.getOrDefault(TITLE_POLITIK_YUKSELIS, 0)).append(",\n");
        json.append("    \"gui5EpSeed20280909Hits\": ").append(s5b.getOrDefault(TITLE_POLITIK_YUKSELIS, 0)).append(",\n");
        json.append("    \"gui3EpMinNoEventEnding\": \"").append(gui3.endingTitle()).append("\",\n");
        json.append("    \"gui3EpSeed20261226Hits\": ").append(s3a.getOrDefault(TITLE_POLITIK_YUKSELIS, 0)).append(",\n");
        json.append("    \"gui3EpSeed20280909Hits\": ").append(s3b.getOrDefault(TITLE_POLITIK_YUKSELIS, 0)).append(",\n");
        json.append("    \"trialsPerSeed\": 5000\n");
        json.append("  },\n");
        json.append("  \"yalnizKurt\": {\n");
        json.append("    \"statusCli\": \"MATHEMATICALLY_UNREACHABLE\",\n");
        json.append("    \"statusGui\": \"MATHEMATICALLY_UNREACHABLE\",\n");
        json.append("    \"requiredCondition\": \"kurmayDestegi <= 8 && ankaraDestegi <= 8\",\n");
        json.append("    \"track1MinKurmay\": ").append(m1.kurmay()).append(",\n");
        json.append("    \"track2MinKurmay\": ").append(m2.kurmay()).append(",\n");
        json.append("    \"track3MinKurmay\": ").append(m3.kurmay()).append(",\n");
        json.append("    \"globalMinKurmay\": 10,\n");
        json.append("    \"track1WitnessWithKurmay10Stats\": ").append(statsJson(m1)).append(",\n");
        json.append("    \"track1WitnessWithKurmay10Ending\": \"").append(m1.endingTitle()).append("\",\n");
        json.append("    \"track3WitnessWithKurmay10AnkaraLe8Stats\": ").append(statsJson(m3)).append(",\n");
        json.append("    \"track3WitnessWithKurmay10AnkaraLe8Ending\": \"").append(m3.endingTitle()).append("\"\n");
        json.append("  }\n");
        json.append("}\n");
        Files.writeString(outDir.resolve("ch5_gui_vs_cli_proof.json"), json.toString(), StandardCharsets.UTF_8);

        System.out.println("WROTE_M2BD1_PROOF=OK gui6=" + gui6.endingTitle()
                + " s6a=" + s6a.getOrDefault(TITLE_POLITIK_YUKSELIS, 0) + "/5000"
                + " s6b=" + s6b.getOrDefault(TITLE_POLITIK_YUKSELIS, 0) + "/5000"
                + " s5a=" + s5a.getOrDefault(TITLE_POLITIK_YUKSELIS, 0) + "/5000"
                + " s5b=" + s5b.getOrDefault(TITLE_POLITIK_YUKSELIS, 0) + "/5000"
                + " s3a=" + s3a.getOrDefault(TITLE_POLITIK_YUKSELIS, 0) + "/5000"
                + " s3b=" + s3b.getOrDefault(TITLE_POLITIK_YUKSELIS, 0) + "/5000"
                + " minK=" + m1.kurmay() + "," + m2.kurmay() + "," + m3.kurmay());
    }

    private static String statsJson(SimResult r) {
        return String.format(Locale.ROOT,
                "{\"pkk\":%d,\"halk\":%d,\"moral\":%d,\"ankara\":%d,\"kurmay\":%d,\"tsk\":%d,\"bolge\":%d}",
                r.pkk(), r.halk(), r.moral(), r.ankara(), r.kurmay(), r.tsk(), r.bolge());
    }
}
