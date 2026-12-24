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
        return t("DEMO SÜRÜMÜ  •  Chapter 1: Şehzade Mustafa tam oynanabilir  •  Tam sürüm 5 bölüm / 127 olay",
                "DEMO EDITION  •  Chapter 1: Şehzade Mustafa fully playable  •  Full game: 5 chapters / 127 events");
    }

    public static String trustTier(int trust) {
        if (trust >= 50) return t("Sadık", "Devoted");
        if (trust >= 15) return t("Güvenilir", "Trusted");
        if (trust > -20) return t("Temkinli", "Guarded");
        return t("Kırgın", "Strained");
    }
}
