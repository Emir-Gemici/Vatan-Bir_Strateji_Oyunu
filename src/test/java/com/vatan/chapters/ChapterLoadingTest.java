package com.vatan.chapters;

import com.vatan.chapters.ch3.Chapter3Events;
import com.vatan.chapters.ch3.Chapter3StatHesapla;
import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.Chapter5Events;
import com.vatan.chapters.ch5.Chapter5StatHesapla;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.Olay;
import com.vatan.main.Vatan;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChapterLoadingTest {

    @Test
    void chapter3OlayListesiEksiksizYuklenir() {
        List<Olay<IndikatorlerCh3>> list = Vatan.chapter3OlaylariniOlustur();
        assertEquals(66, list.size(), "65 olay + Chapter3StatHesapla bekleniyor");
        for (int i = 0; i < list.size(); i++) {
            assertNotNull(list.get(i), "Chapter3 index " + i + " null olmamalı");
        }
        assertInstanceOf(Chapter3StatHesapla.class, list.get(list.size() - 1));
    }

    @Test
    void chapter5OlayListesiEksiksizYuklenir() {
        List<Olay<IndikatorlerCh5>> list = Vatan.chapter5OlaylariniOlustur();
        assertEquals(18, list.size(), "17 olay + Chapter5StatHesapla bekleniyor");
        for (int i = 0; i < list.size(); i++) {
            assertNotNull(list.get(i), "Chapter5 index " + i + " null olmamalı");
        }
        assertInstanceOf(Chapter5StatHesapla.class, list.get(list.size() - 1));
    }

    @Test
    void rastgeleOlaySiniflariHatasizOlusturulur() {
        for (int i = 0; i < Chapter3Events.Events.length; i++) {
            assertNotNull(new Chapter3Events(i).getMetin());
        }
        for (int i = 0; i < Chapter5Events.Events.length; i++) {
            assertNotNull(new Chapter5Events(i).getMetin());
        }
    }
}
