package com.vatan.graphics;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Immutable read-only snapshot of verified gameplay state fed to the 3D presentation layer.
 * Never mutates scenarios, saves, or simulation state (FAZ 9 strict separation).
 */
public record WorldDecisionVisualState(
        String chapterId,
        Set<String> flags,
        Map<String, Integer> stats,
        String route
) {
    public enum AmasyaSupplyVisual {
        NONE,
        DISPATCHED, // Route A: supply carts crossing stone bridge + warm-lit active riverfront depot
        HELD        // Route B: stacked grain crates waiting motionless on riverbank
    }

    public static final WorldDecisionVisualState EMPTY =
            new WorldDecisionVisualState("ch1", Set.of(), Map.of(), "");

    public WorldDecisionVisualState {
        chapterId = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        flags = flags == null ? Set.of() : Collections.unmodifiableSet(new LinkedHashSet<>(flags));
        stats = stats == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(stats));
        route = route == null ? "" : route.trim().toUpperCase(Locale.ROOT);
    }

    public boolean hasAnyFlag(String... candidates) {
        if (flags.isEmpty() || candidates == null) return false;
        for (String c : candidates) {
            if (c != null && flags.contains(c)) return true;
            for (String f : flags) {
                if (c != null && f.equalsIgnoreCase(c)) return true;
            }
        }
        return false;
    }

    /** Ch1 Amasya decision reactivity (read-only visual reflection of verified choices). */
    public AmasyaSupplyVisual amasyaSupplyVisual() {
        if (hasAnyFlag("supply_dispatched", "kitlik_sevkiyat", "amasya_sevkiyat", "amasya_ambar_acildi", "tahil_sevkiyat")) {
            return AmasyaSupplyVisual.DISPATCHED;
        }
        if (hasAnyFlag("supply_held", "kitlik_stok", "amasya_stok", "amasya_narh_dengesi", "tahil_bekletildi")) {
            return AmasyaSupplyVisual.HELD;
        }
        return AmasyaSupplyVisual.NONE;
    }

    /** Ch2 rail/telegraph warm station lamps scale up with reform/diplomacy route or strong treasury/support. */
    public boolean ch2TelegraphActive() {
        if (!"ch2".equals(chapterId)) return false;
        return hasAnyFlag("hicaz_hatti", "telgraf_agi", "demiryolu_acildi")
                || route.contains("ISLAHAT") || route.contains("DENGE") || stats.getOrDefault("hazine", 0) >= 12;
    }

    /** Ch3 Great War front-line smoke intensity derived read-only from IndikatorlerCh3 stats. */
    public float ch3FrontSmokeIntensity() {
        if (!"ch3".equals(chapterId)) return 0.35f;
        int savas = stats.getOrDefault("savasGucu", stats.getOrDefault("orduGucu", 15));
        int cephe = stats.getOrDefault("cepheMorali", 15);
        return Math.max(0.25f, Math.min(1.0f, 0.40f + (30 - Math.min(30, cephe)) * 0.015f + savas * 0.008f));
    }

    /** Ch4 Erzurum winter supply depot lantern & convoy readiness (read-only). */
    public boolean ch4WinterConvoyActive() {
        if (!"ch4".equals(chapterId)) return false;
        return hasAnyFlag("kars_ikmal", "erzurum_konvoy", "sark_ikmal")
                || stats.getOrDefault("ikmal", stats.getOrDefault("cepheIkmali", 14)) >= 13;
    }

    /** Ch5 Hakkari outpost alert & searchlight sweep speed derived read-only from IndikatorlerCh5 stats. */
    public float ch5AlertLevel() {
        if (!"ch5".equals(chapterId)) return 0.5f;
        int pkk = stats.getOrDefault("pkkGucu", 12);
        int tsk = stats.getOrDefault("tskGucu", 12);
        return Math.max(0.25f, Math.min(1.0f, 0.35f + pkk * 0.032f - (tsk - 12) * 0.012f));
    }

    /** Compact cache key so renderer only rebuilds reactive prop meshes when visual state actually changes. */
    public String visualKey() {
        return chapterId + "|" + amasyaSupplyVisual().name()
                + "|" + ch2TelegraphActive()
                + "|" + ch4WinterConvoyActive()
                + "|" + route;
    }
}
