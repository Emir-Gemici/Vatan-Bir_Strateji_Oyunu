package com.vatan.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ScenarioDefinition {
    private String id;
    private int chapterNumber;
    private String title;
    private String subtitle;
    private String eraLabel;
    private String themeId = "OTTOMAN_GOLDEN";
    private String introText;
    private String backgroundMusic;
    private Map<String, String> routeMusic = new HashMap<>();
    private List<StatDefinition> stats = new ArrayList<>();
    private Map<String, Integer> initialRegions = new LinkedHashMap<>();
    private Map<String, Integer> initialRelationships = new LinkedHashMap<>();
    private String initialRoute = "TARIHSEL";
    private List<ScenarioEvent> events = new ArrayList<>();
    private List<ScenarioEnding> endings = new ArrayList<>();
    private String closingTribute;
    private String realHistorySummary;

    public ScenarioDefinition() {
    }

    public StatDefinition findStat(String statId) {
        if (statId == null || stats == null) {
            return null;
        }
        for (StatDefinition def : stats) {
            if (statId.equals(def.getId())) {
                return def;
            }
        }
        return null;
    }

    public ScenarioEnding findEnding(String endingId) {
        if (endingId == null || endings == null) {
            return null;
        }
        for (ScenarioEnding ending : endings) {
            if (endingId.equals(ending.getId())) {
                return ending;
            }
        }
        return null;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getChapterNumber() { return chapterNumber; }
    public void setChapterNumber(int chapterNumber) { this.chapterNumber = chapterNumber; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
    public String getEraLabel() { return eraLabel; }
    public void setEraLabel(String eraLabel) { this.eraLabel = eraLabel; }
    public String getThemeId() { return themeId; }
    public void setThemeId(String themeId) { this.themeId = themeId; }
    public String getIntroText() { return introText; }
    public void setIntroText(String introText) { this.introText = introText; }
    public String getBackgroundMusic() { return backgroundMusic; }
    public void setBackgroundMusic(String backgroundMusic) { this.backgroundMusic = backgroundMusic; }
    public Map<String, String> getRouteMusic() { return routeMusic; }
    public void setRouteMusic(Map<String, String> routeMusic) { this.routeMusic = routeMusic == null ? new HashMap<>() : routeMusic; }
    public List<StatDefinition> getStats() { return stats; }
    public void setStats(List<StatDefinition> stats) { this.stats = stats == null ? new ArrayList<>() : stats; }
    public Map<String, Integer> getInitialRegions() { return initialRegions; }
    public void setInitialRegions(Map<String, Integer> initialRegions) { this.initialRegions = initialRegions == null ? new LinkedHashMap<>() : initialRegions; }
    public Map<String, Integer> getInitialRelationships() { return initialRelationships; }
    public void setInitialRelationships(Map<String, Integer> initialRelationships) { this.initialRelationships = initialRelationships == null ? new LinkedHashMap<>() : new LinkedHashMap<>(initialRelationships); }
    public String getInitialRoute() { return initialRoute; }
    public void setInitialRoute(String initialRoute) { this.initialRoute = initialRoute; }
    public List<ScenarioEvent> getEvents() { return events; }
    public void setEvents(List<ScenarioEvent> events) { this.events = events == null ? new ArrayList<>() : events; }
    public List<ScenarioEnding> getEndings() { return endings; }
    public void setEndings(List<ScenarioEnding> endings) { this.endings = endings == null ? new ArrayList<>() : endings; }
    public String getClosingTribute() { return closingTribute; }
    public void setClosingTribute(String closingTribute) { this.closingTribute = closingTribute; }
    public String getRealHistorySummary() { return realHistorySummary; }
    public void setRealHistorySummary(String realHistorySummary) { this.realHistorySummary = realHistorySummary; }
}
