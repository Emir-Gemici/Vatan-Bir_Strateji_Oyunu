package com.vatan.audit;

import com.vatan.ui.fx.Ch1ReliefDecisionPanel;
import com.vatan.ui.model.VisualPresentationMode;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Self-contained GB verification tests (zero reads from final/kanit/).
 */
class GBReliefTableAndSceneTest {

    @Test
    void presentationModeScopesReliefTableStrictlyToCh1LocalDevWithClassicADefault() {
        assertEquals(VisualPresentationMode.CLASSIC_3D_A, VisualPresentationMode.fromString(null));
        assertEquals(VisualPresentationMode.CLASSIC_3D_A, VisualPresentationMode.fromString(""));
        assertEquals(VisualPresentationMode.CLASSIC_3D_A,
                VisualPresentationMode.effectiveForChapter("ch1", VisualPresentationMode.RELIEF_TABLE_B));
        assertEquals(VisualPresentationMode.RELIEF_TABLE_B,
                VisualPresentationMode.effectiveForChapter("ch1", VisualPresentationMode.RELIEF_TABLE_B, true, false));
        assertEquals(VisualPresentationMode.CLASSIC_3D_A,
                VisualPresentationMode.effectiveForChapter("ch1", VisualPresentationMode.CLASSIC_3D_A, true, false));
        assertEquals(VisualPresentationMode.CLASSIC_3D_A,
                VisualPresentationMode.effectiveForChapter("ch1", VisualPresentationMode.RELIEF_TABLE_B, false, false),
                "Release profile must unconditionally force CLASSIC_3D_A");
        assertEquals(VisualPresentationMode.CLASSIC_3D_A,
                VisualPresentationMode.effectiveForChapter("ch1", VisualPresentationMode.RELIEF_TABLE_B, true, true),
                "Demo mode must unconditionally force CLASSIC_3D_A");
        for (String ch : new String[]{"ch2", "ch3", "ch4", "ch5"}) {
            assertEquals(VisualPresentationMode.CLASSIC_3D_A,
                    VisualPresentationMode.effectiveForChapter(ch, VisualPresentationMode.RELIEF_TABLE_B, true, false),
                    ch + " must remain on CLASSIC_3D_A until approved");
        }
        assertEquals(VisualPresentationMode.CLASSIC_3D_A, VisualPresentationMode.fromString("A"));
        assertEquals(VisualPresentationMode.RELIEF_TABLE_B, VisualPresentationMode.fromString("B"));
    }

    @Test
    void lalaCaferAndAmasyaGatingDistinguishNaturalT1FromT12() {
        // Natural T1 Saruhan (Manisa)
        assertFalse(Ch1ReliefDecisionPanel.isLalaCaferSpeaker("Saruhan Kadısı İshak Efendi", "ch1_m01_saruhan_berati"));
        assertFalse(Ch1ReliefDecisionPanel.isAmasyaContext("ch1_m01_saruhan_berati", "Manisa", "Saruhan Sancağı'na İlk Adım"));

        // Target T12 Amasya
        assertTrue(Ch1ReliefDecisionPanel.isLalaCaferSpeaker("Lala Cafer Paşa", "ch1_01_amasya_nakil"));
        assertTrue(Ch1ReliefDecisionPanel.isAmasyaContext("ch1_01_amasya_nakil", "Amasya", "Manisa'dan Amasya'ya Nakil Fermanı (1541)"));
    }

    @Test
    void approvedCcByDerivativesAndNoticesArePackaged() throws Exception {
        assertNotNull(GBReliefTableAndSceneTest.class.getResource(Ch1ReliefDecisionPanel.LALA_CAFER_PORTRAIT_RES));
        assertNotNull(GBReliefTableAndSceneTest.class.getResource(Ch1ReliefDecisionPanel.AMASYA_VIGNETTE_RES));
        String notices = Files.readString(Path.of("src/main/resources/META-INF/THIRD_PARTY_NOTICES.txt"), StandardCharsets.UTF_8);
        assertTrue(notices.contains("CC BY 4.0"));
        assertTrue(notices.contains("lala_cafer_portrait.png"));
        assertTrue(notices.contains("amasya_valley_vignette.png"));
        assertTrue(notices.contains("OpenAI image_gen"));
    }

    @Test
    void reliefPanelHasZeroScrollPanesAndNeverDuplicatesSpeaker() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/vatan/ui/fx/Ch1ReliefDecisionPanel.java"), StandardCharsets.UTF_8);
        assertFalse(src.contains("new ScrollPane("), "Ch1ReliefDecisionPanel must be 100% scroll-free (zero ScrollPane)");
        assertTrue(src.contains("extends BorderPane"), "Ch1ReliefDecisionPanel must use BorderPane pinned footer layout");
        assertTrue(src.contains("cleanMeta.replace(speaker"), "Ch1ReliefDecisionPanel must strip duplicate speaker name from metaLine");
    }
}
