package com.vatan.ui.model;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Türkçe kelime sınırı duyarlı bölge odak algılayıcı.
 * ("karşı" -> Kars, "bırak" -> Irak, "sınır" -> KuzeyIrak gibi yanlış eşleşmeleri önler.)
 */
public final class RegionFocusDetector {
    private RegionFocusDetector() {
    }

    public static String detect(String title, String text, String explicitFocus, WarMapLayout.MapProfile profile) {
        if (explicitFocus != null && !explicitFocus.isBlank() && WarMapLayout.coordFor(profile, explicitFocus) != null) {
            return explicitFocus;
        }
        String combined = WarMapLayout.normalize((title == null ? "" : title) + " " + (text == null ? "" : text));
        if (combined.isBlank()) {
            return null;
        }

        if (profile == WarMapLayout.MapProfile.OTTOMAN_GRAND) {
            if (containsAnyWord(combined, "plevne", "domeke", "rumeli", "makedonya", "bulgaristan", "sirbistan", "kumanova", "balkans")) {
                return "Balkanlar";
            }
            if (containsAnyWord(combined, "baku", "pamir", "cegan", "turkistan", "buhara", "tiflis", "caucasus")) {
                return "Kafkas";
            }
            if (containsAnyWord(combined, "kut", "kutul", "basra", "selman", "mezopotamya", "iraq")) {
                return "Irak";
            }
            if (containsAnyWord(combined, "filistin", "kudus", "sam", "halep", "nablus", "gazze", "damascus", "syria", "jerusalem")) {
                return "Suriye";
            }
            if (containsAnyWord(combined, "medine", "mekke", "hejaz")) {
                return "Hicaz";
            }
            if (containsAnyWord(combined, "akoyuk", "eregli")) {
                return "Konya";
            }
            if (containsAnyWord(combined, "salonika")) {
                return "Selanik";
            }
            if (containsAnyWord(combined, "bitola")) {
                return "Manastır";
            }
            if (containsAnyWord(combined, "cyprus")) {
                return "Kibris";
            }
            if (containsAnyWord(combined, "baghdad")) {
                return "Bagdat";
            }
            if (containsAnyWord(combined, "tripoli")) {
                return "Trablusgarp";
            }
            if (matchesGumru(combined)) {
                return "Kars";
            }
            if (containsAnyWord(combined, "canakkale", "gelibolu", "gallipoli", "seddulbahir", "anafartalar")
                    || combined.contains("canakkale bogaz")) {
                return "Canakkale";
            }
            if (containsAnyWord(combined, "payitaht", "yildiz", "ayasofya", "topkapi", "istanbul", "bogazlar", "bogazici")
                    || combined.contains("istanbul bogaz")
                    || Pattern.compile("(?<![a-z0-9])bogaz(?:'?da|in)(?![a-z0-9])").matcher(combined).find()) {
                return "Istanbul";
            }
        } else {
            // Hakkari profilinde önce spesifik dağ ve ilçeler eşleşsin!
            if (containsAnyWord(combined, "cilo", "uludoruk")) return "Cilo";
            if (containsAnyWord(combined, "ikiyaka", "sat")) return "Ikiyaka";
            if (containsAnyWord(combined, "balkaya")) return "Balkaya";
            if (containsAnyWord(combined, "kato")) return "Kato";
            if (containsAnyWord(combined, "gabar")) return "Gabar";
            if (containsAnyWord(combined, "yuksekova")) return "Yuksekova";
            if (containsAnyWord(combined, "cukurca")) return "Cukurca";
            if (containsAnyWord(combined, "hakkari")) return "Hakkari";
            if (combined.contains("kuzey irak") || combined.contains("irak sinir") || combined.contains("sinir otesi")
                    || containsAnyWord(combined, "zap", "irak")) {
                return "KuzeyIrak";
            }
            return null;
        }

        for (Map.Entry<String, WarMapLayout.RegionCoord> e : WarMapLayout.coordsFor(profile).entrySet()) {
            String keyNorm = WarMapLayout.normalize(e.getKey());
            String dispNorm = WarMapLayout.normalize(e.getValue().displayName());
            if (matchesPlace(combined, keyNorm) || matchesPlace(combined, dispNorm)) {
                return e.getKey();
            }
        }
        return null;
    }

    /** Matches Kars/Gümrü treaty city only — never "gümrük" / "gümrüğü" (customs). */
    private static boolean matchesGumru(String text) {
        return Pattern.compile("(?<![a-z0-9])gumru(?:'?[a-z]{0,4})?(?![a-z0-9])")
                .matcher(text).results()
                .anyMatch(m -> {
                    String w = m.group();
                    return w.equals("gumru")
                            || w.startsWith("gumru'")
                            || w.equals("gumruye")
                            || w.equals("gumrude")
                            || w.equals("gumruden");
                });
    }

    private static boolean containsAnyWord(String text, String... tokens) {
        for (String t : tokens) {
            if (matchesPlace(text, t)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Yer adını Türkçe hâl ekleriyle güvenli eşleştirir:
     * - "kars" -> "kars", "kars'a", "karsa", "karsta", "karstan", "karsin" (AMA "karsi", "karsilik", "karsimizda" ASLA!)
     * - "irak" -> "irak", "irak'a", "iraka", "irakta", "iraktan" (AMA "birak", "cirak" ASLA!)
     * - "van"  -> "van", "van'a", "vanda", "vandan" (AMA "hayvan", "tavan", "karavan" ASLA!)
     */
    private static boolean matchesPlace(String text, String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        if (token.equals("kars")) {
            return Pattern.compile("(?<![a-z0-9])kars(?:'?[a-z]{0,4})?(?![a-z0-9])")
                    .matcher(text).results()
                    .anyMatch(m -> {
                        String w = m.group();
                        return w.equals("kars")
                                || w.startsWith("kars'")
                                || w.equals("karsa")
                                || w.equals("karsta")
                                || w.equals("karstan");
                    });
        }
        String suffix = token.length() <= 4 ? "(?:'[a-z]+)?(?![a-z0-9])" : "(?:'?[a-z]{0,5})?(?![a-z0-9])";
        return Pattern.compile("(?<![a-z0-9])" + Pattern.quote(token) + suffix).matcher(text).find();
    }
}
