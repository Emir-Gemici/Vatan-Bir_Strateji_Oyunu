package com.vatan.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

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
        sb.append("\nKullanıcı Notu:\n");
        sb.append(userNote == null || userNote.isBlank() ? "(Not eklenmedi)" : userNote.trim()).append('\n');

        Files.writeString(target, sb.toString(), StandardCharsets.UTF_8);
        return target;
    }
}
