package com.vatan.graphics;

import com.vatan.ui.model.HudSnapshot;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** One completed HUD update, shared read-only by the FX and GL threads. */
public record WorldDecisionVisualState(
        String chapterId,
        Set<String> flags,
        Map<String, Integer> stats,
        Set<String> choiceIds
) {
    public enum AmasyaSupplyVisual { NONE, CARAVAN, OPEN_GRANARY }

    public static final WorldDecisionVisualState EMPTY =
            new WorldDecisionVisualState("", Set.of(), Map.of(), Set.of());

    public WorldDecisionVisualState {
        chapterId = chapterId == null ? "" : chapterId.trim().toLowerCase(Locale.ROOT);
        flags = Set.copyOf(flags);
        stats = Map.copyOf(stats);
        choiceIds = Set.copyOf(choiceIds);
    }

    public static WorldDecisionVisualState fromHud(HudSnapshot snapshot) {
        Map<String, Integer> values = new LinkedHashMap<>();
        for (var stat : snapshot.stats()) values.put(stat.id(), stat.value());
        return new WorldDecisionVisualState(snapshot.chapterId(), snapshot.flags(), values, snapshot.choiceIds());
    }

    /** Both remedies feed the town. Only the first encourages inbound grain caravans. */
    public AmasyaSupplyVisual amasyaSupplyVisual() {
        if (!"ch1".equals(chapterId)) return AmasyaSupplyVisual.NONE;
        boolean caravan = choiceIds.contains("ch1_04_amasya_kitlik#1");
        boolean open = choiceIds.contains("ch1_04_amasya_kitlik#2");
        if (caravan == open) return AmasyaSupplyVisual.NONE;
        return caravan ? AmasyaSupplyVisual.CARAVAN : AmasyaSupplyVisual.OPEN_GRANARY;
    }

    /** Treasury varies the palace lighting. New line lamps require the actual reform. */
    public int ch2PalaceLightLevel() {
        if (!"ch2".equals(chapterId)) return 0;
        return Math.clamp(stats.getOrDefault("hazineDurumu", 0), 0, 30);
    }

    public boolean ch2TelegraphActive() {
        return "ch2".equals(chapterId) && flags.contains("modern_telgraf");
    }

    public float ch3FrontSmokeIntensity() {
        if (!"ch3".equals(chapterId)) return 0.35f;
        float risk = stats.getOrDefault("savas", 0) / 5f;
        float morale = stats.getOrDefault("moral", 15) / 30f;
        float army = stats.getOrDefault("ordu", 15) / 30f;
        return Math.clamp(0.25f + risk * 0.45f + (1 - morale) * 0.20f + army * 0.10f, 0.25f, 1f);
    }

    public int ch4DepotStock() {
        if (!"ch4".equals(chapterId)) return 0;
        return Math.clamp(stats.getOrDefault("cepheIkmal", 0), 0, 30);
    }

    public boolean ch4WinterConvoyActive() {
        return "ch4".equals(chapterId) && (flags.contains("baku_ikmal_acildi")
                || flags.contains("batiya_yardim_gitti"));
    }

    public float ch5AlertLevel() {
        if (!"ch5".equals(chapterId)) return 0.5f;
        int pkk = stats.getOrDefault("pkk", 12);
        int tsk = stats.getOrDefault("tsk", 12);
        return Math.clamp(0.35f + pkk * 0.032f - (tsk - 12) * 0.012f, 0.25f, 1f);
    }

    /** Only geometry and local light changes need new meshes. Smoke and sweeps use uniforms. */
    public String visualKey() {
        return switch (chapterId) {
            case "ch1" -> chapterId + "|" + amasyaSupplyVisual();
            case "ch2" -> chapterId + "|" + ch2PalaceLightLevel() + "|" + ch2TelegraphActive();
            case "ch4" -> chapterId + "|" + ch4DepotStock() + "|" + ch4WinterConvoyActive();
            default -> chapterId;
        };
    }
}
