package com.vatan.audit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vatan.ui.fx.ScreenSurfaceProbe;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Canlı GUI yüzey kimliği, OS x Uygulama dili çaprazlama, UTF-8 CLI ve
 * statik kusur/sızıntı ölçüm koşucusu (GÖREV M2-C).
 * Surefire dışından çalıştırılır; sıfır PII JSON + Markdown katalog üretir.
 */
public final class M2CScreenAndLocaleRunner {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final long GUI_TIMEOUT_SEC = 45;
    private static final long CLI_TIMEOUT_SEC = 20;

    private record GuiCase(String id, String surfaceArgKind, String surfaceArg, String expectedSurface,
                           String osLang, String osCountry, String appLang, String windowSize) {}

    private record CliCase(String id, String osLang, String osCountry, String appLang) {}

    private record DefectEntry(String id, String category, String severity, String status,
                               String location, String evidence, String ownerMilestone) {}

    private M2CScreenAndLocaleRunner() {}

    public static void main(String[] args) throws Exception {
        long startNs = System.nanoTime();
        Path outDir = Path.of("final/kanit/M2/C");
        for (String a : args) {
            if (a.startsWith("--out=")) outDir = Path.of(a.substring("--out=".length()).trim());
        }
        Files.createDirectories(outDir);

        String javaBin = Path.of(System.getProperty("java.home"), "bin", "java.exe").toString();
        if (!Files.exists(Path.of(javaBin))) {
            javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        }
        String cp = System.getProperty("java.class.path");
        Path workRoot = Files.createTempDirectory("m2c_sub_");

        List<Map<String, Object>> guiResults = new ArrayList<>();
        Map<String, ScreenSurfaceProbe.ScreenProbeReport> capturedReports = new LinkedHashMap<>();
        List<DefectEntry> defects = new ArrayList<>();

        List<GuiCase> guiCases = List.of(
                new GuiCase("menu_trTR_tr_720p", "none", "", "menu", "tr", "TR", "tr", "1280x720"),
                new GuiCase("menu_trTR_en_720p", "none", "", "menu", "tr", "TR", "en", "1280x720"),
                new GuiCase("menu_enUS_tr_720p", "none", "", "menu", "en", "US", "tr", "1280x720"),
                new GuiCase("menu_enUS_en_720p", "none", "", "menu", "en", "US", "en", "1280x720"),
                new GuiCase("ch1_trTR_tr_720p", "start", "ch1", "hud_ch1", "tr", "TR", "tr", "1280x720"),
                new GuiCase("ch1_enUS_en_720p", "start", "ch1", "hud_ch1", "en", "US", "en", "1280x720"),
                new GuiCase("ch1_enUS_en_1080p", "start", "ch1", "hud_ch1", "en", "US", "en", "1920x1080"),
                new GuiCase("medals_enUS_en_720p", "mode", "medals", "modal:", "en", "US", "en", "1280x720"),
                new GuiCase("ch3_ux_trTR_tr_720p", "mode", "ch3-ux-expanded", "hud_ch3", "tr", "TR", "tr", "1280x720"),
                new GuiCase("settings_trTR_en_720p", "mode", "settings", "modal:", "tr", "TR", "en", "1280x720")
        );

        System.out.println("M2-C Part A: Running " + guiCases.size() + " isolated GUI subprocesses...");
        for (GuiCase gc : guiCases) {
            Path home = workRoot.resolve("home_" + gc.id);
            Files.createDirectories(home);
            Path probeFile = workRoot.resolve("probe_" + gc.id + ".json");
            List<String> cmd = new ArrayList<>();
            cmd.add(javaBin);
            cmd.add("-Djava.awt.headless=false");
            cmd.add("-Dfile.encoding=UTF-8");
            cmd.add("-Duser.language=" + gc.osLang);
            cmd.add("-Duser.country=" + gc.osCountry);
            cmd.add("-Duser.home=" + home.toAbsolutePath());
            cmd.add("-Dvatan.require.isolated.profile=true");
            cmd.add("-Dvatan.profile.dir=" + home.resolve(".vatan").toAbsolutePath());
            cmd.add("-cp");
            cmd.add(cp);
            cmd.add("com.vatan.main.Vatan");
            cmd.add("--clean-audio");
            cmd.add("--skip-intro");
            cmd.add("--auto-close-ms=3200");
            cmd.add("--lang=" + gc.appLang);
            cmd.add("--window-mode=windowed");
            cmd.add("--window-size=" + gc.windowSize);
            if ("start".equals(gc.surfaceArgKind)) cmd.add("--auto-start=" + gc.surfaceArg);
            else if ("mode".equals(gc.surfaceArgKind)) cmd.add("--auto-mode=" + gc.surfaceArg);
            cmd.add("--screen-probe=" + probeFile.toAbsolutePath());

            RunOutput out = runProcess(cmd, null, GUI_TIMEOUT_SEC);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", gc.id);
            row.put("osLocale", gc.osLang + "-" + gc.osCountry);
            row.put("appLang", gc.appLang);
            row.put("windowSize", gc.windowSize);
            row.put("exitCode", out.exitCode);
            row.put("timedOut", out.timedOut);
            row.put("probeSavedMarker", out.stderr.contains("SCREEN_PROBE_SAVED:"));
            if (Files.exists(probeFile)) {
                ScreenSurfaceProbe.ScreenProbeReport rep =
                        MAPPER.readValue(probeFile.toFile(), ScreenSurfaceProbe.ScreenProbeReport.class);
                capturedReports.put(gc.id, rep);
                List<String> failures = ScreenSurfaceProbe.verifyExpectation(rep, gc.expectedSurface, gc.appLang);
                row.put("verificationFailures", failures);
                row.put("report", sanitizeReport(rep));
                if (!rep.languageLeaks().isEmpty() && "en".equals(gc.appLang)) {
                    defects.add(new DefectEntry(
                            "LEAK_" + gc.id.toUpperCase(Locale.ROOT),
                            "N1/N2_EN_LEAK", "MEDIUM", "DEFECT_PRESENT",
                            "GUI:" + gc.id + " (" + rep.detectedSurfaceId() + ")",
                            rep.languageLeaks().size() + " leak sample(s), first="
                                    + rep.languageLeaks().get(0).matchedIndicator() + " | "
                                    + rep.languageLeaks().get(0).textSnippet(),
                            "M4"
                    ));
                }
                if (!rep.clippedNodes().isEmpty()) {
                    defects.add(new DefectEntry(
                            "CLIP_" + gc.id.toUpperCase(Locale.ROOT),
                            "V2_VIEWPORT_CLIP", "MEDIUM", "DEFECT_PRESENT",
                            "GUI:" + gc.id + " @ " + gc.windowSize,
                            rep.clippedNodes().size() + " clipped node(s), first="
                                    + rep.clippedNodes().get(0).reason() + " | "
                                    + rep.clippedNodes().get(0).textSnippet(),
                            "M5"
                    ));
                }
                Files.deleteIfExists(probeFile);
            } else {
                row.put("verificationFailures", List.of("probe json missing"));
                row.put("stderrTail", ScreenSurfaceProbe.sanitizeText(tail(out.stderr, 400)));
            }
            System.out.println("  GUI " + gc.id + " -> exit=" + out.exitCode
                    + " detected=" + (capturedReports.containsKey(gc.id) ? capturedReports.get(gc.id).detectedSurfaceId() : "MISSING")
                    + " leaks=" + (capturedReports.containsKey(gc.id) ? capturedReports.get(gc.id).languageLeaks().size() : -1)
                    + " clips=" + (capturedReports.containsKey(gc.id) ? capturedReports.get(gc.id).clippedNodes().size() : -1));
            guiResults.add(row);
        }

        // Negative counter-example checks against real captured reports
        List<Map<String, Object>> negativeChecks = new ArrayList<>();
        ScreenSurfaceProbe.ScreenProbeReport menuRep = capturedReports.get("menu_trTR_tr_720p");
        if (menuRep != null) {
            List<String> f = ScreenSurfaceProbe.verifyExpectation(menuRep, "atlas", "tr");
            negativeChecks.add(Map.of("check", "menu_vs_atlas", "failedAsExpected", !f.isEmpty(), "messages", f));
        }
        ScreenSurfaceProbe.ScreenProbeReport ch1EnRep = capturedReports.get("ch1_enUS_en_720p");
        if (ch1EnRep != null) {
            List<String> f = ScreenSurfaceProbe.verifyExpectation(ch1EnRep, "hud_ch1", "tr");
            negativeChecks.add(Map.of("check", "ch1_en_vs_tr", "failedAsExpected", !f.isEmpty(), "messages", f));
        }

        // Part B: 4 isolated UTF-8 CLI subprocesses
        System.out.println("M2-C Part B: Running 4 isolated UTF-8 CLI subprocesses...");
        List<CliCase> cliCases = List.of(
                new CliCase("cli_trTR_tr", "tr", "TR", "tr"),
                new CliCase("cli_trTR_en", "tr", "TR", "en"),
                new CliCase("cli_enUS_tr", "en", "US", "tr"),
                new CliCase("cli_enUS_en", "en", "US", "en")
        );
        List<Map<String, Object>> cliResults = new ArrayList<>();
        for (CliCase cc : cliCases) {
            Path home = workRoot.resolve("home_" + cc.id);
            Files.createDirectories(home);
            List<String> cmd = List.of(
                    javaBin,
                    "-Djava.awt.headless=true",
                    "-Dfile.encoding=UTF-8",
                    "-Duser.language=" + cc.osLang,
                    "-Duser.country=" + cc.osCountry,
                    "-Duser.home=" + home.toAbsolutePath(),
                    "-Dvatan.require.isolated.profile=true",
                    "-Dvatan.profile.dir=" + home.resolve(".vatan").toAbsolutePath(),
                    "-cp", cp,
                    "com.vatan.main.Vatan",
                    "--cli",
                    "--lang=" + cc.appLang
            );
            RunOutput out = runProcess(cmd, "1\n0\n0\n", CLI_TIMEOUT_SEC);
            boolean hasReplacementChar = out.stdout.indexOf('\uFFFD') >= 0;
            boolean hasExpectedLangText = "en".equals(cc.appLang)
                    ? (out.stdout.contains("Prince Mustafa") && out.stdout.contains("Abdülhamid")
                            && out.stdout.contains("Kazım") && out.stdout.contains("Pamukoğlu")
                            && out.stdout.contains("Exit") && !out.stdout.contains("Seçiminiz")
                            && !out.stdout.contains("BÖLÜM SEÇİMİ"))
                    : (out.stdout.contains("Şehzade") && out.stdout.contains("Abdülhamid")
                            && out.stdout.contains("Çıkış"));
            boolean ignoresLangEn = "en".equals(cc.appLang) && (out.stdout.contains("15 Olay") || out.stdout.contains("Seçiminiz") || out.stdout.contains("BÖLÜM SEÇİMİ"));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", cc.id);
            row.put("osLocale", cc.osLang + "-" + cc.osCountry);
            row.put("appLang", cc.appLang);
            row.put("exitCode", out.exitCode);
            row.put("timedOut", out.timedOut);
            row.put("hasReplacementChar", hasReplacementChar);
            row.put("hasCleanUtf8AndLang", hasExpectedLangText);
            row.put("ignoresLangEnShows15Olay", ignoresLangEn);
            row.put("status", ignoresLangEn ? "DEFECT_PRESENT" : ((out.exitCode == 0 && !hasReplacementChar && hasExpectedLangText) ? "OK" : "FAIL"));
            row.put("stdoutSample", ScreenSurfaceProbe.sanitizeText(tail(out.stdout.replace("\u001B", ""), 500)));
            cliResults.add(row);
            System.out.println("  CLI " + cc.id + " -> exit=" + out.exitCode + " cleanUtf8=" + (!hasReplacementChar && hasExpectedLangText) + " ignoresEn=" + ignoresLangEn);
            if (ignoresLangEn) {
                defects.add(new DefectEntry(
                        "CLI_IGNORES_LANG_EN_" + cc.id.toUpperCase(Locale.ROOT),
                        "N2_CLI_LOCALE", "HIGH", "DEFECT_PRESENT",
                        "src/main/java/com/vatan/main/Vatan.java:113-195",
                        "Vatan --cli --lang=en still prints Turkish menu including '15 Olay' and 'BÖLÜM SEÇİMİ'.",
                        "M4"
                ));
            }
        }

        // Part C: Static audit + 17 V3 CLI-unreachable surfaces
        System.out.println("M2-C Part C: Static audit & 17 V3 unreachable surfaces...");
        List<Map<String, Object>> unreachable17 = auditUnreachable17();
        List<String> bareCaseHits = scanMainJava(Pattern.compile("\\.(toLowerCase|toUpperCase)\\(\\s*\\)"));
        List<String> bareFormatHits = scanMainJava(Pattern.compile("String\\.format\\(\\s*\""));
        List<String> hardcodedTitleHits = scanFileLines(
                Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"),
                Pattern.compile("setTitle\\([^)]*3D Harekat Odası"));
        if (!hardcodedTitleHits.isEmpty()) {
            defects.add(new DefectEntry(
                    "STAGE_TITLE_HARDCODED_TR",
                    "N1/N2_STAGE_TITLE", "MEDIUM", "DEFECT_PRESENT",
                    "src/main/java/com/vatan/ui/fx/VatanFxApplication.java",
                    "Hardcoded Turkish stage title in " + hardcodedTitleHits.size() + " call site(s): " + hardcodedTitleHits,
                    "M4"
            ));
        }
        if (!bareFormatHits.isEmpty()) {
            defects.add(new DefectEntry(
                    "LOCALE_LESS_STRING_FORMAT",
                    "T_LOCALE_FORMAT", "LOW", "DEFECT_PRESENT",
                    String.join("; ", bareFormatHits),
                    "Locale-less String.format(\"...\") call(s) found in src/main/java: " + bareFormatHits.size(),
                    "M4"
            ));
        }

        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        Map<String, Object> matrix = new LinkedHashMap<>();
        matrix.put("task", "M2-C");
        matrix.put("elapsedMs", elapsedMs);
        matrix.put("guiCount", guiResults.size());
        matrix.put("guiResults", guiResults);
        matrix.put("negativeCounterExamples", negativeChecks);
        matrix.put("cliCount", cliResults.size());
        matrix.put("cliResults", cliResults);
        matrix.put("v3Unreachable17Count", unreachable17.size());
        matrix.put("v3Unreachable17", unreachable17);
        matrix.put("staticBareCaseCount", bareCaseHits.size());
        matrix.put("staticBareCaseHits", bareCaseHits);
        matrix.put("staticBareStringFormatCount", bareFormatHits.size());
        matrix.put("staticBareStringFormatHits", bareFormatHits);
        matrix.put("hardcodedStageTitleHits", hardcodedTitleHits);

        Map<String, Object> catalogJson = new LinkedHashMap<>();
        catalogJson.put("task", "M2-C");
        catalogJson.put("defectCount", defects.size());
        catalogJson.put("defects", defects);

        MAPPER.writerWithDefaultPrettyPrinter().writeValue(outDir.resolve("m2c_screen_locale_matrix.json").toFile(), matrix);
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(outDir.resolve("m2c_defect_catalog.json").toFile(), catalogJson);
        Files.writeString(outDir.resolve("m2c_defect_catalog.md"), buildCatalogMarkdown(defects, unreachable17, bareCaseHits, bareFormatHits, elapsedMs), StandardCharsets.UTF_8);

        deleteTree(workRoot);
        System.out.println("M2-C DONE in " + elapsedMs + " ms | defects=" + defects.size()
                + " | bareCase=" + bareCaseHits.size() + " | bareFormat=" + bareFormatHits.size()
                + " | unreachable17=" + unreachable17.size());
    }

    private static ScreenSurfaceProbe.ScreenProbeReport sanitizeReport(ScreenSurfaceProbe.ScreenProbeReport r) {
        return new ScreenSurfaceProbe.ScreenProbeReport(
                ScreenSurfaceProbe.sanitizeText(r.requestedSurfaceId()),
                ScreenSurfaceProbe.sanitizeText(r.detectedSurfaceId()),
                r.surfaceMatched(),
                ScreenSurfaceProbe.sanitizeText(r.stageTitle()),
                r.sceneWidth(),
                r.sceneHeight(),
                r.activeLanguage(),
                r.osLocale(),
                r.fileEncoding(),
                r.visibleHeadings().stream().map(ScreenSurfaceProbe::sanitizeText).toList(),
                r.visibleButtonsCount(),
                r.reachableButtonsCount(),
                r.focusOwnerClass(),
                r.readingPane(),
                r.clippedNodes(),
                r.languageLeaks(),
                r.unreachableButtons()
        );
    }

    private static List<Map<String, Object>> auditUnreachable17() throws Exception {
        String resourcePath = "/fixtures/screens/v3_screen_inventory.json";
        JsonNode root;
        try (java.io.InputStream is = M2CScreenAndLocaleRunner.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalStateException("Missing classpath screen inventory resource: " + resourcePath);
            }
            root = MAPPER.readTree(is);
        }
        String fxSrc = Files.readString(Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"), StandardCharsets.UTF_8);
        List<Map<String, Object>> out = new ArrayList<>();
        for (JsonNode n : root.path("unreachableWithoutGuiInput")) {
            String id = n.path("id").asText();
            String kind = n.path("kind").asText();
            String expectedSymbol = n.path("expectedSymbol").asText("");
            String reason = n.path("reason").asText();
            boolean isHostEnv = "host_env".equals(kind);
            boolean presentInSource = !isHostEnv && !expectedSymbol.isBlank() && fxSrc.contains(expectedSymbol);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", id);
            row.put("status", "DOĞRULANMADI");
            row.put("kind", kind);
            row.put("expectedSymbol", expectedSymbol);
            row.put("confirmedInSource", isHostEnv ? "host_env" : String.valueOf(presentInSource));
            row.put("reason", reason);
            out.add(row);
        }
        return out;
    }

    private static List<String> scanMainJava(Pattern pattern) throws Exception {
        List<String> hits = new ArrayList<>();
        try (var stream = Files.walk(Path.of("src/main/java"))) {
            for (Path p : stream.filter(f -> f.toString().endsWith(".java")).sorted().toList()) {
                String rel = p.toString().replace('\\', '/');
                List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
                for (int i = 0; i < lines.size(); i++) {
                    String line = lines.get(i);
                    Matcher m = pattern.matcher(line);
                    if (m.find()) {
                        hits.add(rel + ":" + (i + 1) + " -> " + line.trim());
                    }
                }
            }
        }
        return hits;
    }

    private static List<String> scanFileLines(Path file, Pattern pattern) throws Exception {
        List<String> hits = new ArrayList<>();
        String rel = file.toString().replace('\\', '/');
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (pattern.matcher(line).find()) {
                hits.add(rel + ":" + (i + 1) + " -> " + line.trim());
            }
        }
        return hits;
    }

    private static String buildCatalogMarkdown(
            List<DefectEntry> defects, List<Map<String, Object>> unreachable17,
            List<String> bareCaseHits, List<String> bareFormatHits, long elapsedMs) {
        StringBuilder sb = new StringBuilder();
        sb.append("# M2-C Defect & Unverified Surface Catalog\n\n");
        sb.append("- Elapsed: ").append(elapsedMs).append(" ms\n");
        sb.append("- Bare `.toLowerCase()`/`.toUpperCase()` in `src/main/java`: ").append(bareCaseHits.size()).append("\n");
        sb.append("- Locale-less `String.format(\"...\")` in `src/main/java`: ").append(bareFormatHits.size()).append("\n");
        sb.append("- Cataloged defects (NOT fixed in M2-C): ").append(defects.size()).append("\n\n");
        sb.append("## Defects (DEFECT_PRESENT)\n\n");
        sb.append("| ID | Category | Severity | Owner | Location | Evidence |\n|---|---|---|---|---|---|\n");
        for (DefectEntry d : defects) {
            sb.append("| ").append(d.id).append(" | ").append(d.category).append(" | ").append(d.severity)
                    .append(" | ").append(d.ownerMilestone).append(" | `").append(d.location).append("` | ")
                    .append(d.evidence.replace("|", "/")).append(" |\n");
        }
        sb.append("\n## V3 Unreachable Surfaces (17 — DOĞRULANMADI)\n\n");
        for (Map<String, Object> r : unreachable17) {
            String sym = String.valueOf(r.getOrDefault("expectedSymbol", ""));
            String locLabel = sym.isBlank() ? String.valueOf(r.get("kind")) : (r.get("kind") + ":" + sym);
            sb.append("- `").append(r.get("id")).append("` (`").append(locLabel)
                    .append("`, confirmed=").append(r.get("confirmedInSource")).append("): ")
                    .append(r.get("reason")).append("\n");
        }
        return sb.toString();
    }

    private record RunOutput(int exitCode, boolean timedOut, String stdout, String stderr) {}

    private static RunOutput runProcess(List<String> cmd, String stdinText, long timeoutSec) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        Process p = pb.start();
        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        Thread tOut = pump(p.getInputStream(), outBuf);
        Thread tErr = pump(p.getErrorStream(), errBuf);
        if (stdinText != null) {
            try (OutputStream os = p.getOutputStream()) {
                os.write(stdinText.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }
        } else {
            p.getOutputStream().close();
        }
        boolean finished = p.waitFor(timeoutSec, TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(5, TimeUnit.SECONDS);
        }
        tOut.join(2000);
        tErr.join(2000);
        return new RunOutput(
                finished ? p.exitValue() : -1,
                !finished,
                outBuf.toString(StandardCharsets.UTF_8),
                errBuf.toString(StandardCharsets.UTF_8)
        );
    }

    private static Thread pump(InputStream is, ByteArrayOutputStream buf) {
        Thread t = new Thread(() -> {
            try {
                is.transferTo(buf);
            } catch (Exception ignored) {}
        });
        t.setDaemon(true);
        t.start();
        return t;
    }

    private static String tail(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(s.length() - max);
    }

    private static void deleteTree(Path root) {
        try (var stream = Files.walk(root)) {
            stream.sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }
}
