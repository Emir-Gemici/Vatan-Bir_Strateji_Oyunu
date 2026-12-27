package com.vatan.gameplay;

import com.vatan.core.KararKaydi;
import com.vatan.engine.ScenarioState;
import com.vatan.ui.StoryLocalization;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Ortak final karar özeti (GUI ve CLI aynı mantığı kullanır).
 * Yalnızca gerçekten oynanmış karar geçmişindeki (history) kayıtları ve aktif
 * ScenarioState bayraklarını kullanır; yaşanmamış kararları veya gizli bilgileri
 * asla uydurmaz.
 */
public final class EndingDecisionSummary {

    public record Summary(
            String header,
            List<String> decisiveChoices,
            String unmetConditionNote
    ) {}

    private static final Set<Integer> CH1_PIVOTS = Set.of(44, 60, 12, 61, 47, 1);
    private static final Set<Integer> CH2_PIVOTS = Set.of(8, 21, 51, 54, 60, 18);
    private static final Set<Integer> CH4_PIVOTS = Set.of(12, 24, 36, 53, 60, 1);

    private EndingDecisionSummary() {
    }

    public static Summary build(String chapterId, ScenarioState state, List<KararKaydi> history, boolean english) {
        String ch = chapterId == null ? "" : chapterId.trim().toLowerCase(Locale.ROOT);
        String header = english ? "Decisive Choices in Your Run" : "Senin Koşundaki Belirleyici Kararlar";
        List<KararKaydi> safeHistory = history == null ? List.of() : new ArrayList<>(history);
        List<String> decisive = pickTwoDecisiveChoices(ch, safeHistory, english);
        String conditionNote = buildConditionNote(ch, state, safeHistory, english);
        return new Summary(header, decisive, conditionNote);
    }

    private static List<String> pickTwoDecisiveChoices(String ch, List<KararKaydi> history, boolean en) {
        if (history.isEmpty()) {
            return List.of();
        }
        Set<Integer> pivots = switch (ch) {
            case "ch1" -> CH1_PIVOTS;
            case "ch2" -> CH2_PIVOTS;
            case "ch4" -> CH4_PIVOTS;
            default -> Set.of();
        };

        List<KararKaydi> picked = new ArrayList<>(2);
        // Priority order matching chapter dramatic pivot order (only turns actually played!)
        int[] order = switch (ch) {
            case "ch1" -> new int[]{44, 60, 12, 61, 47, 1};
            case "ch2" -> new int[]{54, 51, 21, 8, 60, 18};
            case "ch4" -> new int[]{53, 60, 36, 24, 12, 1};
            default -> new int[0];
        };
        for (int turn : order) {
            if (picked.size() >= 2) break;
            for (KararKaydi k : history) {
                if (k != null && k.getTur() == turn && !containsTurn(picked, turn)) {
                    picked.add(k);
                    break;
                }
            }
        }
        if (picked.size() < 2) {
            for (KararKaydi k : history) {
                if (k != null && !containsTurn(picked, k.getTur()) && pivots.contains(k.getTur())) {
                    picked.add(k);
                    if (picked.size() >= 2) break;
                }
            }
        }
        if (picked.size() < 2) {
            KararKaydi first = firstNonNull(history);
            if (first != null && !containsTurn(picked, first.getTur())) {
                picked.add(first);
            }
        }
        if (picked.size() < 2) {
            for (int i = history.size() - 1; i >= 0; i--) {
                KararKaydi last = history.get(i);
                if (last != null && !containsTurn(picked, last.getTur())) {
                    picked.add(last);
                    break;
                }
            }
        }
        picked.sort(Comparator.comparingInt(KararKaydi::getTur));
        List<String> lines = new ArrayList<>(picked.size());
        for (KararKaydi item : picked) lines.add(decisionLine(ch, item, en));
        return lines;
    }

    public static String decisionLine(String ch, KararKaydi k, boolean en) {
        String title = safe(k.getOlayOzeti());
        String choice = safe(k.getSecilenCevap());
        if (en && k.getEventId() != null && !k.getEventId().isBlank()) {
            StoryLocalization.EventTranslation evTr = StoryLocalization.translateEventForced(ch, k.getEventId());
            if (evTr != null) {
                if (evTr.title() != null && !evTr.title().isBlank()) {
                    title = safe(evTr.title());
                }
                int rawIdx = parseRawChoiceZeroBased(k.getChoiceId());
                if (rawIdx >= 0 && rawIdx < evTr.choices().length && !evTr.choices()[rawIdx].isBlank()) {
                    choice = safe(evTr.choices()[rawIdx]);
                }
            }
        }
        if (en && ("ch3".equals(ch) || "ch5".equals(ch))) {
            choice = StoryLocalization.englishRecordedAnswer(ch, k.getSecilenCevap());
            title = "";
        }
        String heading = title.isBlank() ? "" : title.replaceFirst("[:：]+$", "") + " — ";
        return (en ? "Turn " : "Tur ") + k.getTur() + "  •  " + heading + choice;
    }

    private static int parseRawChoiceZeroBased(String choiceId) {
        if (choiceId == null) return -1;
        int hash = choiceId.lastIndexOf('#');
        if (hash < 0 || hash + 1 >= choiceId.length()) return -1;
        try {
            int oneBased = Integer.parseInt(choiceId.substring(hash + 1).trim());
            return oneBased >= 1 ? oneBased - 1 : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static String buildConditionNote(String ch, ScenarioState state, List<KararKaydi> history, boolean en) {
        if (state == null) {
            return "";
        }
        if ("ch1".equals(ch)) {
            boolean playedT44 = containsTurn(history, 44);
            boolean hasProof = state.hasFlag("sahte_mektup_bozuldu");
            if (hasProof) {
                return en
                        ? "Evidence chain met: the forged-seal proof secured at Turn 44 remained active through Turn 60."
                        : "Delil zinciri tamamlandı: Tur 44'te elde edilen sahte mühür delili Tur 60 yüzleşmesinde masadaydı.";
            }
            if (playedT44) {
                return en
                        ? "Unmet condition: forged-seal proof was not secured at Turn 44, so the Turn 60 confrontation lacked physical evidence."
                        : "Karşılanmayan koşul: Tur 44'te sahte mühür delili elde edilmediği için Tur 60 yüzleşmesinde somut belge sunulamadı.";
            }
            return "";
        }
        if ("ch2".equals(ch)) {
            List<String> active = new ArrayList<>();
            if (state.hasFlag("acik_kursu_1877")) active.add(en ? "1877 parliamentary record" : "1877 meclis kaydı");
            if (state.hasFlag("kibris_sozlesmesi")) active.add(en ? "Cyprus Convention" : "Kıbrıs Sözleşmesi");
            if (state.hasFlag("murzsteg_kabul")) active.add(en ? "Mürzsteg accord" : "Mürzsteg kabulü");
            if (state.hasFlag("jorris_ajan")) active.add(en ? "Jorris intelligence file" : "Jorris istihbarat dosyası");
            if (active.isEmpty()) {
                return en
                        ? "No pivotal dossier flags from the parliament, Cyprus, Mürzsteg, or Jorris branches were triggered in this run."
                        : "Bu koşuda meclis, Kıbrıs, Mürzsteg veya Jorris dallarına ait belirleyici dosya bayrağı açılmadı.";
            }
            return (en ? "Active dossier links: " : "Etkin dosya bağlantıları: ") + String.join(", ", active) + ".";
        }
        return "";
    }

    private static boolean containsTurn(List<KararKaydi> list, int turn) {
        for (KararKaydi k : list) {
            if (k != null && k.getTur() == turn) return true;
        }
        return false;
    }

    private static KararKaydi firstNonNull(List<KararKaydi> list) {
        for (KararKaydi k : list) {
            if (k != null) return k;
        }
        return null;
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ");
    }
}
