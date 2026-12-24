package com.vatan.save;

import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.Chapter5_01;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.KararKaydi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SaveManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void chapter3TamDurumRoundTripKayipOlmadanCalisir() {
        SaveManager manager = new SaveManager(tempDir);
        IndikatorlerCh3 ind = new IndikatorlerCh3();
        IndikatorlerCh3.baslangic(ind);
        ind.setSessizMod(true);
        ind.setOrduGucu(24);
        ind.setAskerMorali(21);
        ind.setOyunYolu("TURAN");
        ind.setTuran(true);
        ind.setMuhbirBasarisi(true);
        ind.setonBirinciSorudaSecilenSik(2);
        ind.setBolgePuan("Kafkas", 25);

        SaveData veri = new SaveData();
        veri.setChapterId("ch3");
        veri.setChapterTitle("Chapter 3: Enver Paşa");
        veri.setCurrentQuestionIndex(34);
        veri.setLastRandomEventIndex(3);
        veri.setKararGecmisi(List.of(new KararKaydi(1, "Talat Paşa:", 1, "İstanbul'a Dönüş", "TARIHSEL")));
        veri.setCh3State(SaveData.Ch3State.from(ind));

        manager.kaydet("slot1", veri);
        Optional<SaveData> yuklenenOpt = manager.yukle("slot1");
        assertTrue(yuklenenOpt.isPresent());

        SaveData yuklenen = yuklenenOpt.get();
        assertEquals("ch3", yuklenen.getChapterId());
        assertEquals(34, yuklenen.getCurrentQuestionIndex());
        assertEquals(3, yuklenen.getLastRandomEventIndex());
        assertEquals(1, yuklenen.getKararGecmisi().size());

        IndikatorlerCh3 geri = yuklenen.getCh3State().toIndikatorler();
        assertEquals(24, geri.getOrduGucu());
        assertEquals(21, geri.getAskerMorali());
        assertEquals("TURAN", geri.getOyunYolu());
        assertTrue(geri.isTuran());
        assertTrue(geri.isMuhbirBasarisi());
        assertEquals(2, geri.getonBirinciSorudaSecilenSik());
        assertEquals(25, geri.getBolgePuan("Kafkas"));
        assertEquals("UNLEYEN", geri.getEskiOyunYolu(), "Yükleme sonrası rota müziği yeniden başlatılmalı");
    }

    @Test
    void chapter5TamDurumRoundTripKayipOlmadanCalisir() {
        SaveManager manager = new SaveManager(tempDir);
        IndikatorlerCh5 ind = new IndikatorlerCh5();
        Chapter5_01.baslangic(ind);
        ind.setPkkGucu(7);
        ind.setTskGucu(18);
        ind.setBolgeHakimiyeti(36);
        ind.setUcuncuSorudaSecilenSik(2);

        SaveData veri = new SaveData();
        veri.setChapterId("ch5");
        veri.setChapterTitle("Chapter 5: Osman Pamukoğlu");
        veri.setCurrentQuestionIndex(9);
        veri.setLastRandomEventIndex(1);
        veri.setCh5State(SaveData.Ch5State.from(ind));

        manager.kaydet("slot2", veri);
        List<SaveManager.SlotOzeti> slotlar = manager.slotlariListele();
        assertEquals(1, slotlar.size());
        assertEquals("slot2", slotlar.get(0).slotAdi());

        IndikatorlerCh5 geri = manager.yukle("slot2").orElseThrow().getCh5State().toIndikatorler();
        assertEquals(7, geri.getPkkGucu());
        assertEquals(18, geri.getTskGucu());
        assertEquals(36, geri.getBolgeHakimiyeti());
        assertEquals(2, geri.getUcuncuSorudaSecilenSik());
    }

    @Test
    void bozukJsonDosyasiCokmedenBosDoner() throws IOException {
        SaveManager manager = new SaveManager(tempDir);
        Files.writeString(tempDir.resolve("bozuk.json"), "{ invalid json !!!", StandardCharsets.UTF_8);

        assertTrue(manager.yukle("bozuk").isEmpty());
        assertTrue(manager.slotlariListele().isEmpty());
        assertTrue(manager.sil("bozuk"));
    }
}
