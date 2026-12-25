package com.vatan.chapters;

import com.vatan.chapters.ch3.Chapter3Events;
import com.vatan.chapters.ch3.Chapter3StatHesapla;
import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.Chapter5StatHesapla;
import com.vatan.chapters.ch5.Chapter5_17;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.GameUI;
import com.vatan.core.MuzikKutusu;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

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
