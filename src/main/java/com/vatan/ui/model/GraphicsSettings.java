package com.vatan.ui.model;

import com.vatan.gpu.GpuAdapterInfo;
import com.vatan.gpu.GpuPreference;
import com.vatan.graphics.RendererBackendType;

import java.util.List;

/**
 * VATAN v6.0.0 kapsamlı grafik, GPU yönlendirme ve performans ayarları modeli.
 */
public record GraphicsSettings(
        RendererBackendType rendererBackend,
        GraphicsQuality quality,
        GpuPreference gpuPreference,
        String manualGpuId,
        double renderScale,
        int shadowResolution,
        String textureQuality,
        String reflectionQuality,
        String terrainLod,
        double foliageDensity,
        String particleQuality,
        int antiAliasing,
        int fpsLimit,
        boolean vsync
) {
    public static GraphicsSettings defaults() {
        return fromProfile(GraphicsQuality.HIGH, RendererBackendType.AUTO, GpuPreference.AUTO_DGPU, "");
    }

    public static GraphicsSettings fromProfile(GraphicsQuality q,
                                               RendererBackendType backend,
                                               GpuPreference gpuPref,
                                               String manualGpuId) {
        GraphicsQuality gq = q == null ? GraphicsQuality.HIGH : q;
        String tex = switch (gq) {
            case POTATO -> "LOW";
            case LOW, MEDIUM -> "MEDIUM";
            case HIGH -> "HIGH";
            case ULTRA, CINEMATIC -> "ULTRA";
        };
        String refl = switch (gq) {
            case POTATO, LOW -> "OFF";
            case MEDIUM -> "BASIC";
            case HIGH -> "FRESNEL";
            case ULTRA, CINEMATIC -> "HIGH_FRESNEL";
        };
        String lod = switch (gq) {
            case POTATO -> "COARSE";
            case LOW, MEDIUM -> "BALANCED";
            case HIGH, ULTRA, CINEMATIC -> "FINE";
        };
        double foliage = switch (gq) {
            case POTATO -> 0.0;
            case LOW -> 0.25;
            case MEDIUM -> 0.55;
            case HIGH -> 1.00;
            case ULTRA -> 1.50;
            case CINEMATIC -> 2.00;
        };
        String part = switch (gq) {
            case POTATO -> "OFF";
            case LOW -> "LOW";
            case MEDIUM -> "MEDIUM";
            case HIGH -> "HIGH";
            case ULTRA, CINEMATIC -> "ULTRA";
        };
        return new GraphicsSettings(
                backend == null ? RendererBackendType.AUTO : backend,
                gq,
                gpuPref == null ? GpuPreference.AUTO_DGPU : gpuPref,
                manualGpuId == null ? "" : manualGpuId,
                gq.getRenderScale(),
                gq.getShadowResolution(),
                tex,
                refl,
                lod,
                foliage,
                part,
                gq.getMsaaSamples(),
                gq.getTargetFps(),
                gq != GraphicsQuality.ULTRA
        );
    }

    public int effectiveTreeCount() {
        return Math.max(0, Math.min(3600, (int) Math.round(quality.getFoliageTrees() * Math.max(0.0, Math.min(2.0, foliageDensity)))));
    }

    public int effectiveParticleCount() {
        double mult = switch (particleQuality == null ? "HIGH" : particleQuality.toUpperCase(java.util.Locale.ROOT)) {
            case "OFF" -> 0.0;
            case "LOW" -> 0.4;
            case "MEDIUM" -> 0.7;
            case "ULTRA" -> 1.4;
            default -> 1.0;
        };
        return Math.max(0, Math.min(2800, (int) Math.round(quality.getParticleCount() * mult)));
    }

    public double clampedRenderScale() {
        return Math.max(0.50, Math.min(1.50, renderScale <= 0 ? quality.getRenderScale() : renderScale));
    }

    public GraphicsQuality nextQuality() {
        return quality.next();
    }

    /**
     * Keşfedilen donanıma göre en uygun dengeli grafik profilini önerir.
     */
    public static GraphicsQuality recommendForHardware(List<GpuAdapterInfo> adapters) {
        if (adapters == null || adapters.isEmpty()) {
            return GraphicsQuality.MEDIUM;
        }
        long bestDiscreteVram = 0L;
        boolean hasIntegrated = false;
        for (GpuAdapterInfo a : adapters) {
            if (a.isDiscrete() && a.dedicatedVramMb() > bestDiscreteVram) {
                bestDiscreteVram = a.dedicatedVramMb();
            } else if (a.isIntegrated()) {
                hasIntegrated = true;
            }
        }
        if (bestDiscreteVram >= 8000L) return GraphicsQuality.ULTRA;
        if (bestDiscreteVram >= 4000L) return GraphicsQuality.HIGH;
        if (bestDiscreteVram > 0L) return GraphicsQuality.MEDIUM;
        if (hasIntegrated) return GraphicsQuality.MEDIUM;
        return GraphicsQuality.POTATO;
    }
}
