package com.vatan.core;

/**
 * Chapter 1 (16th-century Saruhan / Amasya / Konya — Prince Mustafa) original procedural score bank.
 * Isolated class so Demo builds include only Ch1 while excluding Ch2..Ch5 completely.
 */
final class VatanScoreCh1 implements VatanScoreCore.ChapterBank {
    private static final String[] KEYS = {
            "ch1",
            "ch1:amasya",
            "ch1:sefer",
            "ch1:ege",
            "ending:ch1:altin_cag",
            "ending:ch1:islahat_sultani",
            "ending:ch1:yeniceri_ihtilali",
            "ending:ch1:akoyuk_sehzadesi",
            "ending:ch1:kanli_saltanat",
            "ending:ch1:sonmus_ocak"
    };

    @Override
    public String[] keys() {
        return KEYS;
    }

    @Override
    public VatanScoreCore.Score build(String key) {
        return switch (key) {
            case "ch1" -> themeCh1();
            case "ch1:amasya" -> themeAmasya();
            case "ch1:sefer" -> themeSefer();
            case "ch1:ege" -> themeEge();
            case "ending:ch1:altin_cag" -> endAltinCag();
            case "ending:ch1:islahat_sultani" -> endIslahatSultani();
            case "ending:ch1:yeniceri_ihtilali" -> endYeniceriIhtilali();
            case "ending:ch1:akoyuk_sehzadesi" -> endAkoyukSehzadesi();
            case "ending:ch1:kanli_saltanat" -> endKanliSaltanat();
            case "ending:ch1:sonmus_ocak" -> endSonmusOcak();
            default -> throw new IllegalArgumentException("Unknown Ch1 score key: " + key);
        };
    }

    /** ch1 — 9/8 Aksak palace courtyard theme in D Rast / Ussak (18.0 s seamless loop). */
    private static VatanScoreCore.Score themeCh1() {
        double d3 = 146.83;
        double d4 = 293.66;
        double[] rast = VatanScoreCore.SCALE_RAST;
        double[] ussak = VatanScoreCore.SCALE_USSAK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(18.0, true, 0.35, 0.72, 0.90);

        // Gentle Ottoman 9/8 (2+2+2+3) frame drum groove (6 bars * 3.0 s = 18.0 s)
        for (int bar = 0; bar < 6; bar++) {
            b.percBar(bar * 3.0, 3.0 / 9.0, bar < 2 ? "D.t.d.t.." : "D.t.d.Tt.", bar >= 3 ? 0.23 : 0.17);
        }

        // Ud modal foundation & harmonic drone
        b.chord(0.0, 6.2, d3, rast, new int[]{0, 4}, 0.22, VatanScoreCore.INST_CELLO, 0.36);
        b.chord(6.0, 6.2, d3, ussak, new int[]{0, 4, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(12.0, 6.1, d3, rast, new int[]{3, 5, 7}, 0.22, VatanScoreCore.INST_STRINGS, 0.40);

        // Section A: lyrical Ud & Kanun garden motif
        b.arp(0.0, 0.33, 2.2, d3, rast, new int[]{0, 2, 4, 5, 4, 2, 1, 0}, 0.21, VatanScoreCore.INST_UD, 0.60);
        b.arp(3.0, 0.33, 2.0, d3, rast, new int[]{2, 4, 7, 5, 4, 2, 0}, 0.17, VatanScoreCore.INST_KANUN, 0.66);

        // Section B: princely Ney melody in Ussak inflection
        b.phrase(6.0, 0.3333, d4, ussak,
                new int[]{0, 2, 3, 4, 5, 4, 3, 2, 1, 2, 0},
                new double[]{2.0, 1.0, 1.5, 2.0, 1.5, 1.0, 1.5, 1.5, 1.0, 1.5, 3.0},
                new double[]{0.32, 0.36, 0.40, 0.42, 0.38, 0.34, 0.36, 0.32, 0.28, 0.30, 0.26},
                VatanScoreCore.INST_NEY, 0.54);

        // Section C: warm Strings answer + kanun cascade returning to D
        b.phrase(12.0, 0.3333, d3, rast,
                new int[]{7, 6, 5, 4, 5, 4, 2, 1, 0},
                new double[]{2.0, 1.0, 1.5, 2.0, 1.0, 1.5, 2.0, 1.5, 4.0},
                new double[]{0.28, 0.28, 0.30, 0.32, 0.28, 0.26, 0.24, 0.22, 0.20},
                VatanScoreCore.INST_CELLO, 0.48);
        b.arp(15.0, 0.28, 2.1, d4, rast, new int[]{4, 2, 1, 0, 2, 0}, 0.15, VatanScoreCore.INST_KANUN, 0.62);
        return b.build();
    }

    /** ch1:amasya — 48.0 s Yeşilırmak twilight & poet's garden in E Huseyni / Ussak (16 bars × 3.0 s). */
    private static VatanScoreCore.Score themeAmasya() {
        double e2 = 82.41;
        double e3 = 164.81;
        double e4 = 329.63;
        double[] hu = VatanScoreCore.SCALE_HUSEYNI;
        double[] us = VatanScoreCore.SCALE_USSAK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(48.0, true, 0.39, 0.76, 0.89);

        b.note(0.0, 12.0, 290.0, 0.06, VatanScoreCore.INST_WIND, 0.36, 0, 0);
        b.note(38.0, 10.0, 290.0, 0.06, VatanScoreCore.INST_WIND, 0.36, 0, 0);

        // Gentle river-side cello drone & strings harmonic arc
        b.chord(0.0, 6.2, e2, hu, new int[]{0, 4}, 0.22, VatanScoreCore.INST_CELLO, 0.32);
        b.chord(6.0, 6.2, e2, hu, new int[]{0, 4, 7}, 0.22, VatanScoreCore.INST_STRINGS, 0.40);
        b.chord(12.0, 6.2, e2, us, new int[]{2, 4, 7}, 0.23, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(18.0, 6.2, e2, us, new int[]{-1, 3, 6}, 0.23, VatanScoreCore.INST_STRINGS, 0.42);
        b.chord(24.0, 6.2, e2, hu, new int[]{0, 4, 7}, 0.24, VatanScoreCore.INST_CHOIR, 0.34);
        b.chord(30.0, 6.2, e2, hu, new int[]{3, 5, 7}, 0.23, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(36.0, 6.2, e2, us, new int[]{0, 4, 7}, 0.22, VatanScoreCore.INST_STRINGS, 0.38);
        b.chord(42.0, 6.0, e2, hu, new int[]{0, 4}, 0.20, VatanScoreCore.INST_CELLO, 0.28);

        // Soft 6/8 bendir entering for middle stanzas
        for (int bar = 4; bar < 12; bar++) {
            b.percBar(bar * 3.0, 0.25, bar % 2 == 0 ? "D...t.d...t." : "D..t..d.Tt..", bar >= 8 ? 0.19 : 0.14);
        }

        // Lyrical Ud & Kanun river ripples
        b.arp(0.4, 0.38, 2.2, e3, hu, new int[]{0, 2, 4, 5, 4, 2, 0}, 0.15, VatanScoreCore.INST_UD, 0.56);
        b.arp(6.4, 0.34, 2.2, e4, hu, new int[]{4, 2, 0, 2, 4, 5, 4}, 0.125, VatanScoreCore.INST_KANUN, 0.62);
        b.arp(24.3, 0.30, 2.0, e4, hu, new int[]{0, 2, 4, 6, 4, 2, 0}, 0.13, VatanScoreCore.INST_KANUN, 0.64);
        b.arp(36.5, 0.38, 2.2, e3, us, new int[]{4, 2, 1, 0, 2, 0}, 0.14, VatanScoreCore.INST_UD, 0.50);

        // Expressive Ney singing the Amasya valley poem
        b.phrase(1.2 / 0.52, 0.52, e4, hu,
                new int[]{0, 2, 4, 5, 6, 4, 2, 1, 0},
                new double[]{1.8, 1.0, 2.0, 1.3, 1.6, 1.4, 1.3, 1.2, 2.8},
                new double[]{0.27, 0.30, 0.34, 0.32, 0.35, 0.30, 0.27, 0.24, 0.22},
                VatanScoreCore.INST_NEY, 0.50);
        b.phrase(12.6 / 0.50, 0.50, e3, us,
                new int[]{4, 3, 2, 1, 2, 4, 5, 4, 2, 0},
                new double[]{1.6, 1.1, 1.4, 1.2, 1.4, 1.8, 1.3, 1.4, 1.2, 2.8},
                new double[]{0.29, 0.27, 0.30, 0.28, 0.29, 0.32, 0.30, 0.27, 0.24, 0.22},
                VatanScoreCore.INST_CELLO, 0.42);
        b.phrase(26.0 / 0.52, 0.52, e4, hu,
                new int[]{4, 5, 7, 6, 4, 2, 3, 2, 0},
                new double[]{1.6, 1.2, 2.2, 1.2, 1.6, 1.2, 1.3, 1.3, 2.6},
                new double[]{0.28, 0.31, 0.35, 0.30, 0.28, 0.25, 0.26, 0.23, 0.21},
                VatanScoreCore.INST_NEY, 0.54);
        b.phrase(39.0 / 0.58, 0.58, e4, hu,
                new int[]{2, 1, 0, -1, 0},
                new double[]{1.8, 1.6, 2.0, 1.5, 4.0},
                new double[]{0.22, 0.20, 0.18, 0.15, 0.13},
                VatanScoreCore.INST_NEY, 0.42);
        return b.build();
    }

    /** ch1:sefer — 42.0 s imperial campaign march in F Kurdi / Phrygian (14 bars × 3.0 s). */
    private static VatanScoreCore.Score themeSefer() {
        double f2 = 87.31;
        double f3 = 174.61;
        double[] ku = VatanScoreCore.SCALE_KURDI;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(42.0, true, 0.33, 0.71, 0.90);

        // Steady campaign davul & bendir cadence (14 bars × 3.0 s = 42.0 s)
        for (int bar = 0; bar < 14; bar++) {
            String pat = switch (bar % 4) {
                case 0 -> "D..t.d.t.";
                case 1 -> "D.t.d.T..";
                case 2 -> "D.t.D.TT.";
                default -> (bar == 13) ? "D...t...." : "D.d.T.tS.";
            };
            double pAmp = bar < 2 ? 0.19 : (bar >= 12 ? 0.18 : 0.27);
            b.percBar(bar * 3.0, 3.0 / 9.0, pat, pAmp);
        }

        // Low string foundation
        b.chord(0.0, 6.2, f2, ku, new int[]{0, 4}, 0.25, VatanScoreCore.INST_CELLO, 0.44);
        b.chord(6.0, 6.2, f2, ku, new int[]{3, 5, 7}, 0.26, VatanScoreCore.INST_STRINGS, 0.50);
        b.chord(12.0, 6.2, f2, ph, new int[]{0, 1, 4}, 0.27, VatanScoreCore.INST_STRINGS, 0.54);
        b.chord(18.0, 6.2, f2, ku, new int[]{0, 4, 7}, 0.28, VatanScoreCore.INST_STRINGS, 0.56);
        b.chord(24.0, 6.2, f2, ku, new int[]{1, 4, 6}, 0.26, VatanScoreCore.INST_STRINGS, 0.52);
        b.chord(30.0, 6.2, f2, ph, new int[]{0, 3, 4}, 0.26, VatanScoreCore.INST_CELLO, 0.48);
        b.chord(36.0, 6.0, f2, ku, new int[]{0, 4}, 0.23, VatanScoreCore.INST_CELLO, 0.40);

        // Driving plucked ud ostinato across middle section
        for (int bar = 2; bar < 12; bar++) {
            double[] sc = (bar >= 4 && bar < 6) || (bar >= 10) ? ph : ku;
            b.arp(bar * 3.0 + 0.05, 0.33, 1.1, f3, sc,
                    new int[]{0, 4, 3, 1, 0, 4, 1, 0},
                    0.135, VatanScoreCore.INST_UD, 0.60);
        }

        // Bold horn war-banner statements
        b.phrase(1.0 / 0.46, 0.46, f3, ku,
                new int[]{0, 0, 1, 3, 4, 3, 1, 0},
                new double[]{1.2, 1.0, 1.4, 1.6, 2.4, 1.2, 1.4, 2.8},
                new double[]{0.32, 0.30, 0.35, 0.38, 0.42, 0.35, 0.32, 0.28},
                VatanScoreCore.INST_HORN, 0.64);
        b.phrase(13.0 / 0.46, 0.46, f3, ph,
                new int[]{4, 1, 2, 3, 4, 1, 0},
                new double[]{1.5, 1.1, 1.3, 1.5, 2.2, 1.5, 2.8},
                new double[]{0.34, 0.36, 0.33, 0.37, 0.41, 0.34, 0.29},
                VatanScoreCore.INST_HORN, 0.68);
        b.phrase(22.0 / 0.48, 0.48, f3 * 2, ku,
                new int[]{4, 3, 1, 0, 3, 4, 5, 4, 1, 0},
                new double[]{1.4, 1.1, 1.3, 1.5, 1.2, 1.4, 1.6, 1.3, 1.4, 2.6},
                new double[]{0.27, 0.25, 0.28, 0.26, 0.29, 0.31, 0.33, 0.28, 0.25, 0.22},
                VatanScoreCore.INST_NEY, 0.56);
        b.phrase(34.0 / 0.52, 0.52, f3, ku,
                new int[]{3, 1, 0, -1, 0},
                new double[]{1.5, 1.4, 1.8, 1.6, 3.6},
                new double[]{0.26, 0.24, 0.22, 0.19, 0.16},
                VatanScoreCore.INST_CELLO, 0.38);
        return b.build();
    }

    /** ch1:ege — 45.0 s Saruhan / Aegean sunlit courtyard & cypress breeze in C Rast / Buselik (15 bars × 3.0 s). */
    private static VatanScoreCore.Score themeEge() {
        double c3 = 130.81;
        double c4 = 261.63;
        double[] rast = VatanScoreCore.SCALE_RAST;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(45.0, true, 0.36, 0.73, 0.89);

        b.note(0.0, 9.0, 380.0, 0.055, VatanScoreCore.INST_WIND, 0.44, 0, 0);
        b.note(36.0, 9.0, 380.0, 0.055, VatanScoreCore.INST_WIND, 0.44, 0, 0);

        // Warm sunlit string pads
        b.chord(0.0, 6.2, c3, rast, new int[]{0, 4, 7}, 0.22, VatanScoreCore.INST_STRINGS, 0.48);
        b.chord(6.0, 6.2, c3, rast, new int[]{2, 4, 7}, 0.23, VatanScoreCore.INST_STRINGS, 0.52);
        b.chord(12.0, 6.2, c3, bu, new int[]{0, 2, 4}, 0.23, VatanScoreCore.INST_STRINGS, 0.54);
        b.chord(18.0, 6.2, c3, bu, new int[]{3, 5, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.58);
        b.chord(24.0, 6.2, c3, rast, new int[]{0, 4, 7}, 0.25, VatanScoreCore.INST_CHOIR, 0.44);
        b.chord(30.0, 6.2, c3, rast, new int[]{3, 5, 7}, 0.23, VatanScoreCore.INST_STRINGS, 0.50);
        b.chord(36.0, 9.0, c3, rast, new int[]{0, 4}, 0.21, VatanScoreCore.INST_CELLO, 0.38);

        // Sparkling Aegean kanun cascades & light frame drum sway
        for (int bar = 0; bar < 15; bar++) {
            double[] sc = (bar >= 4 && bar < 8) ? bu : rast;
            if (bar < 13) {
                b.arp(bar * 3.0 + 0.08, 0.30, 1.8, c4, sc,
                        new int[]{0, 2, 4, 7, 4, 2, 0},
                        0.125 + (bar >= 6 && bar < 10 ? 0.025 : 0.0),
                        VatanScoreCore.INST_KANUN, 0.68);
            }
            if (bar >= 2 && bar < 12) {
                b.percBar(bar * 3.0, 0.375, "D..t.t..", bar >= 6 && bar < 10 ? 0.19 : 0.14);
            }
        }

        // Graceful Ud & Ney coastal melody
        b.phrase(1.5 / 0.44, 0.44, c4, rast,
                new int[]{0, 1, 2, 4, 5, 4, 2, 4, 2, 0},
                new double[]{1.2, 1.0, 1.5, 2.0, 1.4, 1.3, 1.2, 1.5, 1.2, 2.6},
                new double[]{0.27, 0.29, 0.32, 0.35, 0.33, 0.29, 0.27, 0.30, 0.26, 0.23},
                VatanScoreCore.INST_UD, 0.64);
        b.phrase(13.0 / 0.48, 0.48, c4, bu,
                new int[]{2, 4, 5, 7, 6, 4, 2, 4, 0},
                new double[]{1.4, 1.6, 1.3, 2.2, 1.3, 1.5, 1.2, 1.6, 2.8},
                new double[]{0.26, 0.29, 0.31, 0.34, 0.30, 0.27, 0.25, 0.26, 0.22},
                VatanScoreCore.INST_NEY, 0.58);
        b.phrase(26.5 / 0.48, 0.48, c4, rast,
                new int[]{4, 5, 7, 5, 4, 2, 1, 0},
                new double[]{1.5, 1.2, 2.4, 1.4, 1.6, 1.3, 1.4, 3.0},
                new double[]{0.28, 0.30, 0.34, 0.29, 0.27, 0.24, 0.22, 0.20},
                VatanScoreCore.INST_HORN, 0.52);
        b.phrase(37.0 / 0.56, 0.56, c4, rast,
                new int[]{4, 2, 1, 0},
                new double[]{2.0, 1.8, 2.0, 3.8},
                new double[]{0.22, 0.20, 0.17, 0.14},
                VatanScoreCore.INST_NEY, 0.48);
        return b.build();
    }

    /** GOOD — Sultan Mustafa Han: radiant G Rast & Buselik imperial procession (9.5 s). */
    private static VatanScoreCore.Score endAltinCag() {
        double g3 = 196.00;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.5, false, 0.36, 0.74, 0.92);
        b.percBar(0.0, 0.38, "D..t.tD.t.t.D.S.", 0.30);
        b.chord(0.0, 4.6, g3 * 0.5, bu, new int[]{0, 4, 7}, 0.30, VatanScoreCore.INST_STRINGS, 0.58);
        b.chord(4.4, 5.0, g3 * 0.5, bu, new int[]{0, 2, 4, 7}, 0.34, VatanScoreCore.INST_CHOIR, 0.52);
        b.phrase(0.2, 0.42, g3, bu,
                new int[]{0, 2, 4, 7, 9, 8, 7, 4, 7},
                new double[]{1.2, 1.0, 1.5, 2.0, 1.5, 1.2, 2.0, 1.5, 4.0},
                new double[]{0.32, 0.36, 0.40, 0.44, 0.42, 0.38, 0.40, 0.34, 0.32},
                VatanScoreCore.INST_HORN, 0.68);
        b.arp(1.8, 0.24, 2.5, g3, bu, new int[]{0, 2, 4, 7, 9, 11}, 0.18, VatanScoreCore.INST_KANUN, 0.76);
        b.arp(5.0, 0.26, 2.8, g3, bu, new int[]{4, 7, 9, 11, 14}, 0.20, VatanScoreCore.INST_KANUN, 0.80);
        b.note(4.8, 4.2, VatanScoreCore.degFreq(g3 * 2, bu, 0), 0.22, VatanScoreCore.INST_NEY, 0.62);
        return b.build();
    }

    /** GOOD — Islahat Sultani: crisp 3/4 guild & scholar chamber dance in C Rast (9.0 s). */
    private static VatanScoreCore.Score endIslahatSultani() {
        double c3 = 130.81;
        double[] rast = VatanScoreCore.SCALE_RAST;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.0, false, 0.30, 0.68, 0.90);
        for (int bar = 0; bar < 5; bar++) {
            b.percBar(bar * 1.5, 0.25, "D.t.t.", 0.20);
        }
        b.chord(0.0, 4.5, c3, rast, new int[]{0, 4, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.56);
        b.chord(4.4, 4.5, c3, rast, new int[]{0, 2, 4, 7}, 0.28, VatanScoreCore.INST_STRINGS, 0.62);
        b.phrase(0.0, 0.34, c3 * 2, rast,
                new int[]{0, 1, 2, 4, 2, 3, 4, 5, 7, 5, 4, 2, 0},
                new double[]{1.0, 1.0, 1.5, 2.0, 1.0, 1.0, 1.5, 1.5, 2.0, 1.0, 1.5, 1.5, 3.5},
                new double[]{0.28, 0.30, 0.34, 0.38, 0.32, 0.32, 0.36, 0.38, 0.42, 0.34, 0.32, 0.28, 0.24},
                VatanScoreCore.INST_UD, 0.68);
        b.phrase(2.8, 0.42, c3 * 2, rast,
                new int[]{4, 5, 7, 9, 7},
                new double[]{1.5, 1.5, 2.5, 2.0, 3.5},
                new double[]{0.24, 0.26, 0.30, 0.28, 0.22},
                VatanScoreCore.INST_NEY, 0.60);
        b.arp(5.0, 0.20, 2.2, c3 * 2, rast, new int[]{0, 2, 4, 7, 9, 7, 4}, 0.16, VatanScoreCore.INST_KANUN, 0.72);
        return b.build();
    }

    /** NEUTRAL — Yeniceri Ihtilali: forceful 4/4 janissary march in F Kurdi (8.8 s). */
    private static VatanScoreCore.Score endYeniceriIhtilali() {
        double f2 = 87.31;
        double f3 = 174.61;
        double[] kurdi = VatanScoreCore.SCALE_KURDI;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(8.8, false, 0.28, 0.66, 0.94);
        for (int bar = 0; bar < 4; bar++) {
            b.percBar(bar * 1.9, 0.2375, bar == 3 ? "D.D.T.S." : "D.t.D.TT", 0.38);
        }
        b.chord(0.0, 8.2, f2, kurdi, new int[]{0, 4}, 0.30, VatanScoreCore.INST_CELLO, 0.50);
        b.phrase(0.1, 0.44, f3, kurdi,
                new int[]{0, 0, 1, 3, 4, 3, 1, 0, -1, 0},
                new double[]{1.0, 1.0, 1.0, 1.5, 2.0, 1.0, 1.5, 1.5, 1.5, 3.5},
                new double[]{0.38, 0.34, 0.40, 0.42, 0.46, 0.38, 0.36, 0.40, 0.34, 0.30},
                VatanScoreCore.INST_HORN, 0.76);
        b.chord(3.8, 4.4, f3, kurdi, new int[]{0, 2, 4}, 0.26, VatanScoreCore.INST_STRINGS, 0.58);
        return b.build();
    }

    /** NEUTRAL — Akoyuk Sehzadesi: deeply poignant historical elegy in E Ussak (10.5 s). */
    private static VatanScoreCore.Score endAkoyukSehzadesi() {
        double e3 = 164.81;
        double[] ussak = VatanScoreCore.SCALE_USSAK;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(10.5, false, 0.42, 0.80, 0.88);
        b.note(0.0, 9.8, 220.0, 0.08, VatanScoreCore.INST_WIND, 0.35, 0, 0);
        b.chord(0.0, 10.0, e3 * 0.5, ussak, new int[]{0, 4}, 0.26, VatanScoreCore.INST_CHOIR, 0.26);
        b.phrase(0.4, 0.62, e3 * 2, ussak,
                new int[]{4, 3, 2, 1, 0, 2, 1, 0, -1, 0},
                new double[]{2.0, 1.2, 1.5, 1.8, 2.2, 1.2, 1.4, 2.0, 1.2, 2.2},
                new double[]{0.32, 0.30, 0.34, 0.30, 0.28, 0.26, 0.24, 0.22, 0.18, 0.14},
                VatanScoreCore.INST_NEY, 0.42);
        b.arp(2.0, 0.55, 2.6, e3, ussak, new int[]{0, 2, 4, 2, 1, 0}, 0.15, VatanScoreCore.INST_UD, 0.40);
        b.note(5.2, 4.8, VatanScoreCore.degFreq(e3, ussak, 0), 0.26, VatanScoreCore.INST_CELLO, 0.30);
        return b.build();
    }

    /** BAD — Kanli Saltanat: grim fratricide drumbeat & biting A Phrygian tritone swells (8.6 s). */
    private static VatanScoreCore.Score endKanliSaltanat() {
        double a2 = 110.00;
        double[] ph = VatanScoreCore.SCALE_PHRYGIAN;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(8.6, false, 0.34, 0.72, 0.92);
        for (int bar = 0; bar < 4; bar++) {
            b.percBar(bar * 1.95, 0.39, "D.t.d", 0.34);
        }
        b.chord(0.0, 4.2, a2, ph, new int[]{0, 1, 4}, 0.30, VatanScoreCore.INST_CELLO, 0.42);
        b.chord(4.0, 4.3, a2, ph, new int[]{0, 3, 4}, 0.32, VatanScoreCore.INST_STRINGS, 0.62);
        b.phrase(0.4, 0.48, a2 * 2, ph,
                new int[]{4, 1, 2, 0, 1, -1, 0},
                new double[]{1.5, 1.0, 1.5, 2.0, 1.8, 1.5, 3.2},
                new double[]{0.38, 0.42, 0.36, 0.40, 0.34, 0.30, 0.26},
                VatanScoreCore.INST_HORN, 0.70);
        b.note(0.0, 2.2, 2400.0, 0.16, VatanScoreCore.INST_SHIMMER, 0.65, 0, 0);
        return b.build();
    }

    /** BAD — Sonmus Ocak: cold sparse embers in B Nihavend (9.2 s). */
    private static VatanScoreCore.Score endSonmusOcak() {
        double b2 = 123.47;
        double[] niha = VatanScoreCore.SCALE_NIHAVEND;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(9.2, false, 0.44, 0.80, 0.88);
        b.note(0.0, 8.8, 160.0, 0.10, VatanScoreCore.INST_WIND, 0.26, 0, 0);
        b.note(0.1, 2.0, 58.0, 0.32, VatanScoreCore.INST_DRUM_LOW, 0.24, 0, 0);
        b.phrase(0.4, 0.70, b2 * 2, niha,
                new int[]{2, 1, 0, -1, -3, -4},
                new double[]{1.8, 1.5, 2.0, 1.6, 2.0, 3.0},
                new double[]{0.32, 0.28, 0.26, 0.22, 0.20, 0.15},
                VatanScoreCore.INST_CELLO, 0.26);
        b.arp(2.8, 0.72, 2.4, b2 * 2, niha, new int[]{4, 2, 0}, 0.12, VatanScoreCore.INST_KANUN, 0.34);
        return b.build();
    }
}
