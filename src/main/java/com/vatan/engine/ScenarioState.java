package com.vatan.engine;

import com.vatan.core.RenkliYazici;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class ScenarioState implements RenkliYazici {
    public static final int MIN_REGION = 0;
    public static final int MAX_REGION = 25;

    private Map<String, Integer> stats = new LinkedHashMap<>();
    private Map<String, Integer> regions = new LinkedHashMap<>();
    private Set<String> flags = new LinkedHashSet<>();
    private String route = "TARIHSEL";
    private boolean ended;
    private String forcedEndingId;

    public ScenarioState() {
    }

    public static ScenarioState baslat(ScenarioDefinition def) {
        ScenarioState state = new ScenarioState();
        if (def.getStats() != null) {
            for (StatDefinition s : def.getStats()) {
                state.stats.put(s.getId(), clamp(s.getInitial(), s.getMin(), s.getMax()));
            }
        }
        if (def.getInitialRegions() != null) {
            for (Map.Entry<String, Integer> e : def.getInitialRegions().entrySet()) {
                state.regions.put(e.getKey(), clamp(e.getValue(), MIN_REGION, MAX_REGION));
            }
        }
        state.route = (def.getInitialRoute() == null || def.getInitialRoute().isBlank())
                ? "TARIHSEL"
                : def.getInitialRoute();
        return state;
    }

    public int getStat(String id) {
        return stats.getOrDefault(id, 0);
    }

    public void setStat(StatDefinition def, int value) {
        stats.put(def.getId(), clamp(value, def.getMin(), def.getMax()));
    }

    public int statDegistir(StatDefinition def, int delta, boolean sessiz) {
        int eski = getStat(def.getId());
        int yeni = clamp(eski + delta, def.getMin(), def.getMax());
        stats.put(def.getId(), yeni);
        int fark = yeni - eski;
        if (!sessiz && fark != 0) {
            boolean iyi = def.isInverted() ? fark < 0 : fark > 0;
            String yazi = def.getLabel() + " " + Math.abs(fark) + (fark > 0 ? " arttı" : " azaldı") + " (" + yeni + "/" + def.getMax() + ")\n";
            if (iyi) {
                yesilYaz("  [+] " + yazi);
            } else {
                kirmiziYaz("  [-] " + yazi);
            }
        }
        return fark;
    }

    public int getRegion(String regionName) {
        return regions.getOrDefault(regionName, 0);
    }

    public int bolgeDegistir(String regionName, int delta, boolean sessiz) {
        int eski = getRegion(regionName);
        int yeni = clamp(eski + delta, MIN_REGION, MAX_REGION);
        regions.put(regionName, yeni);
        int fark = yeni - eski;
        if (!sessiz && fark != 0) {
            String yazi = regionName + " Hakimiyeti " + Math.abs(fark) + (fark > 0 ? " arttı" : " azaldı") + " (" + yeni + "/" + MAX_REGION + ")\n";
            if (fark > 0) {
                yesilYaz("  [◆] " + yazi);
            } else {
                kirmiziYaz("  [◆] " + yazi);
            }
        }
        return fark;
    }

    public boolean hasFlag(String flag) {
        return flag != null && flags.contains(flag);
    }

    public void addFlag(String flag) {
        if (flag != null && !flag.isBlank()) {
            flags.add(flag.trim());
        }
    }

    public void removeFlag(String flag) {
        if (flag != null) {
            flags.remove(flag.trim());
        }
    }

    public ScenarioState copy() {
        ScenarioState copy = new ScenarioState();
        copy.stats = new LinkedHashMap<>(this.stats);
        copy.regions = new LinkedHashMap<>(this.regions);
        copy.flags = new LinkedHashSet<>(this.flags);
        copy.route = this.route;
        copy.ended = this.ended;
        copy.forcedEndingId = this.forcedEndingId;
        return copy;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public Map<String, Integer> getStats() { return stats; }
    public void setStats(Map<String, Integer> stats) { this.stats = stats == null ? new LinkedHashMap<>() : new LinkedHashMap<>(stats); }
    public Map<String, Integer> getRegions() { return regions; }
    public void setRegions(Map<String, Integer> regions) { this.regions = regions == null ? new LinkedHashMap<>() : new LinkedHashMap<>(regions); }
    public Set<String> getFlags() { return flags; }
    public void setFlags(Set<String> flags) { this.flags = flags == null ? new LinkedHashSet<>() : new LinkedHashSet<>(flags); }
    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }
    public boolean isEnded() { return ended; }
    public void setEnded(boolean ended) { this.ended = ended; }
    public String getForcedEndingId() { return forcedEndingId; }
    public void setForcedEndingId(String forcedEndingId) { this.forcedEndingId = forcedEndingId; }
}
