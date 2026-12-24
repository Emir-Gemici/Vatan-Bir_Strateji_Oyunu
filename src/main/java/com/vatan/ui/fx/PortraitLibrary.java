package com.vatan.ui.fx;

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
                int year = 1541 + (int) Math.round(progress * 12.0);
                if (sp.contains("yahya")) yield year + " • Şair & Divan Tanığı";
                if (sp.contains("lala") || sp.contains("cafer")) yield year + " • Şehzade Lalası";
                if (sp.contains("yeniceri") || sp.contains("corbaci")) yield year + " • Ocak Temsilcisi";
                if (sp.isBlank() || sp.contains("mustafa")) yield year + " • Amasya Sancağı (Şehzade " + (26 + (year - 1541)) + " yaş)";
                yield year + " • Amasya Sancağı";
            }
            case "ch2" -> {
                int year = 1876 + (int) Math.round(progress * 32.0);
                if (sp.isBlank() || sp.contains("abdulhamid") || sp.contains("hunkar") || sp.contains("padisah")) {
                    yield year + " • Yıldız Sarayı (" + (34 + (year - 1876)) + " yaş)";
                }
                yield year + " • Yıldız Sarayı Dönemi";
            }
            case "ch3" -> {
                int year = 1912 + (int) Math.round(progress * 10.0);
                if (sp.isBlank() || sp.contains("enver")) {
                    yield year + " • Harbiye Nezareti (" + (31 + (year - 1912)) + " yaş)";
                }
                yield year + " • Harbiye Nezareti Dönemi";
            }
            case "ch4" -> {
                int year = 1919 + (int) Math.round(progress * 2.0);
                if (sp.isBlank() || sp.contains("karabekir") || sp.contains("kazim")) {
                    yield year + " • Doğu Cephesi (" + (37 + (year - 1919)) + " yaş)";
                }
                yield year + " • Doğu Cephesi";
            }
            case "ch5" -> {
                int year = 1993 + (int) Math.round(progress * 2.0);
                yield year + " • Hakkari Dağ Tugayı";
            }
            default -> "Tarihî Sahne";
        };
    }

    public static synchronized void clearCache() {
        CACHE.clear();
    }
}
