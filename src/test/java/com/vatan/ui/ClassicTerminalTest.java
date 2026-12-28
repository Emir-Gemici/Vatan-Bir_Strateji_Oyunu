package com.vatan.ui;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClassicTerminalTest {
    @Test void rendersClassicReportsAndKeepsGameValues() {
        assertEquals("\033[32m\n*** THE TRIPOLI FRONT CLOSES ***\n\033[0m",
                ClassicTerminal.english("ch3", "\033[32m\n*** TRABLUSGARP CEPHESİ KAPANDI ***\n\033[0m"));
        assertEquals("Officer support decreased by 1...\r\nControl of Tripoli decreased by 5! (0/25)",
                ClassicTerminal.english("ch3", "Subay Desteği 1 düştü...\r\nTrablusgarp Hakimiyeti 5 azaldı! (0/25)"));
        assertEquals("Control of Gallipoli (Canakkale) decreased by 5! (10/25)",
                ClassicTerminal.english("ch3", "Canakkale Hakimiyeti 5 azaldı! (10/25)"));
        assertEquals("Control of Gallipoli (Canakkale): 10/25",
                ClassicTerminal.english("ch3", "Canakkale HAKİMİYETİ: 10/25"));
        assertEquals("Ankara support increased by 1...", ClassicTerminal.english("ch5","Ankara Desteği 1 arttı..."));
        assertEquals("Regional control increased by 10...", ClassicTerminal.english("ch5","Bölge Hakimiyeti 10 arttı..."));
        assertEquals("(Press Enter to continue...)", ClassicTerminal.english("ch3","(Olayları geçmek için Enter'a basın...)"));
        assertEquals("Route — Partition", ClassicTerminal.english("ch3","Oyun Yolu: PARCALANMA"));
        assertEquals("Republic score: 1250", ClassicTerminal.english("ch3", "Cumhuriyet Skoru: 1250"));
        assertTrue(ClassicTerminal.english("ch3", ">> Alman orduları Lüksemburg ve Belçika'yı işgal etti.").contains("Belgium"));
        assertTrue(ClassicTerminal.english("ch5", "*** SONUÇ: YALNIZ KURT - DESTEKSİZ MÜCADELE ***").contains("LONE WOLF"));
        assertEquals("unknown $5\\suffix", ClassicTerminal.english("ch3","unknown $5\\suffix"));
    }

    @Test void preservesTurkishOutputAndRestoresStream() {
        String original = UiI18n.getLanguage();
        PrintStream old = System.out;
        var bytes = new ByteArrayOutputStream();
        try {
            PrintStream capture = new PrintStream(bytes,true,StandardCharsets.UTF_8);
            System.setOut(capture);
            UiI18n.setLanguage("tr");
            assertSame(capture, ClassicTerminal.install("ch5"));
            assertSame(capture, System.out);
            System.out.print("Muhbirimiz kurtuldu...");
            UiI18n.setLanguage("en");
            PrintStream restore = ClassicTerminal.install("ch5");
            try {
                System.out.println("Muhbirimiz kurtuldu...");
            } finally {
                System.setOut(restore);
            }
            assertSame(capture, System.out);
            assertEquals("Muhbirimiz kurtuldu...Our informant survived..." + System.lineSeparator(),
                    bytes.toString(StandardCharsets.UTF_8));
        } finally {
            System.setOut(old);
            UiI18n.setLanguage(original);
        }
    }
}
