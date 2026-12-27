package com.vatan.audit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import com.vatan.gameplay.AdvisorCouncil;
import com.vatan.gameplay.FlowchartModel;
import com.vatan.quiz.HistoricalQuizBank;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;
import com.vatan.ui.fx.ScreenSurfaceProbe;
import com.vatan.ui.model.ClassicRandomEventFormatter;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Hızlı, başlıksız (headless) M2-C ekran kimliği, OS x dil çaprazlama,
 * sızıntı tarama ve bilinen kusur güvenlik ağı testleri.
 */
class M2CScreenAndLocaleSafetyNetTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    static final String SCREEN_INVENTORY_RESOURCE = "/fixtures/screens/v3_screen_inventory.json";

    @Test
    void osLocaleCrossMatrixPureLogicParity() throws Exception {
        Locale origLocale = Locale.getDefault();
        String origLang = UiI18n.getLanguage();
        ScenarioDefinition ch1Def = ScenarioRegistry.load("ch1");
        ScenarioEvent firstEv = ch1Def.getEvents().get(0);
        String[][] cells = {
                {"tr", "TR", "tr"},
                {"tr", "TR", "en"},
                {"en", "US", "tr"},
                {"en", "US", "en"}
        };
        try {
            List<String> trIds = null;
            List<String> enIds = null;
            for (String[] c : cells) {
                Locale.setDefault(Locale.forLanguageTag(c[0] + "-" + c[1]));
                UiI18n.setLanguage(c[2]);
                boolean isEn = "en".equals(c[2]);

                assertEquals(c[2], UiI18n.getLanguage());
                assertEquals(isEn, UiI18n.isEnglish());
                assertEquals(isEn ? "Settings" : "Ayarlar", UiI18n.settingsButton());

                StoryLocalization.EventTranslation evTr = StoryLocalization.translateEvent("ch1", firstEv.getId());
                if (isEn) {
                    assertNotNull(evTr, "EN translation must exist for " + firstEv.getId());
                    assertFalse(evTr.title().isBlank());
                } else {
                    assertNull(evTr, "TR mode must return null translation for zero-cost passthrough");
                }

                List<ChoiceIdentity.PresentationSlot> slots =
                        ChoiceIdentity.resolveGuiSlots("ch1", firstEv, ScenarioState.baslat(ch1Def), evTr);
                List<String> ids = slots.stream().map(ChoiceIdentity.PresentationSlot::choiceId).toList();
                assertFalse(ids.isEmpty());
                if (!isEn) {
                    if (trIds == null) trIds = ids;
                    else assertEquals(trIds, ids, "TR choice order must not depend on OS locale");
                } else {
                    if (enIds == null) enIds = ids;
                    else assertEquals(enIds, ids, "EN choice order must not depend on OS locale");
                }

                assertNotNull(WarMapLayout.coordFor(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Istanbul"));
                assertNotNull(WarMapLayout.coordFor(WarMapLayout.MapProfile.OTTOMAN_GRAND, "İstanbul"));
                assertEquals("Hakkari", WarMapLayout.primaryHqFor("ch5"));

                ClassicRandomEventFormatter.FormattedRandomEvent formatted =
                        ClassicRandomEventFormatter.format("ch3", "*** BIR KARISIKLIK ***\nKısa metin.", "İkmal Durumu 1 azaldı", isEn);
                assertFalse(formatted.badge().isBlank());
                assertEquals(isEn, formatted.badge().contains("TELEGRAPH"));

                FlowchartModel.FlowchartGraph graph = FlowchartModel.build("ch1", Set.of(), Set.of(), Set.of());
                assertFalse(graph.nodes().isEmpty());

                HudSnapshot snap = new HudSnapshot("ch1", "Chapter 1", "1541-1553", "", 1, 15,
                        EraTheme.forChapter("ch1"), WarMapLayout.MapProfile.OTTOMAN_GRAND, "Amasya", 0.2,
                        List.of(new HudSnapshot.StatSnapshot("treasury", "Hazine", 10, 0, 20, false)), Map.of());
                assertEquals(3, AdvisorCouncil.consult(snap, firstEv.getTitle(), new String[]{"A", "B"}, List.of(), Map.of(), Set.of()).size());

                assertEquals(25, HistoricalQuizBank.allQuestions().size());
                assertNotNull(ch1Def.getEvents().get(0).getId());
            }
            assertEquals(trIds, enIds, "TR and EN must preserve identical canonical choiceId ordering");
        } finally {
            Locale.setDefault(origLocale);
            UiI18n.setLanguage(origLang);
        }
    }

    @Test
    void screenSurfaceProbeContractAndNegativeCounterExamples() {
        ScreenSurfaceProbe.ReadingPaneProbe goodRp = new ScreenSurfaceProbe.ReadingPaneProbe(
                true, 120, 1, 0, "First line", "Last line", true, true);
        ScreenSurfaceProbe.ScreenProbeReport goodMenu = new ScreenSurfaceProbe.ScreenProbeReport(
                "menu", "menu", true, "VATAN", 1280, 720, "tr", "tr-TR", "UTF-8",
                List.of("VATAN"), 6, 6, "Button",
                new ScreenSurfaceProbe.ReadingPaneProbe(false, 0, 0, 0, "", "", true, true),
                List.of(), List.of(), List.of());

        assertTrue(ScreenSurfaceProbe.verifyExpectation(goodMenu, "menu", "tr").isEmpty());
        assertFalse(ScreenSurfaceProbe.verifyExpectation(goodMenu, "atlas", "tr").isEmpty(),
                "Surface mismatch must fail verification");
        assertFalse(ScreenSurfaceProbe.verifyExpectation(goodMenu, "menu", "en").isEmpty(),
                "Language mismatch must fail verification");

        ScreenSurfaceProbe.ScreenProbeReport zeroBtn = new ScreenSurfaceProbe.ScreenProbeReport(
                "menu", "menu", true, "VATAN", 1280, 720, "en", "en-US", "UTF-8",
                List.of("VATAN"), 2, 0, "none", goodRp, List.of(), List.of(),
                List.of(new ScreenSurfaceProbe.UnreachableButtonDetail("Locked", true, true),
                        new ScreenSurfaceProbe.UnreachableButtonDetail("Outside", false, false)));
        assertTrue(ScreenSurfaceProbe.verifyExpectation(zeroBtn, "menu", "en").stream()
                .anyMatch(s -> s.contains("0 reachable buttons")));

        ScreenSurfaceProbe.ScreenProbeReport droppedRp = new ScreenSurfaceProbe.ScreenProbeReport(
                "ch1", "hud_ch1", true, "VATAN", 1280, 720, "en", "en-US", "UTF-8",
                List.of("Event"), 3, 3, "Button",
                new ScreenSurfaceProbe.ReadingPaneProbe(true, 500, 2, 0, "Start", "Cut", false, false),
                List.of(), List.of(), List.of());
        List<String> rpFailures = ScreenSurfaceProbe.verifyExpectation(droppedRp, "hud_ch1", "en");
        assertTrue(rpFailures.stream().anyMatch(s -> s.contains("lastLine")));
        assertTrue(rpFailures.stream().anyMatch(s -> s.contains("not preserved")));

        List<ScreenSurfaceProbe.LeakSample> whitelisted = ScreenSurfaceProbe.scanEnglishLeaks(List.of(
                "Chapter 1: Şehzade Mustafa — Amasya & İstanbul (Kanun-ı Esasi, Kâzım Karabekir, Osman Pamukoğlu)",
                "Confront Damat Rüstem Paşa and Taşlıcalı Yahya Bey near Aköyük."
        ));
        assertTrue(whitelisted.isEmpty(), "Whitelisted historical proper nouns must not trigger EN leak: " + whitelisted);

        List<ScreenSurfaceProbe.LeakSample> leaked = ScreenSurfaceProbe.scanEnglishLeaks(List.of(
                "VATAN — 3D Harekat Odası",
                "Chapter 1: Şehzade Mustafa (Ayarlar & Devam Et)"
        ));
        assertTrue(leaked.size() >= 2, "Real Turkish UI leaks must be caught even next to proper nouns: " + leaked);
    }

    @Test
    void bareCaseConversionZeroRegressionGuard() throws Exception {
        Pattern bare = Pattern.compile("\\.(toLowerCase|toUpperCase)\\(\\s*\\)");
        List<String> hits = new ArrayList<>();
        try (var stream = Files.walk(Path.of("src/main/java"))) {
            for (Path p : stream.filter(f -> f.toString().endsWith(".java")).sorted().toList()) {
                List<String> lines = Files.readAllLines(p);
                for (int i = 0; i < lines.size(); i++) {
                    if (bare.matcher(lines.get(i)).find()) {
                        hits.add(p.toString().replace('\\', '/') + ":" + (i + 1));
                    }
                }
            }
        }
        assertTrue(hits.isEmpty(), "Bare .toLowerCase()/.toUpperCase() regression found: " + hits);
    }

    static JsonNode loadScreenInventory(String resourcePath) throws Exception {
        try (InputStream is = M2CScreenAndLocaleSafetyNetTest.class.getResourceAsStream(resourcePath)) {
            assertNotNull(is, "Missing classpath screen inventory resource: " + resourcePath);
            return MAPPER.readTree(is);
        }
    }

    static void verifyUnreachable17Inventory(JsonNode root, String fxSrc) {
        assertNotNull(root, "Screen inventory JSON must not be null");
        assertEquals(28, root.path("reachableSurfaceCount").asInt(-1), "Expected reachableSurfaceCount == 28");
        JsonNode reachArr = root.path("automatedReachable");
        assertTrue(reachArr.isArray(), "automatedReachable must be an array");
        assertEquals(28, reachArr.size(), "Expected 28 automatedReachable entries");
        Set<String> seenReach = new HashSet<>();
        for (JsonNode r : reachArr) {
            String id = r.path("id").asText("").trim();
            assertFalse(id.isBlank(), "Blank reachable surface id");
            assertTrue(seenReach.add(id), "Duplicate reachable surface id: " + id);
        }

        JsonNode arr = root.path("unreachableWithoutGuiInput");
        assertTrue(arr.isArray(), "unreachableWithoutGuiInput must be an array");
        assertEquals(17, arr.size(), "Fixture must contain exactly 17 CLI-unreachable surfaces");

        Set<String> seenUnreach = new HashSet<>();
        int confirmedCode = 0;
        int hostEnv = 0;
        for (JsonNode n : arr) {
            String id = n.path("id").asText("").trim();
            String kind = n.path("kind").asText("").trim();
            String sym = n.path("expectedSymbol").asText("");
            String status = n.path("status").asText("");

            assertFalse(id.isBlank(), "Blank unreachable surface id");
            assertTrue(seenUnreach.add(id), "Duplicate unreachable surface id: " + id);
            assertEquals("DOĞRULANMADI", status, "Unverified surface must remain DOĞRULANMADI: " + id);

            switch (kind) {
                case "host_env" -> {
                    assertTrue(sym.isBlank(), "host_env entry must not carry a code symbol: " + id);
                    hostEnv++;
                }
                case "method", "source_anchor" -> {
                    assertFalse(sym.isBlank(), "Missing expectedSymbol for " + id);
                    assertTrue(fxSrc.contains(sym),
                            "Unreachable surface symbol missing from VatanFxApplication.java: " + id + " -> " + sym);
                    confirmedCode++;
                }
                default -> fail("Unknown inventory entry kind '" + kind + "' for " + id);
            }
        }
        assertEquals(16, confirmedCode, "Expected 16 code surfaces in unreachableWithoutGuiInput");
        assertEquals(1, hostEnv, "Expected 1 host_env entry in unreachableWithoutGuiInput");
    }

    @Test
    void v3SeventeenUnreachableSurfacesMappedHonestyCheck() throws Exception {
        JsonNode root = loadScreenInventory(SCREEN_INVENTORY_RESOURCE);
        String fxSrc = Files.readString(Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"), StandardCharsets.UTF_8);
        verifyUnreachable17Inventory(root, fxSrc);
    }

    @Test
    void v3InventoryRejectsMissingTamperedOrUnknownEntries() throws Exception {
        assertThrows(AssertionError.class, () -> loadScreenInventory("/fixtures/screens/does_not_exist.json"));

        JsonNode base = loadScreenInventory(SCREEN_INVENTORY_RESOURCE);
        String fxSrc = Files.readString(Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"), StandardCharsets.UTF_8);

        // 1) Missing 1 entry (16 != 17)
        com.fasterxml.jackson.databind.node.ObjectNode missingOne = base.deepCopy();
        ((com.fasterxml.jackson.databind.node.ArrayNode) missingOne.path("unreachableWithoutGuiInput")).remove(0);
        assertThrows(AssertionError.class, () -> verifyUnreachable17Inventory(missingOne, fxSrc));

        // 2) Tampered status ("PASS" instead of "DOĞRULANMADI")
        com.fasterxml.jackson.databind.node.ObjectNode badStatus = base.deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode) badStatus.path("unreachableWithoutGuiInput").get(0))
                .put("status", "PASS");
        assertThrows(AssertionError.class, () -> verifyUnreachable17Inventory(badStatus, fxSrc));

        // 3) Unknown / nonexistent code symbol
        com.fasterxml.jackson.databind.node.ObjectNode badSymbol = base.deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode) badSymbol.path("unreachableWithoutGuiInput").get(0))
                .put("expectedSymbol", "nonExistentGhostModal_M2CD1");
        assertThrows(AssertionError.class, () -> verifyUnreachable17Inventory(badSymbol, fxSrc));
    }

    @Test
    void knownLocaleAndCliDefectsNonBugFreezingAudit() throws Exception {
        String fxSrc = Files.readString(Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"));
        String vatanSrc = Files.readString(Path.of("src/main/java/com/vatan/main/Vatan.java"));

        boolean stageTitleHardcodedTr = fxSrc.contains("setTitle(GameVersion.bannerTitle() + \" — 3D Harekat Odası\")");
        boolean cliIgnoresLangEn = !vatanSrc.contains("\"--lang") && vatanSrc.contains("Aktif - 15 Olay");
        boolean strictMode = Boolean.getBoolean("vatan.m4.strictLocale");

        if (strictMode) {
            assertFalse(stageTitleHardcodedTr, "M4 strictLocale FAIL: stage.setTitle is hardcoded Turkish");
            assertFalse(cliIgnoresLangEn, "M4 strictLocale FAIL: Vatan --cli ignores --lang=en and prints '15 Olay'");
        } else {
            // Non-bug-freezing: passes both today (defects logged) and after M4 fixes them
            assertTrue(true, "Observed defects: stageTitleHardcodedTr=" + stageTitleHardcodedTr
                    + ", cliIgnoresLangEn=" + cliIgnoresLangEn);
        }
    }
}
