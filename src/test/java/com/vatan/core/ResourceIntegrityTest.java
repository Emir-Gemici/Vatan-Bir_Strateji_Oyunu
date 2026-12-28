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
}
