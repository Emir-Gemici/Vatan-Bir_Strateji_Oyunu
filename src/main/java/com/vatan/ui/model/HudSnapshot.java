package com.vatan.ui.model;

import com.vatan.core.KararKaydi;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record HudSnapshot(
        String chapterId,
        String chapterTitle,
        String eraLabel,
        String route,
        int turn,
        int totalTurns,
        EraTheme theme,
        WarMapLayout.MapProfile mapProfile,
        String focusRegion,
        double crisisLevel,
        List<StatSnapshot> stats,
        Map<String, RegionSnapshot> regions,
        Set<String> flags,
        Set<String> choiceIds
) {
    public HudSnapshot {
        stats = List.copyOf(stats);
        regions = Collections.unmodifiableMap(new LinkedHashMap<>(regions));
        flags = Set.copyOf(flags);
        choiceIds = Set.copyOf(choiceIds);
    }

    public HudSnapshot(String chapterId, String chapterTitle, String eraLabel, String route,
                       int turn, int totalTurns, EraTheme theme, WarMapLayout.MapProfile mapProfile,
                       String focusRegion, double crisisLevel, List<StatSnapshot> stats,
                       Map<String, RegionSnapshot> regions) {
        this(chapterId, chapterTitle, eraLabel, route, turn, totalTurns, theme, mapProfile,
                focusRegion, crisisLevel, stats, regions, Set.of(), Set.of());
    }

    /** Preserve the original raw choice ID. The displayed slot can change with seed and locks. */
    public static Set<String> recordedChoices(String chapter, int turn, List<KararKaydi> history) {
        Set<String> ids = new HashSet<>();
        for (KararKaydi item : history) {
            if (item == null || item.getTur() < 1 || item.getTur() > turn) continue;
            String event = item.getEventId(), id = item.getChoiceId();
            if (event != null && event.startsWith(chapter + "_") && id != null
                    && id.startsWith(event + "#")) ids.add(id);
        }
        return Set.copyOf(ids);
    }

    public record StatSnapshot(
            String id,
            String label,
            int value,
            int min,
            int max,
            boolean inverted
    ) {
        public double ratio() {
            if (max <= min) return 1.0;
            double r = (double) (value - min) / (max - min);
            r = Math.max(0.0, Math.min(1.0, r));
            return inverted ? 1.0 - r : r;
        }
    }

    public record RegionSnapshot(
            String name,
            int value,
            int max
    ) {
        public double ratio() {
            if (max <= 0) return 0.0;
            return Math.max(0.0, Math.min(1.0, (double) value / max));
        }
    }
}
