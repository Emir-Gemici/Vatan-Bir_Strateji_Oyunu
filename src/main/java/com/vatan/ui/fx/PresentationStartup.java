package com.vatan.ui.fx;

import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.GraphicsSettings;

/** Prism reads vsync once, before the first JavaFX window is created. */
final class PresentationStartup {
    private PresentationStartup() {}

    static boolean vsync(GraphicsSettings saved, String[] args, boolean allowProbes) {
        GraphicsQuality quality = saved.quality();
        boolean benchmark = false;
        int cap = -1;
        for (String arg : args) {
            if (arg == null) continue;
            if (arg.startsWith("--quality=") && !arg.substring(10).isBlank())
                quality = GraphicsQuality.fromString(arg.substring(10));
            if (!allowProbes) continue;
            if (arg.startsWith("--go-bench=")) benchmark = true;
            if (arg.startsWith("--fps-limit=")) {
                try { cap = Integer.parseInt(arg.substring(12).trim()); }
                catch (NumberFormatException ignored) { cap = -1; }
            }
        }
        // Mirror the explicitly paced render probe. Ordinary players retain their own setting.
        if (benchmark && cap >= 0) return false;
        if (quality == saved.quality()) return saved.vsync();
        return GraphicsSettings.fromProfile(quality, saved.rendererBackend(),
                saved.gpuPreference(), saved.manualGpuId()).vsync();
    }
}
