package com.vatan.main;

import com.vatan.chapters.ch3.*;
import com.vatan.chapters.ch5.*;
import com.vatan.core.*;
import com.vatan.engine.*;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.BitisEkrani;
import com.vatan.ui.ClassicTerminal;
import com.vatan.ui.UiI18n;
import org.fusesource.jansi.AnsiConsole;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

public class Vatan {
    public static List<Olay<IndikatorlerCh3>> chapter3OlaylariniOlustur() {
        List<Olay<IndikatorlerCh3>> chapter3 = new ArrayList<>();
        chapter3.add(new Chapter3_01());
        chapter3.add(new Chapter3_02());
        chapter3.add(new Chapter3_03());
        chapter3.add(new Chapter3_04());
        chapter3.add(new Chapter3_05());
        chapter3.add(new Chapter3_06());
        chapter3.add(new Chapter3_07());
        chapter3.add(new Chapter3_08());
        chapter3.add(new Chapter3_09());
        chapter3.add(new Chapter3_10());
        chapter3.add(new Chapter3_11());
        chapter3.add(new Chapter3_12());
        chapter3.add(new Chapter3_13());
        chapter3.add(new Chapter3_14());
        chapter3.add(new Chapter3_15());
        chapter3.add(new Chapter3_16());
        chapter3.add(new Chapter3_17());
        chapter3.add(new Chapter3_18());
        chapter3.add(new Chapter3_19());
        chapter3.add(new Chapter3_20());
        chapter3.add(new Chapter3_21());
        chapter3.add(new Chapter3_22());
        chapter3.add(new Chapter3_23());
        chapter3.add(new Chapter3_24());
        chapter3.add(new Chapter3_25());
        chapter3.add(new Chapter3_26());
        chapter3.add(new Chapter3_27());
        chapter3.add(new Chapter3_28());
        chapter3.add(new Chapter3_29());
        chapter3.add(new Chapter3_30());
        chapter3.add(new Chapter3_31());
        chapter3.add(new Chapter3_32());
        chapter3.add(new Chapter3_33());
        chapter3.add(new Chapter3_34());
        chapter3.add(new Chapter3_35());
        chapter3.add(new Chapter3_36());
        chapter3.add(new Chapter3_37());
        chapter3.add(new Chapter3_38());
        chapter3.add(new Chapter3_39());
        chapter3.add(new Chapter3_40());
        chapter3.add(new Chapter3_41());
        chapter3.add(new Chapter3_42());
        chapter3.add(new Chapter3_43());
        chapter3.add(new Chapter3_44());
        chapter3.add(new Chapter3_45());
        chapter3.add(new Chapter3_46());
        chapter3.add(new Chapter3_47());
        chapter3.add(new Chapter3_48());
        chapter3.add(new Chapter3_49());
        chapter3.add(new Chapter3_50());
        chapter3.add(new Chapter3_51());
        chapter3.add(new Chapter3_52());
        chapter3.add(new Chapter3_53());
        chapter3.add(new Chapter3_54());
        chapter3.add(new Chapter3_55());
        chapter3.add(new Chapter3_56());
        chapter3.add(new Chapter3_57());
        chapter3.add(new Chapter3_58());
        chapter3.add(new Chapter3_59());
        chapter3.add(new Chapter3_60());
        chapter3.add(new Chapter3_61());
        chapter3.add(new Chapter3_62());
        chapter3.add(new Chapter3_63());
        chapter3.add(new Chapter3_64());
        chapter3.add(new Chapter3_65());
        chapter3.add(new Chapter3StatHesapla());
        return chapter3;
    }

    public static List<Olay<IndikatorlerCh5>> chapter5OlaylariniOlustur() {
        List<Olay<IndikatorlerCh5>> chapter5 = new ArrayList<>();
        chapter5.add(new Chapter5_01());
        chapter5.add(new Chapter5_02());
        chapter5.add(new Chapter5_03());
        chapter5.add(new Chapter5_04());
        chapter5.add(new Chapter5_05());
        chapter5.add(new Chapter5_06());
        chapter5.add(new Chapter5_07());
        chapter5.add(new Chapter5_08());
        chapter5.add(new Chapter5_09());
        chapter5.add(new Chapter5_10());
        chapter5.add(new Chapter5_11());
        chapter5.add(new Chapter5_12());
        chapter5.add(new Chapter5_13());
        chapter5.add(new Chapter5_14());
        chapter5.add(new Chapter5_15());
        chapter5.add(new Chapter5_16());
        chapter5.add(new Chapter5_17());
        chapter5.add(new Chapter5StatHesapla());
        return chapter5;
    }

    public static List<String> detectActiveOverlays() {
        java.util.LinkedHashSet<String> found = new java.util.LinkedHashSet<>();
        if (System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("win")) {
            found.addAll(detectOverlaysViaTasklist());
        }
        try {
            List<String> images = new ArrayList<>();
            for (ProcessHandle ph : ProcessHandle.allProcesses().toList()) {
                ph.info().command().ifPresent(images::add);
            }
            found.addAll(detectOverlaysFromImageNames(images));
        } catch (Throwable ignored) { }
        return canonicalOverlayOrder(found);
    }

    private static List<String> detectOverlaysViaTasklist() {
        Process proc = null;
        try {
            proc = new ProcessBuilder("tasklist", "/FO", "CSV", "/NH")
                    .redirectErrorStream(true)
                    .start();
            final java.io.InputStream is = proc.getInputStream();
            final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(16384);
            Thread reader = new Thread(() -> {
                try {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = is.read(buf)) != -1) {
                        if (out.size() < 2 * 1024 * 1024) {
                            out.write(buf, 0, n);
                        }
                    }
                } catch (Throwable ignored) { }
            }, "vatan-overlay-tasklist");
            reader.setDaemon(true);
            reader.start();
            boolean finished = proc.waitFor(2, java.util.concurrent.TimeUnit.SECONDS);
            if (!finished) {
                proc.destroyForcibly();
                return List.of();
            }
            reader.join(500L);
            if (proc.exitValue() != 0) {
                return List.of();
            }
            return detectOverlaysFromTasklistCsv(decodeTasklistBytes(out.toByteArray()));
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            if (proc != null) proc.destroyForcibly();
            return List.of();
        } catch (Throwable ignored) {
            if (proc != null) proc.destroyForcibly();
            return List.of();
        }
    }

    public static String decodeTasklistBytes(byte[] raw) {
        // Lossless single-byte decoding preserves Windows OEM/CP857 bytes without U+FFFD while keeping ASCII CSV intact.
        return raw == null ? "" : new String(raw, StandardCharsets.ISO_8859_1);
    }

    public static List<String> detectOverlaysFromTasklistCsv(String csvOutput) {
        if (csvOutput == null || csvOutput.isBlank()) return List.of();
        List<String> images = new ArrayList<>();
        for (String rawLine : csvOutput.split("\\R")) {
            String line = rawLine.trim();
            if (line.isEmpty() || !line.startsWith("\"")) continue;
            int endQuote = line.indexOf('"', 1);
            if (endQuote <= 1) continue;
            images.add(line.substring(1, endQuote));
        }
        return detectOverlaysFromImageNames(images);
    }

    public static List<String> detectOverlaysFromImageNames(java.util.Collection<String> imageNames) {
        if (imageNames == null || imageNames.isEmpty()) return List.of();
        java.util.Set<String> found = new java.util.LinkedHashSet<>();
        for (String raw : imageNames) {
            if (raw == null || raw.isBlank()) continue;
            String norm = raw.trim().toLowerCase(java.util.Locale.ROOT);
            int slash = Math.max(norm.lastIndexOf('\\'), norm.lastIndexOf('/'));
            String base = slash >= 0 ? norm.substring(slash + 1) : norm;
            if (base.equals("rtss.exe") || base.equals("rtsshooksloader64.exe")) found.add("RTSS");
            else if (base.equals("msiafterburner.exe")) found.add("MSIAfterburner");
            else if (base.equals("nvidia overlay.exe")) found.add("NVIDIA Overlay");
            else if (base.equals("intelgraphicssoftware.overlay.exe")) found.add("IntelGraphicsSoftware.Overlay");
            else if (base.equals("obs64.exe") || base.equals("obs32.exe")) found.add("OBS");
        }
        return canonicalOverlayOrder(found);
    }

    private static List<String> canonicalOverlayOrder(java.util.Set<String> found) {
        if (found.isEmpty()) return List.of();
        List<String> ordered = new ArrayList<>();
        for (String name : new String[]{"RTSS", "MSIAfterburner", "NVIDIA Overlay", "IntelGraphicsSoftware.Overlay", "OBS"}) {
            if (found.contains(name)) ordered.add(name);
        }
        return ordered;
    }

    public static void logOverlayWarningIfPresent(List<String> overlays) {
        if (overlays == null || overlays.isEmpty()) return;
        System.err.println("[VATAN-OVERLAY] Active overlay/hook processes detected: " + String.join(", ", overlays));
        if (overlays.contains("NVIDIA Overlay")) {
            System.err.println("[VATAN-OVERLAY] Warning: NVIDIA Overlay can render a solid black screen after an nvlddmkm driver reset. Disable it in NVIDIA App if black screens occur.");
        }
    }

    public static boolean isRtssProcessRunning() {
        List<String> overlays = detectActiveOverlays();
        return overlays.contains("RTSS") || overlays.contains("MSIAfterburner");
    }

    public static void configureOverlayCompatibilityProperties() {
        boolean requested = Boolean.parseBoolean(System.getProperty("vatan.overlay.compat", "false"));
        configureOverlayCompatibilityProperties(requested || isRtssProcessRunning());
    }

    public static void configureOverlayCompatibilityProperties(boolean enableFullFramePresent) {
        // Only disable partial dirty-rect presents when RTSS/Afterburner is running or user opts in.
        if (enableFullFramePresent && System.getProperty("prism.dirtyopts") == null) {
            System.setProperty("prism.dirtyopts", "false");
        }
    }

    public static void main(String[] args) {
        DevAccessPolicy.registerCliArgs(args);
        if (args != null && com.vatan.profile.VatanProfileGuard.hasProbeCliArgs(List.of(args))) {
            com.vatan.profile.VatanProfileGuard.assertIsolatedNow();
        }
        boolean forceCli = false;
        boolean rtssCompatArg = false;
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg) || "-cli".equalsIgnoreCase(arg)) {
                forceCli = true;
            } else if ("--rtss-compat".equalsIgnoreCase(arg) || "--rtss-compat=true".equalsIgnoreCase(arg)) {
                rtssCompatArg = true;
                System.setProperty("vatan.overlay.compat", "true");
            } else if (arg != null && (arg.startsWith("--lang=") || arg.startsWith("-lang="))) {
                String lang = arg.substring(arg.indexOf('=') + 1).trim();
                UiI18n.setLanguage(lang);
            }
        }
        if (!forceCli && !java.awt.GraphicsEnvironment.isHeadless()) {
            try {
                List<String> overlays = detectActiveOverlays();
                logOverlayWarningIfPresent(overlays);
                boolean rtssActive = overlays.contains("RTSS") || overlays.contains("MSIAfterburner");
                configureOverlayCompatibilityProperties(rtssCompatArg
                        || Boolean.parseBoolean(System.getProperty("vatan.overlay.compat", "false"))
                        || rtssActive);
                com.vatan.ui.fx.VatanFxApplication.launchApp(args);
                return;
            } catch (Throwable t) {
                System.err.println(UiI18n.t(
                        "3D masaüstü arayüzü başlatılamadı, klasik terminal moduna geçiliyor: ",
                        "Could not launch 3D desktop UI, falling back to classic terminal mode: ") + t.getMessage());
                t.printStackTrace(System.err);
            }
        }
        runCli();
    }

    public static void runCli() {
        if (System.console() != null) {
            AnsiConsole.systemInstall();
        } else {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        }
        InputHandler input = InputHandler.getInstance();
        SaveManager saveManager = new SaveManager();
        boolean en = UiI18n.isEnglish();

        boolean calisiyor = true;
        boolean creditsShown = false;
        while (calisiyor) {
            OriginalAmbientAudio.clearSceneClips();
            OriginalAmbientAudio.returnToMenu();
            System.out.println("\n" + RenkliYazici.ARKA_MAVI + RenkliYazici.SARI + "=== " + GameVersion.bannerTitle() + " ===" + RenkliYazici.RESET);
            System.out.println(UiI18n.t("[1] Yeni Oyun (Bölüm Seçimi)", "[1] New Game (Chapter Select)"));
            System.out.println(UiI18n.t("[2] Kayıtlı Oyunu Yükle", "[2] Load Saved Game"));
            System.out.println(UiI18n.t("[3] Yapım Ekibi (Emeği Geçenler)", "[3] Credits"));
            System.out.println(UiI18n.t("[0] Çıkış", "[0] Exit"));

            int anaSecim = input.secimAl(0, 3);
            switch (anaSecim) {
                case 0:
                    calisiyor = false;
                    break;
                case 1:
                    bolumSecimMenusu(input, saveManager);
                    break;
                case 2:
                    kayitYuklemeMenusu(input, saveManager);
                    break;
                case 3:
                    MuzikKutusu.herseyiSustur();
                    showCreditsFastOrFull(en);
                    creditsShown = true;
                    break;
            }
        }
        MuzikKutusu.herseyiSustur();
        OriginalAmbientAudio.stop();
        if (!creditsShown) {
            showCreditsFastOrFull(en);
        }
    }

    private static void showCreditsFastOrFull(boolean en) {
        if (System.console() == null) {
            System.out.println(en
                    ? "\n=== VATAN — Thanks for playing! ==="
                    : "\n=== VATAN — Oynadığınız için teşekkürler! ===");
            return;
        }
        new BitisEkrani().EmegiGecenlerBitis();
    }

    private static void bolumSecimMenusu(InputHandler input, SaveManager saveManager) {
        boolean en = UiI18n.isEnglish();
        System.out.println("\n" + RenkliYazici.MAVI + "=================================================" + RenkliYazici.RESET);
        System.out.println(RenkliYazici.SARI + (en
                ? "                CHAPTER SELECTION                "
                : "              BÖLÜM SEÇİMİ (CHAPTERS)            ") + RenkliYazici.RESET);
        System.out.println(RenkliYazici.MAVI + "=================================================" + RenkliYazici.RESET);
        System.out.println(ChapterMetadataCatalog.cliChapterLine("ch1", 1, en));
        if (!GameVersion.isDemoBuild()) {
            System.out.println(ChapterMetadataCatalog.cliChapterLine("ch2", 2, en));
            System.out.println(ChapterMetadataCatalog.cliChapterLine("ch3", 3, en));
            System.out.println(ChapterMetadataCatalog.cliChapterLine("ch4", 4, en));
            System.out.println(ChapterMetadataCatalog.cliChapterLine("ch5", 5, en));
        }
        System.out.println(UiI18n.t("[0] Ana Menüye Dön", "[0] Return to Main Menu"));

        int chapterSecimi = input.secimAl(0, GameVersion.isDemoBuild() ? 1 : 5);
        switch (chapterSecimi) {
            case 0:
                return;
            case 1:
                senaryoOynat("ch1", input, saveManager, null);
                break;
            case 2:
                senaryoOynat("ch2", input, saveManager, null);
                break;
            case 3:
                chapter3Oynat(input, saveManager, null);
                break;
            case 4:
                senaryoOynat("ch4", input, saveManager, null);
                break;
            case 5:
                chapter5Oynat(input, saveManager, null);
                break;
        }
    }

    private static void kayitYuklemeMenusu(InputHandler input, SaveManager saveManager) {
        List<SaveManager.SlotOzeti> slotlar = saveManager.slotlariListele();
        if (slotlar.isEmpty()) {
            System.out.println(RenkliYazici.SARI + UiI18n.t(
                    "\nHenüz kayıtlı bir oyun bulunamadı (",
                    "\nNo saved games found (") + saveManager.getSaveDir() + ").\n" + RenkliYazici.RESET);
            input.enterBekle(UiI18n.t("Ana menüye dönmek için Enter'a basın...", "Press Enter to return to main menu..."));
            return;
        }
        System.out.println("\n" + RenkliYazici.MAVI + UiI18n.t("=== KAYITLI OYUNLAR ===", "=== SAVED GAMES ===") + RenkliYazici.RESET);
        for (int i = 0; i < slotlar.size(); i++) {
            System.out.println("[" + (i + 1) + "] " + slotlar.get(i).displayLine());
        }
        System.out.println(UiI18n.t("[0] Geri Dön", "[0] Back"));

        int secim = input.secimAl(0, slotlar.size());
        if (secim == 0) {
            return;
        }
        String slotAdi = slotlar.get(secim - 1).slotAdi();
        Optional<SaveData> veriOpt = saveManager.yukle(slotAdi);
        if (veriOpt.isEmpty()) {
            System.out.println(RenkliYazici.KIRMIZI + UiI18n.t(
                    "\nSeçilen kayıt yüklenemedi veya bozuk.\n",
                    "\nSelected save could not be loaded or is corrupt.\n") + RenkliYazici.RESET);
            input.enterBekle(UiI18n.t("Devam etmek için Enter'a basın...", "Press Enter to continue..."));
            return;
        }
        SaveData veri = veriOpt.get();
        switch (veri.getChapterId()) {
            case "ch1":
            case "ch2":
            case "ch4":
                senaryoOynat(veri.getChapterId(), input, saveManager, veri);
                break;
            case "ch3":
                chapter3Oynat(input, saveManager, veri);
                break;
            case "ch5":
                chapter5Oynat(input, saveManager, veri);
                break;
            default:
                System.out.println(RenkliYazici.KIRMIZI + UiI18n.t("\nBilinmeyen bölüm kaydı: ", "\nUnknown chapter in save file. ") + veri.getChapterId() + RenkliYazici.RESET);
        }
    }

    public static ScenarioEnding senaryoOynat(String chapterId, InputHandler input, SaveManager saveManager, SaveData yuklenenKayit) {
        try {
            MuzikKutusu.herseyiSustur();
            ScenarioDefinition def = ScenarioRegistry.load(chapterId);
            ScenarioState state;
            List<KararKaydi> kararGecmisi = new ArrayList<>();
            int startIndex = 0;

            if (yuklenenKayit != null && yuklenenKayit.getScenarioState() != null) {
                state = yuklenenKayit.getScenarioState().copy();
                startIndex = Math.max(0, Math.min(yuklenenKayit.getCurrentQuestionIndex(), def.getEvents().size() - 1));
                kararGecmisi.addAll(yuklenenKayit.getKararGecmisi());
                System.out.println(RenkliYazici.YESIL + UiI18n.t("\nKayıt yüklendi. ", "\nSave loaded. ")
                        + ChapterMetadataCatalog.get(chapterId).title() + UiI18n.t(" • Olay ", " • Event ") + (startIndex + 1) + "\n" + RenkliYazici.RESET);
            } else {
                state = ScenarioState.baslat(def, ScenarioState.generateRunSeed());
            }

            ScenarioEngine engine = new ScenarioEngine(true);
            ScenarioEnding ending = engine.run(def, state, startIndex, kararGecmisi, saveManager);
            if (ending != null) {
                kararGecmisiOzetiSor(input, chapterId, kararGecmisi);
                input.enterBekle(UiI18n.t("---------------------------------------------\nBitiş ekranını görebilmek için Enter'a basın", "---------------------------------------------\nPress Enter to see the closing screen."));
                BitisEkrani bitis = new BitisEkrani();
                switch (chapterId) {
                    case "ch1":
                        bitis.Chapter1Bitis();
                        break;
                    case "ch2":
                        bitis.Chapter2Bitis();
                        break;
                    case "ch4":
                        bitis.Chapter4Bitis();
                        break;
                    default:
                        bitis.senaryoBitis(def.getTitle(), def.getClosingTribute());
                        break;
                }
                input.enterBekle(null);
            }
            return ending;
        } catch (InputHandler.InputClosedException e) {
            MuzikKutusu.herseyiSustur();
            throw e;
        } catch (Exception e) {
            MuzikKutusu.herseyiSustur();
            System.out.println(RenkliYazici.KIRMIZI + UiI18n.t("\nSenaryo çalıştırılırken hata oluştu: ", "\nThe scenario could not continue. ") + e.getMessage() + RenkliYazici.RESET);
            input.enterBekle(UiI18n.t("Devam etmek için Enter'a basın...", "Press Enter to continue..."));
            return null;
        } finally {
            OriginalAmbientAudio.clearSceneClips();
        }
    }

    public static void chapter3Oynat(InputHandler input, SaveManager saveManager, SaveData yuklenenKayit) {
        PrintStream previous = ClassicTerminal.installWithScore("ch3");
        try {
            MuzikKutusu.herseyiSustur();
            OriginalAmbientAudio.start("ch3");
            IndikatorlerCh3 yeniOyuncu;
            List<Olay<IndikatorlerCh3>> chapter3 = chapter3OlaylariniOlustur();
            HileKonsolu hileKonsolu = new HileKonsolu();
            Random ihtimalimsi = new Random();
            List<KararKaydi> kararGecmisi = new ArrayList<>();
            RastgeleOlaySecici olaySecici = new RastgeleOlaySecici(Chapter3Events.Events.length);
            int baslangicIndex = 0;

            if (yuklenenKayit != null && yuklenenKayit.getCh3State() != null) {
                yeniOyuncu = yuklenenKayit.getCh3State().toIndikatorler();
                baslangicIndex = Math.max(0, Math.min(yuklenenKayit.getCurrentQuestionIndex(), chapter3.size() - 1));
                olaySecici.setSonSecilenIndex(yuklenenKayit.getLastRandomEventIndex());
                kararGecmisi.addAll(yuklenenKayit.getKararGecmisi());
                System.out.println(RenkliYazici.YESIL + UiI18n.t("\nKayıt yüklendi. ", "\nSave loaded. ")
                        + ChapterMetadataCatalog.get("ch3").title() + UiI18n.t(" • Tur ", " • Turn ") + (baslangicIndex + 1) + "\n" + RenkliYazici.RESET);
            } else {
                yeniOyuncu = new IndikatorlerCh3();
                Chapter3_01.baslangic(yeniOyuncu);
                yeniOyuncu.setOyunYolu("TARIHSEL");
            }

            boolean bolumTamamlandi = true;
            String aktifCh3Parca = null;
            for (int i = baslangicIndex; i < chapter3.size(); i++) {
                if (yeniOyuncu.getAtlanacakSoruIndex() == i) {
                    yeniOyuncu.setAtlanacakSoruIndex(-1);
                    continue;
                }
                aktifCh3Parca = ch3MuzikGuncelle(yeniOyuncu, i, aktifCh3Parca);
                ch3Status(yeniOyuncu);
                System.out.println(UiI18n.t("Sıradaki soru için Enter'a basın  |  [k] Kaydet  [g] Geçmiş  [m] Menü", "Enter to continue  |  [k] Save  [g] History  [m] Menu"));
                String giris = input.satirOku().trim();

                if (giris.equals("Osman") && DevAccessPolicy.isCliCheatAllowed()) {
                    int yeniIndex = hileKonsolu.ch3HileEkrani(yeniOyuncu, i);
                    if (yeniIndex != i) {
                        i = Math.max(0, Math.min(yeniIndex, chapter3.size() - 1)) - 1;
                        continue;
                    }
                    i--;
                    continue;
                } else if (giris.equalsIgnoreCase("k") || giris.equalsIgnoreCase("kaydet")) {
                    ch3KaydetEkrani(input, saveManager, yeniOyuncu, i, olaySecici.getSonSecilenIndex(), kararGecmisi);
                    i--;
                    continue;
                } else if (giris.equalsIgnoreCase("g") || giris.equalsIgnoreCase("gecmis")) {
                    kararGecmisiYazdir("ch3", kararGecmisi);
                    i--;
                    continue;
                } else if (giris.equalsIgnoreCase("m") || giris.equalsIgnoreCase("menu")) {
                    int eylem = oyunIciMenu(input);
                    if (eylem == 2) {
                        ch3KaydetEkrani(input, saveManager, yeniOyuncu, i, olaySecici.getSonSecilenIndex(), kararGecmisi);
                    } else if (eylem == 3) {
                        kararGecmisiYazdir("ch3", kararGecmisi);
                    } else if (eylem == 5) {
                        ch3KaydetEkrani(input, saveManager, yeniOyuncu, i, olaySecici.getSonSecilenIndex(), kararGecmisi);
                        bolumTamamlandi = false;
                        break;
                    } else if (eylem == 6) {
                        bolumTamamlandi = false;
                        break;
                    }
                    i--;
                    continue;
                }

                Olay<IndikatorlerCh3> aktifOlay = chapter3.get(i);
                aktifOlay.oynat(yeniOyuncu);
                if (aktifOlay.getSonSecim() > 0 && i < chapter3.size() - 1) {
                    kararGecmisi.add(new KararKaydi(
                            i + 1,
                            aktifOlay.getKisaBaslik(),
                            aktifOlay.getSonSecim(),
                            aktifOlay.getSonSecilenCevap(),
                            yeniOyuncu.getOyunYolu()
                    ));
                }

                if (!yeniOyuncu.isOyunDevamEdiyor()) {
                    if (i < 5) {
                        ClassicTerminal.selectEarlyEnding("ch3", "ERKEN");
                        System.out.println(RenkliYazici.KIRMIZI + UiI18n.t("\nERKEN SON...", "\nEARLY ENDING") + RenkliYazici.RESET);
                        bolumTamamlandi = false;
                    } else {
                        if (i + 1 == 23) ClassicTerminal.selectEarlyEnding("ch3", "TESLIM");
                        if (i + 1 == 60) ClassicTerminal.selectEarlyEnding("ch3", ScoreCues.turn60Id(aktifOlay.getSonSecim()));
                        if (i + 1 == 64) ClassicTerminal.selectEarlyEnding("ch3", "KAPAN");
                        chapter3.get(chapter3.size() - 1).oynat(yeniOyuncu);
                    }
                    break;
                }

                if (i < chapter3.size() - 2) {
                    int ihtimal = ihtimalimsi.nextInt(3);
                    if (ihtimal == 1) {
                        try {
                            ch3Status(yeniOyuncu);
                            int rasgaleEventIndex = olaySecici.siradakiIndex();
                            Chapter3Events yeniEvent = new Chapter3Events(rasgaleEventIndex);
                            yeniEvent.oynat(yeniOyuncu, rasgaleEventIndex);
                        } catch (InputHandler.InputClosedException e) {
                            throw e;
                        } catch (Exception e) {
                            System.out.println(RenkliYazici.KIRMIZI + UiI18n.t("Rastgele olay sırasında hata oluştu (atlandı): ", "Random event skipped. ") + e.getMessage() + RenkliYazici.RESET);
                        }
                    }
                }
            }

            if (bolumTamamlandi) {
                kararGecmisiOzetiSor(input, "ch3", kararGecmisi);
                input.enterBekle(UiI18n.t("---------------------------------------------\nBitiş ekranını görebilmek için Enter'a basın", "---------------------------------------------\nPress Enter to see the closing screen."));
                BitisEkrani enver = new BitisEkrani();
                enver.Chapter3Bitis();
                input.enterBekle(null);
            }
        } catch (InputHandler.InputClosedException e) {
            MuzikKutusu.herseyiSustur();
            throw e;
        } catch (Exception e) {
            MuzikKutusu.herseyiSustur();
            System.out.println(RenkliYazici.KIRMIZI + UiI18n.t("\nBir hata ile karşılaşıldı: ", "\nAn error occurred. ") + e.getMessage() + RenkliYazici.RESET);
            input.enterBekle(UiI18n.t("Ana menüye dönmek için Enter'a basın...", "Press Enter to return to the main menu..."));
        } finally {
            System.setOut(previous);
            OriginalAmbientAudio.clearSceneClips();
        }
    }

    public static void chapter5Oynat(InputHandler input, SaveManager saveManager, SaveData yuklenenKayit) {
        PrintStream previous = ClassicTerminal.installWithScore("ch5");
        try {
            MuzikKutusu.herseyiSustur();
            IndikatorlerCh5 yeniOyuncu;
            List<Olay<IndikatorlerCh5>> chapter5 = chapter5OlaylariniOlustur();
            HileKonsolu hileKonsolu = new HileKonsolu();
            Random ihtimalimsi = new Random();
            List<KararKaydi> kararGecmisi = new ArrayList<>();
            RastgeleOlaySecici olaySecici = new RastgeleOlaySecici(Chapter5Events.Events.length);
            int baslangicIndex = 0;

            if (yuklenenKayit != null && yuklenenKayit.getCh5State() != null) {
                yeniOyuncu = yuklenenKayit.getCh5State().toIndikatorler();
                baslangicIndex = Math.max(0, Math.min(yuklenenKayit.getCurrentQuestionIndex(), chapter5.size() - 1));
                olaySecici.setSonSecilenIndex(yuklenenKayit.getLastRandomEventIndex());
                kararGecmisi.addAll(yuklenenKayit.getKararGecmisi());
                System.out.println(RenkliYazici.YESIL + UiI18n.t("\nKayıt yüklendi. ", "\nSave loaded. ")
                        + ChapterMetadataCatalog.get("ch5").title() + UiI18n.t(" • Tur ", " • Turn ") + (baslangicIndex + 1) + "\n" + RenkliYazici.RESET);
            } else {
                yeniOyuncu = new IndikatorlerCh5();
                Chapter5_01.baslangic(yeniOyuncu);
            }

            OriginalAmbientAudio.start("ch5");
            boolean bolumTamamlandi = true;

            for (int i = baslangicIndex; i < chapter5.size(); i++) {
                if (yeniOyuncu.getAtlanacakSoruIndex() == i) {
                    yeniOyuncu.setAtlanacakSoruIndex(-1);
                    continue;
                }
                ch5Status(yeniOyuncu);
                System.out.println(UiI18n.t("Sıradaki soru için Enter'a basın  |  [k] Kaydet  [g] Geçmiş  [m] Menü", "Enter to continue  |  [k] Save  [g] History  [m] Menu"));
                String giris = input.satirOku().trim();

                if (giris.equals("Osman") && DevAccessPolicy.isCliCheatAllowed()) {
                    int yeniIndex = hileKonsolu.ch5HileEkrani(yeniOyuncu, i);
                    if (yeniIndex != i) {
                        i = Math.max(0, Math.min(yeniIndex, chapter5.size() - 1)) - 1;
                        continue;
                    }
                    i--;
                    continue;
                } else if (giris.equalsIgnoreCase("k") || giris.equalsIgnoreCase("kaydet")) {
                    ch5KaydetEkrani(input, saveManager, yeniOyuncu, i, olaySecici.getSonSecilenIndex(), kararGecmisi);
                    i--;
                    continue;
                } else if (giris.equalsIgnoreCase("g") || giris.equalsIgnoreCase("gecmis")) {
                    kararGecmisiYazdir("ch5", kararGecmisi);
                    i--;
                    continue;
                } else if (giris.equalsIgnoreCase("m") || giris.equalsIgnoreCase("menu")) {
                    int eylem = oyunIciMenu(input);
                    if (eylem == 2) {
                        ch5KaydetEkrani(input, saveManager, yeniOyuncu, i, olaySecici.getSonSecilenIndex(), kararGecmisi);
                    } else if (eylem == 3) {
                        kararGecmisiYazdir("ch5", kararGecmisi);
                    } else if (eylem == 5) {
                        ch5KaydetEkrani(input, saveManager, yeniOyuncu, i, olaySecici.getSonSecilenIndex(), kararGecmisi);
                        bolumTamamlandi = false;
                        break;
                    } else if (eylem == 6) {
                        bolumTamamlandi = false;
                        break;
                    }
                    i--;
                    continue;
                }

                Olay<IndikatorlerCh5> aktifOlay = chapter5.get(i);
                aktifOlay.oynat(yeniOyuncu);
                if (aktifOlay.getSonSecim() > 0 && i < chapter5.size() - 1) {
                    kararGecmisi.add(new KararKaydi(
                            i + 1,
                            aktifOlay.getKisaBaslik(),
                            aktifOlay.getSonSecim(),
                            aktifOlay.getSonSecilenCevap(),
                            "HAKKARI"
                    ));
                }

                if (i < chapter5.size() - 2) {
                    int ihtimal = ihtimalimsi.nextInt(3);
                    if (ihtimal == 1 && yeniOyuncu.getPkkGucu() != 3) {
                        try {
                            int rasgaleEventIndex = olaySecici.siradakiIndex();
                            Chapter5Events yeniEvent = new Chapter5Events(rasgaleEventIndex);
                            yeniEvent.oynat(yeniOyuncu, rasgaleEventIndex);
                        } catch (InputHandler.InputClosedException e) {
                            throw e;
                        } catch (Exception e) {
                            System.out.println(RenkliYazici.KIRMIZI + UiI18n.t("Rastgele olay sırasında hata oluştu (atlandı): ", "Random event skipped. ") + e.getMessage() + RenkliYazici.RESET);
                        }
                    }
                }
            }

            if (bolumTamamlandi) {
                ch5Status(yeniOyuncu);
                kararGecmisiOzetiSor(input, "ch5", kararGecmisi);
                input.enterBekle(UiI18n.t("---------------------------------------------\nBitiş ekranını görebilmek için Enter'a basın", "---------------------------------------------\nPress Enter to see the closing screen."));
                BitisEkrani hakkari = new BitisEkrani();
                hakkari.Chapter5Bitis();
                input.enterBekle(null);
            }
        } catch (InputHandler.InputClosedException e) {
            MuzikKutusu.herseyiSustur();
            throw e;
        } catch (Exception e) {
            MuzikKutusu.herseyiSustur();
            System.out.println(RenkliYazici.KIRMIZI + UiI18n.t("\nBir hata ile karşılaşıldı: ", "\nAn error occurred. ") + e.getMessage() + RenkliYazici.RESET);
            input.enterBekle(UiI18n.t("Ana menüye dönmek için Enter'a basın...", "Press Enter to return to the main menu..."));
        } finally {
            System.setOut(previous);
            OriginalAmbientAudio.clearSceneClips();
        }
    }

    private static String ch3MuzikGuncelle(IndikatorlerCh3 ind, int questionIndex, String aktifParca) {
        String yeniYol = ind.getOyunYolu();
        String istenen = switch (yeniYol) {
            case "TARIHSEL" -> questionIndex < 48 ? "music3Tarihsel.mp3" : "music3TarihselSon.mp3";
            case "TURAN" -> "music3Turan.mp3";
            case "SERIAT" -> "music3Seriat.mp3";
            case "CUMHURIYET" -> "music3Cumhuriyet.mp3";
            case "PARCALANMA" -> "music3Parcalanma.mp3";
            case "KOMUNIST" -> "music3Komunist.mp3";
            default -> null;
        };
        if (istenen == null || Objects.equals(istenen, aktifParca)) {
            return aktifParca;
        }
        MuzikKutusu.herseyiSustur();
        OriginalAmbientAudio.start(ScoreCues.route(istenen, "ch3"));
        ind.setEskiOyunYolu(yeniYol);
        return istenen;
    }

    public static int oyunIciMenu(InputHandler input) {
        System.out.println("\n" + RenkliYazici.ARKA_MAVI + RenkliYazici.SARI + UiI18n.t("=== OYUN İÇİ MENÜ ===", "=== GAME MENU ===") + RenkliYazici.RESET);
        System.out.println(UiI18n.t("[1] Oyuna Devam Et", "[1] Resume"));
        System.out.println(UiI18n.t("[2] Oyunu Kaydet", "[2] Save game"));
        System.out.println(UiI18n.t("[3] Karar Geçmişini Göster", "[3] Decision history"));
        System.out.println(UiI18n.t("[4] Durum Raporunu Yeniden Göster", "[4] View status report again"));
        System.out.println(UiI18n.t("[5] Kaydet ve Ana Menüye Dön", "[5] Save and return to the main menu"));
        System.out.println(UiI18n.t("[6] Kaydetmeden Ana Menüye Dön", "[6] Return to the main menu without saving"));
        return input.secimAl(1, 6);
    }

    public static String slotSec(InputHandler input) {
        System.out.println(UiI18n.t("\nKayıt slotu seçiniz:", "\nChoose a save slot."));
        for (int i = 0; i < SaveManager.DEFAULT_SLOTS.size(); i++) {
            System.out.println("[" + (i + 1) + "] " + SaveManager.DEFAULT_SLOTS.get(i));
        }
        int s = input.secimAl(1, SaveManager.DEFAULT_SLOTS.size());
        return SaveManager.DEFAULT_SLOTS.get(s - 1);
    }

    private static void ch3KaydetEkrani(InputHandler input, SaveManager saveManager, IndikatorlerCh3 ind, int questionIndex, int lastRandomIdx, List<KararKaydi> gecmis) {
        String slot = slotSec(input);
        SaveData data = new SaveData();
        data.setChapterId("ch3");
        data.setChapterTitle("Chapter 3: Enver Paşa");
        data.setCurrentQuestionIndex(questionIndex);
        data.setLastRandomEventIndex(lastRandomIdx);
        data.setKararGecmisi(new ArrayList<>(gecmis));
        data.setCh3State(SaveData.Ch3State.from(ind));
        saveManager.kaydet(slot, data);
        System.out.println(RenkliYazici.YESIL + UiI18n.t("Kayıt tamamlandı • ", "Game saved • ") + slot + " (" + saveManager.slotPath(slot) + ").\n" + RenkliYazici.RESET);
    }

    private static void ch5KaydetEkrani(InputHandler input, SaveManager saveManager, IndikatorlerCh5 ind, int questionIndex, int lastRandomIdx, List<KararKaydi> gecmis) {
        String slot = slotSec(input);
        SaveData data = new SaveData();
        data.setChapterId("ch5");
        data.setChapterTitle("Chapter 5: Osman Pamukoğlu");
        data.setCurrentQuestionIndex(questionIndex);
        data.setLastRandomEventIndex(lastRandomIdx);
        data.setKararGecmisi(new ArrayList<>(gecmis));
        data.setCh5State(SaveData.Ch5State.from(ind));
        saveManager.kaydet(slot, data);
        System.out.println(RenkliYazici.YESIL + UiI18n.t("Kayıt tamamlandı • ", "Game saved • ") + slot + " (" + saveManager.slotPath(slot) + ").\n" + RenkliYazici.RESET);
    }

    private static void ch3Status(IndikatorlerCh3 player) {
        if (!UiI18n.isEnglish()) {
            player.chapter3DurumYazdir();
            return;
        }
        System.out.printf(java.util.Locale.ROOT, """
                === Ministry of War ===
                Sultan %d/30 | Public %d/30 | Officers %d/30 | War risk %d/5
                Army %d/30 | Supply %d/30 | Balkan forces %d/25 | Morale %d/30
                Relations • Entente %d/25 | Central Powers %d/25
                Strength  • Entente %d/30 | Central Powers %d/30
                """, player.getPadisahDestegi(), player.getHalkDestegi(), player.getSubayDestegi(),
                player.getSavasTehlikesi(), player.getOrduGucu(), player.getIkmalDurumu(), player.getBalkanGucu(),
                player.getAskerMorali(), player.getItilafIliskisi(), player.getIttifakIliskisi(),
                player.getItilafGucu(), player.getIttifakGucu());
        player.getBolgeler().forEach((place, value) -> System.out.print(
                com.vatan.ui.StoryLocalization.englishDisplayTerm(place) + " " + value + "/25   "));
        System.out.println();
    }

    private static void ch5Status(IndikatorlerCh5 player) {
        if (!UiI18n.isEnglish()) {
            player.chapter5DurumYazdir();
            return;
        }
        System.out.printf(java.util.Locale.ROOT, """
                === Hakkari brigade ===
                Army strength %d | Morale %d | PKK strength %d
                Public support %d | Ankara %d | Staff %d | Regional control %d/50
                """, player.getTskGucu(), player.getAskerMorali(), player.getPkkGucu(), player.getHalkDestegi(),
                player.getAnkaraDestegi(), player.getKurmayDestegi(), player.getBolgeHakimiyeti());
    }

    public static void kararGecmisiYazdir(List<KararKaydi> gecmis) {
        kararGecmisiYazdir(null, gecmis);
    }

    private static void kararGecmisiYazdir(String chapter, List<KararKaydi> gecmis) {
        System.out.println("\n" + RenkliYazici.MAVI + UiI18n.t("=== KARAR GEÇMİŞİ (VEKAYİNAME) ===", "=== DECISION HISTORY ===") + RenkliYazici.RESET);
        if (gecmis == null || gecmis.isEmpty()) {
            System.out.println(RenkliYazici.SARI + UiI18n.t("Henüz kaydedilmiş bir karar yok.\n", "There are no recorded decisions yet.\n") + RenkliYazici.RESET);
            return;
        }
        for (KararKaydi k : gecmis) {
            System.out.println("  • " + (chapter == null ? k.ozetSatiri()
                    : com.vatan.gameplay.EndingDecisionSummary.decisionLine(chapter, k, UiI18n.isEnglish())));
        }
        System.out.println(RenkliYazici.MAVI + "==================================\n" + RenkliYazici.RESET);
    }

    private static void kararGecmisiOzetiSor(InputHandler input, String chapter, List<KararKaydi> gecmis) {
        if (gecmis.isEmpty()) {
            return;
        }
        System.out.println(UiI18n.t("\nKarar geçmişi özetini görmek ister misiniz? [1] Evet  [2] Hayır", "\nReview your decisions? [1] Yes  [2] No"));
        if (input.secimAl(1, 2) == 1) {
            kararGecmisiYazdir(chapter, gecmis);
        }
    }
}
