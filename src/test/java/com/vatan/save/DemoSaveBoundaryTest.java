package com.vatan.save;

import com.vatan.engine.ScenarioState;
import com.vatan.core.ChapterMetadataCatalog;
import com.vatan.ui.UiI18n;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DemoSaveBoundaryTest {
    @Test
    void saveAndChapterCardsUseCurrentLanguageAndTheSameCatalog() {
        String language = UiI18n.getLanguage();
        try {
            var line = new SaveManager.SlotOzeti("slot1", "ch1", "stale title", 3, "2026-12-27", "SADAKAT");
            UiI18n.setLanguage("en");
            assertTrue(line.displayLine().contains("Prince Mustafa · Turn 3 · Loyalty"));
            assertEquals("Sultan Abdülhamid II", ChapterMetadataCatalog.get("ch2").cardTitle());
            assertTrue(ChapterMetadataCatalog.get("ch1").menuBadge().contains("65 events"));
            assertFalse(ChapterMetadataCatalog.get("ch5").menuBadge().contains("7 endings"));
            UiI18n.setLanguage("tr");
            assertTrue(line.displayLine().contains("Şehzade Mustafa · Tur 3 · Sadakat"));
            assertTrue(ChapterMetadataCatalog.get("ch5").menuBadge().contains("17 olay"));
            assertEquals(7, ChapterMetadataCatalog.get("ch5").canonicalEndingCount());
        } finally {
            UiI18n.setLanguage(language);
        }
    }

    @Test
    void continueUsesNewestValidSlotOfThisEdition(@TempDir Path dir) throws Exception {
        SaveManager all = new SaveManager(dir);
        SaveManager demo = new SaveManager(dir, true);
        assertTrue(demo.latestDefaultSlot().isEmpty());
        all.kaydet("slot1", save("ch1"));
        all.kaydet("slot2", save("ch1"));
        all.kaydet("autosave", save("ch4"));
        Files.setLastModifiedTime(all.slotPath("slot2"), java.nio.file.attribute.FileTime.fromMillis(1000));
        Files.setLastModifiedTime(all.slotPath("slot1"), java.nio.file.attribute.FileTime.fromMillis(2000));
        assertEquals("slot1", demo.latestDefaultSlot().orElseThrow());
        assertEquals("autosave", all.latestDefaultSlot().orElseThrow());
        Files.writeString(all.slotPath("slot3"), "{}");
        assertEquals("slot1", demo.latestDefaultSlot().orElseThrow());
    }

    private static SaveData save(String chapter) {
        SaveData data = new SaveData();
        data.setChapterId(chapter);
        data.setChapterTitle(chapter);
        data.setCurrentQuestionIndex(1);
        data.setScenarioState(new ScenarioState());
        return data;
    }

    @Test
    void foreignSavesAndMislabeledCheckpointsAreNeitherOpenedNorDeleted(@TempDir Path dir) throws Exception {
        SaveManager full = new SaveManager(dir.resolve("saves"));
        SaveManager demo = new SaveManager(dir.resolve("saves"), true);
        for (String other : List.of("ch2", "ch3", "ch4", "ch5", "ch10", "../ch1")) {
            SaveData foreign = save(other);
            full.kaydet("foreign", foreign);
            byte[] source = Files.readAllBytes(full.slotPath("foreign"));
            assertTrue(demo.yukle("foreign").isEmpty());
            assertTrue(demo.slotlariListele().isEmpty());
            assertFalse(demo.sil("foreign"));
            assertThrows(IllegalArgumentException.class, () -> demo.kaydet("foreign", foreign));
            assertThrows(IllegalArgumentException.class, () -> demo.kaydet("foreign", save("ch1")));
            assertThrows(IllegalArgumentException.class, () -> demo.saveCheckpoint("ch1", "node", foreign));
            assertThrows(IllegalArgumentException.class, () -> demo.saveCheckpoint(other, "node", save("ch1")));
            assertFalse(demo.hasCheckpoint(other, "node"));
            assertTrue(demo.loadCheckpoint(other, "node").isEmpty());
            assertArrayEquals(source, Files.readAllBytes(full.slotPath("foreign")));
            Path checkpoint = full.checkpointPath("ch1", "node");
            Files.createDirectories(checkpoint.getParent());
            Files.write(checkpoint, source);
            assertTrue(demo.loadCheckpoint("ch1", "node").isEmpty());
        }
    }

    @Test
    void copiedDemoSlotLoadsInFullWithoutChangingSource(@TempDir Path dir) throws Exception {
        SaveManager full = new SaveManager(dir.resolve("full/saves"));
        SaveManager demo = new SaveManager(dir.resolve("demo/saves"), true);
        demo.kaydet("one", save("ch1"));
        demo.saveCheckpoint("ch1", "one", save("ch1"));
        assertTrue(demo.loadCheckpoint("ch1", "one").isPresent());
        assertEquals(1, demo.slotlariListele().size());
        Files.createDirectories(full.getSaveDir());
        var src = demo.slotPath("one");
        byte[] original = Files.readAllBytes(src);
        Files.copy(src, full.slotPath("one"));
        assertEquals(1, full.yukle("one").orElseThrow().getCurrentQuestionIndex());
        assertArrayEquals(original, Files.readAllBytes(src));
    }
}
