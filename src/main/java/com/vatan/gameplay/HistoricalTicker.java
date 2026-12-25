package com.vatan.gameplay;

import java.util.Locale;

import com.vatan.ui.UiI18n;
import com.vatan.ui.model.HudSnapshot;

/**
 * Döneme özgü canlı tarihî bülten / telgraf şeridi üreticisi (TR/EN uyumlu).
 */
public final class HistoricalTicker {
    private HistoricalTicker() {
    }

    public static String sourceName(String chapterId) {
        if (chapterId == null) return UiI18n.t("DİVAN BÜLTENİ", "DIVAN BULLETIN");
        return switch (chapterId.toLowerCase(Locale.ROOT)) {
            case "ch1" -> UiI18n.t("DİVAN ÇAVUŞU", "DIVAN HERALD");
            case "ch2" -> UiI18n.t("TAKVİM-İ VEKAYİ", "IMPERIAL GAZETTE");
            case "ch3" -> UiI18n.t("HARBİYE TELGRAFI", "WAR MINISTRY TELEGRAPH");
            case "ch4" -> UiI18n.t("ALBAYRAK GAZETESİ", "ALBAYRAK PRESS");
            case "ch5" -> UiI18n.t("TUGAY TELSİZİ", "BRIGADE RADIO");
            default -> UiI18n.t("TARİHİ BÜLTEN", "HISTORICAL BULLETIN");
        };
    }

    public static String buildLine(HudSnapshot snapshot, String lastOutcomeTitle) {
        if (snapshot == null) {
            return UiI18n.t("TARİHİ BÜLTEN  •  Harita hazırlanıyor...", "HISTORICAL BULLETIN  •  Preparing map...");
        }
        String src = sourceName(snapshot.chapterId());
        String crisisWord = snapshot.crisisLevel() >= 0.70
                ? UiI18n.t("KRİTİK ALARM", "CRITICAL ALERT")
                : (snapshot.crisisLevel() >= 0.45
                ? UiI18n.t("YÜKSEK GERİLİM", "HIGH TENSION")
                : UiI18n.t("NİZAM & SÜKÛNET", "ORDER & CALM"));
        String outcome = (lastOutcomeTitle == null || lastOutcomeTitle.isBlank())
                ? (UiI18n.isEnglish()
                ? "Awaiting decision in " + snapshot.chapterTitle()
                : snapshot.chapterTitle() + " sahasında karar bekleniyor")
                : UiI18n.t("Son gelişme: ", "Latest: ") + lastOutcomeTitle;
        String route = (snapshot.route() == null || snapshot.route().isBlank())
                ? UiI18n.t("TARİHSEL", "HISTORICAL")
                : snapshot.route();
        return src + "  •  " + crisisWord + "  •  " + outcome
                + "  •  " + UiI18n.t("Rota: ", "Route: ") + route;
    }
}
