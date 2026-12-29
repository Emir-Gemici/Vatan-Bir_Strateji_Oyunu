package com.vatan.ui.model;

import com.vatan.ui.StoryLocalization;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Legacy Chapter 3 / Chapter 5 random events ("Ani Gelişmeler") ve terminal devam
 * duyuruları için salt okunur, yan etkisiz biçimlendirici.
 * Orijinal {@code ch3/} ve {@code ch5/} sınıflarına dokunmadan konsol çıktılarını
 * temiz başlık, konuşmacı, anlatı ve etki rozetlerine ayırır.
 */
public final class ClassicRandomEventFormatter {

    private static final Pattern ANSI_PATTERN = Pattern.compile("\\u001B\\[[;\\d]*m");
    private static final Pattern YENI_OLAY_PREFIX = Pattern.compile("(?iu)^\\s*yeni\\s+olay\\s*!\\s*:\\s*");
    private static final Pattern STAR_HEADLINE = Pattern.compile("^\\*{2,}\\s*(.+?)\\s*\\*{2,}$");
    private static final Pattern SEPARATOR_LINE = Pattern.compile("^[-=_*]{4,}$");
    private static final Pattern REGION_TOTAL_LINE = Pattern.compile("(?iu)^b[oö]lge\\s+hakimiyeti\\s*:\\s*\\d+\\s*/\\s*50$");
    private static final Pattern EFFECT_LINE = Pattern.compile(
            "(?iu)(artt[ıi]|azald[ıi]|d[üu][şs]t[üu]|g[üu]ncellendi|y[üu]kseldi|iyile[şs]ti|k[oö]t[üu]le[şs]ti|hakimiyeti\\s+[+-]?\\d+|\\(\\d+/\\d+\\))");

    private ClassicRandomEventFormatter() {
    }

    public record FormattedRandomEvent(
            String badge,
            String headline,
            String speaker,
            String body,
            List<String> effects,
            boolean positiveTone
    ) {
    }

    public static String stripAnsi(String input) {
        if (input == null) return "";
        return ANSI_PATTERN.matcher(input).replaceAll("");
    }

    public static boolean isTerminalContinueNoise(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            return true;
        }
        String clean = stripAnsi(prompt).trim();
        if (clean.isEmpty()) return true;
        String lower = clean.toLowerCase(Locale.ROOT);
        if (lower.contains("enter'a basın") || lower.contains("enter'a basin")
                || lower.contains("enter a basın") || lower.contains("enter a basin")
                || lower.contains("planda olmayan bir durum")
                || lower.contains("olayı görüntülemek için") || lower.contains("olayi goruntulemek icin")
                || lower.contains("onaylamak için enter") || lower.contains("onaylamak icin enter")) {
            return true;
        }
        String[] lines = clean.split("\\R");
        for (String line : lines) {
            String t = line.trim();
            if (!t.isEmpty() && !SEPARATOR_LINE.matcher(t).matches()) {
                return false;
            }
        }
        return true;
    }

    public static String cleanDispatchOutput(String rawConsoleOutput) {
        if (rawConsoleOutput == null || rawConsoleOutput.isBlank()) return "";
        String[] lines = stripAnsi(rawConsoleOutput).split("\\R");
        List<String> kept = new ArrayList<>();
        for (String line : lines) {
            String t = line.trim();
            if (t.isEmpty()) continue;
            if (SEPARATOR_LINE.matcher(t).matches()) continue;
            if (isTerminalPromptLine(t)) continue;
            if (isCh5StatusDumpLine(t)) continue;
            kept.add(t);
        }
        return String.join("\n", kept).trim();
    }

    public static FormattedRandomEvent format(String chapterId, String rawEventText, String rawConsoleOutput, boolean english) {
        boolean isCh5 = chapterId != null && chapterId.trim().equalsIgnoreCase("ch5");
        String badge = isCh5
                ? (english ? "⚡ URGENT FIELD DISPATCH  •  HAKKARI BRIGADE" : "⚡ BÖLGEDEN ACİL RAPOR  •  HAKKARİ TUGAYI")
                : (english ? "⚡ SUDDEN DEVELOPMENT  •  WAR MINISTRY TELEGRAPH" : "⚡ ANİ GELİŞME  •  HARBİYE TELGRAFI");

        String headline = "";
        String speaker = "";
        List<String> bodyLines = new ArrayList<>();
        Set<String> seenBody = new LinkedHashSet<>();

        String cleanEvent = stripAnsi(rawEventText == null ? "" : rawEventText).trim();
        cleanEvent = YENI_OLAY_PREFIX.matcher(cleanEvent).replaceFirst("").trim();

        String[] evLines = cleanEvent.isEmpty() ? new String[0] : cleanEvent.split("\\R");
        for (String rawLine : evLines) {
            String t = rawLine.trim();
            if (t.isEmpty()) continue;
            if (SEPARATOR_LINE.matcher(t).matches()) continue;
            if (isTerminalPromptLine(t)) continue;

            Matcher hm = STAR_HEADLINE.matcher(t);
            if (hm.matches() && headline.isEmpty()) {
                headline = hm.group(1);
                continue;
            }
            if (speaker.isEmpty() && bodyLines.isEmpty() && t.endsWith(":") && t.length() <= 48) {
                String candidate = t.substring(0, t.length() - 1).trim();
                String candLower = candidate.toLowerCase(Locale.ROOT);
                if (!candLower.startsWith("yeni olay") && !candidate.isEmpty()) {
                    speaker = candidate;
                    continue;
                }
            }
            if (seenBody.add(t.toLowerCase(Locale.ROOT))) {
                bodyLines.add(t);
            }
        }

        List<String> effects = new ArrayList<>();
        Set<String> seenEffects = new LinkedHashSet<>();
        String[] outLines = rawConsoleOutput == null || rawConsoleOutput.isBlank()
                ? new String[0]
                : stripAnsi(rawConsoleOutput).split("\\R");
        for (String rawLine : outLines) {
            String t = rawLine.trim();
            if (t.isEmpty()) continue;
            if (SEPARATOR_LINE.matcher(t).matches()) continue;
            if (isTerminalPromptLine(t)) continue;
            if (isCh5StatusDumpLine(t)) continue;

            Matcher hm = STAR_HEADLINE.matcher(t);
            if (hm.matches()) {
                if (headline.isEmpty()) {
                    headline = hm.group(1);
                }
                continue;
            }
            if (isEffectLine(t)) {
                if (seenEffects.add(t.toLowerCase(Locale.ROOT))) {
                    effects.add(t);
                }
            } else if (seenBody.add(t.toLowerCase(Locale.ROOT))) {
                bodyLines.add(t);
            }
        }

        // Keep event sentiment invariant across display languages.
        boolean positive = inferPositiveTone(prettifyHeadline(headline, false), String.join("\n", bodyLines), effects);
        if (english) {
            speaker = StoryLocalization.englishDisplayTerm(speaker);
            bodyLines.replaceAll(line -> com.vatan.ui.ClassicTerminal.english(chapterId,
                    StoryLocalization.englishClassicDispatch(line)));
            effects.replaceAll(line -> localizeEffectLine(com.vatan.ui.ClassicTerminal.english(chapterId, line)));
        }
        if (headline.isEmpty()) {
            headline = isCh5
                    ? (english ? "Urgent Field Dispatch" : "Bölgeden Acil Rapor")
                    : (english ? "War Ministry Telegraph" : "Harbiye Telgrafı");
        } else {
            headline = prettifyHeadline(headline, english);
        }
        String body = String.join("\n", bodyLines).trim();
        return new FormattedRandomEvent(badge, headline, speaker, body, List.copyOf(effects), positive);
    }

    private static String localizeEffectLine(String t) {
        String out = StoryLocalization.englishDisplayTerm(t);
        out = out.replace("arttı", "increased").replace("artti", "increased")
                .replace("azaldı", "decreased").replace("azaldi", "decreased")
                .replace("düştü", "dropped").replace("dustu", "dropped")
                .replace("yükseldi", "rose").replace("yukseldi", "rose")
                .replace("iyileşti", "improved").replace("iyilesti", "improved")
                .replace("kötüleşti", "worsened").replace("kotulesti", "worsened")
                .replace("güncellendi", "updated").replace("guncellendi", "updated");
        return out.replaceFirst("(\\d+) (increased|dropped|improved|worsened|decreased|rose)\\b", "$2 by $1");
    }

    private static boolean isTerminalPromptLine(String trimmed) {
        String lower = trimmed.toLowerCase(Locale.ROOT);
        return lower.contains("planda olmayan bir durum")
                || lower.contains("enter'a basın")
                || lower.contains("enter'a basin")
                || lower.contains("enter a basın")
                || lower.contains("enter a basin")
                || lower.contains("olayı görüntülemek için")
                || lower.contains("olayi goruntulemek icin")
                || lower.contains("onaylamak için enter")
                || lower.contains("onaylamak icin enter");
    }

    private static boolean isCh5StatusDumpLine(String trimmed) {
        if (REGION_TOTAL_LINE.matcher(trimmed).matches()) {
            return true;
        }
        if (trimmed.contains(" | ")) {
            String lower = trimmed.toLowerCase(Locale.ROOT);
            return lower.contains("tsk gücü:") || lower.contains("tsk gucu:")
                    || lower.contains("halk desteği:") || lower.contains("halk destegi:")
                    || lower.contains("ankara desteği:") || lower.contains("kurmay desteği:");
        }
        return false;
    }

    private static boolean isEffectLine(String trimmed) {
        // Avoid misclassifying long narrative paragraphs that happen to contain "yükseldi" etc.
        if (trimmed.length() > 96) {
            return false;
        }
        return EFFECT_LINE.matcher(trimmed).find();
    }

    private static String prettifyHeadline(String raw, boolean english) {
        String upper = raw.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        if (upper.contains("CEPHEDEN MORAL")) {
            return english ? "Morale Dispatch from the Front" : "CEPHEDEN MORAL HABERİ";
        }
        if (upper.contains("FACIA") || upper.contains("FACİA")) {
            return english ? "Sudden Disaster" : "FACİA OLDU";
        }
        if (upper.contains("GUZEL HABER") || upper.contains("GÜZEL HABER")) {
            return english ? "Good News from the Front" : "GÜZEL HABERLER GELDİ";
        }
        if (upper.contains("KARISIK") || upper.contains("KARIŞIK")) {
            return english ? "Disorder in the Ranks" : "ORDUDA KARIŞIKLIK";
        }
        if (upper.contains("HAYIRLI HABER")) {
            return english ? "Favorable Dispatch" : "HAYIRLI HABERLER GELDİ";
        }
        if (upper.contains("HİLAL-İ AHMER") || upper.contains("HILAL-I AHMER")) {
            return english ? "Red Crescent Field Hospital" : "HİLAL-İ AHMER SAHRA RAPORU";
        }
        if (upper.contains("PAYİTAHT BASINI") || upper.contains("PAYITAHT BASINI")) {
            return english ? "Capital Press & Political Pulse" : "PAYİTAHT BASINI VE KULİSLER";
        }
        if (upper.contains("ATAŞE") || upper.contains("ATASE")) {
            return english ? "Military Attaché Note" : "ATAŞE ASKERÎ NOTASI";
        }
        if (upper.contains("DEMİRYOLU") || upper.contains("DEMIRYOLU")) {
            return english ? "Anatolia-Baghdad Rail Supply" : "ANADOLU-BAĞDAT DEMİRYOLU";
        }
        if (upper.contains("ŞİFRE KALEMİ") || upper.contains("SIFRE KALEMI")) {
            return english ? "War Ministry Cipher Bureau" : "HARBİYE ŞİFRE KALEMİ";
        }
        return raw.trim();
    }

    private static boolean inferPositiveTone(String headline, String body, List<String> effects) {
        String combined = (headline + " " + body).toLowerCase(Locale.ROOT);
        String[] negativeCues = {
                "facia", "isyan", "karışıklık", "karisiklik", "kavga",
                "hoş olmayan", "hos olmayan", "iyi haberler getirmedi", "hain çağrı",
                "zorla adam kaçır", "disaster", "disorder"
        };
        for (String cue : negativeCues) {
            if (combined.contains(cue)) {
                return false;
            }
        }
        String[] positiveCues = {
                "güzel haber", "guzel haber", "hayırlı haber", "hayirli haber",
                "katılmak istiyor", "mektup geldi", "olumlu yorum",
                "askeri bütçe", "saldırı düzenlemesi", "good news", "favorable"
        };
        for (String cue : positiveCues) {
            if (combined.contains(cue)) {
                return true;
            }
        }
        int score = 0;
        for (String ef : effects) {
            String el = ef.toLowerCase(Locale.ROOT);
            boolean isEnemy = el.contains("pkk");
            if (el.contains("arttı") || el.contains("artti") || el.contains("yükseldi") || el.contains("iyileşti") || el.contains("iyilesti")) {
                score += isEnemy ? -1 : 1;
            } else if (el.contains("azaldı") || el.contains("azaldi") || el.contains("düştü") || el.contains("dustu")
                    || el.contains("kötüleşti") || el.contains("kotulesti")) {
                score += isEnemy ? 1 : -1;
            }
        }
        return score >= 0;
    }
}
