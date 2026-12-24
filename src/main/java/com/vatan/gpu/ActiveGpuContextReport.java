package com.vatan.gpu;

import java.util.Locale;

/**
 * Gerçek render context üzerinden (GL_VENDOR/GL_RENDERER/GL_VERSION veya Prism D3D)
 * doğrulanmış aktif GPU ve isteğe bağlı NVML telemetri raporu.
 * Yalnızca listelenen adaptörleri değil, fiilen çizim yapan cihazı raporlar.
 */
public record ActiveGpuContextReport(
        String rendererBackend,
        String actualVendor,
        String actualRenderer,
        String graphicsApi,
        String driverVersion,
        String requestedAdapterName,
        String requestedPreference,
        boolean actualMatchesRequested,
        String fallbackReason,
        int gpuUtilPct,
        long vramUsedMb,
        long vramTotalMb,
        double powerWatts,
        String selectionMethod,
        int tempCelsius
) {
    public ActiveGpuContextReport(String rendererBackend, String actualVendor, String actualRenderer,
                                  String graphicsApi, String driverVersion, String requestedAdapterName,
                                  String requestedPreference, boolean actualMatchesRequested, String fallbackReason,
                                  int gpuUtilPct, long vramUsedMb, long vramTotalMb, double powerWatts,
                                  String selectionMethod) {
        this(rendererBackend, actualVendor, actualRenderer, graphicsApi, driverVersion,
                requestedAdapterName, requestedPreference, actualMatchesRequested, fallbackReason,
                gpuUtilPct, vramUsedMb, vramTotalMb, powerWatts, selectionMethod, -1);
    }

    public static ActiveGpuContextReport empty() {
        return new ActiveGpuContextReport(
                "Initializing", "Unknown", "Unknown", "Unknown", "Unknown",
                "Auto", GpuPreference.AUTO_DGPU.name(), true, "",
                -1, -1, -1, -1.0, "Pending", -1
        );
    }

    public boolean isUsingDiscreteNvidia() {
        String r = (actualRenderer == null ? "" : actualRenderer).toUpperCase(Locale.ROOT);
        String v = (actualVendor == null ? "" : actualVendor).toUpperCase(Locale.ROOT);
        return v.contains("NVIDIA") || r.contains("RTX") || r.contains("GTX") || r.contains("NVIDIA");
    }

    public boolean isUsingDiscreteAmd() {
        String r = (actualRenderer == null ? "" : actualRenderer).toUpperCase(Locale.ROOT);
        String v = (actualVendor == null ? "" : actualVendor).toUpperCase(Locale.ROOT);
        return (v.contains("AMD") || v.contains("ATI")) && (r.contains("RX ") || r.contains("PRO ") || r.contains("XT"));
    }

    public String formatVramText() {
        if (vramUsedMb >= 0 && vramTotalMb > 0) {
            return vramUsedMb + " / " + vramTotalMb + " MiB";
        }
        return "N/A";
    }

    public String formatUtilText() {
        return gpuUtilPct >= 0 ? (gpuUtilPct + "%") : "N/A";
    }

    public String formatPowerText() {
        return powerWatts >= 0.0 ? String.format(Locale.US, "%.1f W", powerWatts) : "N/A";
    }

    public String toJson() {
        return String.format(Locale.US,
                "{\n"
                        + "  \"rendererBackend\": \"%s\",\n"
                        + "  \"actualVendor\": \"%s\",\n"
                        + "  \"actualRenderer\": \"%s\",\n"
                        + "  \"graphicsApi\": \"%s\",\n"
                        + "  \"driverVersion\": \"%s\",\n"
                        + "  \"requestedAdapterName\": \"%s\",\n"
                        + "  \"requestedPreference\": \"%s\",\n"
                        + "  \"actualMatchesRequested\": %s,\n"
                        + "  \"fallbackReason\": \"%s\",\n"
                        + "  \"gpuUtilPct\": %d,\n"
                        + "  \"vramUsedMb\": %d,\n"
                        + "  \"vramTotalMb\": %d,\n"
                        + "  \"powerWatts\": %.2f,\n"
                        + "  \"tempCelsius\": %d,\n"
                        + "  \"selectionMethod\": \"%s\"\n"
                        + "}",
                esc(rendererBackend), esc(actualVendor), esc(actualRenderer), esc(graphicsApi),
                esc(driverVersion), esc(requestedAdapterName), esc(requestedPreference),
                actualMatchesRequested, esc(fallbackReason),
                gpuUtilPct, vramUsedMb, vramTotalMb, powerWatts, tempCelsius, esc(selectionMethod));
    }

    private static String esc(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n', '\r', '\t' -> sb.append(' ');
                default -> {
                    if (c < 0x20) sb.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.toString();
    }
}
