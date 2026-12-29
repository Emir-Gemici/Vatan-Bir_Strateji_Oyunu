package com.vatan.core;

/**
 * Chapter 5 (1993–1995 Hakkari high-altitude winter frontier) original procedural score bank.
 * Uses canonical ending IDs from KABUL.md / ending_inventory.md (see NOTES.md for END_1..END_7 mapping).
 * Excluded cleanly in Demo builds.
 */
final class VatanScoreCh5 implements VatanScoreCore.ChapterBank {
    private static final String[] KEYS = {
            "ch5",
            "ch5:cilo",
            "ch5:devriye",
            "ch5:tugay",
            "ending:ch5:ch5_efsanevi_zafer",
            "ending:ch5:ch5_askeri_hezimet",
            "ending:ch5:ch5_halk_isyani",
            "ending:ch5:ch5_politik_yukselis",
            "ending:ch5:ch5_terorun_yukselisi",
            "ending:ch5:ch5_yalniz_kurt",
            "ending:ch5:ch5_tarihsel_gerceklik"
    };

    @Override
    public String[] keys() {
        return KEYS;
    }

    @Override
    public VatanScoreCore.Score build(String key) {
        return switch (key) {
            case "ch5" -> themeCh5();
            case "ch5:cilo" -> themeCilo();
            case "ch5:devriye" -> themeDevriye();
            case "ch5:tugay" -> themeTugay();
            case "ending:ch5:ch5_efsanevi_zafer" -> endEfsaneviZafer();
            case "ending:ch5:ch5_askeri_hezimet" -> endAskeriHezimet();
            case "ending:ch5:ch5_halk_isyani" -> endHalkIsyani();
            case "ending:ch5:ch5_politik_yukselis" -> endPolitikYukselis();
            case "ending:ch5:ch5_terorun_yukselisi" -> endTerorunYukselisi();
            case "ending:ch5:ch5_yalniz_kurt" -> endYalnizKurt();
            case "ending:ch5:ch5_tarihsel_gerceklik" -> endTarihselGerceklik();
            default -> throw new IllegalArgumentException("Unknown Ch5 score key: " + key);
        };
    }

    /** ch5 — taut modern high-altitude night watch in D Kurdi/Dorian (16.0 s seamless loop). */
    private static VatanScoreCore.Score themeCh5() {
        double d2 = 73.42;
        double d3 = 146.83;
        double[] kurdi = VatanScoreCore.SCALE_KURDI;
        double[] dor = VatanScoreCore.SCALE_DORIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(16.0, true, 0.36, 0.76, 0.92);

        // Cold Hakkari ridge wind texture
        b.note(0.0, 16.0, 420.0, 0.11, VatanScoreCore.INST_WIND, 0.52, 0, 0);

        // Restrained tactical timpani heartbeat & muted rim clicks (8 bars * 2.0 s = 16.0 s)
        for (int bar = 0; bar < 8; bar++) {
            b.percBar(bar * 2.0, 0.25, bar % 2 == 0 ? "D..d..t." : "D...t.d.", bar >= 4 ? 0.28 : 0.20);
        }

        // Driving low cello ostinato motif (disciplined, modern, unsentimental)
        int[] ost = {0, 0, 4, 3, 1, 0, 3, 1};
        for (int bar = 0; bar < 8; bar++) {
            double[] sc = bar >= 4 ? dor : kurdi;
            b.phrase(bar * 2.0, 0.5, d2, sc,
                    new int[]{ost[bar % 8], 0, 4, ost[(bar + 3) % 8]},
                    new double[]{1.0, 1.0, 1.0, 1.0},
                    new double[]{0.28, 0.22, 0.26, 0.22},
                    VatanScoreCore.INST_CELLO, 0.44);
        }

        // Cold high horn horizon call
        b.phrase(1.0, 0.50, d3, kurdi,
                new int[]{4, 3, 1, 0, 4, 5, 4},
                new double[]{2.2, 1.5, 1.5, 2.8, 2.0, 1.6, 3.0},
                new double[]{0.30, 0.28, 0.26, 0.24, 0.30, 0.32, 0.26},
                VatanScoreCore.INST_HORN, 0.46);

        // Lonely distant reed flute answer
        b.phrase(9.0, 0.52, d3 * 2, dor,
                new int[]{2, 1, 0, 4, 2, 0},
                new double[]{1.8, 1.4, 2.2, 1.6, 1.6, 3.2},
                new double[]{0.24, 0.22, 0.20, 0.24, 0.22, 0.18},
                VatanScoreCore.INST_NEY, 0.42);
        return b.build();
    }

    /** ch5:cilo — 48.0 s Cilo glacier night watch in C# Dorian / Phrygian (16 bars × 3.0 s). */
    private static VatanScoreCore.Score themeCilo() {
        double cs2 = 69.30;
        double cs3 = 138.59;
        double cs4 = 277.18;
        double[] dor = VatanScoreCore.SCALE_DORIAN;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(48.0, true, 0.42, 0.79, 0.89);

        // Cold alpine ridge wind throughout
        b.note(0.0, 24.0, 460.0, 0.115, VatanScoreCore.INST_WIND, 0.52, 0, 0);
        b.note(24.0, 24.0, 440.0, 0.115, VatanScoreCore.INST_WIND, 0.50, 0, 0);

        b.chord(0.0, 12.2, cs2, dor, new int[]{0, 4}, 0.24, VatanScoreCore.INST_CELLO, 0.30);
        b.chord(12.0, 12.2, cs2, ph, new int[]{0, 1, 4}, 0.25, VatanScoreCore.INST_STRINGS, 0.36);
        b.chord(24.0, 12.2, cs2, dor, new int[]{0, 4, 7}, 0.24, VatanScoreCore.INST_CHOIR, 0.28);
        b.chord(36.0, 12.0, cs2, dor, new int[]{0, 4}, 0.22, VatanScoreCore.INST_CELLO, 0.28);

        for (int bar = 2; bar < 14; bar++) {
            b.percBar(bar * 3.0, 0.50, bar % 2 == 0 ? "D...d." : "D..t..", bar >= 6 && bar < 11 ? 0.22 : 0.16);
        }

        b.phrase(2.0 / 0.58, 0.58, cs3, dor,
                new int[]{0, 2, 3, 4, 2, 0, -1, 0},
                new double[]{2.0, 1.4, 1.5, 2.4, 1.6, 2.0, 1.5, 3.2},
                new double[]{0.29, 0.27, 0.30, 0.32, 0.28, 0.25, 0.22, 0.19},
                VatanScoreCore.INST_HORN, 0.42);
        b.phrase(21.0 / 0.58, 0.58, cs4, ph,
                new int[]{4, 3, 1, 0, 2, 1, 0},
                new double[]{2.0, 1.5, 1.6, 2.2, 1.5, 1.6, 3.4},
                new double[]{0.24, 0.22, 0.23, 0.21, 0.20, 0.18, 0.15},
                VatanScoreCore.INST_NEY, 0.40);
        b.arp(34.0, 0.62, 2.4, cs3, dor, new int[]{0, 4, 2, 0}, 0.11, VatanScoreCore.INST_UD, 0.40);
        return b.build();
    }

    /** ch5:devriye — 44.0 s ridge patrol tactical pulse in E Kurdi / Dorian (11 bars × 4.0 s). */
    private static VatanScoreCore.Score themeDevriye() {
        double e2 = 82.41;
        double e3 = 164.81;
        double e4 = 329.63;
        double[] ku = VatanScoreCore.SCALE_KURDI;
        double[] dor = VatanScoreCore.SCALE_DORIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(44.0, true, 0.35, 0.74, 0.90);

        b.note(0.0, 16.0, 380.0, 0.08, VatanScoreCore.INST_WIND, 0.46, 0, 0);
        b.note(32.0, 12.0, 380.0, 0.08, VatanScoreCore.INST_WIND, 0.46, 0, 0);

        // Disciplined patrol pulse & low cello ostinato (11 bars × 4.0 s = 44.0 s)
        int[] ost = {0, 0, 4, 3, 1, 0, 3, 4};
        for (int bar = 0; bar < 11; bar++) {
            double[] sc = (bar >= 5 && bar < 8) ? dor : ku;
            b.percBar(bar * 4.0, 0.50, bar % 2 == 0 ? "D..t.d.t" : "D.t.d.Tt", bar < 1 || bar >= 10 ? 0.18 : 0.27);
            b.phrase(bar * 4.0 / 0.50, 0.50, e2, sc,
                    new int[]{ost[bar % 8], 0, 4, ost[(bar + 2) % 8], 0, 1, 0, 4},
                    new double[]{1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0},
                    new double[]{0.27, 0.21, 0.25, 0.22, 0.26, 0.20, 0.23, 0.21},
                    VatanScoreCore.INST_CELLO, 0.44);
        }

        b.phrase(4.4 / 0.52, 0.52, e3, ku,
                new int[]{4, 3, 1, 0, 4, 5, 4, 1, 0},
                new double[]{1.8, 1.2, 1.4, 2.0, 1.6, 1.4, 1.8, 1.4, 2.8},
                new double[]{0.30, 0.29, 0.27, 0.26, 0.31, 0.33, 0.29, 0.25, 0.22},
                VatanScoreCore.INST_HORN, 0.48);
        b.phrase(22.0 / 0.54, 0.54, e4, dor,
                new int[]{2, 1, 0, 4, 2, 1, 0},
                new double[]{1.8, 1.4, 1.8, 1.6, 1.6, 1.5, 3.2},
                new double[]{0.24, 0.22, 0.21, 0.24, 0.22, 0.19, 0.16},
                VatanScoreCore.INST_NEY, 0.42);
        return b.build();
    }

    /** ch5:tugay — 42.0 s brigade HQ resolve & dawn briefing in A Buselik / Kurdi (14 bars × 3.0 s). */
    private static VatanScoreCore.Score themeTugay() {
        double a2 = 110.00;
        double a3 = 220.00;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        double[] ku = VatanScoreCore.SCALE_KURDI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(42.0, true, 0.36, 0.74, 0.90);

        for (int bar = 0; bar < 14; bar++) {
            b.percBar(bar * 3.0, 0.375, bar % 2 == 0 ? "D..t.d.." : "D.t.T.t.", bar < 2 || bar >= 12 ? 0.16 : 0.24);
        }

        b.chord(0.0, 6.2, a2, ku, new int[]{0, 4}, 0.24, VatanScoreCore.INST_CELLO, 0.38);
        b.chord(6.0, 6.2, a2, ku, new int[]{0, 4, 7}, 0.25, VatanScoreCore.INST_STRINGS, 0.46);
        b.chord(12.0, 6.2, a2, bu, new int[]{0, 2, 4}, 0.26, VatanScoreCore.INST_STRINGS, 0.54);
        b.chord(18.0, 6.2, a2, bu, new int[]{3, 5, 7}, 0.27, VatanScoreCore.INST_CHOIR, 0.48);
        b.chord(24.0, 6.2, a2, bu, new int[]{0, 4, 7}, 0.26, VatanScoreCore.INST_STRINGS, 0.52);
        b.chord(30.0, 6.2, a2, ku, new int[]{0, 4, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(36.0, 6.0, a2, ku, new int[]{0, 4}, 0.21, VatanScoreCore.INST_CELLO, 0.32);

        b.phrase(1.4 / 0.50, 0.50, a3, ku,
                new int[]{0, 1, 3, 4, 3, 1, 0, 4},
                new double[]{1.5, 1.2, 1.4, 2.0, 1.3, 1.3, 1.8, 2.8},
                new double[]{0.30, 0.32, 0.34, 0.36, 0.31, 0.28, 0.27, 0.25},
                VatanScoreCore.INST_CELLO, 0.44);
        b.phrase(13.0 / 0.48, 0.48, a3, bu,
                new int[]{0, 2, 4, 5, 7, 5, 4, 2, 4},
                new double[]{1.4, 1.2, 1.8, 1.4, 2.4, 1.3, 1.5, 1.3, 2.8},
                new double[]{0.32, 0.35, 0.39, 0.37, 0.41, 0.35, 0.33, 0.30, 0.28},
                VatanScoreCore.INST_HORN, 0.62);
        b.phrase(30.5 / 0.54, 0.54, a3 * 2, ku,
                new int[]{4, 3, 1, 0},
                new double[]{1.8, 1.5, 1.8, 3.6},
                new double[]{0.24, 0.22, 0.19, 0.15},
                VatanScoreCore.INST_NEY, 0.42);
        return b.build();
    }

    /** GOOD — Legendary Victory: heroic summit brass & bowed highland fifths in A Huseyni/Buselik (9.6 s). */
    private static VatanScoreCore.Score endEfsaneviZafer() {
        double a2 = 110.00;
        double[] hu = VatanScoreCore.SCALE_HUSEYNI;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.6, false, 0.38, 0.76, 0.94);
        b.percBar(0.0, 0.28, "D.t.D.t.D.t.T.D.S.", 0.38);
        b.chord(0.0, 4.4, a2, hu, new int[]{0, 4, 7}, 0.30, VatanScoreCore.INST_STRINGS, 0.58);
        b.chord(4.2, 5.2, a2, bu, new int[]{0, 2, 4, 7}, 0.34, VatanScoreCore.INST_CHOIR, 0.58);
        b.phrase(0.15, 0.40, a2 * 2, hu,
                new int[]{0, 4, 5, 6, 7},
                new double[]{1.4, 1.4, 1.2, 1.8, 3.2},
                new double[]{0.34, 0.38, 0.42, 0.44, 0.46},
                VatanScoreCore.INST_HORN, 0.74);
        b.phrase(4.2, 0.42, a2 * 2, bu,
                new int[]{4, 6, 7, 9, 7},
                new double[]{1.5, 1.2, 1.8, 2.0, 4.2},
                new double[]{0.36, 0.40, 0.44, 0.42, 0.36},
                VatanScoreCore.INST_HORN, 0.80);
        return b.build();
    }

    /** BAD — Military Defeat: stark low bass toll & descending G Phrygian collapse (8.8 s). */
    private static VatanScoreCore.Score endAskeriHezimet() {
        double g2 = 98.00;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(8.8, false, 0.42, 0.80, 0.90);
        b.note(0.0, 8.4, 240.0, 0.11, VatanScoreCore.INST_WIND, 0.30, 0, 0);
        b.note(0.0, 2.2, 50.0, 0.44, VatanScoreCore.INST_DRUM_LOW, 0.28, 0, 0);
        b.note(3.2, 2.2, 46.0, 0.36, VatanScoreCore.INST_DRUM_LOW, 0.24, 0, 0);
        b.chord(0.0, 8.2, g2 * 0.5, ph, new int[]{0, 1, 4}, 0.28, VatanScoreCore.INST_CELLO, 0.32);
        b.phrase(0.4, 0.62, g2 * 2, ph,
                new int[]{4, 3, 1, 0, -1, -3},
                new double[]{1.5, 1.5, 1.6, 2.0, 2.2, 3.8},
                new double[]{0.36, 0.32, 0.30, 0.28, 0.22, 0.16},
                VatanScoreCore.INST_HORN, 0.42);
        return b.build();
    }

    /** BAD — Popular Revolt: restless 7/8 frame-drum agitation & tense minor winds in F Kurdi (9.0 s). */
    private static VatanScoreCore.Score endHalkIsyani() {
        double f2 = 87.31;
        double[] ku = VatanScoreCore.SCALE_KURDI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.0, false, 0.32, 0.70, 0.92);
        for (int bar = 0; bar < 4; bar++) {
            b.percBar(bar * 2.1, 0.30, "D.t.T.t", 0.36);
        }
        b.chord(0.0, 8.6, f2, ku, new int[]{0, 1, 4}, 0.28, VatanScoreCore.INST_STRINGS, 0.54);
        b.phrase(0.2, 0.36, f2 * 2, ku,
                new int[]{0, 1, 0, 3, 2, 1, 0, 4, 3, 1, 0},
                new double[]{1.5, 1.5, 2.0, 1.5, 1.5, 2.0, 2.0, 1.5, 2.0, 2.0, 4.0},
                new double[]{0.32, 0.34, 0.30, 0.38, 0.34, 0.30, 0.28, 0.36, 0.30, 0.26, 0.22},
                VatanScoreCore.INST_NEY, 0.56);
        return b.build();
    }

    /** GOOD — Political Ascent: crisp ceremonial Ankara snare & major sixth fanfare in Bb Buselik (8.8 s). */
    private static VatanScoreCore.Score endPolitikYukselis() {
        double bb2 = 116.54;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(8.8, false, 0.30, 0.68, 0.92);
        for (int bar = 0; bar < 4; bar++) {
            b.percBar(bar * 1.9, 0.2375, bar == 3 ? "D.tTD.S." : "D.t.T.tt", 0.30);
        }
        b.chord(0.0, 8.4, bb2, bu, new int[]{0, 2, 4, 5}, 0.28, VatanScoreCore.INST_STRINGS, 0.62);
        b.phrase(0.1, 0.42, bb2 * 2, bu,
                new int[]{0, 2, 4, 5, 4, 7, 5, 4, 7},
                new double[]{1.0, 1.0, 1.5, 1.5, 1.2, 2.0, 1.2, 1.5, 4.0},
                new double[]{0.32, 0.34, 0.38, 0.40, 0.36, 0.44, 0.36, 0.34, 0.32},
                VatanScoreCore.INST_HORN, 0.74);
        return b.build();
    }

    /** BAD — Surge of Terror: dark dissonant pulse & tense C Phrygian alarm swells (8.6 s). */
    private static VatanScoreCore.Score endTerorunYukselisi() {
        double c2 = 65.41;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(8.6, false, 0.34, 0.74, 0.92);
        for (int bar = 0; bar < 5; bar++) {
            b.percBar(bar * 1.6, 0.20, "DD.t.d.T", 0.38);
        }
        b.chord(0.0, 4.2, c2, ph, new int[]{0, 1, 3}, 0.32, VatanScoreCore.INST_CELLO, 0.46);
        b.chord(3.8, 4.5, c2 * 2, ph, new int[]{0, 1, 4}, 0.32, VatanScoreCore.INST_STRINGS, 0.70);
        b.phrase(0.4, 0.48, c2 * 4, ph,
                new int[]{4, 3, 4, 1, 0, 1, 0},
                new double[]{1.2, 1.0, 1.4, 1.4, 1.8, 1.4, 3.8},
                new double[]{0.32, 0.34, 0.36, 0.38, 0.32, 0.28, 0.22},
                VatanScoreCore.INST_HORN, 0.72);
        b.note(0.0, 3.0, 3100.0, 0.16, VatanScoreCore.INST_SHIMMER, 0.80, 0, 0);
        return b.build();
    }

    /** NEUTRAL — Lone Wolf: solitary reed flute over high winter ridge wind in E Huseyni (10.2 s). */
    private static VatanScoreCore.Score endYalnizKurt() {
        double e3 = 164.81;
        double[] hu = VatanScoreCore.SCALE_HUSEYNI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(10.2, false, 0.44, 0.82, 0.88);
        b.note(0.0, 9.8, 480.0, 0.14, VatanScoreCore.INST_WIND, 0.56, 0, 0);
        b.chord(0.0, 9.6, e3 * 0.5, hu, new int[]{0, 4}, 0.20, VatanScoreCore.INST_CELLO, 0.28);
        b.phrase(0.8, 0.60, e3 * 2, hu,
                new int[]{4, 5, 4, 2, 1, 0, 2, 0},
                new double[]{2.2, 1.4, 1.8, 1.8, 1.6, 2.0, 1.4, 2.8},
                new double[]{0.32, 0.30, 0.28, 0.26, 0.24, 0.22, 0.20, 0.14},
                VatanScoreCore.INST_NEY, 0.46);
        return b.build();
    }

    /** NEUTRAL — Historical Outcome: reflective cello-to-Dorian resolution in D Dorian (9.8 s). */
    private static VatanScoreCore.Score endTarihselGerceklik() {
        double d3 = 146.83;
        double[] dor = VatanScoreCore.SCALE_DORIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.8, false, 0.40, 0.78, 0.88);
        b.chord(0.0, 9.4, d3 * 0.5, dor, new int[]{0, 2, 4}, 0.24, VatanScoreCore.INST_STRINGS, 0.38);
        b.phrase(0.3, 0.54, d3, dor,
                new int[]{0, 2, 3, 4, 5, 4, 2, 0},
                new double[]{1.8, 1.4, 1.4, 2.0, 1.8, 1.6, 1.8, 3.8},
                new double[]{0.32, 0.34, 0.32, 0.34, 0.32, 0.28, 0.24, 0.20},
                VatanScoreCore.INST_CELLO, 0.42);
        b.phrase(2.8, 0.56, d3 * 2, dor,
                new int[]{4, 2, 1, 0},
                new double[]{2.0, 1.8, 1.8, 3.8},
                new double[]{0.22, 0.20, 0.18, 0.14},
                VatanScoreCore.INST_NEY, 0.44);
        return b.build();
    }
}
