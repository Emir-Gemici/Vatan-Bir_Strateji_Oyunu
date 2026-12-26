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

    public static String classicEnglishBannerNote() {
        return UiI18n.t("", "Full English briefing & summary active (original Turkish v3.0 choice text kept verbatim to preserve heritage mechanics).");
    }
}
