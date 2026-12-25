package com.vatan.gameplay;

import com.vatan.engine.*;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;

import java.util.*;

/**
 * Detroit: Become Human tarzı dallanan Karar Akış Şeması (Flowchart) veri modeli.
 * Tüm 5 bölüm için keşfedilen / bu oturumda seçilen / kilitli '?' düğümleri üretir.
 * TR / EN dilleri dinamik olarak UiI18n üzerinden sunulur.
 */
public final class FlowchartModel {
    public enum NodeKind { EVENT, CHOICE, ENDING }

    public record FlowNode(
            String id,
            NodeKind kind,
            String label,
            String sublabel,
            int column,
            int row,
            boolean discovered,
            boolean visitedThisRun,
            String lockedHint,
            String tone
    ) {}

    public record FlowEdge(String fromId, String toId, boolean activeRun, boolean discovered) {}

    public record FlowchartGraph(
            String chapterId,
            String chapterTitle,
            List<FlowNode> nodes,
            List<FlowEdge> edges,
            int totalDiscoverable,
            int discoveredCount,
            int completionPercent
    ) {}

    private static final Map<String, String> FLAG_LABELS_TR = Map.ofEntries(
            Map.entry("ocak_sadakat_emri", "Ocak Sadakat Emri"),
            Map.entry("gizli_ocak_agi", "Gizli Ocak Ağı"),
            Map.entry("divan_ittifaki", "Divan İttifakı"),
            Map.entry("sahte_mektup_bozuldu", "Sahte Mühür Delili"),
            Map.entry("cihangir_sahit", "Cihangir'in Şahitliği"),
            Map.entry("guclu_meclis", "Güçlü Meclis İradesi"),
            Map.entry("modern_telgraf", "Modern Telgraf Ağı"),
            Map.entry("alman_yakinlasma", "Alman İttifakı"),
            Map.entry("filistin_ret", "Filistin Kararlılığı"),
            Map.entry("hicaz_tamam", "Hicaz Demiryolu"),
            Map.entry("silahlar_kurtarildi", "Kurtarılan 15. Kolordu Silahları"),
            Map.entry("emrinizdeyiz", "Erzurum Birliği ('Emrinizdeyiz!')"),
            Map.entry("gurbuz_cocuklar", "Gürbüz Çocuklar Ordusu"),
            Map.entry("kars_kurtuldu", "Kars Kalesi Zaferi"),
            Map.entry("batiya_yardim_gitti", "Batı Cephesi Yardım Kervanı")
    );

    private static final Map<String, String> FLAG_LABELS_EN = Map.ofEntries(
            Map.entry("ocak_sadakat_emri", "Janissary Oath of Loyalty"),
            Map.entry("gizli_ocak_agi", "Secret Hearth Network"),
            Map.entry("divan_ittifaki", "Divan Alliance"),
            Map.entry("sahte_mektup_bozuldu", "Forged Seal Evidence"),
            Map.entry("cihangir_sahit", "Cihangir's Testimony"),
            Map.entry("guclu_meclis", "Strong Parliament Mandate"),
            Map.entry("modern_telgraf", "Modern Telegraph Network"),
            Map.entry("alman_yakinlasma", "German Rapprochement"),
            Map.entry("filistin_ret", "Palestine Resolve"),
            Map.entry("hicaz_tamam", "Hejaz Railway"),
            Map.entry("silahlar_kurtarildi", "Saved 15th Corps Weapons"),
            Map.entry("emrinizdeyiz", "Erzurum Unity ('At Your Command!')"),
            Map.entry("gurbuz_cocuklar", "Robust Children's Army"),
            Map.entry("kars_kurtuldu", "Kars Fortress Victory"),
            Map.entry("batiya_yardim_gitti", "Western Front Relief Convoy")
    );

    private FlowchartModel() {}

    public static String flagLabel(String flagId) {
        if (flagId == null || flagId.isBlank()) return "";
        Map<String, String> map = UiI18n.isEnglish() ? FLAG_LABELS_EN : FLAG_LABELS_TR;
        return map.getOrDefault(flagId, flagId.replace('_', ' '));
    }

    public static String conditionHint(ScenarioCondition cond) {
        if (cond == null) return "";
        List<String> parts = new ArrayList<>();
        if (cond.getRequiredFlags() != null && !cond.getRequiredFlags().isEmpty()) {
            parts.add(String.join(" + ", cond.getRequiredFlags().stream().map(FlowchartModel::flagLabel).toList()));
        }
        if (cond.getRoute() != null && !cond.getRoute().isBlank()) {
            parts.add(UiI18n.t(cond.getRoute() + " rotası", cond.getRoute() + " route"));
        }
        if (cond.getAnyRoutes() != null && !cond.getAnyRoutes().isEmpty()) {
            parts.add(UiI18n.t(
                    String.join(" veya ", cond.getAnyRoutes()) + " rotası",
                    String.join(" or ", cond.getAnyRoutes()) + " route"));
        }
        if (cond.getForbiddenFlags() != null && !cond.getForbiddenFlags().isEmpty()) {
            parts.add(UiI18n.t(
                    String.join(", ", cond.getForbiddenFlags().stream().map(FlowchartModel::flagLabel).toList()) + " olmadan",
                    "without " + String.join(", ", cond.getForbiddenFlags().stream().map(FlowchartModel::flagLabel).toList())));
        }
        return String.join(" • ", parts);
    }

    public static FlowchartGraph build(String chapterId,
                                       Set<String> discoveredNodes,
                                       Set<String> discoveredEndings,
                                       Set<String> activeRunNodes) {
        String cid = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        Set<String> discN = discoveredNodes == null ? Set.of() : discoveredNodes;
        Set<String> discE = discoveredEndings == null ? Set.of() : discoveredEndings;
        Set<String> runN = activeRunNodes == null ? Set.of() : activeRunNodes;

        return switch (cid) {
            case "ch1", "ch2", "ch4" -> buildScenarioGraph(ScenarioRegistry.load(cid), discN, discE, runN);
            case "ch3" -> buildCh3Graph(discN, discE, runN);
            case "ch5" -> buildCh5Graph(discN, discE, runN);
            default -> buildScenarioGraph(ScenarioRegistry.load("ch1"), discN, discE, runN);
        };
    }

    private static String localizePosture(String posture) {
        if (posture == null || posture.isBlank()) return UiI18n.t("SEÇİM", "CHOICE");
        if (!UiI18n.isEnglish()) return posture;
        return switch (posture.toUpperCase(Locale.ROOT)) {
            case "DIPLOMASI" -> "DIPLOMACY";
            case "ASKERI" -> "MILITARY";
            case "ISTIHBARAT" -> "INTEL";
            case "ADALET" -> "JUSTICE";
            case "EKONOMI" -> "ECONOMY";
            default -> posture;
        };
    }

    private static String localizeChapterTitle(String cid, String fallbackTr) {
        if (!UiI18n.isEnglish()) return fallbackTr;
        return switch (cid) {
            case "ch1" -> "Chapter 1: Prince Mustafa";
            case "ch2" -> "Chapter 2: Sultan Abdülhamid II";
            case "ch3" -> "Chapter 3: Enver Pasha";
            case "ch4" -> "Chapter 4: Kazım Karabekir";
            case "ch5" -> "Chapter 5: Osman Pamukoğlu";
            default -> fallbackTr;
        };
    }

    private static FlowchartGraph buildScenarioGraph(ScenarioDefinition def,
                                                     Set<String> discN,
                                                     Set<String> discE,
                                                     Set<String> runN) {
        List<FlowNode> nodes = new ArrayList<>();
        List<FlowEdge> edges = new ArrayList<>();
        int totalDisc = 0;
        int foundDisc = 0;
        String prevEventId = null;
        String lastPlayed = null;

        List<ScenarioEvent> events = def.getEvents();
        for (int col = 0; col < events.size(); col++) {
            ScenarioEvent ev = events.get(col);
            StoryLocalization.EventTranslation evTr = StoryLocalization.translateEvent(def.getId(), ev.getId());
            boolean evRun = runN.contains(ev.getId());
            boolean evDisc = evRun || discN.contains(ev.getId());
            totalDisc++;
            if (evDisc) foundDisc++;

            String rawEvTitle = pick(evTr == null ? null : evTr.title(), ev.getTitle());
            String rawEvDate = pick(evTr == null ? null : evTr.historicalDate(), ev.getHistoricalDate());
            String shortTitle = shorten(rawEvTitle, 24);
            nodes.add(new FlowNode(
                    ev.getId(), NodeKind.EVENT, shortTitle,
                    rawEvDate == null ? UiI18n.t("Tur " + (col + 1), "Turn " + (col + 1)) : rawEvDate,
                    col * 2, 1, evDisc, evRun, "", "SPECIAL"
            ));
            if (prevEventId != null) {
                for (int k = 1; k <= events.get(col - 1).getChoices().size(); k++) {
                    String prevChoice = prevEventId + "#" + k;
                    boolean activeEdge = evRun && runN.contains(prevChoice);
                    edges.add(new FlowEdge(prevChoice, ev.getId(), activeEdge,
                            activeEdge || (evDisc && discN.contains(prevChoice))));
                }
            }
            if (evRun) {
                if (lastPlayed != null && !lastPlayed.startsWith(prevEventId + "#"))
                    edges.add(new FlowEdge(lastPlayed, ev.getId(), true, true));
                lastPlayed = null;
            }
            prevEventId = ev.getId();

            List<ScenarioChoice> choices = ev.getChoices();
            for (int r = 0; r < choices.size(); r++) {
                ScenarioChoice ch = choices.get(r);
                String cid = ev.getId() + "#" + (r + 1);
                boolean chRun = runN.contains(cid);
                if (chRun) lastPlayed = cid;
                boolean chDisc = chRun || discN.contains(cid);
                totalDisc++;
                if (chDisc) foundDisc++;

                String rawChoiceText = pick(
                        (evTr != null && r < evTr.choices().length) ? evTr.choices()[r] : null,
                        ch.getText());
                String hint = conditionHint(ch.getCondition());
                String label = chDisc ? shorten(rawChoiceText, 24) : UiI18n.t("? Keşfedilmemiş Karar", "? Undiscovered Choice");
                String sub = localizePosture(ch.getPosture());
                if (!hint.isBlank()) sub = (chDisc ? "🔓 " : "🔒 ") + sub;
                nodes.add(new FlowNode(
                        cid, NodeKind.CHOICE, label, sub,
                        col * 2 + 1, r, chDisc, chRun, hint,
                        ch.isHistoricalChoice() ? "GOOD" : "NEUTRAL"
                ));
                edges.add(new FlowEdge(ev.getId(), cid, chRun, chDisc));
            }
        }

        int endCol = events.size() * 2;
        List<ScenarioEnding> endings = def.getEndings();
        for (int r = 0; r < endings.size(); r++) {
            ScenarioEnding end = endings.get(r);
            StoryLocalization.EndingTranslation endTr = StoryLocalization.translateEnding(def.getId(), end.getId());
            boolean endRun = runN.contains("END:" + end.getId());
            boolean endDisc = endRun || discE.contains(end.getId());
            totalDisc++;
            if (endDisc) foundDisc++;

            String rawEndTitle = pick(endTr == null ? null : endTr.title(), end.getTitle());
            String rawEndRank = pick(endTr == null ? null : endTr.rank(), end.getRank());
            nodes.add(new FlowNode(
                    "END:" + end.getId(), NodeKind.ENDING,
                    endDisc ? shorten(rawEndTitle, 24) : UiI18n.t("? Gizli Final", "? Hidden Ending"),
                    endDisc ? rawEndRank : conditionHint(end.getCondition()),
                    endCol, r, endDisc, endRun, conditionHint(end.getCondition()), end.getTone()
            ));
            if (endRun && lastPlayed != null && !lastPlayed.startsWith(prevEventId + "#"))
                edges.add(new FlowEdge(lastPlayed, "END:" + end.getId(), true, true));
            if (prevEventId != null) {
                for (int k = 1; k <= events.getLast().getChoices().size(); k++) {
                    String choice = prevEventId + "#" + k;
                    boolean activeEdge = endRun && runN.contains(choice);
                    edges.add(new FlowEdge(choice, "END:" + end.getId(), activeEdge,
                            activeEdge || (endDisc && discN.contains(choice))));
                }
            }
        }

        int pct = totalDisc == 0 ? 0 : Math.min(100, (int) Math.round(100.0 * foundDisc / totalDisc));
        return new FlowchartGraph(def.getId(), localizeChapterTitle(def.getId(), def.getTitle()), nodes, edges, totalDisc, foundDisc, pct);
    }

    private static final List<String> CH5_ENDINGS = List.of("EFSANEVİ ZAFER", "TARİHSEL GERÇEKLİK",
            "POLİTİK YÜKSELİŞ", "YALNIZ KURT", "TERÖRÜN YÜKSELİŞİ", "HALK İSYANI", "ASKERİ HEZİMET");

    private static String localizeCh5Ending(String key) {
        if (!UiI18n.isEnglish()) return key;
        return switch (key) {
            case "EFSANEVİ ZAFER" -> "Legendary Victory";
            case "TARİHSEL GERÇEKLİK" -> "Historical Outcome";
            case "POLİTİK YÜKSELİŞ" -> "Political Ascent";
            case "YALNIZ KURT" -> "Lone Wolf";
            case "TERÖRÜN YÜKSELİŞİ" -> "Surge of Terror";
            case "HALK İSYANI" -> "Civilian Unrest";
            case "ASKERİ HEZİMET" -> "Military Defeat";
            default -> key;
        };
    }

    public static Optional<String> ch5Ending(String output) {
        return CH5_ENDINGS.stream().filter(key -> output.contains("SONUÇ: " + key + " - ")).findFirst();
    }

    private static final class Branches {
        final Set<String> seen, endings, run;
        final Map<String, FlowNode> nodes = new LinkedHashMap<>();
        final List<FlowEdge> edges = new ArrayList<>();

        Branches(Set<String> seen, Set<String> endings, Set<String> run) {
            this.seen = seen;
            this.endings = endings;
            this.run = run;
        }

        void add(String id, String title, String detail, int col, int row, String... parents) {
            boolean end = id.startsWith("END:");
            boolean active = run.contains(id);
            boolean known = active || (end ? endings.contains(id.substring(4)) : seen.contains(id));
            NodeKind kind = end ? NodeKind.ENDING : parents.length == 0 ? NodeKind.EVENT : NodeKind.CHOICE;
            String hiddenLbl = UiI18n.t("? Gizli final", "? Hidden ending");
            nodes.put(id, new FlowNode(id, kind, end && !known ? hiddenLbl : title, detail,
                    col, row, known, active, "", "NEUTRAL"));
            for (String parent : parents) {
                FlowNode from = nodes.get(parent);
                edges.add(new FlowEdge(parent, id, active && from.visitedThisRun(),
                        known && from.discovered()));
            }
        }

        FlowchartGraph graph(String id, String title) {
            int count = (int) nodes.values().stream().filter(FlowNode::discovered).count();
            return new FlowchartGraph(id, title, List.copyOf(nodes.values()), edges, nodes.size(), count,
                    (int) Math.round(100.0 * count / nodes.size()));
        }
    }

    private static FlowchartGraph buildCh3Graph(Set<String> seen, Set<String> endings, Set<String> run) {
        Branches b = new Branches(seen, endings, run);
        boolean en = UiI18n.isEnglish();
        b.add("ch3_trablus",
                en ? "Tripolitania & Balkans" : "Trablusgarp ve Balkan",
                en ? "Opening" : "Başlangıç", 0, 2);
        b.add("END:ERKEN",
                en ? "Early ending" : "Erken son",
                en ? "Turn 2" : "2. tur", 1, 0, "ch3_trablus");
        String[] alliances = en
                ? new String[]{"Entente", "Central Powers", "Neutrality"}
                : new String[]{"İtilaf", "İttifak", "Tarafsızlık"};
        for (int i = 0; i < 3; i++)
            b.add("ch3_q11#" + (i + 1), alliances[i],
                    en ? "Turn 11 · Foreign policy" : "11. tur · Dış politika", 1, i + 1, "ch3_trablus");

        String[] routes = {"CUMHURIYET", "TURAN", "TARIHSEL", "KOMUNIST", "PARCALANMA", "SERIAT"};
        String[] names = en
                ? new String[]{"Republic", "Turan", "Historical", "Communist", "Partition", "Caliphate"}
                : new String[]{"Cumhuriyet", "Turan", "Tarihsel", "Komünist", "Parçalanma", "Şeriat"};
        for (int i = 0; i < routes.length; i++) {
            String route = routes[i];
            if (!route.equals("KOMUNIST")) {
                String[] parents = switch (route) {
                    case "CUMHURIYET" -> new String[]{"ch3_q11#1"};
                    case "TARIHSEL" -> new String[]{"ch3_q11#2"};
                    case "SERIAT" -> new String[]{"ch3_q11#3"};
                    case "PARCALANMA" -> new String[]{"ch3_q11#1", "ch3_q11#3"};
                    default -> new String[]{"ch3_q11#1", "ch3_q11#2", "ch3_q11#3"};
                };
                b.add("22:" + route, names[i],
                        en ? "Turn 22 · Crossroads" : "22. tur · Yol ayrımı", 2, i, parents);
            }
            b.add("55:" + route, names[i],
                    en ? "Turn 55 · Turning point" : "55. tur · Kader kavşağı", 3, i,
                    "22:" + (route.equals("KOMUNIST") ? "TARIHSEL" : route));
            b.add("END:" + route, names[i],
                    route.equals("PARCALANMA") ? (en ? "Turn 60" : "60. tur") : (en ? "Turn 65" : "65. tur"),
                    4, i, "55:" + route);
        }
        b.add("END:TESLIM",
                en ? "Capitulation" : "Teslimiyet",
                en ? "Turn 23" : "23. tur", 3, 6, "22:PARCALANMA");
        b.add("END:KAPAN",
                en ? "Wolf's Trap" : "Kurt kapanı",
                en ? "Turn 64" : "64. tur", 4, 6, "55:KOMUNIST");
        return b.graph("ch3", localizeChapterTitle("ch3", "Chapter 3: Enver Paşa"));
    }

    private static FlowchartGraph buildCh5Graph(Set<String> seen, Set<String> endings, Set<String> run) {
        Branches b = new Branches(seen, endings, run);
        boolean en = UiI18n.isEnglish();
        b.add("ch5_start",
                en ? "Arrival at Hakkari" : "Hakkâri’ye varış",
                "1993", 0, 3);
        String[] tactics = en
                ? new String[]{"Conventional assault", "Small-unit raids", "Artillery barrage"}
                : new String[]{"Nizami çatışma", "Küçük gruplar", "Topçu atışı"};
        for (int i = 0; i < 3; i++)
            b.add("ch5_q3#" + (i + 1), tactics[i],
                    en ? "Turn 3 · Strategy" : "3. tur · Strateji", 1, 2 + i, "ch5_start");
        b.add("ch5_end",
                en ? "Brigade evaluation" : "Tugay değerlendirmesi",
                en ? "After turn 17" : "17. tur sonrası", 2, 3,
                "ch5_q3#1", "ch5_q3#2", "ch5_q3#3");
        for (int i = 0; i < CH5_ENDINGS.size(); i++)
            b.add("END:" + CH5_ENDINGS.get(i), localizeCh5Ending(CH5_ENDINGS.get(i)),
                    en ? "Campaign outcome" : "Harekât sonucu", 3, i, "ch5_end");
        return b.graph("ch5", localizeChapterTitle("ch5", "Chapter 5: Osman Pamukoğlu"));
    }

    public static String describeNode(String chapterId, FlowNode node) {
        if (node == null) return "";
        if (!node.discovered()) {
            String hint = (node.lockedHint() == null || node.lockedHint().isBlank())
                    ? UiI18n.t(
                            "Bu düğüme ulaşmak için ilgili tarihî kararı ve rotayı keşfetmelisiniz.",
                            "Reach the corresponding historical choice and route to unlock this node.")
                    : UiI18n.t("Açılma Koşulu: ", "Unlock Condition: ") + node.lockedHint();
            return UiI18n.t("DURUM: Kilitli / Henüz keşfedilmedi\n\n", "STATUS: Locked / Not yet discovered\n\n") + hint;
        }
        String cid = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        if (cid.equals("ch1") || cid.equals("ch2") || cid.equals("ch4")) {
            ScenarioDefinition def = ScenarioRegistry.load(cid);
            if (node.kind() == NodeKind.ENDING && node.id().startsWith("END:")) {
                ScenarioEnding end = def.findEnding(node.id().substring(4));
                if (end != null) {
                    StoryLocalization.EndingTranslation endTr = StoryLocalization.translateEnding(cid, end.getId());
                    String endRank = pick(endTr == null ? null : endTr.rank(), end.getRank());
                    String endTitle = pick(endTr == null ? null : endTr.title(), end.getTitle());
                    String endText = pick(endTr == null ? null : endTr.text(), end.getText());
                    return UiI18n.t("FİNAL • ", "ENDING • ") + (endRank == null ? "" : endRank)
                            + "\n\n" + endTitle
                            + "\n\n" + (endText == null ? "" : endText)
                            + (node.lockedHint().isBlank() ? "" : UiI18n.t("\n\nKoşul: ", "\n\nCondition: ") + node.lockedHint());
                }
            } else if (node.kind() == NodeKind.CHOICE && node.id().contains("#")) {
                String[] parts = node.id().split("#", 2);
                int idx = Integer.parseInt(parts[1]) - 1;
                for (ScenarioEvent ev : def.getEvents()) {
                    if (ev.getId().equals(parts[0]) && idx >= 0 && idx < ev.getChoices().size()) {
                        ScenarioChoice c = ev.getChoices().get(idx);
                        StoryLocalization.EventTranslation evTr = StoryLocalization.translateEvent(cid, ev.getId());
                        String cText = pick((evTr != null && idx < evTr.choices().length) ? evTr.choices()[idx] : null, c.getText());
                        String rTitle = pick((evTr != null && idx < evTr.resultTitles().length) ? evTr.resultTitles()[idx] : null, c.getResultTitle());
                        String rText = pick((evTr != null && idx < evTr.resultTexts().length) ? evTr.resultTexts()[idx] : null, c.getResultText());
                        String res = (rTitle == null ? "" : rTitle + "\n")
                                + (rText == null ? "" : rText);
                        return UiI18n.t("KARAR • ", "CHOICE • ") + localizePosture(c.getPosture())
                                + (c.isHistoricalChoice() ? UiI18n.t(" • Tarihî Seçim", " • Historical Choice") : "")
                                + "\n\n" + cText
                                + (res.isBlank() ? "" : UiI18n.t("\n\nSonuç: ", "\n\nOutcome: ") + res)
                                + (node.lockedHint().isBlank() ? "" : UiI18n.t("\n\nÖzel Koşul: ", "\n\nSpecial Condition: ") + node.lockedHint());
                    }
                }
            } else {
                for (ScenarioEvent ev : def.getEvents()) {
                    if (ev.getId().equals(node.id())) {
                        StoryLocalization.EventTranslation evTr = StoryLocalization.translateEvent(cid, ev.getId());
                        String evDate = pick(evTr == null ? null : evTr.historicalDate(), ev.getHistoricalDate());
                        String evSpeaker = pick(evTr == null ? null : evTr.speaker(), ev.getSpeaker());
                        String evTitle = pick(evTr == null ? null : evTr.title(), ev.getTitle());
                        String evText = pick(evTr == null ? null : evTr.text(), ev.getText());
                        String evNote = pick(evTr == null ? null : evTr.historicalNote(), ev.getHistoricalNote());
                        return (evDate == null ? "" : evDate + "\n")
                                + (evSpeaker == null ? "" : UiI18n.t("Konuşan: ", "Speaker: ") + evSpeaker + "\n")
                                + "\n" + evTitle
                                + "\n\n" + evText
                                + (evNote == null ? "" : UiI18n.t("\n\nTarihî Not: ", "\n\nHistorical Note: ") + evNote);
                    }
                }
            }
        }
        String status = node.visitedThisRun()
                ? UiI18n.t("Bu Oturumda İzlenen Yol", "Path Taken This Run")
                : UiI18n.t("Önceki Oturumda Keşfedildi", "Discovered in Previous Run");
        String originLabel = switch (cid) {
            case "ch3" -> UiI18n.t(
                    "Chapter 3 (Enver Paşa, 1912–1922) orijinal olay akışının kritik bir dönüm noktasıdır.",
                    "a critical turning point in the original Chapter 3 (Enver Pasha, 1912–1922) storyline.");
            case "ch5" -> UiI18n.t(
                    "Chapter 5 (Osman Pamukoğlu, 1993–1995) orijinal olay akışının kritik bir dönüm noktasıdır.",
                    "a critical turning point in the original Chapter 5 (Osman Pamukoğlu, 1993–1995) storyline.");
            default -> UiI18n.t(
                    "Tarihsel senaryo akışının kritik bir dönüm noktasıdır.",
                    "a critical turning point in the historical scenario.");
        };
        return status + "\n\n" + node.label()
                + (node.sublabel() == null || node.sublabel().isBlank() ? "" : UiI18n.t("\nAşama: ", "\nStage: ") + node.sublabel())
                + UiI18n.t("\n\nBu düğüm ", "\n\nThis node is ") + originLabel;
    }

    private static String pick(String translated, String fallback) {
        return (translated != null && !translated.isBlank()) ? translated : fallback;
    }

    private static String shorten(String text, int max) {
        if (text == null) return "";
        String s = text.strip().replaceAll("\\s+", " ");
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
