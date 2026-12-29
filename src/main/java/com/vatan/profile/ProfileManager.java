package com.vatan.profile;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.vatan.gameplay.FlowchartModel;
import com.vatan.ui.model.GraphicsQuality;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProfileManager {
    private final Path profilePath;
    private final ObjectMapper mapper;
    private PlayerProfile cached;

    public ProfileManager() {
        this(VatanProfileGuard.resolveVatanDir().resolve("profile.json"));
    }

    public ProfileManager(Path profilePath) {
        this.profilePath = profilePath;
        this.mapper = new ObjectMapper()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public Path getProfilePath() {
        return profilePath;
    }

    public synchronized PlayerProfile load() {
        if (cached != null) {
            return cached;
        }
        if (Files.exists(profilePath)) {
            try {
                PlayerProfile loaded = mapper.readValue(profilePath.toFile(), PlayerProfile.class);
                if (loaded != null) {
                    cached = loaded;
                    return cached;
                }
            } catch (Exception e) {
                try {
                    Path backup = profilePath.resolveSibling("profile.corrupt-" + System.currentTimeMillis() + ".json");
                    Files.copy(profilePath, backup, StandardCopyOption.REPLACE_EXISTING);
                    System.err.println("Profil okunamadı (yedeklendi: " + backup.getFileName() + "): " + e.getMessage());
                } catch (IOException ignored) {
                    System.err.println("Profil okunamadı, yeni profil başlatılıyor: " + e.getMessage());
                }
            }
        }
        cached = new PlayerProfile();
        return cached;
    }

    public synchronized void save(PlayerProfile profile) {
        this.cached = profile == null ? new PlayerProfile() : profile;
        Path tmp = null;
        try {
            Path parent = profilePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path dir = parent == null ? Path.of(".") : parent;
            tmp = Files.createTempFile(dir, "profile.", ".tmp");
            mapper.writeValue(tmp.toFile(), this.cached);
            try {
                Files.move(tmp, profilePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, profilePath, StandardCopyOption.REPLACE_EXISTING);
            }
            tmp = null;
        } catch (IOException e) {
            System.err.println("Profil kaydedilemedi: " + e.getMessage());
        } finally {
            if (tmp != null) {
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException ignored) {
                }
            }
        }
    }

    public synchronized List<Achievement> recordChapterCompletion(String chapterId, String tone, int historicalPct) {
        PlayerProfile p = load();
        List<Achievement> newly = new ArrayList<>();
        if (chapterId != null) {
            String cid = chapterId.toLowerCase(Locale.ROOT);
            Achievement chAch = switch (cid) {
                case "ch1" -> Achievement.CH1_COMPLETE;
                case "ch2" -> Achievement.CH2_COMPLETE;
                case "ch3" -> Achievement.CH3_COMPLETE;
                case "ch4" -> Achievement.CH4_COMPLETE;
                case "ch5" -> Achievement.CH5_COMPLETE;
                default -> null;
            };
            if (chAch != null) {
                p.getCompletedChapters().add(cid);
                if (p.unlock(chAch)) newly.add(chAch);
            }
        }
        if (p.getCompletedChapters().size() >= 5 && p.unlock(Achievement.ALL_CHAPTERS)) {
            newly.add(Achievement.ALL_CHAPTERS);
        }
        if ("GOOD".equalsIgnoreCase(tone) && p.unlock(Achievement.GOLDEN_ENDING)) {
            newly.add(Achievement.GOLDEN_ENDING);
        }
        if (historicalPct >= 75 && p.unlock(Achievement.HISTORICAL_PURIST)) {
            newly.add(Achievement.HISTORICAL_PURIST);
        } else if (historicalPct >= 0 && historicalPct < 45 && p.unlock(Achievement.ALT_HISTORY)) {
            newly.add(Achievement.ALT_HISTORY);
        }
        save(p);
        return newly;
    }

    public synchronized boolean recordCommandAction() {
        PlayerProfile p = load();
        p.setCommandActionsUsed(p.getCommandActionsUsed() + 1);
        boolean unlocked = p.unlock(Achievement.MAP_COMMANDER);
        save(p);
        return unlocked;
    }

    public synchronized boolean unlockAchievement(Achievement achievement) {
        if (achievement == null) return false;
        PlayerProfile p = load();
        if (p.unlock(achievement)) {
            save(p);
            return true;
        }
        return false;
    }

    public synchronized boolean recordCouncilConsult() {
        PlayerProfile p = load();
        p.setCouncilConsultations(p.getCouncilConsultations() + 1);
        boolean unlocked = p.unlock(Achievement.COUNCIL_LISTENER);
        save(p);
        return unlocked;
    }

    public synchronized boolean recordQuizResult(int score, int total) {
        PlayerProfile p = load();
        int prevTotal = p.getTotalQuizQuestions();
        int prevScore = p.getBestQuizScore();
        if (total > 0 && (prevTotal <= 0 || ((long) score * prevTotal) > ((long) prevScore * total))) {
            p.setBestQuizScore(score);
            p.setTotalQuizQuestions(total);
        }
        boolean unlocked = total > 0 && ((double) score / total) >= 0.80 && p.unlock(Achievement.QUIZ_MASTER);
        save(p);
        return unlocked;
    }

    public synchronized void recordNodeVisited(String chapterId, String nodeId) {
        if (chapterId == null || nodeId == null || nodeId.isBlank()) return;
        PlayerProfile p = load();
        if (p.getDiscoveredNodes()
                .computeIfAbsent(chapterId.toLowerCase(Locale.ROOT), k -> new LinkedHashSet<>())
                .add(nodeId)) {
            save(p);
        }
    }

    public synchronized void recordNodesVisitedBatch(String chapterId, Collection<String> nodeIds) {
        if (chapterId == null || nodeIds == null || nodeIds.isEmpty()) return;
        PlayerProfile p = load();
        Set<String> set = p.getDiscoveredNodes()
                .computeIfAbsent(chapterId.toLowerCase(Locale.ROOT), k -> new LinkedHashSet<>());
        boolean changed = false;
        for (String id : nodeIds) {
            if (id != null && !id.isBlank() && set.add(id)) changed = true;
        }
        if (changed) save(p);
    }

    public synchronized void recordChoicePicked(String chapterId, String eventId, int choiceIndexOneBased) {
        recordNodeVisited(chapterId, eventId + "#" + choiceIndexOneBased);
    }

    public synchronized void recordEndingReached(String chapterId, String endingId) {
        if (chapterId == null || endingId == null || endingId.isBlank()) return;
        PlayerProfile p = load();
        if (p.getDiscoveredEndings()
                .computeIfAbsent(chapterId.toLowerCase(Locale.ROOT), k -> new LinkedHashSet<>())
                .add(endingId)) {
            save(p);
        }
    }

    public synchronized Set<String> discoveredNodesFor(String chapterId) {
        if (chapterId == null) return Set.of();
        Set<String> s = load().getDiscoveredNodes().get(chapterId.toLowerCase(Locale.ROOT));
        return s == null ? Set.of() : Set.copyOf(s);
    }

    public synchronized Set<String> discoveredEndingsFor(String chapterId) {
        if (chapterId == null) return Set.of();
        Set<String> s = load().getDiscoveredEndings().get(chapterId.toLowerCase(Locale.ROOT));
        return s == null ? Set.of() : Set.copyOf(s);
    }

    public synchronized int discoveryPercent(String chapterId, int totalNodes) {
        if (chapterId != null) {
            String cid = chapterId.toLowerCase(Locale.ROOT);
            if (cid.equals("ch1") || cid.equals("ch2") || cid.equals("ch3") || cid.equals("ch4") || cid.equals("ch5")) {
                return FlowchartModel.build(cid, discoveredNodesFor(cid), discoveredEndingsFor(cid), Set.of()).completionPercent();
            }
        }
        if (totalNodes <= 0) return 0;
        int found = discoveredNodesFor(chapterId).size() + discoveredEndingsFor(chapterId).size();
        return Math.min(100, (int) Math.round((100.0 * found) / totalNodes));
    }

    public synchronized GraphicsQuality getGraphicsQuality() {
        return GraphicsQuality.fromString(load().getGraphicsQuality());
    }

    public synchronized void setGraphicsQuality(GraphicsQuality quality) {
        PlayerProfile p = load();
        p.setGraphicsQuality((quality == null ? GraphicsQuality.HIGH : quality).name());
        save(p);
    }

    public synchronized boolean isSfxEnabled() {
        return load().isSfxEnabled();
    }

    public synchronized void setSfxEnabled(boolean enabled) {
        PlayerProfile p = load();
        p.setSfxEnabled(enabled);
        save(p);
    }

    public synchronized boolean isTelemetryOverlay() {
        return load().isTelemetryOverlay();
    }

    public synchronized void setTelemetryOverlay(boolean enabled) {
        PlayerProfile p = load();
        p.setTelemetryOverlay(enabled);
        save(p);
    }

    public synchronized double getMusicVolume() { return load().getMusicVolume(); }
    public synchronized void setMusicVolume(double v) { PlayerProfile p = load(); p.setMusicVolume(v); save(p); }

    public synchronized double getVoiceVolume() { return load().getVoiceVolume(); }
    public synchronized void setVoiceVolume(double v) { PlayerProfile p = load(); p.setVoiceVolume(v); save(p); }

    public synchronized double getSfxVolume() { return load().getSfxVolume(); }
    public synchronized void setSfxVolume(double v) { PlayerProfile p = load(); p.setSfxVolume(v); save(p); }

    public synchronized String getTextSpeed() { return load().getTextSpeed(); }
    public synchronized void setTextSpeed(String s) { PlayerProfile p = load(); p.setTextSpeed(s); save(p); }

    public synchronized int getFontSizeOffset() { return load().getFontSizeOffset(); }
    public synchronized void setFontSizeOffset(int off) { PlayerProfile p = load(); p.setFontSizeOffset(off); save(p); }

    public synchronized boolean isSubtitlesEnabled() { return load().isSubtitlesEnabled(); }
    public synchronized void setSubtitlesEnabled(boolean enabled) { PlayerProfile p = load(); p.setSubtitlesEnabled(enabled); save(p); }

    public synchronized boolean isReducedMotion() { return load().isReducedMotion(); }
    public synchronized void setReducedMotion(boolean enabled) { PlayerProfile p = load(); p.setReducedMotion(enabled); save(p); }

    public synchronized String getLanguage() { return load().getLanguage(); }
    public synchronized void setLanguage(String lang) { PlayerProfile p = load(); p.setLanguage(lang); save(p); }

    public synchronized boolean isTutorialCompleted() { return load().isTutorialCompleted(); }
    public synchronized void setTutorialCompleted(boolean done) { PlayerProfile p = load(); p.setTutorialCompleted(done); save(p); }

    public synchronized boolean unlockCodex(String codexId) {
        if (codexId == null || codexId.isBlank()) return false;
        PlayerProfile p = load();
        boolean added = p.getUnlockedCodexIds().add(codexId.trim());
        if (added) save(p);
        return added;
    }

    public synchronized boolean isCodexUnlocked(String codexId) {
        return codexId != null && load().getUnlockedCodexIds().contains(codexId.trim());
    }

    public synchronized Set<String> getUnlockedCodexIds() {
        return Set.copyOf(load().getUnlockedCodexIds());
    }

    public synchronized boolean isCleanAudioOnly() {
        return load().isCleanAudioOnly();
    }

    public synchronized void setCleanAudioOnly(boolean cleanOnly) {
        PlayerProfile p = load();
        p.setCleanAudioOnly(cleanOnly);
        save(p);
    }

    public synchronized String getMusicPlaylistMode() {
        return load().getMusicPlaylistMode();
    }

    public synchronized void setMusicPlaylistMode(String mode) {
        PlayerProfile p = load();
        p.setMusicPlaylistMode(mode);
        save(p);
    }

    public synchronized String getDisplayResolution() { return load().getDisplayResolution(); }
    public synchronized void setDisplayResolution(String res) { PlayerProfile p = load(); p.setDisplayResolution(res); save(p); }

    public synchronized String getWindowMode() { return load().getWindowMode(); }
    public synchronized void setWindowMode(String mode) { PlayerProfile p = load(); p.setWindowMode(mode); save(p); }

    public synchronized String getUiScaleMode() { return load().getUiScaleMode(); }
    public synchronized void setUiScaleMode(String mode) { PlayerProfile p = load(); p.setUiScaleMode(mode); save(p); }

    public synchronized boolean isExtendedStoryMode() { return load().isExtendedStoryMode(); }
    public synchronized void setExtendedStoryMode(boolean extended) { PlayerProfile p = load(); p.setExtendedStoryMode(extended); save(p); }

    public synchronized String getDifficultyMode() { return load().getDifficultyMode(); }
    public synchronized void setDifficultyMode(String mode) { PlayerProfile p = load(); p.setDifficultyMode(mode); save(p); }

    public synchronized boolean isLocalMetricsOptIn() { return load().isLocalMetricsOptIn(); }
    public synchronized void setLocalMetricsOptIn(boolean optIn) { PlayerProfile p = load(); p.setLocalMetricsOptIn(optIn); save(p); }

    public synchronized boolean isOverlayCompatMode() { return load().isOverlayCompatMode(); }
    public synchronized void setOverlayCompatMode(boolean enabled) { PlayerProfile p = load(); p.setOverlayCompatMode(enabled); save(p); }

    public synchronized com.vatan.ui.model.GraphicsSettings getGraphicsSettings() {
        PlayerProfile p = load();
        GraphicsQuality q = GraphicsQuality.fromString(p.getGraphicsQuality());
        com.vatan.graphics.RendererBackendType backend = com.vatan.graphics.RendererBackendType.fromString(p.getRendererBackend());
        com.vatan.gpu.GpuPreference gp = com.vatan.gpu.GpuPreference.fromString(p.getGpuPreference());
        com.vatan.ui.model.GraphicsSettings base = com.vatan.ui.model.GraphicsSettings.fromProfile(q, backend, gp, p.getManualGpuId());
        return new com.vatan.ui.model.GraphicsSettings(
                backend, q, gp, p.getManualGpuId(),
                p.getRenderScale() > 0 ? p.getRenderScale() : base.renderScale(),
                p.getShadowResolution() >= 0 ? p.getShadowResolution() : base.shadowResolution(),
                p.getTextureQuality().isBlank() ? base.textureQuality() : p.getTextureQuality(),
                p.getReflectionQuality().isBlank() ? base.reflectionQuality() : p.getReflectionQuality(),
                p.getTerrainLod().isBlank() ? base.terrainLod() : p.getTerrainLod(),
                p.getFoliageDensity() >= 0 ? p.getFoliageDensity() : base.foliageDensity(),
                p.getParticleQuality().isBlank() ? base.particleQuality() : p.getParticleQuality(),
                p.getAntiAliasing() >= 0 ? p.getAntiAliasing() : base.antiAliasing(),
                p.getFpsLimit() > 0 ? p.getFpsLimit() : base.fpsLimit(),
                p.isVsync()
        );
    }

    public synchronized void saveGraphicsSettings(com.vatan.ui.model.GraphicsSettings gs, String manualGpuKind) {
        if (gs == null) return;
        PlayerProfile p = load();
        p.setRendererBackend(gs.rendererBackend().name());
        p.setGraphicsQuality(gs.quality().name());
        p.setGpuPreference(gs.gpuPreference().name());
        p.setManualGpuId(gs.manualGpuId());
        if (manualGpuKind != null) p.setManualGpuKind(manualGpuKind);
        p.setRenderScale(gs.renderScale());
        p.setShadowResolution(gs.shadowResolution());
        p.setTextureQuality(gs.textureQuality());
        p.setReflectionQuality(gs.reflectionQuality());
        p.setTerrainLod(gs.terrainLod());
        p.setFoliageDensity(gs.foliageDensity());
        p.setParticleQuality(gs.particleQuality());
        p.setAntiAliasing(gs.antiAliasing());
        p.setFpsLimit(gs.fpsLimit());
        p.setVsync(gs.vsync());
        save(p);
    }

    public synchronized String getColorblindMode() { return load().getColorblindMode(); }
    public synchronized void setColorblindMode(String mode) { PlayerProfile p = load(); p.setColorblindMode(mode); save(p); }

    public synchronized java.util.Map<String, String> getKeyBindings() { return new java.util.LinkedHashMap<>(load().getKeyBindings()); }
    public synchronized void setKeyBindings(java.util.Map<String, String> map) { PlayerProfile p = load(); p.setKeyBindings(map); save(p); }
}
