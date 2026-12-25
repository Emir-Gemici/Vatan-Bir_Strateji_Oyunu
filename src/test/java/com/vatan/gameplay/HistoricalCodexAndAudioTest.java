package com.vatan.gameplay;

import com.vatan.core.MuzikKutusu;
import com.vatan.core.OriginalAmbientAudio;
import com.vatan.profile.ProfileManager;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.TerrainMeshBuilder;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tarihî Arşiv (Codex), telifsiz prosedürel atmosfer müziği ve çoklu bölüm arazi döngüsü testleri.
 */
class HistoricalCodexAndAudioTest {

    @Test
    void codexContainsTwentyFiveUniqueVerifiedEntriesFivePerChapter() {
        List<HistoricalCodex.CodexEntry> all = HistoricalCodex.all();
        assertEquals(25, all.size(), "Codex tam 25 madde içermeli");

        Set<String> ids = new HashSet<>();
        for (String ch : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            List<HistoricalCodex.CodexEntry> list = HistoricalCodex.forChapter(ch);
            assertEquals(5, list.size(), ch + " tam 5 Codex maddesi içermeli");
            int prevTurn = 0;
            for (HistoricalCodex.CodexEntry e : list) {
                assertTrue(ids.add(e.id()), "Yinelenen Codex ID: " + e.id());
                assertFalse(e.title().isBlank(), "Başlık boş olamaz: " + e.id());
                assertFalse(e.period().isBlank(), "Dönem boş olamaz: " + e.id());
                assertFalse(e.summary().isBlank(), "Özet boş olamaz: " + e.id());
                assertFalse(e.primarySource().isBlank(), "Kaynak boş olamaz: " + e.id());
                assertTrue(e.unlockTurn() >= prevTurn, ch + " unlockTurn tekdüze artmalı: " + e.id());
                prevTurn = e.unlockTurn();
                assertSame(e, HistoricalCodex.findById(e.id()));
            }
            assertFalse(HistoricalCodex.unlockableFor(ch, 1).isEmpty(), ch + " için başlangıç belgesi bulunmalı");
        }
    }

    @Test
    void codexEntriesContainNoEraAnachronisms() {
        Locale tr = Locale.forLanguageTag("tr-TR");
        for (HistoricalCodex.CodexEntry e : HistoricalCodex.forChapter("ch1")) {
            String txt = (e.title() + " " + e.summary()).toLowerCase(tr);
            for (String banned : List.of("tbmm", "telgraf", "demiryolu", "helikopter", "radar", "nato", "pkk")) {
                assertFalse(txt.contains(banned), "Ch1 Codex anakronik terim '" + banned + "' içeriyor: " + e.id());
            }
        }
        for (HistoricalCodex.CodexEntry e : HistoricalCodex.forChapter("ch2")) {
            String txt = (e.title() + " " + e.summary()).toLowerCase(tr);
            for (String banned : List.of("tbmm", "helikopter", "radar", "nato", "pkk")) {
                assertFalse(txt.contains(banned), "Ch2 Codex anakronik terim '" + banned + "' içeriyor: " + e.id());
            }
        }
        for (HistoricalCodex.CodexEntry e : HistoricalCodex.forChapter("ch4")) {
            String txt = (e.title() + " " + e.summary()).toLowerCase(tr);
            for (String banned : List.of("helikopter", "radar", "nato", "pkk")) {
                assertFalse(txt.contains(banned), "Ch4 Codex anakronik terim '" + banned + "' içeriyor: " + e.id());
            }
        }
    }

    @Test
    void profileManagerPersistsCodexAndCleanAudioBackwardCompatibly(@TempDir Path tmp) throws Exception {
        Path legacyFile = tmp.resolve("legacy_profile.json");
        Files.writeString(legacyFile, "{\"completedChapters\":[\"ch1\"],\"language\":\"tr\"}");

        ProfileManager pm = new ProfileManager(legacyFile);
        assertFalse(pm.isCleanAudioOnly(), "Eski profilde cleanAudioOnly varsayılan false olmalı");
        assertTrue(pm.getUnlockedCodexIds().isEmpty());

        assertTrue(pm.unlockCodex("ch1_01"));
        assertFalse(pm.unlockCodex("ch1_01"), "Aynı belge iki kez eklenmemeli");
        assertTrue(pm.unlockCodex("ch4_02"));
        pm.setCleanAudioOnly(true);

        ProfileManager reloaded = new ProfileManager(legacyFile);
        assertTrue(reloaded.isCleanAudioOnly());
        assertTrue(reloaded.isCodexUnlocked("ch1_01"));
        assertTrue(reloaded.isCodexUnlocked("ch4_02"));
        assertEquals(2, reloaded.getUnlockedCodexIds().size());
    }

    @Test
    void originalAmbientAudioSynthesizesBoundedDistinctWaveformsForAllEras() {
        List<String> eras = List.of("ch1", "ch2", "ch3", "ch4", "ch5");
        double[] sigSignatures = new double[eras.size()];
        for (int e = 0; e < eras.size(); e++) {
            String era = eras.get(e);
            double sumSq = 0.0;
            double weighted = 0.0;
            for (int i = 0; i < 400; i++) {
                double t = i * 0.005;
                double s = OriginalAmbientAudio.synthesizeSample(era, t);
                assertTrue(Double.isFinite(s), era + " sonsuz/NaN örnek üretti");
                assertTrue(s >= -1.0 && s <= 1.0, era + " örnek [-1,1] dışına taştı: " + s);
                sumSq += s * s;
                weighted += s * Math.cos(i * 0.13);
            }
            double rms = Math.sqrt(sumSq / 400.0);
            assertTrue(rms > 0.05, era + " sessiz veya aşırı düşük sinyal üretti: rms=" + rms);
            sigSignatures[e] = weighted;
        }
        for (int i = 0; i < sigSignatures.length; i++) {
            for (int j = i + 1; j < sigSignatures.length; j++) {
                assertNotEquals(sigSignatures[i], sigSignatures[j], 1e-4,
                        eras.get(i) + " ve " + eras.get(j) + " aynı dalga formunu üretmemeli");
            }
        }
    }

    @Test
    void cleanAudioOnlyToggleRestoresCleanly() {
        if (MuzikKutusu.isCommercialCleanBuild()) {
            MuzikKutusu.setCleanAudioOnly(false);
            assertTrue(MuzikKutusu.isCleanAudioOnly());
            return;
        }
        boolean prev = MuzikKutusu.isCleanAudioOnly();
        try {
            MuzikKutusu.setCleanAudioOnly(true);
            assertTrue(MuzikKutusu.isCleanAudioOnly());
            MuzikKutusu.setCleanAudioOnly(false);
            assertFalse(MuzikKutusu.isCleanAudioOnly());
        } finally {
            MuzikKutusu.setCleanAudioOnly(prev);
        }
    }

    @Test
    void codexUnlockableForRespectsTurnBoundariesAndNullSafety() {
        assertTrue(HistoricalCodex.forChapter(null).isEmpty());
        assertTrue(HistoricalCodex.unlockableFor(null, 5).isEmpty());
        assertNull(HistoricalCodex.findById("nonexistent_entry"));
        assertEquals(1, HistoricalCodex.unlockableFor("ch1", 1).size());
        assertEquals(2, HistoricalCodex.unlockableFor("ch1", 3).size());
        assertEquals(5, HistoricalCodex.unlockableFor("ch1", 99).size());
        assertEquals(1, HistoricalCodex.unlockableFor("ch3", 4).size());
        assertEquals(2, HistoricalCodex.unlockableFor("ch3", 5).size());
        assertEquals(5, HistoricalCodex.unlockableFor("ch5", 15).size());
    }

    @Test
    void repeatedFiveChapterTerrainCyclesBuildCleanlyWithoutError() {
        for (int cycle = 0; cycle < 3; cycle++) {
            for (String ch : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
                WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(ch);
                TerrainGrid grid = TerrainMeshBuilder.loadDigitalTwinOrFallback(profile);
                assertNotNull(grid);
                TerrainGrid down = TerrainMeshBuilder.downsample(grid, 2);
                assertTrue(down.getCols() >= 8 && down.getRows() >= 8);
                assertNotNull(TerrainMeshBuilder.toTriangleMesh(down, 900, 620, 75));
            }
        }
    }
}
