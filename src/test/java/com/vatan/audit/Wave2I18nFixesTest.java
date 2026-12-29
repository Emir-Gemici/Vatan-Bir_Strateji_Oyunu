package com.vatan.audit;

import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.ui.ClassicTerminal;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;
import com.vatan.ui.fx.ModalOverlayController;
import com.vatan.ui.model.ClassicRandomEventFormatter;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Wave2I18nFixesTest {

    private final String priorLanguage = UiI18n.getLanguage();

    @AfterEach
    void restoreLanguage() {
        UiI18n.setLanguage(priorLanguage);
    }

    @Test
    void creditsContentTranslatesTitleAndBodyWhenEnglish() {
        var tr = ModalOverlayController.creditsContent(false);
        var en = ModalOverlayController.creditsContent(true);

        assertEquals("VATAN — YAPIM EKİBİ", tr.title());
        assertEquals("VATAN — DEVELOPMENT TEAM", en.title());
        assertNotEquals(tr.body(), en.body());
        assertTrue(en.body().contains("Project Lead"));
        assertTrue(en.body().contains("orijinal-v3"));
        assertTrue(en.body().contains("NASA SRTM"));
        assertEquals("Kapat", tr.closeLabel());
        assertEquals("Close", en.closeLabel());
    }

    @Test
    void displayTermsAvoidCyclesAndPreserveAsciiEnglishNames() {
        UiI18n.setLanguage("en");
        assertEquals("Istanbul", StoryLocalization.translateDisplayTerm("Istanbul"));
        assertEquals("Sarikamis", StoryLocalization.translateDisplayTerm("Sarikamis"));
        assertEquals("Sarikamis", StoryLocalization.translateDisplayTerm("Sarıkamış"));
        assertTrue(StoryLocalization.translateOverlayText("atlasNotes", "Kars", "").contains("forty of them under Russian rule"));
        assertTrue(StoryLocalization.englishClassicDispatch(
                "Talabani gibilerin de ses çıkarmaması işi iyice vahim hale sokmuş. Uyuşturucu ve fidyelerle kazandıkları parayla silahlanıyorlar. Ne yazık ki bir şey yapamıyoruz komutanım.")
                .contains("Talabani"));
    }

    @Test
    void amasyaGazetteerDateMatchesHistoricalRecord() {
        var amasya = HistoricalGazetteer.find(WarMapLayout.MapProfile.OTTOMAN_GRAND, "Amasya");
        assertTrue(amasya.historicalNote().contains("1541–1549"));
        assertFalse(amasya.historicalNote().contains("1541–1553"));
    }

    @Test
    void classicTerminalAndRandomEventFormatterHandleDottedTurkishI() {
        UiI18n.setLanguage("en");
        var disaster = ClassicRandomEventFormatter.format("ch3", "*** FACİA OLDU ***\nTest", "", true);
        assertEquals("Sudden Disaster", disaster.headline());

        String missingLoc = ClassicTerminal.english("ch3", "UYARI: Stratejik haritada Çanakkale bulunamadı.");
        assertEquals("Warning — location missing from the strategic map: Gallipoli (Canakkale)", missingLoc);

        String hakimiyet = ClassicTerminal.english("ch3", "Suriye Hakimiyeti: 12");
        assertTrue(hakimiyet.startsWith("Control of Syria"), hakimiyet);
    }

    @Test
    void allThirteenDelayedEchoesProvideEnglishSpeakers() {
        int count = 0;
        for (String chId : new String[]{"ch1", "ch2", "ch4"}) {
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            for (ScenarioEvent ev : def.getEvents()) {
                for (ScenarioChoice c : ev.getChoices()) {
                    if (c.getDelayedEffect() != null) {
                        String sp = StoryLocalization.translateEchoSpeakerForced(chId, c.getDelayedEffect().getId());
                        assertFalse(sp.isBlank(), chId + "/" + c.getDelayedEffect().getId() + " missing EN speaker");
                        count++;
                    }
                }
            }
        }
        assertEquals(13, count);
    }
}
