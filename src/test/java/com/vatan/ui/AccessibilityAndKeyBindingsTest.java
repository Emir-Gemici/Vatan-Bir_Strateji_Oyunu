package com.vatan.ui;

import com.vatan.ui.model.ColorblindMode;
import com.vatan.ui.model.KeyBindings;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AccessibilityAndKeyBindingsTest {

    @Test
    void keyBindingsSwapCleanlyOnConflictAndPersist() {
        KeyBindings kb = new KeyBindings();
        assertEquals(KeyCode.C, kb.get(KeyBindings.Action.CINEMATIC));
        assertEquals(KeyCode.K, kb.get(KeyBindings.Action.DOSSIER));

        // Rebind CINEMATIC to K -> DOSSIER swaps to C (no conflict!)
        kb.rebind(KeyBindings.Action.CINEMATIC, KeyCode.K);
        assertEquals(KeyCode.K, kb.get(KeyBindings.Action.CINEMATIC));
        assertEquals(KeyCode.C, kb.get(KeyBindings.Action.DOSSIER));

        Map<String, String> saved = kb.toMap();
        KeyBindings reloaded = new KeyBindings();
        reloaded.loadFromMap(saved);
        assertEquals(KeyCode.K, reloaded.get(KeyBindings.Action.CINEMATIC));
        assertEquals(KeyCode.C, reloaded.get(KeyBindings.Action.DOSSIER));

        reloaded.resetDefaults();
        assertEquals(KeyCode.C, reloaded.get(KeyBindings.Action.CINEMATIC));
    }

    @Test
    void colorblindModesExposeGeometricDeltaSymbolsAndPalettes() {
        assertEquals(5, ColorblindMode.values().length);
        assertEquals(ColorblindMode.DEUTERANOPIA, ColorblindMode.fromString("deuteranopia"));
        assertEquals(ColorblindMode.NONE, ColorblindMode.fromString("unknown_value"));
        assertEquals("▲", ColorblindMode.deltaSymbol(5));
        assertEquals("▼", ColorblindMode.deltaSymbol(-3));
        assertEquals("◆", ColorblindMode.deltaSymbol(0));
        assertNotEquals(ColorblindMode.NONE.getPositiveHex(), ColorblindMode.DEUTERANOPIA.getPositiveHex());
    }
}
