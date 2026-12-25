package com.vatan.audit;

import com.vatan.core.HileKonsolu;
import com.vatan.core.MuzikKutusu;
import com.vatan.engine.*;
import com.vatan.gameplay.AdvisorCouncil;
import com.vatan.gameplay.CommandActionEngine;
import com.vatan.quiz.HistoricalQuizBank;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.RegionFocusDetector;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioInputStream;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tarihsel doğruluk, coğrafyasal dijital ikiz, seslendirme bütünlüğü ve oyun mantığı
 * regresyonlarını her Maven testinde otomatik doğrulayan denetçi test paketi.
 */
class HistoricalGeoLogicAuditTest {
    private static final Set<String> VALID_POSTURES = Set.of(
            "DIPLOMASI", "ASKERI", "ISTIHBARAT", "ADALET", "EKONOMI"
    );

    @Test
    void tumYeniBolumOlaylariSifirOluBayrakTarihselUyumVeKonusmaciCesitliligiIcerir() {
        for (String chId : List.of("ch1", "ch2", "ch4")) {
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            assertEquals(65, def.getEvents().size(), chId + " 65 olay olmalı");

            Set<String> writtenFlags = new HashSet<>();
            Set<String> readFlags = new HashSet<>();
            Set<String> speakers = new HashSet<>();
            String prevSpeaker = null;
            int historicalEvents = 0;

            WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(chId);
            for (ScenarioEvent ev : def.getEvents()) {
                assertNotNull(ev.getHistoricalDate(), chId + "/" + ev.getId() + " historicalDate eksik");
                assertFalse(ev.getHistoricalDate().isBlank());
                assertNotNull(ev.getHistoricalNote(), chId + "/" + ev.getId() + " historicalNote eksik");
                assertFalse(ev.getHistoricalNote().isBlank());
                assertNotNull(ev.getSpeaker(), chId + "/" + ev.getId() + " speaker eksik");
                assertNotEquals(prevSpeaker, ev.getSpeaker(), chId + " ardışık aynı speaker: " + ev.getSpeaker());
                prevSpeaker = ev.getSpeaker();
                speakers.add(ev.getSpeaker());

                if (ev.getFocusRegion() != null) {
                    assertNotNull(HistoricalGazetteer.find(profile, ev.getFocusRegion()),
                            chId + " geçersiz focusRegion: " + ev.getFocusRegion());
                }

                collectReadFlags(ev.getCondition(), readFlags);
                if (ev.getDialogueVariants() != null) {
                    for (var dv : ev.getDialogueVariants()) {
                        if (dv.getRequiredFlag() != null && !dv.getRequiredFlag().isBlank()) {
                            readFlags.add(dv.getRequiredFlag());
                        }
                    }
                }
                boolean hasHist = false;
                for (ScenarioChoice c : ev.getChoices()) {
                    assertNotNull(c.getPosture(), chId + "/" + ev.getId() + " posture eksik");
                    assertTrue(VALID_POSTURES.contains(c.getPosture().toUpperCase(Locale.ROOT)),
                            chId + " geçersiz posture: " + c.getPosture());
                    if (c.isHistoricalChoice()) hasHist = true;
                    if (c.getSetFlags() != null) writtenFlags.addAll(c.getSetFlags());
                    collectReadFlags(c.getCondition(), readFlags);
                }
                if (hasHist) historicalEvents++;
            }
            for (ScenarioEnding end : def.getEndings()) {
                collectReadFlags(end.getCondition(), readFlags);
            }

            assertTrue(speakers.size() >= 50, chId + " en az 50 benzersiz speaker içermeli: " + speakers.size());
            assertTrue(historicalEvents >= 48, chId + " en az 48 olayda historicalChoice olmalı: " + historicalEvents);
            Set<String> deadFlags = new TreeSet<>(writtenFlags);
            deadFlags.removeAll(readFlags);
            assertTrue(deadFlags.isEmpty(), chId + " ölü bayraklar bulundu: " + deadFlags);
        }
    }

    @Test
    void tumYeniBolumSeslendirmeleriMevcutVeMp3DecodeEdilebilir() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(!MuzikKutusu.isCommercialCleanBuild(),
                "commercial-clean build excludes voice MP3 assets");
        Class<?> readerClass = Class.forName("javazoom.spi.mpeg.sampled.file.MpegAudioFileReader");
        Object reader = readerClass.getDeclaredConstructor().newInstance();
        Method getStream = readerClass.getMethod("getAudioInputStream", InputStream.class);

        int declared = 0;
        int decoded = 0;
        for (String chId : List.of("ch1", "ch2", "ch4")) {
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            for (ScenarioEvent ev : def.getEvents()) {
                String audio = ev.getAudio();
                assertNotNull(audio, chId + "/" + ev.getId() + " audio alanı eksik");
                assertFalse(audio.isBlank(), chId + "/" + ev.getId() + " audio alanı boş");
                assertTrue(audio.startsWith("voice/" + chId + "/") && audio.endsWith(".mp3"),
                        chId + "/" + ev.getId() + " beklenmeyen audio yolu: " + audio);
                declared++;
                if (!MuzikKutusu.kaynakVarMi(audio)) {
                    continue;
                }
                String path = audio.startsWith("/") ? audio : "/" + audio;
                try (InputStream raw = getClass().getResourceAsStream(path);
                     BufferedInputStream bis = new BufferedInputStream(Objects.requireNonNull(raw));
                     AudioInputStream ais = (AudioInputStream) getStream.invoke(reader, bis)) {
                    assertNotNull(ais.getFormat(), "MP3 format okunamadı: " + audio);
                    assertTrue(ais.getFormat().getSampleRate() >= 22050, "Düşük örnekleme hızı: " + audio);
                }
                decoded++;
            }
        }
        assertEquals(195, declared, "195 bölüm olayı için geçerli voice/chX/*.mp3 yolu tanımlı olmalı");
        assertEquals(195, decoded, "195/195 bölüm seslendirmesi mevcut ve MP3 decode edilebilir olmalı");
    }

    @Test
    void regionFocusDetectorTurkceKelimeSinirlariniKorur() {
        assertNull(RegionFocusDetector.detect("Karar", "İtilaf bize karşı cephe aldı.", null, WarMapLayout.MapProfile.OTTOMAN_GRAND));
        assertNull(RegionFocusDetector.detect("Karar", "Tüm zorluklara karşın direndik.", null, WarMapLayout.MapProfile.OTTOMAN_GRAND));
        assertNull(RegionFocusDetector.detect("Karar", "Bu işi bırak artık.", null, WarMapLayout.MapProfile.OTTOMAN_GRAND));
        assertEquals("Kars", RegionFocusDetector.detect("Zafer", "15. Kolordu Kars'a girdi.", null, WarMapLayout.MapProfile.OTTOMAN_GRAND));
        assertEquals("Canakkale", RegionFocusDetector.detect("Cephe", "Çanakkale Boğazı savunuluyor.", null, WarMapLayout.MapProfile.OTTOMAN_GRAND));
        assertEquals("Suriye", RegionFocusDetector.detect("Mesele", "Kudüs ve Filistin hattı.", null, WarMapLayout.MapProfile.OTTOMAN_GRAND));
        assertEquals("Cilo", RegionFocusDetector.detect("Operasyon", "Cilo sınır hattı tarandı.", null, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS));
        assertEquals("KuzeyIrak", RegionFocusDetector.detect("Operasyon", "Sınır ötesi hareketlilik.", null, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS));
    }

    @Test
    void advisorCouncilAnakronizmIcermez() {
        var ch1 = AdvisorCouncil.consult(dummySnap("ch1", 1), "Nakil", new String[]{"a", "b"});
        assertTrue(ch1.stream().anyMatch(a -> a.name().contains("Lala Cafer Paşa")));
        assertFalse(ch1.stream().anyMatch(a -> a.name().contains("Lala Mehmed")));

        var ch2Late = AdvisorCouncil.consult(dummySnap("ch2", 12), "Herzl", new String[]{"a", "b"});
        assertFalse(ch2Late.stream().anyMatch(a -> a.name().contains("Gazi Osman Paşa")), "1900 sonrası Gazi Osman Paşa olmamalı");
        assertTrue(ch2Late.stream().anyMatch(a -> a.name().contains("Mehmed Rıza Paşa")));

        var ch3Late = AdvisorCouncil.consult(dummySnap("ch3", 55), "Pamir", new String[]{"a", "b"});
        assertFalse(ch3Late.stream().anyMatch(a -> a.name().contains("Talat Paşa")));
        assertFalse(ch3Late.stream().anyMatch(a -> a.name().contains("Cemal Paşa")));
    }

    @Test
    void quizGazetteerLocaleVeEmirMotoruRegresyonlariTemizdir() {
        // Quiz 1916 & Ağrı Dağı
        var musQ = HistoricalQuizBank.allQuestions().stream()
                .filter(q -> q.question().contains("Muş ve Bitlis"))
                .findFirst().orElseThrow();
        assertTrue(musQ.eraLabel().contains("1916"));
        var agriQ = HistoricalQuizBank.allQuestions().stream()
                .filter(q -> q.question().contains("Ağrı Dağı"))
                .findFirst().orElseThrow();
        assertFalse(agriQ.explanation().contains("Avrupa-Yakın Doğu"));

        // Türkçe locale güvenliği
        Locale prev = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals("TARIHSEL", HileKonsolu.normalizeRoute("tarihsel"));
            assertEquals("CUMHURIYET", HileKonsolu.normalizeRoute("cumhuriyet"));
        } finally {
            Locale.setDefault(prev);
        }

        // Balkaya & Irak != Bagdat & tek Payitaht
        var balkaya = HistoricalGazetteer.find(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, "Balkaya");
        assertEquals(2487, balkaya.elevationMeters());
        var irak = HistoricalGazetteer.find(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Irak");
        var bagdat = HistoricalGazetteer.find(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Bagdat");
        assertTrue(Math.hypot(irak.lon() - bagdat.lon(), irak.lat() - bagdat.lat()) > 1.0);
        assertEquals("Istanbul", WarMapLayout.capitalFor("ch1"));
        assertEquals("Istanbul", WarMapLayout.capitalFor("ch4"));
        assertEquals("Ankara", WarMapLayout.capitalFor("ch5"));

        // CommandActionEngine: Ch2 PUBLIC_RELIEF hazineyi artırmaz (sınırlı fırsat maliyeti -1 uygular) & sınır değerde puan yakmaz
        ScenarioDefinition ch2 = ScenarioRegistry.load("ch2");
        ScenarioState st = ScenarioState.baslat(ch2);
        int hazineBefore = st.getStat("hazineDurumu");
        var rel = CommandActionEngine.applyToScenario(CommandActionEngine.ActionType.PUBLIC_RELIEF, ch2, st, "Istanbul");
        assertTrue(rel.applied());
        int hazineAfter = st.getStat("hazineDurumu");
        assertTrue(hazineAfter <= hazineBefore, "İaşe dağıtımı hazineyi artırmamalı");
        assertEquals(1, hazineBefore - hazineAfter, "İaşe dağıtımı sınırlı -1 hazine/ikmal fırsat maliyeti uygulamalı");

        st.getRegions().put("Istanbul", ScenarioState.MAX_REGION);
        var wasted = CommandActionEngine.applyToScenario(CommandActionEngine.ActionType.FORTIFY_REGION, ch2, st, "Istanbul");
        assertFalse(wasted.applied(), "25/25 dolu bölgede Emir Puanı harcanmamalı");
    }

    private void collectReadFlags(ScenarioCondition c, Set<String> out) {
        if (c == null) return;
        if (c.getRequiredFlags() != null) out.addAll(c.getRequiredFlags());
        if (c.getForbiddenFlags() != null) out.addAll(c.getForbiddenFlags());
    }

    private HudSnapshot dummySnap(String chId, int turn) {
        return new HudSnapshot(chId, chId, "era", "ROUTE", turn, 15,
                com.vatan.ui.model.EraTheme.forChapter(chId), WarMapLayout.profileForChapter(chId),
                null, 0.3, List.of(), Map.of());
    }
}
