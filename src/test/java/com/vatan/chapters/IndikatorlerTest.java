package com.vatan.chapters;

import com.vatan.chapters.ch3.Chapter3StatHesapla;
import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.Chapter5StatHesapla;
import com.vatan.chapters.ch5.Chapter5_01;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.InputHandler;
import com.vatan.core.MuzikKutusu;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class IndikatorlerTest {

    @BeforeEach
    void setup() {
        MuzikKutusu.setSesEtkin(false);
    }

    @AfterEach
    void tearDown() {
        InputHandler.resetDefault();
        MuzikKutusu.setSesEtkin(true);
    }

    @Test
    void ch3StatVeBolgeSinirlariKorunur() {
        IndikatorlerCh3 ind = new IndikatorlerCh3();
        IndikatorlerCh3.baslangic(ind);
        ind.setSessizMod(true);

        assertEquals(10, ind.getBolgeler().size());
        assertEquals(15, ind.getOrduGucu());
        assertEquals(1, ind.getSavasTehlikesi());

        ind.setOrduGucu(999);
        assertEquals(30, ind.getOrduGucu());
        ind.setOrduGucu(-50);
        assertEquals(0, ind.getOrduGucu());

        ind.setSavasTehlikesi(10);
        assertEquals(5, ind.getSavasTehlikesi());
        ind.setSavasTehlikesi(-1);
        assertEquals(0, ind.getSavasTehlikesi());

        ind.setItilafIliskisi(100);
        assertEquals(25, ind.getItilafIliskisi());
        ind.setIttifakIliskisi(-5);
        assertEquals(0, ind.getIttifakIliskisi());
        ind.setBalkanGucu(100);
        assertEquals(25, ind.getBalkanGucu());

        ind.bolgeGuncelle("Edirne", 100);
        assertEquals(25, ind.getBolgePuan("Edirne"));
        ind.bolgeGuncelle("Edirne", -100);
        assertEquals(0, ind.getBolgePuan("Edirne"));
    }

    @Test
    void ch3BosHaritaRastgeleBolgedeCokmez() {
        IndikatorlerCh3 bos = new IndikatorlerCh3();
        assertNull(bos.rastgeleBolge());
    }

    @Test
    void ch5StatSinirlariKorunur() {
        IndikatorlerCh5 ind = new IndikatorlerCh5();
        Chapter5_01.baslangic(ind);

        assertEquals(12, ind.getPkkGucu());
        assertEquals(20, ind.getBolgeHakimiyeti());

        ind.setBolgeHakimiyeti(999);
        assertEquals(50, ind.getBolgeHakimiyeti());
        ind.setBolgeHakimiyeti(-10);
        assertEquals(0, ind.getBolgeHakimiyeti());

        ind.setTskGucu(100);
        assertEquals(20, ind.getTskGucu());
        ind.setTskGucu(-5);
        assertEquals(0, ind.getTskGucu());

        ind.setAnkaraDestegi(100);
        assertEquals(25, ind.getAnkaraDestegi());
        ind.setKurmayDestegi(-1);
        assertEquals(0, ind.getKurmayDestegi());
    }

    @Test
    void chapter3TumYollardaStatHesaplaHatasizCalisir() {
        Chapter3StatHesapla hesap = new Chapter3StatHesapla();
        String[] yollar = {"TARIHSEL", "TURAN", "KOMUNIST", "CUMHURIYET", "SERIAT", "PARCALANMA"};
        for (String yol : yollar) {
            IndikatorlerCh3 ind = new IndikatorlerCh3();
            IndikatorlerCh3.baslangic(ind);
            ind.setOyunYolu(yol);
            assertDoesNotThrow(() -> hesap.oynat(ind), "Yol: " + yol);
        }
    }

    @Test
    void chapter5StatHesaplaTumAnaDallardaHatasizCalisir() {
        Chapter5StatHesapla hesap = new Chapter5StatHesapla();
        int[][] durumlar = {
                {4, 18, 40, 15, 15, 12, 12},  // Zafer
                {10, 3, 20, 10, 10, 10, 10},  // Hezimet
                {10, 12, 25, 4, 12, 10, 10},  // Halk isyanı
                {10, 12, 25, 10, 12, 20, 20}, // Politik yükseliş
                {18, 12, 25, 10, 12, 10, 10}, // Kaos
                {10, 12, 25, 10, 12, 5, 5},   // Yalnız kurt
                {10, 12, 25, 10, 12, 12, 12}  // Tarihsel gerçeklik
        };
        for (int[] d : durumlar) {
            IndikatorlerCh5 ind = new IndikatorlerCh5();
            ind.setPkkGucu(d[0]);
            ind.setTskGucu(d[1]);
            ind.setBolgeHakimiyeti(d[2]);
            ind.setHalkDestegi(d[3]);
            ind.setAskerMorali(d[4]);
            ind.setAnkaraDestegi(d[5]);
            ind.setKurmayDestegi(d[6]);
            InputHandler.setInstance(new InputHandler(new ByteArrayInputStream("\n".getBytes(StandardCharsets.UTF_8))));
            assertDoesNotThrow(() -> hesap.oynat(ind));
        }
    }
}
