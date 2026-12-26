package com.vatan.audit;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M2-F regression guard (T4): verifies Surefire propagates CI locale flags via ${argLine},
 * UTF-8 encoding is active, and every new M2 source file stays strictly <= 1500 lines.
 */
class M2FCiLocaleArgLineTest {

    @Test
    void surefirePropagatesArgLineAndUtf8Encoding() {
        assertEquals("UTF-8", System.getProperty("file.encoding"));
        String expectedLocale = System.getProperty("vatan.expectedLocale");
        if (expectedLocale != null && !expectedLocale.isBlank()) {
            String actualTag = Locale.getDefault().toLanguageTag();
            assertEquals(expectedLocale.trim(), actualTag,
                    "Surefire ${argLine} must forward -Duser.language/-Duser.country to forked JVM");
        }
    }

    @Test
    void pomDeclaresEmptyArgLinePropertyAndSurefirePlaceholder() throws IOException {
        String pom = Files.readString(Path.of("pom.xml"), StandardCharsets.UTF_8);
        assertTrue(pom.contains("<argLine></argLine>"), "pom.xml must define empty <argLine></argLine> default");
        assertTrue(pom.contains("<argLine>${argLine} -Dfile.encoding=UTF-8</argLine>"),
                "maven-surefire-plugin must use ${argLine} so CI -DargLine flags take effect");
    }

    @Test
    void allNewM2SourceFilesAreAtMost1500Lines() throws IOException {
        List<Path> explicitMain = List.of(
                Path.of("src/main/java/com/vatan/engine/ChoiceIdentity.java"),
                Path.of("src/main/java/com/vatan/ui/fx/ScreenSurfaceProbe.java"),
                Path.of("src/main/java/com/vatan/core/DevAccessPolicy.java"),
                Path.of("src/main/java/com/vatan/ui/fx/ModalOverlayController.java")
        );
        for (Path p : explicitMain) {
            assertTrue(Files.exists(p), "Missing M2 main file: " + p);
            long lines = Files.readAllLines(p, StandardCharsets.UTF_8).size();
            assertTrue(lines <= 1500, p + " exceeds 1500 lines: " + lines);
        }
        try (Stream<Path> walk = Files.walk(Path.of("src/test/java/com/vatan"))) {
            List<Path> m2Tests = walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().startsWith("M2"))
                    .toList();
            assertTrue(m2Tests.size() >= 10, "Expected M2 test/tool files, found: " + m2Tests.size());
            for (Path p : m2Tests) {
                long lines = Files.readAllLines(p, StandardCharsets.UTF_8).size();
                assertTrue(lines <= 1500, p + " exceeds 1500 lines: " + lines);
            }
        }
    }
}
