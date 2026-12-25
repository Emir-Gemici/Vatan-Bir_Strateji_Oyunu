package com.vatan.ui;

import com.vatan.chapters.ch3.Chapter3Events;
import com.vatan.chapters.ch5.Chapter5Events;
import com.vatan.ui.model.ClassicRandomEventFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClassicRandomEventFormatterTest {

    @Test
    void formatsAllCh3RandomEventsWithoutTerminalNoise() {
        String[] outputs = {
                "---------------------------------------------\n!!!Planda olmayan bir durum oluştu!!!\nOlayı görüntülemek için Enter'a basın...\nAsker Morali 1 arttı...",
                "Suriye'da büyük bir isyan çıktı!\nSuriye Hakimiyeti 5 azaldı! (20/25)\nİkmal Durumu 1 azaldı...",
                "Kafkas'dan bir grup erkek orduya katılmak istiyor ve taşımacılık faaliyetlerinde de kadınlar hayvanlarıyla yardım etmek istiyor...\nKafkas Hakimiyeti 5 arttı! (25/25)\nOrdu Gücü 1 arttı...\nİkmal Durumu 3 arttı...",
                "Rütbeli askerler arasında siyasi ve diplomatik sebeplerden kavga çıktı...\nSubay Desteği 1 düştü...\nOrdu Gücü 1 düştü...\nAsker Morali 1 düştü...",
                "Naciye Sultan'dan size mektup geldi siz mutluysanız biz de mutluyuz paşam...\nAsker Morali 2 arttı...\nPadişah Desteği 2 arttı...",
                "Hilal-i Ahmer Cemiyeti'nin seyyar sahra hastanesi ve ilaç kervanı cephe gerisine ulaştı; yaralı neferlerin bakımı hızlandı.\nAsker Morali 1 arttı...\nİkmal Durumu 1 iyileşti...",
                "Payitaht basınındaki imalı sütun yazıları ve İttihat kulislerindeki homurtular başkentte huzursuzluk yarattı.\nHalk Desteği 1 düştü...\nSubay Desteği 1 düştü...",
                "Alman askerî ataşesi demiryolu sevkiyatı ve topçu mühimmatı için ek protokol bildirdi.\nİttifak İlişkisi 1 iyileşti...\nİkmal Durumu 1 iyileşti...",
                "Anadolu-Bağdat demiryolu hattındaki menfez onarımı nedeniyle cephe sevkiyatında kısa süreli aksama yaşandı.\nİkmal Durumu 1 kötüleşti...",
                "Harbiye Şifre Kalemi, hasım karargâhların telgraf şifresini çözdü; cephe komutanları önceden uyarıldı.\nOrdu Gücü 1 arttı...\nSubay Desteği 1 arttı..."
        };
        boolean[] expectedPositive = {true, false, true, false, true, true, false, true, false, true};
        assertEquals(10, Chapter3Events.Events.length, "Ch3 should expose 10 field dispatches");
        for (int i = 0; i < Chapter3Events.Events.length; i++) {
            Chapter3Events ev = new Chapter3Events(i);
            var f = ClassicRandomEventFormatter.format("ch3", ev.getMetin(), outputs[i], false);
            assertFalse(f.headline().isBlank(), "headline blank for idx=" + i);
            assertFalse(f.headline().contains("***"), "raw asterisks leaked: " + f.headline());
            assertFalse(f.speaker().toLowerCase(java.util.Locale.ROOT).contains("yeni olay"), "Yeni Olay parsed as speaker");
            assertFalse(f.body().contains("Planda olmayan"), "terminal prompt leaked");
            assertFalse(f.body().contains("Enter'a basın"), "enter prompt leaked");
            assertFalse(f.body().contains("Yeni Olay!"), "Yeni Olay prefix leaked");
            assertFalse(f.effects().isEmpty(), "expected effect badges for idx=" + i);
            assertEquals(expectedPositive[i], f.positiveTone(), "tone mismatch for idx=" + i);

            var fEn = ClassicRandomEventFormatter.format("ch3", ev.getMetin(), outputs[i], true);
            assertFalse(fEn.headline().isBlank(), "EN headline blank for idx=" + i);
            assertFalse(fEn.headline().contains("***"), "EN raw asterisks leaked: " + fEn.headline());
            assertEquals(expectedPositive[i], fEn.positiveTone(), "EN tone mismatch for idx=" + i);
            assertNotEquals(f.headline(), fEn.headline(), "EN headline should be translated for idx=" + i);
        }

        var disaster = ClassicRandomEventFormatter.format("ch3", new Chapter3Events(1).getMetin(), outputs[1], false);
        assertEquals("FACİA OLDU", disaster.headline());
        assertTrue(disaster.body().contains("Suriye'da büyük bir isyan çıktı!"));
        assertEquals(2, disaster.effects().size());

        var disasterEn = ClassicRandomEventFormatter.format("ch3", new Chapter3Events(1).getMetin(), outputs[1], true);
        assertEquals("Sudden Disaster", disasterEn.headline());
    }

    @Test
    void formatsAllCh5RandomEventsAndStripsStatusDumpTable() {
        String dump = """
                --------------------------------------------------
                TSK Gücü: 10    | Asker Morali: 12   | Pkk Gücü: 8
                Halk Desteği: 9 | Ankara Desteği: 11 | Kurmay Desteği: 10
                Bölge Hakimiyeti: 25/50
                --------------------------------------------------
                """;
        String[] outputs = {
                dump + "Tsk Gücü 1 arttı...\nHalk Desteği 1 arttı...",
                dump + "Pkk Gücü 1 arttı...\nTsk Gücü 1 düştü...",
                dump + "Pkk Gücü 2 arttı...",
                dump + "Halk Desteği 1 düştü...\nPkk Gücü 1 arttı...\nTsk Gücü 1 düştü...",
                dump + "Asker Morali 1 arttı...\nPkk Gücü 2 azaldı..."
        };
        boolean[] expectedPositive = {true, false, false, false, true};
        String[] expectedSpeakers = {
                "", "", "İstihbaratçı Teğmen", "Kurmay Yüzbaşı", "Genelkurmay Başkanı Doğan Güreş"
        };
        for (int i = 0; i < Chapter5Events.Events.length; i++) {
            Chapter5Events ev = new Chapter5Events(i);
            var f = ClassicRandomEventFormatter.format("ch5", ev.getMetin(), outputs[i], false);
            assertEquals(expectedSpeakers[i], f.speaker(), "speaker mismatch for ch5 idx=" + i);
            assertFalse(f.body().contains("Yeni Olay!"), "Yeni Olay leaked for ch5 idx=" + i);
            assertFalse(f.body().contains("TSK Gücü:"), "status table leaked for ch5 idx=" + i);
            assertFalse(f.body().contains("Bölge Hakimiyeti: 25/50"), "region summary leaked for ch5 idx=" + i);
            assertFalse(f.body().contains("--------"), "dashed divider leaked for ch5 idx=" + i);
            assertFalse(f.effects().isEmpty(), "expected effect badges for ch5 idx=" + i);
            assertEquals(expectedPositive[i], f.positiveTone(), "tone mismatch for ch5 idx=" + i);
        }
    }

    @Test
    void cleansDispatchOutputAndKeepsWwiBullets() {
        String raw = "\u001B[35m!!! DÜNYA SAVAŞI BAŞLADI - CEPHELERDEN SON DAKİKA RAPORLARI !!!\u001B[0m\n"
                + "--------------------------------------------------------------------------\n"
                + ">> Alman orduları Lüksemburg ve Belçika'yı işgal etti.\n"
                + ">> Doğu Cephesi: Ruslar Doğu Prusya'da durduruldu (Tannenberg).\n"
                + "(Olayları geçmek için Enter'a basın...)\n";
        String cleaned = ClassicRandomEventFormatter.cleanDispatchOutput(raw);
        assertFalse(cleaned.contains("\u001B["));
        assertFalse(cleaned.contains("------"));
        assertFalse(cleaned.contains("Enter'a basın"));
        assertTrue(cleaned.contains("Alman orduları Lüksemburg"));
        assertTrue(cleaned.contains("Tannenberg"));
    }

    @Test
    void detectsTerminalContinueNoiseAccurately() {
        assertTrue(ClassicRandomEventFormatter.isTerminalContinueNoise(null));
        assertTrue(ClassicRandomEventFormatter.isTerminalContinueNoise("   "));
        assertTrue(ClassicRandomEventFormatter.isTerminalContinueNoise(
                "---------------------------------------------\n!!!Planda olmayan bir durum oluştu!!!\nOlayı görüntülemek için Enter'a basın...\n"));
        assertTrue(ClassicRandomEventFormatter.isTerminalContinueNoise("\n(Olayları geçmek için Enter'a basın...)"));
        assertFalse(ClassicRandomEventFormatter.isTerminalContinueNoise("Payitahttan yeni telgraf ulaştı."));
    }
}
