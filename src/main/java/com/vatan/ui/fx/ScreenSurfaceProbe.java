package com.vatan.ui.fx;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vatan.ui.UiI18n;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.File;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Salt okunur JavaFX sahne grafiği denetim sondası (GÖREV M2-C).
 * Düzen, görünürlük, odak veya oyun durumunu asla değiştirmez; yalnızca gerçek
 * görünür yüzey kimliğini, okuma paneli son satırını, kırpılma ve EN dil sızıntılarını raporlar.
 */
public final class ScreenSurfaceProbe {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");
    private static final int MAX_CLIPPED_NODES = 40;
    private static final int MAX_LEAK_SAMPLES = 40;
    private static final double BOUND_TOLERANCE_PX = 2.5;

    private static final Pattern TURKISH_DIACRITIC = Pattern.compile("[ğĞşŞıİçÇöÖüÜ]");
    private static final Pattern WINDOWS_USER_PATH = Pattern.compile("(?i)[A-Z]:\\\\Users\\\\[^\\\\\\s\"']+");
    private static final Pattern UNIX_USER_PATH = Pattern.compile("(?i)/(?:home|Users)/[^/\\s\"']+");

    private static final List<String> TURKISH_UI_KEYWORDS = List.of(
            "Bölüm", "Seçimi", "Ayarlar", "Nişanlar", "Harita", "Lejantı",
            "Devam Et", "Ana Menü", "Harekat Odası", "Kayıt", "Gösterge",
            "Divan İstişaresi", "Şema", "Arşiv", "Vekayiname", "Yüz Yirmi Yedi"
    );

    private static final List<String> HISTORICAL_PROPER_NOUN_WHITELIST = List.of(
            "Şehzade", "Paşa", "Kâzım", "Kazım", "Abdülhamid", "İstanbul", "Çanakkale",
            "Hakkâri", "Hakkari", "İkiyaka", "İshak", "Osman", "Pamukoğlu", "Enver",
            "Karabekir", "Mustafa", "Mürzsteg", "Selânik", "Kanun-ı", "Atatürk", "Büyük",
            "VATAN", "Amasya", "Konya", "Erzurum", "Kars", "Sarıkamış", "Yıldız",
            "Harbiye", "Meclis-i", "Mebusan", "Otağ-ı", "Hümayun", "Aköyük",
            "Gürbüz", "Çegan", "Balkaya", "Cilo", "Tuğgeneral", "Şemsi",
            "Taşlıcalı", "Hürrem", "Rüstem", "Süleyman", "Çiller", "Güreş"
    );

    private static final Pattern PROPER_NOUN_PATTERN = buildProperNounPattern();

    public record ReadingPaneProbe(
            boolean present,
            int textLength,
            int pageCount,
            int currentPage,
            String firstLine,
            String lastLine,
            boolean lastLineInViewport,
            boolean allTextPreserved
    ) {}

    public record ClippedNode(
            String nodeClass,
            String textSnippet,
            double minX,
            double minY,
            double maxX,
            double maxY,
            double sceneW,
            double sceneH,
            String reason
    ) {}

    public record LeakSample(
            String surfaceHint,
            String textSnippet,
            String matchedIndicator
    ) {}

    public record UnreachableButtonDetail(
            String textSnippet,
            boolean disabled,
            boolean inBounds
    ) {}

    public record ScreenProbeReport(
            String requestedSurfaceId,
            String detectedSurfaceId,
            boolean surfaceMatched,
            String stageTitle,
            double sceneWidth,
            double sceneHeight,
            String activeLanguage,
            String osLocale,
            String fileEncoding,
            List<String> visibleHeadings,
            int visibleButtonsCount,
            int reachableButtonsCount,
            String focusOwnerClass,
            ReadingPaneProbe readingPane,
            List<ClippedNode> clippedNodes,
            List<LeakSample> languageLeaks,
            List<UnreachableButtonDetail> unreachableButtons
    ) {}

    private ScreenSurfaceProbe() {
    }

    private static Pattern buildProperNounPattern() {
        List<String> sorted = new ArrayList<>(HISTORICAL_PROPER_NOUN_WHITELIST);
        sorted.sort((a, b) -> Integer.compare(b.length(), a.length()));
        StringBuilder sb = new StringBuilder();
        for (String w : sorted) {
            if (sb.length() > 0) sb.append('|');
            sb.append(Pattern.quote(w));
        }
        return Pattern.compile("(?iu)(?<![\\p{L}])(?:" + sb + ")(?:['’][\\p{L}]+)?(?![\\p{L}])");
    }

    public static String normalizeModalTitle(String heading) {
        if (heading == null || heading.isBlank()) return "unknown";
        String cleaned = heading.replaceAll("[^\\p{L}\\p{N}\\s_-]", " ")
                .trim()
                .replaceAll("\\s+", "_");
        if (cleaned.length() > 48) cleaned = cleaned.substring(0, 48);
        return cleaned.isEmpty() ? "unknown" : cleaned.toLowerCase(Locale.ROOT);
    }

    public static String detectActualSurface(
            Node menuOverlay,
            Node hudPane,
            Node atlasPane,
            Node flowchartPane,
            Node introOverlay,
            Node cinematicOverlay,
            Node tutorialOverlay,
            Pane modalLayer,
            String activeChapterId
    ) {
        if (isShown(tutorialOverlay)) return "modal:tutorial";
        if (isShown(cinematicOverlay)) return "cinematic";
        if (isShown(introOverlay)) return "intro";
        if (isShown(modalLayer) && modalLayer.getChildren().stream().anyMatch(ScreenSurfaceProbe::isShown)) {
            List<String> modalHeadings = new ArrayList<>();
            collectHeadings(modalLayer, modalHeadings, 4);
            String title = modalHeadings.isEmpty() ? "unknown" : modalHeadings.get(0);
            return "modal:" + normalizeModalTitle(title);
        }
        if (isShown(menuOverlay)) return "menu";
        if (isShown(flowchartPane)) return "flowchart";
        if (isShown(atlasPane)) return "atlas";
        if (isShown(hudPane)) {
            String ch = (activeChapterId == null || activeChapterId.isBlank())
                    ? "unknown" : activeChapterId.trim().toLowerCase(Locale.ROOT);
            return "hud_" + ch;
        }
        return "unknown";
    }

    public static boolean matchesRequestedSurface(String requestedId, String detectedId) {
        if (requestedId == null || requestedId.isBlank() || detectedId == null) return false;
        String req = requestedId.trim().toLowerCase(Locale.ROOT);
        String det = detectedId.trim().toLowerCase(Locale.ROOT);
        if (req.equals(det)) return true;
        if (req.startsWith("modal:") && det.startsWith("modal:")) {
            return req.equals("modal:*") || det.contains(req.substring(6));
        }
        return switch (req) {
            case "ch1", "ch1-onboarding-preview" -> det.equals("hud_ch1");
            case "ch2" -> det.equals("hud_ch2");
            case "ch3", "ch3-ux-expanded" -> det.equals("hud_ch3");
            case "ch4" -> det.equals("hud_ch4");
            case "ch5" -> det.equals("hud_ch5");
            case "director", "director-reaction" -> det.equals("cinematic");
            case "tutorial" -> det.equals("modal:tutorial");
            case "medals", "settings", "settings-toast", "archive", "quiz", "load", "save",
                 "history", "advisor", "dispatch", "negotiation", "demo-ending", "ending-preview",
                 "ch3-random-preview", "ch5-random-preview" -> det.startsWith("modal:");
            default -> false;
        };
    }

    public static List<String> verifyExpectation(ScreenProbeReport report, String expectedSurfaceId, String expectedLang) {
        List<String> failures = new ArrayList<>();
        if (report == null) {
            failures.add("report is null");
            return failures;
        }
        if (expectedSurfaceId != null && !expectedSurfaceId.isBlank()
                && !matchesRequestedSurface(expectedSurfaceId, report.detectedSurfaceId())) {
            failures.add("surface mismatch: expected=" + expectedSurfaceId + " detected=" + report.detectedSurfaceId());
        }
        if (expectedLang != null && !expectedLang.isBlank()
                && !expectedLang.trim().equalsIgnoreCase(report.activeLanguage())) {
            failures.add("language mismatch: expected=" + expectedLang + " active=" + report.activeLanguage());
        }
        if (report.reachableButtonsCount() <= 0) {
            failures.add("0 reachable buttons on surface=" + report.detectedSurfaceId());
        }
        ReadingPaneProbe rp = report.readingPane();
        if (rp != null && rp.present()) {
            if (!rp.lastLineInViewport()) {
                failures.add("readingPane lastLine not in viewport");
            }
            if (!rp.allTextPreserved()) {
                failures.add("readingPane text not preserved across pagination");
            }
        }
        return failures;
    }

    public static List<LeakSample> scanEnglishLeaks(List<String> visibleTexts) {
        return scanEnglishLeaks("ui", visibleTexts);
    }

    public static List<LeakSample> scanEnglishLeaks(String surfaceHint, List<String> visibleTexts) {
        List<LeakSample> leaks = new ArrayList<>();
        if (visibleTexts == null || visibleTexts.isEmpty()) return leaks;
        String hint = (surfaceHint == null || surfaceHint.isBlank()) ? "ui" : surfaceHint;
        Set<String> seen = new LinkedHashSet<>();
        for (String raw : visibleTexts) {
            if (raw == null || raw.isBlank()) continue;
            String stripped = PROPER_NOUN_PATTERN.matcher(raw).replaceAll(" ");
            String matched = findTurkishIndicator(stripped);
            if (matched != null) {
                String snippet = snippet(raw, 120);
                if (seen.add(snippet + "|" + matched)) {
                    leaks.add(new LeakSample(hint, snippet, matched));
                    if (leaks.size() >= MAX_LEAK_SAMPLES) break;
                }
            }
        }
        return leaks;
    }

    private static String findTurkishIndicator(String text) {
        String lowerTr = text.toLowerCase(TR_LOCALE);
        for (String kw : TURKISH_UI_KEYWORDS) {
            String kwLower = kw.toLowerCase(TR_LOCALE);
            Pattern p = Pattern.compile("(?<![\\p{L}])" + Pattern.quote(kwLower) + "(?![\\p{L}])");
            if (p.matcher(lowerTr).find()) {
                return "keyword:" + kw;
            }
        }
        Matcher m = TURKISH_DIACRITIC.matcher(text);
        if (m.find()) {
            return "diacritic:" + m.group();
        }
        return null;
    }

    static void captureToFile(
            Scene scene,
            Stage stage,
            String outputPath,
            String requestedSurfaceId,
            String activeChapterId,
            Node menuOverlay,
            Node hudPane,
            Node atlasPane,
            Node flowchartPane,
            Node introOverlay,
            Node cinematicOverlay,
            Node tutorialOverlay,
            Pane modalLayer,
            ReadingPane readingPane
    ) {
        try {
            double sceneW = scene == null ? 0.0 : scene.getWidth();
            double sceneH = scene == null ? 0.0 : scene.getHeight();
            String stageTitle = (stage == null || stage.getTitle() == null) ? "" : stage.getTitle();
            String activeLang = UiI18n.getLanguage();
            String osLocale = Locale.getDefault().toLanguageTag();
            String fileEncoding = Charset.defaultCharset().name();
            String focusOwnerClass = (scene == null || scene.getFocusOwner() == null)
                    ? "none" : scene.getFocusOwner().getClass().getSimpleName();

            String detected = detectActualSurface(
                    menuOverlay, hudPane, atlasPane, flowchartPane,
                    introOverlay, cinematicOverlay, tutorialOverlay, modalLayer, activeChapterId);
            boolean matched = matchesRequestedSurface(requestedSurfaceId, detected);

            List<String> headings = new ArrayList<>();
            List<String> visibleTexts = new ArrayList<>();
            List<ClippedNode> clipped = new ArrayList<>();
            List<UnreachableButtonDetail> unreachableButtons = new ArrayList<>();
            int[] btnCounts = {0, 0};

            if (scene != null && scene.getRoot() != null) {
                walkNode(scene.getRoot(), sceneW, sceneH, false, headings, visibleTexts, clipped, unreachableButtons, btnCounts);
            }
            if (!stageTitle.isBlank()) {
                visibleTexts.add(0, stageTitle);
            }

            ReadingPaneProbe rpProbe = probeReadingPane(hudPane, modalLayer, menuOverlay, readingPane, sceneH);
            List<LeakSample> leaks = "en".equalsIgnoreCase(activeLang)
                    ? scanEnglishLeaks(detected, visibleTexts)
                    : List.of();

            ScreenProbeReport report = new ScreenProbeReport(
                    sanitizeText(requestedSurfaceId == null ? "menu" : requestedSurfaceId),
                    sanitizeText(detected),
                    matched,
                    sanitizeText(stageTitle),
                    sceneW,
                    sceneH,
                    activeLang,
                    osLocale,
                    fileEncoding,
                    headings.stream().limit(12).map(ScreenSurfaceProbe::sanitizeText).toList(),
                    btnCounts[0],
                    btnCounts[1],
                    focusOwnerClass,
                    rpProbe,
                    clipped,
                    leaks,
                    unreachableButtons
            );

            File out = new File(outputPath);
            if (out.getParentFile() != null) out.getParentFile().mkdirs();
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(out, report);
            System.err.println("SCREEN_PROBE_SAVED:" + detected);
        } catch (Throwable t) {
            System.err.println("SCREEN_PROBE_ERROR:" + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    private static ReadingPaneProbe probeReadingPane(
            Node hudPane, Pane modalLayer, Node menuOverlay, ReadingPane rp, double sceneH) {
        if (rp == null || !isShown(hudPane) || isShown(menuOverlay) || isShown(modalLayer) || !isShown(rp)) {
            return new ReadingPaneProbe(false, 0, 0, 0, "", "", true, true);
        }
        String full = rp.getText() == null ? "" : rp.getText();
        List<String> pages = rp.getPagesSnapshot();
        String joinedPages = String.join(" ", pages);
        boolean preserved = normalizeWs(full).equals(normalizeWs(joinedPages));
        String displayed = rp.getDisplayedBodyText();
        String[] lines = displayed.isBlank() ? new String[0] : displayed.split("\\R");
        String firstLine = lines.length > 0 ? sanitizeText(snippet(lines[0], 96)) : "";
        String lastLine = lines.length > 0 ? sanitizeText(snippet(lines[lines.length - 1], 96)) : "";
        Bounds b = rp.localToScene(rp.getBoundsInLocal());
        boolean inScene = b == null || b.getMaxY() <= sceneH + 2.0;
        boolean inViewport = rp.isBodyWithinAreaBounds() && inScene;
        return new ReadingPaneProbe(
                true,
                full.length(),
                rp.getPageCount(),
                rp.getCurrentPage(),
                firstLine,
                lastLine,
                inViewport,
                preserved
        );
    }

    private static void walkNode(
            Node node,
            double sceneW,
            double sceneH,
            boolean insideScroll,
            List<String> headings,
            List<String> visibleTexts,
            List<ClippedNode> clipped,
            List<UnreachableButtonDetail> unreachableButtons,
            int[] btnCounts
    ) {
        if (node == null || !node.isVisible() || !node.isManaged()) return;
        String cls = node.getClass().getSimpleName();
        if ("WarMap3DView".equals(cls) || node.getStyleClass().contains("telemetry-badge")) return;

        if (node instanceof Labeled labeled) {
            String txt = labeled.getText();
            if (txt != null && !txt.isBlank()) {
                visibleTexts.add(txt.trim());
                if (headings.size() < 12 && isHeadingNode(labeled)) {
                    String h = snippet(txt.trim(), 96);
                    if (!headings.contains(h)) headings.add(h);
                }
            }
            if (!insideScroll && clipped.size() < MAX_CLIPPED_NODES && sceneW > 0 && sceneH > 0) {
                checkClip(node, txt, sceneW, sceneH, clipped);
            }
        }

        if (node instanceof ButtonBase btn) {
            btnCounts[0]++;
            boolean disabled = btn.isDisabled();
            boolean fits = true;
            Bounds b = btn.localToScene(btn.getBoundsInLocal());
            if (b != null && sceneW > 0 && sceneH > 0) {
                fits = insideScroll
                        ? (b.getWidth() > 0 && b.getHeight() > 0)
                        : (b.getMinX() >= -BOUND_TOLERANCE_PX && b.getMinY() >= -BOUND_TOLERANCE_PX
                        && b.getMaxX() <= sceneW + BOUND_TOLERANCE_PX && b.getMaxY() <= sceneH + BOUND_TOLERANCE_PX);
            }
            if (!disabled && fits) {
                btnCounts[1]++;
            } else if (unreachableButtons.size() < 20) {
                unreachableButtons.add(new UnreachableButtonDetail(
                        sanitizeText(snippet(btn.getText() == null ? "" : btn.getText().trim(), 48)),
                        disabled,
                        fits
                ));
            }
        }

        if (node instanceof ScrollPane sp) {
            walkNode(sp.getContent(), sceneW, sceneH, true, headings, visibleTexts, clipped, unreachableButtons, btnCounts);
            return;
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                walkNode(child, sceneW, sceneH, insideScroll, headings, visibleTexts, clipped, unreachableButtons, btnCounts);
            }
        }
    }

    private static void collectHeadings(Node node, List<String> out, int limit) {
        if (node == null || !node.isVisible() || !node.isManaged() || out.size() >= limit) return;
        if (node instanceof Label lbl && lbl.getText() != null && !lbl.getText().isBlank()) {
            if (isHeadingNode(lbl) || out.isEmpty()) {
                out.add(lbl.getText().trim());
                if (out.size() >= limit) return;
            }
        }
        if (node instanceof Parent p) {
            for (Node c : p.getChildrenUnmodifiable()) {
                collectHeadings(c, out, limit);
                if (out.size() >= limit) return;
            }
        }
    }

    private static boolean isHeadingNode(Labeled lbl) {
        for (String sc : lbl.getStyleClass()) {
            String low = sc.toLowerCase(Locale.ROOT);
            if (low.contains("title") || low.contains("heading") || low.contains("header")) return true;
        }
        return lbl.getFont() != null && lbl.getFont().getSize() >= 15.5;
    }

    private static void checkClip(Node node, String txt, double sceneW, double sceneH, List<ClippedNode> clipped) {
        Bounds b = node.localToScene(node.getBoundsInLocal());
        if (b == null || b.getWidth() <= 0 || b.getHeight() <= 0) return;
        String reason = null;
        if (b.getMaxX() > sceneW + BOUND_TOLERANCE_PX) reason = "right_overflow";
        else if (b.getMaxY() > sceneH + BOUND_TOLERANCE_PX) reason = "bottom_overflow";
        else if (b.getMinX() < -BOUND_TOLERANCE_PX) reason = "left_overflow";
        else if (b.getMinY() < -BOUND_TOLERANCE_PX) reason = "top_overflow";
        if (reason != null) {
            clipped.add(new ClippedNode(
                    node.getClass().getSimpleName(),
                    sanitizeText(snippet(txt == null ? "" : txt.trim(), 72)),
                    round1(b.getMinX()), round1(b.getMinY()),
                    round1(b.getMaxX()), round1(b.getMaxY()),
                    round1(sceneW), round1(sceneH),
                    reason
            ));
        }
    }

    private static boolean isShown(Node n) {
        return n != null && n.isVisible();
    }

    private static String normalizeWs(String s) {
        return s == null ? "" : s.replaceAll("\\s+", " ").trim();
    }

    private static String snippet(String s, int maxLen) {
        if (s == null) return "";
        String oneLine = s.replace('\r', ' ').replace('\n', ' ').trim();
        return oneLine.length() <= maxLen ? oneLine : oneLine.substring(0, maxLen) + "...";
    }

    public static String sanitizeText(String raw) {
        if (raw == null) return "";
        String out = WINDOWS_USER_PATH.matcher(raw).replaceAll("<USER_HOME>");
        out = UNIX_USER_PATH.matcher(out).replaceAll("<USER_HOME>");
        String user = System.getProperty("user.name", "");
        if (!user.isBlank() && user.length() >= 3) {
            out = out.replaceAll("(?i)" + Pattern.quote(user), "<USER>");
        }
        return out;
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
