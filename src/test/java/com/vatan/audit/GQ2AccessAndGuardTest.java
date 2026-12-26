package com.vatan.audit;

import com.vatan.core.DevAccessPolicy;
import com.vatan.profile.VatanProfileGuard;
import com.vatan.ui.fx.GamepadBridge;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GQ2AccessAndGuardTest {

    @Test
    void releaseAndDemoModesBlockAllProbeAndDevFlags() {
        // Release blocks even with --dev and regardless of demo
        assertFalse(DevAccessPolicy.isDevToolsAllowed(true, false, true));
        assertFalse(DevAccessPolicy.isDevToolsAllowed(true, true, true));
        assertFalse(DevAccessPolicy.isDevProbeCliAllowed(true, false));
        assertFalse(DevAccessPolicy.isDevProbeCliAllowed(true, true));

        // Demo blocks even when not marked commercial release and even if --dev is passed
        assertFalse(DevAccessPolicy.isDevToolsAllowed(false, true, true));
        assertFalse(DevAccessPolicy.isDevProbeCliAllowed(false, true));

        // Isolated non-release non-demo test policy allows dev tools ONLY when explicitly requested
        assertFalse(DevAccessPolicy.isDevToolsAllowed(false, false, false));
        assertTrue(DevAccessPolicy.isDevToolsAllowed(false, false, true));
        assertTrue(DevAccessPolicy.isDevProbeCliAllowed(false, false));
    }

    @Test
    void profileGuardRecognizesAllGq1Gq2AndProbeCliArgs() {
        List<String> flags = List.of(
                "--gq1-matrix-out=a.json",
                "--gq1-special17-out=b.json",
                "--gq1-ch5-gui-witness=c.json",
                "--gq2-saveload-out=d",
                "--gq2-ch5-png=e.png",
                "--gq2-toast-png=f.png",
                "--screenshot=g.png",
                "--perf-probe-v6=h.json",
                "--go-bench=i.json"
        );
        for (String flag : flags) {
            assertTrue(VatanProfileGuard.hasProbeCliArgs(List.of(flag)), "Must detect probe arg: " + flag);
        }
        assertFalse(VatanProfileGuard.hasProbeCliArgs(List.of("--lang=en", "--window-size=1280x720")));
    }

    @Test
    void syntheticGamepadBridgeStartStopAndEventEnumWorkWithoutHardware() {
        // SYNTHETIC_ONLY — physical gamepad hardware is not required or claimed.
        AtomicInteger count = new AtomicInteger();
        GamepadBridge bridge = new GamepadBridge(ev -> count.incrementAndGet());
        bridge.start();
        assertFalse(bridge.isConnected());
        assertEquals("", bridge.getControllerName());
        GamepadBridge.setGlfwActive(false);
        GamepadBridge.pollOnGlThread();
        bridge.stop();
        assertEquals(0, count.get());
        assertTrue(GamepadBridge.GamepadEvent.values().length >= 11);
    }
}
