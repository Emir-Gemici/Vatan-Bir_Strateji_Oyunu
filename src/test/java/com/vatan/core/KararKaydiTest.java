package com.vatan.core;

import com.vatan.chapters.ch3.Chapter3_01;
import com.vatan.chapters.ch3.IndikatorlerCh3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class KararKaydiTest {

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
    void ozetSatiriTurYolVeSecimiIcerir() {
        KararKaydi k = new KararKaydi(11, "Sultan Mehmet Reşad:", 2, "İttifak yolunu seç", "TARIHSEL");
        String ozet = k.ozetSatiri();
        assertTrue(ozet.contains("11"));
        assertTrue(ozet.contains("TARIHSEL"));
        assertTrue(ozet.contains("[2]"));
    }

    @Test
    void olaySonSecimiOtomatikKaydeder() {
        IndikatorlerCh3 ind = new IndikatorlerCh3();
        IndikatorlerCh3.baslangic(ind);
        InputHandler.setInstance(new InputHandler(new ByteArrayInputStream("1\n".getBytes(StandardCharsets.UTF_8))));

        Chapter3_01 olay = new Chapter3_01();
        olay.oynat(ind);
        assertEquals(1, olay.getSonSecim());
        assertFalse(olay.getSonSecilenCevap().isBlank());
    }
}
