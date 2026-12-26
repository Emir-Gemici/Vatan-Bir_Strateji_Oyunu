package com.vatan.core;

import com.vatan.ui.UiI18n;

import java.util.Locale;
import java.util.Map;

/**
 * Pure JDK bilingual formatter turning raw internal route codes
 * (e.g. {@code TAHT_YURUYUSU}, {@code MESRUTIYET_REFORMU}) into readable TR/EN labels.
 */
public final class RouteLabelCatalog {

    private record LabelPair(String tr, String en) {}

    private static final Map<String, LabelPair> LABELS = Map.ofEntries(
            // Common & Ch3 classic
            Map.entry("TARIHSEL", new LabelPair("Tarihsel", "Historical")),
            Map.entry("TURAN", new LabelPair("Turan", "Turan")),
            Map.entry("CUMHURIYET", new LabelPair("Cumhuriyet", "Republic")),
            Map.entry("SERIAT", new LabelPair("Şeriat", "Sharia")),
            Map.entry("KOMUNIST", new LabelPair("Komünist", "Communist")),
            Map.entry("PARCALANMA", new LabelPair("Parçalanma", "Partition")),
            Map.entry("ITILAF", new LabelPair("İtilaf", "Entente")),
            Map.entry("ITTIFAK", new LabelPair("İttifak", "Central Powers")),
            Map.entry("TARAFSIZ", new LabelPair("Tarafsız", "Neutral")),
            Map.entry("UNLEYEN", new LabelPair("Tarihsel", "Historical")),
            // Ch1
            Map.entry("SADAKAT", new LabelPair("Sadakat", "Loyalty")),
            Map.entry("DIPLOMASI", new LabelPair("Diplomasi", "Diplomacy")),
            Map.entry("ISLAHAT_ITTIHADI", new LabelPair("Islahat İttifakı", "Reform Coalition")),
            Map.entry("TAHT_YURUYUSU", new LabelPair("Taht Yürüyüşü", "March to the Throne")),
            // Ch2
            Map.entry("DENGE_SIYASETI", new LabelPair("Denge Siyaseti", "Balance Policy")),
            Map.entry("MESRUTIYET_REFORMU", new LabelPair("Meşrutiyet Reformu", "Constitutional Reform")),
            Map.entry("ITTIHAD_UZLASMASI", new LabelPair("İttihat Uzlaşısı", "Unionist Accord")),
            Map.entry("DEMIR_YUMRUK", new LabelPair("Demir Yumruk", "Iron Fist")),
            // Ch4
            Map.entry("SARK_FATIHI", new LabelPair("Şark Fatihi", "Eastern Vanguard")),
            Map.entry("BATIYA_DESTEK", new LabelPair("Batı'ya Destek", "Support for the West")),
            Map.entry("IMAR_VE_EGITIM", new LabelPair("İmar ve Eğitim", "Civic Renewal")),
            Map.entry("KAFKAS_DENGESI", new LabelPair("Kafkas Dengesi", "Caucasus Balance")),
            // Ch5
            Map.entry("HAKKARI_DAG_HAREKATI", new LabelPair("Hakkari Dağ Harekâtı", "Hakkari Mountain Ops")),
            Map.entry("DAĞ_HAREKATI", new LabelPair("Dağ Harekâtı", "Mountain Ops"))
    );

    private RouteLabelCatalog() {
    }

    public static String format(String routeCode) {
        return format(routeCode, UiI18n.isEnglish());
    }

    public static String format(String routeCode, boolean english) {
        if (routeCode == null || routeCode.isBlank()) {
            return english ? "Historical" : "Tarihsel";
        }
        String key = routeCode.trim().toUpperCase(Locale.ROOT);
        LabelPair pair = LABELS.get(key);
        if (pair != null) {
            return english ? pair.en() : pair.tr();
        }
        // Safe fallback: replace underscores with spaces and title-case without leaking raw snake_case.
        String[] parts = key.replace('_', ' ').split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(p.charAt(0));
            if (p.length() > 1) {
                sb.append(p.substring(1).toLowerCase(Locale.ROOT));
            }
        }
        return sb.toString();
    }

    public static boolean isKnownRoute(String routeCode) {
        if (routeCode == null || routeCode.isBlank()) {
            return false;
        }
        return LABELS.containsKey(routeCode.trim().toUpperCase(Locale.ROOT));
    }
}
