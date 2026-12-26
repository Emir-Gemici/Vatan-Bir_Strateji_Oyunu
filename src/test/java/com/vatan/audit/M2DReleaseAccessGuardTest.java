package com.vatan.audit;

import com.vatan.core.DevAccessPolicy;
import com.vatan.core.GameUI;
import com.vatan.core.InputHandler;
import com.vatan.core.MuzikKutusu;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M2-D regression guard for G8: release profiles must unconditionally block developer
 * menus, cheat consoles ("Osman"), and automated CLI probes even when --dev is supplied.
 */
class M2DReleaseAccessGuardTest {

    @AfterEach
    void restorePolicyState() {
        System.clearProperty(DevAccessPolicy.RELEASE_PROPERTY);
        DevAccessPolicy.resetCliArgsForTest();
        GameUI.resetCli();
    }

    @Test
    void fullPolicyMatrixBlocksEverythingInReleaseProfileEvenWithDevArg() {
        for (boolean commercialClean : List.of(false, true)) {
            for (boolean releaseProp : List.of(false, true)) {
                for (boolean releaseArg : List.of(false, true)) {
                    for (boolean devArg : List.of(false, true)) {
                        boolean release = DevAccessPolicy.isReleaseProfile(commercialClean, releaseProp, releaseArg);
                        assertEquals(commercialClean || releaseProp || releaseArg, release);
                        if (release) {
                            assertFalse(DevAccessPolicy.isDevToolsAllowed(release, devArg));
                            assertFalse(DevAccessPolicy.isCliCheatAllowed(release));
                            assertFalse(DevAccessPolicy.isDevProbeCliAllowed(release));
                        } else {
                            assertEquals(devArg, DevAccessPolicy.isDevToolsAllowed(release, devArg));
                            assertTrue(DevAccessPolicy.isCliCheatAllowed(release));
                            assertTrue(DevAccessPolicy.isDevProbeCliAllowed(release));
                        }
                    }
                }
            }
        }
    }

    @Test
    void runtimeReleaseFlagAndPropertyOverrideDevAccess() {
        if (MuzikKutusu.isCommercialCleanBuild()) {
            assertTrue(DevAccessPolicy.isReleaseProfile());
            assertFalse(DevAccessPolicy.isCliCheatAllowed());
            assertFalse(DevAccessPolicy.isDevProbeCliAllowed());
            return;
        }
        assertFalse(DevAccessPolicy.isReleaseProfile());
        assertTrue(DevAccessPolicy.isCliCheatAllowed());
        assertTrue(DevAccessPolicy.isDevProbeCliAllowed());

        DevAccessPolicy.registerCliArgs(new String[]{"--dev", "--release"});
        assertTrue(DevAccessPolicy.isReleaseProfile());
        assertFalse(DevAccessPolicy.isDevToolsAllowed(DevAccessPolicy.isReleaseProfile(), true));
        assertFalse(DevAccessPolicy.isCliCheatAllowed());
        assertFalse(DevAccessPolicy.isDevProbeCliAllowed());

        DevAccessPolicy.resetCliArgsForTest();
        System.setProperty(DevAccessPolicy.RELEASE_PROPERTY, "true");
        assertTrue(DevAccessPolicy.isReleaseProfile());
        assertFalse(DevAccessPolicy.isCliCheatAllowed());
        assertFalse(DevAccessPolicy.isDevProbeCliAllowed());
    }

    @Test
    void scenarioEngineBlocksOsmanCheatWhenReleasePropertyIsActive() {
        boolean prevSes = MuzikKutusu.isSesEtkin();
        PrintStream origOut = System.out;
        MuzikKutusu.setSesEtkin(false);
        System.setProperty(DevAccessPolicy.RELEASE_PROPERTY, "true");
        ByteArrayOutputStream cap = new ByteArrayOutputStream();
        try {
            // Use CliGameUI.INSTANCE so ScenarioEngine.java:72 enters the command prompt:
            // "\n" passes intro awaitContinue, "Osman" hits line 75 (MUST be ignored in release mode!),
            // "1\n" picks choice 1, "\n" passes outcome, "m\n6\n" exits cleanly without saving.
            GameUI.resetCli();
            String script = "\nOsman\n1\n\n\nm\n6\n";
            InputHandler.setInstance(new InputHandler(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))));
            System.setOut(new PrintStream(cap, false, StandardCharsets.UTF_8));
            ScenarioDefinition def = ScenarioRegistry.load("ch1");
            ScenarioState st = ScenarioState.baslat(def);
            try {
                new ScenarioEngine(true).run(def, st, 0, null, null);
            } catch (InputHandler.InputClosedException ignored) {
                // Acceptable if script ends before menu exit; cheat output check below is strict.
            }
        } finally {
            System.setOut(origOut);
            GameUI.resetCli();
            InputHandler.resetDefault();
            MuzikKutusu.setSesEtkin(prevSes);
        }
        String out = cap.toString(StandardCharsets.UTF_8);
        assertFalse(out.contains("HİLE KONSOLU"), "Release modda 'Osman' hile konsolunu açmamalı");
        assertFalse(out.contains("OSMAN KONSOLU"), "Release modda 'Osman' hile konsolunu açmamalı");
        assertFalse(out.contains("SENARYO HİLE"), "Release modda 'Osman' hile konsolunu açmamalı");
        assertFalse(out.contains("[1] Stat"), "Release modda 'Osman' hile konsolunu açmamalı");
    }

    @Test
    void sourceCodeHasNoUnguardedCheatOrProbeEntryPoints() throws IOException {
        String vatan = Files.readString(Path.of("src/main/java/com/vatan/main/Vatan.java"), StandardCharsets.UTF_8);
        String engine = Files.readString(Path.of("src/main/java/com/vatan/engine/ScenarioEngine.java"), StandardCharsets.UTF_8);
        String fx = Files.readString(Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"), StandardCharsets.UTF_8);

        assertTrue(vatan.contains("DevAccessPolicy.registerCliArgs(args);"));
        assertEquals(2, countMatches(vatan, "equals\\(\"Osman\"\\) && DevAccessPolicy\\.isCliCheatAllowed\\(\\)"));
        assertEquals(0, countMatches(vatan, "equals\\(\"Osman\"\\)\\s*\\)"));

        assertEquals(1, countMatches(engine, "equals\\(\"Osman\"\\) && DevAccessPolicy\\.isCliCheatAllowed\\(\\)"));
        assertEquals(0, countMatches(engine, "equals\\(\"Osman\"\\)\\s*\\)"));

        assertTrue(fx.contains("DevAccessPolicy.isDevToolsAllowed(DevAccessPolicy.isReleaseProfile(), devRequested)"));
        assertTrue(fx.contains("boolean probeAllowed = DevAccessPolicy.isDevProbeCliAllowed();"));
        assertEquals(3, countMatches(fx, "if \\(!devMode \\|\\| DevAccessPolicy\\.isReleaseProfile\\(\\)\\) return;"));
        assertEquals(3, countMatches(fx, "activeCheatAction = devMode \\?"));
    }

    private static int countMatches(String text, String regex) {
        var m = Pattern.compile(regex).matcher(text);
        int c = 0;
        while (m.find()) c++;
        return c;
    }
}
