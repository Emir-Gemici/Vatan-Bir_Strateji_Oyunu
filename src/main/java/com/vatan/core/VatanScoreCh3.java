package com.vatan.core;

/**
 * Chapter 3 (1912–1922 War Ministry & Six Destinies — Enver Pasha) original procedural score bank.
 * Contains:
 * - Main theme: ch3
 * - 7 route themes matching lowercase stems of legacy music3*.mp3 (zero listening/sampling/imitation)
 * - 17 canonical Chapter3StatHesapla endings + 3 early-exit cues and 2 distinct turn-60 outcomes
 * Excluded cleanly in Demo builds.
 */
final class VatanScoreCh3 implements VatanScoreCore.ChapterBank {
    private static final String[] KEYS = {
            "ch3",
            "ch3:harbiye",
            "ch3:canakkale",
            "ch3:kafkas",
            "route:music3cumhuriyet",
            "route:music3komunist",
            "route:music3parcalanma",
            "route:music3seriat",
            "route:music3tarihsel",
            "route:music3tarihselson",
            "route:music3turan",
            // 17 canonical Chapter3StatHesapla endings
            "ending:ch3:unutulan_komutan",
            "ending:ch3:huzunlu_destan",
            "ending:ch3:dogunun_ebedi_kilici",
            "ending:ch3:kumdan_kale",
            "ending:ch3:kanli_taht",
            "ending:ch3:ikinci_mete_han_donemi",
            "ending:ch3:sibirya_surgunu",
            "ending:ch3:demir_perde",
            "ending:ch3:kizil_elmadan_kizil_yildiza",
            "ending:ch3:yarim_kalan_devrim",
            "ending:ch3:burokratik_cumhuriyet",
            "ending:ch3:muasir_medeniyetler_seviyesi",
            "ending:ch3:taassup_ve_cokus",
            "ending:ch3:yalniz_kale",
            "ending:ch3:nizam_i_alem",
            "ending:ch3:sevrin_golgesi",
            "ending:ch3:yasasin_tam_bagimsiz_turkiye",
            // 3 distinct early-exit runtime IDs (VatanFxApplication / FlowchartModel)
            "ending:ch3:erken",
            "ending:ch3:teslim",
            "ending:ch3:kapan",
            "ending:ch3:son_taarruz",
            "ending:ch3:surgun"
    };

    @Override
    public String[] keys() {
        return KEYS;
    }

    @Override
    public VatanScoreCore.Score build(String key) {
        return switch (key) {
            case "ch3" -> themeCh3();
            case "ch3:harbiye" -> themeHarbiye();
            case "ch3:canakkale" -> themeCanakkale();
            case "ch3:kafkas" -> themeKafkas();
            case "route:music3cumhuriyet" -> routeCumhuriyet();
            case "route:music3komunist" -> routeKomunist();
            case "route:music3parcalanma" -> routeParcalanma();
            case "route:music3seriat" -> routeSeriat();
            case "route:music3tarihsel" -> routeTarihsel();
            case "route:music3tarihselson" -> routeTarihselSon();
            case "route:music3turan" -> routeTuran();

            case "ending:ch3:unutulan_komutan" -> endUnutulanKomutan();
            case "ending:ch3:huzunlu_destan" -> endHuzunluDestan();
            case "ending:ch3:dogunun_ebedi_kilici" -> endDogununEbediKilici();
            case "ending:ch3:kumdan_kale" -> endKumdanKale();
            case "ending:ch3:kanli_taht" -> endKanliTaht();
            case "ending:ch3:ikinci_mete_han_donemi" -> endIkinciMeteHan();
            case "ending:ch3:sibirya_surgunu" -> endSibiryaSurgunu();
            case "ending:ch3:demir_perde" -> endDemirPerde();
            case "ending:ch3:kizil_elmadan_kizil_yildiza" -> endKizilElmadanKizilYildiza();
            case "ending:ch3:yarim_kalan_devrim" -> endYarimKalanDevrim();
            case "ending:ch3:burokratik_cumhuriyet" -> endBurokratikCumhuriyet();
            case "ending:ch3:muasir_medeniyetler_seviyesi" -> endMuasirMedeniyetler();
            case "ending:ch3:taassup_ve_cokus" -> endTaassupVeCokus();
            case "ending:ch3:yalniz_kale" -> endYalnizKale();
            case "ending:ch3:nizam_i_alem" -> endNizamIAlem();
            case "ending:ch3:sevrin_golgesi" -> endSevrinGolgesi();
            case "ending:ch3:yasasin_tam_bagimsiz_turkiye" -> endTamBagimsizTurkiye();

            case "ending:ch3:erken" -> endErken();
            case "ending:ch3:teslim" -> endTeslim();
            case "ending:ch3:kapan" -> endKapan();
            case "ending:ch3:son_taarruz" -> endSonTaarruz();
            case "ending:ch3:surgun" -> endSurgun();
            default -> throw new IllegalArgumentException("Unknown Ch3 score key: " + key);
        };
    }

    /** ch3 — 4/4 War Ministry command march in E Kurdi (16.0 s seamless loop). */
    private static VatanScoreCore.Score themeCh3() {
        double e2 = 82.41;
        double e3 = 164.81;
        double[] ku = VatanScoreCore.SCALE_KURDI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(16.0, true, 0.34, 0.72, 0.92);

        for (int bar = 0; bar < 8; bar++) {
            b.percBar(bar * 2.0, 0.25, bar % 4 == 3 ? "D.t.D.TT" : "D..tD.t.", bar >= 4 ? 0.30 : 0.22);
        }
        b.chord(0.0, 4.1, e2, ku, new int[]{0, 4}, 0.26, VatanScoreCore.INST_CELLO, 0.42);
        b.chord(4.0, 4.1, e2, ku, new int[]{3, 5, 7}, 0.26, VatanScoreCore.INST_STRINGS, 0.48);
        b.chord(8.0, 4.1, e2, ku, new int[]{1, 4, 6}, 0.28, VatanScoreCore.INST_STRINGS, 0.52);
        b.chord(12.0, 4.1, e2, ku, new int[]{0, 4, 7}, 0.28, VatanScoreCore.INST_CELLO, 0.46);

        b.phrase(0.2, 0.50, e3, ku,
                new int[]{0, 1, 3, 4, 3, 1, 0, -1, 0},
                new double[]{1.5, 1.0, 1.5, 2.0, 1.0, 1.5, 1.5, 2.0, 3.0},
                new double[]{0.34, 0.36, 0.40, 0.44, 0.38, 0.34, 0.36, 0.32, 0.30},
                VatanScoreCore.INST_HORN, 0.62);
        b.arp(2.0, 0.25, 0.9, e3, ku, new int[]{0, 4, 3, 1, 0, 4, 7, 4}, 0.16, VatanScoreCore.INST_UD, 0.56);
        b.phrase(8.0, 0.50, e3 * 2, ku,
                new int[]{4, 3, 2, 1, 0, 2, 1, 0},
                new double[]{2.0, 1.5, 1.5, 2.0, 2.0, 1.5, 1.5, 3.5},
                new double[]{0.28, 0.26, 0.28, 0.30, 0.28, 0.24, 0.22, 0.20},
                VatanScoreCore.INST_NEY, 0.50);
        return b.build();
    }

    /** ch3:harbiye — 48.0 s War Ministry command room urgency in D Phrygian / Kurdi (16 bars × 3.0 s). */
    private static VatanScoreCore.Score themeHarbiye() {
        double d2 = 73.42;
        double d3 = 146.83;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        double[] ku = VatanScoreCore.SCALE_KURDI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(48.0, true, 0.34, 0.72, 0.90);

        for (int bar = 0; bar < 16; bar++) {
            String pat = switch (bar % 4) {
                case 0 -> "D..t.t..";
                case 1 -> "D.t.d.t.";
                case 2 -> "D.t.T.t.";
                default -> (bar == 15) ? "D...t..." : "D.d.T.TT";
            };
            b.percBar(bar * 3.0, 0.375, pat, bar < 2 || bar >= 14 ? 0.17 : 0.26);
            double[] sc = (bar >= 6 && bar < 12) ? ku : ph;
            if (bar >= 2 && bar < 14) {
                b.arp(bar * 3.0 + 0.06, 0.375, 0.95, d3, sc,
                        new int[]{0, 4, 1, 0, 3, 1, 0, 4},
                        0.135, VatanScoreCore.INST_UD, 0.58);
            }
        }

        b.chord(0.0, 6.2, d2, ph, new int[]{0, 1, 4}, 0.24, VatanScoreCore.INST_CELLO, 0.38);
        b.chord(6.0, 6.2, d2, ph, new int[]{0, 3, 4}, 0.25, VatanScoreCore.INST_STRINGS, 0.46);
        b.chord(12.0, 6.2, d2, ph, new int[]{0, 1, 4}, 0.26, VatanScoreCore.INST_STRINGS, 0.50);
        b.chord(18.0, 6.2, d2, ku, new int[]{0, 4, 7}, 0.27, VatanScoreCore.INST_STRINGS, 0.52);
        b.chord(24.0, 6.2, d2, ku, new int[]{1, 4, 6}, 0.27, VatanScoreCore.INST_CHOIR, 0.38);
        b.chord(30.0, 6.2, d2, ku, new int[]{0, 4, 7}, 0.26, VatanScoreCore.INST_STRINGS, 0.50);
        b.chord(36.0, 6.2, d2, ph, new int[]{0, 1, 4}, 0.24, VatanScoreCore.INST_CELLO, 0.42);
        b.chord(42.0, 6.0, d2, ph, new int[]{0, 4}, 0.22, VatanScoreCore.INST_CELLO, 0.34);

        b.phrase(1.2 / 0.50, 0.50, d3, ph,
                new int[]{0, 1, 0, 3, 4, 1, 0, -1, 0},
                new double[]{1.6, 1.1, 1.2, 1.6, 2.2, 1.4, 1.6, 1.4, 2.8},
                new double[]{0.32, 0.34, 0.30, 0.36, 0.40, 0.34, 0.31, 0.28, 0.25},
                VatanScoreCore.INST_HORN, 0.62);
        b.phrase(19.0 / 0.50, 0.50, d3 * 2, ku,
                new int[]{4, 3, 2, 1, 0, 2, 1, 0},
                new double[]{1.6, 1.2, 1.4, 1.4, 2.0, 1.4, 1.5, 3.0},
                new double[]{0.27, 0.25, 0.28, 0.26, 0.25, 0.24, 0.21, 0.19},
                VatanScoreCore.INST_NEY, 0.48);
        b.phrase(31.0 / 0.50, 0.50, d3, ph,
                new int[]{4, 3, 1, 0, 1, -1, 0},
                new double[]{1.8, 1.2, 1.6, 2.0, 1.4, 1.6, 3.4},
                new double[]{0.30, 0.28, 0.31, 0.29, 0.26, 0.23, 0.20},
                VatanScoreCore.INST_CELLO, 0.40);
        return b.build();
    }

    /** ch3:canakkale — 52.0 s Dardanelles sea wind & solemn heroic elegy in A Huseyni / Nihavend (13 bars × 4.0 s). */
    private static VatanScoreCore.Score themeCanakkale() {
        double a2 = 110.00;
        double a3 = 220.00;
        double a4 = 440.00;
        double[] hu = VatanScoreCore.SCALE_HUSEYNI;
        double[] ni = VatanScoreCore.SCALE_NIHAVEND;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(52.0, true, 0.42, 0.78, 0.89);

        b.note(0.0, 14.0, 280.0, 0.08, VatanScoreCore.INST_WIND, 0.38, 0, 0);
        b.note(38.0, 14.0, 280.0, 0.08, VatanScoreCore.INST_WIND, 0.38, 0, 0);

        // Deep distant naval/artillery pulse
        for (int bar = 0; bar < 13; bar++) {
            if (bar >= 2 && bar < 11) {
                b.percBar(bar * 4.0, 0.50, bar >= 6 && bar < 9 ? "D..d..T." : "D...d...", bar >= 6 && bar < 9 ? 0.26 : 0.19);
            }
        }

        b.chord(0.0, 8.2, a2, hu, new int[]{0, 4}, 0.22, VatanScoreCore.INST_CELLO, 0.34);
        b.chord(8.0, 8.2, a2, hu, new int[]{0, 4, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.46);
        b.chord(16.0, 8.2, a2, ni, new int[]{0, 2, 4}, 0.25, VatanScoreCore.INST_STRINGS, 0.50);
        b.chord(24.0, 8.2, a2, hu, new int[]{0, 4, 7}, 0.27, VatanScoreCore.INST_CHOIR, 0.46);
        b.chord(32.0, 8.2, a2, ni, new int[]{3, 5, 7}, 0.25, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(40.0, 12.0, a2, hu, new int[]{0, 4}, 0.21, VatanScoreCore.INST_CELLO, 0.30);

        b.phrase(1.4 / 0.58, 0.58, a4, hu,
                new int[]{4, 2, 1, 0, 2, 4, 5, 4, 2, 0},
                new double[]{1.8, 1.3, 1.4, 2.0, 1.3, 1.8, 1.4, 1.5, 1.4, 3.0},
                new double[]{0.27, 0.25, 0.24, 0.23, 0.26, 0.30, 0.29, 0.26, 0.23, 0.20},
                VatanScoreCore.INST_NEY, 0.46);
        b.phrase(20.0 / 0.52, 0.52, a3, hu,
                new int[]{0, 2, 4, 5, 7, 5, 4, 2, 4},
                new double[]{1.6, 1.2, 1.8, 1.4, 2.6, 1.4, 1.6, 1.4, 3.0},
                new double[]{0.32, 0.35, 0.39, 0.37, 0.42, 0.36, 0.34, 0.30, 0.28},
                VatanScoreCore.INST_HORN, 0.60);
        b.arp(24.5, 0.42, 2.6, a3, hu, new int[]{0, 2, 4, 2, 0}, 0.13, VatanScoreCore.INST_UD, 0.48);
        b.phrase(39.0 / 0.62, 0.62, a3, hu,
                new int[]{4, 2, 1, 0, -1, 0},
                new double[]{2.0, 1.6, 1.8, 2.2, 1.6, 4.0},
                new double[]{0.24, 0.22, 0.20, 0.18, 0.15, 0.13},
                VatanScoreCore.INST_CELLO, 0.32);
        return b.build();
    }

    /** ch3:kafkas — 44.0 s Sarıkamış winter ridge wind & endurance in C# Kurdi / Phrygian (11 bars × 4.0 s). */
    private static VatanScoreCore.Score themeKafkas() {
        double cs2 = 69.30;
        double cs3 = 138.59;
        double cs4 = 277.18;
        double[] ku = VatanScoreCore.SCALE_KURDI;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(44.0, true, 0.43, 0.79, 0.88);

        // Sweeping winter wind bed across the entire piece
        b.note(0.0, 22.0, 390.0, 0.11, VatanScoreCore.INST_WIND, 0.46, 0, 0);
        b.note(22.0, 22.0, 360.0, 0.11, VatanScoreCore.INST_WIND, 0.44, 0, 0);

        b.chord(0.0, 8.2, cs2, ku, new int[]{0, 4}, 0.22, VatanScoreCore.INST_CELLO, 0.32);
        b.chord(8.0, 8.2, cs2, ph, new int[]{0, 1, 4}, 0.23, VatanScoreCore.INST_STRINGS, 0.36);
        b.chord(16.0, 8.2, cs2, ku, new int[]{0, 4, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.42);
        b.chord(24.0, 8.2, cs2, ph, new int[]{0, 3, 4}, 0.23, VatanScoreCore.INST_CHOIR, 0.28);
        b.chord(32.0, 12.0, cs2, ku, new int[]{0, 4}, 0.21, VatanScoreCore.INST_CELLO, 0.28);

        for (int bar = 2; bar < 9; bar++) {
            b.percBar(bar * 4.0, 0.50, bar % 2 == 0 ? "D...d..." : "D..t..d.", bar >= 4 && bar < 7 ? 0.23 : 0.17);
        }

        b.phrase(1.6 / 0.58, 0.58, cs3, ku,
                new int[]{0, 1, 3, 4, 3, 1, 0, -1},
                new double[]{2.0, 1.4, 1.6, 2.4, 1.5, 1.5, 2.2, 3.0},
                new double[]{0.29, 0.28, 0.32, 0.34, 0.29, 0.26, 0.24, 0.20},
                VatanScoreCore.INST_CELLO, 0.36);
        b.phrase(14.5 / 0.56, 0.56, cs3, ph,
                new int[]{4, 3, 1, 0, 1, 0},
                new double[]{2.0, 1.4, 1.8, 2.2, 1.6, 3.4},
                new double[]{0.28, 0.30, 0.29, 0.27, 0.24, 0.21},
                VatanScoreCore.INST_HORN, 0.46);
        b.phrase(26.5 / 0.60, 0.60, cs4, ku,
                new int[]{3, 1, 0, 2, 1, 0, -1, 0},
                new double[]{2.0, 1.4, 1.8, 1.4, 1.5, 1.8, 1.6, 3.2},
                new double[]{0.24, 0.22, 0.20, 0.21, 0.19, 0.17, 0.15, 0.12},
                VatanScoreCore.INST_NEY, 0.40);
        return b.build();
    }

    /** route:music3cumhuriyet — bright modern civic overture in C Buselik (3/4 -> 4/4 feel, 16.0 s loop). */
    private static VatanScoreCore.Score routeCumhuriyet() {
        double c3 = 130.81;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(16.0, true, 0.34, 0.70, 0.92);
        for (int bar = 0; bar < 8; bar++) {
            b.percBar(bar * 2.0, 0.25, bar % 2 == 0 ? "D..t.tD." : "D.t.T.t.", 0.24);
        }
        b.chord(0.0, 4.1, c3, bu, new int[]{0, 2, 4}, 0.26, VatanScoreCore.INST_STRINGS, 0.62);
        b.chord(4.0, 4.1, c3, bu, new int[]{3, 5, 7}, 0.28, VatanScoreCore.INST_STRINGS, 0.66);
        b.chord(8.0, 4.1, c3, bu, new int[]{4, 6, 8}, 0.28, VatanScoreCore.INST_CHOIR, 0.56);
        b.chord(12.0, 4.1, c3, bu, new int[]{0, 4, 7}, 0.26, VatanScoreCore.INST_STRINGS, 0.60);
        b.phrase(0.25, 0.50, c3 * 2, bu,
                new int[]{0, 2, 4, 7, 6, 4, 5, 4, 2, 4},
                new double[]{1.0, 1.0, 2.0, 2.0, 1.0, 1.0, 1.5, 1.5, 1.0, 2.5},
                new double[]{0.32, 0.34, 0.40, 0.44, 0.38, 0.34, 0.36, 0.34, 0.30, 0.32},
                VatanScoreCore.INST_HORN, 0.72);
        b.arp(0.5, 0.25, 1.5, c3 * 2, bu, new int[]{0, 2, 4, 7, 4, 2}, 0.16, VatanScoreCore.INST_KANUN, 0.74);
        b.phrase(8.5, 0.50, c3 * 2, bu,
                new int[]{7, 9, 8, 7, 5, 4, 2, 0},
                new double[]{1.5, 1.5, 1.5, 2.0, 1.5, 1.5, 1.5, 3.0},
                new double[]{0.30, 0.32, 0.30, 0.32, 0.28, 0.26, 0.24, 0.22},
                VatanScoreCore.INST_NEY, 0.66);
        return b.build();
    }

    /** route:music3komunist — grim industrial steppe ostinato in F# Phrygian (16.0 s loop). */
    private static VatanScoreCore.Score routeKomunist() {
        double fs2 = 92.50;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(16.0, true, 0.30, 0.70, 0.92);
        for (int bar = 0; bar < 8; bar++) {
            b.percBar(bar * 2.0, 0.25, "D.D.T.tD", 0.32);
        }
        int[] bass = {0, 0, 1, 0, 3, 1, 0, 4};
        for (int bar = 0; bar < 8; bar++) {
            b.phrase(bar * 2.0, 0.5, fs2, ph,
                    new int[]{bass[bar], bass[bar], 0, 1},
                    new double[]{1.0, 1.0, 1.0, 1.0},
                    new double[]{0.32, 0.26, 0.30, 0.28},
                    VatanScoreCore.INST_CELLO, 0.50);
        }
        b.phrase(2.0, 0.5, fs2 * 2, ph,
                new int[]{4, 3, 1, 0, 4, 5, 4, 1},
                new double[]{2.0, 2.0, 2.0, 2.0, 2.0, 1.5, 2.5, 4.0},
                new double[]{0.34, 0.32, 0.36, 0.34, 0.36, 0.38, 0.32, 0.30},
                VatanScoreCore.INST_HORN, 0.68);
        return b.build();
    }

    /** route:music3parcalanma — fractured 5/8 lament & uneasy string swells in Bb Phrygian (15.0 s loop). */
    private static VatanScoreCore.Score routeParcalanma() {
        double bb2 = 116.54;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(15.0, true, 0.44, 0.80, 0.88);
        b.note(0.0, 15.0, 260.0, 0.11, VatanScoreCore.INST_WIND, 0.32, 0, 0);
        for (int bar = 0; bar < 6; bar++) {
            b.percBar(bar * 2.5, 0.50, "D..t.", 0.20);
        }
        b.chord(0.0, 7.6, bb2, ph, new int[]{0, 1, 4}, 0.26, VatanScoreCore.INST_STRINGS, 0.34);
        b.chord(7.5, 7.6, bb2, ph, new int[]{0, 3, 4}, 0.26, VatanScoreCore.INST_CHOIR, 0.28);
        b.phrase(0.4, 0.50, bb2 * 2, ph,
                new int[]{3, 1, 0, 2, 1, -1, 0},
                new double[]{2.0, 2.0, 3.0, 2.0, 2.0, 2.0, 4.0},
                new double[]{0.30, 0.28, 0.26, 0.28, 0.24, 0.20, 0.18},
                VatanScoreCore.INST_NEY, 0.40);
        b.phrase(8.8, 0.62, bb2 * 2, ph,
                new int[]{4, 3, 1, 0},
                new double[]{2.0, 2.0, 2.5, 3.0},
                new double[]{0.28, 0.24, 0.22, 0.16},
                VatanScoreCore.INST_CELLO, 0.32);
        return b.build();
    }

    /** route:music3seriat — solemn sanctuary hymn in D Hicaz/Rast (16.0 s loop). */
    private static VatanScoreCore.Score routeSeriat() {
        double d3 = 146.83;
        double[] hi = VatanScoreCore.SCALE_HICAZ;
        double[] ra = VatanScoreCore.SCALE_RAST;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(16.0, true, 0.44, 0.80, 0.90);
        b.chord(0.0, 8.2, d3 * 0.5, hi, new int[]{0, 4, 7}, 0.28, VatanScoreCore.INST_CHOIR, 0.34);
        b.chord(8.0, 8.2, d3 * 0.5, ra, new int[]{0, 4, 7}, 0.28, VatanScoreCore.INST_CHOIR, 0.40);
        b.phrase(0.5, 0.55, d3 * 2, hi,
                new int[]{0, 1, 2, 3, 2, 1, 0, 2, 3, 4},
                new double[]{1.8, 1.2, 2.0, 2.0, 1.5, 1.2, 2.0, 1.5, 1.5, 2.8},
                new double[]{0.30, 0.32, 0.38, 0.40, 0.34, 0.30, 0.28, 0.32, 0.34, 0.30},
                VatanScoreCore.INST_NEY, 0.48);
        b.arp(1.5, 0.55, 2.2, d3, hi, new int[]{0, 2, 4, 2, 1, 0}, 0.16, VatanScoreCore.INST_UD, 0.46);
        b.arp(9.2, 0.50, 2.4, d3, ra, new int[]{0, 4, 5, 4, 2, 0}, 0.17, VatanScoreCore.INST_UD, 0.52);
        for (int bar = 0; bar < 4; bar++) {
            b.percBar(bar * 4.0, 0.50, "D...d..t", 0.18);
        }
        return b.build();
    }

    /** route:music3tarihsel — epic 9/8 war chronicle in A Ussak/Hicaz (18.0 s loop). */
    private static VatanScoreCore.Score routeTarihsel() {
        double a2 = 110.00;
        double[] us = VatanScoreCore.SCALE_USSAK;
        double[] hi = VatanScoreCore.SCALE_HICAZ;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(18.0, true, 0.38, 0.76, 0.92);
        for (int bar = 0; bar < 6; bar++) {
            b.percBar(bar * 3.0, 3.0 / 9.0, "D.t.d.T.t", bar >= 3 ? 0.29 : 0.22);
        }
        b.chord(0.0, 9.2, a2, us, new int[]{0, 4, 7}, 0.28, VatanScoreCore.INST_STRINGS, 0.48);
        b.chord(9.0, 9.2, a2, hi, new int[]{0, 2, 4}, 0.30, VatanScoreCore.INST_STRINGS, 0.54);
        b.phrase(0.3, 0.3333, a2 * 2, us,
                new int[]{0, 2, 3, 4, 5, 4, 2, 1, 0},
                new double[]{2.0, 2.0, 2.0, 3.0, 2.0, 2.0, 2.0, 2.0, 5.0},
                new double[]{0.34, 0.36, 0.38, 0.44, 0.40, 0.36, 0.32, 0.28, 0.26},
                VatanScoreCore.INST_HORN, 0.62);
        b.phrase(9.0, 0.3333, a2 * 4, hi,
                new int[]{4, 3, 2, 1, 0, 2, 1, 0},
                new double[]{3.0, 2.0, 2.0, 2.0, 3.0, 2.0, 2.0, 5.0},
                new double[]{0.30, 0.28, 0.32, 0.30, 0.26, 0.26, 0.22, 0.20},
                VatanScoreCore.INST_NEY, 0.52);
        return b.build();
    }

    /** route:music3tarihselson — Pamir farewell elegy in E Nihavend (6/8, 16.0 s loop). */
    private static VatanScoreCore.Score routeTarihselSon() {
        double e2 = 82.41;
        double[] ni = VatanScoreCore.SCALE_NIHAVEND;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(16.0, true, 0.46, 0.82, 0.88);
        b.note(0.0, 16.0, 360.0, 0.10, VatanScoreCore.INST_WIND, 0.38, 0, 0);
        b.chord(0.0, 16.0, e2, ni, new int[]{0, 4}, 0.24, VatanScoreCore.INST_CHOIR, 0.28);
        b.phrase(0.4, 0.60, e2 * 4, ni,
                new int[]{4, 2, 1, 0, 2, 1, 0, -1, 0},
                new double[]{2.2, 1.5, 1.4, 2.4, 1.6, 1.4, 2.2, 1.6, 3.0},
                new double[]{0.30, 0.28, 0.26, 0.24, 0.26, 0.24, 0.22, 0.18, 0.16},
                VatanScoreCore.INST_NEY, 0.42);
        b.arp(2.4, 0.55, 2.8, e2 * 2, ni, new int[]{0, 2, 4, 2, 0}, 0.13, VatanScoreCore.INST_KANUN, 0.40);
        b.phrase(8.0, 0.65, e2 * 2, ni,
                new int[]{2, 1, 0, -1, 0},
                new double[]{2.0, 1.8, 2.2, 1.8, 3.2},
                new double[]{0.28, 0.24, 0.22, 0.20, 0.18},
                VatanScoreCore.INST_CELLO, 0.34);
        return b.build();
    }

    /** route:music3turan — galloping 7/8 Central Asian steppe ride in G Huseyni (16.8 s loop). */
    private static VatanScoreCore.Score routeTuran() {
        double g2 = 98.00;
        double[] hu = VatanScoreCore.SCALE_HUSEYNI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(16.8, true, 0.32, 0.70, 0.94);
        for (int bar = 0; bar < 8; bar++) {
            b.percBar(bar * 2.1, 0.30, bar % 2 == 0 ? "D.t.D.T" : "D.d.T.t", 0.34);
        }
        b.chord(0.0, 8.5, g2, hu, new int[]{0, 4}, 0.26, VatanScoreCore.INST_STRINGS, 0.58);
        b.chord(8.4, 8.5, g2, hu, new int[]{0, 4, 7}, 0.30, VatanScoreCore.INST_STRINGS, 0.64);
        for (int bar = 0; bar < 8; bar++) {
            b.arp(bar * 2.1, 0.30, 0.70, g2 * 2, hu,
                    new int[]{0, 4, 0, 4, 5, 4, 2}, 0.18, VatanScoreCore.INST_UD, 0.70);
        }
        b.phrase(0.3, 0.30, g2 * 2, hu,
                new int[]{0, 4, 4, 6, 7, 6, 4, 5, 4, 2, 0},
                new double[]{2.0, 2.0, 3.0, 2.0, 3.0, 2.0, 2.0, 3.0, 2.0, 2.0, 5.0},
                new double[]{0.34, 0.40, 0.42, 0.44, 0.48, 0.42, 0.38, 0.40, 0.36, 0.32, 0.30},
                VatanScoreCore.INST_HORN, 0.76);
        b.phrase(8.4, 0.30, g2 * 4, hu,
                new int[]{4, 5, 6, 7, 6, 4, 2, 0},
                new double[]{2.0, 2.0, 3.0, 4.0, 2.0, 3.0, 3.0, 5.0},
                new double[]{0.28, 0.30, 0.34, 0.38, 0.32, 0.28, 0.24, 0.22},
                VatanScoreCore.INST_NEY, 0.66);
        return b.build();
    }

    // --- 17 Canonical Chapter3StatHesapla Endings + 3 Early Exits (each uniquely composed!) ---

    private static VatanScoreCore.Score endUnutulanKomutan() {
        return endingArc(10.0, 82.41, VatanScoreCore.SCALE_KURDI, "D...d...", 0.20,
                VatanScoreCore.INST_CELLO, new int[]{2, 1, 0, -1, -3, -4},
                VatanScoreCore.INST_WIND, 0.24, 0.42);
    }

    private static VatanScoreCore.Score endHuzunluDestan() {
        return endingArc(10.4, 146.83, VatanScoreCore.SCALE_USSAK, "D..t..", 0.16,
                VatanScoreCore.INST_NEY, new int[]{4, 3, 2, 1, 2, 0, -1, 0},
                VatanScoreCore.INST_CHOIR, 0.38, 0.44);
    }

    private static VatanScoreCore.Score endDogununEbediKilici() {
        return heroicArc(9.8, 196.00, VatanScoreCore.SCALE_HICAZ, "D.t.D.t.T.D.S.", 0.34,
                new int[]{0, 2, 3, 4, 7, 5, 4, 7}, VatanScoreCore.INST_KANUN);
    }

    private static VatanScoreCore.Score endKumdanKale() {
        return endingArc(8.8, 116.54, VatanScoreCore.SCALE_PHRYGIAN, "D.t..d..", 0.26,
                VatanScoreCore.INST_UD, new int[]{4, 2, 1, 0, 1, -1, 0},
                VatanScoreCore.INST_WIND, 0.34, 0.38);
    }

    private static VatanScoreCore.Score endKanliTaht() {
        return endingArc(9.2, 138.59, VatanScoreCore.SCALE_KURDI, "D.t.D.T.", 0.34,
                VatanScoreCore.INST_HORN, new int[]{0, 1, 3, 4, 1, 0, -1, 0},
                VatanScoreCore.INST_STRINGS, 0.56, 0.34);
    }

    private static VatanScoreCore.Score endIkinciMeteHan() {
        return heroicArc(9.6, 164.81, VatanScoreCore.SCALE_HUSEYNI, "D.t.D.T.D.d.S.", 0.38,
                new int[]{0, 4, 6, 7, 9, 7, 6, 4, 7}, VatanScoreCore.INST_UD);
    }

    private static VatanScoreCore.Score endSibiryaSurgunu() {
        return endingArc(9.8, 92.50, VatanScoreCore.SCALE_PHRYGIAN, "D.....d.", 0.18,
                VatanScoreCore.INST_NEY, new int[]{3, 1, 0, -2, -1, -3},
                VatanScoreCore.INST_WIND, 0.22, 0.46);
    }

    private static VatanScoreCore.Score endDemirPerde() {
        return endingArc(9.0, 123.47, VatanScoreCore.SCALE_DORIAN, "D.t.D.t.", 0.30,
                VatanScoreCore.INST_CELLO, new int[]{0, 0, 2, 3, 2, 0, -1, 0},
                VatanScoreCore.INST_HORN, 0.42, 0.30);
    }

    private static VatanScoreCore.Score endKizilElmadanKizilYildiza() {
        return heroicArc(9.5, 130.81, VatanScoreCore.SCALE_KURDI, "D.t.D.t.D.T.S.", 0.36,
                new int[]{0, 3, 4, 6, 7, 5, 4, 3, 4}, VatanScoreCore.INST_STRINGS);
    }

    private static VatanScoreCore.Score endYarimKalanDevrim() {
        return endingArc(9.0, 174.61, VatanScoreCore.SCALE_NIHAVEND, "D..t.d..", 0.24,
                VatanScoreCore.INST_CELLO, new int[]{4, 2, 1, 2, 0, -1},
                VatanScoreCore.INST_STRINGS, 0.36, 0.38);
    }

    private static VatanScoreCore.Score endBurokratikCumhuriyet() {
        return endingArc(9.2, 146.83, VatanScoreCore.SCALE_DORIAN, "D..t..t.", 0.22,
                VatanScoreCore.INST_HORN, new int[]{0, 2, 4, 5, 4, 2, 3, 2, 0},
                VatanScoreCore.INST_KANUN, 0.56, 0.30);
    }

    private static VatanScoreCore.Score endMuasirMedeniyetler() {
        return heroicArc(9.6, 130.81, VatanScoreCore.SCALE_BUSELIK, "D..t.tD.t.T.S.", 0.32,
                new int[]{0, 2, 4, 7, 8, 9, 11, 9, 7}, VatanScoreCore.INST_KANUN);
    }

    private static VatanScoreCore.Score endTaassupVeCokus() {
        return endingArc(8.8, 103.83, VatanScoreCore.SCALE_PHRYGIAN, "D...d..t", 0.28,
                VatanScoreCore.INST_CELLO, new int[]{1, 0, -1, 1, -2, -3},
                VatanScoreCore.INST_CHOIR, 0.26, 0.42);
    }

    private static VatanScoreCore.Score endYalnizKale() {
        return endingArc(9.6, 155.56, VatanScoreCore.SCALE_HICAZ, "D...t...", 0.20,
                VatanScoreCore.INST_UD, new int[]{0, 1, 2, 4, 2, 1, 0},
                VatanScoreCore.INST_CHOIR, 0.38, 0.40);
    }

    private static VatanScoreCore.Score endNizamIAlem() {
        return heroicArc(10.0, 146.83, VatanScoreCore.SCALE_RAST, "D...t.D.t.T.S.", 0.30,
                new int[]{0, 2, 4, 5, 7, 6, 4, 5, 7}, VatanScoreCore.INST_CHOIR);
    }

    private static VatanScoreCore.Score endSevrinGolgesi() {
        return endingArc(9.2, 77.78, VatanScoreCore.SCALE_PHRYGIAN, "D..d..T.", 0.32,
                VatanScoreCore.INST_NEY, new int[]{4, 1, 0, 2, 1, -1, 0},
                VatanScoreCore.INST_WIND, 0.28, 0.44);
    }

    private static VatanScoreCore.Score endTamBagimsizTurkiye() {
        return heroicArc(9.8, 220.00, VatanScoreCore.SCALE_RAST, "D.t.D.t.D.T.D.S", 0.38,
                new int[]{0, 2, 4, 7, 8, 7, 4, 5, 7}, VatanScoreCore.INST_HORN);
    }

    /** Early Exit Turn 2 — abrupt halt / mutiny sting (5.2 s). */
    private static VatanScoreCore.Score endErken() {
        double f2 = 87.31;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(5.2, false, 0.30, 0.68, 0.94);
        b.percBar(0.0, 0.16, "DDtTtD..S..", 0.48);
        b.chord(0.05, 2.2, f2 * 2, ph, new int[]{0, 1, 4}, 0.36, VatanScoreCore.INST_HORN, 0.78);
        b.phrase(1.2, 0.55, f2 * 2, ph, new int[]{1, 0, -1}, new double[]{1.2, 1.4, 2.6},
                new double[]{0.34, 0.28, 0.20}, VatanScoreCore.INST_CELLO, 0.36);
        return b.build();
    }

    /** Early Exit Turn 23 — somber capitulation toll (6.8 s). */
    private static VatanScoreCore.Score endTeslim() {
        double g2 = 98.00;
        double[] ni = VatanScoreCore.SCALE_NIHAVEND;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(6.8, false, 0.42, 0.78, 0.90);
        b.note(0.0, 2.0, 52.0, 0.42, VatanScoreCore.INST_DRUM_LOW, 0.28, 0, 0);
        b.chord(0.1, 6.2, g2, ni, new int[]{0, 2, 4}, 0.26, VatanScoreCore.INST_CHOIR, 0.24);
        b.phrase(0.4, 0.62, g2 * 2, ni, new int[]{4, 2, 1, 0}, new double[]{1.5, 1.4, 1.6, 3.0},
                new double[]{0.34, 0.30, 0.26, 0.18}, VatanScoreCore.INST_NEY, 0.38);
        return b.build();
    }

    /** Early Exit Turn 64 — Wolf's Trap sudden ambush in C# Phrygian (6.2 s). */
    private static VatanScoreCore.Score endKapan() {
        double cs2 = 69.30;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(6.2, false, 0.34, 0.72, 0.94);
        b.percBar(0.0, 0.18, "D.t.TTD.d.tS", 0.46);
        b.chord(0.0, 2.8, cs2, ph, new int[]{0, 1, 3}, 0.34, VatanScoreCore.INST_STRINGS, 0.68);
        b.phrase(0.3, 0.42, cs2 * 4, ph, new int[]{4, 1, 3, 0, -1}, new double[]{1.0, 1.0, 1.2, 1.8, 3.0},
                new double[]{0.38, 0.40, 0.36, 0.32, 0.22}, VatanScoreCore.INST_HORN, 0.78);
        return b.build();
    }

    private static VatanScoreCore.Score endingArc(double lenSec, double rootHz, double[] scale,
                                                  String perc, double percAmp, int leadInst,
                                                  int[] mel, int colorInst, double tone, double rev) {
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(lenSec, false, rev, 0.76, 0.90);
        int bars = 3;
        for (int i = 0; i < bars; i++) {
            b.percBar(i * (lenSec * 0.28), (lenSec * 0.28) / perc.length(), perc, percAmp);
        }
        b.chord(0.0, lenSec * 0.94, rootHz * (rootHz > 130 ? 0.5 : 1.0), scale,
                new int[]{0, 2, 4}, 0.24, VatanScoreCore.INST_STRINGS, tone);
        double beat = (lenSec * 0.80) / (mel.length + 1.5);
        double[] durs = new double[mel.length];
        double[] amps = new double[mel.length];
        for (int i = 0; i < mel.length; i++) {
            durs[i] = (i == mel.length - 1) ? 2.4 : (i % 2 == 0 ? 1.2 : 0.95);
            amps[i] = 0.34 - (i * 0.025);
        }
        b.phrase(0.35, beat, rootHz * (leadInst == VatanScoreCore.INST_NEY ? 2.0 : 1.0), scale, mel, durs, amps, leadInst, tone);
        if (colorInst == VatanScoreCore.INST_WIND) {
            b.note(0.0, lenSec * 0.94, 280.0, 0.09, VatanScoreCore.INST_WIND, 0.34, 0, 0);
        } else if (colorInst == VatanScoreCore.INST_KANUN) {
            b.arp(lenSec * 0.22, 0.34, 2.2, rootHz * 2, scale, new int[]{0, 2, 4, 2, 0}, 0.14, VatanScoreCore.INST_KANUN, 0.58);
        } else {
            b.chord(lenSec * 0.15, lenSec * 0.78, rootHz, scale, new int[]{0, 4}, 0.20, colorInst, tone);
        }
        return b.build();
    }

    private static VatanScoreCore.Score heroicArc(double lenSec, double rootHz, double[] scale,
                                                  String perc, double percAmp, int[] mel, int accentInst) {
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(lenSec, false, 0.36, 0.74, 0.93);
        b.percBar(0.0, (lenSec * 0.78) / perc.length(), perc, percAmp);
        b.chord(0.0, lenSec * 0.48, rootHz * 0.5, scale, new int[]{0, 4, 7}, 0.28, VatanScoreCore.INST_STRINGS, 0.62);
        b.chord(lenSec * 0.42, lenSec * 0.52, rootHz * 0.5, scale, new int[]{0, 2, 4, 7}, 0.32, VatanScoreCore.INST_CHOIR, 0.58);
        double beat = (lenSec * 0.80) / (mel.length + 2.0);
        double[] durs = new double[mel.length];
        double[] amps = new double[mel.length];
        for (int i = 0; i < mel.length; i++) {
            durs[i] = (i == mel.length - 1) ? 2.8 : (i % 3 == 2 ? 1.4 : 0.95);
            amps[i] = 0.33 + Math.min(0.14, i * 0.02);
        }
        b.phrase(0.2, beat, rootHz, scale, mel, durs, amps, VatanScoreCore.INST_HORN, 0.76);
        if (accentInst == VatanScoreCore.INST_KANUN) {
            b.arp(lenSec * 0.28, 0.22, 2.6, rootHz * 2, scale, new int[]{0, 2, 4, 7, 9}, 0.17, VatanScoreCore.INST_KANUN, 0.78);
        } else if (accentInst == VatanScoreCore.INST_UD) {
            b.arp(lenSec * 0.18, 0.25, 2.2, rootHz, scale, new int[]{0, 4, 7, 4, 7}, 0.18, VatanScoreCore.INST_UD, 0.70);
        } else {
            b.note(lenSec * 0.45, lenSec * 0.45, VatanScoreCore.degFreq(rootHz * 2, scale, 0), 0.22, accentInst, 0.68);
        }
        return b.build();
    }

    /** Turn 60 PARCALANMA/MANDA — Son Taarruz ve Sehadet: tragic resolute last charge in E Hicaz/Kurdi (12.4 s). */
    private static VatanScoreCore.Score endSonTaarruz() {
        double e2 = 82.41;
        double e3 = 164.81;
        double[] hi = VatanScoreCore.SCALE_HICAZ;
        double[] ku = VatanScoreCore.SCALE_KURDI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(12.4, false, 0.40, 0.78, 0.91);

        // Distant highland wind & slow marching pulse giving way to stillness after the charge
        b.note(0.0, 12.0, 310.0, 0.10, VatanScoreCore.INST_WIND, 0.36, 0, 0);
        b.percBar(0.0, 0.42, "D..d.tD.d.t.", 0.30);
        b.percBar(5.0, 0.52, "D...d...", 0.22);

        // Deep string & cello lament moving from Hicaz resolve to Kurdi elegy
        b.chord(0.0, 5.8, e2, hi, new int[]{0, 4, 7}, 0.28, VatanScoreCore.INST_CELLO, 0.38);
        b.chord(5.2, 6.8, e2, ku, new int[]{0, 4}, 0.24, VatanScoreCore.INST_CHOIR, 0.28);
        b.chord(3.2, 4.4, e2, hi, new int[]{1, 4, 6}, 0.26, VatanScoreCore.INST_STRINGS, 0.48);

        // Resolute muted horn call across Afyon plain (honorable sacrifice, not triumph)
        b.phrase(0.4, 0.55, e3, hi,
                new int[]{0, 1, 2, 4, 3, 2, 1, 0},
                new double[]{1.4, 1.0, 1.6, 2.2, 1.2, 1.4, 1.6, 2.6},
                new double[]{0.32, 0.34, 0.38, 0.42, 0.34, 0.30, 0.26, 0.20},
                VatanScoreCore.INST_HORN, 0.56);

        // Solitary ud echoes then fading reed ney farewell
        b.arp(2.2, 0.48, 2.1, e3, hi, new int[]{0, 2, 4, 2, 1, 0}, 0.14, VatanScoreCore.INST_UD, 0.44);
        b.phrase(6.4, 0.62, e3 * 2, ku,
                new int[]{4, 2, 1, 0, -1, 0},
                new double[]{1.6, 1.4, 1.5, 1.8, 1.5, 3.0},
                new double[]{0.28, 0.26, 0.22, 0.19, 0.15, 0.12},
                VatanScoreCore.INST_NEY, 0.40);
        b.note(4.8, 3.6, 55.0, 0.26, VatanScoreCore.INST_DRUM_LOW, 0.26, 0, 0);
        return b.build();
    }

    /** Turn 60 PARCALANMA/MANDA — Ingiliz Gemisi ve Surgun: nocturnal harbor departure in Bb Nihavend/Phrygian (12.8 s). */
    private static VatanScoreCore.Score endSurgun() {
        double bb1 = 58.27;
        double bb2 = 116.54;
        double[] ni = VatanScoreCore.SCALE_NIHAVEND;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(12.8, false, 0.46, 0.82, 0.88);

        // Cold midnight harbor wind & muffled hull-like low drum tolls
        b.note(0.0, 12.4, 240.0, 0.13, VatanScoreCore.INST_WIND, 0.30, 0, 0);
        b.note(0.0, 2.6, 46.0, 0.36, VatanScoreCore.INST_DRUM_LOW, 0.22, 0, 0);
        b.note(4.4, 2.4, 44.0, 0.28, VatanScoreCore.INST_DRUM_LOW, 0.18, 0, 0);
        b.note(8.6, 2.6, 41.0, 0.20, VatanScoreCore.INST_DRUM_LOW, 0.16, 0, 0);

        // Hollow sea-mist string beds
        b.chord(0.1, 6.4, bb1 * 2, ni, new int[]{0, 2, 4}, 0.22, VatanScoreCore.INST_STRINGS, 0.30);
        b.chord(5.8, 6.6, bb1 * 2, ph, new int[]{0, 1, 4}, 0.22, VatanScoreCore.INST_STRINGS, 0.26);

        // Haunting descending solo cello melody over sparse kanun water-ripple droplets
        b.phrase(0.6, 0.62, bb2, ni,
                new int[]{4, 3, 2, 1, 0, -1, 0},
                new double[]{1.8, 1.5, 1.8, 1.6, 2.2, 1.8, 3.0},
                new double[]{0.32, 0.30, 0.28, 0.24, 0.22, 0.18, 0.15},
                VatanScoreCore.INST_CELLO, 0.36);
        b.arp(1.8, 0.66, 2.4, bb2 * 2, ni, new int[]{4, 2, 0, 2, -1}, 0.11, VatanScoreCore.INST_KANUN, 0.38);
        b.arp(6.8, 0.72, 2.6, bb2 * 2, ph, new int[]{3, 1, 0, -1}, 0.10, VatanScoreCore.INST_KANUN, 0.34);

        // Lonely echoing ney fading over open dark water
        b.phrase(6.2, 0.68, bb2 * 2, ph,
                new int[]{2, 1, 0, -1, -2},
                new double[]{1.8, 1.6, 2.0, 1.8, 3.2},
                new double[]{0.24, 0.20, 0.17, 0.13, 0.10},
                VatanScoreCore.INST_NEY, 0.36);
        return b.build();
    }
}
