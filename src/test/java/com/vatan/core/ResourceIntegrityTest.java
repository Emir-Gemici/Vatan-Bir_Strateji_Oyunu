package com.vatan.core;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ResourceIntegrityTest {
    private static final Pattern OYNAT_PATTERN = Pattern.compile("\\.oynat(?:Opsiyonel)?\\s*\\(\\s*\"([^\"]+\\.mp3)\"");

    @Test
    void tumZorunluMp3DosyalariClasspathIcindeBulunur() throws IOException {
        Assumptions.assumeTrue(!MuzikKutusu.isCommercialCleanBuild(),
                "commercial-clean build excludes MP3 assets");
        Path javaRoot = Path.of("src", "main", "java");
        assertTrue(Files.isDirectory(javaRoot), "src/main/java bulunamadı");

        Set<String> eksik = new TreeSet<>();
        Set<String> toplamRef = new TreeSet<>();

        try (Stream<Path> walk = Files.walk(javaRoot)) {
            walk.filter(p -> p.toString().endsWith(".java")).forEach(file -> {
                try {
                    String content = Files.readString(file, StandardCharsets.UTF_8);
                    Matcher m = OYNAT_PATTERN.matcher(content);
                    while (m.find()) {
                        String ref = m.group(1);
                        if (ref.equals("catisma.mp3")) {
                            assertEquals("fx:conflict", MuzikKutusu.legacyEffect(ref));
                            assertFalse(MuzikKutusu.kaynakVarMi(ref));
                            continue;
                        }
                        toplamRef.add(ref);
                        if (!MuzikKutusu.kaynakVarMi(ref)) {
                            eksik.add(ref + " (" + file.getFileName() + ")");
                        }
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        assertTrue(toplamRef.size() >= 304, "Beklenenden az MP3 referansı bulundu: " + toplamRef.size());
        assertTrue(MuzikKutusu.kaynakVarMi("Chapter3_01.mp3"), "Konuşma classpath üzerinde olmalı");
        assertTrue(eksik.isEmpty(), "Eksik zorunlu MP3 dosyaları: " + eksik);
    }

    @Test
    void resourcesKlasorundePythonBetigiYoktur() throws IOException {
        Path resRoot = Path.of("src", "main", "resources");
        assertTrue(Files.isDirectory(resRoot));

        try (Stream<Path> walk = Files.walk(resRoot)) {
            long pyCount = walk.filter(p -> p.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".py")).count();
            assertEquals(0, pyCount, "resources altında .py dosyası bulunmamalı");
        }
    }

    @Test
    void tumDijitalIkizHaritaVeDemKaynaklariMevcutVeGecerli() throws IOException {
        Path geoRoot = Path.of("src", "main", "resources", "geo");
        assertTrue(Files.isDirectory(geoRoot), "geo klasörü bulunamadı");
        String[] maps = {
                "ottoman_ch1_1553.png", "ottoman_ch2_1878.png",
                "ottoman_ch3_1914.png", "ottoman_ch4_1920.png", "hakkari_ch5_1993.png"
        };
        for (String name : maps) {
            byte[] header = new byte[4];
            try (var in = Files.newInputStream(geoRoot.resolve(name))) {
                assertEquals(4, in.read(header), name + " başlığı okunamadı");
            }
            assertEquals((byte) 0x89, header[0], name + " PNG değil");
            assertEquals((byte) 'P', header[1], name + " PNG değil");
            assertEquals((byte) 'N', header[2], name + " PNG değil");
            assertEquals((byte) 'G', header[3], name + " PNG değil");
        }
        for (String dem : new String[]{"ottoman_dem.bin.gz", "hakkari_dem.bin.gz"}) {
            byte[] header = new byte[2];
            try (var in = Files.newInputStream(geoRoot.resolve(dem))) {
                assertEquals(2, in.read(header), dem + " başlığı okunamadı");
            }
            assertEquals((byte) 0x1F, header[0], dem + " GZIP değil");
            assertEquals((byte) 0x8B, header[1], dem + " GZIP değil");
        }
    }
}
