package com.vatan.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.CRC32;

import static org.junit.jupiter.api.Assertions.*;

class OriginalScoreTest {
    @Test void allFinalsHaveDistinctMusicInBothLanguages() throws IOException {
        Set<String> endings = new HashSet<>();
        for (int i = 1; i <= 5; i++) {
            String chapter = "ch" + i;
            boolean classic = i == 3 || i == 5;
            try (var input = getClass().getResourceAsStream("/i18n/en_" + chapter + ".json")) {
                assertNotNull(input);
                JsonNode source = new ObjectMapper().readTree(input);
                source.path(classic ? "report" : "endings").fieldNames().forEachRemaining(name -> {
                    String key = classic
                            ? ScoreCues.classic(chapter, "\033[32m\n>>> SONUÇ: " + name + " <<<\n\033[0m", "")
                            : ScoreCues.ending(chapter, name);
                    assertTrue(key.startsWith("ending:" + chapter + ":"), name);
                    assertTrue(endings.add(key), name);
                });
            }
        }
        assertEquals(42, endings.size());
        for (String early : List.of("ERKEN", "TESLIM", "KAPAN")) {
            String key = ScoreCues.ending("ch3", early);
            assertTrue(key.startsWith("ending:ch3:") && endings.add(key));
        }
        assertEquals(45, endings.size());
        assertEquals("son_taarruz", ScoreCues.turn60Id(1));
        assertEquals("surgun", ScoreCues.turn60Id(2));
        for (int choice : List.of(1, 2)) {
            String key = ScoreCues.ending("ch3", ScoreCues.turn60Id(choice));
            assertTrue(key.startsWith("ending:ch3:") && endings.add(key));
        }
        assertEquals(47, endings.size());
        assertEquals("ending:ch5:ch5_yalniz_kurt",
                ScoreCues.classic("ch5", "*** SONUÇ: YALNIZ KURT - DESTEKSİZ MÜCADELE ***", ""));
    }

    @Test void turkishFinalesHaveIndividualVoiceTakesOnlyInTheVoicedBuild() throws IOException {
        Set<String> paths = new HashSet<>();
        Set<Long> takes = new HashSet<>();
        for (String cue : VatanScore.keys()) {
            String path = ScoreCues.narration(cue);
            if (!cue.startsWith("ending:")) {
                assertTrue(path.isEmpty());
                continue;
            }
            assertTrue(paths.add(path) && path.startsWith("voice/endings/ch"), cue);
            try (var in = getClass().getResourceAsStream("/" + path)) {
                if (MuzikKutusu.isCommercialCleanBuild()) {
                    assertNull(in, path);
                } else {
                    assertNotNull(in, path);
                    byte[] mp3 = in.readAllBytes();
                    assertTrue(mp3.length > 24000 && (mp3[0] & 255) == 255, path);
                    CRC32 crc = new CRC32();
                    crc.update(mp3);
                    assertTrue(takes.add(crc.getValue()), path);
                }
            }
        }
        assertEquals(47, paths.size());
        assertEquals(MuzikKutusu.isCommercialCleanBuild() ? 0 : 47, takes.size());
        assertEquals("", ScoreCues.narration("ending:ch3:../other"));
        for (int turn : List.of(56, 65)) {
            assertEquals(!MuzikKutusu.isCommercialCleanBuild(), MuzikKutusu.kaynakVarMi("6/Chapter3_" + turn + ".mp3"));
        }
    }

    @Test void retiredTracksAreAbsentAndAllRouteCuesResolve() {
        for (String name : List.of("Cumhuriyet", "Komunist", "Parcalanma", "Seriat", "Tarihsel",
                "TarihselSon", "Turan")) {
            String file = "music3" + name + ".mp3";
            assertFalse(MuzikKutusu.kaynakVarMi(file), file);
            assertEquals("route:music3" + name.toLowerCase(java.util.Locale.ROOT), ScoreCues.route(file, "ch3"));
        }
        for (String file : List.of("music5.mp3", "catisma.mp3", "secim.mp3", "yenilgi.mp3"))
            assertFalse(MuzikKutusu.kaynakVarMi(file), file);
    }

    @Test void realPcmIsDistinctUnclippedAndChunkIndependent() {
        Set<Long> hashes = new HashSet<>();
        assertEquals(80, VatanScore.keys().length);
        assertEquals(84 * 22050, new VatanScore("menu").loopFrames());
        for (String extraMenu : List.of("menu:divan", "menu:atlas")) {
            assertTrue(new VatanScore(extraMenu).loopFrames() >= 40 * 22050, extraMenu);
        }
        for (String extraTrack : List.of(
                "ch1:amasya", "ch1:sefer", "ch1:ege",
                "ch2:yildiz", "ch2:hicaz", "ch2:denge",
                "ch3:harbiye", "ch3:canakkale", "ch3:kafkas",
                "ch4:erzurum", "ch4:sark", "ch4:istiklal",
                "ch5:cilo", "ch5:devriye", "ch5:tugay")) {
            assertTrue(new VatanScore(extraTrack).loopFrames() >= 40 * 22050, extraTrack);
        }
        for (String key : VatanScore.keys()) {
            VatanScore whole = new VatanScore(key);
            short[] buffer = new short[whole.loopFrames()];
            whole.render(buffer, buffer.length);
            VatanScore stream = new VatanScore(key);
            short[] chunk = new short[997];
            CRC32 crc = new CRC32();
            int peak = 0;
            for (int pos = 0; pos < buffer.length; pos += chunk.length) {
                int frames = Math.min(buffer.length - pos, chunk.length);
                stream.render(chunk, frames);
                for (int j = 0; j < frames; j++) {
                    if (chunk[j] != buffer[pos + j]) fail("Chunk mismatch " + key + " at " + (pos + j));
                    peak = Math.max(peak, Math.abs((int) chunk[j]));
                    crc.update(chunk[j]);
                    crc.update(chunk[j] >> 8);
                }
            }
            assertTrue(peak > 1000 && peak < 32767, key);
            assertTrue(hashes.add(crc.getValue()), key);
            stream.render(chunk, chunk.length);
            if (key.startsWith("fx:") || key.startsWith("ending:")) {
                assertEquals(0, chunk[chunk.length - 1], key);
            } else {
                assertTrue(Math.abs(buffer[buffer.length - 1] - chunk[0]) < 3000, "Loop discontinuity " + key);
            }
        }
    }
}
