package com.vatan.core;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * %100 özgün, harici örnek içermeyen, ticari ve yayıncı (YouTube/Twitch/Steam) dostu
 * prosedürel dönem atmosfer müziği sentezleyicisi ve çoklu parça çalma motoru
 * (16-bit 22.05 kHz döngüsel PCM).
 */
public final class OriginalAmbientAudio {
    /** Arka plan müzik çalma sırası modu. */
    public enum PlaylistMode {
        SHUFFLE,
        SEQUENTIAL;

        public static PlaylistMode fromString(String raw) {
            if (raw != null && raw.trim().equalsIgnoreCase("SEQUENTIAL")) {
                return SEQUENTIAL;
            }
            return SHUFFLE;
        }
    }

    private static final float LOOP_SAMPLE_RATE = 22050.0f;
    private static final int CHUNK_SAMPLES = 2048;
    private static final int ROUTE_TRANSITION_FRAMES = (int) (LOOP_SAMPLE_RATE * 0.32);
    private static final int PLAYLIST_TRANSITION_FRAMES = (int) (LOOP_SAMPLE_RATE * 1.2);

    private static final Set<String> AVAILABLE_SCORE_KEYS = Set.of(VatanScore.keys());

    private static final List<String> MENU_PLAYLIST = List.of("menu", "menu:divan", "menu:atlas");
    private static final List<String> CH1_PLAYLIST = List.of("ch1", "ch1:amasya", "ch1:sefer", "ch1:ege");
    private static final List<String> CH2_PLAYLIST = List.of("ch2", "ch2:yildiz", "ch2:hicaz", "ch2:denge");
    private static final List<String> CH3_PLAYLIST = List.of("ch3", "ch3:harbiye", "ch3:canakkale", "ch3:kafkas");
    private static final List<String> CH4_PLAYLIST = List.of("ch4", "ch4:erzurum", "ch4:sark", "ch4:istiklal");
    private static final List<String> CH5_PLAYLIST = List.of("ch5", "ch5:cilo", "ch5:devriye", "ch5:tugay");

    private static final AtomicInteger SESSION_GEN = new AtomicInteger(0);
    private static final AtomicInteger SKIP_GEN = new AtomicInteger(0);
    private static final AtomicInteger RESTART_GEN = new AtomicInteger(0);
    private static volatile String activeChapter = null;
    private static volatile String currentTrackKey = null;
    private static volatile PlaylistMode playlistMode = PlaylistMode.SHUFFLE;
    private static volatile boolean menuPending;
    private static final MuzikKutusu narrator = new MuzikKutusu();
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

    public static void setPlaylistMode(PlaylistMode mode) {
        playlistMode = mode == null ? PlaylistMode.SHUFFLE : mode;
    }

    public static PlaylistMode getPlaylistMode() {
        return playlistMode;
    }

    public static String getCurrentTrackKey() {
        return currentTrackKey;
    }

    /** İstemci/UI isteğiyle bir sonraki parçaya yumuşak geçiş (1.2 s crossfade) başlatır. */
    public static void skipToNextTrack() {
        if (!running) return;
        String active = activeChapter;
        if (active == null || isOneShotCue(active)) return;
        SKIP_GEN.incrementAndGet();
        synchronized (MUTE_LOCK) {
            MUTE_LOCK.notifyAll();
        }
    }

    /** Verilen ipucu (bölüm, menü veya rota) için aktif sürümde mevcut çalma listesini döndürür. */
    public static List<String> getPlaylistFor(String cue) {
        return getPlaylistFor(cue, AVAILABLE_SCORE_KEYS);
    }

    static List<String> getPlaylistFor(String cue, Set<String> availableKeys) {
        String norm = (cue == null || cue.isBlank()) ? "menu" : cue.trim().toLowerCase(Locale.ROOT);
        if (isOneShotCue(norm)) {
            return availableKeys.contains(norm) ? List.of(norm) : List.of();
        }
        List<String> raw;
        if (norm.startsWith("route:")) {
            List<String> routeList = new ArrayList<>(1 + CH3_PLAYLIST.size());
            routeList.add(norm);
            routeList.addAll(CH3_PLAYLIST);
            raw = routeList;
        } else if ("ch1".equals(norm) || norm.startsWith("ch1:")) {
            raw = CH1_PLAYLIST;
        } else if ("ch2".equals(norm) || norm.startsWith("ch2:")) {
            raw = CH2_PLAYLIST;
        } else if ("ch3".equals(norm) || norm.startsWith("ch3:")) {
            raw = CH3_PLAYLIST;
        } else if ("ch4".equals(norm) || norm.startsWith("ch4:")) {
            raw = CH4_PLAYLIST;
        } else if ("ch5".equals(norm) || norm.startsWith("ch5:")) {
            raw = CH5_PLAYLIST;
        } else {
            raw = MENU_PLAYLIST;
        }
        List<String> filtered = filterAvailable(raw, availableKeys);
        if (filtered.isEmpty()) {
            filtered = filterAvailable(MENU_PLAYLIST, availableKeys);
        }
        if (filtered.isEmpty() && availableKeys.contains(norm)) {
            return List.of(norm);
        }
        return filtered;
    }

    private static List<String> filterAvailable(List<String> candidates, Set<String> availableKeys) {
        Set<String> out = new LinkedHashSet<>();
        for (String key : candidates) {
            if (availableKeys.contains(key)) {
                out.add(key);
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(out));
    }

    static boolean isOneShotCue(String cue) {
        if (cue == null) return false;
        String lower = cue.trim().toLowerCase(Locale.ROOT);
        return lower.startsWith("ending:") || lower.startsWith("fx:");
    }

    /**
     * Torba-karıştırma (bag-shuffle) ve sıralı çalma yöneticisi.
     * - Başlangıçta her zaman istenen ilk parçayla başlar.
     * - SHUFFLE modunda tüm parçalar çalınmadan liste yeniden karıştırılmaz ve art arda tekrar olmaz.
     * - SEQUENTIAL modunda mevcut parçadan sonraki parçaya sararak ilerler.
     */
    static final class PlaylistRotation {
        private final List<String> tracks;
        private final Random rng;
        private final Deque<String> shuffleBag = new ArrayDeque<>();
        private String current;

        PlaylistRotation(List<String> tracks, String startTrack, Random rng) {
            if (tracks == null || tracks.isEmpty()) {
                throw new IllegalArgumentException("Playlist tracks must not be empty");
            }
            this.tracks = List.copyOf(tracks);
            this.rng = rng == null ? new Random() : rng;
            this.current = (startTrack != null && this.tracks.contains(startTrack))
                    ? startTrack
                    : this.tracks.get(0);
        }

        String current() {
            return current;
        }

        String next(PlaylistMode mode) {
            if (tracks.size() == 1) {
                current = tracks.get(0);
                return current;
            }
            PlaylistMode effective = mode == null ? PlaylistMode.SHUFFLE : mode;
            if (effective == PlaylistMode.SEQUENTIAL) {
                shuffleBag.clear();
                int idx = tracks.indexOf(current);
                current = tracks.get((idx + 1) % tracks.size());
                return current;
            }
            if (shuffleBag.isEmpty()) {
                refillShuffleBag();
            }
            current = shuffleBag.removeFirst();
            return current;
        }

        private void refillShuffleBag() {
            List<String> pool = new ArrayList<>(tracks);
            if (pool.size() > 1 && shuffleBag.isEmpty()) {
                // İlk torbada başlangıç parçası zaten çalınmıştır; tekrar çalmaması için çıkar.
                if (firstCycle) {
                    pool.remove(current);
                    firstCycle = false;
                }
            }
            Collections.shuffle(pool, rng);
            if (pool.size() > 1 && pool.get(0).equals(current)) {
                int swapIdx = 1 + rng.nextInt(pool.size() - 1);
                Collections.swap(pool, 0, swapIdx);
            }
            shuffleBag.addAll(pool);
        }

        private boolean firstCycle = true;
    }

    static List<AudioFormat> formatCandidates(float sampleRate) {
        return List.of(
                new AudioFormat(sampleRate, 16, 1, true, false),
                new AudioFormat(sampleRate, 16, 2, true, false)
        );
    }

    public static double computeEffectiveGain(boolean soundEnabled, double musicVolume, boolean voicePlaying) {
        if (!soundEnabled || mutedByUser) return 0.0;
        double base = Math.max(0.0, Math.min(1.0, musicVolume)) * 0.56;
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

    /** The game thread can finish on either side of the FX thread starting the closing scene. */
    public static synchronized void clearSceneClips() {
        if (!running || activeChapter == null || !activeChapter.startsWith("ending:")) MuzikKutusu.herseyiSustur();
    }

    /** CLI returns to the menu immediately after some endings. Never stall the input thread. */
    public static synchronized void returnToMenu() {
        if (running && activeChapter != null && activeChapter.startsWith("ending:")) {
            menuPending = true;
        } else {
            startFromLead("menu");
        }
    }

    private static synchronized void finishEnding(int generation, String playing) {
        if (menuPending && generation == SESSION_GEN.get() && playing.equals(activeChapter)) startFromLead("menu");
    }

    /** Starts the requested cue group explicitly from its lead track (e.g. VATAN main theme on menu return). */
    public static void startFromLead(String chapterId) {
        RESTART_GEN.incrementAndGet();
        synchronized (MUTE_LOCK) {
            MUTE_LOCK.notifyAll();
        }
        start(chapterId);
    }

    public static void start(String chapterId) {
        String normalized = chapterId == null || chapterId.isBlank() ? "menu" : chapterId.trim().toLowerCase(Locale.ROOT);
        SourceDataLine oldLine;
        Thread prev;
        int myGen;
        synchronized (OriginalAmbientAudio.class) {
            menuPending = false;
            if (!normalized.equals(activeChapter)) {
                narrator.durdur();
                String path = ScoreCues.narration(normalized);
                if (!path.isEmpty() && !MuzikKutusu.isCommercialCleanBuild() && !com.vatan.ui.UiI18n.isEnglish()) {
                    narrator.oynatTekSeferAsync(path, -3.0f);
                }
            }
            activeChapter = normalized;
            if (running) return; // Swap cues on the audio worker, never close the device on a route change.
            myGen = SESSION_GEN.incrementAndGet();
            running = true;
            oldLine = activeLine;
            activeLine = null;
            prev = workerThread;
            workerThread = null;
            if (prev != null) {
                prev.interrupt();
            }
            synchronized (MUTE_LOCK) {
                MUTE_LOCK.notifyAll();
            }
        }
        // Release monitor before waiting so runLoop's finally block cannot deadlock on start().
        stopLineAndJoin(oldLine, prev);
        Thread t = new Thread(() -> runLoop(myGen, normalized), "vatan-original-ambient-" + myGen);
        t.setDaemon(true);
        synchronized (OriginalAmbientAudio.class) {
            if (!running || SESSION_GEN.get() != myGen) {
                return;
            }
            workerThread = t;
        }
        t.start();
    }

    public static void stop() {
        Thread prev;
        SourceDataLine oldLine;
        synchronized (OriginalAmbientAudio.class) {
            narrator.durdur();
            SESSION_GEN.incrementAndGet();
            running = false;
            activeChapter = null;
            currentTrackKey = null;
            menuPending = false;
            oldLine = activeLine;
            activeLine = null;
            prev = workerThread;
            workerThread = null;
            if (prev != null) {
                prev.interrupt();
            }
            synchronized (MUTE_LOCK) {
                MUTE_LOCK.notifyAll();
            }
        }
        // Release monitor before waiting so runLoop's finally block cannot deadlock on stop().
        stopLineAndJoin(oldLine, prev);
    }

    private static void stopLineAndJoin(SourceDataLine oldLine, Thread prev) {
        if (oldLine != null) {
            try { oldLine.stop(); oldLine.flush(); } catch (Exception ignored) { }
        }
        if (prev != null && prev != Thread.currentThread()) {
            try {
                prev.join(500L);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
        if (oldLine != null && oldLine.isOpen()) {
            try { oldLine.close(); } catch (Exception ignored) { }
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
        VatanScore current = null;
        String playingGroup = null;
        String playingTrack = null;
        PlaylistRotation rotation = null;
        VatanScore previous = null;
        short[] samples = new short[CHUNK_SAMPLES];
        short[] tail = new short[CHUNK_SAMPLES];
        int remaining = 0;
        long rendered = 0;
        int seenSkipGen = SKIP_GEN.get();
        int seenRestartGen = RESTART_GEN.get();
        int activeTransition = ROUTE_TRANSITION_FRAMES;
        Random rng = new Random();

        SourceDataLine line = null;
        boolean lineStarted = false;
        try {
            if (!running || SESSION_GEN.get() != myGen || Thread.currentThread().isInterrupted()) {
                return;
            }
            AudioFormat chosenFmt = null;
            Exception lastOpenEx = null;
            for (AudioFormat candidate : formatCandidates(loopRate)) {
                SourceDataLine attempt = null;
                try {
                    attempt = AudioSystem.getSourceDataLine(candidate);
                    attempt.open(candidate, CHUNK_SAMPLES * 4 * candidate.getChannels());
                    line = attempt;
                    chosenFmt = candidate;
                    break;
                } catch (LineUnavailableException | IllegalArgumentException ex) {
                    lastOpenEx = ex;
                    if (attempt != null) {
                        try { attempt.close(); } catch (Exception ignored) { }
                    }
                }
            }
            if (line == null || chosenFmt == null) {
                if (lastOpenEx instanceof LineUnavailableException lue) throw lue;
                if (lastOpenEx instanceof IllegalArgumentException iae) throw iae;
                throw new LineUnavailableException("No supported PCM audio format for " + loopRate + " Hz");
            }
            int channels = chosenFmt.getChannels();
            synchronized (OriginalAmbientAudio.class) {
                if (!running || SESSION_GEN.get() != myGen) return;
                activeLine = line;
                line.start();
                lineStarted = true;
            }
            byte[] buf = new byte[CHUNK_SAMPLES * 2 * channels];
            double fadeIn = 0.0;
            double smoothGain = 0.0;
            while (running && SESSION_GEN.get() == myGen && !Thread.currentThread().isInterrupted()) {
                String requested = activeChapter;
                if (requested == null) break;
                // Closing scores have space for the narrator. Keep ordinary dialogue ducking for events.
                boolean dialogue = !requested.startsWith("ending:") && MuzikKutusu.isVoicePlaying();
                double targetVol = computeEffectiveGain(MuzikKutusu.isSesEtkin(), MuzikKutusu.getMusicVolume(), dialogue);
                if (targetVol <= 0.0001 && smoothGain <= 0.0005) {
                    smoothGain = 0.0;
                    synchronized (MUTE_LOCK) {
                        if (running && SESSION_GEN.get() == myGen && (!MuzikKutusu.isSesEtkin() || mutedByUser || MuzikKutusu.getMusicVolume() <= 0.001)) {
                            try { MUTE_LOCK.wait(60); } catch (InterruptedException ie) { break; }
                        }
                    }
                    continue;
                }
                int latestSkipGen = SKIP_GEN.get();
                boolean skipRequested = latestSkipGen != seenSkipGen;
                if (skipRequested) {
                    seenSkipGen = latestSkipGen;
                }
                int latestRestartGen = RESTART_GEN.get();
                boolean restartRequested = latestRestartGen != seenRestartGen;
                if (restartRequested) {
                    seenRestartGen = latestRestartGen;
                }
                if (!requested.equals(playingGroup) || restartRequested) {
                    boolean oneShot = isOneShotCue(requested);
                    List<String> playlist = getPlaylistFor(requested);
                    String startKey = oneShot ? requested : (!playlist.isEmpty() ? playlist.get(0) : requested);
                    rotation = (!oneShot && playlist.size() > 1) ? new PlaylistRotation(playlist, startKey, rng) : null;
                    previous = current;
                    current = new VatanScore(startKey);
                    playingGroup = requested;
                    playingTrack = startKey;
                    currentTrackKey = startKey;
                    rendered = 0;
                    activeTransition = ROUTE_TRANSITION_FRAMES;
                    remaining = previous == null ? 0 : activeTransition;
                } else if (rotation != null && (skipRequested || rendered >= current.loopFrames())) {
                    String nextKey = rotation.next(playlistMode);
                    previous = current;
                    current = new VatanScore(nextKey);
                    playingTrack = nextKey;
                    currentTrackKey = nextKey;
                    rendered = 0;
                    activeTransition = PLAYLIST_TRANSITION_FRAMES;
                    remaining = activeTransition;
                }
                current.render(samples, CHUNK_SAMPLES);
                if (previous != null) previous.render(tail, Math.min(remaining, CHUNK_SAMPLES));
                for (int i = 0; i < CHUNK_SAMPLES; i++) {
                    if (fadeIn < 1.0) fadeIn = Math.min(1.0, fadeIn + 0.00009);
                    smoothGain += (targetVol - smoothGain) * 0.0015;
                    double mixed = samples[i];
                    if (remaining > 0) {
                        mixed += (tail[i] - mixed) * (remaining / (double) activeTransition);
                        if (--remaining == 0) previous = null;
                    }
                    short pcm = smoothGain <= 0.0001 ? 0 : (short) (mixed * smoothGain * fadeIn);
                    byte lo = (byte) (pcm & 0xFF);
                    byte hi = (byte) ((pcm >> 8) & 0xFF);
                    if (channels == 2) {
                        int off = i * 4;
                        buf[off] = lo;
                        buf[off + 1] = hi;
                        buf[off + 2] = lo;
                        buf[off + 3] = hi;
                    } else {
                        buf[i * 2] = lo;
                        buf[i * 2 + 1] = hi;
                    }
                }
                line.write(buf, 0, buf.length);
                rendered += CHUNK_SAMPLES;
                if (menuPending && rendered >= current.loopFrames()
                        && !narrator.isPreparingVoice() && !MuzikKutusu.isVoicePlaying()) {
                    finishEnding(myGen, playingTrack);
                }
            }
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException ex) {
            if (!java.awt.GraphicsEnvironment.isHeadless()) {
                System.err.println("[VATAN-AUDIO] Ambient audio device unavailable: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            }
        } finally {
            synchronized (OriginalAmbientAudio.class) {
                if (activeLine == line) activeLine = null;
                if (SESSION_GEN.get() == myGen) {
                    running = false;
                    workerThread = null;
                    currentTrackKey = null;
                    if (!lineStarted) activeChapter = null;
                }
            }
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
