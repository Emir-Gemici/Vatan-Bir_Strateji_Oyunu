package com.vatan.core;

import java.util.Arrays;

/**
 * Pure-Java 21 acoustic-modeled procedural orchestral synthesis core for VATAN (22,050 Hz mono PCM).
 * Drop-in API-compatible upgrade over v1 agy_score/VatanScoreCore.java — all parts preserved.
 *
 * Timbral upgrades (v2 — physical modeling, warmth, organic expression, treble control):
 * - NEY: jet-edge SVF breath turbulence tracking f/2f, embouchure pitch scoop, coupled pressure-brightness,
 *   hollow open-bore odd/even dynamic balance, slow organic drift (no static sine-organ tone).
 * - STRINGS: 5 independently bowed PolyBLEP voices with wide realistic ensemble detune & staggered vibrato,
 *   rosin bow-friction transient, dual-SVF wooden body formants (no 5-harmonic organ buzz).
 * - CELLO: warm PolyBLEP bowed solo voice with chest/bridge wooden formants, bow-change scoop & rosy onset.
 * - UD: true dual-course Karplus-Strong fractional-delay waveguide with soft plectrum comb excitation,
 *   gut/nylon frequency-dependent damping & pear-wood soundboard resonators (no keyboard decay).
 * - KANUN: bright yet warm triple-course Karplus-Strong waveguide with tighter pick excitation,
 *   controlled metallic shimmer & trapezoidal wooden body resonance (no harpsichord/piano harshness).
 * - HORN: PolyBLEP brass wave with lip-chiff onset, bloom-coupled lowpass & resonant bell formants.
 * - DRUM_LOW (davul/timpani): 4 inharmonic circular membrane modes (1.00/1.59/2.14/2.29) + pitch glide
 *   + warm low-passed felt-mallet thump (no white-noise burst).
 * - DRUM_RIM (bendir/def): hollow tuned skin membrane modes + soft wooden hoop knock + gentle bandpass
 *   internal ring buzz (no white-noise click).
 * - SHIMMER (zil): 6 inharmonic metallic partials + narrow warm airy hiss rolled off above ~8.5 kHz.
 * - CHOIR: 3-voice gently detuned formant-shaped oo/ah vowel bank with breathing drift.
 * - WIND: dual-band pink-filtered sweeping highland air.
 * - Master bus: darker 6-comb/3-allpass wooden-hall reverb, gentle warm body tilt, treble roll-off (~6.8 kHz),
 *   DC blocker & smooth tanh soft limiter. Zero heap allocations inside render().
 */
final class VatanScoreCore {
    static final int SAMPLE_RATE = 22050;
    private static final double TWO_PI = Math.PI * 2.0;

    // Instruments
    static final int INST_NEY = 0;       // End-blown reed flute (jet-edge breath + wooden bore)
    static final int INST_UD = 1;        // Double-course Karplus-Strong plucked lute
    static final int INST_STRINGS = 2;   // 5-voice PolyBLEP bowed string ensemble + body formants
    static final int INST_CELLO = 3;     // Solo bowed cello + chest/bridge wooden resonance
    static final int INST_HORN = 4;      // PolyBLEP French horn / boru + dynamic brass bloom
    static final int INST_KANUN = 5;     // Karplus-Strong zither/harp + wooden box resonance
    static final int INST_DRUM_LOW = 6;  // Inharmonic circular-membrane davul / timpani
    static final int INST_DRUM_RIM = 7;  // Tuned Ottoman bendir skin + hoop + soft buzz
    static final int INST_SHIMMER = 8;   // Inharmonic metallic zil / cymbal swell
    static final int INST_CHOIR = 9;     // 3-voice oo/ah formant chamber hum
    static final int INST_WIND = 10;     // Dual-band pink-filtered sweeping air

    // Modal scale intervals in cents (supports subtle Turkish microtonal colors)
    static final double[] SCALE_RAST =      {0, 204, 386, 498, 702, 906, 1088, 1200};
    static final double[] SCALE_USSAK =     {0, 150, 294, 498, 702, 814, 996, 1200};
    static final double[] SCALE_HICAZ =     {0, 112, 386, 498, 702, 814, 1018, 1200};
    static final double[] SCALE_NIHAVEND =  {0, 204, 316, 498, 702, 814, 1088, 1200};
    static final double[] SCALE_HUSEYNI =   {0, 150, 294, 498, 702, 884, 996, 1200};
    static final double[] SCALE_KURDI =     {0, 112, 294, 498, 702, 814, 996, 1200};
    static final double[] SCALE_BUSELIK =   {0, 204, 408, 498, 702, 906, 1110, 1200};
    static final double[] SCALE_PHRYGIAN =  {0, 112, 294, 498, 650, 814, 996, 1200};
    static final double[] SCALE_DORIAN =    {0, 204, 316, 498, 702, 906, 1018, 1200};

    private static final int TABLE_SIZE = 2048;
    private static final float[] SIN_TABLE = new float[TABLE_SIZE];
    static {
        for (int i = 0; i < TABLE_SIZE; i++) {
            SIN_TABLE[i] = (float) Math.sin(TWO_PI * i / TABLE_SIZE);
        }
    }

    static double degFreq(double rootHz, double[] scale, int degree) {
        int len = scale.length - 1;
        int oct = Math.floorDiv(degree, len);
        int idx = Math.floorMod(degree, len);
        double cents = scale[idx] + oct * 1200.0;
        return rootHz * Math.pow(2.0, cents / 1200.0);
    }

    static float fastSin(double phase) {
        double wrapped = phase - Math.floor(phase);
        int idx = (int) (wrapped * TABLE_SIZE) & (TABLE_SIZE - 1);
        return SIN_TABLE[idx];
    }

    /** Optional chapter score bank interface for clean Demo exclusion (zero cross-chapter refs). */
    interface ChapterBank {
        String[] keys();
        Score build(String key);
    }

    /** Compact immutable note event. */
    static final class Note {
        final int startFrame;
        final int durFrames;
        final float freq;
        final float amp;
        final int inst;
        final float tone;     // 0.0 dark .. 1.0 bright (controls expression/filter/timbre)
        final float vibDepth; // Vibrato ratio (e.g., 0.004f)
        final float vibRate;  // Hz

        Note(double startSec, double durSec, double freqHz, double amp, int inst, double tone, double vibDepth, double vibRate) {
            this.startFrame = Math.max(0, (int) Math.round(startSec * SAMPLE_RATE));
            this.durFrames = Math.max(32, (int) Math.round(durSec * SAMPLE_RATE));
            this.freq = (float) freqHz;
            this.amp = (float) amp;
            this.inst = inst;
            this.tone = (float) Math.max(0.0, Math.min(1.0, tone));
            this.vibDepth = (float) vibDepth;
            this.vibRate = (float) vibRate;
        }
    }

    /** Fluent composition builder — exact same API as v1. */
    static final class ScoreBuilder {
        final double loopSec;
        final boolean looping;
        final double reverbMix;
        final double reverbRoom;
        final double masterGain;
        private Note[] buf = new Note[256];
        private int count = 0;

        ScoreBuilder(double loopSec, boolean looping, double reverbMix, double reverbRoom, double masterGain) {
            this.loopSec = loopSec;
            this.looping = looping;
            this.reverbMix = reverbMix;
            this.reverbRoom = reverbRoom;
            this.masterGain = masterGain;
        }

        ScoreBuilder note(double startSec, double durSec, double freqHz, double amp, int inst) {
            return note(startSec, durSec, freqHz, amp, inst, 0.55, defaultVibDepth(inst), defaultVibRate(inst));
        }

        ScoreBuilder note(double startSec, double durSec, double freqHz, double amp, int inst, double tone) {
            return note(startSec, durSec, freqHz, amp, inst, tone, defaultVibDepth(inst), defaultVibRate(inst));
        }

        ScoreBuilder note(double startSec, double durSec, double freqHz, double amp, int inst,
                          double tone, double vibDepth, double vibRate) {
            if (amp <= 0.0001 || durSec <= 0.002) return this;
            if (count == buf.length) buf = Arrays.copyOf(buf, buf.length * 2);
            buf[count++] = new Note(startSec, durSec, freqHz, amp, inst, tone, vibDepth, vibRate);
            return this;
        }

        ScoreBuilder phrase(double startBeat, double beatSec, double rootHz, double[] scale,
                            int[] degrees, double[] durBeats, double[] amps, int inst, double tone) {
            double b = startBeat;
            for (int i = 0; i < degrees.length; i++) {
                double d = durBeats[i];
                if (degrees[i] > Integer.MIN_VALUE / 2 && amps[i] > 0.0) {
                    note(b * beatSec, d * beatSec * 0.98, degFreq(rootHz, scale, degrees[i]), amps[i], inst, tone);
                }
                b += d;
            }
            return this;
        }

        ScoreBuilder chord(double startSec, double durSec, double rootHz, double[] scale,
                           int[] degrees, double amp, int inst, double tone) {
            double per = amp / Math.max(1.0, Math.sqrt(degrees.length));
            for (int i = 0; i < degrees.length; i++) {
                double dTone = Math.min(1.0, tone + (i - 1) * 0.05);
                note(startSec, durSec, degFreq(rootHz, scale, degrees[i]), per, inst, dTone);
            }
            return this;
        }

        ScoreBuilder arp(double startSec, double stepSec, double ringSec, double rootHz, double[] scale,
                         int[] degrees, double amp, int inst, double tone) {
            for (int i = 0; i < degrees.length; i++) {
                double v = amp * (0.86 + 0.14 * Math.sin(i * 1.13));
                note(startSec + i * stepSec, ringSec, degFreq(rootHz, scale, degrees[i]), v, inst, tone);
            }
            return this;
        }

        ScoreBuilder percBar(double startSec, double stepSec, String pattern, double amp) {
            for (int i = 0; i < pattern.length(); i++) {
                char ch = pattern.charAt(i);
                double t = startSec + i * stepSec;
                switch (ch) {
                    case 'D' -> note(t, 0.56, 68.0, amp, INST_DRUM_LOW, 0.65, 0, 0);
                    case 'd' -> note(t, 0.36, 84.0, amp * 0.62, INST_DRUM_LOW, 0.45, 0, 0);
                    case 'T' -> note(t, 0.24, 215.0, amp * 0.60, INST_DRUM_RIM, 0.78, 0, 0);
                    case 't' -> note(t, 0.18, 255.0, amp * 0.36, INST_DRUM_RIM, 0.52, 0, 0);
                    case 's' -> note(t, 0.95, 3200.0, amp * 0.22, INST_SHIMMER, 0.68, 0, 0);
                    case 'S' -> note(t, 1.75, 2800.0, amp * 0.38, INST_SHIMMER, 0.82, 0, 0);
                    default -> {}
                }
            }
            return this;
        }

        Score build() {
            Note[] notes = Arrays.copyOf(buf, count);
            Arrays.sort(notes, (a, b) -> Integer.compare(a.startFrame, b.startFrame));
            int totalFrames = Math.max(256, (int) Math.round(loopSec * SAMPLE_RATE));
            return new Score(notes, totalFrames, looping, (float) reverbMix, (float) reverbRoom, (float) masterGain);
        }

        private static double defaultVibDepth(int inst) {
            return switch (inst) {
                case INST_NEY -> 0.0068;
                case INST_STRINGS -> 0.0042;
                case INST_CELLO -> 0.0052;
                case INST_HORN -> 0.0024;
                case INST_CHOIR -> 0.0032;
                default -> 0.0;
            };
        }

        private static double defaultVibRate(int inst) {
            return switch (inst) {
                case INST_NEY -> 5.1;
                case INST_STRINGS -> 5.5;
                case INST_CELLO -> 4.8;
                case INST_HORN -> 4.4;
                case INST_CHOIR -> 4.2;
                default -> 0.0;
            };
        }
    }

    /** Active streaming score renderer — zero heap allocation inside render(). */
    static final class Score {
        private static final int MAX_VOICES = 28;
        // Max KS waveguide length: supports down to ~43 Hz at 22,050 Hz (512 floats)
        private static final int KS_BUF_SIZE = 512;
        private static final int KS_MASK = KS_BUF_SIZE - 1;

        private final Note[] notes;
        private final int loopFrames;
        private final boolean looping;
        private final float reverbMix;
        private final float masterGain;

        // Voice pool (parallel primitive arrays for cache locality & zero GC)
        private final boolean[] vActive = new boolean[MAX_VOICES];
        private final int[] vInst = new int[MAX_VOICES];
        private final int[] vAge = new int[MAX_VOICES];
        private final int[] vDur = new int[MAX_VOICES];
        private final double[] vPhase = new double[MAX_VOICES];
        private final double[] vPhase2 = new double[MAX_VOICES];
        private final double[] vPhase3 = new double[MAX_VOICES];
        private final double[] vPhase4 = new double[MAX_VOICES];
        private final double[] vPhase5 = new double[MAX_VOICES];
        private final float[] vFreq = new float[MAX_VOICES];
        private final float[] vAmp = new float[MAX_VOICES];
        private final float[] vTone = new float[MAX_VOICES];
        private final float[] vVibDepth = new float[MAX_VOICES];
        private final float[] vVibRate = new float[MAX_VOICES];
        private final float[] vSeed = new float[MAX_VOICES];
        private final float[] vDrift = new float[MAX_VOICES];

        // SVF & one-pole filter states (2 body resonators per voice)
        private final float[] vFilt = new float[MAX_VOICES];
        private final float[] vFilt2 = new float[MAX_VOICES];
        private final float[] vBand1 = new float[MAX_VOICES];
        private final float[] vLow1 = new float[MAX_VOICES];
        private final float[] vBand2 = new float[MAX_VOICES];
        private final float[] vLow2 = new float[MAX_VOICES];
        private final float[] vNoiseState = new float[MAX_VOICES];
        private final float[] vPink0 = new float[MAX_VOICES];
        private final float[] vPink1 = new float[MAX_VOICES];

        // Karplus-Strong dual-course waveguide pools (Ud & Kanun)
        private final float[][] ksLineA = new float[MAX_VOICES][KS_BUF_SIZE];
        private final float[][] ksLineB = new float[MAX_VOICES][KS_BUF_SIZE];
        private final int[] ksWrite = new int[MAX_VOICES];
        private final float[] ksDelayA = new float[MAX_VOICES];
        private final float[] ksDelayB = new float[MAX_VOICES];
        private final float[] ksLpA = new float[MAX_VOICES];
        private final float[] ksLpB = new float[MAX_VOICES];
        private final float[] ksDamp = new float[MAX_VOICES];

        // Wooden-hall reverb (6 prime-length damped combs + 3 diffusers tuned for 22,050 Hz)
        private final float[] c1 = new float[557];
        private final float[] c2 = new float[641];
        private final float[] c3 = new float[709];
        private final float[] c4 = new float[787];
        private final float[] c5 = new float[853];
        private final float[] c6 = new float[919];
        private float clp1, clp2, clp3, clp4, clp5, clp6;
        private int ci1, ci2, ci3, ci4, ci5, ci6;
        private final float[] a1 = new float[113];
        private final float[] a2 = new float[167];
        private final float[] a3 = new float[223];
        private int ai1, ai2, ai3;
        private final float fb;

        // Master bus: warm body tilt + gentle treble roll-off (~6.8 kHz) + DC blocker
        private float masterLpHigh = 0f;
        private float masterWarmLow = 0f;
        private float dcIn = 0f, dcOut = 0f;
        private int rng = 0x5641544E;

        private int cursor = 0;
        private int nextNoteIdx = 0;
        private boolean finishedOneShot = false;
        private int oneShotSilenceTail = 0;

        Score(Note[] notes, int loopFrames, boolean looping, float reverbMix, float reverbRoom, float masterGain) {
            this.notes = notes;
            this.loopFrames = loopFrames;
            this.looping = looping;
            this.reverbMix = reverbMix;
            // Slightly tighter, darker room decay to avoid wash/metallic ringing
            this.fb = Math.max(0.45f, Math.min(0.80f, reverbRoom * 0.96f));
            this.masterGain = masterGain;

            if (looping && loopFrames > SAMPLE_RATE) {
                int warmFrames = Math.min(loopFrames, (int) (SAMPLE_RATE * 2.4));
                int startWarm = loopFrames - warmFrames;
                cursor = startWarm;
                nextNoteIdx = findFirstNoteAtOrAfter(startWarm);
                for (int i = 0; i < warmFrames; i++) {
                    stepSample();
                }
                cursor = 0;
                nextNoteIdx = 0;
            }
        }

        int loopFrames() {
            return loopFrames;
        }

        void render(short[] pcm, int frames) {
            int n = Math.min(frames, pcm.length);
            for (int i = 0; i < n; i++) {
                if (!looping && finishedOneShot) {
                    pcm[i] = 0;
                    continue;
                }
                float s = stepSample();
                float out = s * masterGain;
                // Smooth warm saturation knee above 0.80
                if (out > 0.80f) out = 0.80f + 0.16f * (float) Math.tanh((out - 0.80f) * 3.4);
                else if (out < -0.80f) out = -0.80f + 0.16f * (float) Math.tanh((out + 0.80f) * 3.4);
                int q = Math.round(out * 30800f);
                if (q > 32767) q = 32767;
                else if (q < -32768) q = -32768;
                pcm[i] = (short) q;

                if (!looping && cursor >= loopFrames) {
                    if (Math.abs(out) < 0.00025f) {
                        oneShotSilenceTail++;
                        if (oneShotSilenceTail > 64) finishedOneShot = true;
                    } else {
                        oneShotSilenceTail = 0;
                    }
                    if (cursor >= loopFrames + (int) (0.04 * SAMPLE_RATE)) {
                        finishedOneShot = true;
                    }
                }
            }
        }

        private float stepSample() {
            while (nextNoteIdx < notes.length && notes[nextNoteIdx].startFrame == cursor) {
                spawn(notes[nextNoteIdx++]);
            }

            float dry = 0f;
            for (int v = 0; v < MAX_VOICES; v++) {
                if (!vActive[v]) continue;
                dry += renderVoice(v);
            }

            // Wooden-hall Schroeder reverb (warmer damping inside feedback path)
            float wet = 0f;
            if (reverbMix > 0.001f) {
                float in = dry * 0.44f;
                float s1 = c1[ci1]; clp1 = s1 * 0.48f + clp1 * 0.52f; c1[ci1] = in + clp1 * fb; if (++ci1 >= c1.length) ci1 = 0;
                float s2 = c2[ci2]; clp2 = s2 * 0.46f + clp2 * 0.54f; c2[ci2] = in + clp2 * fb; if (++ci2 >= c2.length) ci2 = 0;
                float s3 = c3[ci3]; clp3 = s3 * 0.44f + clp3 * 0.56f; c3[ci3] = in + clp3 * fb; if (++ci3 >= c3.length) ci3 = 0;
                float s4 = c4[ci4]; clp4 = s4 * 0.42f + clp4 * 0.58f; c4[ci4] = in + clp4 * fb; if (++ci4 >= c4.length) ci4 = 0;
                float s5 = c5[ci5]; clp5 = s5 * 0.40f + clp5 * 0.60f; c5[ci5] = in + clp5 * fb; if (++ci5 >= c5.length) ci5 = 0;
                float s6 = c6[ci6]; clp6 = s6 * 0.38f + clp6 * 0.62f; c6[ci6] = in + clp6 * fb; if (++ci6 >= c6.length) ci6 = 0;
                wet = (s1 + s2 + s3 + s4 + s5 + s6) * 0.16667f;
                wet = allpass(a1, ai1, wet); if (++ai1 >= a1.length) ai1 = 0;
                wet = allpass(a2, ai2, wet); if (++ai2 >= a2.length) ai2 = 0;
                wet = allpass(a3, ai3, wet); if (++ai3 >= a3.length) ai3 = 0;
            }

            float mix = dry * (1f - reverbMix * 0.42f) + wet * (reverbMix * 0.92f);

            // Subtle master warmth (gentle ~220 Hz body lift) + soft treble roll-off (~6.8 kHz)
            masterWarmLow += 0.060f * (mix - masterWarmLow);
            float warmed = mix + masterWarmLow * 0.10f;
            masterLpHigh += 0.72f * (warmed - masterLpHigh);

            // 1-pole DC blocker (~18 Hz)
            float dc = masterLpHigh - dcIn + 0.995f * dcOut;
            dcIn = masterLpHigh;
            dcOut = dc;

            if (!looping && cursor > loopFrames - 882) {
                float fade = Math.max(0f, (loopFrames - cursor) / 882f);
                dc *= fade;
            }

            cursor++;
            if (looping && cursor >= loopFrames) {
                cursor = 0;
                nextNoteIdx = 0;
            }
            return dc;
        }

        private float allpass(float[] buf, int idx, float in) {
            float b = buf[idx];
            float y = -in + b;
            buf[idx] = in + b * 0.48f;
            return y;
        }

        private void spawn(Note note) {
            int slot = -1;
            int oldestAge = -1;
            for (int v = 0; v < MAX_VOICES; v++) {
                if (!vActive[v]) {
                    slot = v;
                    break;
                }
                if (vAge[v] > oldestAge) {
                    oldestAge = vAge[v];
                    slot = v;
                }
            }
            vActive[slot] = true;
            vInst[slot] = note.inst;
            vAge[slot] = 0;
            vDur[slot] = note.durFrames;
            vFreq[slot] = note.freq;
            vAmp[slot] = note.amp;
            vTone[slot] = note.tone;
            vVibDepth[slot] = note.vibDepth;
            vVibRate[slot] = note.vibRate;
            // Deterministic humanized per-note phase/variation seed (zero mechanical phase-lock)
            float r1 = nextNoise();
            float r2 = nextNoise();
            vSeed[slot] = r1;
            vDrift[slot] = 0f;
            vPhase[slot] = Math.abs(r1) * 0.37;
            vPhase2[slot] = Math.abs(r2) * 0.63 + 0.13;
            vPhase3[slot] = (Math.abs(r1 + r2) * 0.29 + 0.41) % 1.0;
            vPhase4[slot] = (Math.abs(r1 - r2) * 0.43 + 0.67) % 1.0;
            vPhase5[slot] = (Math.abs(r1 * r2) * 0.71 + 0.23) % 1.0;
            vFilt[slot] = 0f;
            vFilt2[slot] = 0f;
            vBand1[slot] = 0f;
            vLow1[slot] = 0f;
            vBand2[slot] = 0f;
            vLow2[slot] = 0f;
            vNoiseState[slot] = 0f;
            vPink0[slot] = 0f;
            vPink1[slot] = 0f;

            if (note.inst == INST_UD || note.inst == INST_KANUN) {
                initPluckedWaveguide(slot, note.inst == INST_KANUN, note.freq, note.tone);
            }
        }

        /** Seeds dual-course Karplus-Strong delay lines with realistic plectrum/pick excitation. */
        private void initPluckedWaveguide(int v, boolean isKanun, float freqHz, float tone) {
            float safeF = Math.max(46f, Math.min(2600f, freqHz));
            // Compensate ~0.5 sample phase delay of 2-point KS averaging filter
            float dA = Math.max(4f, Math.min(KS_BUF_SIZE - 4f, (SAMPLE_RATE / safeF) - 0.5f));
            // Authentic subtle double-course detune (ud ~2.1 cents, kanun brighter triple shimmer ~2.9 cents)
            float detune = isKanun ? 1.0017f : 1.0012f;
            float dB = Math.max(4f, Math.min(KS_BUF_SIZE - 4f, (SAMPLE_RATE / (safeF * detune)) - 0.5f));
            ksDelayA[v] = dA;
            ksDelayB[v] = dB;
            ksWrite[v] = Math.min(KS_BUF_SIZE - 1, (int) Math.ceil(Math.max(dA, dB)));
            ksLpA[v] = 0f;
            ksLpB[v] = 0f;
            // Higher damp = warmer gut/nylon ud; lower damp = brighter gilded-wire kanun
            ksDamp[v] = isKanun ? (0.28f + 0.14f * (1f - tone)) : (0.50f + 0.18f * (1f - tone));

            int fillA = Math.min(KS_BUF_SIZE, (int) Math.ceil(dA) + 2);
            int fillB = Math.min(KS_BUF_SIZE, (int) Math.ceil(dB) + 2);
            float[] lineA = ksLineA[v];
            float[] lineB = ksLineB[v];
            Arrays.fill(lineA, 0f);
            Arrays.fill(lineB, 0f);

            // Soft plectrum comb position (ud plucked further from bridge = warmer; kanun closer = crisp)
            int pickPos = Math.max(2, (int) (dA * (isKanun ? 0.13f : 0.24f)));
            float prevN = 0f;
            float smooth = isKanun ? (0.42f + 0.20f * tone) : (0.24f + 0.16f * tone);
            for (int i = 0; i < fillA; i++) {
                float wn = nextNoise();
                prevN += smooth * (wn - prevN);
                // Shaped burst + soft triangular body offset for natural pluck weight
                float env = 0.5f * (1f - (float) Math.cos(TWO_PI * i / Math.max(2, fillA)));
                float exc = prevN * (0.65f + 0.35f * env);
                if (i >= pickPos) exc -= 0.42f * lineA[i - pickPos];
                lineA[i] = exc * 0.90f;
            }
            for (int i = 0; i < fillB; i++) {
                float wn = nextNoise();
                prevN += smooth * (wn - prevN);
                float env = 0.5f * (1f - (float) Math.cos(TWO_PI * i / Math.max(2, fillB)));
                float exc = prevN * (0.65f + 0.35f * env);
                if (i >= pickPos) exc -= 0.42f * lineB[i - pickPos];
                lineB[i] = exc * 0.85f;
            }
        }

        private float readKsFrac(float[] line, int writeIdx, float delay) {
            float rp = writeIdx - delay;
            while (rp < 0f) rp += KS_BUF_SIZE;
            int i0 = ((int) rp) & KS_MASK;
            int i1 = (i0 + 1) & KS_MASK;
            float frac = rp - (int) rp;
            return line[i0] * (1f - frac) + line[i1] * frac;
        }

        private float nextNoise() {
            int x = rng;
            x ^= (x << 13);
            x ^= (x >>> 17);
            x ^= (x << 5);
            rng = x;
            return ((x & 0xFFFF) / 32768.0f) - 1.0f;
        }

        /** Gentle 2-pole pink-ish noise (no harsh white fizz). */
        private float nextPink(int v, float white) {
            vPink0[v] = 0.88f * vPink0[v] + 0.12f * white;
            vPink1[v] = 0.62f * vPink1[v] + 0.38f * white;
            return (vPink0[v] * 0.58f + vPink1[v] * 0.30f + white * 0.12f) * 1.65f;
        }

        /** Lightweight Chamberlin 2-pole state-variable filter (returns bandpass output, updates low). */
        private static float svfBand(float in, float fCut, float qDamp, float[] lowArr, float[] bandArr, int v) {
            float f = Math.max(0.015f, Math.min(0.68f, fCut));
            float low = lowArr[v] + f * bandArr[v];
            float high = in - low - qDamp * bandArr[v];
            float band = bandArr[v] + f * high;
            // Guard stability
            if (band > 4f) band = 4f; else if (band < -4f) band = -4f;
            if (low > 4f) low = 4f; else if (low < -4f) low = -4f;
            lowArr[v] = low;
            bandArr[v] = band;
            return band;
        }

        /** Bandlimited PolyBLEP sawtooth (rich natural bow/brass harmonics, zero organ/alias buzz). */
        private static float polyBlepSaw(double phase, double inc) {
            double p = phase - Math.floor(phase);
            double y = 2.0 * p - 1.0;
            if (p < inc) {
                double t = p / inc;
                y -= t + t - t * t - 1.0;
            } else if (p > 1.0 - inc) {
                double t = (p - 1.0) / inc;
                y -= t * t + t + t + 1.0;
            }
            return (float) y;
        }

        private float renderVoice(int v) {
            int age = vAge[v]++;
            int dur = vDur[v];
            if (age >= dur) {
                vActive[v] = false;
                return 0f;
            }
            float t = (float) age / dur;
            float ageSec = (float) age / SAMPLE_RATE;
            float f = vFreq[v];
            float tone = vTone[v];
            float n = nextNoise();
            float seed = vSeed[v];

            // Slow human pitch/pressure micro-drift (never robotic)
            vDrift[v] = vDrift[v] * 0.9965f + n * 0.0035f;
            float vib = vVibDepth[v];
            if (vib > 0f && ageSec > 0.09f) {
                float ramp = Math.min(1f, (ageSec - 0.09f) / 0.36f);
                float rate = vVibRate[v] * (0.94f + 0.12f * seed);
                f *= 1f + vib * ramp * (fastSin(ageSec * rate + seed * 0.3f) + vDrift[v] * 0.9f);
            }

            double inc = f / (double) SAMPLE_RATE;
            double p = vPhase[v];
            float out;

            switch (vInst[v]) {
                case INST_NEY -> {
                    // Authentic end-blown reed flute: upward embouchure scoop, breathing pressure contour,
                    // odd-harmonic wooden bore + tuned jet-edge breath turbulence (SVF tracking f & 2f).
                    float att = smoothstep(Math.min(1f, ageSec / 0.125f));
                    float rel = t > 0.74f ? smoothstep((1f - t) / 0.26f) : 1f;
                    float scoop = 1f - 0.013f * (float) Math.exp(-ageSec * 15.0) * (0.65f + 0.35f * seed);
                    float breathPulse = 0.91f + 0.09f * fastSin(ageSec * (1.7f + 0.4f * seed));
                    float pressure = att * rel * breathPulse;
                    double nInc = (f * scoop) / SAMPLE_RATE;

                    // Open-pipe reed harmonic balance rises organically with breath pressure
                    float hGain = 0.30f + 0.70f * pressure * (0.55f + 0.45f * tone);
                    float bore = fastSin(p) * 0.72f
                            + fastSin(p * 2.0) * (0.14f + 0.16f * hGain)
                            + fastSin(p * 3.0) * (0.09f + 0.14f * hGain)
                            + fastSin(p * 4.0) * (0.04f + 0.06f * hGain);

                    // Tuned turbulent air across reed rim (not flat white hiss!)
                    float pink = nextPink(v, n);
                    float chiff = ageSec < 0.085f ? (1f - ageSec / 0.085f) * 0.62f : 0.22f;
                    float fJet = Math.min(0.62f, (float) (TWO_PI * (f * 1.02f) / SAMPLE_RATE));
                    float jet1 = svfBand(pink, fJet, 0.28f, vLow1, vBand1, v);
                    float fEdge = Math.min(0.64f, (float) (TWO_PI * Math.min(3400f, f * 2.15f + 350f) / SAMPLE_RATE));
                    float jet2 = svfBand(pink, fEdge, 0.55f, vLow2, vBand2, v);
                    float air = (jet1 * 0.72f + jet2 * 0.44f) * chiff * (0.65f + 0.45f * tone);

                    // Warm wooden body softening
                    float raw = (bore * pressure + air * (0.35f + 0.65f * att) * rel);
                    float lpCut = 0.22f + 0.26f * tone;
                    vFilt[v] += lpCut * (raw - vFilt[v]);
                    vPhase[v] = (p + nInc) % 1.0;
                    return vFilt[v] * vAmp[v] * 1.08f;
                }
                case INST_UD -> {
                    // Dual-course Karplus-Strong plucked lute + pear-wood soundboard resonance
                    int w = ksWrite[v];
                    float yA = readKsFrac(ksLineA[v], w, ksDelayA[v]);
                    float yB = readKsFrac(ksLineB[v], w, ksDelayB[v]);
                    float dmp = ksDamp[v];
                    // Frequency-dependent gut/nylon damping inside loop
                    float lpA = yA * (1f - dmp) + ksLpA[v] * dmp;
                    float lpB = yB * (1f - dmp) + ksLpB[v] * dmp;
                    ksLpA[v] = lpA;
                    ksLpB[v] = lpB;
                    float decayLoss = 0.9925f + 0.0025f * tone;
                    ksLineA[v][w] = lpA * decayLoss;
                    ksLineB[v][w] = lpB * decayLoss;
                    ksWrite[v] = (w + 1) & KS_MASK;

                    float sig = (yA * 0.56f + yB * 0.44f);
                    // Pear-wood soundboard body formants (~145 Hz & ~295 Hz)
                    float body1 = svfBand(sig, (float) (TWO_PI * 148.0 / SAMPLE_RATE), 0.34f, vLow1, vBand1, v);
                    float body2 = svfBand(sig, (float) (TWO_PI * 298.0 / SAMPLE_RATE), 0.42f, vLow2, vBand2, v);
                    float warm = sig * 0.62f + body1 * 0.46f + body2 * 0.34f;
                    float rel = t > 0.86f ? smoothstep((1f - t) / 0.14f) : 1f;
                    float att = Math.min(1f, ageSec / 0.005f);
                    return warm * att * rel * vAmp[v] * 1.18f;
                }
                case INST_KANUN -> {
                    // Bright yet warm trapezoidal zither (KS waveguide + gentle chest resonance)
                    int w = ksWrite[v];
                    float yA = readKsFrac(ksLineA[v], w, ksDelayA[v]);
                    float yB = readKsFrac(ksLineB[v], w, ksDelayB[v]);
                    float dmp = ksDamp[v];
                    float lpA = yA * (1f - dmp) + ksLpA[v] * dmp;
                    float lpB = yB * (1f - dmp) + ksLpB[v] * dmp;
                    ksLpA[v] = lpA;
                    ksLpB[v] = lpB;
                    float decayLoss = 0.9942f + 0.0018f * tone;
                    ksLineA[v][w] = lpA * decayLoss;
                    ksLineB[v][w] = lpB * decayLoss;
                    ksWrite[v] = (w + 1) & KS_MASK;

                    float sig = (yA * 0.52f + yB * 0.48f);
                    // Trapezoidal cedar chest + soft sheen (prevents keyboard/harpsichord click)
                    float b1 = svfBand(sig, (float) (TWO_PI * 365.0 / SAMPLE_RATE), 0.44f, vLow1, vBand1, v);
                    float b2 = svfBand(sig, (float) (TWO_PI * 1480.0 / SAMPLE_RATE), 0.56f, vLow2, vBand2, v);
                    float shaped = sig * 0.64f + b1 * 0.28f + b2 * (0.20f + 0.14f * tone);
                    vFilt[v] += (0.52f + 0.24f * tone) * (shaped - vFilt[v]);
                    float rel = t > 0.88f ? smoothstep((1f - t) / 0.12f) : 1f;
                    float att = Math.min(1f, ageSec / 0.004f);
                    return vFilt[v] * att * rel * vAmp[v] * 1.12f;
                }
                case INST_STRINGS -> {
                    // 5-voice independently bowed PolyBLEP ensemble (wide realistic spread, zero organ sound)
                    float att = smoothstep(Math.min(1f, ageSec / 0.28f));
                    float rel = t > 0.74f ? smoothstep((1f - t) / 0.26f) : 1f;
                    float bowEnv = att * rel * (0.93f + 0.07f * fastSin(ageSec * (1.4f + 0.3f * seed)));
                    double i1 = inc * (1.0 - 0.0064); // -11.1 cents
                    double i2 = inc * (1.0 - 0.0026); //  -4.5 cents
                    double i3 = inc * 1.0001;
                    double i4 = inc * (1.0 + 0.0028); //  +4.8 cents
                    double i5 = inc * (1.0 + 0.0072); // +12.5 cents
                    float ens = (polyBlepSaw(p, i1) * 0.19f
                            + polyBlepSaw(vPhase2[v], i2) * 0.21f
                            + polyBlepSaw(vPhase3[v], i3) * 0.22f
                            + polyBlepSaw(vPhase4[v], i4) * 0.20f
                            + polyBlepSaw(vPhase5[v], i5) * 0.18f);

                    // Rosin bow friction during bow attack & subtle sustain
                    float pink = nextPink(v, n);
                    float rosinAmp = (ageSec < 0.16f ? (1f - ageSec / 0.16f) * 0.14f : 0.025f);
                    float rosin = svfBand(pink, (float) (TWO_PI * 2200.0 / SAMPLE_RATE), 0.70f, vLow2, vBand2, v) * rosinAmp * att;

                    // Wooden string body resonance (main air mode ~275 Hz + warm lowpass tracking tone)
                    float body = svfBand(ens, (float) (TWO_PI * 278.0 / SAMPLE_RATE), 0.50f, vLow1, vBand1, v);
                    float raw = ens * 0.76f + body * 0.34f + rosin;
                    float cut = 0.095f + 0.20f * tone * (0.45f + 0.55f * bowEnv);
                    vFilt[v] += cut * (raw - vFilt[v]);
                    vFilt2[v] += (cut * 1.25f) * (vFilt[v] - vFilt2[v]);

                    vPhase[v] = (p + i1) % 1.0;
                    vPhase2[v] = (vPhase2[v] + i2) % 1.0;
                    vPhase3[v] = (vPhase3[v] + i3) % 1.0;
                    vPhase4[v] = (vPhase4[v] + i4) % 1.0;
                    vPhase5[v] = (vPhase5[v] + i5) % 1.0;
                    return vFilt2[v] * bowEnv * vAmp[v] * 1.12f;
                }
                case INST_CELLO -> {
                    // Solo bowed cello: PolyBLEP + dual wooden formants (~195 Hz chest, ~445 Hz bridge) + bow scoop
                    float att = smoothstep(Math.min(1f, ageSec / 0.17f));
                    float rel = t > 0.76f ? smoothstep((1f - t) / 0.24f) : 1f;
                    float scoop = 1f - 0.0082f * (float) Math.exp(-ageSec * 14.0);
                    double cInc = inc * scoop;
                    float saw = polyBlepSaw(p, cInc) * 0.78f + fastSin(p) * 0.24f;
                    float pink = nextPink(v, n);
                    float rosin = (ageSec < 0.09f ? (1f - ageSec / 0.09f) * 0.12f : 0.020f) * pink;
                    float chest = svfBand(saw, (float) (TWO_PI * 195.0 / SAMPLE_RATE), 0.42f, vLow1, vBand1, v);
                    float bridge = svfBand(saw, (float) (TWO_PI * 445.0 / SAMPLE_RATE), 0.52f, vLow2, vBand2, v);
                    float raw = saw * 0.62f + chest * 0.46f + bridge * 0.26f + rosin;
                    float cut = 0.095f + 0.16f * tone * (0.50f + 0.50f * att);
                    vFilt[v] += cut * (raw - vFilt[v]);
                    vFilt2[v] += (cut * 1.35f) * (vFilt[v] - vFilt2[v]);
                    vPhase[v] = (p + cInc) % 1.0;
                    return vFilt2[v] * att * rel * vAmp[v] * 1.15f;
                }
                case INST_HORN -> {
                    // Noble brass French horn / boru: PolyBLEP + lip chiff + brass brightness bloom + bell resonance
                    float att = smoothstep(Math.min(1f, ageSec / 0.11f));
                    float rel = t > 0.76f ? smoothstep((1f - t) / 0.24f) : 1f;
                    float swell = att * (0.86f + 0.14f * fastSin(t * 0.5f));
                    float scoop = 1f - 0.006f * (float) Math.exp(-ageSec * 18.0);
                    double hInc = inc * scoop;
                    float bloom = Math.min(1f, ageSec / 0.25f) * (0.38f + 0.62f * tone);
                    float saw = polyBlepSaw(p, hInc) * 0.80f + polyBlepSaw(vPhase2[v], hInc * 1.0012) * 0.20f;
                    float chiff = ageSec < 0.032f ? svfBand(nextPink(v, n), (float) (TWO_PI * Math.min(1800f, f * 3f) / SAMPLE_RATE), 0.6f, vLow2, vBand2, v) * (1f - ageSec / 0.032f) * 0.35f : 0f;
                    float bell = svfBand(saw, (float) (TWO_PI * 420.0 / SAMPLE_RATE), 0.58f, vLow1, vBand1, v);
                    float raw = saw * 0.72f + bell * 0.26f + chiff;
                    float cut = 0.075f + 0.25f * bloom;
                    vFilt[v] += cut * (raw - vFilt[v]);
                    vFilt2[v] += (cut * 1.15f) * (vFilt[v] - vFilt2[v]);
                    vPhase[v] = (p + hInc) % 1.0;
                    vPhase2[v] = (vPhase2[v] + hInc * 1.0012) % 1.0;
                    return vFilt2[v] * swell * rel * vAmp[v] * 1.15f;
                }
                case INST_DRUM_LOW -> {
                    // Authentic davul / timpani: 4 Bessel-like inharmonic circular membrane modes + felt mallet thump
                    float glide = (float) Math.exp(-ageSec * 15.0);
                    float f0 = f * (1f + 0.48f * glide);
                    double i0 = f0 / SAMPLE_RATE;
                    float env0 = (float) Math.exp(-ageSec * (4.4 + 2.2 * (1f - tone)));
                    float env1 = (float) Math.exp(-ageSec * (9.5 + 3.0 * (1f - tone)));
                    float env2 = (float) Math.exp(-ageSec * 16.5);
                    float m1 = fastSin(p) * 0.76f * env0;
                    float m2 = fastSin(vPhase2[v]) * 0.28f * env1; // mode (1,1) ratio 1.59
                    float m3 = fastSin(vPhase3[v]) * 0.14f * env2; // mode (2,1) ratio 2.14
                    float m4 = fastSin(vPhase4[v]) * 0.09f * env2; // mode (0,2) ratio 2.29
                    // Warm felt mallet thump (strictly low-passed pink impulse — ZERO white hiss!)
                    float thump = 0f;
                    if (ageSec < 0.038f) {
                        vNoiseState[v] += 0.11f * (nextPink(v, n) - vNoiseState[v]);
                        thump = vNoiseState[v] * (1f - ageSec / 0.038f) * 1.4f;
                    }
                    // Wooden shell body emphasis
                    float raw = m1 + m2 + m3 + m4 + thump;
                    float att = Math.min(1f, ageSec / 0.004f);
                    vFilt[v] += (0.18f + 0.16f * tone) * (raw - vFilt[v]);
                    vPhase[v] = (p + i0) % 1.0;
                    vPhase2[v] = (vPhase2[v] + i0 * 1.593) % 1.0;
                    vPhase3[v] = (vPhase3[v] + i0 * 2.136) % 1.0;
                    vPhase4[v] = (vPhase4[v] + i0 * 2.296) % 1.0;
                    return vFilt[v] * att * vAmp[v] * 1.32f;
                }
                case INST_DRUM_RIM -> {
                    // Authentic Ottoman bendir / frame-drum: hollow skin modes + wooden hoop knock + gentle snare buzz
                    float skinDrop = 1f + 0.18f * (float) Math.exp(-ageSec * 24.0);
                    double ri = (f * skinDrop) / SAMPLE_RATE;
                    float skinEnv = (float) Math.exp(-ageSec * 16.0);
                    float hoopEnv = (float) Math.exp(-ageSec * 42.0);
                    float skin = fastSin(p) * 0.56f * skinEnv
                            + fastSin(vPhase2[v]) * 0.24f * (float) Math.exp(-ageSec * 24.0);
                    // Hollow wooden hoop knock (~620–780 Hz resonant SVF ping, NO white-noise tick!)
                    float knockExc = ageSec < 0.014f ? (1f - ageSec / 0.014f) * (0.7f + 0.3f * nextPink(v, n)) : 0f;
                    float hoop = svfBand(knockExc, (float) (TWO_PI * (580.0 + 180.0 * tone) / SAMPLE_RATE), 0.22f, vLow1, vBand1, v) * hoopEnv * 1.6f;
                    // Gentle internal bendir wire buzz (bandpassed 1.2–2.6 kHz, controlled decay)
                    float buzzExc = nextPink(v, n) * (float) Math.exp(-ageSec * 26.0);
                    float buzz = svfBand(buzzExc, (float) (TWO_PI * (1350.0 + 750.0 * tone) / SAMPLE_RATE), 0.48f, vLow2, vBand2, v) * (0.35f + 0.30f * tone);
                    vPhase[v] = (p + ri) % 1.0;
                    vPhase2[v] = (vPhase2[v] + ri * 1.59) % 1.0;
                    return (skin + hoop + buzz) * vAmp[v] * 1.15f;
                }
                case INST_SHIMMER -> {
                    // Warm brass zil / orchestral cymbal: 6 inharmonic metallic partials + soft airy bandpass
                    float att = Math.min(1f, ageSec / 0.022f);
                    float env = att * (float) Math.exp(-ageSec * (2.6 + 1.6 * (1f - tone)));
                    float metal = fastSin(p) * 0.20f
                            + fastSin(vPhase2[v]) * 0.17f
                            + fastSin(vPhase3[v]) * 0.14f
                            + fastSin(vPhase4[v]) * 0.11f
                            + fastSin(vPhase5[v]) * 0.09f;
                    float airy = svfBand(nextPink(v, n), (float) (TWO_PI * 5200.0 / SAMPLE_RATE), 0.65f, vLow1, vBand1, v) * 0.45f;
                    float raw = metal * (0.55f + 0.45f * tone) + airy;
                    vFilt[v] += 0.56f * (raw - vFilt[v]);
                    vPhase[v] = (p + inc) % 1.0;
                    vPhase2[v] = (vPhase2[v] + inc * 1.342) % 1.0;
                    vPhase3[v] = (vPhase3[v] + inc * 1.618) % 1.0;
                    vPhase4[v] = (vPhase4[v] + inc * 2.094) % 1.0;
                    vPhase5[v] = (vPhase5[v] + inc * 2.713) % 1.0;
                    return vFilt[v] * env * vAmp[v] * 0.90f;
                }
                case INST_CHOIR -> {
                    // 3-voice gently detuned chamber hum morphing smoothly between warm "oo" and soft "ah"
                    float att = smoothstep(Math.min(1f, ageSec / 0.46f));
                    float rel = t > 0.70f ? smoothstep((1f - t) / 0.30f) : 1f;
                    float env = att * rel;
                    double i1 = inc * 0.9965;
                    double i2 = inc;
                    double i3 = inc * 1.0036;
                    float glottal = (polyBlepSaw(p, i1) + polyBlepSaw(vPhase2[v], i2) + polyBlepSaw(vPhase3[v], i3)) * 0.28f
                            + nextPink(v, n) * 0.045f * att;
                    float vowel = 0.5f + 0.5f * fastSin(ageSec * 0.35 + seed);
                    float f1 = (310f + 220f * vowel * tone);
                    float f2 = (760f + 260f * vowel * tone);
                    float fm1 = svfBand(glottal, (float) (TWO_PI * f1 / SAMPLE_RATE), 0.36f, vLow1, vBand1, v);
                    float fm2 = svfBand(glottal, (float) (TWO_PI * f2 / SAMPLE_RATE), 0.44f, vLow2, vBand2, v);
                    vPhase[v] = (p + i1) % 1.0;
                    vPhase2[v] = (vPhase2[v] + i2) % 1.0;
                    vPhase3[v] = (vPhase3[v] + i3) % 1.0;
                    return (fm1 * 0.72f + fm2 * 0.32f) * env * vAmp[v] * 1.25f;
                }
                case INST_WIND -> {
                    // Dual-band pink-filtered sweeping highland air (zero white hiss)
                    float env = (float) Math.sin(t * Math.PI);
                    float gust = 0.52f + 0.48f * fastSin(ageSec * 0.19 + f * 0.009);
                    float pink = nextPink(v, n);
                    float fA = Math.min(0.45f, (float) (TWO_PI * (220.0 + 180.0 * gust) / SAMPLE_RATE));
                    float fB = Math.min(0.55f, (float) (TWO_PI * (520.0 + 260.0 * gust * tone) / SAMPLE_RATE));
                    float w1 = svfBand(pink, fA, 0.58f, vLow1, vBand1, v);
                    float w2 = svfBand(pink, fB, 0.68f, vLow2, vBand2, v);
                    return (w1 * 0.68f + w2 * 0.28f) * env * gust * vAmp[v] * 1.85f;
                }
                default -> out = 0f;
            }
            vPhase[v] = (p + inc) % 1.0;
            return out;
        }

        private static float smoothstep(float x) {
            float c = x < 0f ? 0f : (x > 1f ? 1f : x);
            return c * c * (3f - 2f * c);
        }

        private int findFirstNoteAtOrAfter(int frame) {
            int lo = 0, hi = notes.length;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (notes[mid].startFrame < frame) lo = mid + 1;
                else hi = mid;
            }
            return lo;
        }
    }
}
