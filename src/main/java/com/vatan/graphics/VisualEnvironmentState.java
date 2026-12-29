package com.vatan.graphics;

import java.util.Locale;
import java.util.Random;

/**
 * Unified visual environment state driving sky, cloud shadows, progressive rain wetness,
 * puddle SSR, snow depth, wind-linked foliage/banners/smoke, and dev-mode inspection toggles.
 *
 * <p>Uses its own isolated deterministic seed stream so visual variation NEVER consumes
 * or perturbs gameplay RNG.</p>
 */
public record VisualEnvironmentState(
        WeatherMode weatherMode,
        String season,
        float timeOfDay,
        float visibility,
        float windDirX,
        float windDirZ,
        float windSpeed,
        float rainIntensity,
        float snowIntensity,
        float wetness,
        float cloudCoverage,
        float cloudDriftSpeed,
        float effectiveTimeSec,
        RenderDebugMode renderMode,
        float splitRatio,
        int effectStage,
        int cityStage
) {
    public enum WeatherMode {
        DEFAULT,
        CLEAR,
        RAIN,
        SNOW,
        NIGHT;

        /** Shared with the JavaFX fallback so debug weather always overrides the calendar. */
        public String snowSeason(String calendar) {
            if (this == SNOW) return "WINTER";
            if (this != DEFAULT || !MapSnow.cold(calendar)) return null;
            return "HIGHLANDS".equalsIgnoreCase(calendar) ? "HIGHLANDS" : "WINTER";
        }

        public static WeatherMode fromString(String raw) {
            if (raw == null || raw.isBlank()) return DEFAULT;
            return switch (raw.trim().toLowerCase(Locale.ROOT)) {
                case "clear", "sunny", "acik" -> CLEAR;
                case "rain", "wet", "yagmur" -> RAIN;
                case "snow", "winter", "kar" -> SNOW;
                case "night", "gece" -> NIGHT;
                default -> DEFAULT;
            };
        }
    }

    /** Dedicated visual-only RNG (strictly isolated from gameplay logic). */
    public static Random createVisualRng(long worldSeed) {
        return new Random(worldSeed ^ 0x5A3C_9E37L);
    }

    public static VisualEnvironmentState compute(
            String chapterId,
            double crisisLevel,
            String seasonOverride,
            float timeOfDayNormalized,
            WeatherMode weatherOverride,
            float liveTimeSec,
            float fixedTimeSec,
            float prevWetness,
            float dtSec,
            RenderDebugMode renderMode,
            float splitRatio,
            int effectStage,
            int cityStage
    ) {
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        WeatherMode wm = weatherOverride == null ? WeatherMode.DEFAULT : weatherOverride;
        String snowSeason = wm.snowSeason(seasonOverride);
        boolean winter = snowSeason != null;
        boolean night = wm == WeatherMode.NIGHT || ("ch5".equals(ch) && wm == WeatherMode.DEFAULT);
        boolean rain = wm == WeatherMode.RAIN;

        float effTime = fixedTimeSec >= 0f ? fixedTimeSec : liveTimeSec;
        float c = (float) Math.max(0.0, Math.min(1.0, crisisLevel));

        float rainInt = rain ? 0.88f : 0.0f;
        float snowInt = winter ? ("ch4".equals(ch) ? 0.72f : ("ch5".equals(ch) ? 0.55f : 0.45f))
                : 0.0f;

        // Progressive wetting when raining, gradual drying when clear (never instant pop!)
        float targetWet = rain ? 1.0f : (snowInt > 0.4f ? 0.14f : 0.0f);
        float wet;
        if (fixedTimeSec >= 0f) {
            wet = targetWet;
        } else {
            float rate = targetWet > prevWetness ? 0.22f : 0.09f;
            float clampedDt = Math.max(0f, Math.min(0.25f, dtSec));
            wet = prevWetness + (targetWet - prevWetness) * Math.min(1f, clampedDt * rate * 8.0f);
            if (Math.abs(wet - targetWet) < 0.004f) wet = targetWet;
        }

        // Unified chapter-tuned wind vector driving trees, reeds, cloth banners & smoke plumes
        float windAngle = switch (ch) {
            case "ch4" -> 0.58f;  // Cold NE highland wind across Erzurum
            case "ch5" -> 2.15f;  // Ridge crosswind across Hakkari
            case "ch3" -> 0.92f;
            default -> 0.36f;     // Gentle valley breeze along Yeşilırmak
        };
        float windSpeed = rain ? 1.55f : (winter ? 1.25f : (night ? 0.95f : (0.72f + c * 0.35f)));
        float wx = (float) Math.cos(windAngle);
        float wz = (float) Math.sin(windAngle);

        float cloudCov = wm == WeatherMode.CLEAR ? 0.20f
                : (rain ? 0.82f
                : (winter ? 0.66f
                : (night ? 0.34f
                : switch (ch) {
                    case "ch2" -> 0.44f;
                    case "ch3" -> 0.58f;
                    default -> 0.46f;
                })));
        float vis = rain ? 0.68f : (winter ? 0.78f : (night ? 0.74f : 0.94f));
        float clampedSplit = Math.max(0f, Math.min(1f, splitRatio));
        int effStage = (effectStage <= 0 || effectStage > 8) ? 8 : effectStage;
        int cStage = (cityStage <= 0 || cityStage > 8) ? 8 : cityStage;
        float tod = night ? 0.92f : (wm == WeatherMode.CLEAR ? 0.28f : Math.max(0f, Math.min(1f, timeOfDayNormalized)));

        return new VisualEnvironmentState(
                wm,
                winter ? snowSeason : (night ? "NIGHT" : "TEMPERATE"),
                tod,
                vis,
                wx,
                wz,
                windSpeed,
                rainInt,
                snowInt,
                Math.max(0f, Math.min(1f, wet)),
                cloudCov,
                rain ? 0.032f : 0.018f * windSpeed,
                effTime,
                renderMode == null ? RenderDebugMode.FINAL : renderMode,
                clampedSplit,
                effStage,
                cStage
        );
    }

    public boolean effectEnabled(int stageIndex) {
        return effectStage >= stageIndex;
    }

    public boolean cityLayerEnabled(int layerIndex) {
        return cityStage >= layerIndex;
    }
}
