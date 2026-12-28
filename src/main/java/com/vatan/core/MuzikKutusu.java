package com.vatan.core;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

public class MuzikKutusu {
    public enum AudioChannel { MUSIC, VOICE }

    private volatile Clip clip;
    private volatile java.util.concurrent.Future<?> oneShot;
    private final AtomicLong instanceGen = new AtomicLong(0);
    private static final Map<Clip, ClipEntry> clipMeta = new IdentityHashMap<>();
    private static final List<Clip> acikKlipler = new ArrayList<>();
    private static final List<Clip> fadingKlipler = new ArrayList<>();
    private static volatile boolean sesEtkin = true;
    private static final boolean COMMERCIAL_CLEAN_BUILD = detectCommercialCleanBuild();
    private static volatile boolean cleanAudioOnly = COMMERCIAL_CLEAN_BUILD;
    private static volatile double musicVolume = 0.72;
    private static volatile double voiceVolume = 0.95;
    private static final AtomicLong GLOBAL_GEN = new AtomicLong(0);

    private static boolean detectCommercialCleanBuild() {
        try (InputStream is = MuzikKutusu.class.getResourceAsStream("/META-INF/vatan-build.properties")) {
            if (is == null) return false;
            java.util.Properties p = new java.util.Properties();
            p.load(is);
            return "true".equalsIgnoreCase(p.getProperty("commercial.clean", "false").trim());
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isCommercialCleanBuild() {
        return COMMERCIAL_CLEAN_BUILD;
    }

    private record ClipEntry(AudioChannel channel, float baseDb) {}
    private static final ExecutorService AUDIO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "vatan-audio-worker");
        t.setDaemon(true);
        return t;
    });
    private static final ExecutorService CLOSE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "vatan-audio-closer");
        t.setDaemon(true);
        return t;
    });

    public static void setSesEtkin(boolean etkin) {
        sesEtkin = etkin;
        if (!etkin) {
            herseyiSustur();
            OriginalAmbientAudio.pauseForMute(true);
        } else {
            OriginalAmbientAudio.pauseForMute(false);
        }
    }

    public static boolean isVoicePlaying() {
        synchronized (acikKlipler) {
            for (Clip c : acikKlipler) {
                ClipEntry meta = clipMeta.get(c);
                if (c != null && meta != null && meta.channel == AudioChannel.VOICE
                        && c.isOpen() && (c.isRunning() || c.isActive() || c.getFramePosition() < Math.max(1, c.getFrameLength()))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static int activeClipCount() {
        synchronized (acikKlipler) {
            return acikKlipler.size();
        }
    }

    private static void safeCloseAsync(Clip c) {
        if (c == null) return;
        if (!CLOSE_EXECUTOR.isShutdown()) {
            try {
                CLOSE_EXECUTOR.submit(() -> {
                    try { c.close(); } catch (Exception ignored) { }
                });
                return;
            } catch (java.util.concurrent.RejectedExecutionException ignored) { }
        }
        try { c.close(); } catch (Exception ignored) { }
    }

    public static boolean isSesEtkin() {
        return sesEtkin;
    }

    public static void setCleanAudioOnly(boolean enabled) {
        cleanAudioOnly = COMMERCIAL_CLEAN_BUILD || enabled;
        if (cleanAudioOnly) {
            synchronized (acikKlipler) {
                List<Clip> toStop = new ArrayList<>();
                for (Clip c : acikKlipler) {
                    ClipEntry meta = clipMeta.get(c);
                    if (meta != null && meta.channel == AudioChannel.MUSIC) {
                        toStop.add(c);
                    }
                }
                for (Clip c : fadingKlipler) {
                    ClipEntry meta = clipMeta.get(c);
                    if (meta == null || meta.channel == AudioChannel.MUSIC) {
                        toStop.add(c);
                    }
                }
                for (Clip c : toStop) {
                    acikKlipler.remove(c);
                    fadingKlipler.remove(c);
                    clipMeta.remove(c);
                    try { c.stop(); } catch (Exception ignored) { }
                    safeCloseAsync(c);
                }
            }
        }
    }

    public static boolean isCleanAudioOnly() {
        return cleanAudioOnly;
    }

    public static void setMusicVolume(double volume) {
        musicVolume = clampUnit(volume);
        applyVolumeToActiveClips(AudioChannel.MUSIC);
    }

    public static double getMusicVolume() {
        return musicVolume;
    }

    public static void setVoiceVolume(double volume) {
        voiceVolume = clampUnit(volume);
        applyVolumeToActiveClips(AudioChannel.VOICE);
    }

    public static double getVoiceVolume() {
        return voiceVolume;
    }

    public static float volumeToDecibel(float baseDb, double volume) {
        double v = clampUnit(volume);
        if (v <= 0.001) {
            return -80.0f;
        }
        float adj = (float) (20.0 * Math.log10(v));
        return Math.max(-80.0f, Math.min(6.0f, baseDb + adj));
    }

    private static double clampUnit(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return 0.75;
        return Math.max(0.0, Math.min(1.0, v));
    }

    public static boolean isVoiceResource(String dosyaAdi) {
        if (dosyaAdi == null || dosyaAdi.isBlank()) {
            return false;
        }
        String norm = dosyaAdi.trim().replace('\\', '/').toLowerCase(java.util.Locale.ROOT);
        if (norm.startsWith("/")) {
            norm = norm.substring(1);
        }
        if (norm.startsWith("voice/")) {
            return true;
        }
        int slash = norm.lastIndexOf('/');
        String base = slash >= 0 ? norm.substring(slash + 1) : norm;
        return base.startsWith("chapter3_") || base.startsWith("chapter5_");
    }

    public static float normalizedBaseDb(String dosyaAdi, AudioChannel channel, float requestedDb) {
        if (channel == AudioChannel.VOICE && dosyaAdi != null) {
            String norm = dosyaAdi.trim().replace('\\', '/').toLowerCase(java.util.Locale.ROOT);
            int slash = norm.lastIndexOf('/');
            String base = slash >= 0 ? norm.substring(slash + 1) : norm;
            if (base.startsWith("chapter3_") || base.startsWith("chapter5_")) {
                return Math.min(0.0f, requestedDb);
            }
        }
        if (channel == AudioChannel.MUSIC && requestedDb > -6.0f) {
            return -8.0f;
        }
        return requestedDb;
    }

    private static void applyVolumeToActiveClips(AudioChannel targetChannel) {
        synchronized (acikKlipler) {
            for (Clip c : acikKlipler) {
                ClipEntry meta = clipMeta.get(c);
                if (c == null || meta == null || meta.channel != targetChannel) continue;
                try {
                    if (c.isOpen() && c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        FloatControl gc = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                        double chVol = targetChannel == AudioChannel.VOICE ? voiceVolume
                                : (musicVolume * (isVoicePlaying() ? 0.30 : 1.0));
                        float db = volumeToDecibel(meta.baseDb, chVol);
                        gc.setValue(Math.max(gc.getMinimum(), Math.min(gc.getMaximum(), db)));
                    }
                } catch (Exception ignored) { }
            }
        }
    }

    public static boolean kaynakVarMi(String dosyaAdi) {
        if (dosyaAdi == null || dosyaAdi.isBlank()) {
            return false;
        }
        String tamYol = dosyaAdi.startsWith("/") ? dosyaAdi : "/" + dosyaAdi;
        URL url = MuzikKutusu.class.getResource(tamYol);
        if (url == null) {
            url = MuzikKutusu.class.getResource("/resources" + tamYol);
        }
        return url != null;
    }

    public void oynat(String dosyaAdi) {
        oynat(dosyaAdi, 0.0f);
    }

    public void oynatOpsiyonel(String dosyaAdi) {
        oynatOpsiyonel(dosyaAdi, 0.0f);
    }

    public void oynatOpsiyonel(String dosyaAdi, float desibel) {
        if (!sesEtkin || !kaynakVarMi(dosyaAdi)) {
            return;
        }
        oynat(dosyaAdi, desibel);
    }

    /** JavaFX ana iş parçacığını MP3 çözme ile bloke etmeden tekil arka plan işçide çalar. */
    public void oynatOpsiyonelAsync(String dosyaAdi, float desibel) {
        if (!sesEtkin || !kaynakVarMi(dosyaAdi)) {
            return;
        }
        long gen = GLOBAL_GEN.get();
        long localGen = instanceGen.incrementAndGet();
        AUDIO_EXECUTOR.submit(() -> {
            if (!sesEtkin || gen != GLOBAL_GEN.get() || localGen != instanceGen.get()) return;
            oynatInternal(dosyaAdi, desibel, true, gen, localGen);
        });
    }

    public void oynatTekSeferAsync(String dosyaAdi, float desibel) {
        if (!sesEtkin || !kaynakVarMi(dosyaAdi)) {
            return;
        }
        long gen = GLOBAL_GEN.get();
        long localGen = instanceGen.incrementAndGet();
        oneShot = AUDIO_EXECUTOR.submit(() -> {
            if (!sesEtkin || gen != GLOBAL_GEN.get() || localGen != instanceGen.get()) return;
            oynatInternal(dosyaAdi, desibel, false, gen, localGen);
        });
    }

    boolean isPreparingVoice() {
        var task = oneShot;
        return task != null && !task.isDone();
    }

    public void oynatTekSefer(String dosyaAdi) {
        oynatTekSefer(dosyaAdi, 0.0f);
    }

    public void oynatTekSefer(String dosyaAdi, float desibel) {
        if (!sesEtkin || !kaynakVarMi(dosyaAdi)) {
            return;
        }
        oynatInternal(dosyaAdi, desibel, false, GLOBAL_GEN.get(), instanceGen.incrementAndGet());
    }

    // Chapter3_03 retains its original cue. Its old file must never be opened.
    static String legacyEffect(String name) {
        return "catisma.mp3".equals(name) ? "fx:conflict" : null;
    }

    public void oynat(String dosyaAdi, float desibel) {
        String effect = legacyEffect(dosyaAdi);
        if (effect != null) {
            com.vatan.ui.fx.UiSoundEffects.playScoreEffect(effect);
            return;
        }
        oynatInternal(dosyaAdi, desibel, true, GLOBAL_GEN.get(), instanceGen.incrementAndGet());
    }

    private void oynatInternal(String dosyaAdi, float desibel, boolean loop, long expectedGen, long expectedLocalGen) {
        if (!sesEtkin || expectedGen != GLOBAL_GEN.get() || expectedLocalGen != instanceGen.get()) {
            return;
        }
        boolean voiceRes = isVoiceResource(dosyaAdi);
        // Block known retired tracks even on an IDE classpath containing raw resources.
        if (!voiceRes && dosyaAdi != null && dosyaAdi.toLowerCase(java.util.Locale.ROOT)
                .matches("(?:.*/)?(?:music3[^/]*|music5|catisma|secim|yenilgi)\\.mp3")) return;
        AudioChannel channel = (!loop || voiceRes) ? AudioChannel.VOICE : AudioChannel.MUSIC;
        boolean effectiveLoop = loop && channel == AudioChannel.MUSIC;
        float effectiveBaseDb = normalizedBaseDb(dosyaAdi, channel, desibel);
        if (COMMERCIAL_CLEAN_BUILD || (effectiveLoop && cleanAudioOnly)) {
            return;
        }
        try {
            stopCurrentClipAsync();
            String tamYol = dosyaAdi.startsWith("/") ? dosyaAdi : "/" + dosyaAdi;

            InputStream audioSrc = getClass().getResourceAsStream(tamYol);
            if (audioSrc == null) {
                audioSrc = getClass().getResourceAsStream("/resources" + tamYol);
            }

            if (audioSrc == null) {
                System.out.println(com.vatan.ui.UiI18n.t("Müzik dosyası bulunamadı: ", "Audio file not found: ") + dosyaAdi);
                return;
            }

            byte[] audioBytes;
            try (InputStream bufferedIn = new BufferedInputStream(audioSrc);
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int n;
                while ((n = bufferedIn.read(buffer)) != -1) {
                    out.write(buffer, 0, n);
                }
                audioBytes = out.toByteArray();
            }

            AudioInputStream in = null;
            AudioInputStream decodedIn = null;
            try {
                ByteArrayInputStream bais = new ByteArrayInputStream(audioBytes);
                try {
                    in = AudioSystem.getAudioInputStream(bais);
                } catch (UnsupportedAudioFileException e) {
                    try {
                        bais.reset();
                        Class<?> mp3ReaderClass = Class.forName("javazoom.spi.mpeg.sampled.file.MpegAudioFileReader");
                        Object mp3Reader = mp3ReaderClass.getDeclaredConstructor().newInstance();
                        Method getStream = mp3ReaderClass.getMethod("getAudioInputStream", InputStream.class);
                        in = (AudioInputStream) getStream.invoke(mp3Reader, bais);
                    } catch (ClassNotFoundException ex) {
                        System.out.println("KRİTİK HATA: MP3 Kütüphaneleri (jlayer, mp3spi) projeye eklenmemiş veya bulunamıyor!");
                        throw e;
                    }
                }

                AudioFormat baseFormat = in.getFormat();
                if (baseFormat.getEncoding() != AudioFormat.Encoding.PCM_SIGNED) {
                    AudioFormat decodedFormat = new AudioFormat(
                            AudioFormat.Encoding.PCM_SIGNED,
                            baseFormat.getSampleRate(),
                            16,
                            baseFormat.getChannels(),
                            baseFormat.getChannels() * 2,
                            baseFormat.getSampleRate(),
                            false
                    );
                    try {
                        decodedIn = AudioSystem.getAudioInputStream(decodedFormat, in);
                    } catch (Exception e) {
                        Class<?> mp3ConverterClass = Class.forName("javazoom.spi.mpeg.sampled.convert.MpegFormatConversionProvider");
                        Object mp3Converter = mp3ConverterClass.getDeclaredConstructor().newInstance();
                        Method getStream = mp3ConverterClass.getMethod("getAudioInputStream", AudioFormat.class, AudioInputStream.class);
                        decodedIn = (AudioInputStream) getStream.invoke(mp3Converter, decodedFormat, in);
                    }
                } else {
                    decodedIn = in;
                }

                if (!sesEtkin || expectedGen != GLOBAL_GEN.get() || expectedLocalGen != instanceGen.get()) {
                    return;
                }
                Clip newClip = AudioSystem.getClip();
                boolean registered = false;
                try {
                    newClip.open(decodedIn);
                    if (newClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        FloatControl gainControl = (FloatControl) newClip.getControl(FloatControl.Type.MASTER_GAIN);
                        double chVol = channel == AudioChannel.VOICE ? voiceVolume
                                : (musicVolume * (isVoicePlaying() ? 0.30 : 1.0));
                        float targetDb = volumeToDecibel(effectiveBaseDb, chVol);
                        float clamped = Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), targetDb));
                        gainControl.setValue(clamped);
                    }

                    if (!effectiveLoop) {
                        newClip.addLineListener(ev -> {
                            if (ev.getType() == LineEvent.Type.START) {
                                if (channel == AudioChannel.VOICE) {
                                    applyVolumeToActiveClips(AudioChannel.MUSIC);
                                }
                            } else if (ev.getType() == LineEvent.Type.STOP) {
                                synchronized (acikKlipler) {
                                    acikKlipler.remove(newClip);
                                    clipMeta.remove(newClip);
                                    if (clip == newClip) {
                                        clip = null;
                                    }
                                }
                                applyVolumeToActiveClips(AudioChannel.MUSIC);
                                safeCloseAsync(newClip);
                            }
                        });
                    }
                    synchronized (acikKlipler) {
                        if (!sesEtkin || expectedGen != GLOBAL_GEN.get() || expectedLocalGen != instanceGen.get()) {
                            return;
                        }
                        clip = newClip;
                        clipMeta.put(newClip, new ClipEntry(channel, effectiveBaseDb));
                        acikKlipler.add(newClip);
                        newClip.start();
                        if (effectiveLoop) {
                            newClip.loop(Clip.LOOP_CONTINUOUSLY);
                        }
                        registered = true;
                    }
                    if (channel == AudioChannel.VOICE) {
                        applyVolumeToActiveClips(AudioChannel.MUSIC);
                    }
                } finally {
                    if (!registered) {
                        try {
                            if (newClip.isRunning()) newClip.stop();
                            if (newClip.isOpen()) newClip.close();
                        } catch (Exception ignored) { }
                    }
                }
            } finally {
                if (decodedIn != null && decodedIn != in) {
                    try {
                        decodedIn.close();
                    } catch (Exception ignored) {
                    }
                }
                if (in != null) {
                    try {
                        in.close();
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Ses hatası (" + dosyaAdi + "): " + e.getMessage());
        }
    }

    public void durdur() {
        instanceGen.incrementAndGet();
        stopCurrentClipAsync();
    }

    private void stopCurrentClipAsync() {
        Clip toFade;
        long gen = GLOBAL_GEN.get();
        synchronized (acikKlipler) {
            toFade = clip;
            clip = null;
            if (toFade != null) {
                acikKlipler.remove(toFade);
                clipMeta.remove(toFade);
                fadingKlipler.add(toFade);
            }
        }
        if (toFade != null) {
            fadeOutAndCloseAsync(toFade, gen);
        }
    }

    private static void fadeOutAndCloseAsync(Clip c, long expectedGen) {
        if (CLOSE_EXECUTOR.isShutdown()) {
            try {
                if (c.isRunning()) c.stop();
                if (c.isOpen()) c.close();
            } catch (Exception ignored) { }
            return;
        }
        try {
            CLOSE_EXECUTOR.submit(() -> {
                try {
                    if (sesEtkin && expectedGen == GLOBAL_GEN.get() && c.isOpen() && c.isRunning()
                            && c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        FloatControl gc = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                        float startDb = gc.getValue();
                        float endDb = Math.max(gc.getMinimum(), -48.0f);
                        for (int step = 1; step <= 6; step++) {
                            if (!sesEtkin || expectedGen != GLOBAL_GEN.get()) break;
                            float t = step / 6.0f;
                            gc.setValue(startDb + (endDb - startDb) * t);
                            Thread.sleep(40);
                        }
                    }
                } catch (Exception ignored) {
                } finally {
                    synchronized (acikKlipler) {
                        fadingKlipler.remove(c);
                    }
                    try {
                        if (c.isRunning()) c.stop();
                        if (c.isOpen()) c.close();
                    } catch (Exception ignored2) { }
                    applyVolumeToActiveClips(AudioChannel.MUSIC);
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
            synchronized (acikKlipler) {
                fadingKlipler.remove(c);
            }
            try {
                if (c.isRunning()) c.stop();
                if (c.isOpen()) c.close();
            } catch (Exception ignored3) { }
        }
    }

    public static void herseyiSustur() {
        GLOBAL_GEN.incrementAndGet();
        List<Clip> toClose;
        synchronized (acikKlipler) {
            toClose = new ArrayList<>(acikKlipler);
            toClose.addAll(fadingKlipler);
            acikKlipler.clear();
            fadingKlipler.clear();
            clipMeta.clear();
        }
        for (Clip c : toClose) {
            if (c != null) {
                try {
                    if (c.isRunning()) {
                        c.stop();
                    }
                    if (c.isOpen()) {
                        c.close();
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    public static void shutdown() {
        herseyiSustur();
        AUDIO_EXECUTOR.shutdownNow();
        CLOSE_EXECUTOR.shutdownNow();
    }
}
