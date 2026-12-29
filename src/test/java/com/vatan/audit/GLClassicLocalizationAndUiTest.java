package com.vatan.audit;

import com.vatan.chapters.ch3.Chapter3_01;
import com.vatan.chapters.ch5.Chapter5Events;
import com.vatan.chapters.ch5.Chapter5_01;
import com.vatan.core.CliGameUI;
import com.vatan.core.DevAccessPolicy;
import com.vatan.core.GameUI;
import com.vatan.core.Olay;
import com.vatan.main.Vatan;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;
import com.vatan.ui.model.ClassicRandomEventFormatter;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GLClassicLocalizationAndUiTest {

    private final String priorLanguage = UiI18n.getLanguage();
    private final GameUI priorUi = GameUI.getActive();

    @AfterEach
    void resetLang() {
        UiI18n.setLanguage(priorLanguage);
        GameUI.setActive(priorUi);
    }

    @Test
    void all65Ch3And17Ch5EventsHaveEnglishChoiceAndPromptTranslations() throws Exception {
        UiI18n.setLanguage("en");
        List<Olay<?>> all = new java.util.ArrayList<>();
        all.addAll(Vatan.chapter3OlaylariniOlustur().subList(0, 65));
        all.addAll(Vatan.chapter5OlaylariniOlustur().subList(0, 17));
        assertEquals(82, all.size());
        // Many legacy choices are assigned only inside oynat(), and depend on the route.
        // Inspect every alternative literal, not just the arrays built by the constructors.
        Pattern arrays = Pattern.compile("new\\s+String\\s*\\[\\s*]\\s*\\{(.*?)\\}", Pattern.DOTALL);
        Pattern literal = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");
        Set<String> unique = new HashSet<>();
        for (Olay<?> ev : all) {
            String source = Files.readString(Path.of("src/main/java",
                    ev.getClass().getName().replace('.', '/') + ".java"), StandardCharsets.UTF_8);
            List<String[]> variants = arrays.matcher(source).results().map(block ->
                    literal.matcher(block.group(1)).results().map(m -> m.group(1).translateEscapes())
                            .toArray(String[]::new)).toList();
            assertFalse(variants.isEmpty(), ev.getClass().getName());
            for (String[] choices : variants) {
                verifyChoices(ev, choices);
                for (String choice : choices) unique.add(ev.getClass().getPackageName() + "/" + choice.trim());
            }
            if (ev.getCevaplar() != null) verifyChoices(ev, ev.getCevaplar());
        }
        assertEquals(510 + 78, unique.size(), "Check all unique choices in both protected chapters");
    }

    private static void verifyChoices(Olay<?> ev, String[] rawChoices) {
            StoryLocalization.ClassicPromptLocalization loc =
                    StoryLocalization.localizeClassicEventPrompt(ev.getClass().getSimpleName(), ev.getMetin(), rawChoices);
            assertNotNullOrBlank(loc.title(), "Missing EN title for " + ev.getClass().getSimpleName());
            assertNotNullOrBlank(loc.text(), "Missing EN text for " + ev.getClass().getSimpleName());
            assertEquals(rawChoices.length, loc.choices().length, "Choice count mismatch for " + ev.getClass().getSimpleName());
            for (int i = 0; i < rawChoices.length; i++) {
                String tr = rawChoices[i].trim();
                String en = loc.choices()[i].trim();
                assertFalse(en.isBlank(), "Blank EN choice for " + ev.getClass().getSimpleName() + "[" + i + "]");
                assertNotEquals(tr, en, "Untranslated choice for " + ev.getClass().getSimpleName() + "[" + i + "]: " + tr);
            }
    }

    @Test
    void cliGameUiSharesLocalizedCh3AndCh5ChoicesInEnglish() {
        PrintStream orig = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            UiI18n.setLanguage("en");
            System.setOut(new PrintStream(buf, true, StandardCharsets.UTF_8));
            GameUI.setActive(CliGameUI.INSTANCE);
            new Chapter3_01().soruSor();
            new Chapter5_01().soruSor();
        } finally {
            System.setOut(orig);
        }
        String out = buf.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("Return to Istanbul"), "Ch3_01 CLI must show English choice");
        assertTrue(out.contains("Iraqi border"), "Ch5_01 CLI must show English choice 1");
        assertFalse(out.contains("Vatanın bağrına dönme vaktidir"), "No raw TR Ch3_01 choice in EN CLI");
        assertFalse(out.contains("Ankara'dan destek isteyelim"), "No raw TR Ch5_01 choice in EN CLI");
    }

    @Test
    void mapLabelsAndNotesUseTheSelectedLanguageWithoutRenamingRegionKeys() {
        UiI18n.setLanguage("en");
        assertEquals("Hakkari Brigade", StoryLocalization.translateDisplayTerm("Hakkari Tugayı"));
        assertEquals("Northern Iraq Border", StoryLocalization.translateDisplayTerm("Kuzey Irak Sınırı"));
        assertEquals("Gallipoli (Canakkale)", StoryLocalization.translateDisplayTerm("Çanakkale"));
        for (var profile : WarMapLayout.MapProfile.values()) {
            HistoricalGazetteer.placesFor(profile).forEach((key, place) -> {
                assertEquals(key, place.key());
                String note = StoryLocalization.translateOverlayText("atlasNotes", key, "");
                assertFalse(note.isBlank(), key);
                assertNotEquals(place.historicalNote(), note, key);
            });
        }
        UiI18n.setLanguage("tr");
        assertEquals("Hakkari Tugayı", StoryLocalization.translateDisplayTerm("Hakkari Tugayı"));
        assertEquals("Özgün metin", StoryLocalization.translateOverlayText("atlasNotes", "Hakkari", "Özgün metin"));
    }

    @Test
    void displayTermsAndCh5RandomEventsTranslateInEnglish() {
        UiI18n.setLanguage("en");
        assertEquals("Hakkari Brigade", StoryLocalization.translateDisplayTerm("Hakkari Tugayı"));
        assertEquals("Local Public", StoryLocalization.translateDisplayTerm("Bölge Halkı"));
        assertEquals("Commando Company Commander", StoryLocalization.translateDisplayTerm("Komando Bölük Komutanı"));
        assertEquals("Intelligence Lieutenant", StoryLocalization.translateDisplayTerm("İstihbaratçı Teğmen"));

        ClassicRandomEventFormatter.FormattedRandomEvent ev =
                ClassicRandomEventFormatter.format("ch5", new Chapter5Events(2).getMetin(), "TSK Gücü: 10 | Moral: 12\nPkk Gücü 2 arttı", true);
        assertEquals("Intelligence Lieutenant", ev.speaker());
        assertFalse(ev.body().contains("muhbirlerimiz"), "Ch5 random event body must be translated in EN");
        assertTrue(ev.effects().stream().anyMatch(e -> e.contains("increased")), "Effect verbs must translate in EN");
    }

    @Test
    void rootStackPlacesToastAndPulseBelowCinematicAndModalLayer() throws Exception {
        String fx = Files.readString(Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"), StandardCharsets.UTF_8);
        int lineStart = fx.indexOf("rootStack = new StackPane(");
        assertTrue(lineStart > 0);
        String line = fx.substring(lineStart, fx.indexOf(");", lineStart));
        assertTrue(line.contains("toastLayer") && line.contains("pulseStack"));
        assertTrue(line.indexOf("toastLayer") < line.indexOf("cinematicOverlay"), "toastLayer must sit below cinematicOverlay");
        assertTrue(line.indexOf("pulseStack") < line.indexOf("modalLayer"), "pulseStack must sit below modalLayer");
        assertFalse(DevAccessPolicy.isDevProbeCliAllowed(true, false));
        assertFalse(DevAccessPolicy.isDevProbeCliAllowed(false, true));
    }

    private static void assertNotNullOrBlank(String s, String msg) {
        assertTrue(s != null && !s.isBlank(), msg);
    }
}
