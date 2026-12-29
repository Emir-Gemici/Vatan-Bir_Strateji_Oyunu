package com.vatan.core;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vatan.profile.PlayerProfile;
import com.vatan.profile.ProfileManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AmbientPlaylistRotationTest {

    @Test
    void playlistModeDefaultsToShuffleAndSanitizesInputs() {
        assertEquals(OriginalAmbientAudio.PlaylistMode.SHUFFLE, OriginalAmbientAudio.PlaylistMode.fromString(null));
        assertEquals(OriginalAmbientAudio.PlaylistMode.SHUFFLE, OriginalAmbientAudio.PlaylistMode.fromString(""));
        assertEquals(OriginalAmbientAudio.PlaylistMode.SHUFFLE, OriginalAmbientAudio.PlaylistMode.fromString("bogus"));
        assertEquals(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL, OriginalAmbientAudio.PlaylistMode.fromString("sequential"));
        assertEquals(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL, OriginalAmbientAudio.PlaylistMode.fromString(" SEQUENTIAL "));

        OriginalAmbientAudio.PlaylistMode prev = OriginalAmbientAudio.getPlaylistMode();
        try {
            OriginalAmbientAudio.setPlaylistMode(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL);
            assertEquals(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL, OriginalAmbientAudio.getPlaylistMode());
            OriginalAmbientAudio.setPlaylistMode(null);
            assertEquals(OriginalAmbientAudio.PlaylistMode.SHUFFLE, OriginalAmbientAudio.getPlaylistMode());
        } finally {
            OriginalAmbientAudio.setPlaylistMode(prev);
        }
    }

    @Test
    void everyEraAndRouteResolvesToExpectedMultiTrackPlaylist() {
        Set<String> allKeys = Set.of(VatanScore.keys());

        assertEquals(List.of("menu", "menu:divan", "menu:atlas"), OriginalAmbientAudio.getPlaylistFor("menu"));
        assertEquals(List.of("menu", "menu:divan", "menu:atlas"), OriginalAmbientAudio.getPlaylistFor("  MENU "));
        assertEquals(List.of("menu", "menu:divan", "menu:atlas"), OriginalAmbientAudio.getPlaylistFor("unknown_cue"));
        assertEquals(List.of("ch1", "ch1:amasya", "ch1:sefer", "ch1:ege"), OriginalAmbientAudio.getPlaylistFor("ch1"));
        assertEquals(List.of("ch2", "ch2:yildiz", "ch2:hicaz", "ch2:denge"), OriginalAmbientAudio.getPlaylistFor("ch2"));
        assertEquals(List.of("ch3", "ch3:harbiye", "ch3:canakkale", "ch3:kafkas"), OriginalAmbientAudio.getPlaylistFor("ch3"));
        assertEquals(List.of("ch4", "ch4:erzurum", "ch4:sark", "ch4:istiklal"), OriginalAmbientAudio.getPlaylistFor("ch4"));
        assertEquals(List.of("ch5", "ch5:cilo", "ch5:devriye", "ch5:tugay"), OriginalAmbientAudio.getPlaylistFor("ch5"));

        List<String> turanList = OriginalAmbientAudio.getPlaylistFor("route:music3turan");
        assertEquals(List.of("route:music3turan", "ch3", "ch3:harbiye", "ch3:canakkale", "ch3:kafkas"), turanList);
        assertEquals(turanList, OriginalAmbientAudio.getPlaylistFor("ROUTE:music3Turan"));

        for (String cue : List.of("menu", "ch1", "ch2", "ch3", "ch4", "ch5", "route:music3cumhuriyet")) {
            for (String track : OriginalAmbientAudio.getPlaylistFor(cue)) {
                assertTrue(allKeys.contains(track), "Missing track key " + track);
            }
        }
    }

    @Test
    void oneShotEndingsAndFxNeverRotateIntoBgm() {
        assertTrue(OriginalAmbientAudio.isOneShotCue("ending:ch1:altin_cag"));
        assertTrue(OriginalAmbientAudio.isOneShotCue("ENDING:ch5:ch5_yalniz_kurt"));
        assertTrue(OriginalAmbientAudio.isOneShotCue("fx:conflict"));
        assertFalse(OriginalAmbientAudio.isOneShotCue("ch1"));
        assertFalse(OriginalAmbientAudio.isOneShotCue("route:music3turan"));

        assertEquals(List.of("ending:ch1:altin_cag"), OriginalAmbientAudio.getPlaylistFor("ending:ch1:altin_cag"));
        assertEquals(List.of("fx:choice"), OriginalAmbientAudio.getPlaylistFor("fx:choice"));
        assertTrue(OriginalAmbientAudio.getPlaylistFor("ending:nonexistent").isEmpty());
    }

    @Test
    void demoFilteredPlaylistsExcludeUnavailableChaptersGracefully() {
        Set<String> demoKeys = Set.of(
                "menu", "menu:divan", "menu:atlas",
                "fx:conflict", "fx:defeat", "fx:choice",
                "ch1", "ch1:amasya", "ch1:sefer", "ch1:ege",
                "ending:ch1:altin_cag");

        assertEquals(List.of("menu", "menu:divan", "menu:atlas"),
                OriginalAmbientAudio.getPlaylistFor("menu", demoKeys));
        assertEquals(List.of("ch1", "ch1:amasya", "ch1:sefer", "ch1:ege"),
                OriginalAmbientAudio.getPlaylistFor("ch1", demoKeys));
        assertEquals(List.of("menu", "menu:divan", "menu:atlas"),
                OriginalAmbientAudio.getPlaylistFor("ch2", demoKeys));
        assertEquals(List.of("menu", "menu:divan", "menu:atlas"),
                OriginalAmbientAudio.getPlaylistFor("route:music3turan", demoKeys));
        assertEquals(List.of("ending:ch1:altin_cag"),
                OriginalAmbientAudio.getPlaylistFor("ending:ch1:altin_cag", demoKeys));
        assertTrue(OriginalAmbientAudio.getPlaylistFor("ending:ch3:erken", demoKeys).isEmpty());
    }

    @Test
    void bagShufflePlaysEveryTrackOncePerCycleAndNeverRepeatsBackToBack() {
        for (int size : List.of(2, 3, 4, 5)) {
            List<String> tracks = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                tracks.add("t" + i);
            }
            var rotation = new OriginalAmbientAudio.PlaylistRotation(tracks, "t0", new Random(42L + size));
            assertEquals("t0", rotation.current());

            String prev = rotation.current();
            for (int cycle = 0; cycle < 10; cycle++) {
                Set<String> seen = new HashSet<>();
                if (cycle == 0) {
                    seen.add(prev);
                    for (int i = 1; i < size; i++) {
                        String next = rotation.next(OriginalAmbientAudio.PlaylistMode.SHUFFLE);
                        assertNotEquals(prev, next, "Immediate repeat in size " + size + " cycle " + cycle);
                        assertTrue(seen.add(next), "Duplicate within first cycle for size " + size + ": " + next);
                        prev = next;
                    }
                } else {
                    for (int i = 0; i < size; i++) {
                        String next = rotation.next(OriginalAmbientAudio.PlaylistMode.SHUFFLE);
                        assertNotEquals(prev, next, "Immediate repeat across cycle boundary size " + size);
                        assertTrue(seen.add(next), "Duplicate within cycle " + cycle + " size " + size + ": " + next);
                        prev = next;
                    }
                }
                assertEquals(size, seen.size());
            }
        }
    }

    @Test
    void sequentialRotationAndMidFlightModeSwitchingWorkCleanly() {
        List<String> ch1 = List.of("ch1", "ch1:amasya", "ch1:sefer", "ch1:ege");
        var rotation = new OriginalAmbientAudio.PlaylistRotation(ch1, "ch1", new Random(7L));
        assertEquals("ch1", rotation.current());
        assertEquals("ch1:amasya", rotation.next(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL));
        assertEquals("ch1:sefer", rotation.next(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL));
        assertEquals("ch1:ege", rotation.next(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL));
        assertEquals("ch1", rotation.next(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL));

        // Switch mid-cycle from SEQUENTIAL to SHUFFLE and back
        String afterSeq = rotation.next(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL);
        assertEquals("ch1:amasya", afterSeq);
        String firstShuffled = rotation.next(OriginalAmbientAudio.PlaylistMode.SHUFFLE);
        assertNotEquals(afterSeq, firstShuffled);
        assertTrue(ch1.contains(firstShuffled));

        String resumedSeq = rotation.next(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL);
        int expectedIdx = (ch1.indexOf(firstShuffled) + 1) % ch1.size();
        assertEquals(ch1.get(expectedIdx), resumedSeq);
    }

    @Test
    void singleTrackPlaylistAndStoppedSkipAreSafeNoOps() {
        var single = new OriginalAmbientAudio.PlaylistRotation(List.of("only"), "only", new Random(1L));
        assertEquals("only", single.current());
        assertEquals("only", single.next(OriginalAmbientAudio.PlaylistMode.SHUFFLE));
        assertEquals("only", single.next(OriginalAmbientAudio.PlaylistMode.SEQUENTIAL));

        OriginalAmbientAudio.stop();
        assertDoesNotThrow(OriginalAmbientAudio::skipToNextTrack);
        assertNull(OriginalAmbientAudio.getCurrentTrackKey());
    }

    @Test
    void mainThemeGainIsAudibleWithoutClippingAndStereoFallbackExists() throws Exception {
        double defaultGain = OriginalAmbientAudio.computeEffectiveGain(true, 0.72, false);
        double maxGain = OriginalAmbientAudio.computeEffectiveGain(true, 1.0, false);
        double ducked = OriginalAmbientAudio.computeEffectiveGain(true, 0.72, true);
        assertTrue(defaultGain >= 0.38, "Default main theme gain too quiet: " + defaultGain);
        assertTrue(maxGain <= 0.65, "Max BGM gain risks clipping loud cues: " + maxGain);
        assertEquals(defaultGain * 0.38, ducked, 1e-6);

        var fmts = OriginalAmbientAudio.formatCandidates(22050.0f);
        assertEquals(2, fmts.size());
        assertEquals(1, fmts.get(0).getChannels());
        assertEquals(2, fmts.get(1).getChannels());
        assertEquals(22050.0f, fmts.get(1).getSampleRate(), 0.01f);

        String ambientSrc = java.nio.file.Files.readString(
                Path.of("src/main/java/com/vatan/core/OriginalAmbientAudio.java"), java.nio.charset.StandardCharsets.UTF_8);
        String fxSrc = java.nio.file.Files.readString(
                Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"), java.nio.charset.StandardCharsets.UTF_8);
        assertFalse(ambientSrc.toLowerCase(java.util.Locale.ROOT).contains("hoi4"),
                "OriginalAmbientAudio must not reference HOI4");
        assertFalse(fxSrc.toLowerCase(java.util.Locale.ROOT).contains("hoi4"),
                "VatanFxApplication must not reference HOI4");
    }

    @Test
    void profilePersistsMusicPlaylistModeBackwardCompatibly(@TempDir Path tmp) throws Exception {
        String legacyJson = "{\"completedChapters\":[\"ch1\"],\"musicVolume\":0.65}";
        ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        PlayerProfile legacy = mapper.readValue(legacyJson, PlayerProfile.class);
        assertEquals("SHUFFLE", legacy.getMusicPlaylistMode());

        legacy.setMusicPlaylistMode("invalid_mode");
        assertEquals("SHUFFLE", legacy.getMusicPlaylistMode());

        Path profilePath = tmp.resolve("profile.json");
        ProfileManager pm = new ProfileManager(profilePath);
        assertEquals("SHUFFLE", pm.getMusicPlaylistMode());
        pm.setMusicPlaylistMode("SEQUENTIAL");

        ProfileManager reloaded = new ProfileManager(profilePath);
        assertEquals("SEQUENTIAL", reloaded.getMusicPlaylistMode());
    }
}
