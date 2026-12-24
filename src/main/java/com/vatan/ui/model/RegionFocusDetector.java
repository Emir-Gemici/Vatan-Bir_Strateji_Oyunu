package com.vatan.ui.model;

import java.util.Map;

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

        // Özel tarihsel anahtar kelimeler
        if (profile == WarMapLayout.MapProfile.OTTOMAN_GRAND) {
            if (combined.contains("plevne") || combined.contains("domeke") || combined.contains("rumeli") || combined.contains("makedonya")) {
                return "Balkanlar";
            }
            if (combined.contains("baku") || combined.contains("pamir") || combined.contains("cegan") || combined.contains("turkistan")) {
                return "Kafkas";
            }
            if (combined.contains("kut") || combined.contains("basra") || combined.contains("selman")) {
                return "Irak";
            }
            if (combined.contains("medine") || combined.contains("mekke") || combined.contains("filistin") || combined.contains("kudus")) {
                return "Hicaz";
            }
            if (combined.contains("akoyuk") || combined.contains("eregli")) {
                return "Konya";
            }
            if (combined.contains("gumru")) {
                return "Kars";
            }
            if (combined.contains("payitaht") || combined.contains("yildiz") || combined.contains("ayasofya") || combined.contains("bogaz")) {
                return "Istanbul";
            }
        } else {
            if (combined.contains("irak") || combined.contains("sinir")) {
                return "KuzeyIrak";
            }
        }

        for (Map.Entry<String, WarMapLayout.RegionCoord> e : WarMapLayout.coordsFor(profile).entrySet()) {
            String keyNorm = WarMapLayout.normalize(e.getKey());
            String dispNorm = WarMapLayout.normalize(e.getValue().displayName());
            if (combined.contains(keyNorm) || combined.contains(dispNorm)) {
                return e.getKey();
            }
        }
        return null;
    }
}
