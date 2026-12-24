package com.vatan.profile;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class PlayerProfile {
    private Set<String> completedChapters = new LinkedHashSet<>();
    private Set<String> unlockedAchievements = new LinkedHashSet<>();
    private Map<String, Set<String>> discoveredNodes = new LinkedHashMap<>();
    private Map<String, Set<String>> discoveredEndings = new LinkedHashMap<>();
    private String graphicsQuality = "HIGH";
    private int bestQuizScore;
    private int totalQuizQuestions;
    private int commandActionsUsed;
    private int councilConsultations;

    public PlayerProfile() {
    }

    public boolean unlock(Achievement achievement) {
        return achievement != null && unlockedAchievements.add(achievement.name());
    }

    public boolean isUnlocked(Achievement achievement) {
        return achievement != null && unlockedAchievements.contains(achievement.name());
    }

    public Set<String> getCompletedChapters() { return completedChapters; }
    public void setCompletedChapters(Set<String> completedChapters) {
        this.completedChapters = completedChapters == null ? new LinkedHashSet<>() : new LinkedHashSet<>(completedChapters);
    }

    public Set<String> getUnlockedAchievements() { return unlockedAchievements; }
    public void setUnlockedAchievements(Set<String> unlockedAchievements) {
        this.unlockedAchievements = unlockedAchievements == null ? new LinkedHashSet<>() : new LinkedHashSet<>(unlockedAchievements);
    }

    public Map<String, Set<String>> getDiscoveredNodes() { return discoveredNodes; }
    public void setDiscoveredNodes(Map<String, Set<String>> discoveredNodes) {
        this.discoveredNodes = discoveredNodes == null ? new LinkedHashMap<>() : new LinkedHashMap<>(discoveredNodes);
    }

    public Map<String, Set<String>> getDiscoveredEndings() { return discoveredEndings; }
    public void setDiscoveredEndings(Map<String, Set<String>> discoveredEndings) {
        this.discoveredEndings = discoveredEndings == null ? new LinkedHashMap<>() : new LinkedHashMap<>(discoveredEndings);
    }

    public String getGraphicsQuality() { return graphicsQuality; }
    public void setGraphicsQuality(String graphicsQuality) {
        this.graphicsQuality = (graphicsQuality == null || graphicsQuality.isBlank()) ? "HIGH" : graphicsQuality;
    }

    public int getBestQuizScore() { return bestQuizScore; }
    public void setBestQuizScore(int bestQuizScore) { this.bestQuizScore = bestQuizScore; }

    public int getTotalQuizQuestions() { return totalQuizQuestions; }
    public void setTotalQuizQuestions(int totalQuizQuestions) { this.totalQuizQuestions = totalQuizQuestions; }

    public int getCommandActionsUsed() { return commandActionsUsed; }
    public void setCommandActionsUsed(int commandActionsUsed) { this.commandActionsUsed = commandActionsUsed; }

    public int getCouncilConsultations() { return councilConsultations; }
    public void setCouncilConsultations(int councilConsultations) { this.councilConsultations = councilConsultations; }
}
