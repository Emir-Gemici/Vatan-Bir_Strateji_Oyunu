package com.vatan.chapters;

import com.vatan.chapters.ch3.*;
import com.vatan.chapters.ch5.*;
import com.vatan.core.InputHandler;
import com.vatan.core.MuzikKutusu;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class EventSmokeTest {

    @BeforeEach
    void setup() {
        MuzikKutusu.setSesEtkin(false);
    }

    @AfterEach
    void tearDown() {
        InputHandler.resetDefault();
        MuzikKutusu.setSesEtkin(true);
    }

    private void feed(String text) {
        InputHandler.setInstance(new InputHandler(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void chapter3Olay01HataliGirdidenSonraCalisir() {
        IndikatorlerCh3 ind = new IndikatorlerCh3();
        IndikatorlerCh3.baslangic(ind);
        int moral = ind.getAskerMorali();

        feed("xyz\n9\n1\n");
        new Chapter3_01().oynat(ind);

        assertEquals(moral + 2, ind.getAskerMorali());
        assertEquals(0, ind.getBolgePuan("Trablusgarp"));
    }

    @Test
    void chapter3Olay11Ve22YolSecimiCalisir() {
        IndikatorlerCh3 ind = new IndikatorlerCh3();
        IndikatorlerCh3.baslangic(ind);

        feed("harf\n1\n");
        new Chapter3_11().oynat(ind);
        assertEquals(1, ind.getonBirinciSorudaSecilenSik());

        feed("gecersiz\n2\n");
        new Chapter3_22().oynat(ind);
        assertEquals("CUMHURIYET", ind.getOyunYolu());
    }

    @Test
    void chapter5Olay01Ve03HataliGirdidenSonraCalisir() {
        IndikatorlerCh5 ind = new IndikatorlerCh5();
        Chapter5_01.baslangic(ind);
        int ankara = ind.getAnkaraDestegi();

        feed("abc\n0\n1\n");
        new Chapter5_01().oynat(ind);
        assertEquals(ankara + 1, ind.getAnkaraDestegi());

        feed("!\n2\n");
        new Chapter5_03().oynat(ind);
        assertEquals(2, ind.getUcuncuSorudaSecilenSik());
    }
}
