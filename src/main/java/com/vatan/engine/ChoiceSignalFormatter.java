package com.vatan.engine;

import java.util.Map;

/**
 * Pure JDK formatter producing concise, non-numeric visible benefit/risk labels
 * for JSON scenario choices in Turkish and English.
 *
 * <p>Reads ONLY explicit {@link ScenarioChoice#getPrimaryBenefitStat()} and
 * {@link ScenarioChoice#getPrimaryRiskStat()} identifiers plus {@link StatDefinition}
 * metadata; never exposes exact numeric deltas.</p>
 */
public final class ChoiceSignalFormatter {

    private static final Map<String, String> SHORT_TR = Map.ofEntries(
            Map.entry("yeniceriDestegi", "Yeniçeri"),
            Map.entry("halkSevgisi", "Halk"),
            Map.entry("kanuniGuveni", "Padişah Güveni"),
            Map.entry("sarayNufuzu", "Divan Nüfuzu"),
            Map.entry("fitneTehlikesi", "Fitne"),
            Map.entry("diplomasiDengesi", "Diplomasi"),
            Map.entry("hazineDurumu", "Hazine"),
            Map.entry("istihbaratGucu", "İstihbarat"),
            Map.entry("orduVeDonanma", "Ordu"),
            Map.entry("icHuzursuzluk", "Huzursuzluk"),
            Map.entry("kolorduGucu", "Kolordu"),
            Map.entry("cepheIkmal", "İkmal"),
            Map.entry("halkVeYetimler", "Halk"),
            Map.entry("ankaraBirligi", "Ankara Birliği"),
            Map.entry("isgalTehdidi", "İşgal Tehdidi")
    );

    private static final Map<String, String> SHORT_EN = Map.ofEntries(
            Map.entry("yeniceriDestegi", "Janissaries"),
            Map.entry("halkSevgisi", "Public"),
            Map.entry("kanuniGuveni", "Sultan Trust"),
            Map.entry("sarayNufuzu", "Court Clout"),
            Map.entry("fitneTehlikesi", "Intrigue"),
            Map.entry("diplomasiDengesi", "Diplomacy"),
            Map.entry("hazineDurumu", "Treasury"),
            Map.entry("istihbaratGucu", "Intelligence"),
            Map.entry("orduVeDonanma", "Military"),
            Map.entry("icHuzursuzluk", "Unrest"),
            Map.entry("kolorduGucu", "Corps"),
            Map.entry("cepheIkmal", "Supply"),
            Map.entry("halkVeYetimler", "Public"),
            Map.entry("ankaraBirligi", "Ankara Unity"),
            Map.entry("isgalTehdidi", "Occupation")
    );

    private ChoiceSignalFormatter() {
    }

    public static String shortLabel(ScenarioDefinition def, String statId, boolean english) {
        if (statId == null || statId.isBlank()) {
            return "";
        }
        String key = statId.trim();
        String mapped = (english ? SHORT_EN : SHORT_TR).get(key);
        if (mapped != null) {
            return mapped;
        }
        if (def != null) {
            StatDefinition sd = def.findStat(key);
            if (sd != null && sd.getLabel() != null && !sd.getLabel().isBlank()) {
                return sd.getLabel();
            }
        }
        return key;
    }

    public static String formatBenefitBadge(ScenarioDefinition def, ScenarioChoice choice, boolean english) {
        if (choice == null || choice.getPrimaryBenefitStat() == null || choice.getPrimaryBenefitStat().isBlank()) {
            return "";
        }
        String id = choice.getPrimaryBenefitStat().trim();
        StatDefinition sd = def == null ? null : def.findStat(id);
        boolean inverted = sd != null && sd.isInverted();
        String arrow = inverted ? " ↓" : " ↑";
        return "✓ " + shortLabel(def, id, english) + arrow;
    }

    public static String formatRiskBadge(ScenarioDefinition def, ScenarioChoice choice, boolean english) {
        if (choice == null || choice.getPrimaryRiskStat() == null || choice.getPrimaryRiskStat().isBlank()) {
            return "";
        }
        String id = choice.getPrimaryRiskStat().trim();
        StatDefinition sd = def == null ? null : def.findStat(id);
        boolean inverted = sd != null && sd.isInverted();
        String arrow = inverted ? " ↑" : " ↓";
        return "⚠ " + shortLabel(def, id, english) + arrow;
    }

    public static String formatTooltip(ScenarioDefinition def, ScenarioChoice choice, boolean english) {
        if (choice == null) {
            return "";
        }
        String benId = choice.getPrimaryBenefitStat();
        String riskId = choice.getPrimaryRiskStat();
        StringBuilder sb = new StringBuilder();
        if (benId != null && !benId.isBlank()) {
            sb.append(english ? "Expected gain: " : "Beklenen kazanç: ")
                    .append(formatBenefitBadge(def, choice, english));
        }
        if (riskId != null && !riskId.isBlank()) {
            if (!sb.isEmpty()) {
                sb.append(" | ");
            }
            sb.append(english ? "Expected risk: " : "Beklenen risk: ")
                    .append(formatRiskBadge(def, choice, english));
        }
        return sb.toString();
    }

    public static String formatCliSuffix(ScenarioDefinition def, ScenarioChoice choice) {
        return formatCliSuffix(def, choice, com.vatan.ui.UiI18n.isEnglish());
    }

    public static String formatCliSuffix(ScenarioDefinition def, ScenarioChoice choice, boolean english) {
        if (choice == null) {
            return "";
        }
        String ben = formatBenefitBadge(def, choice, english);
        String risk = formatRiskBadge(def, choice, english);
        if (ben.isBlank() && risk.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(" [");
        if (!ben.isBlank()) {
            sb.append(english ? "Gain: " : "Kazanç: ").append(ben);
        }
        if (!risk.isBlank()) {
            if (!ben.isBlank()) {
                sb.append(" | ");
            }
            sb.append("Risk: ").append(risk);
        }
        sb.append("]");
        return sb.toString();
    }
}
