package com.vatan.ui.model;

import com.vatan.core.DecisionImpact;
import com.vatan.core.KararKaydi;
import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Localized view of a completed decision. Reading a page never invokes the engine. */
public final class DecisionJournal {
    private DecisionJournal() {}

    public record Page(int turn, String place, String title, String choice, String result, String change) {
        public String content() {
            List<String> lines = new ArrayList<>();
            if (!title.isBlank()) lines.add(title);
            if (!choice.isBlank()) lines.add(UiI18n.t("Kararın", "Your decision") + "\n" + choice);
            if (!result.isBlank()) lines.add(result);
            if (!change.isBlank()) lines.add(change);
            return String.join("\n\n", lines);
        }
    }

    public static String place(String chapter, String key) {
        if (key == null || key.isBlank()) return "";
        var geo = HistoricalGazetteer.find(WarMapLayout.profileForChapter(chapter), key);
        return StoryLocalization.translateDisplayTerm(geo == null ? key : geo.displayName());
    }

    public static String changes(DecisionImpact impact, HudSnapshot hud) {
        if (impact == null || hud == null) return "";
        List<String> lines = new ArrayList<>();
        List<String> stats = new ArrayList<>();
        for (var stat : hud.stats()) {
            var value = impact.stats().get(stat.id());
            if (value != null) stats.add(stat.label() + signed(value));
        }
        if (!stats.isEmpty()) lines.add(String.join("   •   ", stats));
        List<String> regions = new ArrayList<>();
        for (String key : hud.regions().keySet()) {
            var value = impact.regions().get(key);
            if (value != null) regions.add(place(hud.chapterId(), key) + signed(value));
        }
        if (!regions.isEmpty()) lines.add(UiI18n.t("Bölgeler", "Regions") + "   " + String.join("   •   ", regions));
        return lines.isEmpty() ? "" : UiI18n.t("Turda değişenler", "Changes this turn") + "\n" + String.join("\n", lines);
    }

    private static String signed(int value) {
        return (value > 0 ? " +" : " ") + value;
    }

    private static String text(String value) {
        return value == null ? "" : value.strip();
    }

    public static Page page(String chapter, ScenarioDefinition def, KararKaydi item, HudSnapshot hud) {
        int turn = item.getTur();
        var impact = item.getImpact();
        String place = impact == null ? "" : place(chapter, impact.region());
        String title = text(item.getOlayOzeti());
        String choice = text(item.getSecilenCevap());
        String outcome = "";
        if (def != null && chapter.equals(def.getId()) && turn > 0 && turn <= def.getEvents().size()) {
            var event = def.getEvents().get(turn - 1);
            var tr = StoryLocalization.translateEventForced(chapter, event.getId());
            var id = ChoiceIdentity.resolveLegacyChoiceId(event, item, tr);
            if (id.isPresent()) {
                String canonical = id.get();
                int index = Integer.parseInt(canonical.substring(canonical.lastIndexOf('#') + 1)) - 1;
                var original = event.getChoices().get(index);
                boolean en = UiI18n.isEnglish() && tr != null && index < tr.choices().length;
                title = en ? text(tr.title()) : text(event.getTitle());
                choice = en ? text(tr.choices()[index]) : text(original.getText());
                String heading = en ? text(tr.resultTitles()[index]) : text(original.getResultTitle());
                String result = en ? text(tr.resultTexts()[index]) : text(original.getResultText());
                outcome = (heading + "\n" + result).strip();
                if (place.isEmpty()) place = place(chapter, event.getFocusRegion());
            }
        } else if ("ch3".equals(chapter) || "ch5".equals(chapter)) {
            if (UiI18n.isEnglish()) {
                // Match the exact stored answer, as the classic routes can reuse a turn number.
                choice = StoryLocalization.recordedAnswer(chapter, choice);
                title = UiI18n.t("Saha kaydı", "Field record");
            } else if (title.endsWith("...") || title.toLowerCase(Locale.ROOT).startsWith("chapter")) {
                title = "Saha kaydı";
            }
        }
        return new Page(turn, place, title, choice, outcome, changes(impact, hud));
    }
}
