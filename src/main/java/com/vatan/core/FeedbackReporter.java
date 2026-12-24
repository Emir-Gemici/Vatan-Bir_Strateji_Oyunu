package com.vatan.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Kullanıcı geri bildirimi ve hata bildirimi için kişisel dosya içermeyen,
 * arındırılmış tanı raporu üretir (~/.vatan/feedback/).
 */
public final class FeedbackReporter {
    private FeedbackReporter() {
    }

    public static Path writeReport(
            String pipelineName,
            String qualityLabel,
            String activeChapter,
            int activeTurn,
            List<KararKaydi> recentDecisions,
            String userNote
    ) throws IOException {
        return writeReport(pipelineName, qualityLabel, activeChapter, activeTurn, recentDecisions, userNote, Map.of());
    }

    public static Path writeReport(
            String pipelineName,
            String qualityLabel,
            String activeChapter,
            int activeTurn,
            List<KararKaydi> recentDecisions,
            String userNote,
            Map<Integer, Long> turnDurationsSec
    ) throws IOException {
        Path dir = Paths.get(System.getProperty("user.home"), ".vatan", "feedback");
        Files.createDirectories(dir);
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"));
        Path target = dir.resolve("vatan-feedback-" + stamp + ".txt");

        StringBuilder sb = new StringBuilder();
        sb.append("VATAN Geri Bildirim & Tanı Raporu\n");
        sb.append("=================================\n");
        sb.append("Sürüm: v").append(GameVersion.VERSION).append('\n');
        sb.append("Tarih: ").append(LocalDateTime.now()).append('\n');
        sb.append("İşletim Sistemi: ").append(System.getProperty("os.name")).append(" (").append(System.getProperty("os.arch")).append(")\n");
        sb.append("Java: ").append(System.getProperty("java.version")).append('\n');
        sb.append("Grafik Hattı: ").append(pipelineName == null ? "unknown" : pipelineName).append('\n');
        sb.append("Grafik Kalitesi: ").append(qualityLabel == null ? "unknown" : qualityLabel).append('\n');
        sb.append("Aktif Bölüm / Tur: ").append(activeChapter == null ? "Menu" : activeChapter).append(" / ").append(activeTurn).append('\n');
        if (recentDecisions != null && !recentDecisions.isEmpty()) {
            sb.append("\nSon Kararlar:\n");
            int start = Math.max(0, recentDecisions.size() - 5);
            for (int i = start; i < recentDecisions.size(); i++) {
                sb.append("  - ").append(recentDecisions.get(i).ozetSatiri()).append('\n');
            }
        }
        if (turnDurationsSec != null && !turnDurationsSec.isEmpty()) {
            sb.append("\nTur Bazlı Ritim Özeti:\n");
            long sum = 0L;
            int flagged = 0;
            for (Map.Entry<Integer, Long> e : turnDurationsSec.entrySet()) {
                long sec = e.getValue() == null ? 0L : Math.max(0L, e.getValue());
                sum += sec;
                String note = "";
                if (sec > 120L) {
                    note = " [uzun / yoğun metin adayı]";
                    flagged++;
                } else if (sec < 5L) {
                    note = " [hızlı / okumadan geçildi adayı]";
                    flagged++;
                }
                sb.append("  - Tur ").append(e.getKey()).append(": ").append(sec).append(" sn").append(note).append('\n');
            }
            long avg = Math.round(sum / (double) turnDurationsSec.size());
            sb.append("  Ortalama tur süresi: ").append(avg).append(" sn • İşaretlenen tur: ").append(flagged).append('\n');
        }
        sb.append("\nKullanıcı Notu:\n");
        sb.append(userNote == null || userNote.isBlank() ? "(Not eklenmedi)" : userNote.trim()).append('\n');

        Files.writeString(target, sb.toString(), StandardCharsets.UTF_8);
        return target;
    }
}
