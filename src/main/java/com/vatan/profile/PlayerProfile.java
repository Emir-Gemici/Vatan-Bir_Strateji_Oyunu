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
    private boolean sfxEnabled = true;
    private boolean telemetryOverlay = false;
    private double musicVolume = 0.72;
    private double voiceVolume = 0.95;
    private double sfxVolume = 0.80;
    private String textSpeed = "INSTANT";
    private int fontSizeOffset = 0;
    private boolean subtitlesEnabled = true;
    private boolean reducedMotion = false;
    private String language = "tr";
    private boolean tutorialCompleted = false;
    private Set<String> unlockedCodexIds = new LinkedHashSet<>();
    private boolean cleanAudioOnly = false;
    private String musicPlaylistMode = "SHUFFLE";
    private String displayResolution = "AUTO";
    private String windowMode = "WINDOWED";
    private String uiScaleMode = "AUTO";
    private boolean extendedStoryMode = true;
    private String difficultyMode = "BALANCED";
    private boolean localMetricsOptIn = false;
    private boolean overlayCompatMode = false;
    private String rendererBackend = "AUTO";
    private String gpuPreference = "AUTO_DGPU";
    private String manualGpuId = "";
    private String manualGpuKind = "";
    private double renderScale = 0.0;
    private int shadowResolution = 0;
    private String textureQuality = "";
    private String reflectionQuality = "";
    private String terrainLod = "";
    private double foliageDensity = -1.0;
    private String particleQuality = "";
    private int antiAliasing = -1;
    private int fpsLimit = 0;
    private boolean vsync = true;
    private String colorblindMode = "NONE";
    private Map<String, String> keyBindings = new LinkedHashMap<>();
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
        this.discoveredNodes = sanitizeNodeMap(discoveredNodes);
    }

    public Map<String, Set<String>> getDiscoveredEndings() { return discoveredEndings; }
    public void setDiscoveredEndings(Map<String, Set<String>> discoveredEndings) {
        this.discoveredEndings = sanitizeNodeMap(discoveredEndings);
    }

    private static Map<String, Set<String>> sanitizeNodeMap(Map<String, Set<String>> raw) {
        Map<String, Set<String>> out = new LinkedHashMap<>();
        if (raw == null) return out;
        for (Map.Entry<String, Set<String>> e : raw.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            Set<String> clean = new LinkedHashSet<>();
            for (String v : e.getValue()) {
                if (v != null && !v.isBlank()) clean.add(v);
            }
            out.put(e.getKey(), clean);
        }
        return out;
    }

    public String getGraphicsQuality() { return graphicsQuality; }
    public void setGraphicsQuality(String graphicsQuality) {
        this.graphicsQuality = (graphicsQuality == null || graphicsQuality.isBlank()) ? "HIGH" : graphicsQuality;
    }

    public boolean isSfxEnabled() { return sfxEnabled; }
    public void setSfxEnabled(boolean sfxEnabled) { this.sfxEnabled = sfxEnabled; }

    public boolean isTelemetryOverlay() { return telemetryOverlay; }
    public void setTelemetryOverlay(boolean telemetryOverlay) { this.telemetryOverlay = telemetryOverlay; }

    public double getMusicVolume() { return musicVolume; }
    public void setMusicVolume(double musicVolume) { this.musicVolume = clampUnit(musicVolume, 0.72); }

    public double getVoiceVolume() { return voiceVolume; }
    public void setVoiceVolume(double voiceVolume) { this.voiceVolume = clampUnit(voiceVolume, 0.95); }

    public double getSfxVolume() { return sfxVolume; }
    public void setSfxVolume(double sfxVolume) { this.sfxVolume = clampUnit(sfxVolume, 0.80); }

    public String getTextSpeed() { return textSpeed; }
    public void setTextSpeed(String textSpeed) {
        this.textSpeed = (textSpeed == null || textSpeed.isBlank()) ? "INSTANT" : textSpeed;
    }

    public int getFontSizeOffset() { return fontSizeOffset; }
    public void setFontSizeOffset(int fontSizeOffset) { this.fontSizeOffset = Math.max(-2, Math.min(4, fontSizeOffset)); }

    public boolean isSubtitlesEnabled() { return subtitlesEnabled; }
    public void setSubtitlesEnabled(boolean subtitlesEnabled) { this.subtitlesEnabled = subtitlesEnabled; }

    public boolean isReducedMotion() { return reducedMotion; }
    public void setReducedMotion(boolean reducedMotion) { this.reducedMotion = reducedMotion; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) {
        this.language = (language != null && language.equalsIgnoreCase("en")) ? "en" : "tr";
    }

    public boolean isTutorialCompleted() { return tutorialCompleted; }
    public void setTutorialCompleted(boolean tutorialCompleted) { this.tutorialCompleted = tutorialCompleted; }

    public Set<String> getUnlockedCodexIds() { return unlockedCodexIds; }
    public void setUnlockedCodexIds(Set<String> unlockedCodexIds) {
        Set<String> clean = new LinkedHashSet<>();
        if (unlockedCodexIds != null) {
            for (String id : unlockedCodexIds) {
                if (id != null && !id.isBlank()) clean.add(id.trim());
            }
        }
        this.unlockedCodexIds = clean;
    }

    public boolean isCleanAudioOnly() { return cleanAudioOnly; }
    public void setCleanAudioOnly(boolean cleanAudioOnly) { this.cleanAudioOnly = cleanAudioOnly; }

    public String getMusicPlaylistMode() { return musicPlaylistMode; }
    public void setMusicPlaylistMode(String musicPlaylistMode) {
        this.musicPlaylistMode = com.vatan.core.OriginalAmbientAudio.PlaylistMode.fromString(musicPlaylistMode).name();
    }

    public String getDisplayResolution() { return displayResolution; }
    public void setDisplayResolution(String displayResolution) {
        this.displayResolution = (displayResolution == null || displayResolution.isBlank()) ? "AUTO" : displayResolution.trim();
    }

    public String getWindowMode() { return windowMode; }
    public void setWindowMode(String windowMode) {
        this.windowMode = (windowMode == null || windowMode.isBlank()) ? "WINDOWED" : windowMode.trim();
    }

    public String getUiScaleMode() { return uiScaleMode; }
    public void setUiScaleMode(String uiScaleMode) {
        this.uiScaleMode = (uiScaleMode == null || uiScaleMode.isBlank()) ? "AUTO" : uiScaleMode.trim();
    }

    public boolean isExtendedStoryMode() { return extendedStoryMode; }
    public void setExtendedStoryMode(boolean extendedStoryMode) { this.extendedStoryMode = extendedStoryMode; }

    public String getDifficultyMode() { return difficultyMode; }
    public void setDifficultyMode(String difficultyMode) {
        this.difficultyMode = com.vatan.gameplay.DifficultyMode.fromString(difficultyMode).name();
    }

    public boolean isLocalMetricsOptIn() { return localMetricsOptIn; }
    public void setLocalMetricsOptIn(boolean localMetricsOptIn) { this.localMetricsOptIn = localMetricsOptIn; }

    public String getRendererBackend() { return rendererBackend; }
    public void setRendererBackend(String rendererBackend) {
        this.rendererBackend = com.vatan.graphics.RendererBackendType.fromString(rendererBackend).name();
    }

    public String getGpuPreference() { return gpuPreference; }
    public void setGpuPreference(String gpuPreference) {
        this.gpuPreference = com.vatan.gpu.GpuPreference.fromString(gpuPreference).name();
    }

    public String getManualGpuId() { return manualGpuId; }
    public void setManualGpuId(String manualGpuId) { this.manualGpuId = manualGpuId == null ? "" : manualGpuId.trim(); }

    public String getManualGpuKind() { return manualGpuKind; }
    public void setManualGpuKind(String manualGpuKind) { this.manualGpuKind = manualGpuKind == null ? "" : manualGpuKind.trim(); }

    public double getRenderScale() { return renderScale; }
    public void setRenderScale(double renderScale) { this.renderScale = renderScale; }

    public int getShadowResolution() { return shadowResolution; }
    public void setShadowResolution(int shadowResolution) { this.shadowResolution = Math.max(0, Math.min(4096, shadowResolution)); }

    public String getTextureQuality() { return textureQuality; }
    public void setTextureQuality(String textureQuality) { this.textureQuality = textureQuality == null ? "" : textureQuality.trim(); }

    public String getReflectionQuality() { return reflectionQuality; }
    public void setReflectionQuality(String reflectionQuality) { this.reflectionQuality = reflectionQuality == null ? "" : reflectionQuality.trim(); }

    public String getTerrainLod() { return terrainLod; }
    public void setTerrainLod(String terrainLod) { this.terrainLod = terrainLod == null ? "" : terrainLod.trim(); }

    public double getFoliageDensity() { return foliageDensity; }
    public void setFoliageDensity(double foliageDensity) { this.foliageDensity = foliageDensity; }

    public String getParticleQuality() { return particleQuality; }
    public void setParticleQuality(String particleQuality) { this.particleQuality = particleQuality == null ? "" : particleQuality.trim(); }

    public int getAntiAliasing() { return antiAliasing; }
    public void setAntiAliasing(int antiAliasing) { this.antiAliasing = Math.max(-1, Math.min(8, antiAliasing)); }

    public int getFpsLimit() { return fpsLimit; }
    public void setFpsLimit(int fpsLimit) { this.fpsLimit = Math.max(0, Math.min(360, fpsLimit)); }

    public boolean isVsync() { return vsync; }
    public void setVsync(boolean vsync) { this.vsync = vsync; }

    public String getColorblindMode() { return colorblindMode; }
    public void setColorblindMode(String colorblindMode) {
        this.colorblindMode = (colorblindMode == null || colorblindMode.isBlank()) ? "NONE" : colorblindMode.trim().toUpperCase(java.util.Locale.ROOT);
    }

    public Map<String, String> getKeyBindings() { return keyBindings; }
    public void setKeyBindings(Map<String, String> keyBindings) {
        Map<String, String> clean = new LinkedHashMap<>();
        if (keyBindings != null) {
            for (Map.Entry<String, String> e : keyBindings.entrySet()) {
                if (e.getKey() != null && !e.getKey().isBlank() && e.getValue() != null && !e.getValue().isBlank()) {
                    clean.put(e.getKey().trim(), e.getValue().trim());
                }
            }
        }
        this.keyBindings = clean;
    }

    private static double clampUnit(double value, double fallback) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return fallback;
        return Math.max(0.0, Math.min(1.0, value));
    }

    public int getBestQuizScore() { return bestQuizScore; }
    public void setBestQuizScore(int bestQuizScore) { this.bestQuizScore = bestQuizScore; }

    public int getTotalQuizQuestions() { return totalQuizQuestions; }
    public void setTotalQuizQuestions(int totalQuizQuestions) { this.totalQuizQuestions = totalQuizQuestions; }

    public int getCommandActionsUsed() { return commandActionsUsed; }
    public void setCommandActionsUsed(int commandActionsUsed) { this.commandActionsUsed = commandActionsUsed; }

    public int getCouncilConsultations() { return councilConsultations; }
    public void setCouncilConsultations(int councilConsultations) { this.councilConsultations = councilConsultations; }

    public boolean isOverlayCompatMode() { return overlayCompatMode; }
    public void setOverlayCompatMode(boolean overlayCompatMode) { this.overlayCompatMode = overlayCompatMode; }
}
