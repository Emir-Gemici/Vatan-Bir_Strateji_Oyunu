package com.vatan.profile;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ProfileManager {
    private final Path profilePath;
    private final ObjectMapper mapper;
    private PlayerProfile cached;

    public ProfileManager() {
        this(Paths.get(System.getProperty("user.home"), ".vatan", "profile.json"));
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

    public PlayerProfile load() {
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
                System.err.println("Profil okunamadı, yeni profil başlatılıyor: " + e.getMessage());
            }
        }
        cached = new PlayerProfile();
        return cached;
    }

    public void save(PlayerProfile profile) {
        this.cached = profile == null ? new PlayerProfile() : profile;
        try {
            Path parent = profilePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            mapper.writeValue(profilePath.toFile(), this.cached);
        } catch (IOException e) {
            System.err.println("Profil kaydedilemedi: " + e.getMessage());
        }
    }

    public List<Achievement> recordChapterCompletion(String chapterId, String tone, int historicalPct) {
        PlayerProfile p = load();
        List<Achievement> newly = new ArrayList<>();
        if (chapterId != null) {
            String cid = chapterId.toLowerCase();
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

    public boolean recordCommandAction() {
        PlayerProfile p = load();
        p.setCommandActionsUsed(p.getCommandActionsUsed() + 1);
        boolean unlocked = p.unlock(Achievement.MAP_COMMANDER);
        save(p);
        return unlocked;
    }

    public boolean recordCouncilConsult() {
        PlayerProfile p = load();
        p.setCouncilConsultations(p.getCouncilConsultations() + 1);
        boolean unlocked = p.unlock(Achievement.COUNCIL_LISTENER);
        save(p);
        return unlocked;
    }

    public boolean recordQuizResult(int score, int total) {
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

    public void recordNodeVisited(String chapterId, String nodeId) {
        if (chapterId == null || nodeId == null || nodeId.isBlank()) return;
        PlayerProfile p = load();
        p.getDiscoveredNodes()
                .computeIfAbsent(chapterId.toLowerCase(), k -> new java.util.LinkedHashSet<>())
                .add(nodeId);
        save(p);
    }

    public void recordChoicePicked(String chapterId, String eventId, int choiceIndexOneBased) {
        recordNodeVisited(chapterId, eventId + "#" + choiceIndexOneBased);
    }

    public void recordEndingReached(String chapterId, String endingId) {
        if (chapterId == null || endingId == null || endingId.isBlank()) return;
        PlayerProfile p = load();
        p.getDiscoveredEndings()
                .computeIfAbsent(chapterId.toLowerCase(), k -> new java.util.LinkedHashSet<>())
                .add(endingId);
        save(p);
    }

    public java.util.Set<String> discoveredNodesFor(String chapterId) {
        if (chapterId == null) return java.util.Set.of();
        return load().getDiscoveredNodes().getOrDefault(chapterId.toLowerCase(), java.util.Set.of());
    }

    public java.util.Set<String> discoveredEndingsFor(String chapterId) {
        if (chapterId == null) return java.util.Set.of();
        return load().getDiscoveredEndings().getOrDefault(chapterId.toLowerCase(), java.util.Set.of());
    }

    public int discoveryPercent(String chapterId, int totalNodes) {
        if (totalNodes <= 0) return 0;
        int found = discoveredNodesFor(chapterId).size() + discoveredEndingsFor(chapterId).size();
        return Math.min(100, (int) Math.round((100.0 * found) / totalNodes));
    }
}
