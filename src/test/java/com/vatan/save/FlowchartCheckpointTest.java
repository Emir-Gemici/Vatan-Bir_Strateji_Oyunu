package com.vatan.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FlowchartCheckpointTest {

    @Test
    void checkpointsPersistSeparatelyFromManualSavesAndSanitizePaths(@TempDir Path tmp) {
        SaveManager sm = new SaveManager(tmp.resolve("saves"));
        SaveData data = new SaveData();
        data.setChapterId("ch1");
        data.setChapterTitle("Chapter 1");
        data.setCurrentQuestionIndex(4);

        sm.saveCheckpoint("ch1", "ch1_04_amasya_kitlik", data);
        assertTrue(sm.hasCheckpoint("ch1", "ch1_04_amasya_kitlik"));
        assertTrue(sm.slotlariListele().isEmpty(), "Checkpoint manuel save slotlarına karışmamalı");

        SaveData loaded = sm.loadCheckpoint("ch1", "ch1_04_amasya_kitlik").orElseThrow();
        assertEquals(4, loaded.getCurrentQuestionIndex());

        // Path traversal sanitization check
        Path p = sm.checkpointPath("ch1", "../../evil");
        assertTrue(p.normalize().startsWith(tmp.resolve("checkpoints").normalize()));
    }
}
