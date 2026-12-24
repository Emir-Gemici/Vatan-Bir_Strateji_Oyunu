package com.vatan.ui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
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

    public static String classicEnglishBannerNote() {
        return UiI18n.t("", "Full English briefing & summary active (original Turkish v3.0 choice text kept verbatim to preserve heritage mechanics).");
    }
}
