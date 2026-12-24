package com.vatan.ui.model;

import java.util.List;
import java.util.Map;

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
        Map<String, RegionSnapshot> regions
) {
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
