package com.vatan.graphics;

/**
 * Aktif 3B render motorundan ölçülen gerçek kare, kaynak ve verimlilik istatistikleri.
 */
public record RenderStats(
        String backendName,
        long frames,
        double fps,
        double onePercentLowFps,
        double avgFrameMs,
        double p95FrameMs,
        double p99FrameMs,
        double loadTimeMs,
        int drawCalls,
        int triangles,
        int culledChunks,
        int activeTrees,
        int activeParticles,
        int shaderCacheHits,
        int activeGpuResources
) {
    public static RenderStats empty(String backendName) {
        return new RenderStats(backendName, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }
}
