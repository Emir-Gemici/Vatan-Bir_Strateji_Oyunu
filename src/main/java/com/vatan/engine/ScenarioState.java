package com.vatan.engine;

import com.vatan.core.RenkliYazici;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ScenarioState implements RenkliYazici {
    public static final int MIN_REGION = 0;
    public static final int MAX_REGION = 25;
    public static final int MIN_TRUST = -100;
    public static final int MAX_TRUST = 100;

    private Map<String, Integer> stats = new LinkedHashMap<>();
    private Map<String, Integer> regions = new LinkedHashMap<>();
    private Map<String, Integer> relationships = new LinkedHashMap<>();
    private List<DelayedConsequence> pendingConsequences = new ArrayList<>();
    private Set<String> resolvedConsequenceIds = new LinkedHashSet<>();
    private List<String> memoryLog = new ArrayList<>();
    private Set<String> flags = new LinkedHashSet<>();
    private String route = "TARIHSEL";
    private boolean ended;
    private String forcedEndingId;
    private int divergenceTurn;
    private String divergenceNote;
    private long runSeed;

    private static final SecureRandom SEED_RNG = new SecureRandom();

    public ScenarioState() {
    }

    public static long generateRunSeed() {
        long s = SEED_RNG.nextLong();
        return s == 0L ? 1L : s;
    }

    public static ScenarioState baslat(ScenarioDefinition def) {
        return baslat(def, 0L);
    }

    public static ScenarioState baslat(ScenarioDefinition def, long runSeed) {
        ScenarioState state = new ScenarioState();
        state.runSeed = runSeed;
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
        if (def.getInitialRelationships() != null) {
            for (Map.Entry<String, Integer> e : def.getInitialRelationships().entrySet()) {
                state.relationships.put(e.getKey(), clamp(e.getValue(), MIN_TRUST, MAX_TRUST));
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
            boolean en = com.vatan.ui.UiI18n.isEnglish();
            String lbl = en ? ChoiceSignalFormatter.shortLabel(null, def.getId(), true) : def.getLabel();
            String yazi = en
                    ? (lbl + (fark > 0 ? " +" : " -") + Math.abs(fark) + " (" + yeni + "/" + def.getMax() + ")\n")
                    : (lbl + " " + Math.abs(fark) + (fark > 0 ? " arttı" : " azaldı") + " (" + yeni + "/" + def.getMax() + ")\n");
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
            boolean en = com.vatan.ui.UiI18n.isEnglish();
            String yazi = en
                    ? (regionName + " Control " + (fark > 0 ? "+" : "-") + Math.abs(fark) + " (" + yeni + "/" + MAX_REGION + ")\n")
                    : (regionName + " Hakimiyeti " + Math.abs(fark) + (fark > 0 ? " arttı" : " azaldı") + " (" + yeni + "/" + MAX_REGION + ")\n");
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

    public int getRelationship(String characterName) {
        return characterName == null ? 0 : relationships.getOrDefault(characterName, 0);
    }

    public int changeRelationship(String characterName, int delta) {
        if (characterName == null || characterName.isBlank()) return 0;
        int prev = getRelationship(characterName);
        int next = clamp(prev + delta, MIN_TRUST, MAX_TRUST);
        relationships.put(characterName, next);
        return next - prev;
    }

    public void recordMemory(String note) {
        if (note != null && !note.isBlank() && !memoryLog.contains(note.trim())) {
            memoryLog.add(note.trim());
            if (memoryLog.size() > 40) {
                memoryLog.remove(0);
            }
        }
    }

    public void scheduleConsequence(DelayedConsequence effect, int currentTurn) {
        if (effect == null) return;
        String id = effect.getId();
        if (id != null && !id.isBlank()) {
            String trimmed = id.trim();
            if (resolvedConsequenceIds.contains(trimmed)) {
                return;
            }
            for (DelayedConsequence existing : pendingConsequences) {
                if (existing != null && trimmed.equals(existing.getId())) {
                    return;
                }
            }
        }
        int trigger = currentTurn + Math.max(1, effect.getAfterTurns());
        pendingConsequences.add(effect.copyWithTurns(currentTurn, trigger));
    }

    public void markDivergence(int turn, String note) {
        if (this.divergenceTurn <= 0 && turn > 0) {
            this.divergenceTurn = turn;
            this.divergenceNote = note == null ? "" : note.trim();
        }
    }

    public ScenarioState copy() {
        ScenarioState copy = new ScenarioState();
        copy.stats = new LinkedHashMap<>(this.stats);
        copy.regions = new LinkedHashMap<>(this.regions);
        copy.relationships = new LinkedHashMap<>(this.relationships);
        copy.pendingConsequences = new ArrayList<>();
        for (DelayedConsequence d : this.pendingConsequences) {
            if (d != null) {
                copy.pendingConsequences.add(d.copyWithTurns(d.getOriginTurn(), d.getTriggerTurn()));
            }
        }
        copy.resolvedConsequenceIds = new LinkedHashSet<>();
        for (String rid : this.resolvedConsequenceIds) {
            if (rid != null && !rid.isBlank()) copy.resolvedConsequenceIds.add(rid);
        }
        copy.memoryLog = new ArrayList<>();
        for (String m : this.memoryLog) {
            if (m != null && !m.isBlank()) copy.memoryLog.add(m);
        }
        copy.flags = new LinkedHashSet<>();
        for (String f : this.flags) {
            if (f != null && !f.isBlank()) copy.flags.add(f);
        }
        copy.route = (this.route == null || this.route.isBlank()) ? "TARIHSEL" : this.route;
        copy.ended = this.ended;
        copy.forcedEndingId = this.forcedEndingId;
        copy.divergenceTurn = this.divergenceTurn;
        copy.divergenceNote = this.divergenceNote;
        copy.runSeed = this.runSeed;
        return copy;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public Map<String, Integer> getStats() { return stats; }
    public void setStats(Map<String, Integer> stats) { this.stats = stats == null ? new LinkedHashMap<>() : new LinkedHashMap<>(stats); }
    public Map<String, Integer> getRegions() { return regions; }
    public void setRegions(Map<String, Integer> regions) { this.regions = regions == null ? new LinkedHashMap<>() : new LinkedHashMap<>(regions); }
    public Map<String, Integer> getRelationships() { return relationships; }
    public void setRelationships(Map<String, Integer> relationships) { this.relationships = relationships == null ? new LinkedHashMap<>() : new LinkedHashMap<>(relationships); }
    public List<DelayedConsequence> getPendingConsequences() { return pendingConsequences; }
    public void setPendingConsequences(List<DelayedConsequence> pendingConsequences) {
        this.pendingConsequences = new ArrayList<>();
        if (pendingConsequences != null) {
            for (DelayedConsequence d : pendingConsequences) {
                if (d != null) this.pendingConsequences.add(d);
            }
        }
    }
    public Set<String> getResolvedConsequenceIds() { return resolvedConsequenceIds; }
    public void setResolvedConsequenceIds(Set<String> resolvedConsequenceIds) {
        this.resolvedConsequenceIds = new LinkedHashSet<>();
        if (resolvedConsequenceIds != null) {
            for (String rid : resolvedConsequenceIds) {
                if (rid != null && !rid.isBlank()) this.resolvedConsequenceIds.add(rid.trim());
            }
        }
    }
    public List<String> getMemoryLog() { return memoryLog; }
    public void setMemoryLog(List<String> memoryLog) {
        this.memoryLog = new ArrayList<>();
        if (memoryLog != null) {
            for (String m : memoryLog) {
                if (m != null && !m.isBlank()) this.memoryLog.add(m);
            }
        }
    }
    public Set<String> getFlags() { return flags; }
    public void setFlags(Set<String> flags) {
        this.flags = new LinkedHashSet<>();
        if (flags != null) {
            for (String f : flags) {
                if (f != null && !f.isBlank()) this.flags.add(f);
            }
        }
    }
    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = (route == null || route.isBlank()) ? "TARIHSEL" : route; }
    public int getDivergenceTurn() { return divergenceTurn; }
    public void setDivergenceTurn(int divergenceTurn) { this.divergenceTurn = divergenceTurn; }
    public String getDivergenceNote() { return divergenceNote; }
    public void setDivergenceNote(String divergenceNote) { this.divergenceNote = divergenceNote; }
    public boolean isEnded() { return ended; }
    public void setEnded(boolean ended) { this.ended = ended; }
    public String getForcedEndingId() { return forcedEndingId; }
    public void setForcedEndingId(String forcedEndingId) { this.forcedEndingId = forcedEndingId; }
    public long getRunSeed() { return runSeed; }
    public void setRunSeed(long runSeed) { this.runSeed = runSeed; }
}
