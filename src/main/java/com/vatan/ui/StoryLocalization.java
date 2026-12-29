package com.vatan.ui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vatan.engine.DialogueVariant;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioState;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Beş bölümün tamamı için (Ch1, Ch2, Ch4 JSON + Ch3, Ch5 klasik miras)
 * canlı İngilizce (EN) yerelleştirme yükleyicisi.
 * Dil Türkçe iken sıfır dönüşüm maliyetiyle orijinal kaynak metinleri aynen döndürür.
 */
public final class StoryLocalization {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Map<String, JsonNode> PACKS = new ConcurrentHashMap<>();

    public record EventTranslation(
            String title,
            String speaker,
            String historicalDate,
            String historicalNote,
            String text,
            String[] choices,
            String[] resultTitles,
            String[] resultTexts
    ) {}

    public record EndingTranslation(String title, String rank, String text) {}

    private StoryLocalization() {
    }

    private static JsonNode pack(String key) {
        if (key == null || !key.matches("[a-z0-9_]+")) return MAPPER.createObjectNode();
        JsonNode cached = PACKS.get(key);
        if (cached != null) return cached;
        String path = "/i18n/" + key + ".json";
        try (InputStream is = StoryLocalization.class.getResourceAsStream(path)) {
            if (is == null) return MAPPER.createObjectNode();
            JsonNode loaded = MAPPER.readTree(is);
            PACKS.put(key, loaded);
            return loaded;
        } catch (Exception e) {
            return MAPPER.createObjectNode();
        }
    }

    static JsonNode terminalLines(String chapter) {
        return pack("en_" + chapter).path("terminal");
    }

    public static JsonNode loadPackForAudit(String packName) {
        return pack(packName);
    }

    public static EventTranslation translateEvent(String chapterId, String eventId) {
        if (!UiI18n.isEnglish() || chapterId == null || eventId == null) return null;
        return translateEventForced(chapterId, eventId);
    }

    public static EventTranslation translateClassicEvent(String chapterId, int turnOneBased) {
        if (!UiI18n.isEnglish() || chapterId == null || turnOneBased < 1) return null;
        String ch = chapterId.trim().toLowerCase(Locale.ROOT);
        String evId = ch + "_" + String.format(Locale.ROOT, "%02d", turnOneBased);
        return translateEventForced(ch, evId);
    }

    public static EventTranslation translateEventForced(String chapterId, String eventId) {
        if (chapterId == null || eventId == null) return null;
        String key = "en_" + chapterId.trim().toLowerCase(Locale.ROOT);
        JsonNode ev = pack(key).path("events").path(eventId);
        if (ev.isMissingNode() || ev.isNull()) return null;
        JsonNode chNode = ev.path("choices");
        String[] choices = new String[chNode.size()];
        String[] rTitles = new String[chNode.size()];
        String[] rTexts = new String[chNode.size()];
        for (int i = 0; i < chNode.size(); i++) {
            JsonNode c = chNode.get(i);
            choices[i] = c.path("text").asText("");
            rTitles[i] = c.path("resultTitle").asText("");
            rTexts[i] = c.path("resultText").asText("");
        }
        return new EventTranslation(
                ev.path("title").asText(""),
                ev.path("speaker").asText(""),
                ev.path("historicalDate").asText(""),
                ev.path("historicalNote").asText(""),
                ev.path("text").asText(""),
                choices,
                rTitles,
                rTexts
        );
    }

    public static EndingTranslation translateEnding(String chapterId, String endingId) {
        if (!UiI18n.isEnglish() || chapterId == null || endingId == null) return null;
        return translateEndingForced(chapterId, endingId);
    }

    public static EndingTranslation translateEndingForced(String chapterId, String endingId) {
        if (chapterId == null || endingId == null) return null;
        String key = "en_" + chapterId.trim().toLowerCase(Locale.ROOT);
        JsonNode en = pack(key).path("endings").path(endingId);
        if (en.isMissingNode() || en.isNull()) return null;
        return new EndingTranslation(
                en.path("title").asText(""),
                en.path("rank").asText(""),
                en.path("text").asText("")
        );
    }

    public static String translateOverlayText(String section, String key, String fallbackTr) {
        if (!UiI18n.isEnglish() || section == null || key == null) return fallbackTr;
        JsonNode node = pack("en_overlays").path(section).path(key);
        return (node.isMissingNode() || node.isNull() || node.asText("").isBlank())
                ? fallbackTr
                : node.asText();
    }

    public static List<String> translateDialogueVariantsForced(String chapterId, String eventId) {
        if (chapterId == null || eventId == null) return List.of();
        String key = "en_" + chapterId.trim().toLowerCase(Locale.ROOT);
        JsonNode arr = pack(key).path("events").path(eventId).path("dialogueVariants");
        if (!arr.isArray() || arr.isEmpty()) return List.of();
        List<String> out = new ArrayList<>(arr.size());
        for (JsonNode n : arr) {
            out.add(n.path("extraText").asText(""));
        }
        return out;
    }

    public static String translateMemoryNote(String chapterId, String eventId, int rawChoiceZeroBased, String fallbackTr) {
        if (!UiI18n.isEnglish()) return fallbackTr;
        String translated = translateMemoryNoteForced(chapterId, eventId, rawChoiceZeroBased);
        return translated.isBlank() ? fallbackTr : translated;
    }

    public static String translateMemoryNoteForced(String chapterId, String eventId, int rawChoiceZeroBased) {
        if (chapterId == null || eventId == null || rawChoiceZeroBased < 0) return "";
        String key = "en_" + chapterId.trim().toLowerCase(Locale.ROOT);
        JsonNode chNode = pack(key).path("events").path(eventId).path("choices");
        if (!chNode.isArray() || rawChoiceZeroBased >= chNode.size()) return "";
        return chNode.get(rawChoiceZeroBased).path("memoryNote").asText("");
    }

    public static String[] translateEcho(String chapterId, String echoId, String fallbackTitleTr, String fallbackTextTr) {
        if (!UiI18n.isEnglish()) return new String[]{fallbackTitleTr, fallbackTextTr};
        String[] en = translateEchoForced(chapterId, echoId);
        return new String[]{
                en[0].isBlank() ? fallbackTitleTr : en[0],
                en[1].isBlank() ? fallbackTextTr : en[1]
        };
    }

    public static String[] translateEchoForced(String chapterId, String echoId) {
        if (chapterId == null || echoId == null) return new String[]{"", ""};
        String key = "en_" + chapterId.trim().toLowerCase(Locale.ROOT);
        JsonNode node = pack(key).path("echoes").path(echoId);
        if (node.isMissingNode() || node.isNull()) return new String[]{"", ""};
        return new String[]{node.path("title").asText(""), node.path("text").asText("")};
    }

    public static String translateEchoSpeakerForced(String chapterId, String echoId) {
        if (chapterId == null || echoId == null) return "";
        String key = "en_" + chapterId.trim().toLowerCase(Locale.ROOT);
        return pack(key).path("echoes").path(echoId).path("speaker").asText("");
    }

    /**
     * Resolves event body text plus matching {@link DialogueVariant} callbacks in the active language.
     * In Turkish returns {@link ScenarioEngine#resolveEventText(ScenarioEvent, ScenarioState)} verbatim.
     */
    public static String resolveLocalizedEventText(String chapterId, ScenarioEvent ev, ScenarioState state, ScenarioEngine engine) {
        if (ev == null) return "";
        if (!UiI18n.isEnglish()) {
            return engine.resolveEventText(ev, state);
        }
        EventTranslation evTr = translateEventForced(chapterId, ev.getId());
        if (evTr == null || evTr.text().isBlank()) {
            return engine.resolveEventText(ev, state);
        }
        StringBuilder sb = new StringBuilder(evTr.text());
        List<DialogueVariant> vars = ev.getDialogueVariants();
        if (state != null && vars != null && !vars.isEmpty()) {
            List<String> enVars = translateDialogueVariantsForced(chapterId, ev.getId());
            for (int i = 0; i < vars.size(); i++) {
                DialogueVariant v = vars.get(i);
                if (v != null && v.matches(state)) {
                    String extra = (i < enVars.size() && !enVars.get(i).isBlank())
                            ? enVars.get(i)
                            : v.getExtraText();
                    if (extra != null && !extra.isBlank()) {
                        sb.append("\n\n").append(extra.strip());
                    }
                }
            }
        }
        return sb.toString();
    }

    // Classic chapters reuse a turn number across routes. The original first option is
    // available before input and uniquely identifies the briefing within that turn.
    private static JsonNode dispatch(String chapter, String eventId, String[] choices) {
        String key = choices == null || choices.length == 0 || choices[0] == null ? "" : choices[0].trim();
        return pack("en_" + chapter).path("dispatches").path(eventId).path(key);
    }

    public static String classicDate(String chapter, int turn, String title) {
        String eventId = chapter + "_" + String.format(Locale.ROOT, "%02d", turn);
        JsonNode pack = pack("en_" + chapter);
        for (JsonNode item : pack.path("dispatches").path(eventId)) {
            if (item.path("title").asText().equals(title)) return item.path("historicalDate").asText("");
        }
        JsonNode event = pack.path("events").path(eventId);
        return event.path("title").asText().equals(title) ? event.path("historicalDate").asText("") : "";
    }

    /**
     * Language-independent route climate date lookup for classic chapters (ch3/ch5).
     * Resolves route-specific dispatch historicalDate in both TR and EN UI modes by matching
     * either the localized dispatch title or the original Turkish dispatch title/key.
     */
    public static String classicClimateDate(String chapter, int turn, String title) {
        if (chapter == null || turn < 1) return "";
        String ch = chapter.trim().toLowerCase(Locale.ROOT);
        String eventId = ch + "_" + String.format(Locale.ROOT, "%02d", turn);
        JsonNode pack = pack("en_" + ch);
        String needle = title == null ? "" : title.trim();
        String needleNorm = com.vatan.ui.model.WarMapLayout.normalize(needle);
        if (!needle.isEmpty()) {
            JsonNode dispatches = pack.path("dispatches").path(eventId);
            java.util.Iterator<java.util.Map.Entry<String, JsonNode>> it = dispatches.fields();
            while (it.hasNext()) {
                java.util.Map.Entry<String, JsonNode> e = it.next();
                JsonNode item = e.getValue();
                String itemTitle = item.path("title").asText("");
                String itemTrTitle = item.path("trTitle").asText("");
                if (itemTitle.equals(needle)
                        || (!itemTrTitle.isEmpty() && com.vatan.ui.model.WarMapLayout.normalize(itemTrTitle).equals(needleNorm))) {
                    return item.path("historicalDate").asText("");
                }
            }
            // Known Turkish route headings that carry distinct weather from the turn default
            if ("ch3".equals(ch) && turn == 17 && needleNorm.contains("sarikamis")) {
                return "December 1914";
            }
            if ("ch3".equals(ch) && turn == 63 && needleNorm.contains("karli")) {
                return "February 1922";
            }
        }
        JsonNode event = pack.path("events").path(eventId);
        return event.path("historicalDate").asText("");
    }

    public static EndingTranslation classicReport(String chapter, String result, String endingKey) {
        if (!UiI18n.isEnglish()) return null;
        String key = result == null ? "" : result.replaceFirst("^SONUÇ:\\s*", "").trim();
        JsonNode entry = pack("en_" + chapter).path("report").path(key);
        if (!entry.isObject()) return endingKey == null ? null : translateEnding(chapter, endingKey);
        return new EndingTranslation(entry.path("title").asText(), entry.path("rank").asText(),
                entry.path("text").asText());
    }

    public static String withClassicScore(String body, String output) {
        var score = java.util.regex.Pattern.compile("Skor(?:unuz|u):\\s*(-?\\d+)").matcher(output);
        return score.find() ? body + "\n\nScore • " + score.group(1) : body;
    }

    public static JsonNode classicEcho(String chapter, String title) {
        return pack("en_" + chapter).path("echoes").path(title);
    }

    public record ClassicPromptLocalization(
            String title,
            String speaker,
            String text,
            String[] choices
    ) {}

    public static ClassicPromptLocalization localizeClassicEventPrompt(
            String classSimpleName, String rawText, String[] rawChoices) {
        if (!UiI18n.isEnglish() || classSimpleName == null) {
            return new ClassicPromptLocalization(null, null, rawText, rawChoices);
        }
        if ((classSimpleName.equals("Chapter3Events") || classSimpleName.equals("Chapter5Events"))
                && com.vatan.core.GameUI.getActive() == com.vatan.core.CliGameUI.INSTANCE) {
            String chapter = classSimpleName.equals("Chapter5Events") ? "ch5" : "ch3";
            var message = com.vatan.ui.model.ClassicRandomEventFormatter.format(chapter, rawText, "", true);
            return new ClassicPromptLocalization(message.headline(), message.speaker(), message.body(),
                    new String[]{"Press Enter to acknowledge"});
        }
        if (classSimpleName.equals("Chapter5StatHesapla") && rawChoices != null && rawChoices.length == 1) {
            for (JsonNode report : pack("en_ch5").path("report")) {
                if (report.path("originalAnswer").asText().equals(rawChoices[0])) {
                    return new ClassicPromptLocalization(report.path("title").asText(), "Brigade report",
                            report.path("text").asText(), new String[]{report.path("answer").asText()});
                }
            }
        }
        String chId = null;
        String eventId = null;
        if (classSimpleName.startsWith("Chapter3_")) {
            chId = "ch3";
            String num = classSimpleName.substring("Chapter3_".length());
            if (num.matches("\\d+")) {
                eventId = "ch3_" + (num.length() == 1 ? "0" + num : num);
            }
        } else if (classSimpleName.startsWith("Chapter5_")) {
            chId = "ch5";
            String num = classSimpleName.substring("Chapter5_".length());
            if (num.matches("\\d+")) {
                eventId = "ch5_" + (num.length() == 1 ? "0" + num : num);
            }
        }
        if (chId == null) {
            return new ClassicPromptLocalization(null, null, rawText, rawChoices);
        }
        EventTranslation ev = eventId != null ? translateEventForced(chId, eventId) : null;
        String title = (ev != null && !ev.title().isBlank()) ? ev.title() : null;
        String speaker = (ev != null && !ev.speaker().isBlank()) ? ev.speaker() : null;
        String text = (ev != null && !ev.text().isBlank()) ? ev.text() : rawText;

        if (eventId != null) {
            JsonNode alternative = dispatch(chId, eventId, rawChoices);
            if (alternative.isObject()) {
                title = alternative.path("title").asText(title);
                speaker = alternative.path("speaker").asText(speaker);
                text = alternative.path("text").asText(text);
            }
        }
        String[] localizedChoices = new String[rawChoices == null ? 0 : rawChoices.length];
        JsonNode choiceMap = pack("en_" + chId).path("choiceTexts");
        for (int i = 0; i < localizedChoices.length; i++) {
            String src = rawChoices[i] == null ? "" : rawChoices[i].trim();
            if ("Onaylamak için enter a basın".equalsIgnoreCase(src) || "Onaylamak için Enter'a basın".equalsIgnoreCase(src)) {
                localizedChoices[i] = "Press Enter to acknowledge";
                continue;
            }
            String mapped = choiceMap.path(src).asText("");
            if (mapped.isBlank() && ev != null && i < ev.choices().length && !ev.choices()[i].isBlank()) {
                mapped = ev.choices()[i];
            }
            localizedChoices[i] = mapped.isBlank() ? src : mapped;
        }
        return new ClassicPromptLocalization(title, speaker, text, localizedChoices);
    }

    public static String recordedAnswer(String chapter, String answer) {
        if (answer == null || answer.isBlank()) return "";
        if (!UiI18n.isEnglish()) return answer;
        return englishRecordedAnswer(chapter, answer);
    }

    public static String englishRecordedAnswer(String chapter, String answer) {
        if (answer == null || answer.isBlank()) return "";
        if ("Onaylamak için enter a basın".equalsIgnoreCase(answer) ||
                "Onaylamak için Enter'a basın".equalsIgnoreCase(answer)) return "Acknowledged";
        return pack("en_" + chapter).path("choiceTexts").path(answer.trim()).asText(answer);
    }

    public static String translateDisplayTerm(String trTerm) {
        return UiI18n.isEnglish() ? englishDisplayTerm(trTerm) : trTerm;
    }

    public static String englishDisplayTerm(String trTerm) {
        if (trTerm == null || trTerm.isBlank()) return trTerm;
        JsonNode map = pack("en_overlays").path("displayTerms");
        String trimmed = trTerm.trim();
        String exact = map.path(trimmed).asText("");
        if (!exact.isBlank()) return exact;
        String out = trTerm;
        java.util.Iterator<java.util.Map.Entry<String, JsonNode>> it = map.fields();
        while (it.hasNext()) {
            java.util.Map.Entry<String, JsonNode> e = it.next();
            if (e.getKey().length() >= 4 && out.contains(e.getKey())) {
                out = out.replace(e.getKey(), e.getValue().asText(e.getKey()));
            }
        }
        return out;
    }

    public static String englishClassicDispatch(String rawTr) {
        if (rawTr == null || rawTr.isBlank()) return rawTr;
        JsonNode map = pack("en_overlays").path("classicRandom");
        String trimmed = rawTr.trim();
        String exact = map.path(trimmed).asText("");
        return exact.isBlank() ? rawTr : exact;
    }

    public static String classicEnglishBannerNote() {
        return UiI18n.t("", "Full English briefing, choices & summary active (original v3.0 logic preserved).");
    }
}
