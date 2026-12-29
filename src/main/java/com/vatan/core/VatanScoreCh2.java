package com.vatan.core;

/**
 * Chapter 2 (1876–1909 Yıldız Palace, diplomacy, railways, telegraph — Sultan II. Abdülhamid)
 * original procedural score bank. Excluded cleanly in Demo builds.
 */
final class VatanScoreCh2 implements VatanScoreCore.ChapterBank {
    private static final String[] KEYS = {
            "ch2",
            "ch2:yildiz",
            "ch2:hicaz",
            "ch2:denge",
            "ending:ch2:mesruti_sultan",
            "ending:ch2:ittihad_uzlasisi",
            "ending:ch2:ulu_hakan_denge",
            "ending:ch2:demir_yildiz_devri",
            "ending:ch2:tarihsel_hal",
            "ending:ch2:erken_cokus"
    };

    @Override
    public String[] keys() {
        return KEYS;
    }

    @Override
    public VatanScoreCore.Score build(String key) {
        return switch (key) {
            case "ch2" -> themeCh2();
            case "ch2:yildiz" -> themeYildiz();
            case "ch2:hicaz" -> themeHicaz();
            case "ch2:denge" -> themeDenge();
            case "ending:ch2:mesruti_sultan" -> endMesrutiSultan();
            case "ending:ch2:ittihad_uzlasisi" -> endIttihadUzlasisi();
            case "ending:ch2:ulu_hakan_denge" -> endUluHakanDenge();
            case "ending:ch2:demir_yildiz_devri" -> endDemirYildizDevri();
            case "ending:ch2:tarihsel_hal" -> endTarihselHal();
            case "ending:ch2:erken_cokus" -> endErkenCokus();
            default -> throw new IllegalArgumentException("Unknown Ch2 score key: " + key);
        };
    }

    /** ch2 — 6/8 nocturnal gaslight & telegraph diplomacy in C Nihavend (16.0 s seamless loop). */
    private static VatanScoreCore.Score themeCh2() {
        double c3 = 130.81;
        double c4 = 261.63;
        double[] niha = VatanScoreCore.SCALE_NIHAVEND;
        double[] hicaz = VatanScoreCore.SCALE_HICAZ;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(16.0, true, 0.36, 0.74, 0.90);

        // Soft clockwork telegraph kanun ostinato (8 bars * 2.0 s = 16.0 s)
        int[] ostA = {0, 4, 2, 4, 0, 3, 2, 4};
        for (int bar = 0; bar < 8; bar++) {
            double[] sc = (bar >= 4 && bar < 6) ? hicaz : niha;
            b.arp(bar * 2.0, 0.25, 0.55, c4, sc,
                    new int[]{ostA[bar], ostA[(bar + 2) % 8], 4, 2, 0, 2, 4, 2},
                    0.11 + (bar >= 4 ? 0.03 : 0.0), VatanScoreCore.INST_KANUN, 0.56);
        }

        // Warm low string beds (C minor -> Ab -> G dominant tension -> C minor)
        b.chord(0.0, 4.1, c3, niha, new int[]{0, 2, 4}, 0.24, VatanScoreCore.INST_STRINGS, 0.36);
        b.chord(4.0, 4.1, c3, niha, new int[]{5, 7, 9}, 0.24, VatanScoreCore.INST_STRINGS, 0.40);
        b.chord(8.0, 4.1, c3, hicaz, new int[]{4, 6, 8}, 0.26, VatanScoreCore.INST_STRINGS, 0.46);
        b.chord(12.0, 4.1, c3, niha, new int[]{0, 4, 7}, 0.24, VatanScoreCore.INST_CELLO, 0.38);

        // Poised solo cello melody
        b.phrase(0.2, 0.48, c3, niha,
                new int[]{4, 5, 4, 2, 3, 2, 0, 2, 4},
                new double[]{1.8, 0.9, 1.4, 1.8, 1.2, 1.4, 2.2, 1.2, 2.4},
                new double[]{0.34, 0.36, 0.32, 0.30, 0.28, 0.28, 0.26, 0.30, 0.34},
                VatanScoreCore.INST_CELLO, 0.44);

        // Muted Horn diplomatic echo in Hicaz
        b.phrase(8.2, 0.50, c4, hicaz,
                new int[]{4, 3, 2, 1, 2, 0, -1, 0},
                new double[]{1.5, 1.2, 1.5, 1.2, 1.8, 2.2, 1.2, 3.0},
                new double[]{0.28, 0.30, 0.32, 0.28, 0.26, 0.24, 0.22, 0.20},
                VatanScoreCore.INST_HORN, 0.44);

        // Delicate rim clicks mimicking distant telegraph key
        b.percBar(0.0, 0.50, "..t...t...t.t...", 0.14);
        b.percBar(8.0, 0.50, "..t.t...t.t.T...", 0.16);
        return b.build();
    }

    /** ch2:yildiz — 48.0 s late-night gaslight study & secret dispatches in F# Dorian / Nihavend (16 bars × 3.0 s). */
    private static VatanScoreCore.Score themeYildiz() {
        double fs2 = 92.50;
        double fs3 = 185.00;
        double fs4 = 369.99;
        double[] dor = VatanScoreCore.SCALE_DORIAN;
        double[] ni = VatanScoreCore.SCALE_NIHAVEND;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(48.0, true, 0.39, 0.77, 0.89);

        // Clockwork pocket-watch / telegraph pulse throughout
        for (int bar = 0; bar < 16; bar++) {
            b.percBar(bar * 3.0, 0.50, bar % 2 == 0 ? ".t...t" : ".t..t.", bar >= 8 && bar < 12 ? 0.14 : 0.10);
            double[] sc = (bar >= 6 && bar < 10) ? ni : dor;
            b.arp(bar * 3.0 + 0.1, 0.375, 1.0, fs4, sc,
                    new int[]{0, 4, 2, 4, 3, 2, 0, 2},
                    0.095 + (bar >= 6 && bar < 12 ? 0.025 : 0.0),
                    VatanScoreCore.INST_KANUN, 0.54);
        }

        // Low gaslight string shadows
        b.chord(0.0, 6.2, fs2, dor, new int[]{0, 4}, 0.22, VatanScoreCore.INST_CELLO, 0.34);
        b.chord(6.0, 6.2, fs2, dor, new int[]{0, 2, 4}, 0.23, VatanScoreCore.INST_STRINGS, 0.38);
        b.chord(12.0, 6.2, fs2, dor, new int[]{3, 5, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(18.0, 6.2, fs2, ni, new int[]{4, 6, 8}, 0.25, VatanScoreCore.INST_STRINGS, 0.46);
        b.chord(24.0, 6.2, fs2, ni, new int[]{0, 2, 4}, 0.24, VatanScoreCore.INST_CHOIR, 0.34);
        b.chord(30.0, 6.2, fs2, dor, new int[]{2, 4, 6}, 0.24, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(36.0, 6.2, fs2, dor, new int[]{0, 4, 7}, 0.22, VatanScoreCore.INST_STRINGS, 0.38);
        b.chord(42.0, 6.0, fs2, dor, new int[]{0, 4}, 0.20, VatanScoreCore.INST_CELLO, 0.28);

        // Poised solo cello contemplating intelligence dossiers
        b.phrase(1.2 / 0.52, 0.52, fs3, dor,
                new int[]{0, 2, 3, 4, 3, 2, 0, -1, 0},
                new double[]{1.8, 1.2, 1.4, 2.2, 1.2, 1.4, 1.8, 1.2, 2.8},
                new double[]{0.30, 0.32, 0.34, 0.36, 0.31, 0.29, 0.27, 0.24, 0.22},
                VatanScoreCore.INST_CELLO, 0.40);
        b.phrase(17.5 / 0.50, 0.50, fs3, ni,
                new int[]{4, 5, 4, 2, 1, 2, 4, 2, 0},
                new double[]{1.6, 1.2, 1.6, 1.4, 1.2, 1.4, 2.0, 1.4, 2.8},
                new double[]{0.28, 0.31, 0.32, 0.29, 0.26, 0.28, 0.30, 0.26, 0.23},
                VatanScoreCore.INST_HORN, 0.44);
        b.phrase(32.0 / 0.52, 0.52, fs4, dor,
                new int[]{4, 3, 2, 1, 0, 2, 1, 0},
                new double[]{1.8, 1.3, 1.5, 1.4, 2.0, 1.4, 1.5, 3.2},
                new double[]{0.24, 0.22, 0.25, 0.23, 0.21, 0.22, 0.19, 0.16},
                VatanScoreCore.INST_NEY, 0.42);
        return b.build();
    }

    /** ch2:hicaz — 45.0 s Hejaz railway steam across desert horizon in D Hicaz / Rast (15 bars × 3.0 s). */
    private static VatanScoreCore.Score themeHicaz() {
        double d2 = 73.42;
        double d3 = 146.83;
        double d4 = 293.66;
        double[] hi = VatanScoreCore.SCALE_HICAZ;
        double[] ra = VatanScoreCore.SCALE_RAST;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(45.0, true, 0.36, 0.74, 0.90);

        b.note(0.0, 12.0, 340.0, 0.065, VatanScoreCore.INST_WIND, 0.40, 0, 0);
        b.note(36.0, 9.0, 340.0, 0.065, VatanScoreCore.INST_WIND, 0.40, 0, 0);

        // Rolling rail cadence across the steppe/desert (15 bars × 3.0 s = 45.0 s)
        for (int bar = 0; bar < 15; bar++) {
            b.percBar(bar * 3.0, 0.25, bar % 2 == 0 ? "D..t.tD..t.t" : "D.t.d.T..t..", bar < 2 || bar >= 13 ? 0.16 : 0.23);
            double[] sc = (bar >= 6 && bar < 10) ? ra : hi;
            if (bar < 14) {
                b.arp(bar * 3.0, 0.375, 0.95, d3, sc,
                        new int[]{0, 4, 0, 4, 3, 2, 1, 0},
                        0.135, VatanScoreCore.INST_UD, 0.58);
            }
        }

        b.chord(0.0, 9.2, d2, hi, new int[]{0, 4}, 0.24, VatanScoreCore.INST_CELLO, 0.38);
        b.chord(9.0, 9.2, d2, hi, new int[]{0, 2, 4}, 0.25, VatanScoreCore.INST_STRINGS, 0.48);
        b.chord(18.0, 9.2, d2, ra, new int[]{0, 4, 7}, 0.26, VatanScoreCore.INST_CHOIR, 0.42);
        b.chord(27.0, 9.2, d2, hi, new int[]{1, 4, 6}, 0.25, VatanScoreCore.INST_STRINGS, 0.46);
        b.chord(36.0, 9.0, d2, hi, new int[]{0, 4}, 0.21, VatanScoreCore.INST_CELLO, 0.34);

        b.phrase(2.0 / 0.48, 0.48, d4, hi,
                new int[]{0, 1, 2, 3, 4, 3, 2, 1, 0},
                new double[]{1.5, 1.0, 1.6, 1.4, 2.4, 1.3, 1.4, 1.2, 2.8},
                new double[]{0.28, 0.30, 0.34, 0.32, 0.36, 0.30, 0.28, 0.25, 0.23},
                VatanScoreCore.INST_NEY, 0.54);
        b.phrase(18.4 / 0.48, 0.48, d3, ra,
                new int[]{0, 2, 4, 5, 7, 5, 4, 2, 4},
                new double[]{1.4, 1.2, 1.8, 1.4, 2.5, 1.3, 1.5, 1.3, 2.8},
                new double[]{0.31, 0.33, 0.37, 0.35, 0.40, 0.35, 0.32, 0.29, 0.26},
                VatanScoreCore.INST_HORN, 0.62);
        b.phrase(34.0 / 0.54, 0.54, d4, hi,
                new int[]{4, 3, 2, 1, 0},
                new double[]{1.8, 1.5, 1.6, 1.8, 3.6},
                new double[]{0.24, 0.22, 0.20, 0.18, 0.15},
                VatanScoreCore.INST_NEY, 0.46);
        return b.build();
    }

    /** ch2:denge — 42.0 s balance-of-power chamber waltz in G Buselik / Ussak (14 bars × 3.0 s). */
    private static VatanScoreCore.Score themeDenge() {
        double g2 = 98.00;
        double g3 = 196.00;
        double g4 = 392.00;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        double[] us = VatanScoreCore.SCALE_USSAK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(42.0, true, 0.38, 0.75, 0.89);

        // Elegant 3/4 diplomatic parlor pulse
        for (int bar = 0; bar < 14; bar++) {
            double[] sc = (bar >= 6 && bar < 10) ? us : bu;
            b.chord(bar * 3.0, 3.1, g2, sc,
                    switch (bar % 4) {
                        case 1 -> new int[]{3, 5, 7};
                        case 2 -> new int[]{2, 4, 6};
                        case 3 -> new int[]{4, 6, 8};
                        default -> new int[]{0, 2, 4};
                    },
                    0.22, bar % 2 == 0 ? VatanScoreCore.INST_STRINGS : VatanScoreCore.INST_CELLO, 0.44);
            if (bar >= 2 && bar < 12) {
                b.percBar(bar * 3.0, 0.50, "D..t.t", 0.13);
            }
        }

        // Refined kanun arpeggios echoing chandeliers & embassy corridors
        for (int bar = 0; bar < 12; bar += 2) {
            double[] sc = (bar >= 6 && bar < 10) ? us : bu;
            b.arp(bar * 3.0 + 0.15, 0.35, 2.0, g4, sc,
                    new int[]{0, 2, 4, 7, 4, 2, 0},
                    0.125, VatanScoreCore.INST_KANUN, 0.66);
        }

        // Conversational cello -> horn -> ney diplomatic phrasing
        b.phrase(0.8 / 0.50, 0.50, g3, bu,
                new int[]{0, 2, 4, 3, 2, 1, 2, 4, 2, 0},
                new double[]{1.6, 1.2, 1.8, 1.2, 1.4, 1.2, 1.2, 1.8, 1.2, 2.6},
                new double[]{0.29, 0.31, 0.34, 0.30, 0.28, 0.26, 0.27, 0.31, 0.27, 0.24},
                VatanScoreCore.INST_CELLO, 0.44);
        b.phrase(18.2 / 0.50, 0.50, g3, us,
                new int[]{4, 3, 2, 1, 2, 3, 4, 2, 0},
                new double[]{1.8, 1.2, 1.4, 1.2, 1.2, 1.4, 2.0, 1.4, 2.8},
                new double[]{0.28, 0.26, 0.29, 0.26, 0.28, 0.30, 0.32, 0.27, 0.24},
                VatanScoreCore.INST_HORN, 0.52);
        b.phrase(32.5 / 0.54, 0.54, g4, bu,
                new int[]{4, 2, 1, 0, 2, 0},
                new double[]{1.6, 1.4, 1.6, 2.2, 1.5, 3.4},
                new double[]{0.23, 0.21, 0.20, 0.19, 0.17, 0.14},
                VatanScoreCore.INST_NEY, 0.50);
        return b.build();
    }

    /** GOOD — Mesruti Sultan: stately 4/4 constitutional fanfare in D Buselik (9.2 s). */
    private static VatanScoreCore.Score endMesrutiSultan() {
        double d3 = 146.83;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.2, false, 0.34, 0.72, 0.92);
        b.percBar(0.0, 0.45, "D...t.t.D.t.T.S.", 0.28);
        b.chord(0.0, 4.5, d3, bu, new int[]{0, 2, 4, 7}, 0.28, VatanScoreCore.INST_STRINGS, 0.60);
        b.chord(4.3, 4.8, d3, bu, new int[]{0, 4, 7, 9}, 0.30, VatanScoreCore.INST_CHOIR, 0.54);
        b.phrase(0.15, 0.46, d3 * 2, bu,
                new int[]{0, 2, 4, 3, 2, 4, 7, 6, 7},
                new double[]{1.2, 1.0, 1.5, 1.0, 1.0, 1.8, 2.2, 1.2, 4.2},
                new double[]{0.32, 0.34, 0.38, 0.34, 0.36, 0.42, 0.44, 0.38, 0.34},
                VatanScoreCore.INST_HORN, 0.70);
        b.arp(2.2, 0.22, 2.2, d3 * 2, bu, new int[]{0, 2, 4, 7, 9}, 0.16, VatanScoreCore.INST_KANUN, 0.78);
        return b.build();
    }

    /** GOOD — Ittihad Uzlasisi: balanced 3/4 chamber concord in Bb Rast (9.0 s). */
    private static VatanScoreCore.Score endIttihadUzlasisi() {
        double bb2 = 116.54;
        double[] rast = VatanScoreCore.SCALE_RAST;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.0, false, 0.32, 0.70, 0.90);
        b.chord(0.0, 4.4, bb2, rast, new int[]{0, 4, 7}, 0.26, VatanScoreCore.INST_CELLO, 0.44);
        b.chord(4.0, 4.8, bb2 * 2, rast, new int[]{0, 2, 4, 7}, 0.28, VatanScoreCore.INST_STRINGS, 0.58);
        b.phrase(0.3, 0.42, bb2 * 2, rast,
                new int[]{0, 1, 2, 4, 5, 4, 2, 4},
                new double[]{1.5, 1.0, 1.5, 2.0, 1.5, 1.5, 1.5, 4.0},
                new double[]{0.30, 0.32, 0.34, 0.38, 0.36, 0.32, 0.30, 0.28},
                VatanScoreCore.INST_NEY, 0.58);
        b.phrase(1.4, 0.42, bb2 * 2, rast,
                new int[]{2, 4, 7, 6, 4},
                new double[]{2.0, 2.0, 2.5, 2.0, 4.0},
                new double[]{0.24, 0.26, 0.28, 0.24, 0.22},
                VatanScoreCore.INST_UD, 0.62);
        return b.build();
    }

    /** GOOD — Ulu Hakan Denge: grand symmetrical Ab Hicaz-to-Rast equilibrium (9.8 s). */
    private static VatanScoreCore.Score endUluHakanDenge() {
        double ab2 = 103.83;
        double[] hicaz = VatanScoreCore.SCALE_HICAZ;
        double[] rast = VatanScoreCore.SCALE_RAST;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.8, false, 0.38, 0.76, 0.90);
        b.percBar(0.0, 0.48, "D...t...D.t.d.S.", 0.24);
        b.chord(0.0, 4.8, ab2, hicaz, new int[]{0, 4, 7}, 0.28, VatanScoreCore.INST_STRINGS, 0.48);
        b.chord(4.6, 5.0, ab2, rast, new int[]{0, 2, 4, 7}, 0.30, VatanScoreCore.INST_CHOIR, 0.50);
        b.arp(0.2, 0.30, 2.2, ab2 * 2, hicaz, new int[]{0, 2, 4, 5, 4, 2, 0}, 0.17, VatanScoreCore.INST_KANUN, 0.68);
        b.phrase(2.0, 0.50, ab2 * 2, rast,
                new int[]{4, 5, 7, 5, 4, 2, 4, 0},
                new double[]{1.5, 1.5, 2.2, 1.2, 1.5, 1.2, 2.0, 3.0},
                new double[]{0.32, 0.34, 0.38, 0.34, 0.30, 0.28, 0.26, 0.24},
                VatanScoreCore.INST_HORN, 0.60);
        return b.build();
    }

    /** NEUTRAL — Demir Yildiz Devri: austere 5/4 surveillance pulse in C# Kurdi (9.0 s). */
    private static VatanScoreCore.Score endDemirYildizDevri() {
        double cs3 = 138.59;
        double[] kurdi = VatanScoreCore.SCALE_KURDI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.0, false, 0.30, 0.70, 0.90);
        for (int bar = 0; bar < 4; bar++) {
            b.percBar(bar * 2.0, 0.40, "D.t.t", 0.24);
        }
        b.chord(0.0, 8.6, cs3 * 0.5, kurdi, new int[]{0, 4}, 0.28, VatanScoreCore.INST_CELLO, 0.34);
        b.phrase(0.4, 0.52, cs3, kurdi,
                new int[]{0, 1, 0, 3, 4, 3, 1, 0},
                new double[]{1.5, 1.0, 1.5, 1.5, 2.0, 1.5, 1.5, 3.5},
                new double[]{0.30, 0.28, 0.32, 0.34, 0.36, 0.30, 0.26, 0.24},
                VatanScoreCore.INST_HORN, 0.48);
        b.arp(2.0, 0.48, 0.9, cs3 * 2, kurdi, new int[]{4, 3, 1, 0, 1, 0}, 0.13, VatanScoreCore.INST_UD, 0.44);
        return b.build();
    }

    /** NEUTRAL — Tarihsel Hal: bittersweet farewell train/palace elegy in G Nihavend (10.2 s). */
    private static VatanScoreCore.Score endTarihselHal() {
        double g2 = 98.00;
        double[] niha = VatanScoreCore.SCALE_NIHAVEND;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(10.2, false, 0.42, 0.80, 0.88);
        b.chord(0.0, 9.6, g2, niha, new int[]{0, 2, 4}, 0.26, VatanScoreCore.INST_STRINGS, 0.34);
        b.phrase(0.4, 0.58, g2 * 4, niha,
                new int[]{4, 2, 1, 0, -1, 0, 2, 1, 0},
                new double[]{2.0, 1.4, 1.2, 2.0, 1.4, 1.5, 1.4, 1.6, 3.2},
                new double[]{0.30, 0.28, 0.26, 0.24, 0.20, 0.22, 0.24, 0.20, 0.16},
                VatanScoreCore.INST_NEY, 0.40);
        b.phrase(2.8, 0.65, g2 * 2, niha,
                new int[]{0, -1, -3, -4},
                new double[]{2.2, 2.0, 2.0, 3.5},
                new double[]{0.28, 0.24, 0.20, 0.16},
                VatanScoreCore.INST_CELLO, 0.32);
        return b.build();
    }

    /** BAD — Erken Cokus: collapsing debt & siege in Eb Phrygian (8.5 s). */
    private static VatanScoreCore.Score endErkenCokus() {
        double eb2 = 77.78;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(8.5, false, 0.38, 0.78, 0.92);
        b.percBar(0.0, 0.42, "D..d..D..tT..d..", 0.40);
        b.chord(0.0, 4.2, eb2, ph, new int[]{0, 1, 3}, 0.32, VatanScoreCore.INST_CELLO, 0.38);
        b.chord(3.8, 4.4, eb2 * 2, ph, new int[]{0, 1, 4}, 0.30, VatanScoreCore.INST_STRINGS, 0.56);
        b.phrase(0.2, 0.52, eb2 * 2, ph,
                new int[]{4, 3, 1, 0, -1, -3},
                new double[]{1.2, 1.2, 1.6, 2.0, 2.0, 3.8},
                new double[]{0.38, 0.34, 0.36, 0.32, 0.26, 0.20},
                VatanScoreCore.INST_HORN, 0.62);
        b.note(0.0, 1.8, 2500.0, 0.18, VatanScoreCore.INST_SHIMMER, 0.68, 0, 0);
        return b.build();
    }
}
