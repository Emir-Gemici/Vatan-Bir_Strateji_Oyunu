package com.vatan.audit;

import com.vatan.engine.DelayedConsequence;
import com.vatan.engine.DialogueVariant;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioLoader;
import com.vatan.engine.ScenarioState;
import com.vatan.gameplay.AdvisorCouncil;
import com.vatan.gameplay.CausalityEntry;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * VATAN v5.0 — 9 Eksenli Gerçekçilik, Kronoloji, Anakronizm, Mesafe ve Nedensellik Regresyon Testleri.
 */
class RealismAndConsistencyAuditTest {

    private static final ScenarioLoader LOADER = new ScenarioLoader();
    private static final Pattern YEAR_PATTERN = Pattern.compile("\\b(1[4-9]\\d{2}|20\\d{2})\\b");
    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private static int firstYear(String historicalDate) {
        assertNotNull(historicalDate, "historicalDate null olamaz");
        Matcher m = YEAR_PATTERN.matcher(historicalDate);
        assertTrue(m.find(), "historicalDate içinde 4 haneli yıl bulunmalı: " + historicalDate);
        return Integer.parseInt(m.group(1));
    }

    @Test
    void jsonChaptersMaintainMonotonicChronology() {
        List<String> chapters = List.of(
                "scenarios/chapter1_mustafa.json",
                "scenarios/chapter2_abdulhamid.json",
                "scenarios/chapter4_karabekir.json"
        );
        for (String path : chapters) {
            ScenarioDefinition def = LOADER.loadFromResource(path);
            int prevYear = 0;
            String prevTitle = "";
            for (ScenarioEvent ev : def.getEvents()) {
                int y = firstYear(ev.getHistoricalDate());
                assertTrue(y >= prevYear,
                        path + " kronoloji geriye gitti: '" + prevTitle + "' (" + prevYear + ") -> '"
                                + ev.getTitle() + "' (" + y + ")");
                prevYear = y;
                prevTitle = ev.getTitle();
            }
        }
    }

    @Test
    void jsonChaptersContainNoEraAnachronisms() {
        ScenarioDefinition ch1 = LOADER.loadFromResource("scenarios/chapter1_mustafa.json");
        for (ScenarioEvent ev : ch1.getEvents()) {
            String full = (ev.getTitle() + " " + ev.getText()).toLowerCase(TR);
            // "Venedik Cumhuriyeti" 16. yüzyılda gerçektir; onu dışla
            String sanitized = full.replace("venedik cumhuriyeti", "");
            for (String banned : List.of("tbmm", "telgraf", "demiryolu", "helikopter", "nato", "petrol", "cumhuriyet", "tren", "radar")) {
                assertFalse(sanitized.contains(banned),
                        "Ch1 (1541–1553) anakronik terim '" + banned + "' içeriyor: " + ev.getId());
            }
            assertFalse(full.contains("lala mehmed bey"),
                    "Ch1'de tarihsel düzeltme sonrası 'Lala Mehmed Bey' bulunmamalı: " + ev.getId());
        }

        ScenarioDefinition ch2 = LOADER.loadFromResource("scenarios/chapter2_abdulhamid.json");
        for (ScenarioEvent ev : ch2.getEvents()) {
            String full = (ev.getTitle() + " " + ev.getText()).toLowerCase(TR);
            for (String banned : List.of("tbmm", "helikopter", "nato", "radar", "pkk", "istiklal mahkemesi")) {
                assertFalse(full.contains(banned),
                        "Ch2 (1876–1908) anakronik terim '" + banned + "' içeriyor: " + ev.getId());
            }
        }

        ScenarioDefinition ch4 = LOADER.loadFromResource("scenarios/chapter4_karabekir.json");
        for (ScenarioEvent ev : ch4.getEvents()) {
            String full = (ev.getTitle() + " " + ev.getText()).toLowerCase(TR);
            for (String banned : List.of("helikopter", "nato", "radar", "pkk", "avrupa birliği")) {
                assertFalse(full.contains(banned),
                        "Ch4 (1919–1921) anakronik terim '" + banned + "' içeriyor: " + ev.getId());
            }
        }
    }

    @Test
    void relationshipsDialogueVariantsAndDelayedEchoesAreConsistent() {
        for (String path : List.of(
                "scenarios/chapter1_mustafa.json",
                "scenarios/chapter2_abdulhamid.json",
                "scenarios/chapter4_karabekir.json"
        )) {
            ScenarioDefinition def = LOADER.loadFromResource(path);
            Map<String, Integer> initRel = def.getInitialRelationships();
            assertNotNull(initRel, path + " initialRelationships eksik");
            assertTrue(initRel.size() >= 3, path + " en az 3 karakter ilişkisi tanımlamalı");
            for (Map.Entry<String, Integer> e : initRel.entrySet()) {
                assertTrue(e.getValue() >= ScenarioState.MIN_TRUST && e.getValue() <= ScenarioState.MAX_TRUST,
                        path + " ilişki başlangıç değeri sınır dışı: " + e);
            }

            Set<String> allSetFlags = new HashSet<>();
            for (ScenarioEvent ev : def.getEvents()) {
                for (ScenarioChoice c : ev.getChoices()) {
                    if (c.getSetFlags() != null) allSetFlags.addAll(c.getSetFlags());
                    DelayedConsequence dc = c.getDelayedEffect();
                    if (dc != null) {
                        assertTrue(dc.getAfterTurns() >= 1 && dc.getAfterTurns() <= 8,
                                path + " gecikmeli yankı süresi mantıksız: " + dc.getId());
                        assertNotNull(dc.getTitle(), path + " gecikmeli yankı başlığı null: " + dc.getId());
                        if (dc.getSetFlags() != null) allSetFlags.addAll(dc.getSetFlags());
                    }
                }
            }

            for (ScenarioEvent ev : def.getEvents()) {
                if (ev.getDialogueVariants() == null) continue;
                for (DialogueVariant dv : ev.getDialogueVariants()) {
                    assertNotNull(dv.getExtraText(), path + " dialogueVariant extraText null: " + ev.getId());
                    if (dv.getRequiredRelationshipId() != null && !dv.getRequiredRelationshipId().isBlank()) {
                        assertTrue(initRel.containsKey(dv.getRequiredRelationshipId()),
                                path + " dialogueVariant tanımsız ilişki anahtarı: " + dv.getRequiredRelationshipId());
                    }
                    if (dv.getRequiredFlag() != null && !dv.getRequiredFlag().isBlank()) {
                        assertTrue(allSetFlags.contains(dv.getRequiredFlag()),
                                path + " dialogueVariant hiç atanmayan bayrağa bağlı: " + dv.getRequiredFlag());
                    }
                }
            }
        }
    }

    @Test
    void jsonAudioResourcesExistWhenDeclared() {
        org.junit.jupiter.api.Assumptions.assumeTrue(!com.vatan.core.MuzikKutusu.isCommercialCleanBuild(),
                "commercial-clean build excludes JSON voice MP3 assets");
        int declared = 0;
        int present = 0;
        for (String path : List.of(
                "scenarios/chapter1_mustafa.json",
                "scenarios/chapter2_abdulhamid.json",
                "scenarios/chapter4_karabekir.json"
        )) {
            ScenarioDefinition def = LOADER.loadFromResource(path);
            for (ScenarioEvent ev : def.getEvents()) {
                String audio = ev.getAudio();
                if (audio != null && !audio.isBlank()) {
                    String normalized = audio.startsWith("/") ? audio.substring(1) : audio;
                    assertTrue(normalized.startsWith("voice/") && normalized.endsWith(".mp3"),
                            path + " geçersiz ses yolu: " + audio);
                    declared++;
                    if (getClass().getClassLoader().getResource(normalized) != null) {
                        present++;
                    }
                }
            }
        }
        assertEquals(195, declared, "195 JSON olayı için geçerli voice/chX/*.mp3 yolu tanımlı olmalı");
        assertEquals(195, present, "195/195 JSON ses dosyası classpath üzerinde bulunmalı");
    }

    @Test
    void gazetteerHaversineDistancesAndTravelTimesAreRealistic() {
        HistoricalGazetteer.GeoPlace ist = HistoricalGazetteer.find(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Istanbul");
        HistoricalGazetteer.GeoPlace amasya = HistoricalGazetteer.find(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Amasya");
        HistoricalGazetteer.GeoPlace ank = HistoricalGazetteer.find(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Ankara");
        HistoricalGazetteer.GeoPlace erz = HistoricalGazetteer.find(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Erzurum");
        HistoricalGazetteer.GeoPlace kars = HistoricalGazetteer.find(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Kars");
        HistoricalGazetteer.GeoPlace hak = HistoricalGazetteer.find(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, "Hakkari");
        HistoricalGazetteer.GeoPlace bal = HistoricalGazetteer.find(WarMapLayout.MapProfile.HAKKARI_MOUNTAINS, "Balkaya");

        assertNotNull(ist);
        assertNotNull(amasya);
        assertNotNull(ank);
        assertNotNull(erz);
        assertNotNull(kars);
        assertNotNull(hak);
        assertNotNull(bal);

        double istAmasya = HistoricalGazetteer.distanceKm(ist, amasya);
        double istAnk = HistoricalGazetteer.distanceKm(ist, ank);
        double erzKars = HistoricalGazetteer.distanceKm(erz, kars);
        double hakBal = HistoricalGazetteer.distanceKm(hak, bal);

        assertTrue(istAmasya > 540 && istAmasya < 620, "İstanbul–Amasya ~575 km olmalı: " + istAmasya);
        assertTrue(istAnk > 320 && istAnk < 380, "İstanbul–Ankara ~350 km olmalı: " + istAnk);
        assertTrue(erzKars > 155 && erzKars < 195, "Erzurum–Kars ~172 km olmalı: " + erzKars);
        assertTrue(hakBal > 50 && hakBal < 85, "Hakkari–Balkaya ~65 km olmalı: " + hakBal);

        assertTrue(HistoricalGazetteer.formatPeriodTravelTime("ch1", istAmasya).contains("gün"));
        assertTrue(HistoricalGazetteer.formatPeriodTravelTime("ch5", hakBal).contains("dk"));
        assertEquals("Karargâh İçi", HistoricalGazetteer.formatPeriodTravelTime("ch3", 0.0));
    }

    @Test
    void advisorCouncilUsesTurnAwareTitlesAndMatchesMabeynRole() {
        HudSnapshot ch2EarlySnap = new HudSnapshot(
                "ch2", "Sultan II. Abdülhamid", "1876–1908", "TARIHSEL", 1, 15,
                EraTheme.forChapter("ch2"), WarMapLayout.MapProfile.OTTOMAN_GRAND, "Istanbul", 0.35, List.of(), Map.of());
        List<AdvisorCouncil.AdvisorOpinion> ch2Early = AdvisorCouncil.consult(
                ch2EarlySnap, "1876 Cülus", new String[]{"İlan et", "Ertele"}, List.of(), Map.of(), Set.of());
        assertTrue(ch2Early.stream().anyMatch(a -> a.name().contains("Mehmed Said") && a.role().contains("Mâbeyn Başkâtibi")),
                "Tur 1'de Mehmed Said Paşa 'Mâbeyn Başkâtibi' olarak görünmeli");

        HudSnapshot ch2MidSnap = new HudSnapshot(
                "ch2", "Sultan II. Abdülhamid", "1876–1908", "TARIHSEL", 5, 15,
                EraTheme.forChapter("ch2"), WarMapLayout.MapProfile.OTTOMAN_GRAND, "Istanbul", 0.45, List.of(), Map.of());
        List<AdvisorCouncil.AdvisorOpinion> ch2Mid = AdvisorCouncil.consult(
                ch2MidSnap, "Düyun-ı Umumiye", new String[]{"Kabul et", "Diren"}, List.of(), Map.of(), Set.of());
        assertTrue(ch2Mid.stream().anyMatch(a -> a.name().contains("Mehmed Said") && a.role().contains("Sadrazam")),
                "Tur 5'te Mehmed Said Paşa 'Sadrazam' olarak görünmeli");

        HudSnapshot ch2LateSnap = new HudSnapshot(
                "ch2", "Sultan II. Abdülhamid", "1876–1908", "TARIHSEL", 9, 15,
                EraTheme.forChapter("ch2"), WarMapLayout.MapProfile.OTTOMAN_GRAND, "Selanik", 0.55, List.of(), Map.of());
        List<AdvisorCouncil.AdvisorOpinion> ch2Late = AdvisorCouncil.consult(
                ch2LateSnap, "Dömeke", new String[]{"Taarruz", "Diplomatik çözüm"}, List.of(), Map.of("Mâbeyn Kitâbeti", 60), Set.of());
        assertTrue(ch2Late.stream().anyMatch(a -> a.name().contains("Tahsin") && a.advice().contains("Size duyduğu güven tam")),
                "Tur 9'da 'Mâbeyn Kitâbeti' ilişkisi Tahsin Paşa ile eşleşmeli");
    }

    @Test
    void causalityEntryAndDivergenceStateRoundTripCleanly() {
        CausalityEntry entry = new CausalityEntry(
                4, "Rüstem Paşa'nın Sadrazamlığı", "28 Kasım 1544",
                "Yeniçeri Ocağı, Sultan Süleyman", "Mektup gönderildi", "Tur 7'de yankılandı");
        String line = entry.formatLine();
        assertTrue(line.contains("Tur 4"));
        assertTrue(line.contains("Kısa Vade"));
        assertTrue(line.contains("Uzun Vade Yankısı"));

        ScenarioState st = new ScenarioState();
        st.markDivergence(13, "Nahçıvan'da tarihsel akıştan ayrılış.");
        ScenarioState copy = st.copy();
        assertEquals(13, copy.getDivergenceTurn());
        assertEquals("Nahçıvan'da tarihsel akıştan ayrılış.", copy.getDivergenceNote());
    }
}
