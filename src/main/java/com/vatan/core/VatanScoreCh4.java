package com.vatan.core;

/**
 * Chapter 4 (1919–1921 Erzurum / Kars / 15th Corps / Orphans — Kâzım Karabekir)
 * original procedural score bank. Excluded cleanly in Demo builds.
 */
final class VatanScoreCh4 implements VatanScoreCore.ChapterBank {
    private static final String[] KEYS = {
            "ch4",
            "ending:ch4:batida_zafer_koprusu",
            "ending:ch4:yetimlerin_safagi",
            "ending:ch4:sark_fatihi",
            "ending:ch4:kafkas_dengesi",
            "ending:ch4:yorulan_zafer",
            "ending:ch4:sarsilan_cephe"
    };

    @Override
    public String[] keys() {
        return KEYS;
    }

    @Override
    public VatanScoreCore.Score build(String key) {
        return switch (key) {
            case "ch4" -> themeCh4();
            case "ending:ch4:batida_zafer_koprusu" -> endBatidaZaferKoprusu();
            case "ending:ch4:yetimlerin_safagi" -> endYetimlerinSafagi();
            case "ending:ch4:sark_fatihi" -> endSarkFatihi();
            case "ending:ch4:kafkas_dengesi" -> endKafkasDengesi();
            case "ending:ch4:yorulan_zafer" -> endYorulanZafer();
            case "ending:ch4:sarsilan_cephe" -> endSarsilanCephe();
            default -> throw new IllegalArgumentException("Unknown Ch4 score key: " + key);
        };
    }

    /** ch4 — 7/8 Eastern Anatolian winter dawn in A Huseyni (16.8 s seamless loop). */
    private static VatanScoreCore.Score themeCh4() {
        double a2 = 110.00;
        double a3 = 220.00;
        double[] hu = VatanScoreCore.SCALE_HUSEYNI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(16.8, true, 0.36, 0.74, 0.90);

        // Cold mountain wind bed subtly breathing beneath the 15th Corps
        b.note(0.0, 16.8, 340.0, 0.08, VatanScoreCore.INST_WIND, 0.42, 0, 0);

        // 7/8 (2+2+3) steady eastern davul pulse (8 bars * 2.1 s = 16.8 s)
        for (int bar = 0; bar < 8; bar++) {
            b.percBar(bar * 2.1, 0.30, bar % 2 == 0 ? "D.t.d.." : "D.t.T.t", bar >= 4 ? 0.24 : 0.17);
        }

        // Open fifths highland cello drone
        b.chord(0.0, 8.5, a2, hu, new int[]{0, 4}, 0.25, VatanScoreCore.INST_CELLO, 0.40);
        b.chord(8.4, 8.5, a2, hu, new int[]{0, 4, 7}, 0.27, VatanScoreCore.INST_STRINGS, 0.48);

        // Clear proud Huseyni Ney theme
        b.phrase(0.2, 0.30, a3, hu,
                new int[]{4, 5, 6, 4, 2, 3, 4, 2, 1, 0, 2, 0},
                new double[]{2.0, 2.0, 3.0, 2.0, 2.0, 1.5, 2.5, 2.0, 2.0, 3.0, 2.0, 4.0},
                new double[]{0.32, 0.36, 0.40, 0.36, 0.32, 0.30, 0.36, 0.32, 0.28, 0.28, 0.26, 0.24},
                VatanScoreCore.INST_NEY, 0.56);

        // Resilient Ud fifths answer & warm Strings soaring melody in second half
        b.arp(2.1, 0.30, 1.5, a3, hu, new int[]{0, 4, 7, 4, 2, 0}, 0.17, VatanScoreCore.INST_UD, 0.58);
        b.phrase(8.4, 0.30, a3, hu,
                new int[]{7, 6, 5, 4, 6, 4, 2, 0, 4, 2, 0},
                new double[]{2.0, 2.0, 3.0, 2.0, 2.0, 3.0, 2.0, 2.0, 2.0, 2.0, 5.0},
                new double[]{0.34, 0.32, 0.36, 0.38, 0.34, 0.32, 0.28, 0.26, 0.28, 0.24, 0.22},
                VatanScoreCore.INST_HORN, 0.54);
        b.arp(12.6, 0.30, 1.6, a3, hu, new int[]{4, 2, 1, 0, 4, 0}, 0.15, VatanScoreCore.INST_KANUN, 0.62);
        return b.build();
    }

    /** GOOD — Batida Zafer Koprusu: triumphant uniting brass bridge in D Rast (9.6 s). */
    private static VatanScoreCore.Score endBatidaZaferKoprusu() {
        double d3 = 146.83;
        double[] rast = VatanScoreCore.SCALE_RAST;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.6, false, 0.36, 0.74, 0.94);
        b.percBar(0.0, 0.30, "D.t.D.t.D.t.T.D.S.", 0.36);
        b.chord(0.0, 4.8, d3 * 0.5, rast, new int[]{0, 4, 7}, 0.30, VatanScoreCore.INST_STRINGS, 0.62);
        b.chord(4.4, 5.0, d3, rast, new int[]{0, 2, 4, 7}, 0.32, VatanScoreCore.INST_CHOIR, 0.56);
        b.phrase(0.2, 0.42, d3, rast,
                new int[]{0, 4, 5, 7, 9, 7, 5, 4, 7},
                new double[]{1.2, 1.4, 1.2, 2.0, 1.6, 1.5, 1.2, 1.4, 4.2},
                new double[]{0.34, 0.38, 0.42, 0.46, 0.44, 0.40, 0.36, 0.36, 0.34},
                VatanScoreCore.INST_HORN, 0.76);
        b.arp(3.6, 0.22, 2.6, d3 * 2, rast, new int[]{0, 2, 4, 7, 9}, 0.16, VatanScoreCore.INST_KANUN, 0.78);
        return b.build();
    }

    /** GOOD — Yetimlerin Safagi: tender radiant dawn lullaby for Karabekir's orphans in F Buselik (10.0 s). */
    private static VatanScoreCore.Score endYetimlerinSafagi() {
        double f3 = 174.61;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(10.0, false, 0.40, 0.76, 0.88);
        b.chord(0.0, 9.6, f3 * 0.5, bu, new int[]{0, 2, 4, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.56);
        b.arp(0.0, 0.36, 2.6, f3, bu, new int[]{0, 2, 4, 7, 4, 2, 0, 2, 4, 7, 9, 7}, 0.17, VatanScoreCore.INST_KANUN, 0.78);
        b.phrase(1.0, 0.52, f3 * 2, bu,
                new int[]{0, 2, 4, 2, 3, 2, 1, 0, 2, 4},
                new double[]{1.4, 1.2, 2.0, 1.2, 1.2, 1.4, 1.4, 2.0, 1.6, 3.0},
                new double[]{0.28, 0.30, 0.34, 0.30, 0.28, 0.28, 0.26, 0.24, 0.28, 0.24},
                VatanScoreCore.INST_NEY, 0.62);
        b.chord(5.0, 4.8, f3, bu, new int[]{0, 4, 7}, 0.22, VatanScoreCore.INST_CHOIR, 0.50);
        return b.build();
    }

    /** GOOD — Sark Fatihi: bold 7/8 eastern liberation anthem in G Huseyni (9.4 s). */
    private static VatanScoreCore.Score endSarkFatihi() {
        double g3 = 196.00;
        double[] hu = VatanScoreCore.SCALE_HUSEYNI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.4, false, 0.34, 0.72, 0.94);
        for (int bar = 0; bar < 4; bar++) {
            b.percBar(bar * 2.1, 0.30, bar == 3 ? "D.D.T.S" : "D.t.D.T", 0.38);
        }
        b.chord(0.0, 9.0, g3 * 0.5, hu, new int[]{0, 4, 7}, 0.30, VatanScoreCore.INST_STRINGS, 0.60);
        b.phrase(0.1, 0.30, g3, hu,
                new int[]{0, 2, 4, 4, 6, 7, 6, 4, 5, 4, 2, 4},
                new double[]{2.0, 2.0, 3.0, 2.0, 2.0, 3.0, 2.0, 2.0, 3.0, 2.0, 2.0, 4.5},
                new double[]{0.34, 0.38, 0.44, 0.40, 0.44, 0.48, 0.42, 0.40, 0.38, 0.36, 0.34, 0.34},
                VatanScoreCore.INST_HORN, 0.78);
        b.arp(2.1, 0.30, 1.5, g3, hu, new int[]{0, 4, 7, 4}, 0.18, VatanScoreCore.INST_UD, 0.70);
        return b.build();
    }

    /** NEUTRAL — Kafkas Dengesi: watchful frontier vigilance in E Dorian (9.2 s). */
    private static VatanScoreCore.Score endKafkasDengesi() {
        double e3 = 164.81;
        double[] dor = VatanScoreCore.SCALE_DORIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.2, false, 0.36, 0.74, 0.89);
        b.note(0.0, 9.0, 290.0, 0.08, VatanScoreCore.INST_WIND, 0.38, 0, 0);
        b.chord(0.0, 8.8, e3 * 0.5, dor, new int[]{0, 4}, 0.25, VatanScoreCore.INST_CELLO, 0.38);
        b.phrase(0.5, 0.52, e3, dor,
                new int[]{4, 2, 3, 4, 5, 4, 2, 0},
                new double[]{1.6, 1.2, 1.2, 1.8, 1.6, 1.6, 1.8, 3.2},
                new double[]{0.30, 0.28, 0.30, 0.32, 0.34, 0.28, 0.26, 0.22},
                VatanScoreCore.INST_NEY, 0.50);
        b.arp(1.8, 0.45, 1.6, e3, dor, new int[]{0, 4, 2, 4, 0}, 0.16, VatanScoreCore.INST_UD, 0.52);
        return b.build();
    }

    /** NEUTRAL — Yorulan Zafer: weary winter truce in D Ussak (9.8 s). */
    private static VatanScoreCore.Score endYorulanZafer() {
        double d3 = 146.83;
        double[] us = VatanScoreCore.SCALE_USSAK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.8, false, 0.42, 0.78, 0.88);
        b.note(0.0, 9.2, 240.0, 0.07, VatanScoreCore.INST_WIND, 0.32, 0, 0);
        b.chord(0.0, 9.2, d3 * 0.5, us, new int[]{0, 4}, 0.25, VatanScoreCore.INST_STRINGS, 0.34);
        b.phrase(0.4, 0.56, d3 * 2, us,
                new int[]{2, 3, 2, 1, 0, 1, 0, -1},
                new double[]{2.0, 1.2, 1.6, 1.8, 2.2, 1.5, 2.0, 3.2},
                new double[]{0.30, 0.32, 0.28, 0.26, 0.24, 0.22, 0.20, 0.16},
                VatanScoreCore.INST_CELLO, 0.38);
        b.note(0.2, 1.6, 62.0, 0.28, VatanScoreCore.INST_DRUM_LOW, 0.30, 0, 0);
        return b.build();
    }

    /** BAD — Sarsilan Cephe: crumbling mountain supply line in C# Phrygian (8.6 s). */
    private static VatanScoreCore.Score endSarsilanCephe() {
        double cs2 = 69.30;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(8.6, false, 0.38, 0.78, 0.90);
        b.note(0.0, 8.2, 210.0, 0.10, VatanScoreCore.INST_WIND, 0.30, 0, 0);
        b.percBar(0.0, 0.48, "D...d..tD..t...", 0.34);
        b.chord(0.0, 8.2, cs2, ph, new int[]{0, 1, 4}, 0.30, VatanScoreCore.INST_CELLO, 0.36);
        b.phrase(0.5, 0.56, cs2 * 4, ph,
                new int[]{1, 0, 2, 1, -1, 0},
                new double[]{1.8, 1.4, 1.6, 1.8, 2.2, 3.0},
                new double[]{0.32, 0.28, 0.30, 0.26, 0.22, 0.16},
                VatanScoreCore.INST_HORN, 0.50);
        return b.build();
    }
}
