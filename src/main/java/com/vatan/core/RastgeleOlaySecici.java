package com.vatan.core;

import java.util.Random;

public class RastgeleOlaySecici {
    private final int havuzBoyutu;
    private final Random random;
    private int sonSecilenIndex;

    public RastgeleOlaySecici(int havuzBoyutu) {
        this(havuzBoyutu, new Random(), -1);
    }

    public RastgeleOlaySecici(int havuzBoyutu, Random random, int sonSecilenIndex) {
        if (havuzBoyutu <= 0) {
            throw new IllegalArgumentException("Havuz boyutu pozitif olmalıdır: " + havuzBoyutu);
        }
        this.havuzBoyutu = havuzBoyutu;
        this.random = random == null ? new Random() : random;
        this.sonSecilenIndex = sonSecilenIndex;
    }

    public int siradakiIndex() {
        if (havuzBoyutu == 1) {
            sonSecilenIndex = 0;
            return 0;
        }
        int secilen;
        do {
            secilen = random.nextInt(havuzBoyutu);
        } while (secilen == sonSecilenIndex);
        sonSecilenIndex = secilen;
        return secilen;
    }

    public int getSonSecilenIndex() {
        return sonSecilenIndex;
    }

    public void setSonSecilenIndex(int sonSecilenIndex) {
        this.sonSecilenIndex = sonSecilenIndex;
    }

    public int getHavuzBoyutu() {
        return havuzBoyutu;
    }
}
