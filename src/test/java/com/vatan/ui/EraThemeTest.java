package com.vatan.ui;

import com.vatan.ui.model.EraTheme;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EraThemeTest {

    @Test
    void tumBesBolumIcinTemaGecerlidir() {
        for (String id : new String[]{"ch1", "ch2", "ch3", "ch4", "ch5"}) {
            EraTheme theme = EraTheme.forChapter(id);
            assertNotNull(theme);
            assertTrue(theme.getAccentHex().startsWith("#"));
            assertTrue(theme.getBackgroundHex().startsWith("#"));
            assertFalse(theme.getCssClass().isBlank());
            assertNotNull(theme.getParticleKind());
        }
    }

    @Test
    void bilinmeyenTemaVarsayilanDoner() {
        assertEquals(EraTheme.OTTOMAN_GOLDEN, EraTheme.fromId("bilinmeyen"));
        assertEquals(EraTheme.HAKKARI_NIGHT, EraTheme.fromId("HAKKARI_NIGHT"));
    }
}
