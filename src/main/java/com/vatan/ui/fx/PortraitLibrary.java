package com.vatan.ui.fx;

import com.vatan.ui.UiI18n;
import com.vatan.ui.model.WarMapLayout;
import javafx.scene.image.Image;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Özgün yağlıboya key art, 5 bölüm afişi ve 9 tarihsel karakter portresini
 * bellekte önbellekleyerek sunan varlık kütüphanesi.
 */
public final class PortraitLibrary {
    private static final Map<String, Image> CACHE = new HashMap<>();

    private PortraitLibrary() {
    }

    public static synchronized Image loadKeyArt() {
        return load("/art/vatan_keyart.jpg");
    }

    public static synchronized Image loadChapterBanner(String chapterId) {
        String id = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        return load("/art/chapters/" + id + "_banner.jpg");
    }

    public static synchronized Image loadPortrait(String speaker, String chapterId) {
        String key = resolvePortraitKey(speaker, chapterId);
        return load("/art/portraits/" + key + ".jpg");
    }

    public static String resolvePortraitKey(String speaker, String chapterId) {
        String sp = WarMapLayout.normalize(speaker);
        String ch = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);

        if (sp.contains("ogretmen") || sp.contains("yetim") || sp.contains("halk") || sp.contains("kadin") || sp.contains("anne")) {
            return "portrait_anatolian_civilian";
        }
        if (sp.contains("rawlinson") || sp.contains("ingiliz") || sp.contains("elci") || sp.contains("tercuman")
                || sp.contains("alman") || sp.contains("fransiz") || sp.contains("liman") || sp.contains("rus")) {
            return "portrait_western_envoy";
        }
        if (sp.contains("yeniceri") || sp.contains("corbaci") || sp.contains("sipahi") || sp.contains("levent")
                || sp.contains("sekban") || sp.contains("muhafiz")) {
            return "portrait_janissary_officer";
        }
        if (sp.contains("lala") || sp.contains("sadrazam") || sp.contains("vezir")) {
            return "ch2".equals(ch) ? "portrait_yildiz_statesman" : "portrait_ottoman_statesman";
        }
        if (sp.contains("yahya") || sp.contains("kadi") || sp.contains("ulema") || sp.contains("sair")
                || sp.contains("mimar") || sp.contains("nedim") || sp.contains("muftu")) {
            return "portrait_ottoman_poet";
        }
        if (sp.contains("hafiye") || sp.contains("katib") || sp.contains("mabeyn") || sp.contains("tahsin")
                || sp.contains("sureyya") || sp.contains("said") || sp.contains("yildiz")) {
            return "portrait_yildiz_statesman";
        }
        if ("ch5".equals(ch)) {
            return "portrait_commando_officer";
        }
        if ("ch4".equals(ch)) {
            if (sp.contains("tali") || sp.contains("doktor") || sp.contains("mudafaa") || sp.contains("delege")) {
                return "portrait_yildiz_statesman";
            }
            return "portrait_east_commander";
        }
        if ("ch1".equals(ch)) {
            if (sp.contains("pasa") || sp.contains("komutan") || sp.contains("aga") || sp.contains("bey")) {
                return "portrait_ottoman_statesman";
            }
            return "portrait_ottoman_poet";
        }
        if ("ch2".equals(ch)) {
            if (sp.contains("osman") || sp.contains("riza") || sp.contains("serasker") || sp.contains("pasa") || sp.contains("komutan")) {
                return "portrait_ottoman_general";
            }
            return "portrait_yildiz_statesman";
        }
        // Chapter 3 default
        if (sp.contains("talat") || sp.contains("mebus") || sp.contains("nazir") || sp.contains("doktor")) {
            return "portrait_yildiz_statesman";
        }
        return "portrait_ottoman_general";
    }

    private static Image load(String resourcePath) {
        if (CACHE.containsKey(resourcePath)) {
            return CACHE.get(resourcePath);
        }
        try (InputStream in = PortraitLibrary.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                CACHE.put(resourcePath, null);
                return null;
            }
            Image img = new Image(in);
            CACHE.put(resourcePath, img.isError() ? null : img);
            return CACHE.get(resourcePath);
        } catch (Exception e) {
            CACHE.put(resourcePath, null);
            return null;
        }
    }

    /**
     * Tarihsel dönem, tahmini yaş/safha ve rol bilgisini gösteren kısa karakter künyesi üretir.
     */
    public static String characterBioTag(String speaker, String chapterId, int turn, int totalTurns) {
        String ch = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        double progress = totalTurns <= 1 ? 0.0 : Math.max(0.0, Math.min(1.0, (turn - 1) / (double) (totalTurns - 1)));
        String sp = WarMapLayout.normalize(speaker);
        return switch (ch) {
            case "ch1" -> {
                int startYear = totalTurns >= 40 ? 1533 : 1541;
                int span = totalTurns >= 40 ? 20 : 12;
                int year = startYear + (int) Math.round(progress * span);
                String sanjak = year < 1541
                        ? UiI18n.t("Manisa Sancağı", "Manisa Sanjak")
                        : (year < 1549
                                ? UiI18n.t("Amasya Sancağı", "Amasya Sanjak")
                                : UiI18n.t("Konya (Karaman) Sancağı", "Konya (Karaman) Sanjak"));
                int age = 18 + (year - 1533); // Şehzade Mustafa (d. 1515)
                if (sp.contains("yahya")) yield year + " • " + UiI18n.t("Şair & Divan Tanığı", "Poet & Divan Witness");
                if (sp.contains("lala") || sp.contains("cafer") || (year >= 1549 && sp.contains("ahmed")))
                    yield year + " • " + UiI18n.t("Şehzade Lalası", "Princely Tutor (Lala)");
                if (sp.contains("yeniceri") || sp.contains("corbaci"))
                    yield year + " • " + UiI18n.t("Ocak Temsilcisi", "Janissary Hearth Envoy");
                if (sp.isBlank() || sp.contains("mustafa"))
                    yield year + " • " + sanjak + " (" + UiI18n.t("Şehzade " + age + " yaş", "Prince age " + age) + ")";
                yield year + " • " + sanjak;
            }
            case "ch2" -> {
                int year = 1876 + (int) Math.round(progress * 32.0);
                if (sp.isBlank() || sp.contains("abdulhamid") || sp.contains("hunkar") || sp.contains("padisah")) {
                    int age = 34 + (year - 1876);
                    yield year + " • " + UiI18n.t("Yıldız Sarayı (" + age + " yaş)", "Yıldız Palace (age " + age + ")");
                }
                yield year + " • " + UiI18n.t("Yıldız Sarayı Dönemi", "Yıldız Palace Era");
            }
            case "ch3" -> {
                int year = 1912 + (int) Math.round(progress * 10.0);
                if (sp.isBlank() || sp.contains("enver")) {
                    int age = 31 + (year - 1912);
                    yield year + " • " + UiI18n.t("Harbiye Nezareti (" + age + " yaş)", "Ministry of War (age " + age + ")");
                }
                yield year + " • " + UiI18n.t("Harbiye Nezareti Dönemi", "Ministry of War Era");
            }
            case "ch4" -> {
                int year = 1919 + (int) Math.round(progress * 2.0);
                if (sp.isBlank() || sp.contains("karabekir") || sp.contains("kazim")) {
                    int age = 37 + (year - 1919);
                    yield year + " • " + UiI18n.t("Doğu Cephesi (" + age + " yaş)", "Eastern Front (age " + age + ")");
                }
                yield year + " • " + UiI18n.t("Doğu Cephesi", "Eastern Front");
            }
            case "ch5" -> {
                int year = 1993 + (int) Math.round(progress * 2.0);
                yield year + " • " + UiI18n.t("Hakkari Dağ Tugayı", "Hakkari Mountain Brigade");
            }
            default -> UiI18n.t("Tarihî Sahne", "Historical Scene");
        };
    }

    public static synchronized void clearCache() {
        CACHE.clear();
    }
}
