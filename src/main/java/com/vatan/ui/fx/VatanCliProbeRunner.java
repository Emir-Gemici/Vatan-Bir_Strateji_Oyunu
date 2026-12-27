package com.vatan.ui.fx;

import com.vatan.gpu.ActiveGpuContextReport;
import com.vatan.gpu.GpuPreference;
import com.vatan.graphics.RenderStats;
import com.vatan.graphics.RendererBackendType;
import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.GraphicsSettings;
import com.vatan.core.GameVersion;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * CLI tabanlı performans kıyaslaması, GPU yönlendirme doğrulaması ve uzun süreli
 * termal korumalı kararlılık (soak) test koşucusu (FAZ 12 — VatanFxApplication'dan ayrıştırıldı).
 */
public final class VatanCliProbeRunner {

    public static final int THERMAL_CUTOFF_CELSIUS = 88;

    public interface ProbeHost {
        WarMap3DView mapView();
        void prepareProbeViewport(int w, int h, GraphicsSettings settings, String chapterId);
        void cycleSoakScenario(int stepIndex);
        void finishAndExit();
    }

    private VatanCliProbeRunner() {
    }

    public static void writeGpuProbeAsync(WarMap3DView mapView, String outputPath, long delayMs) {
        Thread gpThread = new Thread(() -> {
            try {
                Thread.sleep(Math.max(400L, delayMs));
                ActiveGpuContextReport rep = mapView.getActiveGpuContextReport();
                File out = new File(outputPath);
                if (out.getParentFile() != null) out.getParentFile().mkdirs();
                Files.writeString(out.toPath(), rep.toJson(), StandardCharsets.UTF_8);
                System.err.println("GPU_PROBE_SAVED:" + out.getAbsolutePath());
            } catch (Exception ex) {
                ex.printStackTrace(System.err);
            }
        }, "vatan-gpu-probe-out");
        gpThread.setDaemon(true);
        gpThread.start();
    }

    public static void startPerfProbeV6(String outputPath, Stage stage, ProbeHost host,
                                        boolean runSoak60s, int fpsLimitOverride) {
        Thread probe = new Thread(() -> {
            try {
                com.sun.management.OperatingSystemMXBean osBean =
                        (ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean b) ? b : null;

                Thread.sleep(1600);
                List<String> entries = new ArrayList<>();

                String[][] matrix = {
                        {"LWJGL_OPENGL", "ch1", "HIGH", "2560", "1600"},
                        {"LWJGL_OPENGL", "ch1", "ULTRA", "2560", "1600"},
                        {"LWJGL_OPENGL", "ch1", "CINEMATIC", "2560", "1600"},
                        {"LWJGL_OPENGL", "ch5", "HIGH", "2560", "1600"},
                        {"LWJGL_OPENGL", "ch5", "ULTRA", "2560", "1600"},
                        {"LWJGL_OPENGL", "ch1", "ULTRA", "1920", "1080"},
                        {"JAVAFX_COMPAT", "ch1", "HIGH", "2560", "1600"},
                        {"JAVAFX_COMPAT", "ch1", "ULTRA", "2560", "1600"},
                        {"JAVAFX_COMPAT", "ch5", "HIGH", "2560", "1600"},
                        {"JAVAFX_COMPAT", "ch5", "ULTRA", "2560", "1600"},
                        {"JAVAFX_COMPAT", "ch1", "HIGH", "1920", "1080"}
                };
                for (String[] row : matrix) {
                    RendererBackendType bt = RendererBackendType.fromString(row[0]);
                    String ch = row[1];
                    GraphicsQuality q = GraphicsQuality.fromString(row[2]);
                    int rw = Integer.parseInt(row[3]);
                    int rh = Integer.parseInt(row[4]);
                    GraphicsSettings base = GraphicsSettings.fromProfile(q, bt, GpuPreference.AUTO_DGPU, "");
                    GraphicsSettings gs = (fpsLimitOverride >= 0 && q == GraphicsQuality.ULTRA)
                            ? withFpsLimit(base, fpsLimitOverride, false)
                            : base;

                    long cpuBefore = osBean == null ? 0 : osBean.getProcessCpuTime();
                    Platform.runLater(() -> host.prepareProbeViewport(rw, rh, gs, ch));
                    Thread.sleep(2800);
                    CompletableFuture<String> fut = new CompletableFuture<>();
                    Platform.runLater(() -> {
                        RenderStats rs = host.mapView().getActiveRenderStats();
                        ActiveGpuContextReport gpu = host.mapView().getActiveGpuContextReport();
                        Runtime rt = Runtime.getRuntime();
                        double heapMb = (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
                        long cpuMs = osBean == null ? -1 : (osBean.getProcessCpuTime() - cpuBefore) / 1_000_000L;
                        fut.complete(String.format(Locale.US,
                                "    {\"backend\":\"%s\",\"actualRenderer\":\"%s\",\"api\":\"%s\",\"chapter\":\"%s\",\"quality\":\"%s\",\"res\":\"%dx%d\",\"stageW\":%.0f,\"stageH\":%.0f,\"frames\":%d,\"fps\":%.2f,\"low1Fps\":%.2f,\"avgMs\":%.2f,\"p95Ms\":%.2f,\"p99Ms\":%.2f,\"loadMs\":%.1f,\"drawCalls\":%d,\"tris\":%d,\"culledChunks\":%d,\"trees\":%d,\"heapMb\":%.2f,\"cpuMs\":%d,\"gpuUtilPct\":%d,\"vramUsedMb\":%d,\"vramTotalMb\":%d,\"powerW\":%.2f,\"tempC\":%d}",
                                esc(rs.backendName()), esc(gpu.actualRenderer()), esc(gpu.graphicsApi()), ch, q.name(), rw, rh,
                                stage.getWidth(), stage.getHeight(),
                                rs.frames(), rs.fps(), rs.onePercentLowFps(), rs.avgFrameMs(), rs.p95FrameMs(), rs.p99FrameMs(),
                                rs.loadTimeMs(), rs.drawCalls(), rs.triangles(), rs.culledChunks(), rs.activeTrees(), heapMb, cpuMs,
                                gpu.gpuUtilPct(), gpu.vramUsedMb(), gpu.vramTotalMb(), gpu.powerWatts(), gpu.tempCelsius()));
                    });
                    entries.add(fut.get());
                }

                String soakJson = "null";
                if (runSoak60s) {
                    GraphicsSettings base = GraphicsSettings.fromProfile(GraphicsQuality.ULTRA, RendererBackendType.LWJGL_OPENGL, GpuPreference.AUTO_DGPU, "");
                    GraphicsSettings gs = fpsLimitOverride >= 0 ? withFpsLimit(base, fpsLimitOverride, false) : base;
                    Platform.runLater(() -> host.prepareProbeViewport(2560, 1600, gs, "ch1"));
                    double heapStart = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024.0 * 1024.0);
                    Thread.sleep(60_000L);
                    double heapEnd = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024.0 * 1024.0);
                    CompletableFuture<String> sf = new CompletableFuture<>();
                    Platform.runLater(() -> {
                        RenderStats rs = host.mapView().getActiveRenderStats();
                        ActiveGpuContextReport gpu = host.mapView().getActiveGpuContextReport();
                        sf.complete(String.format(Locale.US,
                                "{\"durationSec\":60,\"fps\":%.2f,\"low1Fps\":%.2f,\"avgMs\":%.2f,\"p99Ms\":%.2f,\"heapStartMb\":%.2f,\"heapEndMb\":%.2f,\"activeGpuResources\":%d,\"gpuUtilPct\":%d,\"vramUsedMb\":%d,\"powerW\":%.2f,\"tempC\":%d}",
                                rs.fps(), rs.onePercentLowFps(), rs.avgFrameMs(), rs.p99FrameMs(),
                                heapStart, heapEnd, rs.activeGpuResources(),
                                gpu.gpuUtilPct(), gpu.vramUsedMb(), gpu.powerWatts(), gpu.tempCelsius()));
                    });
                    soakJson = sf.get();
                }

                String json = "{\n  \"version\": \"" + GameVersion.VERSION + "\",\n"
                        + "  \"javaVersion\": \"" + System.getProperty("java.version") + "\",\n"
                        + "  \"os\": \"" + System.getProperty("os.name") + "\",\n"
                        + "  \"results\": [\n" + String.join(",\n", entries) + "\n  ],\n"
                        + "  \"soak60s\": " + soakJson + "\n}\n";
                writeFile(outputPath, json);
                System.err.println("PERF_PROBE_V6_SAVED:" + new File(outputPath).getAbsolutePath());
            } catch (Exception e) {
                e.printStackTrace(System.err);
            } finally {
                Platform.runLater(host::finishAndExit);
            }
        }, "vatan-perf-probe-v6");
        probe.setDaemon(true);
        probe.start();
    }

    /**
     * Termal korumalı uzun süreli kararlılık (soak) testi: 5 bölüm geçişleri, kalite değişimleri,
     * Save/Load, dil, pencere/tam ekran ve menü dönüşlerini FPS sınırlı olarak döngüler.
     */
    public static void startExtendedSoak(String outputPath, int minutes, int fpsCap, ProbeHost host) {
        final int safeMinutes = Math.max(1, Math.min(60, minutes));
        final int safeFpsCap = fpsCap <= 0 ? 60 : Math.min(60, fpsCap);
        Thread soak = new Thread(() -> {
            List<String> samples = new ArrayList<>();
            boolean thermalAborted = false;
            String abortReason = "";
            long startWallMs = System.currentTimeMillis();
            try {
                Thread.sleep(1500);
                GraphicsSettings startGs = withFpsLimit(
                        GraphicsSettings.fromProfile(GraphicsQuality.HIGH, RendererBackendType.LWJGL_OPENGL, GpuPreference.AUTO_DGPU, ""),
                        safeFpsCap, true);
                Platform.runLater(() -> host.prepareProbeViewport(1920, 1080, startGs, "ch1"));
                Thread.sleep(2000);

                for (int min = 0; min < safeMinutes; min++) {
                    final int step = min;
                    Platform.runLater(() -> host.cycleSoakScenario(step));
                    // Wait 60s in 15s sub-slices for responsive thermal checking
                    for (int sub = 0; sub < 4; sub++) {
                        Thread.sleep(15_000L);
                        ActiveGpuContextReport tCheck = host.mapView().getActiveGpuContextReport();
                        if (tCheck.tempCelsius() >= THERMAL_CUTOFF_CELSIUS) {
                            thermalAborted = true;
                            abortReason = "Thermal guard triggered at " + tCheck.tempCelsius() + " C";
                            break;
                        }
                    }
                    final int minuteNum = min + 1;
                    CompletableFuture<String> sf = new CompletableFuture<>();
                    Platform.runLater(() -> {
                        Runtime rt = Runtime.getRuntime();
                        double heapUsedMb = (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
                        System.gc();
                        double heapAfterGcMb = (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
                        RenderStats rs = host.mapView().getActiveRenderStats();
                        ActiveGpuContextReport gpu = host.mapView().getActiveGpuContextReport();
                        int threads = Thread.activeCount();
                        sf.complete(String.format(Locale.US,
                                "    {\"minute\":%d,\"fps\":%.2f,\"low1Fps\":%.2f,\"p95Ms\":%.2f,\"p99Ms\":%.2f,\"heapMb\":%.2f,\"heapAfterGcMb\":%.2f,\"gpuHandles\":%d,\"threads\":%d,\"gpuUtilPct\":%d,\"vramUsedMb\":%d,\"powerW\":%.2f,\"tempC\":%d}",
                                minuteNum, rs.fps(), rs.onePercentLowFps(), rs.p95FrameMs(), rs.p99FrameMs(),
                                heapUsedMb, heapAfterGcMb, rs.activeGpuResources(), threads,
                                gpu.gpuUtilPct(), gpu.vramUsedMb(), gpu.powerWatts(), gpu.tempCelsius()));
                    });
                    String line = sf.get();
                    samples.add(line);
                    System.err.println("SOAK_MIN_" + minuteNum + ":" + line.trim());
                    // Flush incrementally so partial data survives any interruption
                    writeFile(outputPath, buildSoakJson(safeMinutes, safeFpsCap, thermalAborted, abortReason,
                            (System.currentTimeMillis() - startWallMs) / 1000L, samples));
                    if (thermalAborted) break;
                }
            } catch (Exception e) {
                abortReason = e.getClass().getSimpleName() + ": " + e.getMessage();
                e.printStackTrace(System.err);
            } finally {
                try {
                    writeFile(outputPath, buildSoakJson(safeMinutes, safeFpsCap, thermalAborted, abortReason,
                            (System.currentTimeMillis() - startWallMs) / 1000L, samples));
                    System.err.println("SOAK_SAVED:" + new File(outputPath).getAbsolutePath());
                } catch (Exception ignored) { }
                Platform.runLater(host::finishAndExit);
            }
        }, "vatan-soak-runner");
        soak.setDaemon(true);
        soak.start();
    }

    /**
     * GÖREV GO — Sıralı, termal korumalı (88°C), tekrarlanabilir başlangıç (O) performans kıyaslayıcısı.
     * Dahili LWJGL render döngüsünü ölçer; haricî swap/present süresi (PresentMon) ayrıca DOĞRULANMADI olarak işaretlenir.
     */
    public static void startGoBaselineBench(String outputPath, Stage stage, ProbeHost host,
                                            GpuPreference gpuPref, String[] chapters,
                                            int width, int height, GraphicsQuality quality,
                                            String[] motionModes, int warmupSec, int trialSec,
                                            int trials, int fpsLimitOverride) {
        final int safeWarmup = Math.max(2, Math.min(60, warmupSec));
        final int safeTrialSec = Math.max(5, Math.min(120, trialSec));
        final int safeTrials = Math.max(1, Math.min(5, trials));
        Thread bench = new Thread(() -> {
            List<String> runs = new ArrayList<>();
            boolean thermalAborted = false;
            String abortReason = "";
            try {
                Thread.sleep(1500);
                for (String rawCh : chapters) {
                    String ch = rawCh == null ? "ch1" : rawCh.trim().toLowerCase(Locale.ROOT);
                    if (ch.isEmpty()) continue;
                    for (String rawMotion : motionModes) {
                        String motion = rawMotion == null ? "static" : rawMotion.trim().toLowerCase(Locale.ROOT);
                        boolean orbit = "orbit".equals(motion);
                        GraphicsSettings base = GraphicsSettings.fromProfile(quality, RendererBackendType.LWJGL_OPENGL, gpuPref, "");
                        GraphicsSettings gs = (fpsLimitOverride >= 0) ? withFpsLimit(base, fpsLimitOverride, false) : base;

                        CompletableFuture<Void> prep = new CompletableFuture<>();
                        Platform.runLater(() -> {
                            host.prepareProbeViewport(width, height, gs, ch);
                            host.mapView().setIdleOrbit(orbit);
                            prep.complete(null);
                        });
                        prep.get();
                        // Warmup
                        for (int w = 0; w < safeWarmup; w++) {
                            Thread.sleep(1000L);
                            ActiveGpuContextReport tc = host.mapView().getActiveGpuContextReport();
                            if (tc.tempCelsius() >= THERMAL_CUTOFF_CELSIUS) {
                                thermalAborted = true;
                                abortReason = "Thermal cutoff during warmup: " + tc.tempCelsius() + " C";
                                break;
                            }
                        }
                        if (thermalAborted) break;

                        List<String> trialJsons = new ArrayList<>();
                        List<Double> trialFps = new ArrayList<>();
                        for (int t = 1; t <= safeTrials; t++) {
                            CompletableFuture<Void> rst = new CompletableFuture<>();
                            Platform.runLater(() -> {
                                try {
                                    host.mapView().resetPerfStats();
                                    host.mapView().beginFrameTrial();
                                    rst.complete(null);
                                } catch (RuntimeException e) {
                                    rst.completeExceptionally(e);
                                }
                            });
                            rst.get();
                            for (int sec = 0; sec < safeTrialSec; sec += Math.min(5, safeTrialSec - sec)) {
                                int slice = Math.min(5, safeTrialSec - sec);
                                Thread.sleep(slice * 1000L);
                                ActiveGpuContextReport tc = host.mapView().getActiveGpuContextReport();
                                if (tc.tempCelsius() >= THERMAL_CUTOFF_CELSIUS) {
                                    thermalAborted = true;
                                    abortReason = "Thermal cutoff at " + ch + "/" + motion + " t=" + t + ": " + tc.tempCelsius() + " C";
                                    break;
                                }
                            }
                            CompletableFuture<String> snap = new CompletableFuture<>();
                            final int tNum = t;
                            Platform.runLater(() -> {
                                RenderStats rs = host.mapView().getActiveRenderStats();
                                com.vatan.graphics.LwjglOffscreenRenderer.FxPresentationStats fx = host.mapView().getFxPresentationStats();
                                ActiveGpuContextReport gpu = host.mapView().getActiveGpuContextReport();
                                Runtime rt = Runtime.getRuntime();
                                double heapMb = (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
                                String fullWindow;
                                try {
                                    fullWindow = new com.fasterxml.jackson.databind.ObjectMapper()
                                            .writeValueAsString(host.mapView().endFrameTrial());
                                } catch (Exception e) {
                                    snap.completeExceptionally(e);
                                    return;
                                }
                                trialFps.add(rs.fps());
                                snap.complete(String.format(Locale.US,
                                        "{\"trial\":%d,\"frames\":%d,\"fps\":%.2f,\"low1Fps\":%.2f,\"avgMs\":%.2f,\"p95Ms\":%.2f,\"p99Ms\":%.2f,\"fxPresentedFrames\":%d,\"fxPresentedFps\":%.2f,\"fxPresentedP95Ms\":%.2f,\"fxPresentedP99Ms\":%.2f,\"staleSkippedFrames\":%d,\"avgReadbackMs\":%.2f,\"maxFenceStallMs\":%.2f,\"bottleneckDiagnosis\":\"%s\",\"drawCalls\":%d,\"tris\":%d,\"trees\":%d,\"heapMb\":%.2f,\"vramUsedMb\":%d,\"gpuUtilPct\":%d,\"powerW\":%.2f,\"tempC\":%d,\"actualRenderer\":\"%s\",\"driverVersion\":\"%s\",\"actualMatchesRequested\":%s,\"fullWindow\":%s}",
                                        tNum, rs.frames(), rs.fps(), rs.onePercentLowFps(), rs.avgFrameMs(), rs.p95FrameMs(), rs.p99FrameMs(),
                                        fx.fxPresentedFrames(), fx.fxPresentedFps(), fx.fxPresentedP95Ms(), fx.fxPresentedP99Ms(),
                                        fx.staleSkippedFrames(), fx.avgReadbackMs(), fx.maxFenceStallMs(), esc(fx.bottleneckDiagnosis()),
                                        rs.drawCalls(), rs.triangles(), rs.activeTrees(), heapMb, gpu.vramUsedMb(), gpu.gpuUtilPct(),
                                        gpu.powerWatts(), gpu.tempCelsius(), esc(gpu.actualRenderer()), esc(gpu.driverVersion()),
                                        gpu.actualMatchesRequested(), fullWindow));
                            });
                            trialJsons.add(snap.get());
                            System.err.println("GO_BENCH_" + ch + "_" + motion + "_t" + t + ":" + trialJsons.get(trialJsons.size() - 1));
                            if (thermalAborted) break;
                        }
                        List<Double> sortedFps = new ArrayList<>(trialFps);
                        sortedFps.sort(Double::compareTo);
                        double medianFps = sortedFps.isEmpty() ? 0.0
                                : (sortedFps.size() % 2 == 1
                                ? sortedFps.get(sortedFps.size() / 2)
                                : (sortedFps.get(sortedFps.size() / 2 - 1) + sortedFps.get(sortedFps.size() / 2)) * 0.5);
                        runs.add(String.format(Locale.US,
                                "    {\"chapter\":\"%s\",\"motion\":\"%s\",\"quality\":\"%s\",\"res\":\"%dx%d\",\"gpuPreference\":\"%s\",\"fpsLimit\":%d,\"warmupSec\":%d,\"trialSec\":%d,\"medianFps\":%.2f,\"trials\":[%s]}",
                                esc(ch), esc(motion), quality.name(), width, height, gpuPref.name(), gs.fpsLimit(),
                                safeWarmup, safeTrialSec, medianFps, String.join(",", trialJsons)));
                        if (thermalAborted) break;
                    }
                    if (thermalAborted) break;
                }
                String json = "{\n  \"task\": \"GO\",\n"
                        + "  \"version\": \"" + GameVersion.VERSION + "\",\n"
                        + "  \"measurementScope\": \"lwjgl_offscreen_render_loop\",\n"
                        + "  \"prismVsyncRequested\": " + Boolean.parseBoolean(System.getProperty("prism.vsync", "true")) + ",\n"
                        + "  \"externalPresentMon\": \"DOĞRULANMADI\",\n"
                        + "  \"thermalCutoffC\": " + THERMAL_CUTOFF_CELSIUS + ",\n"
                        + "  \"thermalAborted\": " + thermalAborted + ",\n"
                        + "  \"abortReason\": \"" + esc(abortReason) + "\",\n"
                        + "  \"runs\": [\n" + String.join(",\n", runs) + "\n  ]\n}\n";
                writeFile(outputPath, json);
                System.err.println("GO_BENCH_SAVED:" + new File(outputPath).getAbsolutePath());
            } catch (Exception e) {
                e.printStackTrace(System.err);
            } finally {
                Platform.runLater(host::finishAndExit);
            }
        }, "vatan-go-bench");
        bench.setDaemon(true);
        bench.start();
    }

    private static String buildSoakJson(int plannedMin, int fpsCap, boolean aborted, String reason,
                                        long elapsedSec, List<String> samples) {
        return "{\n  \"version\": \"" + GameVersion.VERSION + "\",\n"
                + "  \"plannedMinutes\": " + plannedMin + ",\n"
                + "  \"elapsedSec\": " + elapsedSec + ",\n"
                + "  \"fpsCap\": " + fpsCap + ",\n"
                + "  \"thermalAborted\": " + aborted + ",\n"
                + "  \"note\": \"" + esc(reason) + "\",\n"
                + "  \"samples\": [\n" + String.join(",\n", samples) + "\n  ]\n}\n";
    }

    private static GraphicsSettings withFpsLimit(GraphicsSettings base, int limit, boolean vsync) {
        return new GraphicsSettings(base.rendererBackend(), base.quality(), base.gpuPreference(), base.manualGpuId(),
                base.renderScale(), base.shadowResolution(), base.textureQuality(), base.reflectionQuality(),
                base.terrainLod(), base.foliageDensity(), base.particleQuality(), base.antiAliasing(),
                limit, vsync);
    }

    private static void writeFile(String path, String content) throws Exception {
        File out = new File(path);
        if (out.getParentFile() != null) out.getParentFile().mkdirs();
        Files.writeString(out.toPath(), content, StandardCharsets.UTF_8);
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }
}
