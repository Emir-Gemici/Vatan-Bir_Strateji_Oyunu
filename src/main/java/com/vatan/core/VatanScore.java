package com.vatan.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * VATAN original procedural orchestral score facade (Java 21, 22,050 Hz mono signed 16-bit PCM).
 * The demo compiles just the first bank and the shared theme and effects.
 *
 * Contract:
 * - {@link #keys()} lists every key backed by classes present on the runtime classpath.
 * - {@link #render(short[], int)} continues seamlessly across consecutive calls.
 * - Looping keys ({@code menu}, {@code ch1..ch5}, {@code route:*}) wrap cleanly at {@link #loopFrames()}.
 * - One-shot cues ({@code fx:*}, {@code ending:*}) complete cleanly into silence at {@link #loopFrames()}.
 */
public final class VatanScore {
    private static List<VatanScoreCore.ChapterBank> banks() {
        return List.of(new VatanScoreCh1(), new VatanScoreCh2(), new VatanScoreCh3(),
                new VatanScoreCh4(), new VatanScoreCh5());
    }

    private static final String[] BASE_KEYS = {
            "menu",
            "menu:divan",
            "menu:atlas",
            "fx:conflict",
            "fx:defeat",
            "fx:choice"
    };

    private static final Map<String, VatanScoreCore.ChapterBank> KEY_TO_BANK = discoverBanks();
    private static final String[] AVAILABLE_KEYS = buildAvailableKeys();

    private final VatanScoreCore.Score score;

    public static String[] keys() {
        return AVAILABLE_KEYS.clone();
    }

    public VatanScore(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Score key must not be blank");
        }
        String k = key.trim().toLowerCase(Locale.ROOT);
        if ("menu".equals(k)) {
            this.score = MenuTheme.build();
        } else if ("menu:divan".equals(k)) {
            this.score = MenuTheme.buildDivan();
        } else if ("menu:atlas".equals(k)) {
            this.score = MenuTheme.buildAtlas();
        } else if ("fx:conflict".equals(k)) {
            this.score = buildFxConflict();
        } else if ("fx:defeat".equals(k)) {
            this.score = buildFxDefeat();
        } else if ("fx:choice".equals(k)) {
            this.score = buildFxChoice();
        } else {
            VatanScoreCore.ChapterBank bank = KEY_TO_BANK.get(k);
            if (bank == null) {
                throw new IllegalArgumentException("Unknown or unavailable score key: " + k);
            }
            this.score = bank.build(k);
        }
    }

    public void render(short[] pcm, int frames) {
        if (pcm == null || frames <= 0) return;
        score.render(pcm, frames);
    }

    public int loopFrames() {
        return score.loopFrames();
    }

    private static Map<String, VatanScoreCore.ChapterBank> discoverBanks() {
        Map<String, VatanScoreCore.ChapterBank> map = new LinkedHashMap<>();
        for (var bank : banks()) {
            for (String key : bank.keys()) {
                if (map.putIfAbsent(key.toLowerCase(Locale.ROOT), bank) != null) {
                    throw new IllegalStateException("Duplicate score cue " + key);
                }
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static String[] buildAvailableKeys() {
        List<String> list = new ArrayList<>();
        Collections.addAll(list, BASE_KEYS);
        list.addAll(KEY_TO_BANK.keySet());
        return list.toArray(String[]::new);
    }



    /** fx:conflict — crisp 2.6 s Phrygian battle sting: double low drum, rim roll, fierce horn stab & shimmer. */
    private static VatanScoreCore.Score buildFxConflict() {
        double e2 = 82.41;
        double e3 = 164.81;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(2.6, false, 0.28, 0.65, 0.96);

        b.percBar(0.0, 0.11, "DD.tTttD..S..", 0.56);
        b.note(0.0, 0.95, VatanScoreCore.degFreq(e2, ph, 0), 0.52, VatanScoreCore.INST_DRUM_LOW, 0.85, 0, 0);
        b.note(0.42, 0.85, VatanScoreCore.degFreq(e2, ph, 1), 0.44, VatanScoreCore.INST_DRUM_LOW, 0.72, 0, 0);
        b.chord(0.06, 0.75, e3, ph, new int[]{0, 1, 4}, 0.46, VatanScoreCore.INST_HORN, 0.88);
        b.chord(0.75, 1.15, e3, ph, new int[]{0, 4, 7}, 0.42, VatanScoreCore.INST_STRINGS, 0.78);
        b.phrase(0.2, 0.22, e3 * 2, ph, new int[]{4, 2, 1, 0}, new double[]{1.0, 0.8, 1.0, 3.0},
                new double[]{0.34, 0.36, 0.38, 0.28}, VatanScoreCore.INST_HORN, 0.82);
        b.note(0.18, 2.1, 2900.0, 0.20, VatanScoreCore.INST_SHIMMER, 0.85, 0, 0);
        return b.build();
    }

    /** fx:defeat — solemn 3.8 s lament: low toll, descending cello phrase, breathy fading ney sigh. */
    private static VatanScoreCore.Score buildFxDefeat() {
        double d2 = 73.42;
        double d3 = 146.83;
        double[] kurdi = VatanScoreCore.SCALE_KURDI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(3.8, false, 0.40, 0.78, 0.90);

        b.note(0.0, 1.6, 54.0, 0.48, VatanScoreCore.INST_DRUM_LOW, 0.32, 0, 0);
        b.note(1.75, 1.5, 49.0, 0.32, VatanScoreCore.INST_DRUM_LOW, 0.25, 0, 0);
        b.chord(0.05, 3.5, d2, kurdi, new int[]{0, 4}, 0.28, VatanScoreCore.INST_CHOIR, 0.24);
        b.phrase(0.15, 0.55, d3, kurdi,
                new int[]{4, 3, 2, 1, 0},
                new double[]{1.2, 0.9, 1.0, 1.2, 2.2},
                new double[]{0.44, 0.40, 0.38, 0.34, 0.28},
                VatanScoreCore.INST_CELLO, 0.36);
        b.phrase(1.4, 0.58, d3 * 2, kurdi,
                new int[]{2, 1, 0},
                new double[]{1.0, 1.2, 1.8},
                new double[]{0.22, 0.18, 0.12},
                VatanScoreCore.INST_NEY, 0.35);
        return b.build();
    }

    /** fx:choice — crisp 0.58 s wax-seal tap and crystalline ascending kanun/ud fifth. */
    private static VatanScoreCore.Score buildFxChoice() {
        double d4 = 293.66;
        double[] rast = VatanScoreCore.SCALE_RAST;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(0.58, false, 0.22, 0.55, 0.88);

        b.note(0.0, 0.08, 220.0, 0.24, VatanScoreCore.INST_DRUM_RIM, 0.52, 0, 0);
        b.note(0.01, 0.48, VatanScoreCore.degFreq(d4, rast, 0), 0.30, VatanScoreCore.INST_UD, 0.65, 0, 0);
        b.note(0.075, 0.46, VatanScoreCore.degFreq(d4, rast, 4), 0.32, VatanScoreCore.INST_KANUN, 0.78, 0, 0);
        b.note(0.145, 0.40, VatanScoreCore.degFreq(d4, rast, 7), 0.20, VatanScoreCore.INST_KANUN, 0.82, 0, 0);
        return b.build();
    }
}
