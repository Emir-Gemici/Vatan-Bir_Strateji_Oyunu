package com.vatan.core;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

public class MuzikKutusu {
    private volatile Clip clip;
    private static final List<Clip> acikKlipler = new ArrayList<>();
    private static volatile boolean sesEtkin = true;
    private static final AtomicLong GLOBAL_GEN = new AtomicLong(0);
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
        }
    }

    public static boolean isSesEtkin() {
        return sesEtkin;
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
        AUDIO_EXECUTOR.submit(() -> {
            if (!sesEtkin || gen != GLOBAL_GEN.get()) return;
            oynatInternal(dosyaAdi, desibel, true, gen);
        });
    }

    public void oynatTekSeferAsync(String dosyaAdi, float desibel) {
        if (!sesEtkin || !kaynakVarMi(dosyaAdi)) {
            return;
        }
        long gen = GLOBAL_GEN.get();
        AUDIO_EXECUTOR.submit(() -> {
            if (!sesEtkin || gen != GLOBAL_GEN.get()) return;
            oynatInternal(dosyaAdi, desibel, false, gen);
        });
    }

    public void oynatTekSefer(String dosyaAdi) {
        oynatTekSefer(dosyaAdi, 0.0f);
    }

    public void oynatTekSefer(String dosyaAdi, float desibel) {
        if (!sesEtkin || !kaynakVarMi(dosyaAdi)) {
            return;
        }
        oynatInternal(dosyaAdi, desibel, false, GLOBAL_GEN.get());
    }

    public void oynat(String dosyaAdi, float desibel) {
        oynatInternal(dosyaAdi, desibel, true, GLOBAL_GEN.get());
    }

    private void oynatInternal(String dosyaAdi, float desibel, boolean loop, long expectedGen) {
        if (!sesEtkin || expectedGen != GLOBAL_GEN.get()) {
            return;
        }
        try {
            String tamYol = dosyaAdi.startsWith("/") ? dosyaAdi : "/" + dosyaAdi;

            InputStream audioSrc = getClass().getResourceAsStream(tamYol);
            if (audioSrc == null) {
                audioSrc = getClass().getResourceAsStream("/resources" + tamYol);
            }

            if (audioSrc == null) {
                System.out.println("Müzik dosyası bulunamadı: " + dosyaAdi);
                return;
            }

            durdur();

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

                if (!sesEtkin || expectedGen != GLOBAL_GEN.get()) {
                    return;
                }
                Clip newClip = AudioSystem.getClip();
                boolean opened = false;
                try {
                    newClip.open(decodedIn);
                    opened = true;
                } finally {
                    if (!opened) {
                        try { newClip.close(); } catch (Exception ignored) { }
                    }
                }

                if (newClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gainControl = (FloatControl) newClip.getControl(FloatControl.Type.MASTER_GAIN);
                    float clamped = Math.max(-80.0f, Math.min(6.0f, desibel));
                    gainControl.setValue(clamped);
                }

                if (!loop) {
                    newClip.addLineListener(ev -> {
                        if (ev.getType() == LineEvent.Type.STOP) {
                            synchronized (acikKlipler) {
                                acikKlipler.remove(newClip);
                                if (clip == newClip) {
                                    clip = null;
                                }
                            }
                            CLOSE_EXECUTOR.submit(() -> {
                                try { newClip.close(); } catch (Exception ignored) { }
                            });
                        }
                    });
                }
                synchronized (acikKlipler) {
                    if (!sesEtkin || expectedGen != GLOBAL_GEN.get()) {
                        CLOSE_EXECUTOR.submit(() -> {
                            try { newClip.close(); } catch (Exception ignored) { }
                        });
                        return;
                    }
                    clip = newClip;
                    acikKlipler.add(newClip);
                }
                newClip.start();
                if (loop) {
                    newClip.loop(Clip.LOOP_CONTINUOUSLY);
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
        synchronized (acikKlipler) {
            if (clip != null) {
                try {
                    if (clip.isRunning()) {
                        clip.stop();
                    }
                    if (clip.isOpen()) {
                        clip.close();
                    }
                } catch (Exception ignored) {
                }
                acikKlipler.remove(clip);
                clip = null;
            }
        }
    }

    public static void herseyiSustur() {
        GLOBAL_GEN.incrementAndGet();
        List<Clip> toClose;
        synchronized (acikKlipler) {
            toClose = new ArrayList<>(acikKlipler);
            acikKlipler.clear();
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
}
