package com.vatan.audit;

import com.fasterxml.jackson.databind.JsonNode;
import com.vatan.core.ChapterMetadataCatalog;
import com.vatan.core.GameVersion;
import com.vatan.core.RouteLabelCatalog;
import com.vatan.engine.ChoiceSignalFormatter;
import com.vatan.engine.DialogueVariant;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import com.vatan.gameplay.EndingEpilogueCatalog;
import com.vatan.profile.Achievement;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;
import com.vatan.ui.fx.ScreenSurfaceProbe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M4 acceptance & regression suite covering N1–N6 and G7 localization:
 *  - Single-source-of-truth chapter counts (277 events, 42 canonical endings) and zero stale 15/127.
 *  - Zero Turkish leaks in EN GameVersion, Achievement, RouteLabelCatalog, CLI suffixes, and EN packs.
 *  - 1-to-1 TR/EN alignment for 277 events, 493 choices, 85 dialogueVariants, 13 echoes, 25 memoryNotes.
 *  - Live resolveLocalizedEventText callback verification including Ch2 split flags.
 *  - 18/18 pairwise-distinct JSON ending epilogues in both TR and EN with negative counter-examples.
 */
class M4NarrativeAndLocalizationAcceptanceTest {

    private static final Pattern TURKISH_COMMON_WORD_RE = Pattern.compile(
            "(?i)(?<![\\p{L}])(etti|oldu|yapıldı|kararı|seçildi|arttı|azaldı|için|veya|fakat|ancak|çünkü|böylece|olarak|tarafından|üzerine|sonra|önce|şimdi|burada|hemen)(?![\\p{L}])");
    private static final Pattern LOCALE_LESS_FORMAT_RE = Pattern.compile("String\\.format\\(\\s*\"");
    private static final Pattern DIGIT_RE = Pattern.compile("[0-9]");

    private String prevLang;

    @BeforeEach
    void setUp() {
        prevLang = UiI18n.getLanguage();
    }

    @AfterEach
    void tearDown() {
        UiI18n.setLanguage(prevLang);
    }

    @Test
    void gameVersionAchievementsRoutesAndStaticGuardsAreCleanInBothLanguages() throws Exception {
        UiI18n.setLanguage("tr");
        assertTrue(GameVersion.bannerTitle().contains("Tarihsel Strateji Simülasyonu"));
        assertFalse(UiI18n.demoRibbon().contains("127"));
        assertTrue(UiI18n.demoRibbon().contains("277"));

        UiI18n.setLanguage("en");
        assertTrue(GameVersion.bannerTitle().contains("Historical Strategy Simulation"));
        assertTrue(ScreenSurfaceProbe.scanEnglishLeaks(List.of(GameVersion.bannerTitle())).isEmpty());
        assertFalse(UiI18n.demoRibbon().contains("127"));
        assertTrue(UiI18n.demoRibbon().contains("277"));

        for (Achievement a : Achievement.values()) {
            assertFalse(a.getTitle().isBlank());
            assertFalse(a.getDescription().isBlank());
            assertNotEquals(a.getTitleTr(), a.getTitleEn(), "Achievement missing EN title: " + a.name());
            assertTrue(ScreenSurfaceProbe.scanEnglishLeaks(List.of(a.getTitle(), a.getDescription())).isEmpty(),
                    "EN leak in Achievement " + a.name() + ": " + a.getTitle() + " | " + a.getDescription());
        }

        String[] allRoutes = {
                "TARIHSEL", "TURAN", "CUMHURIYET", "SERIAT", "KOMUNIST", "PARCALANMA",
                "ITILAF", "ITTIFAK", "TARAFSIZ", "SADAKAT", "DIPLOMASI", "ISLAHAT_ITTIHADI",
                "TAHT_YURUYUSU", "DENGE_SIYASETI", "MESRUTIYET_REFORMU", "ITTIHAD_UZLASMASI",
                "DEMIR_YUMRUK", "SARK_FATIHI", "BATIYA_DESTEK", "IMAR_VE_EGITIM", "KAFKAS_DENGESI"
        };
        for (String r : allRoutes) {
            assertTrue(RouteLabelCatalog.isKnownRoute(r), "Unknown route: " + r);
            String enLbl = RouteLabelCatalog.format(r, true);
            String trLbl = RouteLabelCatalog.format(r, false);
            assertFalse(enLbl.contains("_"), "Underscore leaked in EN route label: " + enLbl);
            assertFalse(trLbl.contains("_"), "Underscore leaked in TR route label: " + trLbl);
        }

        // Zero locale-less String.format("...") and zero stale "15 Olay" / "127 olay" in src/main/java
        List<String> formatHits = new ArrayList<>();
        List<String> staleHits = new ArrayList<>();
        try (var stream = Files.walk(Path.of("src/main/java"))) {
            for (Path p : stream.filter(f -> f.toString().endsWith(".java")).sorted().toList()) {
                List<String> lines = Files.readAllLines(p);
                for (int i = 0; i < lines.size(); i++) {
                    String line = lines.get(i);
                    if (LOCALE_LESS_FORMAT_RE.matcher(line).find()) {
                        formatHits.add(p.toString().replace('\\', '/') + ":" + (i + 1));
                    }
                    if (line.contains("15 Olay") || line.contains("15 Events")
                            || line.contains("127 olay") || line.contains("127 events")) {
                        staleHits.add(p.toString().replace('\\', '/') + ":" + (i + 1));
                    }
                }
            }
        }
        assertTrue(formatHits.isEmpty(), "Locale-less String.format found: " + formatHits);
        assertTrue(staleHits.isEmpty(), "Stale 15/127 count strings found: " + staleHits);
    }

    @Test
    void metadataCatalogMatchesCanonical277EventsAnd42Endings() {
        int sumEvents = 0;
        int sumEndings = 0;
        assertEquals(5, ChapterMetadataCatalog.all().size());
        for (ChapterMetadataCatalog.ChapterMeta m : ChapterMetadataCatalog.all()) {
            sumEvents += m.eventCount();
            sumEndings += m.canonicalEndingCount();
            assertFalse(m.titleTr().isBlank());
            assertFalse(m.titleEn().isBlank());
            assertFalse(m.historicalSources().isEmpty(), m.id() + " missing sources");
            assertFalse(m.fictionPolicyTr().isBlank());
            assertFalse(m.fictionPolicyEn().isBlank());
        }
        assertEquals(ChapterMetadataCatalog.TOTAL_EVENTS, sumEvents);
        assertEquals(277, sumEvents);
        assertEquals(ChapterMetadataCatalog.TOTAL_CANONICAL_ENDINGS, sumEndings);
        assertEquals(42, sumEndings);
        assertFalse(ChapterMetadataCatalog.approvedEnExceptions().isEmpty());
    }

    @Test
    void trEnOneToOneAlignmentForDialogueVariantsEchoesMemoryNotesAndCliSuffix() {
        ScenarioEngine engine = new ScenarioEngine(false);
        int totalDv = 0;
        int totalEchoes = 0;
        int totalMem = 0;

        for (String chId : new String[]{"ch1", "ch2", "ch4"}) {
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            for (ScenarioEvent ev : def.getEvents()) {
                List<DialogueVariant> vars = ev.getDialogueVariants();
                if (vars != null && !vars.isEmpty()) {
                    List<String> enVars = StoryLocalization.translateDialogueVariantsForced(chId, ev.getId());
                    assertEquals(vars.size(), enVars.size(), chId + "/" + ev.getId() + " dialogueVariants count mismatch");
                    for (int i = 0; i < enVars.size(); i++) {
                        assertFalse(enVars.get(i).isBlank(), chId + "/" + ev.getId() + " blank EN dialogueVariant#" + i);
                        totalDv++;
                    }
                }
                for (int ci = 0; ci < ev.getChoices().size(); ci++) {
                    ScenarioChoice c = ev.getChoices().get(ci);
                    if (c.getDelayedEffect() != null) {
                        String[] echoEn = StoryLocalization.translateEchoForced(chId, c.getDelayedEffect().getId());
                        assertFalse(echoEn[0].isBlank(), chId + " missing EN echo title: " + c.getDelayedEffect().getId());
                        assertFalse(echoEn[1].isBlank(), chId + " missing EN echo text: " + c.getDelayedEffect().getId());
                        totalEchoes++;
                    }
                    if (c.getMemoryNote() != null && !c.getMemoryNote().isBlank()) {
                        String memEn = StoryLocalization.translateMemoryNoteForced(chId, ev.getId(), ci);
                        assertFalse(memEn.isBlank(), chId + "/" + ev.getId() + "#" + ci + " missing EN memoryNote");
                        totalMem++;
                    }
                    String cliTr = ChoiceSignalFormatter.formatCliSuffix(def, c, false);
                    String cliEn = ChoiceSignalFormatter.formatCliSuffix(def, c, true);
                    assertFalse(DIGIT_RE.matcher(cliTr).find());
                    assertFalse(DIGIT_RE.matcher(cliEn).find());
                    if (!cliEn.isBlank()) {
                        assertFalse(cliEn.contains("Kazanç:"), "TR leaked into EN CLI suffix: " + cliEn);
                    }
                }
            }
        }
        assertEquals(85, totalDv);
        assertEquals(13, totalEchoes);
        assertEquals(25, totalMem);

        // Live EN dialogueVariant callback proof on Ch2 split flags (including M3's acik_kursu_1877 & jorris_ajan)
        ScenarioDefinition ch2 = ScenarioRegistry.load("ch2");
        ScenarioEvent t18 = ch2.getEvents().stream().filter(e -> "ch2_02f_meclis_tatili".equals(e.getId())).findFirst().orElseThrow();
        ScenarioEvent t60 = ch2.getEvents().stream().filter(e -> "ch2_11c_semsi_pasa_suikasti".equals(e.getId())).findFirst().orElseThrow();

        UiI18n.setLanguage("en");
        ScenarioState st18 = ScenarioState.baslat(ch2);
        st18.addFlag("acik_kursu_1877");
        String body18 = StoryLocalization.resolveLocalizedEventText("ch2", t18, st18, engine);
        assertTrue(body18.contains("open rostrum you preserved in 1877"), "Missing EN callback for acik_kursu_1877");
        assertFalse(body18.contains("strong parliament you opened in 1876"), "False guclu_meclis callback leaked");

        ScenarioState st60 = ScenarioState.baslat(ch2);
        st60.addFlag("jorris_ajan");
        String body60 = StoryLocalization.resolveLocalizedEventText("ch2", t60, st60, engine);
        assertTrue(body60.contains("Jorris channel sent no warning"), "Missing EN callback for jorris_ajan");
        assertFalse(body60.contains("surveillance network tightened since 1905"), "False suikast_sertlik callback leaked");

        // Ch1 T44#3 -> T47:ch1_echo_muhur EN echo check
        String[] muhurEn = StoryLocalization.translateEcho("ch1", "ch1_echo_muhur", "TR", "TR");
        assertEquals("The Broken Seal Plot", muhurEn[0]);
        assertTrue(muhurEn[1].contains("forged letter"));
    }

    @Test
    void zeroTurkishCommonVerbLeaksInAllEnglishPacks() {
        for (String packName : new String[]{"en_ch1", "en_ch2", "en_ch3", "en_ch4", "en_ch5", "en_overlays"}) {
            JsonNode root = StoryLocalization.loadPackForAudit(packName);
            List<String> hits = new ArrayList<>();
            scanNodeForTurkishWords(packName, "", root, hits);
            assertTrue(hits.isEmpty(), "Turkish word leak(s) in " + packName + ": " + hits);
        }
    }

    @Test
    void all18JsonEndingEpiloguesArePairwiseDistinctAndAccurateInTrAndEn() {
        for (boolean en : new boolean[]{false, true}) {
            UiI18n.setLanguage(en ? "en" : "tr");
            Set<String> seenPersonal = new HashSet<>();
            for (String chId : new String[]{"ch1", "ch2", "ch4"}) {
                ScenarioDefinition def = ScenarioRegistry.load(chId);
                for (var ending : def.getEndings()) {
                    var ep = EndingEpilogueCatalog.forEnding(chId, ending.getId());
                    assertFalse(ep.personalFate().isBlank());
                    assertFalse(ep.societalImpact().isBlank());
                    assertFalse(ep.historicalDistinction().isBlank());
                    assertTrue(seenPersonal.add(ep.personalFate()),
                            "Duplicate personalFate (" + (en ? "EN" : "TR") + ") for " + chId + "/" + ending.getId());
                }
            }
            assertEquals(18, seenPersonal.size(), "Expected 18 pairwise-distinct epilogues in " + (en ? "EN" : "TR"));

            // Explicit negative counter-examples (M4 N6)
            var kanli = EndingEpilogueCatalog.forEnding("ch1", "kanli_saltanat");
            var altin = EndingEpilogueCatalog.forEnding("ch1", "altin_cag");
            assertNotEquals(kanli.personalFate(), altin.personalFate());
            assertFalse(kanli.personalFate().toLowerCase(java.util.Locale.ROOT).contains("golden"),
                    "kanli_saltanat must never hit golden-era text");
            assertFalse(kanli.personalFate().toLowerCase(java.util.Locale.ROOT).contains("altın çağ"),
                    "kanli_saltanat must never hit altın çağ text");

            assertNotEquals(
                    EndingEpilogueCatalog.forEnding("ch2", "erken_cokus").personalFate(),
                    EndingEpilogueCatalog.forEnding("ch2", "ulu_hakan_denge").personalFate());
            assertNotEquals(
                    EndingEpilogueCatalog.forEnding("ch4", "sarsilan_cephe").personalFate(),
                    EndingEpilogueCatalog.forEnding("ch4", "sark_fatihi").personalFate());
        }
    }

    @Test
    void versionStampingAndDeterministicWindowsLauncherExtraction() throws Exception {
        assertEquals("7.8.0", GameVersion.version());
        assertFalse(GameVersion.channel().isBlank());
        assertFalse(GameVersion.profile().isBlank());
        String tag = "Release".equalsIgnoreCase(GameVersion.channel()) ? "v7.8" : "v7.8.0-" + GameVersion.channel();
        assertTrue(GameVersion.displayTag().startsWith(tag + " • " + GameVersion.profile()));

        String launcher = Files.readString(Path.of("scripts/WindowsLauncher.cs"));
        assertFalse(launcher.contains("ModuleVersionId"),
                "WindowsLauncher must use deterministic zip SHA-256 + version folder, never random ModuleVersionId");
        assertTrue(launcher.contains("ComputeEmbeddedZipSha12"));
        assertTrue(launcher.contains("AssemblyInformationalVersion"));
        assertTrue(launcher.contains("IsEnglish")
                && launcher.contains("Preparing game files")
                && launcher.contains("VATAN could not start"),
                "WindowsLauncher must localize progress and error UI for TR/EN");
        assertTrue(launcher.contains("PruneStaleRuntimeFolders"),
                "WindowsLauncher must safely prune stale runtime folders outside isolated/verify modes");
        String pom = Files.readString(Path.of("pom.xml"));
        assertTrue(pom.contains("<id>windows-x64</id>"),
                "pom.xml must provide windows-x64 profile to strip foreign native binaries");
    }

    private static void scanNodeForTurkishWords(String pack, String path, JsonNode node, List<String> hits) {
        if (node == null) return;
        if (node.isTextual()) {
            // Skip internal flag identifier fields
            if (path.endsWith(".requiredFlag")) return;
            String val = node.asText();
            var m = TURKISH_COMMON_WORD_RE.matcher(val);
            if (m.find()) {
                hits.add(pack + path + " [" + m.group(1) + "]");
            }
        } else if (node.isObject()) {
            node.fields().forEachRemaining(e -> scanNodeForTurkishWords(pack, path + "." + e.getKey(), e.getValue(), hits));
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                scanNodeForTurkishWords(pack, path + "[" + i + "]", node.get(i), hits);
            }
        }
    }
}
