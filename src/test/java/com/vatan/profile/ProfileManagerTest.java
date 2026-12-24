package com.vatan.profile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ProfileManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void profilMadalyalariKaliciOlarakKaydedilir() {
        Path file = tempDir.resolve("profile.json");
        ProfileManager pm = new ProfileManager(file);

        assertFalse(pm.recordChapterCompletion("ch1", "GOOD", 85).isEmpty());
        assertTrue(pm.recordCommandAction());
        assertTrue(pm.recordCouncilConsult());
        assertTrue(pm.recordQuizResult(22, 25));

        // İkinci kez aynı madalya açılmamalı
        assertFalse(pm.recordCommandAction());

        // Yeni instance ile diskten yükle
        ProfileManager pm2 = new ProfileManager(file);
        PlayerProfile loaded = pm2.load();
        assertTrue(loaded.isUnlocked(Achievement.CH1_COMPLETE));
        assertTrue(loaded.isUnlocked(Achievement.GOLDEN_ENDING));
        assertTrue(loaded.isUnlocked(Achievement.HISTORICAL_PURIST));
        assertTrue(loaded.isUnlocked(Achievement.MAP_COMMANDER));
        assertTrue(loaded.isUnlocked(Achievement.COUNCIL_LISTENER));
        assertTrue(loaded.isUnlocked(Achievement.QUIZ_MASTER));
        assertEquals(22, loaded.getBestQuizScore());
    }

    @Test
    void bozukProfilJsonCokmedenSifirlanir() throws IOException {
        Path file = tempDir.resolve("bad_profile.json");
        Files.writeString(file, "{ corrupted", StandardCharsets.UTF_8);
        ProfileManager pm = new ProfileManager(file);
        assertNotNull(pm.load());
        assertEquals(0, pm.load().getCompletedChapters().size());
    }
}
