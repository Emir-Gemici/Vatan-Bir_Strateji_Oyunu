package com.vatan.ui.fx;

import com.vatan.core.MuzikKutusu;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Harici ses dosyası eklemeden saf PCM senteziyle zarif arayüz efektleri (mühür tıklaması, onay akoru) üretir.
 * Tekil daemon ExecutorService kullanarak hızlı tıklamalarda gereksiz thread birikimini önler.
 */
public final class UiSoundEffects {
    private static final float SAMPLE_RATE = 44100.0f;
    private static volatile boolean sfxEnabled = true;
    private static volatile double sfxVolume = 0.80;
    private static final ExecutorService SFX_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "vatan-sfx-worker");
        t.setDaemon(true);
        return t;
    });

    private UiSoundEffects() {
    }

    public static void setSfxEnabled(boolean enabled) {
        sfxEnabled = enabled;
    }

    public static boolean isSfxEnabled() {
        return sfxEnabled;
    }

    public static void setSfxVolume(double volume) {
        if (Double.isNaN(volume) || Double.isInfinite(volume)) return;
        sfxVolume = Math.max(0.0, Math.min(1.0, volume));
    }

    public static double getSfxVolume() {
        return sfxVolume;
    }

    public static void shutdown() {
        SFX_EXECUTOR.shutdownNow();
    }

    public static void playSealClick() {
        playAsync(new double[]{290.0}, new int[]{55}, 0.08);
    }

    public static void playDecisionConfirm() {
        playScoreEffect("fx:choice");
    }

    public static void playScoreEffect(String key) {
        if (!MuzikKutusu.isSesEtkin() || !sfxEnabled || sfxVolume <= 0.001 || SFX_EXECUTOR.isShutdown()) return;
        try {
            SFX_EXECUTOR.submit(() -> {
                if (!MuzikKutusu.isSesEtkin() || !sfxEnabled) return;
                var cue = new com.vatan.core.VatanScore(key);
                var fmt = new AudioFormat(22050f, 16, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(fmt)) {
                    line.open(fmt, 4096);
                    line.start();
                    short[] samples = new short[512];
                    byte[] bytes = new byte[samples.length * 2];
                    for (int left = cue.loopFrames(); left > 0; left -= samples.length) {
                        if (!MuzikKutusu.isSesEtkin() || !sfxEnabled || Thread.currentThread().isInterrupted()) return;
                        int count = Math.min(left, samples.length);
                        cue.render(samples, count);
                        double gain = sfxVolume * 0.48;
                        for (int i = 0; i < count; i++) {
                            short value = (short) (samples[i] * gain);
                            bytes[i*2] = (byte) value;
                            bytes[i*2+1] = (byte) (value >> 8);
                        }
                        line.write(bytes, 0, count * 2);
                    }
                    line.drain();
                } catch (javax.sound.sampled.LineUnavailableException | IllegalArgumentException | SecurityException ignored) {
                    // No output device. Keep the game responsive.
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
            // Window closed during dispatch.
        }
    }

    public static void playEndingChord(boolean positive) {
        if (!positive) {
            playScoreEffect("fx:defeat");
            return;
        }
        double[] freqs = {261.63, 329.63, 392.0, 523.25};
        playChordAsync(freqs, 420, 0.06);
    }

    private static void playAsync(double[] freqs, int[] durationsMs, double volume) {
        if (!MuzikKutusu.isSesEtkin() || !sfxEnabled || sfxVolume <= 0.001 || SFX_EXECUTOR.isShutdown()) return;
        double scaled = volume * sfxVolume;
        try {
            SFX_EXECUTOR.submit(() -> {
                if (!MuzikKutusu.isSesEtkin() || !sfxEnabled) return;
                try {
                    AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
                    try (SourceDataLine line = AudioSystem.getSourceDataLine(fmt)) {
                        line.open(fmt);
                        line.start();
                        for (int idx = 0; idx < freqs.length; idx++) {
                            int samples = (int) (SAMPLE_RATE * durationsMs[idx] / 1000.0);
                            byte[] buf = new byte[samples * 2];
                            for (int i = 0; i < samples; i++) {
                                double env = Math.sin(Math.PI * i / samples);
                                double val = Math.sin(2.0 * Math.PI * freqs[idx] * i / SAMPLE_RATE) * env * scaled;
                                short s = (short) (val * Short.MAX_VALUE);
                                buf[i * 2] = (byte) (s & 0xFF);
                                buf[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
                            }
                            line.write(buf, 0, buf.length);
                        }
                        line.drain();
                    }
                } catch (Exception ignored) {
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
        }
    }

    private static void playChordAsync(double[] freqs, int durationMs, double volume) {
        if (!MuzikKutusu.isSesEtkin() || !sfxEnabled || sfxVolume <= 0.001 || SFX_EXECUTOR.isShutdown()) return;
        double scaled = volume * sfxVolume;
        try {
            SFX_EXECUTOR.submit(() -> {
                if (!MuzikKutusu.isSesEtkin() || !sfxEnabled) return;
                try {
                    AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
                    try (SourceDataLine line = AudioSystem.getSourceDataLine(fmt)) {
                        line.open(fmt);
                        line.start();
                        int samples = (int) (SAMPLE_RATE * durationMs / 1000.0);
                        byte[] buf = new byte[samples * 2];
                        for (int i = 0; i < samples; i++) {
                            double env = Math.min(1.0, i / 900.0) * Math.pow(1.0 - (double) i / samples, 1.5);
                            double sum = 0.0;
                            for (double f : freqs) {
                                sum += Math.sin(2.0 * Math.PI * f * i / SAMPLE_RATE);
                            }
                            short s = (short) ((sum / freqs.length) * env * scaled * Short.MAX_VALUE);
                            buf[i * 2] = (byte) (s & 0xFF);
                            buf[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
                        }
                        line.write(buf, 0, buf.length);
                        line.drain();
                    }
                } catch (Exception ignored) {
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
        }
    }
}
