package com.vatan.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Observable changes at the end of one decision. Never used to drive the simulation. */
public record DecisionImpact(String region, Map<String, Integer> stats, Map<String, Integer> regions) {
    public DecisionImpact {
        region = region == null ? "" : region;
        stats = frozen(stats);
        regions = frozen(regions);
    }

    private static Map<String, Integer> frozen(Map<String, Integer> data) {
        if (data == null || data.isEmpty()) return Map.of();
        var copy = new LinkedHashMap<String, Integer>();
        data.forEach((id, value) -> {
            if (id != null && value != null && value != 0) copy.put(id, value);
        });
        return Collections.unmodifiableMap(copy);
    }

    public static DecisionImpact between(String region, Map<String, Integer> oldStats, Map<String, Integer> newStats,
                                         Map<String, Integer> oldRegions, Map<String, Integer> newRegions) {
        return new DecisionImpact(region, changes(oldStats, newStats), changes(oldRegions, newRegions));
    }

    private static Map<String, Integer> changes(Map<String, Integer> before, Map<String, Integer> after) {
        var result = new LinkedHashMap<String, Integer>();
        after.forEach((id, value) -> {
            Integer previous = before.get(id);
            if (previous != null && value != null && !previous.equals(value)) result.put(id, value - previous);
        });
        return result;
    }
}
