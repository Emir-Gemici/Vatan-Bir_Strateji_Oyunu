package com.vatan.ui;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.PrintStream;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Present classic output without changing the Turkish text used for route and ending detection. */
public final class ClassicTerminal extends PrintStream {
    private static final Pattern TEXT = Pattern.compile("[^\\r\\n\\x1b]+");
    private static final Pattern DELTA = Pattern.compile("(.+?) (\\d+) (arttı|azaldı|düştü|yükseldi|iyileşti|kötüleşti)([.!].*)");
    private static final Pattern STATUS = Pattern.compile("([\\p{L} ]+?)(\\s*:\\s*)");
    private final String chapter;
    private final PrintStream console;
    private boolean earlyEnding;
    private boolean turn60;

    private ClassicTerminal(String chapter, PrintStream console) {
        super(console, true, console.charset());
        this.chapter = chapter;
        this.console = console;
    }

    /** Only the CLI installs this adapter. The caller restores the original stream in finally. */
    public static PrintStream install(String chapter) {
        return UiI18n.isEnglish() ? installWithScore(chapter) : System.out;
    }

    /** The live CLI also observes the untranslated result in Turkish to select its music. */
    public static PrintStream installWithScore(String chapter) {
        PrintStream previous = System.out;
        System.setOut(new ClassicTerminal(chapter, previous));
        return previous;
    }

    /** The generic score report can follow a surrender or trap. Keep the actual ending in priority. */
    public static void selectEarlyEnding(String chapter, String id) {
        if (System.out instanceof ClassicTerminal stream && stream.chapter.equals(chapter)) {
            stream.earlyEnding = true;
            stream.turn60 = "son_taarruz".equals(id) || "surgun".equals(id);
        }
        com.vatan.core.OriginalAmbientAudio.start(com.vatan.core.ScoreCues.ending(chapter, id));
    }

    /** The final choice settles the scene. The unchanged points report is a separate assessment. */
    public static String turn60Report(String text) {
        String rendered = localize("ch3", text);
        return UiI18n.isEnglish()
                ? rendered.replace(">>> RESULT —", ">>> SCORE RATING —")
                : rendered.replace(">>> SONUÇ:", ">>> PUAN KARŞILIĞI:");
    }

    private String present(String text) {
        if (turn60 && text != null && text.contains(">>> SONUÇ:")) return turn60Report(text);
        if (!earlyEnding && text != null && text.contains("SONUÇ:")) {
            String cue = com.vatan.core.ScoreCues.classic(chapter, text, "");
            if (cue.startsWith("ending:")) com.vatan.core.OriginalAmbientAudio.start(cue);
        }
        return localize(chapter, text);
    }

    @Override public void print(String text) { console.print(present(text)); }
    @Override public void println(String text) { console.println(present(text)); }

    public static String localize(String chapter, String text) {
        return UiI18n.isEnglish() ? english(chapter, text) : text;
    }

    public static String english(String chapter, String text) {
        if (text == null || text.isBlank() || !("ch3".equals(chapter) || "ch5".equals(chapter))) return text;
        JsonNode lines = StoryLocalization.terminalLines(chapter);
        return TEXT.matcher(text).replaceAll(match -> {
            String segment = match.group();
            int start = segment.startsWith("[") && match.start() > 0 && text.charAt(match.start()-1) == 27
                    ? segment.indexOf('m') + 1 : 0;
            String key = segment.substring(start).strip();
            if (key.isEmpty()) return Matcher.quoteReplacement(segment);
            String value = lines.path(key).asText(null);
            if (value == null) value = dynamic(lines, key);
            int pos = segment.indexOf(key, start);
            return Matcher.quoteReplacement(segment.substring(0, pos) + value + segment.substring(pos + key.length()));
        });
    }

    private static String lookupLine(JsonNode lines, String key) {
        String exact = lines.path(key).asText(null);
        if (exact != null) return exact;
        if (key == null || key.isEmpty()) return null;
        java.util.Iterator<java.util.Map.Entry<String, JsonNode>> it = lines.fields();
        while (it.hasNext()) {
            java.util.Map.Entry<String, JsonNode> e = it.next();
            if (e.getKey().equalsIgnoreCase(key)) {
                return e.getValue().asText(null);
            }
        }
        return null;
    }

    private static String dynamic(JsonNode lines, String key) {
        Matcher m = DELTA.matcher(key);
        if (m.matches()) {
            String label = m.group(1);
            String name = lookupLine(lines, label);
            if (name == null && label.endsWith(" Hakimiyeti")) {
                name = "Control of " + StoryLocalization.englishDisplayTerm(label.substring(0, label.lastIndexOf(' ')));
            }
            if (name == null) return key;
            String direction = switch (m.group(3)) {
                case "arttı", "yükseldi" -> "increased";
                case "iyileşti" -> "improved";
                case "kötüleşti" -> "worsened";
                default -> "decreased";
            };
            return name + " " + direction + " by " + m.group(2) + m.group(4);
        }
        if (key.startsWith("Oyun Yolu: ")) {
            String route = key.substring("Oyun Yolu: ".length());
            return "Route — " + lines.path(route).asText(route);
        }
        if (key.endsWith("'da büyük bir isyan çıktı!")) {
            return "A major revolt has broken out in " + StoryLocalization.englishDisplayTerm(key.substring(0, key.indexOf('\''))) + "!";
        }
        if (key.contains("'dan bir grup erkek orduya katılmak istiyor")) {
            return "Men from " + StoryLocalization.englishDisplayTerm(key.substring(0, key.indexOf('\'')))
                    + " volunteer for the army. Women offer their animals to carry supplies.";
        }
        if (key.startsWith("UYARI: Stratejik haritada ") && key.endsWith(" bulunamadı.")) {
            String loc = key.substring("UYARI: Stratejik haritada ".length(), key.length() - " bulunamadı.".length());
            return "Warning — location missing from the strategic map: "
                    + StoryLocalization.englishDisplayTerm(loc);
        }
        if (!key.contains(":")) return key;
        return STATUS.matcher(key).replaceAll(part -> {
            String label = part.group(1).strip();
            String name = lookupLine(lines, label);
            if (name == null && label.contains(" ")
                    && label.toUpperCase(Locale.forLanguageTag("tr-TR")).endsWith(" HAKİMİYETİ")) {
                name = "Control of " + StoryLocalization.englishDisplayTerm(label.substring(0, label.lastIndexOf(' ')));
            }
            return Matcher.quoteReplacement(name == null ? part.group() : part.group(1).replace(label, name) + part.group(2));
        });
    }
}
