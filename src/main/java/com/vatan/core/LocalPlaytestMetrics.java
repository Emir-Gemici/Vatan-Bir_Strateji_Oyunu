package com.vatan.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * İsteğe bağlı (opt-in), %100 yerel, ağ bağlantısız ve kişisel veri (PII) içermeyen
 * kapalı beta oynanış metriği kaydedicisi (~/.vatan/playtest/).
 * Kullanıcı adı, makine adı, IP veya dosya yolu asla yazılmaz.
 */
public final class LocalPlaytestMetrics {
    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public record SessionMetrics(
            String version,
            String recordedAtUtc,
            String chapterId,
            String difficultyMode,
            boolean demoMode,
            boolean completedFirst30Min,
            int turnsPlayed,
            int cinematicModeOpens,
            int replayCount,
            String endingReached,
            Map<Integer, Long> turnDurationsSec
    ) {}

    private LocalPlaytestMetrics() {
    }

    public static Path writeSession(SessionMetrics metrics, boolean optInEnabled) throws IOException {
        return writeSession(metrics, optInEnabled, Paths.get(System.getProperty("user.home"), ".vatan", "playtest"));
    }

    public static Path writeSession(SessionMetrics metrics, boolean optInEnabled, Path targetDir) throws IOException {
        if (!optInEnabled || metrics == null) {
            return null;
        }
        Files.createDirectories(targetDir);
        String fileName = "playtest-" + sanitize(metrics.chapterId()) + "-" + java.util.UUID.randomUUID().toString().substring(0, 8) + ".json";
        Path out = targetDir.resolve(fileName);
        Path tmp = Files.createTempFile(targetDir, "playtest-", ".tmp");
        Map<Integer, Long> safeDurations = new LinkedHashMap<>();
        if (metrics.turnDurationsSec() != null) {
            for (Map.Entry<Integer, Long> e : metrics.turnDurationsSec().entrySet()) {
                if (e.getKey() != null && e.getValue() != null) {
                    safeDurations.put(e.getKey(), Math.max(0L, e.getValue()));
                }
            }
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("version", metrics.version() == null ? GameVersion.VERSION : metrics.version());
        payload.put("recordedAtUtc", metrics.recordedAtUtc() == null ? Instant.now().toString() : metrics.recordedAtUtc());
        payload.put("chapterId", sanitize(metrics.chapterId()));
        payload.put("difficultyMode", sanitize(metrics.difficultyMode()));
        payload.put("demoMode", metrics.demoMode());
        payload.put("completedFirst30Min", metrics.completedFirst30Min());
        payload.put("turnsPlayed", Math.max(0, metrics.turnsPlayed()));
        payload.put("cinematicModeOpens", Math.max(0, metrics.cinematicModeOpens()));
        payload.put("replayCount", Math.max(0, metrics.replayCount()));
        payload.put("endingReached", sanitize(metrics.endingReached()));
        payload.put("turnDurationsSec", safeDurations);
        try {
            MAPPER.writeValue(tmp.toFile(), payload);
            try {
                Files.move(tmp, out, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(tmp, out, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            Files.deleteIfExists(tmp);
            throw ex;
        }
        return out;
    }

    private static String sanitize(String s) {
        if (s == null || s.isBlank()) return "unknown";
        return s.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }
}
