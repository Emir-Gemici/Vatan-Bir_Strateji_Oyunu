package com.vatan.ui;

import java.util.Locale;

/**
 * VATAN 5.0 TR / EN arayüz yerelleştirme katmanı.
 * Türkçe anlatım ruhunu korurken uluslararası vitrin ve Steam pazarı için canlı dil değişimi sağlar.
 */
public final class UiI18n {
    private static volatile String activeLang = "tr";

    private UiI18n() {
    }

    public static String getLanguage() {
        return activeLang;
    }

    public static void setLanguage(String lang) {
        activeLang = (lang != null && lang.toLowerCase(Locale.ROOT).startsWith("en")) ? "en" : "tr";
    }

    public static boolean isEnglish() {
        return "en".equals(activeLang);
    }

    public static String t(String tr, String en) {
        return isEnglish() ? en : tr;
    }

    public static String tagline() {
        return t("“Tarihi sadece okumayın, kararları siz verin.”", "“Don't just read history — make the decisions yourself.”");
    }

    public static String continueLabel() {
        return t("Kaldığın Yerden Devam Et", "Continue Campaign");
    }

    public static String demoRibbon() {
        int total = com.vatan.core.ChapterMetadataCatalog.TOTAL_EVENTS;
        return t("DEMO SÜRÜMÜ  •  Chapter 1: Şehzade Mustafa tam oynanabilir  •  Tam sürüm 5 bölüm / " + total + " olay",
                "DEMO EDITION  •  Chapter 1: Prince Mustafa fully playable  •  Full game: 5 chapters / " + total + " events");
    }

    public static String trustTier(int trust) {
        if (trust >= 50) return t("Sadık", "Devoted");
        if (trust >= 15) return t("Güvenilir", "Trusted");
        if (trust > -20) return t("Temkinli", "Guarded");
        return t("Kırgın", "Strained");
    }

    public static String cinematicButton() {
        return t("Sinematik", "Cinematic");
    }

    public static String councilButton() {
        return t("Divan", "Council");
    }

    public static String commandButton(int cp) {
        return t("Emir (" + cp + ")", "Orders (" + cp + ")");
    }

    public static String flowchartButton() {
        return t("Şema", "Flowchart");
    }

    public static String codexButton() {
        return t("Arşiv", "Codex");
    }

    public static String settingsButton() {
        return t("Ayarlar", "Settings");
    }

    public static String negotiationButton() {
        return t("Müzakere", "Negotiate");
    }

    public static String exitCinematicHint() {
        return t("M / ESC: Harita Görünümüne Dön", "M / ESC: Return to War Map");
    }

    public static String commercialCleanBadge() {
        return t("Ticari Temiz Ses Yapısı Aktif", "Commercial-Clean Audio Build Active");
    }
}
