package com.vatan.core;

/**
 * Original 84.0-second Anatolian-symphonic menu overture for VATAN (22,050 Hz mono PCM).
 * Purely procedural via VatanScoreCore.ScoreBuilder — zero samples, zero borrowed melodies.
 *
 * Cyclic form (28 bars × 3.0 s = 84.0 s seamless loop, centered on G):
 *   I.   0.0–12.0 s  Dawn Breath (G Rast, pp -> p): wind bed, pedal fifths, solitary Ney motif.
 *   II. 12.0–27.0 s  Courtyard Dialogue (G Ussak, mp): Strings swell, Ud <-> Kanun counterpoint, soft bendir.
 *   III.27.0–42.0 s  Rising Resolve (G Nihavend, mf): Cello inversion, noble Horn call, fuller 6/8 groove.
 *   IV. 42.0–54.0 s  Quiet Reflection (D Hicaz, pp): percussion tacet, Choir whisper, fragile Ney & Cello.
 *   V.  54.0–72.0 s  Horizon & Climax (G Huseyni -> Rast/Buselik, mf -> f): balanced orchestral crest.
 *   VI. 72.0–84.0 s  Natural Cadence Home (G Rast, mp -> pp): written ritardando folding into Bar 1.
 */
final class MenuTheme {
    private static final double LOOP_SEC = 84.0;
    private static final double G2 = 98.00;
    private static final double G3 = 196.00;
    private static final double G4 = 392.00;
    private static final double D3 = 146.83;
    private static final double D4 = 293.66;

    private MenuTheme() {
    }

    static VatanScoreCore.Score build() {
        double[] rast = VatanScoreCore.SCALE_RAST;
        double[] ussak = VatanScoreCore.SCALE_USSAK;
        double[] niha = VatanScoreCore.SCALE_NIHAVEND;
        double[] hicaz = VatanScoreCore.SCALE_HICAZ;
        double[] huseyni = VatanScoreCore.SCALE_HUSEYNI;
        double[] buselik = VatanScoreCore.SCALE_BUSELIK;

        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(
                LOOP_SEC, true, 0.36, 0.74, 0.90);

        // =========================================================================
        // PART I — DAWN BREATH (0.0 – 12.0 s) : Solitary Ney & Horizon Drone
        // =========================================================================
        b.note(0.0, 12.8, 310.0, 0.085, VatanScoreCore.INST_WIND, 0.36, 0.0, 0.0);
        b.chord(0.0, 6.4, G2, rast, new int[]{0, 4}, 0.21, VatanScoreCore.INST_CELLO, 0.28);
        b.chord(6.0, 6.3, G2, rast, new int[]{0, 4}, 0.22, VatanScoreCore.INST_CELLO, 0.32);

        // Opening statement of the 6-note signature motif (0-2-4-5-4-2) with human breathing room
        melodyAt(b, 0.95, 0.50, G3, rast,
                new int[]{0, 2, 4, 5, 4, 2},
                new double[]{1.65, 0.60, 2.15, 1.05, 1.15, 2.00},
                new double[]{0.25, 0.28, 0.36, 0.35, 0.31, 0.27},
                VatanScoreCore.INST_NEY, 0.50);

        // Quiet crystalline Kanun halo answering the pause
        b.arp(5.15, 0.27, 2.3, G4, rast, new int[]{0, 2, 4, 2}, 0.105, VatanScoreCore.INST_KANUN, 0.58);

        // Second breathy phrase answering downward (3-2-1-0-2-1-0)
        melodyAt(b, 6.35, 0.50, G3, rast,
                new int[]{3, 2, 1, 0, -1, 0, 2, 1, 0},
                new double[]{1.10, 0.95, 0.80, 1.75, 0.90, 0.90, 1.15, 0.85, 2.30},
                new double[]{0.30, 0.28, 0.26, 0.24, 0.20, 0.22, 0.27, 0.24, 0.21},
                VatanScoreCore.INST_NEY, 0.46);

        b.arp(10.35, 0.30, 2.1, G3, rast, new int[]{4, 2, 0, 4}, 0.12, VatanScoreCore.INST_UD, 0.46);

        // =========================================================================
        // PART II — COURTYARD DIALOGUE (12.0 – 27.0 s) : Strings, Ud <-> Kanun
        // =========================================================================
        // Warm modal harmonic bed in G Ussak (i -> VII -> VI -> V -> i)
        b.chord(12.0, 3.2, G2, ussak, new int[]{0, 4, 7}, 0.20, VatanScoreCore.INST_STRINGS, 0.36);
        b.chord(15.0, 3.2, G2, ussak, new int[]{-1, 3, 6}, 0.21, VatanScoreCore.INST_STRINGS, 0.38);
        b.chord(18.0, 3.2, G2, ussak, new int[]{-2, 2, 5}, 0.22, VatanScoreCore.INST_STRINGS, 0.42);
        b.chord(21.0, 3.2, G2, ussak, new int[]{4, 6, 8}, 0.23, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(24.0, 3.3, G2, ussak, new int[]{0, 4, 7}, 0.21, VatanScoreCore.INST_CELLO, 0.38);

        // Restrained Ottoman 6/8 bendir heartbeat entering at bar 6 (15.0 s)
        for (int bar = 5; bar < 9; bar++) {
            double t = bar * 3.0;
            String pat = (bar == 5) ? "D.....t....." : (bar < 8 ? "D...t.d...t." : "D..t..d.Tt..");
            b.percBar(t, 0.25, pat, 0.13 + (bar - 5) * 0.02);
        }

        // Ud carries the ornate motif variation
        melodyAt(b, 12.10, 0.46, G3, ussak,
                new int[]{0, 2, 3, 4, 3, 2, 1, 2, 0},
                new double[]{0.95, 0.55, 0.65, 1.35, 0.65, 0.70, 0.60, 0.75, 1.40},
                new double[]{0.23, 0.22, 0.25, 0.27, 0.23, 0.22, 0.20, 0.22, 0.21},
                VatanScoreCore.INST_UD, 0.58);

        // Kanun responds in delicate shimmering upper register
        b.arp(15.25, 0.23, 1.75, G4, ussak, new int[]{2, 4, 5, 4, 2, 0, 2}, 0.135, VatanScoreCore.INST_KANUN, 0.64);

        // Ney rises gently over the Ud/Kanun conversation
        melodyAt(b, 18.08, 0.50, G4, ussak,
                new int[]{0, 2, 3, 4, 5, 4, 3, 2, 1, 0},
                new double[]{1.40, 0.85, 1.15, 2.00, 1.25, 1.10, 1.20, 1.10, 1.00, 2.25},
                new double[]{0.26, 0.29, 0.32, 0.35, 0.33, 0.29, 0.30, 0.26, 0.24, 0.22},
                VatanScoreCore.INST_NEY, 0.54);

        // Ud lower-register response + kanun cadential drop into Part III
        b.arp(21.40, 0.26, 1.8, G3, ussak, new int[]{4, 3, 2, 1, 0, 2, 4}, 0.17, VatanScoreCore.INST_UD, 0.56);
        b.arp(24.30, 0.28, 2.0, G4, niha, new int[]{4, 2, 1, 0, 2, 0}, 0.125, VatanScoreCore.INST_KANUN, 0.56);

        // =========================================================================
        // PART III — RISING RESOLVE (27.0 – 42.0 s) : G Nihavend Cello & Horn
        // =========================================================================
        b.chord(27.0, 3.2, G2, niha, new int[]{0, 2, 4}, 0.24, VatanScoreCore.INST_STRINGS, 0.40);
        b.chord(30.0, 3.2, G2, niha, new int[]{-2, 0, 2}, 0.25, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(33.0, 3.2, G2, niha, new int[]{2, 4, 6}, 0.26, VatanScoreCore.INST_STRINGS, 0.48);
        b.chord(36.0, 3.2, G2, niha, new int[]{3, 5, 7}, 0.27, VatanScoreCore.INST_CHOIR, 0.42);
        b.chord(39.0, 3.2, G2, niha, new int[]{4, 6, 8}, 0.22, VatanScoreCore.INST_STRINGS, 0.40);

        // Cello takes the signature motif inverted & broadened
        melodyAt(b, 27.18, 0.52, G3, niha,
                new int[]{4, 2, 0, -1, 0, 2, 3, 2, 0},
                new double[]{1.65, 1.00, 1.50, 1.10, 1.05, 1.40, 1.10, 1.00, 1.90},
                new double[]{0.32, 0.30, 0.34, 0.29, 0.31, 0.34, 0.33, 0.30, 0.28},
                VatanScoreCore.INST_CELLO, 0.46);

        // Rhythmic plucked Ud accompaniment
        for (int bar = 9; bar < 13; bar++) {
            double t = bar * 3.0;
            int rootDeg = (bar == 10) ? -2 : (bar == 11 ? 2 : (bar == 12 ? 3 : 0));
            b.arp(t + 0.04, 0.50, 0.95, G3, niha,
                    new int[]{rootDeg, rootDeg + 4, rootDeg + 2, rootDeg + 4, rootDeg + 2, rootDeg},
                    0.135, VatanScoreCore.INST_UD, 0.54);
        }

        // Noble French Horn call rising out of the low strings
        melodyAt(b, 33.05, 0.50, G3, niha,
                new int[]{4, 5, 7, 6, 4, 2, 4},
                new double[]{1.90, 1.05, 2.55, 1.15, 1.45, 1.10, 2.40},
                new double[]{0.30, 0.34, 0.39, 0.35, 0.31, 0.27, 0.24},
                VatanScoreCore.INST_HORN, 0.56);

        // Driving yet stately percussion building into Bar 13 then withdrawing
        for (int bar = 9; bar < 14; bar++) {
            double t = bar * 3.0;
            String pat = switch (bar) {
                case 9, 10 -> "D...t.d.t...";
                case 11 -> "D.t.d.T.t...";
                case 12 -> "D.t.d.T.d.t.";
                default -> "D...t......."; // pulls back cleanly into quiet center
            };
            b.percBar(t, 0.25, pat, bar == 12 ? 0.24 : (bar == 13 ? 0.14 : 0.19));
        }

        // Thin descending Kanun bridge fading into stillness at 42.0 s
        b.arp(39.40, 0.34, 2.2, G4, niha, new int[]{4, 2, 1, 0}, 0.10, VatanScoreCore.INST_KANUN, 0.44);

        // =========================================================================
        // PART IV — QUIET REFLECTION (42.0 – 54.0 s) : D Hicaz, Percussion Tacet
        // =========================================================================
        b.note(42.0, 12.2, 270.0, 0.065, VatanScoreCore.INST_WIND, 0.30, 0.0, 0.0);
        b.chord(42.0, 6.2, D3, hicaz, new int[]{0, 4}, 0.19, VatanScoreCore.INST_CHOIR, 0.26);
        b.chord(48.0, 6.2, D3, hicaz, new int[]{0, 3, 4}, 0.20, VatanScoreCore.INST_CHOIR, 0.30);

        // Fragile unaccompanied Ney contemplation
        melodyAt(b, 42.85, 0.56, D4, hicaz,
                new int[]{4, 3, 2, 1, 0, 1, 2, 0},
                new double[]{1.85, 1.15, 1.65, 1.35, 2.00, 1.05, 1.25, 2.20},
                new double[]{0.23, 0.21, 0.25, 0.22, 0.20, 0.19, 0.21, 0.18},
                VatanScoreCore.INST_NEY, 0.40);

        // Sparse solitary Kanun droplets in the stillness
        b.arp(46.20, 0.48, 2.2, D4, hicaz, new int[]{4, 2, 0}, 0.085, VatanScoreCore.INST_KANUN, 0.46);
        b.arp(51.40, 0.44, 2.2, D4, rast, new int[]{0, 2, 4}, 0.095, VatanScoreCore.INST_KANUN, 0.50);

        // Poignant Solo Cello sigh lifting gently back toward G
        melodyAt(b, 48.20, 0.58, D3, hicaz,
                new int[]{2, 1, 0, -1, 0, 3, 4},
                new double[]{1.60, 1.25, 1.50, 1.15, 1.20, 1.25, 2.00},
                new double[]{0.24, 0.22, 0.21, 0.19, 0.21, 0.23, 0.25},
                VatanScoreCore.INST_CELLO, 0.34);

        // =========================================================================
        // PART V — HORIZON & GRAND CLIMAX (54.0 – 72.0 s) : Balanced Full Crest
        // =========================================================================
        // Build (54.0 – 60.0 s) in G Huseyni
        b.chord(54.0, 3.2, G2, huseyni, new int[]{0, 4}, 0.24, VatanScoreCore.INST_CELLO, 0.44);
        b.chord(57.0, 3.2, G2, huseyni, new int[]{0, 4, 7}, 0.27, VatanScoreCore.INST_STRINGS, 0.52);
        b.percBar(54.0, 0.25, "D...t.d...t.", 0.19);
        b.percBar(57.0, 0.25, "D.t.d.T.t.dT", 0.26);

        b.arp(54.15, 0.25, 1.35, G3, huseyni,
                new int[]{0, 2, 4, 5, 4, 2, 4, 5, 6, 4, 2}, 0.145, VatanScoreCore.INST_UD, 0.62);
        b.arp(57.10, 0.25, 1.50, G4, huseyni,
                new int[]{0, 2, 4, 6, 7, 6, 4, 6, 7, 8}, 0.135, VatanScoreCore.INST_KANUN, 0.68);
        melodyAt(b, 56.20, 0.48, G3, huseyni,
                new int[]{2, 4, 5, 6, 7},
                new double[]{1.25, 1.25, 1.20, 1.50, 2.20},
                new double[]{0.24, 0.28, 0.32, 0.35, 0.38},
                VatanScoreCore.INST_HORN, 0.58);

        // Grand Climax (60.0 – 72.0 s): G Rast -> Buselik radiant crest -> open resolve
        b.chord(60.0, 3.2, G2, rast, new int[]{0, 4, 7}, 0.25, VatanScoreCore.INST_STRINGS, 0.60);
        b.chord(63.0, 3.2, G2, buselik, new int[]{3, 5, 7}, 0.26, VatanScoreCore.INST_STRINGS, 0.64);
        b.chord(66.0, 3.2, G2, buselik, new int[]{0, 4, 7}, 0.27, VatanScoreCore.INST_STRINGS, 0.66);
        b.chord(69.0, 3.2, G2, rast, new int[]{4, 6, 8}, 0.23, VatanScoreCore.INST_STRINGS, 0.56);

        // Subtle warm choir foundation in middle octave (never overpowering melody)
        b.chord(60.0, 6.2, G3, rast, new int[]{0, 4}, 0.18, VatanScoreCore.INST_CHOIR, 0.44);
        b.chord(66.0, 6.1, G3, buselik, new int[]{0, 4}, 0.19, VatanScoreCore.INST_CHOIR, 0.48);

        // Heroic transformed statement of the signature motif in Horn (60.0 – 71.0 s)
        melodyAt(b, 60.05, 0.50, G3, rast,
                new int[]{0, 2, 4, 5, 7, 5, 4, 2, 4},
                new double[]{1.45, 0.90, 2.00, 1.05, 2.65, 1.05, 1.50, 1.00, 2.00},
                new double[]{0.34, 0.36, 0.41, 0.40, 0.44, 0.39, 0.37, 0.33, 0.34},
                VatanScoreCore.INST_HORN, 0.72);
        melodyAt(b, 66.05, 0.50, G3, buselik,
                new int[]{4, 7, 9, 8, 7, 5, 4, 2, 0},
                new double[]{1.10, 1.85, 1.95, 1.00, 1.80, 1.05, 1.35, 1.05, 2.15},
                new double[]{0.37, 0.41, 0.44, 0.39, 0.38, 0.34, 0.31, 0.28, 0.26},
                VatanScoreCore.INST_HORN, 0.74);

        // Luminous Ney descant soaring gracefully above the crest (octave higher)
        melodyAt(b, 61.50, 0.52, G4, buselik,
                new int[]{4, 5, 7, 6, 4, 2, 4, 5, 4, 2},
                new double[]{1.50, 1.00, 2.40, 1.15, 1.80, 1.25, 1.40, 1.15, 1.50, 2.25},
                new double[]{0.18, 0.20, 0.24, 0.21, 0.20, 0.17, 0.21, 0.20, 0.18, 0.15},
                VatanScoreCore.INST_NEY, 0.64);

        // Sparkling Kanun downbeat sweeps & warm Ud pulse
        b.arp(60.02, 0.20, 2.2, G4, rast, new int[]{0, 2, 4, 7}, 0.145, VatanScoreCore.INST_KANUN, 0.74);
        b.arp(63.02, 0.20, 2.2, G4, buselik, new int[]{3, 5, 7, 9}, 0.14, VatanScoreCore.INST_KANUN, 0.76);
        b.arp(66.02, 0.20, 2.4, G4, buselik, new int[]{0, 2, 4, 7, 9}, 0.15, VatanScoreCore.INST_KANUN, 0.78);
        b.arp(69.08, 0.25, 2.0, G3, rast, new int[]{4, 2, 0, 2, 4}, 0.14, VatanScoreCore.INST_UD, 0.60);

        // Broad, poised climax percussion (never frantic or booming)
        b.percBar(60.0, 0.25, "D.t.d.T.d.tS", 0.28);
        b.percBar(63.0, 0.25, "D.t.d.T.t.d.", 0.26);
        b.percBar(66.0, 0.25, "D.t.D.T.d.tS", 0.30);
        b.percBar(69.0, 0.25, "D...t.d...t.", 0.20);

        // =========================================================================
        // PART VI — NATURAL CADENCE HOME (72.0 – 84.0 s) : Ritardando into Bar 1
        // =========================================================================
        b.note(74.8, 9.2, 300.0, 0.08, VatanScoreCore.INST_WIND, 0.34, 0.0, 0.0);
        b.chord(72.0, 6.2, G2, rast, new int[]{0, 4, 7}, 0.21, VatanScoreCore.INST_STRINGS, 0.42);
        b.chord(78.0, 6.0, G2, rast, new int[]{0, 4}, 0.19, VatanScoreCore.INST_CELLO, 0.29);

        // One final soft davul heart-beat settling to silence
        b.percBar(72.0, 0.50, "D..t..", 0.18);
        b.note(75.05, 1.35, 64.0, 0.16, VatanScoreCore.INST_DRUM_LOW, 0.34, 0.0, 0.0);

        // Gentle Cello & Ud recall of the opening motif with written-out ritardando
        melodyAt(b, 72.30, 0.56, G3, rast,
                new int[]{4, 2, 1, 0, -1, 0},
                new double[]{1.65, 1.25, 1.40, 2.00, 1.30, 2.50},
                new double[]{0.25, 0.22, 0.20, 0.20, 0.17, 0.16},
                VatanScoreCore.INST_CELLO, 0.36);
        b.arp(74.60, 0.36, 2.2, G3, rast, new int[]{0, 2, 4, 2, 0}, 0.115, VatanScoreCore.INST_UD, 0.46);

        // Closing solitary Ney dissolves gently into G2+D3 open breath matching 0.0 s
        melodyAt(b, 78.10, 0.62, G3, rast,
                new int[]{4, 2, 1, 0},
                new double[]{1.80, 1.60, 1.85, 3.65},
                new double[]{0.23, 0.20, 0.17, 0.14},
                VatanScoreCore.INST_NEY, 0.44);

        return b.build();
    }

    /** Schedules a phrase at an exact start time in seconds using ScoreBuilder's beat interface. */
    private static void melodyAt(VatanScoreCore.ScoreBuilder b, double startSec, double beatSec,
                                 double rootHz, double[] scale, int[] degrees, double[] durBeats,
                                 double[] amps, int inst, double tone) {
        b.phrase(startSec / beatSec, beatSec, rootHz, scale, degrees, durBeats, amps, inst, tone);
    }

    /**
     * menu:divan — 56.0-second contemplative imperial council nocturne (14 bars × 4.0 s).
     * Centered on D Hicaz / Ussak / Nihavend: warm cello drones, ud & ney dialogue, subtle choir halo.
     */
    static VatanScoreCore.Score buildDivan() {
        double d2 = 73.42;
        double d3 = 146.83;
        double d4 = 293.66;
        double[] hicaz = VatanScoreCore.SCALE_HICAZ;
        double[] ussak = VatanScoreCore.SCALE_USSAK;
        double[] niha = VatanScoreCore.SCALE_NIHAVEND;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(56.0, true, 0.40, 0.78, 0.89);

        // Soft courtyard night breeze & warm pedal fifths across the seamless boundary
        b.note(0.0, 14.0, 250.0, 0.055, VatanScoreCore.INST_WIND, 0.30, 0.0, 0.0);
        b.note(44.0, 12.0, 250.0, 0.055, VatanScoreCore.INST_WIND, 0.30, 0.0, 0.0);
        b.chord(0.0, 8.2, d2, hicaz, new int[]{0, 4}, 0.21, VatanScoreCore.INST_CELLO, 0.30);
        b.chord(8.0, 8.2, d2, hicaz, new int[]{0, 3, 4}, 0.22, VatanScoreCore.INST_STRINGS, 0.36);

        // Part I (0–16 s): Ud introduces the council motif, Kanun glints in the pause
        melodyAt(b, 0.8, 0.55, d3, hicaz,
                new int[]{0, 1, 2, 3, 2, 1, 0, 2, 4},
                new double[]{1.6, 1.0, 1.5, 2.0, 1.2, 1.1, 1.8, 1.3, 2.8},
                new double[]{0.25, 0.26, 0.29, 0.32, 0.27, 0.25, 0.23, 0.26, 0.24},
                VatanScoreCore.INST_UD, 0.52);
        b.arp(6.8, 0.36, 2.4, d4, hicaz, new int[]{4, 3, 2, 1, 0, 2}, 0.105, VatanScoreCore.INST_KANUN, 0.56);
        melodyAt(b, 9.0, 0.58, d4, hicaz,
                new int[]{4, 3, 2, 1, 0, -1, 0},
                new double[]{1.8, 1.2, 1.5, 1.3, 1.9, 1.2, 2.8},
                new double[]{0.24, 0.22, 0.25, 0.23, 0.21, 0.19, 0.18},
                VatanScoreCore.INST_NEY, 0.44);

        // Part II (16–32 s): Ussak chamber deliberation with quiet 8/8 bendir pulse
        b.chord(16.0, 4.2, d2, ussak, new int[]{0, 4, 7}, 0.22, VatanScoreCore.INST_STRINGS, 0.40);
        b.chord(20.0, 4.2, d2, ussak, new int[]{-2, 2, 5}, 0.22, VatanScoreCore.INST_STRINGS, 0.42);
        b.chord(24.0, 4.2, d2, ussak, new int[]{-1, 3, 6}, 0.23, VatanScoreCore.INST_STRINGS, 0.44);
        b.chord(28.0, 4.2, d2, hicaz, new int[]{0, 4, 7}, 0.22, VatanScoreCore.INST_CELLO, 0.38);
        for (int bar = 4; bar < 8; bar++) {
            b.percBar(bar * 4.0, 0.50, bar == 4 ? "D...t..." : "D..t.d..", 0.16);
        }
        melodyAt(b, 16.4, 0.50, d3, ussak,
                new int[]{2, 4, 5, 4, 3, 2, 1, 2, 0},
                new double[]{1.4, 1.6, 2.0, 1.2, 1.4, 1.4, 1.2, 1.4, 2.8},
                new double[]{0.28, 0.30, 0.33, 0.29, 0.27, 0.26, 0.24, 0.25, 0.22},
                VatanScoreCore.INST_CELLO, 0.42);
        b.arp(20.2, 0.34, 2.0, d4, ussak, new int[]{0, 2, 4, 5, 4, 2, 0}, 0.12, VatanScoreCore.INST_KANUN, 0.62);
        melodyAt(b, 24.4, 0.52, d4, ussak,
                new int[]{0, 2, 3, 4, 3, 2, 1, 0},
                new double[]{1.6, 1.1, 1.4, 2.0, 1.3, 1.4, 1.3, 2.8},
                new double[]{0.24, 0.27, 0.29, 0.31, 0.27, 0.25, 0.22, 0.20},
                VatanScoreCore.INST_NEY, 0.48);

        // Part III (32–44 s): Nihavend choir whisper & noble muted horn resolve
        b.chord(32.0, 6.2, d3, niha, new int[]{0, 2, 4}, 0.19, VatanScoreCore.INST_CHOIR, 0.34);
        b.chord(38.0, 6.2, d3, niha, new int[]{3, 5, 7}, 0.20, VatanScoreCore.INST_CHOIR, 0.38);
        melodyAt(b, 32.6, 0.54, d3, niha,
                new int[]{4, 5, 7, 5, 4, 2, 4, 0},
                new double[]{1.8, 1.2, 2.4, 1.4, 1.8, 1.3, 1.8, 3.0},
                new double[]{0.26, 0.29, 0.33, 0.29, 0.27, 0.24, 0.25, 0.22},
                VatanScoreCore.INST_HORN, 0.48);
        b.arp(35.8, 0.40, 2.4, d4, niha, new int[]{4, 2, 0, 2, 4}, 0.105, VatanScoreCore.INST_KANUN, 0.54);

        // Part IV (44–56 s): Quiet cadence dissolving into bar 1 D Hicaz drone
        b.chord(44.0, 6.2, d2, hicaz, new int[]{0, 4, 7}, 0.20, VatanScoreCore.INST_STRINGS, 0.32);
        b.chord(50.0, 6.0, d2, hicaz, new int[]{0, 4}, 0.19, VatanScoreCore.INST_CELLO, 0.26);
        b.arp(45.2, 0.42, 2.6, d3, hicaz, new int[]{4, 3, 2, 1, 0}, 0.11, VatanScoreCore.INST_UD, 0.44);
        melodyAt(b, 48.2, 0.60, d4, hicaz,
                new int[]{2, 1, 0, -1, 0},
                new double[]{1.8, 1.6, 2.0, 1.5, 4.0},
                new double[]{0.20, 0.18, 0.17, 0.14, 0.12},
                VatanScoreCore.INST_NEY, 0.40);
        return b.build();
    }

    /**
     * menu:atlas — 60.0-second cartographic horizon overture (15 bars × 4.0 s).
     * Centered on A Buselik / Dorian / Rast: flowing sea-atlas strings, brass horizon theme, kanun compass pulse.
     */
    static VatanScoreCore.Score buildAtlas() {
        double a2 = 110.00;
        double a3 = 220.00;
        double a4 = 440.00;
        double[] bu = VatanScoreCore.SCALE_BUSELIK;
        double[] dor = VatanScoreCore.SCALE_DORIAN;
        double[] rast = VatanScoreCore.SCALE_RAST;
        VatanScoreCore.ScoreBuilder b = new VatanScoreCore.ScoreBuilder(60.0, true, 0.38, 0.75, 0.89);

        // Open sea horizon shimmer & warm low pedal
        b.note(0.0, 12.0, 320.0, 0.065, VatanScoreCore.INST_WIND, 0.38, 0.0, 0.0);
        b.note(48.0, 12.0, 320.0, 0.065, VatanScoreCore.INST_WIND, 0.38, 0.0, 0.0);
        b.chord(0.0, 8.2, a2, bu, new int[]{0, 4}, 0.22, VatanScoreCore.INST_CELLO, 0.34);
        b.chord(8.0, 8.2, a2, bu, new int[]{0, 2, 4}, 0.23, VatanScoreCore.INST_STRINGS, 0.44);

        // Part I (0–16 s): Sparkling compass-rose kanun ostinato & rising ney discovery
        for (int bar = 0; bar < 4; bar++) {
            b.arp(bar * 4.0 + 0.1, 0.50, 1.6, a3, bu,
                    new int[]{0, 4, 2, 4, 5, 4, 2, 0},
                    0.105, VatanScoreCore.INST_KANUN, 0.62);
        }
        melodyAt(b, 2.0, 0.52, a4, bu,
                new int[]{0, 2, 4, 5, 4, 2, 1, 2, 0},
                new double[]{1.5, 1.2, 2.0, 1.4, 1.5, 1.2, 1.2, 1.4, 2.6},
                new double[]{0.23, 0.26, 0.30, 0.28, 0.26, 0.24, 0.22, 0.23, 0.20},
                VatanScoreCore.INST_NEY, 0.52);

        // Part II (16–32 s): Dorian expedition stride with stately bendir & ud fifths
        b.chord(16.0, 4.2, a2, dor, new int[]{0, 4, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.46);
        b.chord(20.0, 4.2, a2, dor, new int[]{3, 5, 7}, 0.24, VatanScoreCore.INST_STRINGS, 0.50);
        b.chord(24.0, 4.2, a2, dor, new int[]{2, 4, 6}, 0.25, VatanScoreCore.INST_STRINGS, 0.52);
        b.chord(28.0, 4.2, a2, dor, new int[]{4, 6, 8}, 0.23, VatanScoreCore.INST_CELLO, 0.44);
        for (int bar = 4; bar < 8; bar++) {
            b.percBar(bar * 4.0, 0.50, bar % 2 == 0 ? "D...t.d." : "D.t.T.t.", 0.19);
            b.arp(bar * 4.0 + 0.05, 0.50, 1.2, a3, dor,
                    new int[]{0, 2, 4, 7, 4, 2, 0, 4},
                    0.125, VatanScoreCore.INST_UD, 0.58);
        }
        melodyAt(b, 16.5, 0.50, a3, dor,
                new int[]{0, 2, 3, 4, 6, 5, 4, 2, 4},
                new double[]{1.4, 1.0, 1.2, 2.0, 1.6, 1.2, 1.6, 1.2, 2.8},
                new double[]{0.29, 0.31, 0.33, 0.36, 0.35, 0.32, 0.30, 0.27, 0.28},
                VatanScoreCore.INST_HORN, 0.58);

        // Part III (32–48 s): Radiant Rast crest across continents (Strings + Choir + Horn)
        b.chord(32.0, 4.2, a2, rast, new int[]{0, 4, 7}, 0.25, VatanScoreCore.INST_STRINGS, 0.56);
        b.chord(36.0, 4.2, a2, rast, new int[]{3, 5, 7}, 0.26, VatanScoreCore.INST_STRINGS, 0.60);
        b.chord(40.0, 4.2, a2, bu, new int[]{0, 4, 7}, 0.26, VatanScoreCore.INST_STRINGS, 0.62);
        b.chord(44.0, 4.2, a2, bu, new int[]{4, 6, 8}, 0.23, VatanScoreCore.INST_STRINGS, 0.52);
        b.chord(34.0, 10.0, a3, rast, new int[]{0, 4}, 0.17, VatanScoreCore.INST_CHOIR, 0.42);
        for (int bar = 8; bar < 12; bar++) {
            b.percBar(bar * 4.0, 0.50, bar == 10 ? "D.t.T.dS" : "D..t.tD.", bar == 10 ? 0.25 : 0.20);
        }
        melodyAt(b, 32.4, 0.50, a3, rast,
                new int[]{0, 2, 4, 7, 6, 5, 4, 5, 7, 4},
                new double[]{1.4, 1.0, 1.8, 2.2, 1.1, 1.2, 1.4, 1.2, 2.0, 2.8},
                new double[]{0.32, 0.35, 0.39, 0.42, 0.37, 0.34, 0.33, 0.35, 0.38, 0.30},
                VatanScoreCore.INST_HORN, 0.66);
        b.arp(36.2, 0.28, 2.2, a4, rast, new int[]{0, 2, 4, 7, 9, 7, 4, 2}, 0.13, VatanScoreCore.INST_KANUN, 0.70);
        b.arp(42.2, 0.32, 2.2, a4, bu, new int[]{4, 2, 0, 2, 4, 2}, 0.12, VatanScoreCore.INST_KANUN, 0.64);

        // Part IV (48–60 s): Gentle horizon ebb returning to bar 1 A Buselik fifth
        b.chord(48.0, 6.2, a2, bu, new int[]{0, 4, 7}, 0.21, VatanScoreCore.INST_STRINGS, 0.38);
        b.chord(54.0, 6.0, a2, bu, new int[]{0, 4}, 0.20, VatanScoreCore.INST_CELLO, 0.28);
        melodyAt(b, 48.6, 0.58, a3, bu,
                new int[]{4, 2, 1, 0, 2, 0},
                new double[]{1.6, 1.4, 1.5, 2.2, 1.4, 3.6},
                new double[]{0.24, 0.22, 0.20, 0.19, 0.17, 0.14},
                VatanScoreCore.INST_CELLO, 0.34);
        melodyAt(b, 53.6, 0.62, a4, bu,
                new int[]{2, 1, 0},
                new double[]{2.2, 2.2, 4.2},
                new double[]{0.18, 0.16, 0.12},
                VatanScoreCore.INST_NEY, 0.42);
        return b.build();
    }
}
