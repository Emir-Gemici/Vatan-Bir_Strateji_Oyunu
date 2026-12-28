package com.vatan.core;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Resolves original decision IDs and untranslated report lines, independent of the display language. */
public final class ScoreCues {
    private static final Set<String> KEYS = Set.of(VatanScore.keys());
    private static final Pattern RESULT = Pattern.compile("SONUÇ:\\s*([^*<>\\r\\n\\x1b]+)");

    private ScoreCues() {}

    public static String route(String track, String chapter) {
        if (track == null || !track.startsWith("music3")) return chapter;
        String key = "route:" + track.replace(".mp3", "").toLowerCase(Locale.ROOT);
        return KEYS.contains(key) ? key : chapter;
    }

    public static String ending(String chapter, String id) {
        String key = "ending:" + chapter + ":" + id.toLowerCase(Locale.ROOT);
        return KEYS.contains(key) ? key : chapter;
    }

    public static String classic(String chapter, String raw, String fallback) {
        var match = RESULT.matcher(raw == null ? "" : raw);
        if (!match.find()) return ending(chapter, fallback);
        String name = match.group(1).strip();
        int subtitle = name.indexOf(" - ");
        if (subtitle >= 0) name = chapter + "_" + name.substring(0, subtitle);
        String id = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replace('ı', 'i')
                .replaceAll("['’]", "").replaceAll("[^a-z0-9]+", "_").replaceAll("_+$", "");
        return ending(chapter, id);
    }
}
