package com.vatan.gameplay;

import java.util.Locale;

import com.vatan.ui.model.HudSnapshot;

/**
 * Döneme özgü canlı tarihî bülten / telgraf şeridi üreticisi.
 */
public final class HistoricalTicker {
    private HistoricalTicker() {
    }

    public static String sourceName(String chapterId) {
        if (chapterId == null) return "DİVAN BÜLTENİ";
        return switch (chapterId.toLowerCase(Locale.ROOT)) {
            case "ch1" -> "DİVAN ÇAVUŞU";
            case "ch2" -> "TAKVİM-İ VEKAYİ";
            case "ch3" -> "HARBİYE TELGRAFI";
            case "ch4" -> "ALBAYRAK GAZETESİ";
            case "ch5" -> "TUGAY TELSİZİ";
            default -> "TARİHİ BÜLTEN";
        };
    }

    public static String buildLine(HudSnapshot snapshot, String lastOutcomeTitle) {
        if (snapshot == null) {
            return "TARİHİ BÜLTEN  •  Harita hazırlanıyor...";
        }
        String src = sourceName(snapshot.chapterId());
        String crisisWord = snapshot.crisisLevel() >= 0.70 ? "KRİTİK ALARM"
                : (snapshot.crisisLevel() >= 0.45 ? "YÜKSEK GERİLİM" : "NİZAM & SÜKÛNET");
        String outcome = (lastOutcomeTitle == null || lastOutcomeTitle.isBlank())
                ? snapshot.chapterTitle() + " sahasında karar bekleniyor"
                : "Son gelişme: " + lastOutcomeTitle;
        return src + "  •  " + crisisWord + "  •  " + outcome
                + "  •  Rota: " + (snapshot.route() == null ? "TARİHSEL" : snapshot.route());
    }
}
