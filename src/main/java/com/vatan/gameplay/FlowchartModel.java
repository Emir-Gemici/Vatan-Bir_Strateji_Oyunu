package com.vatan.gameplay;

import com.vatan.engine.*;

import java.util.*;

/**
 * Detroit: Become Human tarzı dallanan Karar Akış Şeması (Flowchart) veri modeli.
 * Tüm 5 bölüm için keşfedilen / bu oturumda seçilen / kilitli '?' düğümleri üretir.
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

    private static final Map<String, String> FLAG_LABELS = Map.ofEntries(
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

    private FlowchartModel() {}

    public static String flagLabel(String flagId) {
        if (flagId == null || flagId.isBlank()) return "";
        return FLAG_LABELS.getOrDefault(flagId, flagId.replace('_', ' '));
    }

    public static String conditionHint(ScenarioCondition cond) {
        if (cond == null) return "";
        List<String> parts = new ArrayList<>();
        if (cond.getRequiredFlags() != null && !cond.getRequiredFlags().isEmpty()) {
            parts.add(String.join(" + ", cond.getRequiredFlags().stream().map(FlowchartModel::flagLabel).toList()));
        }
        if (cond.getRoute() != null && !cond.getRoute().isBlank()) {
            parts.add(cond.getRoute() + " rotası");
        }
        if (cond.getAnyRoutes() != null && !cond.getAnyRoutes().isEmpty()) {
            parts.add(String.join(" veya ", cond.getAnyRoutes()) + " rotası");
        }
        if (cond.getForbiddenFlags() != null && !cond.getForbiddenFlags().isEmpty()) {
            parts.add(String.join(", ", cond.getForbiddenFlags().stream().map(FlowchartModel::flagLabel).toList()) + " olmadan");
        }
        return String.join(" • ", parts);
    }

    public static FlowchartGraph build(String chapterId,
                                       Set<String> discoveredNodes,
                                       Set<String> discoveredEndings,
                                       Set<String> activeRunNodes) {
        String cid = chapterId == null ? "ch1" : chapterId.toLowerCase();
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

    private static FlowchartGraph buildScenarioGraph(ScenarioDefinition def,
                                                     Set<String> discN,
                                                     Set<String> discE,
                                                     Set<String> runN) {
        List<FlowNode> nodes = new ArrayList<>();
        List<FlowEdge> edges = new ArrayList<>();
        int totalDisc = 0;
        int foundDisc = 0;
        String prevEventId = null;

        List<ScenarioEvent> events = def.getEvents();
        for (int col = 0; col < events.size(); col++) {
            ScenarioEvent ev = events.get(col);
            boolean evRun = runN.contains(ev.getId());
            boolean evDisc = evRun || discN.contains(ev.getId());
            totalDisc++;
            if (evDisc) foundDisc++;

            String shortTitle = shorten(ev.getTitle(), 24);
            nodes.add(new FlowNode(
                    ev.getId(), NodeKind.EVENT, shortTitle,
                    ev.getHistoricalDate() == null ? ("Tur " + (col + 1)) : ev.getHistoricalDate(),
                    col, 0, evDisc, evRun, "", "SPECIAL"
            ));
            if (prevEventId != null) {
                edges.add(new FlowEdge(prevEventId, ev.getId(), evRun && runN.contains(prevEventId), evDisc));
            }
            prevEventId = ev.getId();

            List<ScenarioChoice> choices = ev.getChoices();
            for (int r = 0; r < choices.size(); r++) {
                ScenarioChoice ch = choices.get(r);
                String cid = ev.getId() + "#" + (r + 1);
                boolean chRun = runN.contains(cid);
                boolean chDisc = chRun || discN.contains(cid);
                totalDisc++;
                if (chDisc) foundDisc++;

                String hint = conditionHint(ch.getCondition());
                String label = chDisc ? shorten(ch.getText(), 24) : "? Keşfedilmemiş Karar";
                String sub = ch.getPosture() != null && !ch.getPosture().isBlank() ? ch.getPosture() : "SEÇİM";
                if (!hint.isBlank()) sub = (chDisc ? "🔓 " : "🔒 ") + sub;
                nodes.add(new FlowNode(
                        cid, NodeKind.CHOICE, label, sub,
                        col, r + 1, chDisc, chRun, hint,
                        ch.isHistoricalChoice() ? "GOOD" : "NEUTRAL"
                ));
                edges.add(new FlowEdge(ev.getId(), cid, chRun, chDisc));
            }
        }

        int endCol = events.size();
        List<ScenarioEnding> endings = def.getEndings();
        for (int r = 0; r < endings.size(); r++) {
            ScenarioEnding end = endings.get(r);
            boolean endRun = runN.contains("END:" + end.getId());
            boolean endDisc = endRun || discE.contains(end.getId());
            totalDisc++;
            if (endDisc) foundDisc++;

            nodes.add(new FlowNode(
                    "END:" + end.getId(), NodeKind.ENDING,
                    endDisc ? shorten(end.getTitle(), 24) : "? Gizli Final",
                    endDisc ? end.getRank() : conditionHint(end.getCondition()),
                    endCol, r, endDisc, endRun, conditionHint(end.getCondition()), end.getTone()
            ));
            if (prevEventId != null) {
                edges.add(new FlowEdge(prevEventId, "END:" + end.getId(), endRun, endDisc));
            }
        }

        int pct = totalDisc == 0 ? 0 : Math.min(100, (int) Math.round(100.0 * foundDisc / totalDisc));
        return new FlowchartGraph(def.getId(), def.getTitle(), nodes, edges, totalDisc, foundDisc, pct);
    }

    private static FlowchartGraph buildCh3Graph(Set<String> discN, Set<String> discE, Set<String> runN) {
        List<FlowNode> nodes = new ArrayList<>();
        List<FlowEdge> edges = new ArrayList<>();
        String[][] stages = {
                {"ch3_trablus", "Trablusgarp & Balkan", "1912–1913"},
                {"ch3_q11", "İttifak Kararı (11. Tur)", "1914"},
                {"ch3_q22", "Büyük Yol Ayrımı (22. Tur)", "1915–1917"},
                {"ch3_q55", "Kader Kavşağı (55. Tur)", "1918–1921"},
                {"ch3_final", "Çegan / Final", "1922"}
        };
        String[] routes = {"TARIHSEL", "TURAN", "CUMHURIYET", "SERIAT", "KOMUNIST", "PARCALANMA"};
        int total = 0, found = 0;
        String prev = null;
        for (int i = 0; i < stages.length; i++) {
            String id = stages[i][0];
            boolean disc = discN.contains(id) || runN.contains(id);
            total++;
            if (disc) found++;
            nodes.add(new FlowNode(id, NodeKind.EVENT, stages[i][1], stages[i][2], i, 0, disc, runN.contains(id), "", "SPECIAL"));
            if (prev != null) edges.add(new FlowEdge(prev, id, runN.contains(prev) && runN.contains(id), disc));
            prev = id;
        }
        for (int r = 0; r < routes.length; r++) {
            String rid = "END:" + routes[r];
            boolean disc = discE.contains(routes[r]) || runN.contains(rid);
            total++;
            if (disc) found++;
            String tone = "PARCALANMA".equals(routes[r]) ? "BAD" : ("TARIHSEL".equals(routes[r]) ? "NEUTRAL" : "GOOD");
            nodes.add(new FlowNode(rid, NodeKind.ENDING, disc ? routes[r] + " SONU" : "? Rota Finali",
                    routes[r], 5, r, disc, runN.contains(rid), routes[r] + " rotası", tone));
            edges.add(new FlowEdge("ch3_final", rid, runN.contains(rid), disc));
        }
        int pct = total == 0 ? 0 : (int) Math.round(100.0 * found / total);
        return new FlowchartGraph("ch3", "Chapter 3: Enver Paşa", nodes, edges, total, found, pct);
    }

    private static FlowchartGraph buildCh5Graph(Set<String> discN, Set<String> discE, Set<String> runN) {
        List<FlowNode> nodes = new ArrayList<>();
        List<FlowEdge> edges = new ArrayList<>();
        String[][] stages = {
                {"ch5_start", "Hakkari'ye Varış", "1993"},
                {"ch5_q3", "İlk Strateji (3. Tur)", "1993"},
                {"ch5_ops", "Cilo & İkiyaka", "1993–1994"},
                {"ch5_balkaya", "Balkaya Harekâtı", "1994"},
                {"ch5_end", "Tugay Değerlendirmesi", "1995"}
        };
        String[] endings = {"EFSANEVİ ZAFER", "TARİHSEL GERÇEKLİK", "POLİTİK YÜKSELİŞ", "YALNIZ KURT", "TERÖRÜN YÜKSELİŞİ", "HALK İSYANI", "ASKERİ HEZİMET"};
        int total = 0, found = 0;
        String prev = null;
        for (int i = 0; i < stages.length; i++) {
            String id = stages[i][0];
            boolean disc = discN.contains(id) || runN.contains(id);
            total++;
            if (disc) found++;
            nodes.add(new FlowNode(id, NodeKind.EVENT, stages[i][1], stages[i][2], i, 0, disc, runN.contains(id), "", "SPECIAL"));
            if (prev != null) edges.add(new FlowEdge(prev, id, runN.contains(prev) && runN.contains(id), disc));
            prev = id;
        }
        for (int r = 0; r < endings.length; r++) {
            String key = endings[r];
            String eid = "END:" + key;
            boolean disc = discE.contains(key) || runN.contains(eid);
            total++;
            if (disc) found++;
            String tone = r == 0 ? "GOOD" : (r >= 4 ? "BAD" : "NEUTRAL");
            nodes.add(new FlowNode(eid, NodeKind.ENDING, disc ? key : "? Operasyon Sonu",
                    "Bölge Hakimiyeti / Destek", 5, r, disc, runN.contains(eid), "", tone));
            edges.add(new FlowEdge("ch5_end", eid, runN.contains(eid), disc));
        }
        int pct = total == 0 ? 0 : (int) Math.round(100.0 * found / total);
        return new FlowchartGraph("ch5", "Chapter 5: Osman Pamukoğlu", nodes, edges, total, found, pct);
    }

    private static String shorten(String text, int max) {
        if (text == null) return "";
        String s = text.strip().replaceAll("\\s+", " ");
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
