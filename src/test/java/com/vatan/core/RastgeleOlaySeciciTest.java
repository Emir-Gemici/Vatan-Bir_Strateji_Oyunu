package com.vatan.core;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class RastgeleOlaySeciciTest {

    @Test
    void ardisikAyniIndexAslaDonmez() {
        RastgeleOlaySecici secici = new RastgeleOlaySecici(5, new Random(42L), -1);
        int onceki = -1;
        for (int i = 0; i < 1000; i++) {
            int mevcut = secici.siradakiIndex();
            assertTrue(mevcut >= 0 && mevcut < 5);
            if (onceki != -1) {
                assertNotEquals(onceki, mevcut, "Tur " + i + " için aynı olay üst üste geldi");
            }
            onceki = mevcut;
        }
    }

    @Test
    void tekElemanliHavuzSifirDoner() {
        RastgeleOlaySecici secici = new RastgeleOlaySecici(1);
        assertEquals(0, secici.siradakiIndex());
        assertEquals(0, secici.siradakiIndex());
    }

    @Test
    void ikiElemanliHavuzAlternatifDoner() {
        RastgeleOlaySecici secici = new RastgeleOlaySecici(2, new Random(7L), 0);
        assertEquals(1, secici.siradakiIndex());
        assertEquals(0, secici.siradakiIndex());
        assertEquals(1, secici.siradakiIndex());
    }

    @Test
    void gecersizHavuzBoyutuHataVerir() {
        assertThrows(IllegalArgumentException.class, () -> new RastgeleOlaySecici(0));
        assertThrows(IllegalArgumentException.class, () -> new RastgeleOlaySecici(-3));
    }
}
