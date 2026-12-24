package com.vatan.core;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * %100 özgün, harici örnek içermeyen, ticari ve yayıncı (YouTube/Twitch/Steam) dostu
 * prosedürel dönem atmosfer müziği sentezleyicisi (16-bit 22.05 kHz döngüsel PCM).
 */
public final class OriginalAmbientAudio {
    private static final float LOOP_SAMPLE_RATE = 22050.0f;
    private static final int CHUNK_SAMPLES = 2048;

    private static final AtomicInteger SESSION_GEN = new AtomicInteger(0);
    private static volatile String activeChapter = null;
    private static volatile boolean running = false;
    private static volatile boolean mutedByUser = false;
    private static volatile SourceDataLine activeLine = null;
    private static Thread workerThread = null;
    private static final Object MUTE_LOCK = new Object();

    public static void pauseForMute(boolean muted) {
        mutedByUser = muted;
        synchronized (MUTE_LOCK) {
            MUTE_LOCK.notifyAll();
        }
    }

    public static double computeEffectiveGain(boolean soundEnabled, double musicVolume, boolean voicePlaying) {
        if (!soundEnabled || mutedByUser) return 0.0;
        double base = Math.max(0.0, Math.min(1.0, musicVolume)) * 0.28;
        return voicePlaying ? base * 0.38 : base;
    }

    private OriginalAmbientAudio() {
    }

    /**
     * Verilen bölüm ve zaman (saniye) için [-1.0, 1.0] aralığında tekil PCM örneği üretir.
     * Ses donanımı gerektirmeden test edilebilir.
     */
    public static double synthesizeSample(String chapterId, double tSec) {
        String ch = chapterId == null ? "menu" : chapterId.trim().toLowerCase(Locale.ROOT);
        double slowLfo = 0.5 + 0.5 * Math.sin(2.0 * Math.PI * 0.08 * tSec);
        double breath = 0.65 + 0.35 * Math.sin(2.0 * Math.PI * 0.17 * tSec + 0.7);
        double raw;

        switch (ch) {
            case "ch1" -> {
                // 16. yy sıcak makam drone (Re - La - Fa# hafif tanbur/ney harmonisi)
                double f1 = 146.83;
                double f2 = 220.00;
                double f3 = 293.66 * (1.0 + 0.0018 * Math.sin(2.0 * Math.PI * 0.25 * tSec));
                double ney = Math.sin(2.0 * Math.PI * (329.63 + 1.2 * Math.sin(2.0 * Math.PI * 4.5 * tSec)) * tSec) * (0.12 + 0.10 * slowLfo);
                raw = 0.36 * Math.sin(2.0 * Math.PI * f1 * tSec)
                        + 0.26 * Math.sin(2.0 * Math.PI * f2 * tSec) * breath
                        + 0.14 * Math.sin(2.0 * Math.PI * f3 * tSec)
                        + ney;
            }
            case "ch2" -> {
                // 19. yy sonu Yıldız gece oda müziği (Do# - Sol# - Mi yavaş yaylı hissiyatı)
                double pad1 = Math.sin(2.0 * Math.PI * 138.59 * tSec) * 0.32;
                double pad2 = Math.sin(2.0 * Math.PI * 207.65 * tSec) * (0.24 * breath);
                double minor = Math.sin(2.0 * Math.PI * 164.81 * tSec) * (0.18 * (0.4 + 0.6 * slowLfo));
                double tick = Math.exp(-Math.pow((tSec % 2.0) * 18.0, 2.0)) * Math.sin(2.0 * Math.PI * 520.0 * tSec) * 0.04;
                raw = pad1 + pad2 + minor + tick;
            }
            case "ch3" -> {
                // 1914–1918 Harbiye düşük nabızlı davul & koyu bakır tonu
                double beatPhase = tSec % 1.6;
                double drum = Math.exp(-beatPhase * 9.5) * Math.sin(2.0 * Math.PI * (52.0 - 18.0 * Math.min(1.0, beatPhase * 4.0)) * tSec) * 0.38;
                double brass = (Math.sin(2.0 * Math.PI * 98.0 * tSec) + 0.35 * Math.sin(2.0 * Math.PI * 146.83 * tSec)) * (0.22 + 0.10 * slowLfo);
                double fifth = Math.sin(2.0 * Math.PI * 196.0 * tSec) * 0.08 * breath;
                raw = drum + brass + fifth;
            }
            case "ch4" -> {
                // 1919–1921 Doğu Anadolu yüksek yayla rüzgârı & yanık yaylı drone
                double wind = pseudoNoise(tSec * 210.0) * (0.10 + 0.10 * slowLfo);
                double lowStr = Math.sin(2.0 * Math.PI * 123.47 * tSec) * 0.32
                        + Math.sin(2.0 * Math.PI * 185.00 * tSec) * 0.22 * breath;
                double high = Math.sin(2.0 * Math.PI * 246.94 * tSec) * 0.12 * slowLfo;
                raw = wind + lowStr + high;
            }
            case "ch5" -> {
                // 1993–1995 soğuk alpine rüzgâr & alçak taktiksel uğultu
                double alpineWind = pseudoNoise(tSec * 330.0) * (0.14 + 0.12 * slowLfo);
                double sub = Math.sin(2.0 * Math.PI * 65.41 * tSec) * 0.30;
                double hum = Math.sin(2.0 * Math.PI * 110.0 * tSec + 0.4 * Math.sin(2.0 * Math.PI * 0.13 * tSec)) * 0.18;
                double ping = Math.exp(-((tSec % 4.0) * 6.0)) * Math.sin(2.0 * Math.PI * 660.0 * tSec) * 0.03;
                raw = alpineWind + sub + hum + ping;
            }
            default -> {
                // Ana menü — asil, dingin tarihî salon drone (La - Mi - Do)
                raw = 0.32 * Math.sin(2.0 * Math.PI * 110.0 * tSec)
                        + 0.24 * Math.sin(2.0 * Math.PI * 164.81 * tSec) * breath
                        + 0.14 * Math.sin(2.0 * Math.PI * 220.0 * tSec) * (0.6 + 0.4 * slowLfo)
                        + 0.08 * Math.sin(2.0 * Math.PI * 261.63 * tSec) * slowLfo;
            }
        }
        return Math.max(-1.0, Math.min(1.0, raw * 0.55));
    }

    private static double pseudoNoise(double x) {
        // Deterministik, ucuz, bant-sınırlı benzeri rüzgâr dokusu (alloc yok)
        return 0.5 * Math.sin(x * 0.73) + 0.3 * Math.sin(x * 1.91 + 1.3) + 0.2 * Math.sin(x * 3.17 + 2.1);
    }

    public static synchronized void start(String chapterId) {
        String normalized = (chapterId == null || chapterId.isBlank()) ? "menu" : chapterId.trim().toLowerCase(Locale.ROOT);
        if (running && normalized.equals(activeChapter)) {
            return;
        }
        activeChapter = normalized;
        int myGen = SESSION_GEN.incrementAndGet();
        running = true;

        SourceDataLine oldLine = activeLine;
        activeLine = null;
        if (oldLine != null) {
            try { oldLine.stop(); oldLine.flush(); oldLine.close(); } catch (Exception ignored) { }
        }
        Thread prev = workerThread;
        if (prev != null && prev.isAlive()) {
            prev.interrupt();
        }
        Thread t = new Thread(() -> runLoop(myGen, normalized), "vatan-original-ambient-" + myGen);
        t.setDaemon(true);
        workerThread = t;
        t.start();
    }

    public static synchronized void stop() {
        SESSION_GEN.incrementAndGet();
        running = false;
        activeChapter = null;
        SourceDataLine oldLine = activeLine;
        activeLine = null;
        if (oldLine != null) {
            try { oldLine.stop(); oldLine.flush(); oldLine.close(); } catch (Exception ignored) { }
        }
        if (workerThread != null) {
            workerThread.interrupt();
            workerThread = null;
        }
    }

    public static void shutdown() {
        stop();
    }

    public static boolean isRunning() {
        return running;
    }

    private static void runLoop(int myGen, String chapterId) {
        final float loopRate = LOOP_SAMPLE_RATE;
        final int loopSamples = (int) (loopRate * 8.0f); // 8 sn önceden pişirilmiş kusursuz döngü (~%90 düşük CPU)
        final int xfadeSamples = (int) (loopRate * 0.45f);
        short[] prebaked = new short[loopSamples];
        for (int i = 0; i < loopSamples; i++) {
            double s = synthesizeSample(chapterId, i / (double) loopRate);
            prebaked[i] = (short) (Math.max(-1.0, Math.min(1.0, s)) * Short.MAX_VALUE);
        }
        // Dikişsiz geçiş (crossfade)
        for (int i = 0; i < xfadeSamples; i++) {
            double a = i / (double) xfadeSamples;
            int tailIdx = loopSamples - xfadeSamples + i;
            double blended = prebaked[tailIdx] * (1.0 - a) + prebaked[i] * a;
            prebaked[tailIdx] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(blended)));
        }

        AudioFormat fmt = new AudioFormat(loopRate, 16, 1, true, false);
        SourceDataLine line = null;
        try {
            if (!running || SESSION_GEN.get() != myGen || Thread.currentThread().isInterrupted()) {
                return;
            }
            line = AudioSystem.getSourceDataLine(fmt);
            activeLine = line;
            if (!running || SESSION_GEN.get() != myGen) {
                return;
            }
            line.open(fmt, CHUNK_SAMPLES * 4);
            line.start();
            byte[] buf = new byte[CHUNK_SAMPLES * 2];
            int cursor = 0;
            double fadeIn = 0.0;
            double smoothGain = 0.0;
            while (running && SESSION_GEN.get() == myGen && !Thread.currentThread().isInterrupted()) {
                double targetVol = computeEffectiveGain(MuzikKutusu.isSesEtkin(), MuzikKutusu.getMusicVolume(), MuzikKutusu.isVoicePlaying());
                if (targetVol <= 0.0001 && smoothGain <= 0.0005) {
                    smoothGain = 0.0;
                    synchronized (MUTE_LOCK) {
                        if (running && SESSION_GEN.get() == myGen && (!MuzikKutusu.isSesEtkin() || mutedByUser || MuzikKutusu.getMusicVolume() <= 0.001)) {
                            try { MUTE_LOCK.wait(60); } catch (InterruptedException ie) { break; }
                        }
                    }
                    continue;
                }
                for (int i = 0; i < CHUNK_SAMPLES; i++) {
                    if (fadeIn < 1.0) fadeIn = Math.min(1.0, fadeIn + 0.00009);
                    smoothGain += (targetVol - smoothGain) * 0.0015;
                    short pcm = smoothGain <= 0.0001 ? 0 : (short) (prebaked[cursor] * smoothGain * fadeIn);
                    if (++cursor >= loopSamples) cursor = 0;
                    buf[i * 2] = (byte) (pcm & 0xFF);
                    buf[i * 2 + 1] = (byte) ((pcm >> 8) & 0xFF);
                }
                line.write(buf, 0, buf.length);
            }
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException ignored) {
            // Başsız (headless) veya ses donanımsız ortamda sessizce kapan
        } finally {
            if (activeLine == line) activeLine = null;
            if (line != null) {
                try {
                    line.stop();
                    line.flush();
                    line.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
