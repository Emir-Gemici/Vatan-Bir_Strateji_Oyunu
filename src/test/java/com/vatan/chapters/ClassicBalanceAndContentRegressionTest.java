package com.vatan.chapters;

import com.vatan.chapters.ch3.Chapter3Events;
import com.vatan.chapters.ch3.Chapter3StatHesapla;
import com.vatan.chapters.ch3.Chapter3_01;
import com.vatan.chapters.ch3.Chapter3_02;
import com.vatan.chapters.ch3.Chapter3_19;
import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.Chapter5StatHesapla;
import com.vatan.chapters.ch5.Chapter5_17;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.GameUI;
import com.vatan.core.MuzikKutusu;
import com.vatan.gameplay.AdvisorCouncil;
import com.vatan.ui.UiI18n;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ClassicBalanceAndContentRegressionTest {

    @Test
    void prohibitedAndCopyrightedAudioAreRemovedFromMain() {
        assertFalse(Files.exists(Path.of("src/main/resources/hangisi.mp3")));
        assertFalse(Files.exists(Path.of("src/main/resources/geldikGidiyoruz.mp3")));
        assertFalse(MuzikKutusu.kaynakVarMi("hangisi.mp3"));
        assertFalse(MuzikKutusu.kaynakVarMi("geldikGidiyoruz.mp3"));
    }

    @Test
    void ch3RandomEventsContainNoJokeOrProfaneStrings() {
        for (String ev : Chapter3Events.Events) {
            String low = ev.toLowerCase(Locale.ROOT);
            assertFalse(low.contains("makat"), "Uygunsuz şaka metni kaldı: " + ev);
            assertFalse(low.contains("ünleyen"), "Kişisel şaka metni kaldı: " + ev);
        }
    }

    @Test
    void ch3StatHesaplaReachesGoodMidAndBadTiersOnNormalizedScale() {
        Chapter3StatHesapla hesap = new Chapter3StatHesapla();
        for (String route : List.of("TARIHSEL", "TURAN", "CUMHURIYET", "SERIAT", "KOMUNIST")) {
            String lowOut = runCh3Ending(hesap, route, 6, 4);
            String highOut = runCh3Ending(hesap, route, 28, 0);
            assertTrue(lowOut.contains(">>> SONUÇ:"), route + " düşük sonuç başlığı eksik");
            assertTrue(highOut.contains(">>> SONUÇ:"), route + " yüksek sonuç başlığı eksik");
            assertNotEquals(extractScoreLine(lowOut), extractScoreLine(highOut), route + " skor ayrışmalı");
            assertFalse(highOut.contains("UNUTULAN KOMUTAN"), route + " maks statta en kötü son vermemeli");
            assertFalse(highOut.contains("KUMDAN KALE"), route + " maks statta en kötü son vermemeli");
            assertFalse(highOut.contains("SİBİRYA SÜRGÜNÜ"), route + " maks statta en kötü son vermemeli");
            assertFalse(highOut.contains("YARIM KALAN DEVRİM"), route + " maks statta en kötü son vermemeli");
            assertFalse(highOut.contains("TAASSUP VE ÇÖKÜŞ"), route + " maks statta en kötü son vermemeli");
        }
    }

    @Test
    void ch5LoneWolfEndingIsReachableAfterFinalEvent() {
        IndikatorlerCh5 ind = new IndikatorlerCh5();
        ind.setSessizMod(true);
        ind.setUcuncuSorudaSecilenSik(3);
        ind.setPkkGucu(8);
        ind.setTskGucu(10);
        ind.setAskerMorali(10);
        ind.setHalkDestegi(10);
        ind.setBolgeHakimiyeti(20);
        ind.setAnkaraDestegi(6);
        ind.setKurmayDestegi(6);

        GameUI prev = GameUI.getActive();
        GameUI.setActive(new GameUI() {
            @Override public void showEvent(String t, String s, String text, String[] c) { }
            @Override public int awaitChoice(int min, int max) { return 1; }
            @Override public void awaitContinue(String prompt) { }
            @Override public void showOutcome(String t, String text) { }
            @Override public void showError(String msg) { }
        });
        PrintStream old = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8));
            boolean prevSes = MuzikKutusu.isSesEtkin();
            MuzikKutusu.setSesEtkin(false);
            try {
                new Chapter5_17().oynat(ind);
                new Chapter5StatHesapla().oynat(ind);
            } finally {
                MuzikKutusu.setSesEtkin(prevSes);
            }
        } finally {
            System.setOut(old);
            GameUI.setActive(prev);
        }
        String out = baos.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("YALNIZ KURT"), "YALNIZ KURT finali ulaşılabilir olmalı:\n" + out);
    }

    @Test
    void ch3Turn2Choice1UsesStatAwareRuleInsteadOfPureRngDeath() {
        GameUI prev = GameUI.getActive();
        PrintStream old = System.out;
        boolean prevSes = MuzikKutusu.isSesEtkin();
        MuzikKutusu.setSesEtkin(false);
        GameUI.setActive(new GameUI() {
            @Override public void showEvent(String t, String s, String text, String[] c) { }
            @Override public int awaitChoice(int min, int max) { return 1; }
            @Override public void awaitContinue(String prompt) { }
            @Override public void showOutcome(String t, String text) { }
            @Override public void showError(String msg) { }
        });
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
            // Healthy Turn-2 support should never suffer an instant dismissal coin-flip.
            for (int run = 0; run < 25; run++) {
                IndikatorlerCh3 ind = new IndikatorlerCh3();
                IndikatorlerCh3.baslangic(ind);
                ind.setSessizMod(true);
                new Chapter3_02().oynat(ind);
                assertTrue(ind.isOyunDevamEdiyor(), "Turn 2 Choice 1 must not randomly dismiss a supported player");
            }
            // Critically low support (<=8 both) triggers dismissal when miracle fails.
            boolean sawDismissal = false;
            for (int run = 0; run < 40 && !sawDismissal; run++) {
                IndikatorlerCh3 ind = new IndikatorlerCh3();
                IndikatorlerCh3.baslangic(ind);
                ind.setSessizMod(true);
                ind.setPadisahDestegi(8);
                ind.setSubayDestegi(8);
                new Chapter3_02().oynat(ind);
                if (!ind.isOyunDevamEdiyor()) sawDismissal = true;
            }
            assertTrue(sawDismissal, "Critically low palace and officer support should still allow Divan-i Harp dismissal");
        } finally {
            MuzikKutusu.setSesEtkin(prevSes);
            System.setOut(old);
            GameUI.setActive(prev);
        }
    }

    @Test
    void ch3CopyAndChronologyFixesAndTenRouteAwareDispatchesWork() {
        assertTrue(new Chapter3_01().getMetin().contains("Trablusgarp'ı"));
        assertFalse(new Chapter3_01().getMetin().contains("Trablusgarpı"));
        assertEquals(10, Chapter3Events.Events.length);

        GameUI prev = GameUI.getActive();
        PrintStream old = System.out;
        boolean prevSes = MuzikKutusu.isSesEtkin();
        MuzikKutusu.setSesEtkin(false);
        GameUI.setActive(new GameUI() {
            @Override public void showEvent(String t, String s, String text, String[] c) { }
            @Override public int awaitChoice(int min, int max) { return 1; }
            @Override public void awaitContinue(String prompt) { }
            @Override public void showOutcome(String t, String text) { }
            @Override public void showError(String msg) { }
        });
        try {
            IndikatorlerCh3 ind19 = new IndikatorlerCh3();
            ind19.setSessizMod(true);
            ind19.setonBirinciSorudaSecilenSik(2);
            Chapter3_19 ev19 = new Chapter3_19();
            System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
            ev19.oynat(ind19);
            assertTrue(ev19.getMetin().contains("şu an"));
            assertFalse(ev19.getMetin().contains("şuan"));
            assertTrue(ev19.getMetin().contains("sevk ve iskân tedbirleri tartışıyor"));
            assertFalse(ev19.getMetin().contains("bir Ermeni Tehciri kanunu çıkardık"));

            for (int i = 5; i < Chapter3Events.Events.length; i++) {
                IndikatorlerCh3 ind = new IndikatorlerCh3();
                IndikatorlerCh3.baslangic(ind);
                ind.setSessizMod(false);
                ind.setonBirinciSorudaSecilenSik(2);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8));
                new Chapter3Events(i).oynat(ind, i);
                String out = baos.toString(StandardCharsets.UTF_8);
                assertFalse(out.isBlank(), "Dispatch " + i + " should emit text");
            }
        } finally {
            MuzikKutusu.setSesEtkin(prevSes);
            System.setOut(old);
            GameUI.setActive(prev);
        }
    }

    @Test
    void ch3EnJsonCh312DateAndAdvisorCouncilRouteAndEnglishModeAreClean() throws Exception {
        String enCh3 = Files.readString(Path.of("src/main/resources/i18n/en_ch3.json"), StandardCharsets.UTF_8);
        assertTrue(enCh3.contains("\"ch3_12\":") && enCh3.contains("14 November 1914"),
                "ch3_12 EN date must be 14 November 1914");

        String prevLang = UiI18n.getLanguage();
        try {
            UiI18n.setLanguage("tr");
            HudSnapshot ch3Turan = new HudSnapshot("ch3", "Enver", "1912–1922", "TURAN", 25, 65,
                    EraTheme.forChapter("ch3"), WarMapLayout.MapProfile.OTTOMAN_GRAND, "Kafkas", 0.6,
                    List.of(new HudSnapshot.StatSnapshot("ikmal", "İkmal", 4, 0, 30, false)), Map.of());
            var trOps = AdvisorCouncil.consult(ch3Turan, "Kafkas", new String[]{"A", "B"});
            for (var op : trOps) {
                assertFalse(op.advice().contains("(Öneri: ["), "Ch3 advice must not print blind choice numbers: " + op.advice());
                assertTrue(op.advice().contains("Turan"), "Ch3 Turan advice should reflect active route: " + op.advice());
                assertTrue(op.advice().contains("İkmal"), "Ch3 advice should reflect weakest stat: " + op.advice());
            }

            UiI18n.setLanguage("en");
            HudSnapshot ch3En = new HudSnapshot("ch3", "Enver", "1912–1922", "TARIHSEL", 25, 65,
                    EraTheme.forChapter("ch3"), WarMapLayout.MapProfile.OTTOMAN_GRAND, "Canakkale", 0.6,
                    List.of(new HudSnapshot.StatSnapshot("supply", "Supply", 5, 0, 30, false)), Map.of());
            var enOps = AdvisorCouncil.consult(ch3En, "Dardanelles", new String[]{"A", "B"});
            for (var op : enOps) {
                String combined = op.name() + " " + op.role() + " " + op.stance() + " " + op.advice();
                assertFalse(combined.contains("Öneri") || combined.contains("göstergemiz") || combined.contains("Kriz eşiği")
                        || combined.contains("Teyakkuz") || combined.contains("Kararlılık") || combined.contains("İtidal"),
                        "Turkish leakage in EN AdvisorCouncil: " + combined);
                assertFalse(op.advice().contains("[1]") || op.advice().contains("[2]"),
                        "Blind choice number leaked in Ch3 EN: " + op.advice());
            }
            var enCh5Ops = AdvisorCouncil.consult(
                    new HudSnapshot("ch5", "Hakkari", "1993–1995", "TARIHSEL", 5, 17,
                            EraTheme.forChapter("ch5"), WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, "Cilo", 0.65,
                            List.of(new HudSnapshot.StatSnapshot("morale", "Morale", 4, 0, 20, false)), Map.of()),
                    "Ridge", new String[]{"A", "B"});
            for (var op : enCh5Ops) {
                assertFalse(op.advice().contains("[1]") || op.advice().contains("[2]"),
                        "Blind choice number leaked in Ch5 EN: " + op.advice());
                assertTrue(op.advice().contains("Hakkari"), "Ch5 advice should reflect Hakkari theater: " + op.advice());
            }
        } finally {
            UiI18n.setLanguage(prevLang);
        }
    }

    private static String runCh3Ending(Chapter3StatHesapla hesap, String route, int mainVal, int riskVal) {
        IndikatorlerCh3 ind = new IndikatorlerCh3();
        ind.setSessizMod(true);
        ind.setOyunYolu(route);
        ind.setOrduGucu(mainVal);
        ind.setIkmalDurumu(mainVal);
        ind.setAskerMorali(mainVal);
        ind.setHalkDestegi(mainVal);
        ind.setSubayDestegi(mainVal);
        ind.setPadisahDestegi("KOMUNIST".equals(route) || "CUMHURIYET".equals(route) ? (30 - mainVal) : mainVal);
        ind.setItilafIliskisi(mainVal > 15 ? 20 : 5);
        ind.setIttifakIliskisi(mainVal > 15 ? 20 : 5);
        ind.setSavasTehlikesi(riskVal);
        ind.setBolgePuan("Kafkas", mainVal > 15 ? 22 : 4);
        ind.setBolgePuan("Irak", mainVal > 15 ? 22 : 4);
        ind.setBolgePuan("Suriye", mainVal > 15 ? 22 : 4);
        ind.setBolgePuan("Canakkale", mainVal > 15 ? 22 : 4);

        PrintStream old = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8));
            hesap.hesapla(ind);
        } finally {
            System.setOut(old);
        }
        return baos.toString(StandardCharsets.UTF_8);
    }

    private static String extractScoreLine(String out) {
        for (String line : out.split("\\R")) {
            if (line.contains("Skoru:") || line.contains("Skorunuz:")) return line.trim();
        }
        return out;
    }
}
